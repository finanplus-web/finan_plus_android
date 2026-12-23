// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

import org.junit.Test
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** Conta isolada do Saldo atual do Início (SALDO-ISOLADO.md). */
class IsolatedAccountTest {
    private val today = LocalDate.parse("2026-12-23")
    private fun AppState.ok(o: Outcome): AppState = when (o) { is Outcome.Ok -> o.state; is Outcome.Err -> error("esperava Ok: ${o.message}") }

    private val base = AppState(
        accounts = listOf(Account("main", "Conta principal", 98000), Account("res", "Reserva", 200000, inTotal = false)),
        cards = listOf(Card("nu", "Roxinho", 500000, close = 5, due = 12)),
    )

    @Test fun inicioSomaSoAsContasQueContam() {
        val v = Finance.homeView(base)
        assertEquals(98000L, Finance.currentBalance(v))
        assertEquals(200000L, Finance.isolatedBalance(base))
        // o total de todas as contas continua o mesmo
        assertEquals(298000L, Finance.currentBalance(base))
    }

    @Test fun lancamentosDaContaIsoladaNaoMexemNoInicio() {
        val s = base.copy(txs = listOf(
            Tx("a", Kind.EXPENSE, 5000, today.plusDays(2), "Aluguel do cofre", "Outros", false, "res", ""), // pendente na reserva
            Tx("b", Kind.EXPENSE, 3000, today.plusDays(3), "Mercado", "Alimentação", false, "main", ""),
        ))
        val v = Finance.homeView(s)
        val end = today.withDayOfMonth(31)
        // o previsto do Início só desconta o pendente da conta que conta
        assertEquals(98000L - 3000L, Finance.futureBalance(v, end, today))
    }

    @Test fun transferirParaAReservaTiraDoSaldoAtual() {
        val s = base.ok(Ops.saveTransfer(base, null, "main", "res", "100", today, "", today))
        assertEquals(98000L - 10000L, Finance.currentBalance(Finance.homeView(s)))
        assertEquals(210000L, Finance.isolatedBalance(s))
    }

    @Test fun pagamentoDeFaturaPelaReservaContinuaPago() {
        val s0 = base.ok(Ops.saveTx(base, null, TxDraft(Kind.EXPENSE, "Fone", "100", "Eletrônicos", LocalDate.parse("2026-12-01"), true, "main", "nu", 1), today))
        val s = s0.ok(Ops.payInvoice(s0, "nu", "100", "res", today))
        // a fatura paga pela reserva não reaparece como em aberto no Início
        val v = Finance.homeView(s)
        assertEquals(0L, Finance.cardStatus(v, v.cards[0], today).invoices.sumOf { it.open })
        assertEquals(98000L, Finance.currentBalance(v))
    }

    @Test fun ligarDeNovoVoltaASomar() {
        val s = base.ok(Ops.saveAccount(base, "res", "Reserva", "2.000,00", inTotal = true))
        assertSame(s, Finance.homeView(s))
        assertEquals(298000L, Finance.currentBalance(Finance.homeView(s)))
        assertEquals(s.txs, base.txs)
    }

    @Test fun peloMenosUmaContaPrecisaContar() {
        assertIs<Outcome.Err>(Ops.saveAccount(base, "main", "Conta principal", "980", inTotal = false))
    }

    @Test fun backupGuardaAOpcao() {
        val json = Backup.toJson(base)
        assertTrue(Regex("\"inTotal\"\\s*:\\s*false").containsMatchIn(json))
        val back = Backup.parse(json).state
        assertFalse(back.accounts.single { it.name == "Reserva" }.inTotal)
        assertTrue(back.accounts.single { it.name == "Conta principal" }.inTotal)
    }
}
