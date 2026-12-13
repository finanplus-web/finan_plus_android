// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

import org.junit.Test
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class FirstSetupTest {
    private val today = LocalDate.of(2026, 12, 13)
    private val empty = AppState()

    private fun bills(vararg on: Pair<String, Pair<String, Int>>) = FirstSetup.SUGGESTED.map { b ->
        val v = on.toMap()[b.name]
        if (v == null) b else b.copy(on = true, value = v.first, day = v.second)
    }

    @Test fun semRespostasNadaMuda() {
        val s = assertIs<Outcome.Ok>(FirstSetup.apply(empty, FirstSetup.Draft(), today)).state
        assertEquals(0L, s.accounts[0].initial)
        assertTrue(s.recurring.isEmpty())
        assertEquals(0L, FirstSetup.preview(empty, FirstSetup.Draft(), today))
    }

    @Test fun saldoSalarioEContasMontamOMes() {
        val d = FirstSetup.Draft(
            balance = "1.250,00", salary = "3.000,00", salaryDay = 5,
            bills = bills("Aluguel" to ("900" to 10), "Internet" to ("99,90" to 20)),
        )
        val s = assertIs<Outcome.Ok>(FirstSetup.apply(empty, d, today)).state
        assertEquals(125_000L, s.accounts[0].initial)
        assertEquals(listOf("Salário", "Aluguel", "Internet"), s.recurring.map { it.desc })
        assertEquals("Salário", s.recurring[0].category)
        assertEquals("Moradia", s.recurring[1].category)
        // salário (dia 5) e aluguel (dia 10) já caíram: estão no saldo de hoje e só voltam em janeiro;
        // a internet (dia 20) ainda vai cair neste mês e fica pendente
        assertEquals(listOf("Internet"), s.txs.map { it.desc })
        assertEquals(LocalDate.of(2026, 12, 20), s.txs[0].date)
        assertEquals(false, s.txs[0].paid)
        assertEquals(125_000L - 9_990L, FirstSetup.preview(empty, d, today))
    }

    @Test fun salarioQueAindaVaiCairEntraNaPrevisao() {
        val d = FirstSetup.Draft(balance = "200", salary = "3000", salaryDay = 15)
        assertEquals(20_000L + 300_000L, FirstSetup.preview(empty, d, today))
    }

    @Test fun contaMarcadaSemValorEhErroMasNaoQuebraAPrevia() {
        val d = FirstSetup.Draft(balance = "100", bills = FirstSetup.SUGGESTED.map { if (it.name == "Luz") it.copy(on = true) else it })
        assertIs<Outcome.Err>(FirstSetup.apply(empty, d, today))
        assertEquals(10_000L, FirstSetup.preview(empty, d, today))
    }

    @Test fun saldoInvalidoEhErro() {
        assertIs<Outcome.Err>(FirstSetup.apply(empty, FirstSetup.Draft(balance = "abc"), today))
        assertEquals(null, FirstSetup.preview(empty, FirstSetup.Draft(balance = "abc"), today))
    }

    @Test fun contaNovaSemNomeEhErro() {
        val d = FirstSetup.Draft(bills = FirstSetup.SUGGESTED + FirstSetup.Bill("", "Outros", "50", 5, on = true))
        assertIs<Outcome.Err>(FirstSetup.apply(empty, d, today))
    }
}
