// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Estorno no cartão (ESTORNOS.md): valor devolvido na fatura, que abate a fatura e o gasto da categoria. */
class RefundTest {
    private val today = LocalDate.parse("2026-12-10")
    private fun AppState.ok(o: Outcome): AppState = when (o) { is Outcome.Ok -> o.state; is Outcome.Err -> error("esperava Ok: ${o.message}") }

    /** Cartão que fecha dia 5 e vence dia 12; conta com R$ 1.000. */
    private val base = AppState(
        accounts = listOf(Account("main", "Conta principal", 100000)),
        cards = listOf(Card("nu", "Roxinho", 500000, close = 5, due = 12)),
    )

    private fun draft(value: String, date: LocalDate, refund: Boolean, card: String = "nu", cat: String = "Lazer", desc: String = "Loja") =
        TxDraft(Kind.EXPENSE, desc, value, cat, date, true, "main", card, refund = refund)

    /** Compra de R$ 300 em 01/12 e estorno de R$ 100 em 03/12, os dois na fatura de dezembro. */
    private fun withRefund(): AppState {
        val s = base.ok(Ops.saveTx(base, null, draft("300", LocalDate.parse("2026-12-01"), false), today))
        return s.ok(Ops.saveTx(s, null, draft("100", LocalDate.parse("2026-12-03"), true, desc = "Estorno produto com defeito"), today))
    }

    @Test fun estornoEGravadoComoValorNegativoNoCartao() {
        val s = withRefund()
        val r = s.txs.single { it.isRefund }
        assertEquals(-10000L, r.value)
        assertEquals("nu", r.cardId)
        assertTrue(r.paid && r.isCard && r.isFlow && r.kind == Kind.EXPENSE)
        assertFalse(Ops.canTogglePaid(r))
        assertEquals(1, s.txs.count { it.isRefund })
    }

    @Test fun abateAFaturaEOLimiteUsado() {
        val st = Finance.cardStatus(withRefund(), base.cards[0], today)
        val dec = st.invoices.single { it.ym == YearMonth.of(2026, 12) }
        assertEquals(20000L, dec.total)
        assertEquals(20000L, st.used)
        assertEquals(500000L - 20000L, st.available)
        // o saldo da conta não muda: o estorno volta para a fatura, não para a conta
        assertEquals(100000L, Finance.currentBalance(withRefund()))
        // a pagar no mês = fatura já com o estorno
        assertEquals(20000L, Totals.month(withRefund(), today.ym(), today).toPay)
    }

    @Test fun abateOGastoDaCategoria() {
        val s = withRefund()
        assertEquals(listOf("Lazer" to 20000L), Finance.categoryTotals(s, null, null))
        assertEquals(20000L, Finance.budgetUsage(s, today.ym())["Lazer"])
        assertEquals(Flow(0L, 20000L), Finance.flow(s.txs))
        assertEquals(20000L, SummaryView.categories(s, s.txs).total)
    }

    @Test fun estornoSemCompraDaCategoriaNaoViraGastoNegativo() {
        val s = base.ok(Ops.saveTx(base, null, draft("50", today, true, cat = "Saúde"), today))
        assertTrue(Finance.categoryTotals(s, null, null).isEmpty())
        assertTrue(SummaryView.categories(s, s.txs).all.isEmpty())
        assertNull(SummaryView.cardSpend(s, s.txs, today))
    }

    @Test fun creditoMaiorQueAFaturaPassaParaASeguinte() {
        var s = base.ok(Ops.saveTx(base, null, draft("100", LocalDate.parse("2026-11-01"), false), today)) // fatura de novembro
        s = s.ok(Ops.saveTx(s, null, draft("150", LocalDate.parse("2026-12-02"), true), today))              // estorno na de dezembro
        s = s.ok(Ops.saveTx(s, null, draft("80", LocalDate.parse("2026-12-20"), false), today))              // compra na de janeiro
        val st = Finance.cardStatus(s, base.cards[0], today)
        assertEquals(listOf(10000L, 0L, 0L), st.invoices.map { it.total })
        assertEquals(listOf(YearMonth.of(2026, 11), YearMonth.of(2026, 12), YearMonth.of(2027, 1)), st.invoices.map { it.ym })
        // limite: 100 + 80 − 150 = 30
        assertEquals(3000L, st.used)
    }

    @Test fun validaOEstorno() {
        // sem cartão
        assertIs<Outcome.Err>(Ops.saveTx(base, null, draft("10", today, true, card = ""), today))
        // com parcelas ou repetição
        assertIs<Outcome.Err>(Ops.saveTx(base, null, draft("10", today, true).copy(reps = 3), today))
        assertIs<Outcome.Err>(Ops.saveTx(base, null, draft("10", today, true).copy(recurring = true), today))
        // valor zero continua recusado
        assertIs<Outcome.Err>(Ops.saveTx(base, null, draft("0", today, true), today))
    }

    @Test fun editarLigaEDesligaOEstorno() {
        val s = withRefund()
        val r = s.txs.single { it.isRefund }
        val back = s.ok(Ops.saveTx(s, r.id, draft("120", r.date, true), today))
        assertEquals(-12000L, back.txs.single { it.id == r.id }.value)
        val purchase = back.ok(Ops.saveTx(back, r.id, draft("120", r.date, false), today))
        assertEquals(12000L, purchase.txs.single { it.id == r.id }.value)
        assertTrue(purchase.txs.none { it.isRefund })
    }

    @Test fun backupGuardaOEstornoERecusaNegativoForaDoCartao() {
        val s = withRefund()
        val back = Backup.parse(Backup.toJson(s))
        assertEquals(0, back.dropped.txs)
        assertEquals(s.txs, back.state.txs)
        assertEquals(-10000L, back.state.txs.single { it.isRefund }.value)
        // valor negativo fora do cartão (ou numa receita) não é aceito
        val bad = s.copy(txs = s.txs + Tx("x1", Kind.EXPENSE, -500, today, "Ajuste", "Outros", true, "main") +
            Tx("x2", Kind.INCOME, -500, today, "Ajuste", "Outros", true, "main"))
        assertEquals(2, Backup.parse(Backup.toJson(bad)).dropped.txs)
    }

    @Test fun csvMostraOTipo() {
        assertTrue(Csv.build(withRefund()).contains("\"estorno no cartão\""))
    }

    @Test fun gravacaoPelaRedeMantemOsEstornos() {
        val s = withRefund()
        val web = RemoteSave.forWeb(s)
        assertTrue(web.txs.none { it.isRefund })
        // o navegador devolve os dados sem o estorno (ele não aceita valor negativo): o celular mantém
        val kept = assertIs<Outcome.Ok>(RemoteSave.keepCardRefunds(s, web)).state
        assertEquals(s.txs.toSet(), kept.txs.toSet())
        // o navegador também não altera um estorno
        val r = s.txs.single { it.isRefund }
        val changed = s.copy(txs = s.txs.map { if (it.id == r.id) it.copy(value = 999) else it })
        assertEquals(-10000L, assertIs<Outcome.Ok>(RemoteSave.keepCardRefunds(s, changed)).state.txs.single { it.id == r.id }.value)
        // excluir pelo navegador um cartão que tem estorno é recusado
        assertIs<Outcome.Err>(RemoteSave.keepCardRefunds(s, web.copy(cards = emptyList(), txs = web.txs.filterNot { it.isCard })))
        // sem estornos, nada muda
        assertEquals(Outcome.Ok(base), RemoteSave.keepCardRefunds(base, base))
    }

    @Test fun naoAtrapalhaAssistenteNemSugestoes() {
        val s = withRefund()
        assertFalse(TxForm.descriptionSuggestions(s.txs, Kind.EXPENSE).contains("Estorno produto com defeito"))
    }
}
