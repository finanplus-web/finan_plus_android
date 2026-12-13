// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

import java.time.LocalDate

/**
 * Primeiro minuto (PRIMEIRO-MINUTO.md): três perguntas na primeira abertura (saldo de hoje, salário e contas fixas)
 * que montam o mês antes do primeiro lançamento, para o Início não abrir zerado.
 *
 * Tudo vira dado comum do app: o saldo de hoje é o saldo inicial da conta principal, e o salário e as contas são
 * recorrências mensais a partir de hoje. O que já caiu neste mês está no saldo de hoje, então uma recorrência cujo
 * dia já passou só começa no mês que vem (é o que [Finance.generateRecurring] faz com a data de início).
 */
object FirstSetup {
    data class Bill(val name: String, val category: String, val value: String = "", val day: Int = 10, val on: Boolean = false)

    data class Draft(
        val balance: String = "",
        val salary: String = "",
        val salaryDay: Int = 5,
        val bills: List<Bill> = SUGGESTED,
    )

    /** Sugestões da terceira pergunta: as contas fixas mais comuns, cada uma na categoria padrão que combina. */
    val SUGGESTED = listOf(
        Bill("Aluguel", "Moradia", day = 10),
        Bill("Condomínio", "Moradia", day = 10),
        Bill("Luz", "Moradia", day = 15),
        Bill("Água", "Moradia", day = 15),
        Bill("Internet", "Moradia", day = 20),
        Bill("Celular", "Outros", day = 20),
        Bill("Streaming", "Lazer", day = 25),
    )

    /** Quantas contas a pessoa pode criar aqui (o resto fica em Meu dinheiro › Recorrências). */
    const val MAX_BILLS = 12

    /**
     * Aplica as respostas a [s] (o estado vazio da primeira abertura). Campos em branco são pulados:
     * sem salário, nenhuma receita é criada; conta desmarcada não entra. Conta marcada sem valor é erro,
     * para a pessoa não achar que ela entrou na previsão.
     */
    fun apply(s: AppState, d: Draft, today: LocalDate): Outcome {
        val balance = if (d.balance.isBlank()) 0L else Money.parse(d.balance)
            ?: return Outcome.Err("Revise o saldo", "Saldo de hoje inválido. Ex.: 1.250,00 ou -300")
        val main = s.accounts.firstOrNull { it.id == AppState.MAIN_ACCOUNT } ?: s.accounts.first()
        var next = s.copy(accounts = s.accounts.map { if (it.id == main.id) it.copy(initial = balance) else it })

        if (d.salary.isNotBlank()) {
            val o = Ops.saveRecurring(
                next, null, Kind.INCOME, "Salário", d.salary, d.salaryDay.toString(), category(next, Kind.INCOME, "Salário"),
                main.id, "", true, today, today,
            )
            next = when (o) {
                is Outcome.Ok -> o.state
                is Outcome.Err -> return Outcome.Err("Revise o salário", "Salário inválido. Ex.: 3.000,00")
            }
        }
        for (b in d.bills.filter { it.on }.take(MAX_BILLS)) {
            val name = b.name.trim()
            if (name.isEmpty()) return Outcome.Err("Revise as contas", "Dê um nome para a conta ou desmarque ela.")
            if (b.value.isBlank()) return Outcome.Err("Revise as contas", "Informe o valor de \"$name\" ou desmarque essa conta.")
            val o = Ops.saveRecurring(
                next, null, Kind.EXPENSE, name, b.value, b.day.toString(), category(next, Kind.EXPENSE, b.category),
                main.id, "", true, today, today,
            )
            next = when (o) {
                is Outcome.Ok -> o.state
                is Outcome.Err -> return Outcome.Err("Revise as contas", "Valor de \"$name\" inválido. Ex.: 99,90")
            }
        }
        return Outcome.Ok(next)
    }

    /** Previsto no fim do mês com as respostas até aqui (o mesmo número do Início), ou null se algo está inválido. */
    fun preview(s: AppState, d: Draft, today: LocalDate): Cents? {
        // a prévia ignora contas marcadas ainda sem valor (a pessoa está digitando); [apply] cobra o valor no fim
        val typing = d.copy(bills = d.bills.map { if (it.on && it.value.isBlank()) it.copy(on = false) else it })
        val o = apply(s, typing, today) as? Outcome.Ok ?: return null
        return Totals.forecastAt(o.state, today.withDayOfMonth(today.lengthOfMonth()), today)
    }

    /** A categoria pedida, se existe; senão a primeira do tipo (a pessoa pode ter renomeado as padrão). */
    private fun category(s: AppState, kind: Kind, wanted: String): String =
        s.cats.of(kind).firstOrNull { it.equals(wanted, ignoreCase = true) } ?: s.cats.of(kind).first()
}
