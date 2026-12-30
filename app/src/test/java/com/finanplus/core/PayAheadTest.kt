// Finan+ — Copyright (C) 2026 bezkyn
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Adiantar fatura (ADIANTAR-FATURA.md): o pagamento fica na fatura escolhida. */
class PayAheadTest {
    private val today = LocalDate.parse("2026-12-30")
    private val jan = YearMonth.of(2027, 1)
    private val feb = YearMonth.of(2027, 2)
    private fun ok(o: Outcome): AppState = when (o) { is Outcome.Ok -> o.state; is Outcome.Err -> error("esperava Ok: ${o.message}") }

    /** Fecha dia 5, vence dia 12. Nada em janeiro; R$ 240 em fevereiro. */
    private val empty = AppState(accounts = listOf(Account("main", "Conta principal", 100000)), cards = listOf(Card("c", "Roxinho", 400000, close = 5, due = 12)))
    private fun buy(s: AppState, value: String, ym: YearMonth) =
        ok(Ops.saveTx(s, null, TxDraft(Kind.EXPENSE, "Compra", value, "Lazer", today, true, "main", "c", invoice = ym, invoiceSet = true), today))
    private val base = buy(empty, "240", feb)
    private fun pay(s: AppState, value: String, ym: YearMonth?) = ok(Ops.payInvoice(s, "c", value, "main", today, ym))
    private fun st(s: AppState) = Finance.cardStatus(s, s.cards[0], today)
    private fun open(s: AppState, ym: YearMonth) = st(s).invoices.single { it.ym == ym }.open

    @Test fun compraNovaNaoReabreAFaturaAdiantada() {
        val s = buy(pay(base, "240", feb), "89,90", jan)
        assertEquals(8990, open(s, jan)); assertEquals(0, open(s, feb))
        assertEquals(jan, st(s).current!!.ym)
        // sem escolher a fatura, como era antes: janeiro fica pago e fevereiro reabre
        val old = buy(pay(base, "240", null), "89,90", jan)
        assertEquals(0, open(old, jan)); assertEquals(8990, open(old, feb))
        // o limite e o saldo são iguais nos dois casos
        assertEquals(st(old).used, st(s).used); assertEquals(Finance.accountBalance(old, old.accounts[0]), Finance.accountBalance(s, s.accounts[0]))
    }

    @Test fun adiantarTiraDaContaELiberaOLimite() {
        val s = pay(base, "240", feb)
        assertEquals(76000, Finance.accountBalance(s, s.accounts[0])); assertEquals(400000, st(s).available); assertNull(st(s).current)
        // compra que entra na fatura já adiantada: só ela fica em aberto
        assertEquals(5000, open(buy(s, "50", feb), feb))
    }

    @Test fun outroValorDeixaORestoNaMesmaFatura() {
        val s = pay(buy(base, "100", jan), "90", feb)
        assertEquals(10000, open(s, jan)); assertEquals(15000, open(s, feb))
        assertEquals(LocalDate.of(2027, 2, 12), st(s).invoices.last().due)
    }

    @Test fun oQueSobraAbateAMaisAntiga() {
        val s = pay(buy(base, "100", jan), "300", feb)
        assertEquals(4000, open(s, jan)); assertEquals(0, open(s, feb))
        assertEquals(26000, st(pay(base, "500", feb)).credit)
    }

    @Test fun pagamentoAntigoUsaOQueSobraDaFaturaEscolhida() {
        val s = pay(pay(buy(base, "100", jan), "240", feb), "60", null)
        assertEquals(4000, open(s, jan)); assertEquals(0, open(s, feb))
    }

    @Test fun previaBateComOPagamento() {
        val p = Finance.payPreview(base, base.cards[0], feb, 9000, today)
        val s = pay(base, "90", feb)
        assertEquals(st(s).available, p.available); assertEquals(open(s, feb), p.open)
    }

    @Test fun dataSoQuandoUmPagamentoCobreTudo() {
        val inv = { s: AppState -> st(s).invoices.single() }
        val one = pay(base, "240", feb)
        assertEquals(today, Finance.paidOn(one, one.cards[0], inv(one)))
        val two = pay(pay(base, "100", feb), "140", feb)
        assertNull(Finance.paidOn(two, two.cards[0], inv(two)))
        val old = pay(base, "240", null)
        assertNull(Finance.paidOn(old, old.cards[0], inv(old)))
    }

    @Test fun editarTrocaAFaturaOuVoltaParaAutomatica() {
        val s = pay(buy(base, "100", jan), "100", feb)
        val t = s.txs.last()
        val d = TxDraft(Kind.EXPENSE, t.desc, "100", t.category, today, true, "main")
        assertEquals(feb, ok(Ops.saveTx(s, t.id, d, today)).txs.last().invoice) // quem não escolhe não mexe
        val moved = ok(Ops.saveTx(s, t.id, d.copy(invoice = jan, invoiceSet = true), today))
        assertEquals(0, open(moved, jan)); assertEquals(24000, open(moved, feb))
        assertNull(ok(Ops.saveTx(s, t.id, d.copy(invoiceSet = true), today)).txs.last().invoice)
    }

    @Test fun backupGuardaAEscolhaEOAntigoContinuaIgual() {
        val s = pay(base, "240", feb)
        val json = Backup.toJson(s)
        assertTrue(json.contains("\"2027-02\"")); assertEquals(s, Backup.parse(json).state)
        val old = pay(empty.copy(txs = listOf(Tx("a", Kind.EXPENSE, 24000, today, "Compra", "Lazer", true, "main", cardId = "c"))), "240", null)
        assertFalse(Backup.toJson(old).contains("\"invoice\"")); assertEquals(old, Backup.parse(Backup.toJson(old)).state)
    }

    @Test fun webAntigoNaoApagaAEscolha() {
        val s = pay(base, "240", feb)
        val web = s.copy(txs = s.txs.map { if (it.cardPayment.isNotEmpty()) it.copy(invoice = null, value = 20000) else it })
        val kept = RemoteSave.keepPaymentInvoices(s, web, hasField = false).txs.last()
        assertEquals(feb, kept.invoice); assertEquals(20000, kept.value)
        // o web novo avisa que conhece a escolha: tirar a fatura lá vale
        assertEquals(web, RemoteSave.keepPaymentInvoices(s, web, hasField = true))
    }

    @Test fun anteciparParcelasPagaAFaturaAberta() {
        // dezembro ainda em aberto: o pagamento das antecipadas não pode ir para lá
        var s = buy(empty, "70", YearMonth.of(2026, 12))
        s = ok(Ops.saveTx(s, null, TxDraft(Kind.EXPENSE, "Notebook", "1000", "Lazer", today, true, "main", "c", 10), today))
        val a = ok(Ops.anticipateParcels(s, s.txs.first { it.parcelN == 1 }.id, 2, "", today, payNow = true, accountId = "main"))
        assertEquals(jan, a.txs.last { it.cardPayment == "c" }.invoice)
        assertEquals(7000, open(a, YearMonth.of(2026, 12))); assertEquals(10000, open(a, jan))
    }
}
