// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Fatura escolhida à mão para uma compra no cartão (FATURA-DA-COMPRA.md, issue do fechamento que varia). */
class InvoicePickTest {
    private val today = LocalDate.parse("2026-12-20")
    private val dec = YearMonth.of(2026, 12)
    private val jan = YearMonth.of(2027, 1)
    private fun Outcome.state(): AppState = when (this) { is Outcome.Ok -> state; is Outcome.Err -> error("esperava Ok: $message") }

    // fecha dia 18, vence dia 25 (o caso da issue)
    private val base = AppState(cards = listOf(Card("c", "Roxinho", 500000, close = 18, due = 25)))
    private fun buy(day: Int, value: String = "100", reps: Int = 1, invoice: YearMonth? = null) = TxDraft(
        Kind.EXPENSE, "Mercado", value, "Alimentação", LocalDate.of(2026, 12, day), true, "main", "c", reps = reps,
        invoice = invoice, invoiceSet = invoice != null,
    )

    @Test fun semEscolhaContinuaPelaData() {
        val s = Ops.saveTx(base, null, buy(17), today).state()
        val t = s.txs.single()
        assertNull(t.invoice)
        assertEquals(dec, Finance.txInvoiceYm(s.cards[0], t))
    }

    @Test fun compraAntesDoFechamentoVaiParaJaneiro() {
        val s = Ops.saveTx(base, null, buy(17, invoice = jan), today).state()
        val t = s.txs.single()
        assertEquals(jan, t.invoice)
        assertEquals(LocalDate.of(2026, 12, 17), t.date) // a data da compra não muda
        val st = Finance.cardStatus(s, s.cards[0], today)
        assertEquals(listOf(jan), st.invoices.map { it.ym })
        assertEquals(LocalDate.of(2027, 1, 25), st.invoices[0].due)
    }

    @Test fun escolherAAutomaticaNaoGravaNada() {
        val s = Ops.saveTx(base, null, buy(17, invoice = dec), today).state()
        assertNull(s.txs.single().invoice)
    }

    @Test fun parceladaSegueUmaPorMes() {
        val s = Ops.saveTx(base, null, buy(17, "300", reps = 3, invoice = jan), today).state()
        val c = s.cards[0]
        assertEquals(listOf(jan, jan.plusMonths(1), jan.plusMonths(2)), s.txs.sortedBy { it.parcelN }.map { Finance.txInvoiceYm(c, it) })
    }

    @Test fun moverParaASeguinteEVoltar() {
        var s = Ops.saveTx(base, null, buy(15, "200"), today).state()
        val id = s.txs.single().id
        s = Ops.moveInvoice(s, id, 1).state()
        assertEquals(jan, s.txs.single().invoice)
        s = Ops.moveInvoice(s, id, -1).state()
        // voltou para a da data: fica automática de novo
        assertNull(s.txs.single().invoice)
    }

    @Test fun moverUmaParcelaLevaAsSeguintes() {
        var s = Ops.saveTx(base, null, buy(16, "300", reps = 3), today).state()
        val c = s.cards[0]
        val second = s.txs.first { it.parcelN == 2 }
        s = Ops.moveInvoice(s, second.id, 1).state()
        val byN = s.txs.associateBy { it.parcelN }
        assertEquals(dec, Finance.txInvoiceYm(c, byN.getValue(1)))
        assertEquals(jan.plusMonths(1), Finance.txInvoiceYm(c, byN.getValue(2)))
        assertEquals(jan.plusMonths(2), Finance.txInvoiceYm(c, byN.getValue(3)))
    }

    @Test fun editarSemMexerNaFaturaMantemAEscolha() {
        var s = Ops.saveTx(base, null, buy(17, invoice = jan), today).state()
        val id = s.txs.single().id
        s = Ops.saveTx(s, id, buy(17, "120"), today).state()
        assertEquals(jan, s.txs.single().invoice)
        // "Usar automático" na edição
        s = Ops.saveTx(s, id, buy(17, "120").copy(invoice = null, invoiceSet = true), today).state()
        assertNull(s.txs.single().invoice)
    }

    @Test fun editarParcelaParaOutraFaturaLevaAsSeguintes() {
        var s = Ops.saveTx(base, null, buy(16, "300", reps = 3), today).state()
        val c = s.cards[0]
        val first = s.txs.first { it.parcelN == 1 }
        s = Ops.saveTx(s, first.id, buy(16, "100").copy(invoice = jan, invoiceSet = true), today).state()
        assertEquals(listOf(jan, jan.plusMonths(1), jan.plusMonths(2)), s.txs.sortedBy { it.parcelN }.map { Finance.txInvoiceYm(c, it) })
    }

    @Test fun backupLevaAFatura() {
        val s = Ops.saveTx(base, null, buy(17, invoice = jan), today).state()
        val json = Backup.toJson(s)
        assert("\"invoice\":\"2027-01\"" in json) { json }
        val back = Backup.parse(json).state
        assertEquals(jan, back.txs.single().invoice)
    }

    @Test fun anteciparVoltaParaAFaturaAberta() {
        var s = Ops.saveTx(base, null, buy(10, "300", reps = 3, invoice = jan), today).state()
        val last = s.txs.first { it.parcelN == 3 }
        s = Ops.anticipateParcels(s, last.id, 1, "", today).state()
        assertNull(s.txs.first { it.parcelN == 3 }.invoice)
    }
}
