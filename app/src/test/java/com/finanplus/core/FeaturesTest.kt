// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

import org.junit.Test
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Recursos opcionais (RECURSOS.md): ocultar só esconde da tela, não apaga nem muda contas. */
class FeaturesTest {
    private val today = LocalDate.parse("2026-12-11")
    private fun AppState.ok(o: Outcome): AppState = when (o) { is Outcome.Ok -> o.state; is Outcome.Err -> error(o.message) }

    @Test fun tudoVisivelPorPadrao() {
        val s = AppState()
        assertTrue(Feature.entries.all { Features.visible(s, it) == (it != Feature.CUME) })
        assertTrue(Features.hidden(s).isEmpty())
    }

    @Test fun ocultarEMostrar() {
        val s = Features.set(AppState(), Feature.GOALS, false)
        assertFalse(Features.visible(s, Feature.GOALS))
        assertTrue(Features.visible(s, Feature.CARDS))
        assertEquals(listOf(Feature.GOALS), Features.hidden(s))
        assertTrue(Features.visible(Features.set(s, Feature.GOALS, true), Feature.GOALS))
    }

    @Test fun ocultarNaoMudaNenhumCalculo() {
        var s = AppState(cards = listOf(Card("nu", "Roxinho", 500000, close = 5, due = 12)))
        s = s.ok(Ops.saveTx(s, null, TxDraft(Kind.EXPENSE, "Loja", "300", "Lazer", today, true, "main", "nu"), today))
        val hidden = Feature.entries.fold(s) { acc, f -> Features.set(acc, f, false) }
        assertEquals(Totals.month(s, today.ym(), today), Totals.month(hidden, today.ym(), today))
        assertEquals(Finance.cardStatus(s, s.cards[0], today), Finance.cardStatus(hidden, hidden.cards[0], today))
        assertEquals(s.copy(hiddenFeatures = emptySet()), hidden.copy(hiddenFeatures = emptySet()))
    }

    @Test fun backupGuardaSoIdsConhecidos() {
        val s = Features.set(Features.set(AppState(), Feature.SHARED, false), Feature.CALENDAR, false)
        val json = Backup.toJson(s)
        assertTrue(json.contains("\"hiddenFeatures\""))
        assertEquals(setOf("compartilhadas", "calendario"), Backup.parse(json).state.hiddenFeatures)
        // sem o campo: tudo visível; id desconhecido (versão mais nova) é ignorado
        assertFalse(Backup.toJson(AppState()).contains("hiddenFeatures"))
        val other = json.replace("\"compartilhadas\"", "\"recurso-do-futuro\"")
        assertEquals(setOf("calendario"), Backup.parse(other).state.hiddenFeatures)
    }

    @Test fun gravacaoPelaRedeSemOCampoMantemAEscolha() {
        val phone = Features.set(AppState(), Feature.LIMITS, false)
        val fromOldWeb = AppState()
        assertEquals(phone.hiddenFeatures, RemoteSave.keepHiddenFeatures(phone, fromOldWeb, hasField = false).hiddenFeatures)
        assertTrue(RemoteSave.keepHiddenFeatures(phone, fromOldWeb, hasField = true).hiddenFeatures.isEmpty())
    }

    @Test fun avisaAoOcultarRecursoComDados() {
        assertNull(Features.hideWarning(AppState(), Feature.CARDS, today))
        assertNull(Features.hideWarning(AppState(), Feature.GOALS, today))
        assertNull(Features.hideWarning(AppState(), Feature.CALENDAR, today))
        var s = AppState(cards = listOf(Card("nu", "Roxinho", 500000, close = 5, due = 12)))
        assertNotNull(Features.hideWarning(s, Feature.CARDS, today)) // cartão sem fatura: avisa que os dados ficam
        s = s.ok(Ops.saveTx(s, null, TxDraft(Kind.EXPENSE, "Loja", "300", "Lazer", today, true, "main", "nu"), today))
        assertTrue(Features.hideWarning(s, Feature.CARDS, today)!!.startsWith("Você tem 1 fatura em aberto"))
        assertNotNull(Features.hideWarning(s.copy(goals = listOf(Goal("g", "Viagem", 100000, 0, null, 0))), Feature.GOALS, today))
    }

    @Test fun idsSaoEstaveis() {
        // os ids vão no backup e são lidos pelo Finan+ web: não podem mudar
        assertEquals(
            listOf("metas", "limites", "recorrencias", "dividas", "cume", "cartoes", "compartilhadas", "assistente", "calendario", "simulador", "rede"),
            Feature.entries.map { it.id },
        )
    }
}
