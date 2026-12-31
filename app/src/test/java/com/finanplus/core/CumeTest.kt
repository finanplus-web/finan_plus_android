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

/** Cume (CUME.md): fator, fases, divisão do mês e o que vai no backup. */
class CumeTest {
    private val today = LocalDate.parse("2026-12-20")
    private var n = 0
    private fun tx(kind: Kind, value: Long, day: String, cat: String, acc: String = "main", goal: String = "", transfer: String = "", card: String = "") =
        Tx("t${n++}", kind, value, LocalDate.parse(day), cat, cat, true, acc, cardId = card, goalId = goal, transferId = transfer)
    private fun now(income: Long, invest: Long, rate: Int) = Cume.now(AppState(cume = CumePlan(income = income * 100, invest = invest * 100, rate = rate)), today)

    @Test fun exemplosDoLivro() {
        fun check(income: Long, invest: Long, rate: Int, factor: Double, phase: String) = now(income, invest, rate).let { assertEquals(factor, it.factor, 1e-9); assertEquals(phase, Cume.PHASES[it.phase].name) }
        check(5000, 1500, 300, 4.5, "Não serei rico")
        check(100000, 0, 0, 0.0, "Perdido")
        check(50000, 25000, 300, 75.0, "Focado")
        check(100000, 50000, 500, 250.0, "Multimilionário")
        check(250000, 25000, 500, 125.0, "Milionário")
        check(50000, 5000, 200, 10.0, "Zona de conforto")
    }

    @Test fun proximoPassoChegaNaFaseSeguinte() {
        val a = now(3500, 700, 400)
        assertEquals("2,8", Cume.points(a.factor)); assertEquals("2,2", Cume.points(a.next!!.from - a.factor, up = true)); assertEquals(125000L, a.needed)
        assertEquals("Zona de conforto", Cume.PHASES[now(3500, 1250, 400).phase].name)
        assertEquals("Não serei rico", Cume.PHASES[now(3500, 1249, 400).phase].name)
        assertNull(now(3500, 700, 0).needed)
        assertEquals(1f, now(900000000, 900000000, 1000).height)
    }

    @Test fun naoInvesteMaisDoQueGanha() = assertEquals(300000L, now(3000, 9000, 400).invest)

    @Test fun somaCadaParteSemContarDuasVezes() {
        val s = AppState(
            accounts = listOf(Account("main", "Banco", 0), Account("xp", "Corretora", 0)),
            goals = listOf(Goal("g", "Viagem", 500000, 0, null, 0, outside = true, marks = mapOf(YearMonth.of(2026, 12) to 5000L))),
            cume = CumePlan(parts = mapOf(Cume.accKey("xp") to Cume.Part.INVEST, Cume.catKey("Lazer") to Cume.Part.DREAMS)),
            txs = listOf(
                tx(Kind.INCOME, 500000, "2026-12-05", "Salário"),
                tx(Kind.EXPENSE, 200000, "2026-12-06", "Moradia"), tx(Kind.EXPENSE, 10000, "2026-12-06", "Lazer"), tx(Kind.EXPENSE, 7000, "2026-12-07", "Alimentação", card = "nu"),
                tx(Kind.EXPENSE, 30000, "2026-12-08", "Doações"),
                // guardou 200 na meta e tirou 50
                tx(Kind.EXPENSE, 20000, "2026-12-08", "Metas", goal = "g"), tx(Kind.INCOME, 5000, "2026-12-09", "Metas", goal = "g"),
                // transferiu 600 para a corretora e comprou um título com 400 deles
                tx(Kind.EXPENSE, 60000, "2026-12-10", "Transferência", transfer = "a"), tx(Kind.INCOME, 60000, "2026-12-10", "Transferência", acc = "xp", transfer = "a"),
                tx(Kind.EXPENSE, 40000, "2026-12-11", "Investimentos", acc = "xp"),
                tx(Kind.EXPENSE, 99900, "2026-11-06", "Moradia"),
            ),
        )
        val d = Cume.done(s, YearMonth.of(2026, 12))
        assertEquals(207000L, d[Cume.Part.BILLS]); assertEquals(30000L, d[Cume.Part.GIVE]); assertEquals(60000L, d[Cume.Part.INVEST])
        assertEquals(10000L + 15000 + 5000, d[Cume.Part.DREAMS]); assertEquals(0L, d[Cume.Part.SELF]); assertEquals(0L, d[Cume.Part.FREE])
        val split = Cume.split(s, today)
        assertEquals(listOf(25000L, 50000L, 300000L, 50000L, 50000L, 25000L), split.map { it.target })
        assertEquals(0L, split[2].over)
    }

    @Test fun mediaDosMesesCompletos() {
        val s = AppState(cume = CumePlan(rate = 400), txs = listOf(
            tx(Kind.INCOME, 300000, "2026-10-05", "Salário"), tx(Kind.EXPENSE, 20000, "2026-10-06", "Investimentos"),
            tx(Kind.INCOME, 500000, "2026-11-05", "Salário"), tx(Kind.EXPENSE, 60000, "2026-11-06", "Investimentos"),
            tx(Kind.EXPENSE, 900000, "2026-12-06", "Investimentos"),
        ))
        assertEquals(Cume.Now(400000, 40000, 400, 2), Cume.now(s, today))
    }

    @Test fun divisoesFechamEmCem() {
        Cume.Level.entries.filter { it != Cume.Level.CUSTOM }.forEach { assertEquals(100, it.pct.sum(), it.title); assertEquals(6, it.pct.size) }
        assertEquals(100, Cume.CUSTOM.sum())
        assertEquals(100, Cume.PHASES.zipWithNext().count { (a, b) -> a.from <= b.from } * 100 / (Cume.PHASES.size - 1))
    }

    @Test fun taxas() {
        assertEquals(450, Cume.parseRate("4,5%")); assertNull(Cume.parseRate("101")); assertNull(Cume.parseRate("x")); assertEquals("4,5", Cume.rateText(450)); assertEquals("10", Cume.rateText(1000))
        assertEquals(476, Cume.real(1000, 500)); assertEquals(0, Cume.real(300, 500))
        assertEquals(120000L, Cume.after(10000, 0, 1)); assertEquals(1000000L.toDouble(), Cume.after(10000, 0, 9).toDouble(), 80001.0)
    }

    @Test fun backupDevolveAsEscolhas() {
        val plan = CumePlan(true, 425, 350000, 70000, Cume.Level.CUSTOM, listOf(5, 5, 70, 10, 5, 5), mapOf(Cume.catKey("Lazer") to Cume.Part.DREAMS))
        assertEquals(plan, Backup.parse(Backup.toJson(AppState(cume = plan))).state.cume)
        assertFalse("cume" in Backup.toJson(AppState()))
        assertEquals(CumePlan(on = true), Backup.parse("""{"txs":[],"cume":{"on":true,"rate":-5,"level":"outro","custom":[1,2],"parts":{"cat:X":"nada"}}}""").state.cume)
        // o Finan+ web não conhece o campo: o celular mantém
        assertEquals(plan, RemoteSave.keepPlans(AppState(cume = plan), AppState(), hasSims = false).cume)
    }

    @Test fun ligarNaoMexeNoResto() {
        val s = Features.set(AppState(), Feature.CUME, true)
        assertTrue(Features.visible(s, Feature.CUME)); assertEquals(AppState(), Features.set(s, Feature.CUME, false)); assertTrue(Features.hidden(s).isEmpty())
    }

    @Test fun renomearCategoriaLevaAParte() {
        val s = AppState(cume = CumePlan(parts = mapOf(Cume.catKey("Lazer") to Cume.Part.DREAMS)))
        val r = Ops.renameCategory(s, Kind.EXPENSE, "Lazer", "Passeios") as Outcome.Ok
        assertEquals(mapOf(Cume.catKey("Passeios") to Cume.Part.DREAMS), r.state.cume.parts)
    }
}
