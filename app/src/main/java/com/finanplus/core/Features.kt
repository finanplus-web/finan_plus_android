// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

import java.time.LocalDate

/**
 * Recursos opcionais (RECURSOS.md): o usuário escolhe o que aparece no app em Ajustes › Recursos do app.
 * Ocultar só tira da tela os pontos de entrada (cards, seções, itens do menu do +, grupos de Ajustes).
 * NADA é apagado e nenhum cálculo muda: uma fatura em aberto continua no "Falta pagar" com Cartões oculto.
 * A escolha fica em [AppState.hiddenFeatures], vai no backup e vale também no Finan+ web.
 */
enum class Feature(val id: String, val title: String, val desc: String, val group: String) {
    GOALS("metas", "Metas", "Guardar dinheiro para um objetivo", PLANNING),
    LIMITS("limites", "Limites por categoria", "Avisos quando um gasto passa do limite", PLANNING),
    RECURRING("recorrencias", "Recorrências", "Contas e receitas que se repetem todo mês", PLANNING),
    DEBTS("dividas", "Dívidas", "Empréstimos e financiamentos em Meu dinheiro", PLANNING),
    /** o único que começa desligado: a escolha fica em [CumePlan.on], não em hiddenFeatures */
    CUME("cume", "Cume", "Em que fase está o seu dinheiro e como dividir o mês", PLANNING),
    CARDS("cartoes", "Cartões de crédito", "Cartões, faturas, limite e estorno", MONEY),
    SHARED("compartilhadas", "Despesas compartilhadas", "Dividir uma conta e ver quem já pagou", MONEY),
    ASSISTANT("assistente", "Assistente", "Resumo do mês e dicas no Início", EXTRAS),
    CALENDAR("calendario", "Calendário", "Ver os lançamentos por dia", EXTRAS),
    SIMULATOR("simulador", "Simulador \"E se...?\"", "Testar uma compra antes de fazer", EXTRAS),
    LAN("rede", "Acesso pela rede", "Usar o Finan+ no navegador de outro aparelho", EXTRAS);

    companion object {
        fun byId(id: String) = entries.firstOrNull { it.id == id }
        /** ids conhecidos: um backup com ids que esta versão não conhece guarda só os conhecidos */
        val ids: Set<String> = entries.mapTo(LinkedHashSet()) { it.id }
        /** grupos na ordem da tela */
        val groups = listOf(PLANNING, MONEY, EXTRAS)
    }
}

private const val PLANNING = "Planejamento"
private const val MONEY = "Cartões e contas"
private const val EXTRAS = "Extras"

object Features {
    /** O recurso aparece? (padrão: tudo visível, menos o Cume, que a pessoa liga) */
    fun visible(s: AppState, f: Feature) = if (f == Feature.CUME) s.cume.on else f.id !in s.hiddenFeatures

    fun hidden(s: AppState) = Feature.entries.filter { it != Feature.CUME && it.id in s.hiddenFeatures }

    /** Mostra ou oculta. Ocultar não mexe em mais nada do estado. */
    fun set(s: AppState, f: Feature, visible: Boolean): AppState =
        if (f == Feature.CUME) s.copy(cume = s.cume.copy(on = visible)) else s.copy(hiddenFeatures = if (visible) s.hiddenFeatures - f.id else s.hiddenFeatures + f.id)

    /** Só os ids conhecidos (backup de uma versão mais nova pode trazer outros). */
    fun sanitize(ids: Collection<String>): Set<String> = ids.filterTo(LinkedHashSet()) { it in Feature.ids }

    /**
     * Aviso ao ocultar um recurso que tem dados: lembra que eles continuam valendo nas contas do app.
     * null = nada a avisar.
     */
    fun hideWarning(s: AppState, f: Feature, today: LocalDate): String? = when (f) {
        Feature.CARDS -> {
            val open = s.cards.sumOf { c -> Finance.cardStatus(s, c, today).invoices.count { it.open > 0 } }
            when {
                open > 0 -> (if (open == 1) "Você tem 1 fatura em aberto. Ela" else "Você tem $open faturas em aberto. Elas") +
                    " continua${if (open == 1) "" else "m"} no \"Falta pagar\", no saldo previsto e nos próximos vencimentos."
                s.cards.isNotEmpty() -> "Seus cartões e as compras feitas neles continuam guardados e entram nos relatórios."
                else -> null
            }
        }
        Feature.GOALS -> s.goals.takeIf { it.isNotEmpty() }?.let {
            "Suas metas continuam guardadas, e o dinheiro reservado nelas continua fora do saldo das contas."
        }
        Feature.RECURRING -> s.recurring.takeIf { it.isNotEmpty() }?.let {
            "As recorrências cadastradas continuam sendo lançadas todo mês. Para parar uma, exclua em Recorrências antes de ocultar."
        }
        Feature.LIMITS -> s.limits.takeIf { it.isNotEmpty() }?.let { "Os limites cadastrados ficam guardados, mas os avisos de limite deixam de aparecer." }
        Feature.SHARED -> s.shared.takeIf { it.isNotEmpty() }?.let { "Suas despesas compartilhadas continuam guardadas; só saem da tela." }
        Feature.DEBTS -> null
        Feature.CUME -> null
        Feature.ASSISTANT, Feature.CALENDAR, Feature.SIMULATOR, Feature.LAN -> null
    }
}
