// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.screens

import androidx.compose.ui.platform.testTag
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finanplus.R
import com.finanplus.core.AppState
import com.finanplus.core.Finance
import com.finanplus.core.HomeAdvice
import com.finanplus.core.Kind
import com.finanplus.core.Money
import com.finanplus.core.MonthCalendar
import com.finanplus.core.Period
import com.finanplus.core.ym
import com.finanplus.ui.LocalNav
import com.finanplus.ui.Sheet
import com.finanplus.ui.components.AppIcon
import com.finanplus.ui.components.BlockButton
import com.finanplus.ui.components.KeyValue
import com.finanplus.ui.components.Panel
import com.finanplus.ui.components.PanelRow
import com.finanplus.ui.components.Tile
import com.finanplus.ui.components.TilePair
import com.finanplus.ui.components.TopAction
import com.finanplus.ui.components.TopActions
import com.finanplus.ui.components.controlColor
import com.finanplus.ui.components.heroBrush
import com.finanplus.ui.theme.BigMoney
import com.finanplus.ui.theme.TileMoney
import com.finanplus.ui.components.BR
import com.finanplus.ui.components.Bar
import com.finanplus.ui.components.Glass
import com.finanplus.ui.components.Ico
import com.finanplus.ui.components.LocalPrivacy
import com.finanplus.ui.components.LocalToday
import com.finanplus.ui.components.MoneyText
import com.finanplus.ui.components.Tone
import com.finanplus.ui.components.sensitive
import com.finanplus.ui.screenPadding
import com.finanplus.ui.theme.Fin
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

/** "03 de Outubro de 2026" — nomes próprios, sem depender do idioma do aparelho. */
fun fullDate(d: LocalDate): String =
    String.format(java.util.Locale.ROOT, "%02d de %s de %d", d.dayOfMonth, com.finanplus.core.assist.Br.MONTHS[d.monthValue - 1].replaceFirstChar { it.uppercase() }, d.year)

fun YearMonth.label(): String = format(DateTimeFormatter.ofPattern("MMM 'de' yyyy", BR))

private val DM: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM")

/**
 * Início (ver INICIO.md): saldo atual e previsto num cartão só; "Falta receber" e "Falta pagar";
 * o aviso principal do Assistente; e os próximos vencimentos agrupados por data.
 * Os números vêm das mesmas funções de antes (Finance e Period): esta tela só organiza.
 */
@Composable
fun HomeScreen(s: AppState, listState: LazyListState = rememberLazyListState()) {
    val nav = LocalNav.current
    val p = Fin.c
    val hide = LocalPrivacy.current
    val today = LocalToday.current
    val ym = today.ym()
    val flow = Finance.monthFlow(s, ym)
    // contas isoladas (SALDO-ISOLADO.md) ficam fora do Saldo atual e do Previsto do Início
    val sTotal = remember(s) { Finance.homeView(s) }
    val isolated = remember(s) { Finance.isolatedBalance(s) }
    val isolatedCount = s.accounts.count { !it.inTotal }
    val balance = Finance.currentBalance(sTotal)
    val projectionEnd = ym.atEndOfMonth()
    // glossário único (core/Totals.kt): o mesmo previsto, a receber e a pagar de Lançamentos e do widget
    val totals = remember(sTotal, ym, today) { com.finanplus.core.Totals.month(sTotal, ym, today) }
    val future = totals.closing
    val groups = remember(s, today) { HomeAdvice.upcoming(s, today) }
    val monthFrom = ym.atDay(1)

    val money = rememberMoneyFmt()
    fun visible(f: com.finanplus.core.Feature) = com.finanplus.core.Features.visible(s, f)
    val firstDay = s.txs.isEmpty()
    // só quem tem o recurso à vista e algo para mostrar ganha bloco: nada fica vazio nem deixa buraco
    val invoice = remember(s, today) { com.finanplus.core.MoneyView.cards(s, today).firstOrNull { it.invoice != null } }
    val usage = remember(s, today) { Finance.budgetUsage(s, ym) }
    val tightest = s.limits.filter { it.value > 0 }.maxByOrNull { (c, l) -> (usage[c] ?: 0L).toDouble() / l }

    LazyColumn(state = listState, contentPadding = screenPadding(), modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // topo: o dia de hoje e os três botões (calendário, ocultar valores, Ajustes)
        item {
            // data dinâmica (ex.: "Quinta, 8 de outubro"); muda sozinha com o dia
            val title = MonthCalendar.dayTitle(today, today)
            Row(Modifier.fillMaxWidth().padding(start = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).semantics(mergeDescendants = true) { heading() }) {
                    Text(title.substringBefore(", "), style = MaterialTheme.typography.headlineMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(title.substringAfter(", "), style = MaterialTheme.typography.bodyMedium, color = p.muted)
                }
                TopActions {
                    if (visible(com.finanplus.core.Feature.CALENDAR)) TopAction(Ico.CALENDAR, "Calendário") { nav.movesView = com.finanplus.ui.MovesView.CALENDAR; nav.tab = com.finanplus.ui.Tab.MOVES }
                    TopAction(if (hide) Ico.EYE_OFF else Ico.EYE, if (hide) "Mostrar valores financeiros" else "Ocultar valores financeiros") {
                        com.finanplus.data.Repo.update { it.copy(privacy = !it.privacy) }
                    }
                    // Ajustes não fica na barra inferior (NAVEGACAO.md); a tela abre crescendo a partir daqui
                    Box(Modifier.onGloballyPositioned { SettingsOpen.origin.value = it.boundsInRoot().center }) {
                        TopAction(Ico.SETTINGS, "Ajustes") { nav.tab = com.finanplus.ui.Tab.PREFS }
                    }
                }
            }
        }
        // o que pede atenção primeiro, já com o botão que resolve
        val next = groups.firstOrNull()
        if (next != null) item { AttentionBlock(s, next, groups, totals.goalsPlanned, projectionEnd) }
        item {
            Glass(padding = 0.dp, brush = if (firstDay) heroBrush() else null) { Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = if (firstDay || isolatedCount > 0) 18.dp else 6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIcon(Ico.WALLET, p.accent, size = 22.dp, filled = true)
                    Text("Saldo atual", Modifier.padding(start = 8.dp), style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp), fontWeight = FontWeight.Medium)
                }
                MoneyText(balance, Modifier.padding(top = 2.dp), color = if (balance < 0) p.red else p.text, style = BigMoney)
                // uso das receitas: só quando já entrou alguma receita no mês
                if (flow.income > 0) {
                    val used = flow.expense * 100.0 / flow.income
                    val cd = if (hide) "Valores ocultos" else "Despesas equivalem a ${"%.1f".format(BR, used)}% das receitas recebidas."
                    Column(Modifier.padding(top = 12.dp).semantics(mergeDescendants = true) { contentDescription = cd }) {
                        Bar(flow.expense.toFloat() / flow.income, if (flow.expense > flow.income) p.red else p.accent, Modifier.sensitive(hide), height = 9.dp)
                        if (com.finanplus.ui.components.bigText()) Column(Modifier.padding(top = 9.dp)) {
                            Text("${money(flow.expense)} gastos", style = MaterialTheme.typography.bodyMedium, color = p.muted)
                            Text("${money(flow.income)} recebidos", style = MaterialTheme.typography.bodyMedium, color = p.muted)
                        } else Row(Modifier.fillMaxWidth().padding(top = 9.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("${money(flow.expense)} ${if (flow.expense > 0) "gastos" else "gasto"}", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = p.muted)
                            Text("${money(flow.income)} recebidos", style = MaterialTheme.typography.bodyMedium, color = p.muted, textAlign = androidx.compose.ui.text.style.TextAlign.End)
                        }
                    }
                } else if (firstDay) Text("Lance o que entrou ou saiu e o Finan+ faz as contas.", Modifier.padding(top = 6.dp), style = MaterialTheme.typography.bodyMedium, color = p.muted)
                if (!firstDay) {
                    Box(Modifier.fillMaxWidth().padding(top = 12.dp).height(1.dp).background(p.border))
                    Row(Modifier.fillMaxWidth().padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.home_forecast_label, projectionEnd.format(DM)), Modifier.weight(1f, fill = false), style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp))
                        // botão "i": área de toque de 48dp, ícone pequeno
                        val info = stringResource(R.string.home_forecast_info)
                        Box(
                            Modifier.size(48.dp).clip(RoundedCornerShape(24.dp)).clickable(role = Role.Button) { nav.open(Sheet.ForecastInfo) }
                                .semantics { contentDescription = info },
                            contentAlignment = Alignment.Center,
                        ) { AppIcon(Ico.INFO, p.muted, size = 18.dp) }
                        }
                        MoneyText(future, color = if (future < 0) p.red else p.text, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
                // contas isoladas (SALDO-ISOLADO.md): o dinheiro não some da vista; tocar leva a Meu dinheiro
                if (isolatedCount > 0) {
                    val label = pluralStringResource(R.plurals.home_isolated, isolatedCount, if (hide) "R$ ••••" else Money.format(isolated), isolatedCount)
                    Row(
                        Modifier.fillMaxWidth().padding(top = 6.dp).clip(RoundedCornerShape(18.dp)).background(controlColor())
                            .clickable(role = Role.Button) { nav.tab = com.finanplus.ui.Tab.ACCOUNTS }
                            .heightIn(min = 48.dp).padding(horizontal = 14.dp, vertical = 8.dp).testTag("home_isolated"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppIcon(Ico.INVEST, p.muted, size = 20.dp, filled = true)
                        Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f).padding(horizontal = 10.dp))
                        AppIcon(Ico.NEXT, p.muted, size = 18.dp)
                    }
                }
            } }
            // versão nova no GitHub, ou (uma vez) o lembrete de que dá para ligar a busca (ATUALIZACOES.md)
            HomeUpdateCards()
        }
        if (firstDay) item {
            Panel {
                PanelRow("Lançar uma receita", subtitle = "Por exemplo, o salário", icon = Ico.UP, tone = Tone.POSITIVE, first = true, chevron = true, onClick = { nav.open(Sheet.TxEdit(Kind.INCOME)) })
                PanelRow("Lançar uma despesa", subtitle = "Por exemplo, o mercado", icon = Ico.DOWN, tone = Tone.NEGATIVE, chevron = true, onClick = { nav.open(Sheet.TxEdit(Kind.EXPENSE)) })
                if (s.cards.isEmpty() && visible(com.finanplus.core.Feature.CARDS)) PanelRow("Cadastrar um cartão", subtitle = "Para acompanhar a fatura", icon = Ico.CARD, tone = Tone.CARD, chevron = true, onClick = { nav.open(Sheet.CardEdit()) })
            }
        }
        // fatura e limites, lado a lado; se só um existir, ele ocupa a linha toda
        val hasInvoice = invoice?.invoice != null && visible(com.finanplus.core.Feature.CARDS)
        val hasLimit = tightest != null && visible(com.finanplus.core.Feature.LIMITS)
        if (hasInvoice || hasLimit) item {
            val tiles = buildList<@Composable (Modifier) -> Unit> {
                val inv = invoice?.invoice
                if (inv != null && visible(com.finanplus.core.Feature.CARDS)) add { m ->
                    Tile(
                        Ico.CARD, Tone.CARD, "Fatura", m, note = daysNote(invoice.daysToDue), support = "${invoice.card.name} · ${inv.due.format(DM)}",
                        onClick = { nav.open(Sheet.CardDetail(invoice.card.id)) },
                    ) { MoneyText(invoice.open, style = TileMoney) }
                }
                if (tightest != null && visible(com.finanplus.core.Feature.LIMITS)) add { m ->
                    val (category, limit) = tightest
                    val left = limit - (usage[category] ?: 0L)
                    Tile(
                        Ico.SPEED, if (left < 0) Tone.NEGATIVE else Tone.PRIMARY, "Limites", m, note = "${s.limits.size}",
                        support = if (left < 0) "passou ${money(-left)}" else "${money(left)} livres",
                        onClick = { nav.moneyPage = PAGE_LIMITS; nav.tab = com.finanplus.ui.Tab.ACCOUNTS },
                    ) { Text(category, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                }
            }
            if (tiles.size == 2) TilePair(tiles[0], tiles[1]) else tiles.forEach { it(Modifier) }
        }
        if (visible(com.finanplus.core.Feature.GOALS) && s.goals.isNotEmpty()) item { GoalTile(s.goals.first(), money) { nav.open(Sheet.GoalEdit(it)) } }
        // assistente: um aviso principal que cruza as informações (pode ser desligado em Ajustes)
        item { HomeAssistantCard(s) }
        item {
            if (groups.isEmpty()) Glass(padding = 18.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIcon(Ico.CHECK_CIRCLE, p.green, size = 22.dp, filled = true)
                    Text(stringResource(R.string.home_no_dues_title), Modifier.padding(start = 8.dp), style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp), fontWeight = FontWeight.Medium)
                }
                Text(stringResource(R.string.home_no_dues_hint), Modifier.padding(top = 5.dp), style = MaterialTheme.typography.bodyMedium, color = p.muted)
            } else UpcomingCard(s, groups) { openMoves(nav, null, monthFrom, projectionEnd) }
        }
        if (visible(com.finanplus.core.Feature.GOALS) && s.goals.size > 1) item {
            Panel {
                s.goals.drop(1).forEachIndexed { i, g ->
                    val left = (g.target - g.saved).coerceAtLeast(0)
                    PanelRow(
                        g.name, subtitle = "${com.finanplus.core.MoneyView.pct(g.saved, g.target)}% guardado", icon = Ico.GOAL, tone = Tone.GOAL, first = i == 0,
                        onClick = { nav.open(Sheet.GoalEdit(g.id)) },
                        trailing = { Text(if (left == 0L) "completa" else "faltam ${money(left)}", style = MaterialTheme.typography.bodyMedium, color = p.muted) },
                    )
                }
            }
        }
    }
}

/** Dias até vencer, no canto do bloco da fatura. */
private fun daysNote(days: Long?): String? = when {
    days == null -> null
    days < 0 -> "vencida"
    days == 0L -> "hoje"
    days == 1L -> "amanhã"
    else -> "$days dias"
}

/** Uma meta em um bloco inteiro: quanto falta e quanto já foi. */
@Composable
private fun GoalTile(g: com.finanplus.core.Goal, money: com.finanplus.core.assist.MoneyFmt, onOpen: (String) -> Unit) {
    val left = (g.target - g.saved).coerceAtLeast(0)
    Tile(
        Ico.GOAL, Tone.GOAL, g.name, note = "${com.finanplus.core.MoneyView.pct(g.saved, g.target)}%", minHeight = 104.dp,
        support = if (left == 0L) "${money(g.target)} guardados" else "para completar ${money(g.target)}", onClick = { onOpen(g.id) },
    ) { Text(if (left == 0L) "Meta completa" else "Faltam ${money(left)}", style = TileMoney, maxLines = 1, overflow = TextOverflow.Ellipsis) }
}

/**
 * O bloco que abre o Início: a conta mais urgente, com o botão que resolve ("Já paguei" ou "Pagar fatura"),
 * e até dois compromissos seguintes embaixo.
 */
@Composable
private fun AttentionBlock(s: AppState, next: HomeAdvice.DueGroup, groups: List<HomeAdvice.DueGroup>, goalsPlanned: Long, monthEnd: LocalDate) {
    val p = Fin.c
    val nav = LocalNav.current
    val today = LocalToday.current
    val money = rememberMoneyFmt()
    val dialogs = com.finanplus.ui.components.LocalDialogs.current
    val scope = com.finanplus.ui.LocalUiScope.current ?: androidx.compose.runtime.rememberCoroutineScope()
    val snackbar = com.finanplus.ui.LocalTxSnackbar.current
    val due = next.items.first()
    val tx = if (due.invoice) null else s.txs.firstOrNull { it.id == due.refId }
    val day = "${next.date.dayOfMonth} de ${MonthCalendar.monthName(YearMonth.from(next.date))}"
    val days = java.time.temporal.ChronoUnit.DAYS.between(today, next.date)
    val urgent = days <= 0
    val open = { if (due.invoice) nav.open(Sheet.PayInvoice(due.refId)) else if (tx != null) nav.open(Sheet.TxEdit(tx.kind, tx.id)) }
    Glass(padding = 18.dp, brush = heroBrush()) {
        val info: @Composable (Modifier) -> Unit = { m ->
            Column(m.clickable(role = Role.Button, onClick = open)) {
                Text(
                    when { days < 0 -> "Venceu em $day"; days == 0L -> "Vence hoje"; days == 1L -> "Vence amanhã"; else -> "Vence em $day" },
                    style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = if (urgent) p.red else p.muted,
                )
                Text(due.title, style = MaterialTheme.typography.headlineSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                MoneyText(due.amount, Modifier.padding(top = 2.dp), style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp))
            }
        }
        val pay: @Composable () -> Unit = {
            BlockButton(if (due.invoice) stringResource(R.string.money_card_pay) else "Já paguei") {
                if (tx == null) open()
                else com.finanplus.ui.confirmPaid(tx, dialogs, scope, snackbar) { com.finanplus.data.Repo.update { com.finanplus.core.Ops.togglePaid(it, tx.id) } }
            }
        }
        if (androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f) { info(Modifier.fillMaxWidth()); Spacer(Modifier.height(10.dp)); pay() }
        else Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { info(Modifier.weight(1f)); pay() }
        val after = buildList {
            val rest = groups.flatMap { g -> g.items.map { it to g } }.drop(1)
            rest.filter { !it.second.nextMonth }.forEach { (d, g) -> add("${d.title} · ${g.date.format(DM)}" to d.amount) }
            if (goalsPlanned > 0) add("Guardar nas metas · ${monthEnd.format(DM)}" to goalsPlanned)
            rest.filter { it.second.nextMonth }.forEach { (d, g) -> add("${d.title} · ${g.date.format(DM)}" to d.amount) }
        }.take(2)
        if (after.isNotEmpty()) Column(Modifier.padding(top = 12.dp)) {
            after.forEach { (label, value) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp), color = p.muted, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    Text(money(value), style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp), color = p.muted)
                }
            }
        }
    }
}

/** Próximos vencimentos em um painel só, do mais urgente ao mais distante. Contas de meses seguintes ficam em cor neutra. */
@Composable
private fun UpcomingCard(s: AppState, groups: List<HomeAdvice.DueGroup>, onAll: () -> Unit) {
    val p = Fin.c
    val nav = LocalNav.current
    Panel {
        Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.home_upcoming), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f).semantics { heading() })
            Box(Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(24.dp)).clickable(role = Role.Button, onClick = onAll).padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.home_see_all), color = p.accent, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            }
        }
        var n = 0
        groups.forEach { g ->
            val day = "${g.date.dayOfMonth} de ${MonthCalendar.monthName(YearMonth.from(g.date))}"
            val label = when {
                g.nextMonth -> stringResource(R.string.home_next_month_group, day)
                g.overdue -> stringResource(R.string.home_overdue_group, day)
                else -> MonthCalendar.dayTitle(g.date, LocalToday.current)
            }
            g.items.forEach { due ->
                PanelRow(
                    due.title, subtitle = label, first = n++ == 0,
                    icon = if (due.invoice) Ico.CARD else com.finanplus.ui.components.categoryIcon(due.category) ?: Ico.OTHER,
                    tone = when { due.invoice -> Tone.CARD; g.overdue -> Tone.NEGATIVE; else -> com.finanplus.ui.components.categoryTone(due.category) },
                    onClick = {
                        if (due.invoice) nav.open(Sheet.PayInvoice(due.refId))
                        else s.txs.firstOrNull { it.id == due.refId }?.let { nav.open(Sheet.TxEdit(it.kind, it.id)) }
                    },
                    trailing = { MoneyText(due.amount, color = if (g.overdue) p.red else p.text, style = MaterialTheme.typography.bodyLarge) },
                )
            }
        }
    }
}

/** Folha do botão "info" do previsto: o que entra na conta e a conta com os números de hoje. */
@Composable
fun ForecastInfoSheet(s: AppState) {
    val p = Fin.c
    val today = LocalToday.current
    val ym = today.ym()
    val end = ym.atEndOfMonth()
    val sTotal = remember(s) { Finance.homeView(s) }
    val balance = Finance.currentBalance(sTotal)
    val totals = remember(sTotal, ym, today) { com.finanplus.core.Totals.month(sTotal, ym, today) }
    val future = totals.closing
    val pending = com.finanplus.core.Pending(totals.toReceive, totals.toPay)
    val money = rememberMoneyFmt()
    Header(stringResource(R.string.home_forecast_label, end.format(DM)), "A conta, passo a passo.")
    // a conta fecha sempre: atrasados entram em "a pagar"/"a receber" e os aportes planejados em "metas"
    val closes = balance + pending.toReceive - pending.toPay - totals.goalsPlanned == future
    Glass(padding = 18.dp) {
        val style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp)
        if (closes) {
            KeyValue("Saldo de hoje") { MoneyText(balance, style = style) }
            KeyValue("A receber") { MoneyText(pending.toReceive, prefix = "+ ", color = p.green, style = style) }
            KeyValue("A pagar") { MoneyText(pending.toPay, prefix = "− ", color = p.red, style = style) }
            if (totals.goalsPlanned > 0) KeyValue("Para as metas") { MoneyText(totals.goalsPlanned, prefix = "− ", color = p.goal, style = style) }
            Box(Modifier.fillMaxWidth().padding(vertical = 8.dp).height(1.dp).background(p.border))
        }
        KeyValue("Previsto", strong = true) { MoneyText(future, color = if (future < 0) p.red else p.text, style = style.copy(fontWeight = FontWeight.Bold)) }
        val prevEnd = remember(s, ym, balance) { previousMonthEnd(s, sTotal, ym, balance) }
        // comparação com o fim do mês anterior; no primeiro mês não há com o que comparar
        if (prevEnd != null) KeyValue("Comparado ao fim de ${MonthCalendar.monthName(ym.minusMonths(1))}") {
            val d = future - prevEnd
            MoneyText(kotlin.math.abs(d), prefix = if (d >= 0) "+ " else "− ", color = if (d >= 0) p.green else p.red, style = style)
        }
    }
    Text(stringResource(R.string.home_forecast_body), style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp))
}

/**
 * Saldo no fim do mês anterior = saldo atual sem o que foi realizado nas contas a partir deste mês
 * (mesma regra de Finance.accountBalance); null quando ainda não há lançamentos antes deste mês.
 */
private fun previousMonthEnd(s: AppState, sTotal: AppState, ym: YearMonth, balance: Long): Long? {
    if (s.txs.none { it.date.isBefore(ym.atDay(1)) }) return null
    val ids = sTotal.accounts.map { it.id }.toSet()
    return balance - s.txs.filter { it.accountId in ids && !it.isCard && it.paid && !it.date.isBefore(ym.atDay(1)) }
        .fold(0L) { n, t -> if (t.kind == Kind.INCOME) n + t.value else n - t.value }
}

/** Fundo das faixas internas dos cartões de vidro. */
@Composable
internal fun innerBg(): Color = Fin.c.washGray

