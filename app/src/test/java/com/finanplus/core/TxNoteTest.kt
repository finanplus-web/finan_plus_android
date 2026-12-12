// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

import org.junit.Test
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Anotações dos lançamentos (criadas no Finan+ web): o app Android guarda e devolve, sem perder. */
class TxNoteTest {
    private val d = LocalDate.of(2026, 12, 12)
    private fun state(note: String) = AppState(txs = listOf(Tx("t1", Kind.EXPENSE, 1990, d, "Mercado", "Mercado", true, "main", note = note)))

    @Test fun anotacaoPassaPeloBackup() {
        val json = Backup.toJson(state("Comprar de novo em janeiro\nlevar sacola"))
        assertEquals("Comprar de novo em janeiro\nlevar sacola", Backup.parse(json).state.txs.single().note)
    }

    @Test fun semAnotacaoNaoEscreveOCampo() {
        assertFalse(Backup.toJson(state("")).contains("\"note\""))
    }

    @Test fun limpaComoOWeb() {
        assertEquals("a\nb", Tx.cleanNote("  a\r\nb  "))
        assertEquals("", Tx.cleanNote(42))
        assertEquals("", Tx.cleanNote(null))
        assertEquals(Tx.NOTE_MAX, Tx.cleanNote("x".repeat(5000)).length)
        // emoji conta como um caractere e nunca é cortado ao meio
        assertEquals(Tx.NOTE_MAX * 2, Tx.cleanNote("😀".repeat(1500)).length)
    }

    @Test fun editarNoCelularMantemAAnotacao() {
        val s = state("guardar nota fiscal")
        val r = Ops.saveTx(s, "t1", TxDraft(kind = Kind.EXPENSE, value = "25,00", desc = "Mercado", category = "Mercado", date = d, paid = true, accountId = "main"), d)
        assertEquals("guardar nota fiscal", (r as Outcome.Ok).state.txs.single().note)
    }

    @Test fun novoLancamentoComAnotacao() {
        val r = Ops.saveTx(AppState(), null, TxDraft(kind = Kind.EXPENSE, value = "10,00", desc = "Loja", category = "Outros", date = d, paid = true, accountId = "main", reps = 3, note = "  troca até 20/12\r\n"), d)
        val txs = (r as Outcome.Ok).state.txs
        assertEquals(3, txs.size)
        assertTrue(txs.all { it.note == "troca até 20/12" })
    }

    @Test fun editarPodeApagarAAnotacao() {
        val r = Ops.saveTx(state("antiga"), "t1", TxDraft(kind = Kind.EXPENSE, value = "19,90", desc = "Mercado", category = "Mercado", date = d, paid = true, accountId = "main", note = ""), d)
        assertEquals("", (r as Outcome.Ok).state.txs.single().note)
    }

    @Test fun csvTemAnotacoes() {
        val csv = Csv.build(state("ver garantia"))
        assertTrue(csv.lines().first().endsWith(";anotacoes"))
        assertTrue(csv.contains("\"ver garantia\""))
    }
}
