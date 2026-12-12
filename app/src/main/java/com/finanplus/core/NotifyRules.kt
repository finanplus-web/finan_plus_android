// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

import java.time.DayOfWeek
import java.time.LocalDate

/**
 * O que entra no aviso diário de vencimentos (NOTIFICACOES.md), conforme as escolhas em
 * Ajustes › Notificações e widget. Regra pura, sem Android, para poder ser testada.
 */
data class NotifyOptions(
    /** contas a pagar que vencem dentro da antecedência */
    val bills: Boolean = true,
    /** contas a pagar já vencidas e não pagas */
    val overdue: Boolean = true,
    /** valores a receber do dia (ou atrasados) */
    val income: Boolean = true,
    /** faturas de cartão fechadas, a pagar */
    val invoices: Boolean = true,
    /** quantos dias antes do vencimento começa a avisar (0 = só no dia) */
    val daysBefore: Int = 2,
    /** dias da semana em que o aviso sai (1 = segunda … 7 = domingo, como [DayOfWeek.getValue]) */
    val weekdays: Set<Int> = ALL_DAYS,
    /** fora dos dias escolhidos, avisa mesmo assim o que vence no próprio dia */
    val dueTodayAnyDay: Boolean = true,
) {
    companion object {
        val ALL_DAYS: Set<Int> = (1..7).toSet()
        val DAYS_BEFORE_OPTIONS = listOf(0, 1, 2, 3, 5, 7)
    }
}

object NotifyRules {
    fun select(s: AppState, today: LocalDate, o: NotifyOptions): List<Reminder> {
        val all = Finance.reminders(s, today, o.daysBefore.toLong().coerceAtLeast(0)).filter {
            when (it.type) {
                ReminderType.BILL_DUE -> o.bills
                ReminderType.BILL_OVERDUE -> o.overdue
                ReminderType.INCOME_DUE -> o.income
                ReminderType.INVOICE_DUE -> o.invoices
            }
        }
        if (today.dayOfWeek.value in o.weekdays) return all
        return if (o.dueTodayAnyDay) all.filter { it.date == today } else emptyList()
    }

    private val short = mapOf(1 to "Seg", 2 to "Ter", 3 to "Qua", 4 to "Qui", 5 to "Sex", 6 to "Sáb", 7 to "Dom")
    fun dayShort(d: Int): String = short.getValue(d)

    /** "Todos os dias", "Dias úteis", "Fins de semana", "Seg, Qua, Sex" ou "Nenhum dia". */
    fun daysLabel(days: Set<Int>): String = when (days) {
        NotifyOptions.ALL_DAYS -> "Todos os dias"
        (1..5).toSet() -> "Dias úteis"
        setOf(6, 7) -> "Fins de semana"
        emptySet<Int>() -> "Nenhum dia"
        else -> days.sorted().joinToString(", ") { dayShort(it) }
    }

    fun daysBeforeLabel(n: Int): String = when (n) {
        0 -> "Só no dia do vencimento"
        1 -> "1 dia antes"
        else -> "$n dias antes"
    }
}
