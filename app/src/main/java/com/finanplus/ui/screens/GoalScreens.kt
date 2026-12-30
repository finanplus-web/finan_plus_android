// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finanplus.core.AppState
import com.finanplus.core.Cents
import com.finanplus.core.Feature
import com.finanplus.core.Features
import com.finanplus.core.Finance
import com.finanplus.core.Goal
import com.finanplus.core.GoalMonths
import com.finanplus.core.Money
import com.finanplus.core.MonthCalendar
import com.finanplus.core.MoneyView
import com.finanplus.core.Simulator
import com.finanplus.core.ym
import com.finanplus.data.Repo
import com.finanplus.ui.LocalNav
import com.finanplus.ui.Nav
import com.finanplus.ui.Sheet
import com.finanplus.ui.components.AppIcon
import com.finanplus.ui.components.BackLink
import com.finanplus.ui.components.Bar
import com.finanplus.ui.components.BlockButton
import com.finanplus.ui.components.Dialogs
import com.finanplus.ui.components.Glass
import com.finanplus.ui.components.Ico
import com.finanplus.ui.components.LocalDialogs
import com.finanplus.ui.components.LocalPrivacy
import com.finanplus.ui.components.LocalToday
import com.finanplus.ui.components.MoneyText
import com.finanplus.ui.components.Panel
import com.finanplus.ui.components.PanelRow
import com.finanplus.ui.components.PrimaryButton
import com.finanplus.ui.components.RowRule
import com.finanplus.ui.components.Tone
import com.finanplus.ui.components.TopAction
import com.finanplus.ui.components.TopActions
import com.finanplus.ui.components.bigText
import com.finanplus.ui.components.br
import com.finanplus.ui.components.sensitive
import com.finanplus.ui.theme.BigMoney
import com.finanplus.ui.theme.Fin
import java.time.LocalDate
import java.time.YearMonth

/*
 * Metas mês a mês (METAS.md): a lista abre com o que falta guardar neste mês, e a tela de cada meta mostra os
 * meses para marcar. As contas ficam em core/GoalMonths.kt.
 */

private fun moneyOf(v: Cents, hide: Boolean) = if (hide) "R$ ••••" else Money.format(v)
private fun month(ym: YearMonth) = MonthCalendar.monthName(ym)

/** Guardar o mês: quando o valor não cabe na conta, abre a folha com as saídas; senão, guarda na hora. */
private fun saveMonth(nav: Nav, dialogs: Dialogs, id: String, ym: YearMonth, value: Cents, today: LocalDate) {
    val s = Repo.state.value
    val g = s.goals.firstOrNull { it.id == id } ?: return
    fun commit() { Repo.commit(GoalMonths.save(Repo.state.value, id, ym, value, today))?.let { dialogs.notice(it.title, it.message) } }
    if (ym != today.ym()) {
        val acc = GoalMonths.account(s, g).name
        dialogs.confirm("Guardar ${month(ym)}?",
            if (g.outside) "${moneyOf(value, s.privacy)} entram na meta como guardados em ${month(ym)}. O saldo não muda."
            else "${moneyOf(value, s.privacy)} saem de $acc e vão para a meta, com a data de ${ym.atEndOfMonth().br()}.", ok = "Guardar") { commit() }
        return
    }
    if (!g.outside && GoalMonths.free(s, GoalMonths.account(s, g).id, today) < value) nav.open(Sheet.GoalShort(id)) else commit()
}

/** Desmarcar um mês devolve o dinheiro para a conta: sempre pergunta antes. */
private fun undoMonth(dialogs: Dialogs, id: String, ym: YearMonth) {
    val s = Repo.state.value
    val g = s.goals.firstOrNull { it.id == id } ?: return
    fun commit() { Repo.commit(GoalMonths.undo(Repo.state.value, id, ym))?.let { dialogs.notice(it.title, it.message) } }
    val v = GoalMonths.saved(s, g, ym)
    if (v <= 0) { commit(); return } // mês pulado: só volta a contar
    val back = s.txs.filter { it.goalId == id && it.date.ym() == ym }.map { it.accountId }.distinct()
    val name = back.singleOrNull()?.let { s.account(it)?.name }
    dialogs.confirm("Desmarcar ${month(ym)}?",
        if (back.isEmpty()) "${moneyOf(v, s.privacy)} saem da meta. O saldo da conta não muda."
        else "${moneyOf(v, s.privacy)} saem da meta e voltam para ${name ?: "a conta"}.",
        ok = if (back.isEmpty()) "Desmarcar" else "Devolver para a conta", cancel = "Deixar na meta") { commit() }
}

/** "termina em agosto de 2027", com o aviso quando passa do prazo. */
private fun endText(s: AppState, g: Goal, today: LocalDate): String {
    val plan = Finance.goalPlan(s, g, today)
    return when {
        plan.done -> "meta atingida"
        plan.eta != null -> "termina em ${Simulator.monthYear(plan.eta)}" + if (plan.late) " (após o prazo)" else ""
        g.deadline != null -> "prazo ${g.deadline.br()}"
        else -> "sem valor por mês"
    }
}

/** Meu dinheiro › Metas. */
@Composable
internal fun GoalsListContent(s: AppState) {
    val nav = LocalNav.current
    val p = Fin.c
    val hide = LocalPrivacy.current
    val today = LocalToday.current
    val dialogs = LocalDialogs.current
    val ym = today.ym()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // o que falta guardar neste mês, com o botão que resolve ao lado de cada meta
        val rows = s.goals.filter { it.monthly > 0 }.map { Triple(it, GoalMonths.want(s, it, today), GoalMonths.saved(s, it, ym)) }
            .filter { (g, want, got) -> want > 0 || got > 0 || ym in g.closed }
        if (rows.isNotEmpty()) {
            val left = rows.sumOf { it.second }
            Glass(padding = 0.dp, brush = goalBrush()) {
                Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 2.dp)) {
                    Text(if (left > 0) "Falta guardar em ${month(ym)}" else "Guardado em ${month(ym)}", style = MaterialTheme.typography.bodyMedium, color = p.muted)
                    MoneyText(if (left > 0) left else rows.sumOf { it.third }, style = BigMoney.copy(fontSize = 35.sp))
                }
                rows.forEachIndexed { i, (g, want, got) ->
                    if (i > 0) RowRule()
                    MonthRow(g, want, got, skipped = ym in g.closed && got <= 0, hide) { if (want > 0) saveMonth(nav, dialogs, g.id, ym, want, today) else undoMonth(dialogs, g.id, ym) }
                }
                Spacer(Modifier.size(6.dp))
            }
            val inside = rows.any { !it.first.outside }
            Text(
                if (left > 0) (if (inside) "O valor sai da conta e vai para a meta. Não conta como despesa." else "Você guarda por fora: marcar não mexe no saldo.")
                else "Tudo certo neste mês. Toque em Guardado para desfazer.",
                Modifier.padding(horizontal = 6.dp), style = MaterialTheme.typography.bodyMedium, color = p.muted,
            )
        }
        if (s.goals.isNotEmpty()) Panel {
            s.goals.forEachIndexed { i, g ->
                if (i > 0) RowRule()
                val pct = MoneyView.pct(g.saved, g.target)
                Column(Modifier.fillMaxWidth().clickable(role = Role.Button) { nav.moneyPage = PAGE_GOAL + g.id }.padding(horizontal = 18.dp, vertical = 14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(g.name, Modifier.weight(1f).padding(end = 10.dp), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        if (!bigText()) MoneyText(g.saved, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold))
                    }
                    if (bigText()) MoneyText(g.saved, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold))
                    Bar(if (g.target > 0) g.saved.toFloat() / g.target else 0f, p.goal, Modifier.padding(vertical = 8.dp).sensitive(hide))
                    Row {
                        Text(endText(s, g, today), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = p.muted)
                        Text("$pct%", style = MaterialTheme.typography.bodyMedium, color = p.muted)
                    }
                }
            }
        }
        PrimaryButton("Criar meta") { nav.open(Sheet.GoalEdit()) }
        if (Features.visible(s, Feature.SIMULATOR)) Panel {
            PanelRow("E se…?", subtitle = "Teste antes de criar uma meta", icon = Ico.SCIENCE, tone = Tone.NEUTRAL, first = true, chevron = true, onClick = { nav.moneyPage = PAGE_WHATIF_SAVE })
        }
    }
}

@Composable
private fun goalBrush() = washBrush(Tone.GOAL, Tone.GOAL).let { b ->
    // um tom só, clareando para o canto: o mesmo âmbar das metas, sem competir com os botões
    val p = Fin.c
    if (p.dark) b else androidx.compose.ui.graphics.Brush.linearGradient(listOf(p.washGoal, androidx.compose.ui.graphics.lerp(p.washGoal, Color.White, 0.5f)))
}

@Composable
private fun MonthRow(g: Goal, want: Cents, got: Cents, skipped: Boolean, hide: Boolean, onTap: () -> Unit) {
    val p = Fin.c
    val label = when { want > 0 -> "Guardar"; skipped -> "Pulado"; else -> "Guardado" }
    val button: @Composable () -> Unit = {
        val done = want == 0L
        Box(
            Modifier.widthIn(min = 108.dp).heightIn(min = 48.dp).clip(RoundedCornerShape(50))
                .background(when { !done -> p.ink; skipped -> p.washGray; else -> p.washGreen })
                .clickable(role = Role.Button, onClick = onTap).semantics { contentDescription = "$label ${g.name}" }.padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) { Text(label, color = when { !done -> p.onInk; skipped -> p.muted; else -> p.green }, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1) }
    }
    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 18.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 10.dp)) {
            Text(g.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                when { want > 0 && got > 0 -> "faltam ${moneyOf(want, hide)}"; want > 0 -> moneyOf(want, hide); skipped -> "nada neste mês"; else -> moneyOf(got, hide) } + if (g.outside) " · por fora" else "",
                style = MaterialTheme.typography.bodyMedium, color = p.muted,
            )
            if (bigText()) button()
        }
        if (!bigText()) button()
    }
}

/** Uma meta: quanto já tem, de onde sai o dinheiro e os meses para marcar. */
@Composable
internal fun GoalDetailContent(s: AppState, g: Goal) {
    val nav = LocalNav.current
    val p = Fin.c
    val hide = LocalPrivacy.current
    val today = LocalToday.current
    val dialogs = LocalDialogs.current
    val ym = today.ym()
    val plan = Finance.goalPlan(s, g, today)
    val grid = remember(s, g, today) { GoalMonths.grid(s, g, today) }
    val want = GoalMonths.want(s, g, today)
    val got = GoalMonths.saved(s, g, ym)
    val acc = GoalMonths.account(s, g)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { BackLink("Metas") { nav.moneyPage = PAGE_GOALS } }
        TopActions { TopAction(Ico.EDIT, "Editar meta") { nav.open(Sheet.GoalEdit(g.id)) } }
    }
    Text(g.name, Modifier.padding(start = 4.dp, bottom = 10.dp).semantics { heading() }, style = MaterialTheme.typography.headlineSmall.copy(fontSize = 25.sp))
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Glass(padding = 18.dp, brush = goalBrush()) {
            Row {
                Text("Guardado na meta", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = p.muted)
                Text("${MoneyView.pct(g.saved, g.target)}%", style = MaterialTheme.typography.bodyMedium, color = p.muted)
            }
            MoneyText(g.saved, style = BigMoney.copy(fontSize = 35.sp))
            Bar(if (g.target > 0) g.saved.toFloat() / g.target else 0f, p.goal, Modifier.padding(top = 6.dp, bottom = 10.dp).sensitive(hide))
            Text(
                if (plan.done) "Meta atingida: ${moneyOf(g.target, hide)}."
                else "Faltam ${moneyOf(plan.remaining, hide)} de ${moneyOf(g.target, hide)}." + (plan.eta?.let { " Termina em ${Simulator.monthYear(it)}." } ?: ""),
                style = MaterialTheme.typography.bodyMedium, color = p.muted,
            )
            if (!plan.done && g.deadline != null) Text(
                when {
                    plan.pastDue -> "O prazo era ${g.deadline.br()}."
                    plan.late && plan.needed != null -> "Para o prazo de ${g.deadline.br()}, precisa de ${moneyOf(plan.needed, hide)} por mês."
                    else -> "Prazo: ${g.deadline.br()}."
                },
                style = MaterialTheme.typography.bodyMedium, color = if (plan.late || plan.pastDue) p.warning else p.muted,
            )
        }
        Panel {
            if (g.outside) PanelRow("Guardo por fora", subtitle = "Marcar um mês não mexe no saldo", first = true, chevron = true, onClick = { nav.open(Sheet.GoalEdit(g.id)) })
            else PanelRow(acc.name, subtitle = "O valor sai desta conta", first = true, onClick = { nav.open(Sheet.GoalEdit(g.id)) },
                trailing = { MoneyText(Finance.accountBalance(s, acc), style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold)) })
        }
        if (g.monthly > 0) Glass(padding = 14.dp) {
            Row(Modifier.padding(start = 4.dp, end = 4.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("${moneyOf(g.monthly, hide)} por mês", Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Text(if (plan.done) "${grid.done} guardados" else "${grid.done} de ${grid.done + grid.left}", style = MaterialTheme.typography.bodyMedium, color = p.muted)
            }
            val cols = if (bigText()) 3 else 5
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                grid.cells.chunked(cols).forEach { line ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        line.forEach { c ->
                            MonthCell(c, ym, hide, Modifier.weight(1f), when (c.state) {
                                GoalMonths.State.CURRENT -> ({ saveMonth(nav, dialogs, g.id, ym, want, today) })
                                GoalMonths.State.MISSED -> ({ saveMonth(nav, dialogs, g.id, c.ym, minOf(g.monthly, plan.remaining), today) })
                                GoalMonths.State.DONE, GoalMonths.State.SKIPPED -> ({ undoMonth(dialogs, g.id, c.ym) })
                                GoalMonths.State.FUTURE -> null
                            })
                        }
                        repeat(cols - line.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
            if (grid.more > 0) Text("e mais ${grid.more} ${if (grid.more == 1) "mês" else "meses"}", Modifier.padding(start = 4.dp, top = 8.dp), style = MaterialTheme.typography.bodyMedium, color = p.muted)
        } else if (!plan.done) Glass(padding = 18.dp) {
            Text("Diga quanto quer guardar por mês para marcar os meses aqui.", style = MaterialTheme.typography.bodyMedium, color = p.muted)
            BlockButton("Escolher o valor por mês", Modifier.fillMaxWidth().padding(top = 12.dp)) { nav.open(Sheet.GoalEdit(g.id)) }
        }
        if (want > 0) {
            Text(if (g.outside) "Marque quando guardar. O saldo da conta não muda." else "Ao marcar, o dinheiro sai da conta e vai para a meta. Não conta como despesa.",
                Modifier.padding(horizontal = 6.dp), style = MaterialTheme.typography.bodyMedium, color = p.muted)
            MainButton("Guardar ${moneyOf(want, hide)} de ${month(ym)}", p.ink, p.onInk) { saveMonth(nav, dialogs, g.id, ym, want, today) }
        } else if (g.monthly > 0 && (got > 0 || ym in g.closed)) {
            Text(if (got <= 0) "Você pulou este mês." else if (g.outside) "${moneyOf(got, hide)} guardados neste mês." else "${moneyOf(got, hide)} foram para a meta neste mês. O lançamento está em Lançamentos.",
                Modifier.padding(horizontal = 6.dp), style = MaterialTheme.typography.bodyMedium, color = p.muted)
            MainButton(if (got > 0) "${month(ym).replaceFirstChar { it.uppercase() }} guardado · desfazer" else "Voltar a guardar neste mês", p.washGreen, p.green) { undoMonth(dialogs, g.id, ym) }
        }
    }
}

@Composable
private fun MainButton(text: String, bg: Color, fg: Color, onClick: () -> Unit) = Box(
    Modifier.fillMaxWidth().heightIn(min = 54.dp).clip(RoundedCornerShape(50)).background(bg).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 18.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
) { Text(text, color = fg, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center) }

private fun cellName(ym: YearMonth) = month(ym).let { if (it.length <= 4) it else it.take(3) + "." }

@Composable
private fun MonthCell(c: GoalMonths.Cell, cur: YearMonth, hide: Boolean, modifier: Modifier, onTap: (() -> Unit)?) {
    val p = Fin.c
    val done = c.state == GoalMonths.State.DONE
    val current = c.state == GoalMonths.State.CURRENT
    val missed = c.state == GoalMonths.State.MISSED
    val say = "${month(c.ym)} de ${c.ym.year}, " + when (c.state) {
        GoalMonths.State.DONE -> "guardado, ${if (hide) "valor oculto" else Money.format(c.amount)}"
        GoalMonths.State.CURRENT -> if (c.amount > 0) "guardado em parte" else "falta guardar"
        GoalMonths.State.MISSED -> "não guardado"
        GoalMonths.State.SKIPPED -> "pulado"
        GoalMonths.State.FUTURE -> "ainda não chegou"
    }
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier.heightIn(min = 70.dp).clip(shape).background(when { done -> p.washGoal; current -> p.washBlue; else -> p.washGray.copy(alpha = 0.45f) })
            .then(if (current) Modifier.border(2.dp, p.accent, shape) else Modifier)
            .then(if (onTap != null) Modifier.clickable(role = Role.Button, onClick = onTap) else Modifier)
            .clearAndSetSemantics { contentDescription = say; if (onTap != null) { role = Role.Button; onClick { onTap(); true } } }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        val ring = when { done -> p.goal; current -> p.accent; missed -> p.warning; else -> p.disabled }
        Box(
            Modifier.size(26.dp).clip(CircleShape).then(if (done) Modifier.background(p.goal) else Modifier.border(2.dp, ring, CircleShape)),
            contentAlignment = Alignment.Center,
        ) {
            if (done) AppIcon(Ico.CHECK, if (p.dark) Color(0xFF0B0E16) else Color.White, size = 15.dp)
            else if (c.state == GoalMonths.State.SKIPPED) AppIcon(Ico.REMOVE, p.muted, size = 13.dp)
        }
        // janeiro de outro ano mostra o ano, para a lista não confundir
        Text(cellName(c.ym) + if (c.ym.monthValue == 1 && c.ym.year != cur.year) " ${c.ym.year % 100}" else "", Modifier.padding(top = 5.dp),
            fontSize = 13.5.sp, fontWeight = FontWeight.Medium, color = when { done -> p.goal; c.state == GoalMonths.State.FUTURE -> p.muted; else -> p.text }, maxLines = 1)
    }
}

/** O valor do mês não cabe no que sobra na conta: guardar o que cabe, guardar tudo mesmo assim ou pular. */
@Composable
internal fun GoalShortSheet(s: AppState, id: String, close: () -> Unit) {
    val p = Fin.c
    val hide = LocalPrivacy.current
    val today = LocalToday.current
    val dialogs = LocalDialogs.current
    val g = s.goals.firstOrNull { it.id == id }
    val want = g?.let { GoalMonths.want(s, it, today) } ?: 0L
    // depois de guardar (ou se a meta sumiu), não há mais o que decidir
    if (g == null || want <= 0) { androidx.compose.runtime.LaunchedEffect(Unit) { close() }; return }
    val ym = today.ym()
    val acc = GoalMonths.account(s, g)
    val balance = Finance.accountBalance(s, acc)
    val free = GoalMonths.free(s, acc.id, today)
    val fits = free.coerceIn(0L, want)
    var pick by rememberSaveable { mutableStateOf(if (fits > 0) "cabe" else "pular") }
    Header("${moneyOf(want, hide)} não cabem neste mês",
        if (free > 0) "Depois das contas que ainda vencem, sobram ${moneyOf(free, hide)} em ${acc.name}."
        else "${acc.name} tem ${moneyOf(balance, hide)}, e as contas que ainda vencem usam tudo.")
    /** como a meta fica se este mês receber só [now] */
    fun later(now: Cents) = "A meta termina em ${Simulator.monthYear(ym.plusMonths((maxOf(0L, g.target - g.saved - now) + g.monthly - 1) / g.monthly))}."
    if (fits > 0) Choice(pick == "cabe", "Guardar ${moneyOf(fits, hide)}", "O que cabe sem faltar para as contas.") { pick = "cabe" }
    Choice(pick == "tudo", "Guardar os ${moneyOf(want, hide)}",
        if (balance < want) "A conta fica negativa em ${moneyOf(want - balance, hide)}." else "Vão faltar ${moneyOf(want - free, hide)} para as contas.") { pick = "tudo" }
    Choice(pick == "pular", "Pular ${month(ym)}", "Nada sai da conta.") { pick = "pular" }
    Text(
        when (pick) {
            "cabe" -> "O que faltou entra no fim da meta. ${later(fits)}"
            "tudo" -> later(want)
            else -> later(0L)
        },
        Modifier.padding(horizontal = 4.dp, vertical = 10.dp), style = MaterialTheme.typography.bodyMedium, color = p.muted,
    )
    PrimaryButton(when (pick) { "cabe" -> "Guardar ${moneyOf(fits, hide)}"; "tudo" -> "Guardar ${moneyOf(want, hide)}"; else -> "Pular ${month(ym)}" }) {
        when (pick) {
            "pular" -> { Repo.replace(GoalMonths.skip(Repo.state.value, id, ym)); close() }
            else -> apply(GoalMonths.save(Repo.state.value, id, ym, if (pick == "cabe") fits else want, today, close = pick == "cabe"), dialogs, close)
        }
    }
    BlockButton("Cancelar", Modifier.fillMaxWidth().padding(top = 8.dp), quiet = true, onClick = close)
}

/** Opção de uma escolha, com a explicação embaixo. */
@Composable
internal fun Choice(on: Boolean, title: String, text: String, onPick: () -> Unit) {
    val p = Fin.c
    val shape = RoundedCornerShape(22.dp)
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).heightIn(min = 68.dp).clip(shape).background(if (on) p.washBlue else com.finanplus.ui.components.controlColor())
            .then(if (on) Modifier.border(2.dp, p.accent, shape) else Modifier)
            .clickable(role = Role.RadioButton, onClick = onPick).semantics { selected = on }.padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(22.dp).border(if (on) 7.dp else 2.dp, if (on) p.accent else p.muted, CircleShape))
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(text, style = MaterialTheme.typography.bodyMedium, color = if (on) p.text else p.muted)
        }
    }
}
