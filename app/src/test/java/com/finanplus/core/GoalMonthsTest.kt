// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

import com.finanplus.core.GoalMonths.State
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Metas mês a mês: marcar guarda, desmarcar devolve, e a conta do fim da meta acompanha. */
class GoalMonthsTest {
    private val today = LocalDate.parse("2026-12-30")
    private val dez = YearMonth.of(2026, 12)
    private fun ok(o: Outcome): AppState = when (o) { is Outcome.Ok -> o.state; is Outcome.Err -> error("esperava Ok: ${o.message}") }
    private fun base(balance: Cents = 1000000, outside: Boolean = false) = AppState(
        accounts = listOf(Account("main", "Conta principal", balance), Account("poup", "Poupança", 50000)),
        goals = listOf(Goal("g", "Viagem", 800000, 310000, null, 60000, account = "main", outside = outside)),
    )
    private fun AppState.g() = goals.single { it.id == "g" }
    private fun AppState.main() = Finance.accountBalance(this, account("main")!!)

    @Test fun marcarTiraDaContaEDesmarcarDevolve() {
        val s = base()
        assertEquals(60000, GoalMonths.want(s, s.g(), today))
        val a = ok(GoalMonths.save(s, "g", dez, 60000, today))
        assertEquals(370000, a.g().saved); assertEquals(940000, a.main())
        assertEquals(0, GoalMonths.want(a, a.g(), today))
        assertTrue(a.txs.single().isGoal); assertEquals(0, Finance.flow(a.txs).expense)
        val b = ok(GoalMonths.undo(a, "g", dez))
        assertEquals(s, b)
    }

    @Test fun oFimNaoMudaQuandoOMesEGuardado() {
        val s = base()
        assertEquals(YearMonth.of(2027, 8), Finance.goalPlan(s, s.g(), today).eta)
        val a = ok(GoalMonths.save(s, "g", dez, 60000, today))
        assertEquals(YearMonth.of(2027, 8), Finance.goalPlan(a, a.g(), today).eta)
        // pular empurra um mês
        val p = GoalMonths.skip(s, "g", dez)
        assertEquals(YearMonth.of(2027, 9), Finance.goalPlan(p, p.g(), today).eta)
        assertEquals(0, GoalMonths.want(p, p.g(), today)); assertEquals(0, Totals.goalsPlanned(p, dez, today))
        assertEquals(s, ok(GoalMonths.undo(p, "g", dez)))
    }

    @Test fun guardarSoOQueCabeFechaOMes() {
        val a = ok(GoalMonths.save(base(), "g", dez, 38000, today, close = true))
        assertEquals(348000, a.g().saved); assertEquals(0, GoalMonths.want(a, a.g(), today))
        assertEquals(State.DONE, GoalMonths.grid(a, a.g(), today).cells.first { it.ym == dez }.state)
        // sem fechar, o que falta continua sendo pedido
        val b = ok(GoalMonths.save(base(), "g", dez, 38000, today))
        assertEquals(22000, GoalMonths.want(b, b.g(), today))
        // excluir o lançamento em Lançamentos também reabre o mês
        val c = Ops.deleteTx(a, a.txs.single().id, false)
        assertEquals(base(), c)
    }

    @Test fun porForaNaoMexeNoSaldoNemNoPrevisto() {
        val s = base(outside = true)
        assertEquals(0, Totals.goalsPlanned(s, dez, today)); assertEquals(60000, Totals.goalsPlanned(base(), dez, today))
        val a = ok(GoalMonths.save(s, "g", dez, 60000, today))
        assertEquals(370000, a.g().saved); assertEquals(s.main(), a.main()); assertTrue(a.txs.isEmpty())
        assertEquals(60000, GoalMonths.saved(a, a.g(), dez))
        assertEquals(s, ok(GoalMonths.undo(a, "g", dez)))
    }

    @Test fun mesPassadoLevaADataDeleEMesFuturoERecusado() {
        val nov = YearMonth.of(2026, 11)
        val a = ok(GoalMonths.save(base(), "g", nov, 60000, today))
        assertEquals(LocalDate.parse("2026-11-30"), a.txs.single().date)
        val grid = GoalMonths.grid(a, a.g(), today)
        assertEquals(listOf(State.DONE, State.CURRENT), grid.cells.take(2).map { it.state })
        assertEquals(1, grid.done); assertEquals(8, grid.left) // 60000 em dezembro e 370000 em 7 meses
        assertTrue(GoalMonths.save(base(), "g", YearMonth.of(2027, 1), 60000, today) is Outcome.Err)
    }

    @Test fun naoPassaDaMetaNemDevolveOQueJaSaiu() {
        val quase = base().let { it.copy(goals = listOf(it.g().copy(saved = 790000))) }
        assertEquals(10000, GoalMonths.want(quase, quase.g(), today))
        val a = ok(GoalMonths.save(quase, "g", dez, 60000, today))
        assertEquals(800000, a.g().saved); assertEquals(10000, a.txs.single().value)
        // meta zerada por fora depois de guardar: desmarcar não deixa o guardado negativo
        val b = a.copy(goals = listOf(a.g().copy(saved = 5000)))
        assertTrue(GoalMonths.undo(b, "g", dez) is Outcome.Err)
        // com retirada no mês, o app não adivinha: pede para acertar na meta
        val c = ok(Ops.saveGoal(a, "g", "Viagem", "8000", "-50", null, "600", true, "main", today))
        assertTrue(GoalMonths.undo(c, "g", dez) is Outcome.Err)
    }

    @Test fun livreDescontaAsContasDaquelaConta() {
        fun bill(id: String, acc: String, v: Cents, d: String) = Tx(id, Kind.EXPENSE, v, LocalDate.parse(d), id, "Outros", false, acc)
        val s = base(balance = 100000).copy(txs = listOf(bill("a", "main", 62000, "2026-12-31"), bill("atrasada", "main", 5000, "2026-11-10"), bill("p", "poup", 1000, "2026-12-31"), bill("janeiro", "main", 9000, "2027-01-05")))
        assertEquals(33000, GoalMonths.free(s, "main", today)); assertEquals(49000, GoalMonths.free(s, "poup", today))
        assertEquals(150000 - 68000, GoalMonths.freeTotal(s, today).toInt())
    }

    @Test fun metaLongaNaoEstouraATela() {
        val s = base().let { it.copy(goals = listOf(it.g().copy(target = 10_000_000, monthly = 10000))) }
        val g = GoalMonths.grid(s, s.g(), today)
        assertEquals(GoalMonths.MAX_CELLS, g.cells.size); assertEquals(969, g.left); assertEquals(969 - 24, g.more)
    }

    @Test fun metaNovaComValorInicialEContaEscolhida() {
        val s = base()
        val a = ok(Ops.saveGoal(s, null, "Carro", "5000", "300", null, "250", accountId = "poup", today = today, outside = false))
        val g = a.goals.last()
        assertEquals("poup", g.account); assertEquals(30000, g.saved); assertEquals(20000, Finance.accountBalance(a, a.account("poup")!!))
        val f = ok(Ops.saveGoal(s, null, "Cofrinho", "5000", "300", null, "250", today = today, outside = true))
        assertTrue(f.goals.last().outside); assertEquals(30000, f.goals.last().saved); assertTrue(f.txs.isEmpty())
        assertTrue(Ops.saveGoal(s, null, "X", "100", "300", null, "", today = today, outside = false) is Outcome.Err)
    }

    @Test fun backupERedeGuardamOsCamposNovos() {
        var s = ok(GoalMonths.save(base(outside = true), "g", dez, 60000, today)).let { GoalMonths.skip(it, "g", YearMonth.of(2026, 11)) }
        s = ok(Ops.saveSimulation(s, null, "Computador", 0, 25000, 18, 450000, false, today))
        assertEquals(s, Backup.parse(Backup.toJson(s)).state)
        // backup antigo ou meta sem nada disso: os campos nem aparecem
        val old = Backup.toJson(AppState(goals = listOf(Goal("g", "G", 100, 0, null, 0))))
        listOf("outside", "marks", "closed", "sims", "\"account\"").forEach { assertFalse(old.contains(it), it) }
        // o navegador devolve a meta sem os campos: o celular põe de volta
        val web = s.copy(goals = listOf(s.g().copy(name = "Praia", account = "", outside = false, marks = emptyMap(), closed = emptySet())), sims = emptyList())
        val kept = RemoteSave.keepPlans(s, web, hasSims = false)
        assertEquals(s.copy(goals = listOf(s.g().copy(name = "Praia"))), kept)
        assertTrue(RemoteSave.keepPlans(s, web, hasSims = true).sims.isEmpty())
    }

    @Test fun simulacaoSalvaNaoMexeEmNadaEDizSeCabe() {
        val s = base()
        val a = ok(Ops.saveSimulation(s, null, "", 0, 250000, 12, 3000000, false, today))
        assertEquals(s, a.copy(sims = emptyList())); assertEquals("Guardar R$ 2.500,00 por mês", a.sims.single().name.replace('\u00a0', ' '))
        val f = Simulator.fit(Simulator.Base(500000, 280260, 3), a.sims.single())
        assertFalse(f.ok); assertEquals(30260, f.missing); assertEquals(215000, f.alt); assertEquals(14, f.altMonths)
        val b = ok(Ops.saveSimulation(a, a.sims.single().id, "Carro", 0, 200000, 15, 3000000, false, today))
        assertEquals("Carro", b.sims.single().name); assertTrue(Simulator.fit(Simulator.Base(500000, 280260, 3), b.sims.single()).ok)
        assertEquals(s, Ops.deleteSimulation(b, b.sims.single().id))
    }
}
