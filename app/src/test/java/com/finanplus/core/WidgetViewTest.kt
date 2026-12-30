// Finan+ — Copyright (C) 2026 bezkyn
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

import com.finanplus.data.DeviceSettings
import com.finanplus.widget.WidgetLink
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate

/** Widgets (WIDGETS.md): os números são os do Início, e com valores ocultos nada escapa. */
class WidgetViewTest {
    private val today = LocalDate.of(2026, 3, 12)
    private fun tx(id: String, kind: Kind, value: Long, day: Int, desc: String, cat: String, paid: Boolean, acc: String = "main", card: String = "") =
        Tx(id, kind, value, LocalDate.of(2026, 3, day), desc, cat, paid, acc, card)

    private val s = AppState(
        txs = listOf(
            tx("1", Kind.INCOME, 620000, 5, "Salário", "Salário", true),
            tx("2", Kind.EXPENSE, 200000, 6, "Mercado", "Alimentação", true),
            tx("3", Kind.EXPENSE, 9990, 14, "Internet", "Moradia", false),
            tx("4", Kind.EXPENSE, 5000, 10, "Psicólogo", "Saúde", false),
            tx("5", Kind.EXPENSE, 80000, 2, "Celular", "Compras", true, card = "c"),
            tx("6", Kind.EXPENSE, 1000, 3, "Pix", "Outros", true, acc = "res"),
        ),
        accounts = listOf(Account("main", "Conta", 10000), Account("res", "Reserva", 500000, inTotal = false)),
        cards = listOf(Card("c", "Azul", 300000, 5, 20)),
        goals = listOf(Goal("g0", "Pronta", 1000, 1000, null, 0), Goal("g1", "Viagem", 400000, 260000, null, 0)),
        limits = mapOf("Alimentação" to 150000L, "Lazer" to 10000L),
    )

    @Test fun mesmosNumerosDoInicio() {
        val v = WidgetView.of(s, today, show = true)
        val home = Finance.homeView(s)
        val m = Totals.month(home, today.ym(), today)
        assertEquals(Money.format(Finance.currentBalance(home)), v.balance)
        assertEquals("R$ 4.300,00", v.balance) // a conta isolada fica fora
        assertEquals(Money.format(m.closing), v.forecast)
        assertEquals(Money.format(m.toPay), v.toPay)
        assertEquals("31/03", v.monthEnd)
        assertEquals(listOf("Psicólogo", "Internet", "Fatura Azul"), v.bills.map { it.title })
        assertEquals(listOf("Atrasada", "Em 2 dias", "Dia 20"), v.bills.map { it.whenShort })
        assertEquals(WidgetView.Block("c", "Fatura Azul", "R$ 800,00", "Vence 20/03", 26), v.invoice)
        assertEquals(WidgetView.Block("g1", "Viagem", "R$ 2.600,00", "de R$ 4.000,00", 65), v.goal)
        assertTrue(v.limits!!.over)
        assertEquals("R$ 400,00", v.limits!!.free)
        assertEquals(WidgetView.LimitRow("Alimentação", "R$ 500,00", 133, true), v.limits!!.rows.first())
    }

    @Test fun ocultoNaoMostraValorNemTitulo() {
        val text = WidgetView.of(s, today, show = false).toString()
        for (secret in listOf("Psicólogo", "Internet", "Azul", "Viagem", "Alimentação", "Saúde", "Moradia")) assertFalse(secret, secret in text)
        assertFalse(Regex("\\d,\\d\\d").containsMatchIn(text))
        assertFalse(Regex("pct=\\d").containsMatchIn(text))
    }

    @Test fun recursoDesligadoOuSemDados() {
        val off = WidgetView.of(s.copy(hiddenFeatures = setOf("metas", "limites", "cartoes")), today, true)
        assertNull(off.goal); assertNull(off.limits); assertNull(off.invoice)
        val empty = WidgetView.of(AppState(), today, true)
        assertEquals("R$ 0,00", empty.balance); assertTrue(empty.bills.isEmpty())
    }

    @Test fun vencimentoCurto() {
        fun w(d: LocalDate) = WidgetView.whenShort(d, today)
        assertEquals(listOf("Atrasada", "Hoje", "Amanhã", "Em 7 dias", "Dia 20", "05/04"),
            listOf(today.minusDays(1), today, today.plusDays(1), today.plusDays(7), today.plusDays(8), LocalDate.of(2026, 4, 5)).map(::w))
    }

    /** Ligar o bloqueio esconde; tirar o último devolve como estava. Antes, o widget seguia oculto sem PIN nenhum. */
    @Test fun valoresVoltamAoTirarOBloqueio() {
        val pin = DeviceSettings().withLock(pinHash = "x")
        assertFalse(pin.widgetValues)
        assertTrue(pin.withLock(pinHash = "").widgetValues)
        val both = pin.withLock(biometric = true)
        assertFalse(both.withLock(pinHash = "").widgetValues) // a digital continua
        assertTrue(both.withLock(pinHash = "").withLock(biometric = false).widgetValues)
        // quem já escondia por escolha própria continua com os valores ocultos
        assertFalse(DeviceSettings(widgetValues = false).withLock(pinHash = "x").withLock(pinHash = "").widgetValues)
        assertFalse(pin.withWidgetValues(true).withWidgetValues(false).withLock(pinHash = "").widgetValues)
        assertTrue(pin.withWidgetValues(true).withLock(pinHash = "").widgetValues)
    }

    @Test fun linksDosWidgets() {
        assertEquals(WidgetLink(WidgetLink.Target.GOAL, "g1"), WidgetLink.parse(WidgetLink.ACTION, listOf("meta", "g1")))
        assertEquals(WidgetLink(WidgetLink.Target.HOME), WidgetLink.parse(WidgetLink.ACTION, listOf("inicio")))
        assertNull(WidgetLink.parse("android.intent.action.MAIN", listOf("meta")))
        assertNull(WidgetLink.parse(WidgetLink.ACTION, listOf("apagar")))
        assertNull(WidgetLink.parse(WidgetLink.ACTION, null))
    }

    /** Todo widget do manifesto precisa estar na lista que o app atualiza. */
    @Test fun manifestoBateComALista() {
        val xml = listOf("src/main/AndroidManifest.xml", "app/src/main/AndroidManifest.xml").map(::File).first { it.exists() }.readText()
        val declared = Regex("android:name=\"\\.widget\\.(\\w+)\"").findAll(xml).map { it.groupValues[1] }.toList()
        assertEquals(com.finanplus.widget.Widgets.all.map { it.first.simpleName }, declared)
    }
}
