// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/** Antecipar parcelas de uma compra no cartão (ANTECIPAR.md, issue #76). */
class AnticipateTest {
    private val today = LocalDate.parse("2026-12-23")
    private fun AppState.ok(o: Outcome): AppState = when (o) { is Outcome.Ok -> o.state; is Outcome.Err -> error("esperava Ok: ${o.message}") }

    /** Cartão que fecha dia 5 e vence dia 12; compra de R$ 1.000 em 10x feita em 10/10/2026. */
    private val base = AppState(
        accounts = listOf(Account("main", "Conta principal", 100000)),
        cards = listOf(Card("nu", "Roxinho", 500000, close = 5, due = 12)),
    )
    private fun bought(): AppState = base.ok(Ops.saveTx(base, null,
        TxDraft(Kind.EXPENSE, "Notebook", "1000", "Eletrônicos", LocalDate.parse("2026-10-10"), true, "main", "nu", 10), today))
    private fun firstId(s: AppState) = s.txs.first { it.parcelN == 1 }.id

    @Test fun parcelasFuturasSaoAsDepoisDaFaturaAberta() {
        val s = bought()
        // hoje (23/12) a fatura aberta é a de janeiro; parcelas 1 a 3 já estão em nov, dez e jan
        val f = Ops.futureParcels(s, firstId(s), today)
        assertEquals((4..10).toList(), f.map { it.parcelN })
    }

    @Test fun antecipaAsUltimasEOdescontoEntraComoEstorno() {
        val s0 = bought()
        val s = s0.ok(Ops.anticipateParcels(s0, firstId(s0), 3, "8,50", today))
        val card = s.cards[0]
        // as parcelas 8, 9 e 10 foram para hoje, na fatura aberta (janeiro)
        val moved = s.txs.filter { it.parcelN in 8..10 }
        assertTrue(moved.all { it.date == today })
        assertTrue(moved.all { Finance.invoiceYm(card, it.date) == YearMonth.of(2027, 1) })
        // as 4 a 7 continuam onde estavam
        assertEquals(LocalDate.parse("2027-04-10"), s.txs.single { it.parcelN == 7 }.date)
        // o desconto: estorno no mesmo cartão e categoria, na data de hoje
        val r = s.txs.single { it.isRefund }
        assertEquals(-850L, r.value)
        assertEquals("nu", r.cardId)
        assertEquals("Eletrônicos", r.category)
        assertEquals(today, r.date)
        assertEquals("Desconto da antecipação · Notebook", r.desc)
        // fatura de janeiro: parcela 3 + 3 antecipadas − desconto
        val st = Finance.cardStatus(s, card, today)
        assertEquals(4 * 10000L - 850L, st.invoices.single { it.ym == YearMonth.of(2027, 1) }.total)
        // a compra custou o total menos o desconto
        assertEquals(100000L - 850L, s.txs.filter { it.isCard }.sumOf { it.value })
        // depois de antecipar, sobram 4 parcelas futuras
        assertEquals(4, Ops.futureParcels(s, firstId(s), today).size)
    }

    @Test fun pagarAgoraTiraDaContaEDevolveOLimite() {
        val s0 = bought()
        val before = Finance.cardStatus(s0, s0.cards[0], today)
        val s = s0.ok(Ops.anticipateParcels(s0, firstId(s0), 3, "8,50", today, payNow = true, accountId = "main"))
        // R$ 300 das 3 parcelas − R$ 8,50 de desconto saem da conta hoje
        val pay = s.txs.single { it.cardPayment == "nu" }
        assertEquals(30000L - 850L, pay.value)
        assertEquals(today, pay.date)
        assertEquals("Antecipação · Notebook", pay.desc)
        assertEquals(100000L - 30000L + 850L, Finance.currentBalance(s))
        // o limite volta: o usado cai o valor das 3 parcelas
        val after = Finance.cardStatus(s, s.cards[0], today)
        assertEquals(before.used - 30000L, after.used)
        // e as parcelas aparecem como antecipadas, com o sufixo no fim
        assertEquals("Antecipada · Notebook (10/10)", s.txs.single { it.parcelN == 10 }.desc)
        assertEquals("Notebook", Debts.baseName(s.txs.single { it.parcelN == 9 }.desc).removePrefix(Ops.ANTICIPATED))
    }

    @Test fun semPagarAgoraOSaldoNaoMuda() {
        val s0 = bought()
        val s = s0.ok(Ops.anticipateParcels(s0, firstId(s0), 3, "", today, payNow = false))
        assertTrue(s.txs.none { it.cardPayment.isNotEmpty() })
        assertEquals(100000L, Finance.currentBalance(s))
    }

    @Test fun semDescontoSoMudaAsParcelas() {
        val s0 = bought()
        val s = s0.ok(Ops.anticipateParcels(s0, firstId(s0), 7, "", today))
        assertTrue(s.txs.none { it.isRefund })
        assertEquals(0, Ops.futureParcels(s, firstId(s), today).size)
        assertEquals(s0.txs.size, s.txs.size)
    }

    @Test fun recusaQuantidadeEDescontoInvalidos() {
        val s = bought(); val id = firstId(s)
        assertIs<Outcome.Err>(Ops.anticipateParcels(s, id, 0, "", today))
        assertIs<Outcome.Err>(Ops.anticipateParcels(s, id, 8, "", today))
        assertIs<Outcome.Err>(Ops.anticipateParcels(s, id, 2, "200", today))      // maior que as 2 parcelas
        assertIs<Outcome.Err>(Ops.anticipateParcels(s, id, 2, "abc", today))
    }

    @Test fun soValeCompraParceladaNoCartao() {
        val s = base.ok(Ops.saveTx(base, null,
            TxDraft(Kind.EXPENSE, "Curso", "600", "Educação", LocalDate.parse("2026-12-01"), false, "main", "", 6), today))
        assertTrue(Ops.futureParcels(s, s.txs.first().id, today).isEmpty())
    }
}
