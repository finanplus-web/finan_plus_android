// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core.assist

import com.finanplus.core.AppState
import com.finanplus.core.Finance
import com.finanplus.core.Json
import com.finanplus.core.Kind
import com.finanplus.core.Money
import com.finanplus.core.ym
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * IA externa (IA-EXTERNA.md), experimental e desligada por padrão.
 *
 * Regra principal: o app calcula, a IA só explica. Os modelos de linguagem erram contas e inventam regras,
 * então eles nunca recebem a lista de lançamentos. Recebem só este resumo, com os números já prontos.
 *
 * O resumo não leva descrições de lançamentos, observações, nomes de contas nem de metas: só totais,
 * categorias e o nome dos cartões. O usuário vê o texto exato em "Ver o que será enviado".
 *
 * Tudo aqui é puro (sem Android) e testado em AiContextTest.
 */
object AiContext {
    private val DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private val MONTH = DateTimeFormatter.ofPattern("MM/yyyy")
    private fun m(c: Long) = Money.format(c)

    /** Instruções fixas para o modelo. */
    const val SYSTEM = "Você é o assistente do Finan+, um app de finanças pessoais. " +
        "Responda em português do Brasil, em no máximo 6 frases curtas e sem jargão. " +
        "Use só os números do resumo, que foram calculados pelo app e estão certos. " +
        "Não invente valores, taxas, juros nem regras de banco. " +
        "Se fizer uma conta, mostre a conta numa linha, usando só valores do resumo. " +
        "Se faltar informação para responder, diga qual. " +
        "Não indique bancos, investimentos ou produtos financeiros específicos. " +
        "Quando fizer sentido, termine com uma sugestão prática."

    /** Resumo das finanças que vai para a IA. Usa a visão do Início (contas fora do Saldo atual ficam de fora). */
    fun summary(all: AppState, today: LocalDate): String {
        val s = Finance.homeView(all)
        val ym = today.ym()
        val end = ym.atEndOfMonth()
        val sb = StringBuilder()
        fun line(t: String) { sb.append(t).append('\n') }

        line("Data de hoje: ${today.format(DATE)}")
        line("Saldo atual nas contas: ${m(Finance.currentBalance(s))}")
        line("Saldo previsto no fim do mês (${end.format(DATE)}), já descontando contas, faturas e recorrências: ${m(Finance.futureBalance(s, end, today))}")
        val isolated = Finance.isolatedBalance(all)
        if (all.accounts.any { !it.inTotal }) line("Dinheiro separado em contas fora do saldo (reserva): ${m(isolated)}")

        val month = Finance.monthFlow(s, ym)
        line("Neste mês até agora: entrou ${m(month.income)}, saiu ${m(month.expense)}")

        val pendingOut = s.txs.filter { !it.paid && !it.isCard && it.isFlow && it.kind == Kind.EXPENSE && !it.date.isAfter(end) }
        val late = pendingOut.filter { it.date.isBefore(today) }
        val pendingIn = s.txs.filter { !it.paid && !it.isCard && it.isFlow && it.kind == Kind.INCOME && !it.date.isAfter(end) }
        if (pendingOut.isNotEmpty()) line("Contas a pagar até o fim do mês: ${m(pendingOut.sumOf { it.value })} em ${pendingOut.size}" +
            (if (late.isNotEmpty()) " (${late.size} atrasada${if (late.size > 1) "s" else ""}, somando ${m(late.sumOf { it.value })})" else ""))
        if (pendingIn.isNotEmpty()) line("A receber até o fim do mês: ${m(pendingIn.sumOf { it.value })} em ${pendingIn.size}")

        // cartões: faturas em aberto e parcelas que ainda vão cair em faturas futuras
        val invoiceLines = ArrayList<String>()
        for (c in s.cards) {
            val st = Finance.cardStatus(s, c, today)
            for (inv in st.invoices) if (inv.open > 0) invoiceLines += "- Cartão ${c.name}: ${m(inv.open)}, vence ${inv.due.format(DATE)}" +
                (if (inv.closed) " (fatura fechada)" else " (fatura aberta, ainda pode aumentar)")
        }
        if (invoiceLines.isNotEmpty()) { line("Faturas de cartão em aberto:"); invoiceLines.forEach(::line) }
        val futureParcels = s.txs.filter { t ->
            t.isCard && t.kind == Kind.EXPENSE && t.value > 0 && t.parcelTotal > 1 &&
                s.cards.firstOrNull { it.id == t.cardId }?.let { Finance.invoiceDue(it, Finance.invoiceYm(it, t.date)).isAfter(end) } == true
        }
        if (futureParcels.isNotEmpty()) line("Parcelas de cartão para os próximos meses: ${m(futureParcels.sumOf { it.value })} em ${futureParcels.size} parcelas")

        // gastos por categoria: mês atual x média dos 3 meses anteriores
        val cur = Finance.categoryTotals(s, ym.atDay(1), today).toMap()
        val prevFrom = ym.minusMonths(3).atDay(1)
        val prevTo = ym.minusMonths(1).atEndOfMonth()
        val prev = Finance.categoryTotals(s, prevFrom, prevTo).toMap()
        val cats = (cur.keys + prev.keys).sortedByDescending { maxOf(cur[it] ?: 0L, (prev[it] ?: 0L) / 3) }.take(12)
        if (cats.isNotEmpty()) {
            line("Gastos por categoria (este mês até hoje | média por mês dos 3 meses anteriores):")
            for (c in cats) line("- $c: ${m(cur[c] ?: 0L)} | ${m((prev[c] ?: 0L) / 3)}")
        }
        if (s.limits.isNotEmpty()) {
            val used = Finance.budgetUsage(s, ym)
            line("Limites por categoria neste mês:")
            for ((c, lim) in s.limits.entries.sortedBy { it.key }) line("- $c: usado ${m(used[c] ?: 0L)} de ${m(lim)}")
        }

        if (s.goals.isNotEmpty()) {
            line("Metas:")
            s.goals.forEachIndexed { i, g ->
                val plan = Finance.goalPlan(g, today)
                line("- Meta ${i + 1}: guardado ${m(g.saved)} de ${m(g.target)}" +
                    (g.deadline?.let { ", prazo ${it.format(DATE)}" } ?: "") +
                    (plan.needed?.let { ", precisa guardar ${m(it)} por mês" } ?: "") +
                    (if (plan.done) ", concluída" else ""))
            }
        }
        val rec = s.recurring.filter { it.active }
        if (rec.isNotEmpty()) {
            val out = rec.filter { it.kind == Kind.EXPENSE }.sumOf { it.value }
            val inc = rec.filter { it.kind == Kind.INCOME }.sumOf { it.value }
            line("Recorrências por mês: entradas ${m(inc)}, saídas ${m(out)}")
        }

        val months = Finance.lastMonths(s, today, 6).dropLast(1).filter { it.second.income != 0L || it.second.expense != 0L }
        if (months.isNotEmpty()) {
            line("Meses anteriores (entrou | saiu):")
            for ((mo, f) in months) line("- ${mo.format(MONTH)}: ${m(f.income)} | ${m(f.expense)}")
        }
        return sb.toString().trimEnd()
    }

    /** Mensagem do usuário: o resumo + a pergunta. */
    fun userMessage(summary: String, question: String) =
        "Resumo das minhas finanças, calculado pelo Finan+:\n$summary\n\nPergunta: ${question.trim()}"

    /** Corpo do pedido no formato de chat da OpenAI (aceito por OpenAI, Gemini, OpenRouter, Ollama e outros). */
    fun requestBody(model: String, summary: String, question: String): String = Json.stringify(
        linkedMapOf(
            "model" to model.trim(),
            "temperature" to 0.3,
            "stream" to false,
            "messages" to listOf(
                linkedMapOf("role" to "system", "content" to SYSTEM),
                linkedMapOf("role" to "user", "content" to userMessage(summary, question)),
            ),
        )
    )

    /** Endereço final: aceita a base ("https://api.openai.com/v1") ou o endereço completo. Só HTTPS. */
    fun endpoint(base: String): String? {
        val b = base.trim().trimEnd('/')
        if (!b.startsWith("https://", ignoreCase = true) || b.length <= 8 || b.any { it.isWhitespace() }) return null
        return if (b.endsWith("/chat/completions")) b else "$b/chat/completions"
    }

    /** Texto da resposta, sem o raciocínio entre <think> e </think>. null = resposta em formato desconhecido. */
    fun parseAnswer(text: String): String? {
        val root = try { Json.parse(text) } catch (e: Exception) { return null } as? Map<*, *> ?: return null
        val msg = ((root["choices"] as? List<*>)?.firstOrNull() as? Map<*, *>)?.get("message") as? Map<*, *> ?: return null
        val content = msg["content"] as? String ?: return null
        return content.replace(Regex("(?s)<think>.*?</think>"), "").trim().ifEmpty { null }
    }

    /** Mensagem de erro do serviço, se vier no formato comum {"error": {"message": "..."}}. */
    fun parseError(text: String): String? {
        val root = try { Json.parse(text) } catch (e: Exception) { return null } as? Map<*, *> ?: return null
        return when (val e = root["error"]) {
            is Map<*, *> -> e["message"] as? String
            is String -> e
            else -> null
        }?.take(300)
    }
}
