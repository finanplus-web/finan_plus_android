// Finan+ — Copyright (C) 2026 bezkyn
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * O que os widgets mostram (WIDGETS.md), já em texto. Nenhuma conta nova: o saldo, o previsto e o "Falta pagar" são os
 * do Início ([Finance.homeView] e [Totals]), as contas são as de "Próximos vencimentos" ([HomeAdvice.upcoming]), e
 * fatura e limites são os de Meu dinheiro ([MoneyView]).
 *
 * Com os valores ocultos ([hidden]) nada aqui leva valor, porcentagem nem título de conta, meta ou cartão: o widget
 * aparece na tela inicial, fora do bloqueio do app.
 */
data class WidgetView(
    val hidden: Boolean,
    val balance: String,
    val forecast: String,
    /** "31/03" */
    val monthEnd: String,
    val income: String,
    val expense: String,
    val monthName: String,
    val toPay: String,
    val bills: List<Bill>,
    val invoice: Block?,
    val goal: Block?,
    val limits: Limits?,
) {
    /** [whenShort] = "Em 2 dias"; [whenFull] = "Vence 14/03" */
    data class Bill(val title: String, val amount: String, val whenShort: String, val whenFull: String, val overdue: Boolean, val category: String, val invoice: Boolean)
    /** fatura ou meta: um valor com anel. [pct] nulo = sem porcentagem para mostrar */
    data class Block(val id: String, val title: String, val amount: String, val support: String, val pct: Int?)
    data class LimitRow(val category: String, val left: String, val pct: Int, val over: Boolean)
    data class Limits(val free: String, val over: Boolean, val rows: List<LimitRow>)

    companion object {
        const val HIDDEN = "R$ ••••"
        const val MAX_ROWS = 8

        fun of(s: AppState, today: LocalDate, show: Boolean): WidgetView {
            fun money(c: Cents) = if (show) Money.format(c) else HIDDEN
            val home = Finance.homeView(s)
            val ym = today.ym()
            val month = Totals.month(home, ym, today)
            val flow = Finance.monthFlow(s, ym)
            return WidgetView(
                hidden = !show,
                balance = money(Finance.currentBalance(home)),
                forecast = money(month.closing),
                monthEnd = MoneyView.dm(ym.atEndOfMonth()),
                income = money(flow.income),
                expense = money(flow.expense),
                monthName = MonthCalendar.monthName(ym),
                toPay = money(month.toPay),
                bills = HomeAdvice.upcoming(s, today, MAX_ROWS).flatMap { it.items }.map { bill(it, today, show) },
                invoice = invoice(s, today, show),
                goal = goal(s, show),
                limits = limits(s, today, show),
            )
        }

        private fun bill(d: Due, today: LocalDate, show: Boolean): Bill {
            val overdue = d.date.isBefore(today)
            return Bill(
                title = if (show) d.title else if (d.invoice) "Fatura" else "Conta a pagar",
                amount = if (show) Money.format(d.amount) else HIDDEN,
                whenShort = whenShort(d.date, today),
                whenFull = (if (overdue) "Venceu " else "Vence ") + MoneyView.dm(d.date),
                overdue = overdue,
                category = if (show || d.invoice) d.category else "",
                invoice = d.invoice,
            )
        }

        /** "Atrasada", "Hoje", "Amanhã", "Em 2 dias" (até 7), "Dia 20" (neste mês) ou "05/04". */
        fun whenShort(d: LocalDate, today: LocalDate): String {
            val n = ChronoUnit.DAYS.between(today, d)
            return when {
                n < 0 -> "Atrasada"
                n == 0L -> "Hoje"
                n == 1L -> "Amanhã"
                n <= 7 -> "Em $n dias"
                d.ym() == today.ym() -> "Dia ${d.dayOfMonth}"
                else -> MoneyView.dm(d)
            }
        }

        /** A fatura que vence primeiro. null = recurso desligado ou nenhuma fatura em aberto. */
        private fun invoice(s: AppState, today: LocalDate, show: Boolean): Block? {
            if (!Features.visible(s, Feature.CARDS)) return null
            val r = MoneyView.cards(s, today).firstOrNull { it.invoice != null } ?: return null
            val due = r.invoice!!.due
            return Block(
                id = r.card.id,
                title = if (show) "Fatura ${r.card.name}" else "Fatura",
                amount = if (show) Money.format(r.open) else HIDDEN,
                support = (if (due.isBefore(today)) "Venceu " else "Vence ") + MoneyView.dm(due),
                pct = if (show && r.card.limit > 0) r.pct else null,
            )
        }

        /** A primeira meta que ainda não foi completada, na ordem da lista; com todas completas, a primeira. */
        private fun goal(s: AppState, show: Boolean): Block? {
            if (!Features.visible(s, Feature.GOALS)) return null
            val g = s.goals.firstOrNull { it.saved < it.target } ?: s.goals.firstOrNull() ?: return null
            return Block(
                id = g.id,
                title = if (show) g.name else "Meta",
                amount = if (show) Money.format(g.saved) else HIDDEN,
                support = when { !show -> "guardados"; g.saved >= g.target -> "meta completa"; else -> "de ${Money.format(g.target)}" },
                pct = if (show && g.target > 0) MoneyView.pct(g.saved, g.target).coerceAtMost(100) else null,
            )
        }

        /** Os limites mais apertados primeiro. */
        private fun limits(s: AppState, today: LocalDate, show: Boolean): Limits? {
            if (!Features.visible(s, Feature.LIMITS) || s.limits.isEmpty()) return null
            val free = MoneyView.limitsTotal(s, today).free
            if (!show) return Limits(HIDDEN, false, emptyList())
            val usage = Finance.budgetUsage(s, today.ym())
            val rows = s.limits.filter { it.value > 0 }.map { (c, l) ->
                val used = usage[c] ?: 0L
                LimitRow(c, Money.format(if (used > l) used - l else l - used), MoneyView.pct(used, l), used > l)
            }.sortedByDescending { it.pct }.take(MAX_ROWS)
            return Limits(Money.format(if (free < 0) -free else free), free < 0, rows)
        }
    }
}
