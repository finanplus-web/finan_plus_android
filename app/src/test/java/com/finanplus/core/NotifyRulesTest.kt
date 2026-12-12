// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

import org.junit.Test
import java.time.LocalDate
import kotlin.test.assertEquals

class NotifyRulesTest {
    private fun d(s: String) = LocalDate.parse(s)
    private fun tx(id: String, kind: Kind, date: String) = Tx(id, kind, 1000, d(date), id, "Outros", false, "main")

    // 2026-12-14 é segunda-feira
    private val today = d("2026-12-14")
    private val s = AppState(txs = listOf(
        tx("atrasada", Kind.EXPENSE, "2026-12-10"),
        tx("hoje", Kind.EXPENSE, "2026-12-14"),
        tx("amanha", Kind.EXPENSE, "2026-12-15"),
        tx("em5", Kind.EXPENSE, "2026-12-19"),
        tx("receita", Kind.INCOME, "2026-12-14"),
    ))
    private fun ids(o: NotifyOptions, day: LocalDate = today) = NotifyRules.select(s, day, o).map { it.refId }

    @Test fun padraoIgualAoAvisoDeAntes() {
        assertEquals(Finance.reminders(s, today).map { it.refId }, ids(NotifyOptions()))
    }

    @Test fun antecedencia() {
        assertEquals(listOf("atrasada", "hoje", "receita"), ids(NotifyOptions(daysBefore = 0)))
        assertEquals(listOf("atrasada", "hoje", "receita", "amanha", "em5"), ids(NotifyOptions(daysBefore = 5)))
    }

    @Test fun tipos() {
        assertEquals(listOf("hoje", "amanha"), ids(NotifyOptions(overdue = false, income = false)))
        assertEquals(listOf("atrasada", "receita"), ids(NotifyOptions(bills = false)))
    }

    @Test fun diasDaSemana() {
        val soFimDeSemana = NotifyOptions(weekdays = setOf(6, 7))
        // segunda fora dos dias: só o que vence hoje
        assertEquals(listOf("hoje", "receita"), ids(soFimDeSemana))
        assertEquals(emptyList(), ids(soFimDeSemana.copy(dueTodayAnyDay = false)))
        // sábado está nos dias: aviso completo
        assertEquals(listOf("atrasada", "hoje", "amanha", "em5", "receita").size, ids(soFimDeSemana, d("2026-12-19")).size)
    }

    @Test fun rotulos() {
        assertEquals("Todos os dias", NotifyRules.daysLabel(NotifyOptions.ALL_DAYS))
        assertEquals("Dias úteis", NotifyRules.daysLabel((1..5).toSet()))
        assertEquals("Seg, Qua, Sex", NotifyRules.daysLabel(setOf(5, 1, 3)))
        assertEquals("Só no dia do vencimento", NotifyRules.daysBeforeLabel(0))
        assertEquals("3 dias antes", NotifyRules.daysBeforeLabel(3))
    }
}
