// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/** Dia [day] do mês, limitado ao último dia (31 → 28/29/30). */
fun YearMonth.dayClamped(day: Int): LocalDate = atDay(day.coerceIn(1, lengthOfMonth()))

fun LocalDate.ym(): YearMonth = YearMonth.from(this)

/** Soma o mês mantendo o dia quando possível (31/jan + 1 → 28/fev). */
fun LocalDate.plusMonthsClamped(n: Long): LocalDate = ym().plusMonths(n).dayClamped(dayOfMonth)

fun List<Tx>.totalOf(kind: Kind? = null): Cents = fold(0L) { s, t -> if (kind == null || t.kind == kind) s + t.value else s }

data class Invoice(
    val ym: YearMonth,
    val total: Cents,
    val paid: Cents,
    val closeDate: LocalDate,
    val due: LocalDate,
    val closed: Boolean,
) { val open: Cents get() = total - paid }

data class CardStatus(val used: Cents, val available: Cents, val credit: Cents, val invoices: List<Invoice>, val current: Invoice?)

data class GoalPlan(
    val remaining: Cents,
    val done: Boolean,
    /** quanto guardar por mês para chegar no prazo */
    val needed: Cents?,
    /** mês previsto de conclusão pelo plano mensal */
    val eta: YearMonth?,
    val late: Boolean,
    val pastDue: Boolean,
)

data class Flow(val income: Cents, val expense: Cents) {
    val balance get() = income - expense
}

enum class ReminderType { BILL_OVERDUE, BILL_DUE, INCOME_DUE, INVOICE_DUE }
data class Reminder(val type: ReminderType, val title: String, val amount: Cents, val date: LocalDate, val refId: String)

object Finance {
    // ---------------- cartões e faturas ----------------
    /** Mês da fatura em que entra uma compra feita em [date]: após o fechamento vai para a seguinte. */
    fun invoiceYm(card: Card, date: LocalDate): YearMonth {
        val ym = date.ym()
        return if (date.dayOfMonth > minOf(card.close, ym.lengthOfMonth())) ym.plusMonths(1) else ym
    }

    /** Fatura em que a compra [t] entra: a escolhida à mão ([Tx.invoice]) ou a da data (FATURA-DA-COMPRA.md). */
    fun txInvoiceYm(card: Card, t: Tx): YearMonth = t.invoice ?: invoiceYm(card, t.date)

    /** Vencimento da fatura do mês [ym]: mesmo mês se vence depois do fechamento, senão no mês seguinte. */
    fun invoiceDue(card: Card, ym: YearMonth): LocalDate = (if (card.due > card.close) ym else ym.plusMonths(1)).dayClamped(card.due)

    fun invoiceClose(card: Card, ym: YearMonth): LocalDate = ym.dayClamped(card.close)

    /**
     * Limite usado inclui parcelas futuras. Um pagamento com fatura escolhida ([Tx.invoice], ADIANTAR-FATURA.md) abate
     * primeiro dela; o que passar do total dela e os pagamentos sem fatura escolhida abatem da mais antiga em aberto.
     */
    fun cardStatus(s: AppState, card: Card, today: LocalDate): CardStatus {
        val purchases = s.txs.filter { it.cardId == card.id && it.kind == Kind.EXPENSE }
        val payments = s.txs.filter { it.cardPayment == card.id && it.paid }
        val paid = payments.totalOf()
        val byYm = sortedMapOf<YearMonth, Long>()
        for (p in purchases) { val k = txInvoiceYm(card, p); byYm[k] = (byYm[k] ?: 0L) + p.value }
        val chosen = HashMap<YearMonth, Long>()
        for (p in payments) p.invoice?.let { chosen[it] = (chosen[it] ?: 0L) + p.value }
        // estorno maior que as compras da fatura: o crédito que sobra passa para a fatura seguinte, como no banco
        var carry = 0L
        val totals = byYm.map { (ym, sum) -> val n = sum + carry; carry = minOf(0L, n); ym to maxOf(0L, n) }
        val own = totals.map { (ym, total) -> minOf(chosen[ym] ?: 0L, total) }
        var left = paid - own.sum()
        val invoices = totals.mapIndexed { i, (ym, total) ->
            val extra = minOf(left, total - own[i]); left -= extra
            val close = invoiceClose(card, ym)
            Invoice(ym, total, own[i] + extra, close, invoiceDue(card, ym), today.isAfter(close))
        }
        val spent = purchases.totalOf()
        val used = maxOf(0L, spent - paid)
        val current = invoices.firstOrNull { it.open > 0 && it.closed } ?: invoices.firstOrNull { it.open > 0 && !it.closed }
        return CardStatus(used, maxOf(0L, card.limit - used), maxOf(0L, paid - spent), invoices, current)
    }

    /** Como o cartão e a fatura [ym] ficam depois de pagar [value] dela: o que a folha mostra antes de confirmar. */
    data class PayPreview(val available: Cents, val open: Cents)

    fun payPreview(s: AppState, card: Card, ym: YearMonth, value: Cents, today: LocalDate): PayPreview {
        val pay = Tx("", Kind.EXPENSE, value, today, "", AppState.CARD_PAYMENT_CAT, true, "", cardPayment = card.id, invoice = ym)
        val st = cardStatus(s.copy(txs = s.txs + pay), card, today)
        return PayPreview(st.available, st.invoices.firstOrNull { it.ym == ym }?.open ?: 0L)
    }

    /** Data do pagamento, quando um só pagamento escolhido para a fatura [inv] é tudo o que foi pago dela. */
    fun paidOn(s: AppState, card: Card, inv: Invoice): LocalDate? =
        s.txs.filter { it.cardPayment == card.id && it.paid && it.invoice == inv.ym }.singleOrNull()?.takeIf { it.value == inv.paid }?.date

    // ---------------- saldos ----------------
    fun accountBalance(s: AppState, a: Account): Cents = a.initial + s.txs
        .filter { it.accountId == a.id && !it.isCard && it.paid }
        .fold(0L) { n, t -> if (t.kind == Kind.INCOME) n + t.value else n - t.value }

    /**
     * O estado como o Início o soma (SALDO-ISOLADO.md): sem as contas com [Account.inTotal] desligado, sem os
     * lançamentos e recorrências fora do cartão dessas contas. Pagamentos de fatura feitos por elas ficam, para a
     * fatura não parecer em aberto. Sem conta isolada, devolve [s] como está.
     */
    fun homeView(s: AppState): AppState {
        val out = s.accounts.filterNot { it.inTotal }.mapTo(HashSet()) { it.id }
        if (out.isEmpty()) return s
        return s.copy(
            accounts = s.accounts.filter { it.inTotal },
            txs = s.txs.filter { it.isCard || it.accountId !in out || (it.cardPayment.isNotEmpty() && it.paid) },
            recurring = s.recurring.filter { it.cardId.isNotEmpty() || it.accountId !in out },
        )
    }

    /** Soma do saldo das contas que ficam fora do Saldo atual do Início. */
    fun isolatedBalance(s: AppState): Cents = s.accounts.filterNot { it.inTotal }.fold(0L) { n, a -> n + accountBalance(s, a) }

    /** Saldo atual = soma das contas (saldo inicial + realizados fora do cartão). */
    fun currentBalance(s: AppState): Cents = s.accounts.fold(0L) { n, a -> n + accountBalance(s, a) }

    /** Saldo previsto em [until]: pendências das contas + faturas em aberto que vencem até lá. */
    fun futureBalance(s: AppState, until: LocalDate, today: LocalDate): Cents {
        var c = currentBalance(s)
        for (t in s.txs) {
            if (t.isCard || t.paid || t.date.isAfter(until)) continue
            c += if (t.kind == Kind.INCOME) t.value else -t.value
        }
        for (card in s.cards) for (inv in cardStatus(s, card, today).invoices) if (inv.open > 0 && !inv.due.isAfter(until)) c -= inv.open
        // recorrências previstas até [until] (só nos meses que ainda não chegaram; fora do cartão)
        for (t in Projection.between(s, today, until, today)) if (!t.isCard) c += if (t.kind == Kind.INCOME) t.value else -t.value
        return c
    }

    /**
     * Saldo das contas ao fim do dia [until], só com o realizado: saldo inicial das contas + lançamentos
     * pagos fora do cartão até essa data (mesma regra de [accountBalance], mas olhando só até [until]).
     * É o saldo "acumulado" que a aba Lançamentos mostra quando a opção "Acumular saldo entre os meses" está ligada.
     */
    fun balanceAt(s: AppState, until: LocalDate): Cents {
        val ids = s.accounts.mapTo(HashSet()) { it.id }
        var c = s.accounts.fold(0L) { n, a -> n + a.initial }
        for (t in s.txs) {
            if (t.isCard || !t.paid || t.accountId !in ids || t.date.isAfter(until)) continue
            c += if (t.kind == Kind.INCOME) t.value else -t.value
        }
        return c
    }

    /**
     * Saldo previsto ao fim do dia [until], acumulado desde o saldo inicial: [balanceAt] + o que ainda está
     * pendente fora do cartão até lá − faturas em aberto que vencem até lá + recorrências previstas
     * (só se [withProjection]). Para datas de hoje em diante coincide com [futureBalance]
     * (a diferença seria só um lançamento já pago com data depois de [until], que aqui fica de fora).
     */
    fun forecastAt(s: AppState, until: LocalDate, today: LocalDate, withProjection: Boolean = true): Cents {
        var c = balanceAt(s, until)
        for (t in s.txs) {
            if (t.isCard || t.paid || t.date.isAfter(until)) continue
            c += if (t.kind == Kind.INCOME) t.value else -t.value
        }
        for (card in s.cards) for (inv in cardStatus(s, card, today).invoices) if (inv.open > 0 && !inv.due.isAfter(until)) c -= inv.open
        if (withProjection) for (t in Projection.between(s, today, until, today)) if (!t.isCard) c += if (t.kind == Kind.INCOME) t.value else -t.value
        return c
    }

    // ---------------- recorrências ----------------
    /**
     * Gera os lançamentos das recorrências até o mês de [today], recuperando meses em que o app
     * não foi aberto (no máximo 24 por vez). Nunca gera antes da data de início.
     */
    fun generateRecurring(s: AppState, today: LocalDate): Pair<AppState, Int> {
        val cur = today.ym()
        val newTxs = ArrayList<Tx>()
        val recs = s.recurring.map { r ->
            if (!r.active) return@map r
            val startYm = r.start?.ym() ?: r.last?.plusMonths(1) ?: cur
            var m = r.last?.plusMonths(1)?.takeIf { it.isAfter(startYm) } ?: startYm
            var last = r.last
            var guard = 0
            while (!m.isAfter(cur) && guard < 24) {
                val date = m.dayClamped(r.day)
                last = m
                if (r.start == null || !date.isBefore(r.start)) {
                    newTxs.add(Tx(Ids.new(), r.kind, r.value, date, r.desc, r.category, r.cardId.isNotEmpty(), r.accountId, r.cardId, recurringId = r.id))
                }
                m = m.plusMonths(1); guard++
            }
            if (last == r.last) r else r.copy(last = last)
        }
        if (newTxs.isEmpty() && recs == s.recurring) return s to 0
        val next = s.copy(txs = s.txs + newTxs, recurring = recs)
        return if (next.hasSafeMoneyTotals() && s.growthError(next) == null) next to newTxs.size else s to 0
    }

    // ---------------- parcelas ----------------
    /** Divide [total] em [n] parcelas; a diferença de centavos fica na primeira. */
    fun splitInstallments(total: Cents, n: Int): List<Cents> {
        val base = total / n; val rest = total - base * n
        return List(n) { i -> base + if (i == 0) rest else 0 }
    }

    // ---------------- metas ----------------
    /** Plano da meta sabendo o que já foi guardado neste mês: depois de guardar, a conta recomeça no mês que vem. */
    fun goalPlan(s: AppState, g: Goal, today: LocalDate): GoalPlan = goalPlan(g, today, if (g.monthly > 0) GoalMonths.want(s, g, today) else 0L)

    fun goalPlan(g: Goal, today: LocalDate, now: Cents = g.monthly): GoalPlan {
        val remaining = maxOf(0L, g.target - g.saved)
        if (remaining == 0L) return GoalPlan(0, true, null, null, false, false)
        var needed: Cents? = null; var pastDue = false
        if (g.deadline != null) {
            if (g.deadline.isBefore(today)) pastDue = true
            else {
                val months = maxOf(1L, ChronoUnit.MONTHS.between(today.ym(), g.deadline.ym()) + if (g.monthly > 0 && now <= 0L) 0 else 1)
                needed = (remaining + months - 1) / months
            }
        }
        var eta: YearMonth? = null; var late = false
        if (g.monthly > 0) {
            val after = maxOf(0L, remaining - maxOf(0L, now))
            eta = today.ym().plusMonths((after + g.monthly - 1) / g.monthly)
            if (g.deadline != null && eta.isAfter(g.deadline.ym())) late = true
        }
        return GoalPlan(remaining, false, needed, eta, late, pastDue)
    }

    // ---------------- resumos ----------------
    fun flow(list: List<Tx>): Flow { val r = list.filter { it.isFlow && it.paid }; return Flow(r.totalOf(Kind.INCOME), r.totalOf(Kind.EXPENSE)) }

    fun monthFlow(s: AppState, ym: YearMonth): Flow = flow(s.txs.filter { it.date.ym() == ym })

    /** Reservas para metas no período: quanto saiu das contas para metas e quanto voltou delas. */
    data class GoalMoves(val saved: Cents, val withdrawn: Cents) { val net get() = saved - withdrawn }

    fun goalMoves(list: List<Tx>): GoalMoves {
        val r = list.filter { it.isGoal && it.paid }
        return GoalMoves(r.totalOf(Kind.EXPENSE), r.totalOf(Kind.INCOME))
    }

    /** Despesas do mês por categoria, incluindo pendentes (para limites). */
    fun budgetUsage(s: AppState, ym: YearMonth): Map<String, Cents> = s.txs
        .filter { it.kind == Kind.EXPENSE && it.isFlow && it.date.ym() == ym }
        .groupBy { it.category }.mapValues { (_, l) -> l.totalOf() }

    /** Despesas realizadas por categoria no período, em ordem decrescente. */
    fun categoryTotals(s: AppState, from: LocalDate?, to: LocalDate?): List<Pair<String, Cents>> = s.txs
        .filter { it.kind == Kind.EXPENSE && it.paid && it.isFlow && (from == null || !it.date.isBefore(from)) && (to == null || !it.date.isAfter(to)) }
        .groupBy { it.category }.map { (k, l) -> k to l.totalOf() }
        // estorno sem compra da mesma categoria no período não vira gasto negativo
        .filter { it.second > 0 }.sortedByDescending { it.second }

    fun lastMonths(s: AppState, today: LocalDate, n: Int = 6): List<Pair<YearMonth, Flow>> =
        (n - 1 downTo 0).map { i -> val ym = today.ym().minusMonths(i.toLong()); ym to monthFlow(s, ym) }

    // ---------------- lembretes (notificações e widget) ----------------
    /** Contas pendentes atrasadas ou que vencem em até [days] dias, receitas a receber e faturas a vencer. */
    fun reminders(s: AppState, today: LocalDate, days: Long = 2): List<Reminder> {
        val limit = today.plusDays(days)
        val out = ArrayList<Reminder>()
        for (t in s.txs) {
            if (t.paid || t.isCard || t.date.isAfter(limit)) continue
            val type = when {
                t.kind == Kind.INCOME -> if (t.date.isAfter(today)) continue else ReminderType.INCOME_DUE
                t.date.isBefore(today) -> ReminderType.BILL_OVERDUE
                else -> ReminderType.BILL_DUE
            }
            out.add(Reminder(type, t.desc, t.value, t.date, t.id))
        }
        for (c in s.cards) for (inv in cardStatus(s, c, today).invoices) {
            if (inv.open > 0 && !inv.due.isAfter(limit) && inv.closed) out.add(Reminder(ReminderType.INVOICE_DUE, "Fatura ${c.name}", inv.open, inv.due, c.id))
        }
        return out.sortedBy { it.date }
    }

    /** Próximos compromissos da tela inicial: contas pendentes e faturas abertas, em ordem de vencimento. */
    fun upcomingDues(s: AppState, today: LocalDate, limit: Int = 3): List<Reminder> {
        if (limit <= 0) return emptyList()
        val bills = s.txs.filter { !it.paid && !it.isCard && it.kind == Kind.EXPENSE }
            .map { Reminder(if (it.date.isBefore(today)) ReminderType.BILL_OVERDUE else ReminderType.BILL_DUE, it.desc, it.value, it.date, it.id) }
        val invs = s.cards.flatMap { c -> cardStatus(s, c, today).invoices.filter { it.open > 0 }.map { Reminder(ReminderType.INVOICE_DUE, "Fatura ${c.name}", it.open, it.due, c.id) } }
        return (bills + invs).sortedBy { it.date }.take(limit)
    }

    /** Próximo compromisso para o widget. */
    fun nextDue(s: AppState, today: LocalDate): Reminder? = upcomingDues(s, today, 1).firstOrNull()

}

object Csv {
    fun cell(v: Any?): String {
        var s = v?.toString() ?: ""
        if (s.isNotEmpty() && s[0] in "=+-@\t\r") s = "'$s" // impede fórmula no Excel/Sheets
        return "\"" + s.replace("\"", "\"\"") + "\""
    }

    fun build(s: AppState): String {
        val head = listOf("data", "tipo", "categoria", "descricao", "valor", "situacao", "conta", "cartao", "anotacoes")
        val rows = s.txs.sortedBy { it.date }.map { t ->
            listOf(
                cell(t.date), cell(if (t.isRefund) "estorno no cartão" else if (t.isGoal) (if (t.kind == Kind.EXPENSE) "reserva para meta" else "retirada de meta") else if (t.isTransfer) (if (t.kind == Kind.EXPENSE) "transferência enviada" else "transferência recebida") else if (t.kind == Kind.INCOME) "receita" else "despesa"), cell(t.category), cell(t.desc),
                cell(Money.input(t.value)), cell(if (t.paid) "realizado" else "pendente"),
                cell(if (t.isCard) "" else s.account(t.accountId)?.name ?: ""),
                cell(s.card(t.cardId.ifEmpty { t.cardPayment })?.name ?: ""),
                cell(t.note),
            ).joinToString(";")
        }
        return "﻿" + head.joinToString(";") + "\r\n" + rows.joinToString("\r\n")
    }
}
