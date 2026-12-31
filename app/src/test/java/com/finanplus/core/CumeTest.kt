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
        val split = Cume.month(s, YearMonth.of(2026, 12), today).slices
        assertEquals(listOf(25000L, 50000L, 300000L, 50000L, 50000L, 25000L), split.map { it.target })
        assertEquals(0L, split[2].over)
    }

    /** dezembro com salário a receber, conta pendente, atrasada, parcela no cartão e meta; janeiro com as recorrências */
    private fun mesCheio() = AppState(
        cards = listOf(Card("nu", "Roxinho", 500000, close = 5, due = 12)),
        goals = listOf(Goal("g", "Viagem", 100000, 70000, null, 20000)),
        recurring = listOf(
            Recurring("r1", Kind.INCOME, "Salário", 400000, "Salário", "main", "", 5, true, LocalDate.parse("2026-12-05"), YearMonth.of(2026, 12)),
            Recurring("r2", Kind.EXPENSE, "Aluguel", 150000, "Moradia", "main", "", 10, true, LocalDate.parse("2026-12-10"), YearMonth.of(2026, 12)),
        ),
        txs = listOf(
            tx(Kind.INCOME, 300000, "2026-12-05", "Salário"), tx(Kind.INCOME, 100000, "2026-12-28", "Extra").copy(paid = false),
            tx(Kind.EXPENSE, 150000, "2026-12-10", "Moradia"), tx(Kind.EXPENSE, 20000, "2026-12-26", "Moradia").copy(paid = false),
            tx(Kind.EXPENSE, 5000, "2026-11-26", "Moradia").copy(paid = false), // atrasada: ainda vai sair
            tx(Kind.EXPENSE, 10000, "2026-12-22", "Lazer", card = "nu"), tx(Kind.EXPENSE, 10000, "2027-01-22", "Lazer", card = "nu"),
            tx(Kind.EXPENSE, 90000, "2026-12-12", AppState.CARD_PAYMENT_CAT).copy(cardPayment = "nu"), // fatura não conta de novo
        ),
    )

    @Test fun mesInteiroComPrevistos() {
        val m = Cume.month(mesCheio(), YearMonth.of(2026, 12), today)
        assertEquals(300000L, m.received); assertEquals(100000L, m.toReceive); assertFalse(m.estimated)
        val b = m.slices.associateBy { it.part }
        assertEquals(150000L, b.getValue(Cume.Part.BILLS).done); assertEquals(25000L, b.getValue(Cume.Part.BILLS).ahead)
        assertEquals(10000L, b.getValue(Cume.Part.FREE).ahead); assertEquals(20000L, b.getValue(Cume.Part.DREAMS).ahead)
        assertEquals(400000L - 205000, m.free); assertEquals(m.free, m.left)
    }

    @Test fun cadaMesSeguinteTemOsProprios() {
        val s = mesCheio()
        val jan = Cume.month(s, YearMonth.of(2027, 1), today)
        assertEquals(400000L, jan.toReceive); assertEquals(0L, jan.done)
        // aluguel + parcela + os R$ 100 que faltam na meta (dezembro guarda 200 dos 300)
        assertEquals(150000L + 10000 + 10000, jan.ahead)
        assertEquals(150000L, Cume.month(s, YearMonth.of(2027, 2), today).ahead)
        val a = s.copy(cume = Cume.allocate(s.cume, jan.ym, mapOf(Cume.Part.INVEST to 30000L)))
        assertEquals(jan.left - 30000, Cume.month(a, jan.ym, today).left)
        assertEquals(400000L - 150000, Cume.month(a, YearMonth.of(2027, 2), today).left)
        assertTrue(Cume.allocate(a.cume, jan.ym, emptyMap()).alloc.isEmpty())
    }

    @Test fun semEntradaUsaARendaDeCostume() {
        val m = Cume.month(AppState(cume = CumePlan(income = 350000)), YearMonth.of(2027, 3), today)
        assertTrue(m.estimated); assertEquals(350000L, m.income)
        assertFalse(Cume.month(AppState(), YearMonth.of(2027, 3), today).estimated)
    }

    @Test fun alocarPeloCalculo() {
        fun s(bills: Long) = AppState(txs = listOf(tx(Kind.INCOME, 500000, "2026-12-05", "Salário"), tx(Kind.EXPENSE, bills, "2026-12-06", "Moradia")))
        fun run(bills: Long): Pair<Cume.Month, Map<Cume.Part, Long>?> { val m = Cume.month(s(bills), YearMonth.of(2026, 12), today); return m to Cume.suggest(m) }
        // cabe: cada parte recebe exatamente o que o cálculo pede
        run(200000).let { (m, a) -> assertEquals(m.slices.map { it.target }, a!!.values.toList()) }
        // contas acima do teto: o que sobra é dividido na proporção, sem passar um centavo
        run(400001).let { (m, a) ->
            assertEquals(500000L, a!!.values.sum()); assertEquals(400001L, a[Cume.Part.BILLS])
            assertEquals(a.getValue(Cume.Part.SELF) * 2.0, a.getValue(Cume.Part.INVEST).toDouble(), 5.0)
            assertEquals(0L, m.copy(slices = m.slices.map { it.copy(alloc = a[it.part]) }).left)
        }
        assertNull(run(500000).second); assertNull(run(600000).second)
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
        val plan = CumePlan(true, 425, 350000, 70000, Cume.Level.CUSTOM, listOf(5, 5, 70, 10, 5, 5), mapOf(Cume.catKey("Lazer") to Cume.Part.DREAMS), mapOf(YearMonth.of(2027, 1) to mapOf(Cume.Part.INVEST to 50000L, Cume.Part.FREE to 0L)))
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
