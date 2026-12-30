// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

import java.time.LocalDate
import java.time.YearMonth

/**
 * Metas mês a mês (METAS.md): quanto já foi guardado em cada mês, o que falta neste e quando a meta termina.
 * Marcar um mês guarda de verdade: o valor sai da conta da meta e vai para ela, como uma reserva comum. Numa meta
 * "por fora" ([Goal.outside]: cofrinho, outro banco), só o valor guardado muda.
 * Sem Android: testado em JVM (GoalMonthsTest).
 */
object GoalMonths {
    /** meses mostrados de uma vez na tela da meta */
    const val MAX_CELLS = 24

    enum class State { DONE, CURRENT, MISSED, SKIPPED, FUTURE }
    data class Cell(val ym: YearMonth, val amount: Cents, val state: State)
    /** [done] = meses guardados; [left] = quantos ainda faltam; [more] = meses que não couberam em [cells] */
    data class Grid(val cells: List<Cell>, val done: Int, val left: Int, val more: Int)

    /** Guardado na meta no mês [ym]: o que saiu das contas (menos o que voltou) mais o que foi guardado por fora. */
    fun saved(s: AppState, g: Goal, ym: YearMonth): Cents =
        s.txs.filter { it.goalId == g.id && it.paid && it.date.ym() == ym }.sumOf { if (it.kind == Kind.EXPENSE) it.value else -it.value } + (g.marks[ym] ?: 0L)

    /** Quanto falta guardar neste mês (0 = já guardou, pulou, não tem valor por mês ou a meta terminou). */
    fun want(s: AppState, g: Goal, today: LocalDate): Cents {
        val left = maxOf(0L, g.target - g.saved)
        if (g.monthly <= 0 || left == 0L || today.ym() in g.closed) return 0L
        return minOf(maxOf(0L, g.monthly - saved(s, g, today.ym())), left)
    }

    /** Conta de onde sai o dinheiro: a escolhida na meta; sem escolha, a do último depósito; senão, a primeira. */
    fun account(s: AppState, g: Goal): Account = s.account(g.account)
        ?: s.txs.filter { it.goalId == g.id && it.kind == Kind.EXPENSE }.maxByOrNull { it.date }?.let { s.account(it.accountId) }
        ?: s.accounts[0]

    /**
     * O que sobra na conta depois das contas que ainda vencem neste mês (e das atrasadas). As faturas não têm conta
     * até serem pagas: contam na primeira, que é a que "Pagar fatura" sugere.
     */
    fun free(s: AppState, accountId: String, today: LocalDate): Cents {
        val acc = s.account(accountId) ?: return 0L
        val byId = s.txs.associateBy { it.id }
        val bills = HomeAdvice.monthBills(s, today.ym(), today)
            .filter { if (it.invoice) acc.id == s.accounts[0].id else byId[it.refId]?.accountId == acc.id }.sumOf { it.amount }
        return Finance.accountBalance(s, acc) - bills
    }

    /** O mesmo, somando as contas do Saldo atual: é o que dá para usar numa simulação sem faltar para o mês. */
    fun freeTotal(s: AppState, today: LocalDate): Cents =
        Finance.currentBalance(Finance.homeView(s)) - HomeAdvice.monthBills(s, today.ym(), today).sumOf { it.amount }

    fun grid(s: AppState, g: Goal, today: LocalDate): Grid {
        val cur = today.ym()
        val amounts = HashMap<YearMonth, Cents>()
        s.txs.filter { it.goalId == g.id && it.paid }.forEach { t -> amounts.merge(t.date.ym(), if (t.kind == Kind.EXPENSE) t.value else -t.value, Long::plus) }
        g.marks.forEach { (m, v) -> amounts.merge(m, v, Long::plus) }
        val complete = g.saved >= g.target
        val touched = (amounts.filterValues { it > 0 }.keys + g.closed).filter { !it.isAfter(cur) }
        val first = maxOf(touched.minOrNull() ?: cur, cur.minusMonths(11))
        val eta = Finance.goalPlan(s, g, today).eta
        // com a meta completa, a lista para no último mês guardado
        val end = if (complete) touched.maxOrNull() ?: cur else maxOf(eta ?: cur, cur)
        val all = ArrayList<Cell>()
        var more = 0
        var m = first
        while (!m.isAfter(end)) {
            val a = amounts[m] ?: 0L
            val state = when {
                m.isAfter(cur) -> State.FUTURE
                a > 0 && (m.isBefore(cur) || a >= g.monthly || m in g.closed || complete) -> State.DONE
                m in g.closed -> State.SKIPPED
                m == cur -> State.CURRENT
                else -> State.MISSED
            }
            if (all.size < MAX_CELLS) all.add(Cell(m, maxOf(0L, a), state)) else more++
            m = m.plusMonths(1)
        }
        val done = all.count { it.state == State.DONE }
        val left = all.count { it.state == State.CURRENT || it.state == State.FUTURE } + more
        return Grid(all, done, if (complete) 0 else left, more)
    }

    // ------------------------------------------------------------------ marcar e desmarcar
    /**
     * Guarda [value] no mês [ym]. [close] = o mês fica resolvido mesmo com menos do que o combinado (o que faltou vai
     * para o fim da meta). Mês passado leva a data do último dia dele; mês que ainda não chegou é recusado.
     */
    fun save(s: AppState, id: String, ym: YearMonth, value: Cents, today: LocalDate, close: Boolean = false): Outcome {
        val g = s.goals.firstOrNull { it.id == id } ?: return Outcome.Err("Meta", "Meta não encontrada.")
        if (ym.isAfter(today.ym())) return Outcome.Err("Mês que ainda não chegou", "Dá para guardar neste mês ou em um que já passou.")
        val v = minOf(value, g.target - g.saved)
        if (v <= 0) return Outcome.Err("Meta", "Não há valor para guardar neste mês.")
        val closed = if (close) g.closed + ym else g.closed - ym
        val next = g.copy(saved = g.saved + v, closed = closed, marks = if (g.outside) g.marks + (ym to (g.marks[ym] ?: 0L) + v) else g.marks)
        val goals = s.goals.map { if (it.id == id) next else it }
        if (g.outside) return Outcome.Ok(s.copy(goals = goals))
        val date = if (ym == today.ym()) today else ym.atEndOfMonth()
        val out = s.copy(goals = goals, txs = s.txs + Ops.goalTx(g.name, id, v, account(s, g).id, date))
        return s.growthError(out)?.let { Outcome.Err("Limite atingido", "$it Exclua itens antigos antes de criar novos.") } ?: Outcome.Ok(out)
    }

    /** Pular o mês: nada é guardado, e ele deixa de contar no previsto e no "falta guardar". */
    fun skip(s: AppState, id: String, ym: YearMonth): AppState = s.copy(goals = s.goals.map { if (it.id == id) it.copy(closed = it.closed + ym) else it })

    /** Desmarca o mês: o que foi guardado nele sai da meta e volta para a conta (o lançamento some). */
    fun undo(s: AppState, id: String, ym: YearMonth): Outcome {
        val g = s.goals.firstOrNull { it.id == id } ?: return Outcome.Err("Meta", "Meta não encontrada.")
        val txs = s.txs.filter { it.goalId == id && it.date.ym() == ym }
        if (txs.any { it.kind == Kind.INCOME }) return Outcome.Err("Este mês tem retirada",
            "Você guardou e retirou dinheiro neste mês. Para acertar, abra Editar meta ou exclua o lançamento em Lançamentos.")
        val v = txs.sumOf { it.value } + (g.marks[ym] ?: 0L)
        if (v > g.saved) return Outcome.Err("Não dá para desmarcar", "Parte desse dinheiro já foi retirada da meta.")
        val ids = txs.mapTo(HashSet()) { it.id }
        return Outcome.Ok(s.copy(txs = s.txs.filterNot { it.id in ids },
            goals = s.goals.map { if (it.id == id) it.copy(saved = it.saved - v, closed = it.closed - ym, marks = it.marks - ym) else it }))
    }
}
