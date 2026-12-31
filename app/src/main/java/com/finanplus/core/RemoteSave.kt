// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

/**
 * Gravação vinda do navegador (acesso pela rede): protege as reservas para meta.
 *
 * O navegador manda o estado inteiro de volta, montado pelo Finan+ web embutido no app. Enquanto o
 * Finan+ web não conhecer o campo `goalId`, ele devolve as reservas para meta sem esse campo, e o
 * celular as gravaria como despesas comuns da categoria "Metas" (entrariam no Resumo, nos limites e
 * no assistente). Aqui o celular restaura o `goalId` a partir do que ele já tem e recusa o que o
 * navegador não sabe fazer direito com uma reserva: alterar ou excluir o lançamento, ou excluir a
 * meta que ainda tem dinheiro guardado pelo Finan+. Essas ações continuam disponíveis no celular.
 */
object RemoteSave {
    fun protectGoalReserves(current: AppState, incoming: AppState): Outcome {
        val reserves = current.txs.filter { it.isGoal }
        if (reserves.isEmpty()) return Outcome.Ok(incoming)

        val byId = incoming.txs.associateBy { it.id }
        val keep = HashMap<String, Tx>()
        for (t in reserves) {
            val got = byId[t.id] ?: return Outcome.Err(TITLE,
                "\"${t.desc}\" é uma reserva para meta e só pode ser excluída no celular. Nada foi gravado.")
            val same = got.kind == t.kind && got.value == t.value && got.date == t.date &&
                got.accountId == t.accountId && got.cardId.isEmpty() && got.cardPayment.isEmpty() &&
                (got.goalId.isEmpty() || got.goalId == t.goalId)
            if (!same) return Outcome.Err(TITLE,
                "\"${t.desc}\" é uma reserva para meta e só pode ser alterada no celular, pela própria meta. Nada foi gravado.")
            keep[t.id] = t
        }

        val goalIds = incoming.goals.mapTo(HashSet()) { it.id }
        reserves.map { it.goalId }.distinct().forEach { gid ->
            if (gid !in goalIds && current.goals.any { it.id == gid }) {
                val name = current.goals.first { it.id == gid }.name
                return Outcome.Err(TITLE,
                    "A meta \"$name\" tem dinheiro guardado pelo Finan+ e só pode ser excluída no celular, para o valor voltar à conta. Nada foi gravado.")
            }
        }

        return Outcome.Ok(incoming.copy(txs = incoming.txs.map { keep[it.id] ?: it }))
    }

    /**
     * Transferências entre contas (TRANSFERENCIAS.md): o Finan+ web ainda não conhece o campo `transferId` e
     * devolveria os dois lados como receita e despesa comuns (entrariam no Resumo, nos limites e no assistente).
     * O celular restaura o campo e recusa alterar ou excluir uma transferência pelo navegador; isso continua
     * disponível no celular. Lançamentos novos do navegador não são afetados.
     */
    fun protectTransfers(current: AppState, incoming: AppState): Outcome {
        val legs = current.txs.filter { it.isTransfer }
        if (legs.isEmpty()) return Outcome.Ok(incoming)
        val byId = incoming.txs.associateBy { it.id }
        val keep = HashMap<String, Tx>()
        for (t in legs) {
            val got = byId[t.id] ?: return Outcome.Err(TRANSFER_TITLE,
                "\"${t.desc}\" é uma transferência entre contas e só pode ser excluída no celular. Nada foi gravado.")
            val same = got.kind == t.kind && got.value == t.value && got.date == t.date &&
                got.accountId == t.accountId && got.cardId.isEmpty() && got.cardPayment.isEmpty() && got.goalId.isEmpty() &&
                (got.transferId.isEmpty() || got.transferId == t.transferId)
            if (!same) return Outcome.Err(TRANSFER_TITLE,
                "\"${t.desc}\" é uma transferência entre contas e só pode ser alterada no celular. Nada foi gravado.")
            keep[t.id] = t
        }
        // um lado novo vindo do navegador com transferId que não combina vira lançamento comum
        return Outcome.Ok(incoming.copy(txs = Transfers.sanitize(incoming.txs.map { keep[it.id] ?: it })))
    }

    /**
     * Estornos no cartão (ESTORNOS.md): o Finan+ web ainda não aceita valor negativo e descarta esses lançamentos
     * ao abrir os dados. Sem isto, a gravação pela rede apagaria os estornos do celular e a fatura voltaria a
     * ficar maior. O celular mantém os estornos como estão (criar, alterar e excluir estorno continua no celular)
     * e recusa excluir pelo navegador um cartão que tem estorno.
     */
    /** O que vai para o navegador: sem os estornos no cartão, que o Finan+ web descartaria ao abrir (contando como "itens recusados"). */
    fun forWeb(s: AppState): AppState = if (s.txs.none { it.isRefund }) s else s.copy(txs = s.txs.filterNot { it.isRefund })

    fun keepCardRefunds(current: AppState, incoming: AppState): Outcome {
        val refunds = current.txs.filter { it.isRefund }
        if (refunds.isEmpty()) return Outcome.Ok(incoming)
        val cards = incoming.cards.mapTo(HashSet()) { it.id }
        refunds.firstOrNull { it.cardId !in cards }?.let { t ->
            val name = current.card(t.cardId)?.name ?: "o cartão"
            return Outcome.Err(REFUND_TITLE,
                "$name tem estorno lançado no celular. Exclua o estorno no celular antes de excluir o cartão. Nada foi gravado.")
        }
        val byId = refunds.associateBy { it.id }
        val kept = incoming.txs.map { byId[it.id] ?: it }
        val present = kept.mapTo(HashSet()) { it.id }
        return Outcome.Ok(incoming.copy(txs = kept + refunds.filter { it.id !in present }))
    }

    /**
     * O Finan+ web não conhece as despesas compartilhadas: quando a gravação pela rede vem sem o campo
     * "shared" ([hasField] = false), as do celular continuam como estão (senão seriam apagadas).
     */
    fun keepShared(current: AppState, incoming: AppState, hasField: Boolean): AppState =
        if (hasField) incoming else incoming.copy(shared = current.shared)

    /**
     * Recursos ocultos (RECURSOS.md): o Finan+ web anterior à 1.8 não conhece o campo e o mandaria vazio.
     * Sem o campo na gravação, o celular mantém a escolha que tem.
     */
    fun keepHiddenFeatures(current: AppState, incoming: AppState, hasField: Boolean): AppState =
        if (hasField) incoming else incoming.copy(hiddenFeatures = current.hiddenFeatures)

    /**
     * Metas mês a mês e simulações salvas (METAS.md, SIMULADOR.md): o Finan+ web não conhece esses campos. O celular
     * devolve a cada meta a conta, o "por fora" e os meses que ela já tinha, e mantém as simulações quando a gravação
     * vem sem elas. O mesmo vale para as escolhas do Cume (CUME.md).
     */
    fun keepPlans(current: AppState, incoming: AppState, hasSims: Boolean, hasCume: Boolean = false): AppState {
        val byId = current.goals.associateBy { it.id }
        return incoming.copy(
            goals = incoming.goals.map { g -> byId[g.id]?.let { g.copy(account = it.account, outside = it.outside, marks = it.marks, closed = it.closed) } ?: g },
            sims = if (hasSims) incoming.sims else current.sims,
            cume = if (hasCume) incoming.cume else current.cume,
        )
    }

    /**
     * Fatura escolhida num pagamento (ADIANTAR-FATURA.md): o Finan+ web anterior à 1.11 não conhece essa escolha e
     * devolve o pagamento sem ela. Sem o campo "paymentInvoices" ([hasField] = false), o celular mantém a que tinha.
     */
    fun keepPaymentInvoices(current: AppState, incoming: AppState, hasField: Boolean): AppState {
        if (hasField) return incoming
        val byId = current.txs.filter { it.cardPayment.isNotEmpty() && it.invoice != null }.associateBy { it.id }
        if (byId.isEmpty()) return incoming
        return incoming.copy(txs = incoming.txs.map { t ->
            val old = byId[t.id]
            if (old != null && t.invoice == null && t.cardPayment == old.cardPayment) t.copy(invoice = old.invoice) else t
        })
    }

    private const val TITLE = "Reserva para meta"
    private const val TRANSFER_TITLE = "Transferência entre contas"
    private const val REFUND_TITLE = "Estorno no cartão"
}
