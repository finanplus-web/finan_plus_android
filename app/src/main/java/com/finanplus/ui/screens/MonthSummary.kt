// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.finanplus.R
import com.finanplus.core.Money
import com.finanplus.core.Totals
import com.finanplus.ui.components.Giant
import com.finanplus.ui.components.Ico
import com.finanplus.ui.components.InsetStat
import com.finanplus.ui.components.TilePair
import com.finanplus.ui.components.LocalPrivacy
import com.finanplus.ui.theme.Fin

/**
 * Resumo do mês de Lançamentos (lista e calendário) com os números do glossário único (core/Totals.kt).
 * Um número em destaque e as linhas rotuladas que somam até ele: saldo atual + a receber − a pagar − metas = previsto.
 * [accumulate] = opção "Cálculo do saldo › Saldo acumulado entre os meses": desligada, o destaque é o resultado do mês.
 */
@Composable
fun MonthSummaryCard(t: Totals.Month, accumulate: Boolean, modifier: Modifier = Modifier, top: @Composable () -> Unit = {}) {
    val p = Fin.c
    val hide = LocalPrivacy.current
    val past = t.whenIs == Totals.When.PAST
    val (title, main) = when {
        accumulate && past -> stringResource(R.string.ms_balance_end) to t.closing
        accumulate -> stringResource(R.string.ms_forecast_end) to t.closing
        past -> stringResource(R.string.ms_result) to t.result
        else -> stringResource(if (t.resultForecast < 0) R.string.ms_result_forecast_neg else R.string.ms_result_forecast) to t.resultForecast
    }
    Column(modifier.padding(bottom = 6.dp)) {
        top()
        Giant(title, main, centered = true)
        // as partes que somam até o número de cima, duas por linha; o que é zero não ocupa lugar
        val cells = buildList<@Composable (Modifier) -> Unit> {
            fun cell(icon: Ico, label: Int, value: Long, tint: Color, color: Color = p.text) = add { m -> InsetStat(icon, tint, stringResource(label), value, m, color = color) }
            if (accumulate) cell(
                Ico.BANK, when (t.whenIs) { Totals.When.CURRENT -> R.string.ms_balance_now; Totals.When.FUTURE -> R.string.ms_forecast_start; Totals.When.PAST -> R.string.ms_balance_start },
                t.opening, p.accent, if (t.opening < 0) p.red else p.text,
            )
            if (past || !accumulate) {
                cell(Ico.UP, R.string.ms_in, t.realizedIn, p.green)
                cell(Ico.DOWN, R.string.ms_out, t.realizedOut, p.red)
                if (t.goalsSaved != 0L) cell(Ico.GOAL, R.string.ms_goals_saved, t.goalsSaved, p.goal)
            }
            if (t.toReceive > 0) cell(Ico.UP, if (past) R.string.ms_left_to_receive else R.string.ms_to_receive, t.toReceive, if (past) p.muted else p.green)
            if (t.toPay > 0) cell(Ico.DOWN, if (past) R.string.ms_left_to_pay else R.string.ms_to_pay, t.toPay, if (past) p.muted else p.red)
            if (!past && t.goalsPlanned > 0) cell(Ico.GOAL, R.string.ms_goals_planned, t.goalsPlanned, p.goal)
        }
        StatGrid(cells, Modifier.padding(top = 4.dp))
        // com saldo acumulado, o que já foi realizado não aparece nas partes: fica dito aqui
        if (accumulate && !hide && !past && (t.realizedOut > 0 || t.goalsSaved > 0)) Text(
            when {
                t.realizedOut > 0 && t.goalsSaved > 0 -> stringResource(R.string.ms_note_out_goals, Money.format(t.realizedOut), Money.format(t.goalsSaved))
                t.realizedOut > 0 -> stringResource(R.string.ms_note_out, Money.format(t.realizedOut))
                else -> stringResource(R.string.ms_note_goals, Money.format(t.goalsSaved))
            } + " " + stringResource(R.string.ms_note_card),
            style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(top = 10.dp, start = 6.dp, end = 6.dp),
        )
        if (accumulate && !past && t.goalsPlanned == 0L && t.goalsSaved > 0) Text(
            stringResource(R.string.ms_note_goal_once), style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(top = 2.dp, start = 6.dp, end = 6.dp),
        )
    }
}

/** Valores do resumo, dois por linha (um por linha com letra muito grande); o que sobra ocupa a linha toda. */
@Composable
internal fun StatGrid(cells: List<@Composable (Modifier) -> Unit>, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        cells.chunked(2).forEach { row -> if (row.size == 2) TilePair(row[0], row[1]) else row[0](Modifier.fillMaxWidth()) }
    }
}

/** Calendário: o previsto do mês e, embaixo, o que falta receber e pagar. São os mesmos números da lista. */
@Composable
fun MonthTotalsHead(t: Totals.Month, modifier: Modifier = Modifier) {
    val p = Fin.c
    val past = t.whenIs == Totals.When.PAST
    Column(modifier.padding(bottom = 10.dp)) {
        Giant(stringResource(if (past) R.string.ms_balance_end else R.string.ms_forecast_end), t.closing, centered = true)
        TilePair(
            { m -> InsetStat(Ico.UP, p.green, stringResource(if (past) R.string.ms_in else R.string.ms_to_receive), if (past) t.realizedIn else t.toReceive, m) },
            { m ->
                InsetStat(
                    Ico.DOWN, p.red, stringResource(if (past) R.string.ms_out else if (t.goalsPlanned > 0) R.string.ms_to_pay_goals else R.string.ms_to_pay),
                    if (past) t.realizedOut + t.goalsSaved else t.toPay + t.goalsPlanned, m,
                )
            },
        )
    }
}
