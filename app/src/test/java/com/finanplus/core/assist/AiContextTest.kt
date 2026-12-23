// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core.assist

import com.finanplus.core.Account
import com.finanplus.core.AppState
import com.finanplus.core.Card
import com.finanplus.core.Goal
import com.finanplus.core.Json
import com.finanplus.core.Kind
import com.finanplus.core.Tx
import org.junit.Test
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** IA externa (IA-EXTERNA.md): o resumo enviado e o formato do pedido/resposta. */
class AiContextTest {
    private val today = LocalDate.parse("2026-12-23")

    private val state = AppState(
        accounts = listOf(Account("main", "Conta do Itaú do Juscelino", 125000), Account("res", "Cofrinho secreto", 50000, inTotal = false)),
        cards = listOf(Card("nu", "Roxinho", 500000, close = 5, due = 12)),
        goals = listOf(Goal("g", "Viagem para Paris", 300000, 50000, null, 20000)),
        txs = listOf(
            Tx("a", Kind.EXPENSE, 61000, LocalDate.parse("2026-12-02"), "Farmácia do bairro", "Saúde", true, "", "nu"),
            Tx("b", Kind.EXPENSE, 4500, LocalDate.parse("2026-12-10"), "Padaria Pão Quente", "Alimentação", true, "main", ""),
            Tx("c", Kind.EXPENSE, 9000, LocalDate.parse("2026-12-28"), "Internet", "Moradia", false, "main", ""),
        ),
    )

    @Test fun resumoTrazOsNumerosCalculados() {
        val t = AiContext.summary(state, today)
        assertTrue("Data de hoje: 23/12/2026" in t)
        // 1.250,00 − 45,00 da padaria; o cofrinho não entra no saldo atual
        assertTrue("Saldo atual nas contas: R$ 1.205,00" in t, t)
        assertTrue("contas fora do saldo (reserva): R$ 500,00" in t, t)
        assertTrue("- Cartão Roxinho: R$ 610,00, vence 12/12/2026" in t, t)
        assertTrue("Contas a pagar até o fim do mês: R$ 90,00 em 1" in t, t)
        assertTrue("- Alimentação: R$ 45,00" in t, t)
        assertTrue("- Meta 1: guardado R$ 500,00 de R$ 3.000,00" in t, t)
    }

    @Test fun resumoNaoLevaDescricoesNemNomesDeContasOuMetas() {
        val t = AiContext.summary(state, today)
        for (secret in listOf("Farmácia", "Padaria", "Internet", "Itaú", "Juscelino", "Cofrinho", "Paris")) assertFalse(secret in t, "vazou: $secret")
    }

    @Test fun pedidoNoFormatoOpenAi() {
        val body = Json.parse(AiContext.requestBody(" gpt-4o-mini ", "Saldo: R$ 1,00", "  posso gastar?  ")) as Map<*, *>
        assertEquals("gpt-4o-mini", body["model"])
        assertEquals(false, body["stream"])
        val msgs = body["messages"] as List<*>
        assertEquals("system", (msgs[0] as Map<*, *>)["role"])
        val user = (msgs[1] as Map<*, *>)["content"] as String
        assertTrue(user.endsWith("Pergunta: posso gastar?"), user)
        assertTrue("Saldo: R$ 1,00" in user)
    }

    @Test fun enderecoSoHttps() {
        assertEquals("https://api.openai.com/v1/chat/completions", AiContext.endpoint("https://api.openai.com/v1/"))
        assertEquals("https://x.dev/v1/chat/completions", AiContext.endpoint(" https://x.dev/v1/chat/completions "))
        assertNull(AiContext.endpoint("http://192.168.0.10:11434/v1"))
        assertNull(AiContext.endpoint("api.openai.com"))
        assertNull(AiContext.endpoint("https://"))
    }

    @Test fun respostaSemRaciocinio() {
        val ok = """{"choices":[{"message":{"role":"assistant","content":"<think>contas...</think>\n Sim, sobram R$ 240,00."}}]}"""
        assertEquals("Sim, sobram R$ 240,00.", AiContext.parseAnswer(ok))
        assertNull(AiContext.parseAnswer("""{"choices":[]}"""))
        assertNull(AiContext.parseAnswer("não é json"))
        assertEquals("Invalid API key", AiContext.parseError("""{"error":{"message":"Invalid API key"}}"""))
    }
}
