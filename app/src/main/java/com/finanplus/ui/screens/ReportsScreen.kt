// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.screens

import com.finanplus.ui.components.BlockButton
import com.finanplus.ui.components.KeyValue
import com.finanplus.ui.components.Panel
import com.finanplus.ui.components.PanelRow
import com.finanplus.ui.components.RowRule
import com.finanplus.ui.components.Tile
import com.finanplus.ui.components.TilePair
import com.finanplus.ui.components.TopAction
import com.finanplus.ui.components.TopActions
import com.finanplus.ui.components.IconTile
import com.finanplus.ui.components.Tone
import com.finanplus.ui.components.heroBrush
import com.finanplus.ui.components.color
import com.finanplus.ui.components.wash
import com.finanplus.ui.theme.BigMoney
import com.finanplus.ui.theme.MidMoney
import com.finanplus.ui.theme.TileMoney
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finanplus.R
import com.finanplus.core.AppState
import com.finanplus.core.Finance
import com.finanplus.core.Kind
import com.finanplus.core.Money
import com.finanplus.core.MonthCalendar
import com.finanplus.core.Period
import com.finanplus.core.PeriodCompare
import com.finanplus.core.SummaryView
import com.finanplus.core.ym
import com.finanplus.ui.LocalNav
import com.finanplus.ui.MovesView
import com.finanplus.ui.Sheet
import com.finanplus.ui.Tab
import com.finanplus.ui.components.AppIcon
import com.finanplus.ui.components.Bar
import com.finanplus.ui.components.CategoryTile
import com.finanplus.ui.components.Glass
import com.finanplus.ui.components.Ico
import com.finanplus.ui.components.LocalPrivacy
import com.finanplus.ui.components.LocalToday
import com.finanplus.ui.components.MoneyText
import com.finanplus.ui.components.Pill
import com.finanplus.ui.components.br
import com.finanplus.ui.components.sensitive
import com.finanplus.ui.screenPadding
import com.finanplus.ui.theme.Fin
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private val DM: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM")

/**
 * Resumo: o mesmo período da aba Lançamentos (‹ mês › e período livre), só com valores realizados.
 * Mudança de texto, organização e apresentação (RESUMO.md): selo do mês, resultado com o previsto,
 * comparação só com dados, fluxo com "Entrou" e "Saiu", até 5 categorias e evolução só com meses com dados.
 * Receitas, despesas, reservas e o saldo previsto vêm das mesmas funções de antes (Finance e Period).
 */
@Composable
fun ReportsScreen(s: AppState) {
    val nav = LocalNav.current
    val f = nav.filters
    val p = Fin.c
    val hide = LocalPrivacy.current
    val today = LocalToday.current
    val money = rememberMoneyFmt()
    val inRange = remember(s, f.from, f.to) { s.txs.filter { f.inRange(it) } }
    val flow = remember(inRange) { Finance.flow(inRange) }
    // reservas para metas no período (1.7.0): saem das contas, mas não são despesas
    val goalMoves = remember(inRange) { Finance.goalMoves(inRange) }
    val cmp = remember(f.from, f.to, today) { PeriodCompare.of(f.from, f.to, today) }
    val prev = remember(s, cmp) { cmp?.let { c -> Finance.flow(s.txs.filter { !it.date.isBefore(c.from) && !it.date.isAfter(c.to) }) } }
    val status = remember(f.from, f.to, today) { SummaryView.status(f.from, f.to, today) }
    val fullMonth = Period.fullMonth(f.from, f.to)
    val evolution = remember(s, today) { SummaryView.evolution(s, today) }
    val categories = remember(s, inRange) { SummaryView.categories(s, inRange) }
    val nextIncome = remember(inRange) { SummaryView.nextIncome(inRange) }
    val cardSpend = remember(s, inRange, today) { SummaryView.cardSpend(s, inRange, today) }
    // opção "Acumular saldo entre os meses" (Ajustes › Cálculo do saldo): saldo que vem dos meses anteriores e o do fim do período
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val accumulate = com.finanplus.data.DevicePrefs.get(ctx).flow.collectAsStateWithLifecycle().value.accumulateBalance
    val acc = remember(s, f.from, f.to, accumulate, today) {
        if (!accumulate) null
        else {
            val carried = f.from?.let { Finance.balanceAt(s, it.minusDays(1)) } ?: s.accounts.sumOf { it.initial }
            val until = f.to ?: maxOf(today, s.txs.maxOfOrNull { it.date } ?: today)
            carried to Finance.balanceAt(s, until)
        }
    }

    LazyColumn(contentPadding = screenPadding(), modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // topo: o mês, quanto dele já passou e as setas; o PDF leva o mesmo período
        item {
            val title = fullMonth?.let { m -> MonthCalendar.monthName(m).replaceFirstChar { it.uppercase() } } ?: Period.label(f.from, f.to)
            val year = fullMonth?.takeIf { it.year != today.year }?.let { " · ${it.year}" } ?: ""
            val sub = when (status?.phase) {
                SummaryView.Phase.IN_PROGRESS -> "Dia ${status.day} de ${status.length}"
                SummaryView.Phase.CLOSED -> stringResource(R.string.summary_status_closed) + year
                SummaryView.Phase.FUTURE -> stringResource(R.string.summary_status_future) + year
                null -> "Período escolhido"
            }
            Row(Modifier.fillMaxWidth().padding(start = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).semantics(mergeDescendants = true) { heading() }) {
                    Text(title, style = MaterialTheme.typography.headlineMedium.let { if (fullMonth == null) it.copy(fontSize = 21.sp, lineHeight = 26.sp) else it }, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(sub, style = MaterialTheme.typography.bodyMedium, color = p.muted)
                }
                TopActions {
                    TopAction(Ico.PREV, "Mês anterior") { shiftPeriod(nav, -1, today) }
                    TopAction(Ico.NEXT, "Próximo mês") { shiftPeriod(nav, 1, today) }
                    TopAction(Ico.PDF, "Exportar relatório em PDF") { nav.open(Sheet.ReportPdf(f.from, f.to)) }
                }
            }
        }
        if (acc != null) item {
            val (carried, closing) = acc
            Glass(padding = 18.dp) {
                Text("Saldo acumulado", style = MaterialTheme.typography.bodyMedium, color = p.muted)
                MoneyText(closing, color = if (closing < 0) p.red else p.text, style = MidMoney)
                KeyValue("Vindo dos meses anteriores", Modifier.padding(top = 6.dp)) { MoneyText(carried, color = if (carried < 0) p.red else p.text, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)) }
                Text(
                    "Saldo das contas ao fim do período, com o saldo inicial e o que sobrou dos meses anteriores (opção em Ajustes › Cálculo do saldo).",
                    style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
        if (flow.income == 0L && flow.expense == 0L) {
            // nada realizado: em vez de zeros, mostra o que está pendente e leva ao calendário
            val pend = Period.pending(inRange)
            val waiting = pend.toReceive > 0 || pend.toPay > 0
            item {
                Glass(padding = 20.dp, brush = washBrush(Tone.PRIMARY, Tone.CARD)) {
                    val name = fullMonth?.let { MonthCalendar.monthName(it) } ?: "este período"
                    Text("Nada realizado em $name ainda", style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp))
                    Text(
                        if (waiting) "O Resumo mostra o que já foi pago ou recebido. Por enquanto, está pendente:"
                        else "O Resumo mostra o que já foi pago ou recebido. Troque o período ou marque lançamentos como pagos.",
                        style = MaterialTheme.typography.bodyMedium, color = p.muted, modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
            if (waiting) item {
                TilePair(
                    { m -> Tile(Ico.UP, Tone.POSITIVE, "A receber", m, support = nextIncome?.let { "Próximo em ${it.date.format(DM)}" }) { MoneyText(pend.toReceive, style = TileMoney) } },
                    { m -> Tile(Ico.DOWN, Tone.NEGATIVE, "A pagar", m) { MoneyText(pend.toPay, style = TileMoney) } },
                )
            }
            if (com.finanplus.core.Features.visible(s, com.finanplus.core.Feature.CALENDAR)) item {
                BlockButton("Ver no calendário", Modifier.fillMaxWidth(), icon = Ico.CALENDAR, quiet = true) {
                    nav.movesView = MovesView.CALENDAR
                    nav.calMonth = (f.from ?: today).ym()
                    nav.tab = Tab.MOVES
                }
            }
        } else {
            // 1) a resposta: sobrou ou faltou
            item {
                val result = flow.balance
                val label = when {
                    status?.phase == SummaryView.Phase.IN_PROGRESS -> if (result < 0) "Faltou até agora" else "Sobrou até agora"
                    fullMonth != null -> if (result < 0) "Faltou no mês" else "Sobrou no mês"
                    else -> if (result < 0) "Faltou no período" else "Sobrou no período"
                }
                Glass(padding = 0.dp, brush = if (result < 0) heroBrush() else washBrush(Tone.POSITIVE, Tone.PRIMARY)) {
                    Row(Modifier.padding(start = 18.dp, end = 6.dp, top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp), color = p.muted)
                        TopAction(Ico.INFO, stringResource(R.string.summary_info_button), p.muted) { nav.open(Sheet.SummaryInfo) }
                    }
                    Column(Modifier.padding(start = 18.dp, end = 18.dp, bottom = 18.dp)) {
                        MoneyText(kotlin.math.abs(result), color = if (result < 0) p.red else p.text, style = BigMoney)
                        val used = if (flow.income > 0) Math.round(flow.expense * 100.0 / flow.income) else null
                        Text(
                            when {
                                hide -> "Valores ocultos."
                                used == null -> "Nada foi recebido neste período."
                                flow.expense == 0L -> "Nenhum gasto registrado."
                                else -> "Você gastou $used% do que entrou."
                            },
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp), modifier = Modifier.padding(top = 5.dp),
                        )
                    }
                }
            }
            // 2) entrou e gastou: comparação só quando o período anterior tem dados; tocar abre os lançamentos
            item {
                @Composable fun delta(cur: Long, old: Long?): String? {
                    val d = SummaryView.delta(cur, prev, old ?: 0L) ?: return null
                    // com "Ocultar valores", a variação também fica oculta (revelaria a proporção entre os períodos)
                    if (hide) return stringResource(R.string.summary_delta_hidden)
                    val than = when {
                        cmp == null || fullMonth == null -> "que no período anterior"
                        else -> "que em ${MonthCalendar.monthName(fullMonth.minusMonths(1))}" + if (fullMonth == today.ym()) ", nos mesmos dias" else ""
                    }
                    return Money.format(kotlin.math.abs(d.amount)) + (if (d.up) " a mais " else " a menos ") + than
                }
                val incomeNote = if (flow.income > 0L) null
                    else nextIncome?.let { stringResource(R.string.summary_next_income, money(it.amount), it.date.format(DM)) }
                        ?: stringResource(R.string.summary_nothing_pending)
                val incomeDelta = delta(flow.income, prev?.income); val expenseDelta = delta(flow.expense, prev?.expense)
                TilePair(
                    { m -> Tile(Ico.UP, Tone.POSITIVE, stringResource(R.string.summary_income), m, support = incomeNote ?: incomeDelta, minHeight = 132.dp, onClick = { openMoves(nav, null, f.from, f.to, Kind.INCOME, paid = true) }) { MoneyText(flow.income, style = TileMoney) } },
                    { m -> Tile(Ico.DOWN, Tone.NEGATIVE, stringResource(R.string.summary_expenses), m, support = expenseDelta, minHeight = 132.dp, onClick = { openMoves(nav, null, f.from, f.to, Kind.EXPENSE, paid = true) }) { MoneyText(flow.expense, style = TileMoney) } },
                )
            }
        }
        // 3) para onde foi: cada categoria com a sua cor
        if (categories.all.isNotEmpty()) item {
            Glass(padding = 18.dp) {
                Text(stringResource(R.string.summary_categories_title), style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp), modifier = Modifier.semantics { heading() })
                val colors = categoryColors(categories.all.map { it.name })
                val biggest = maxOf(categories.top.maxOf { it.value }, categories.others?.value ?: 0L, 1L)
                categories.top.forEach { r -> CategoryLine(r, biggest, colors.getValue(r.name), s.limits[r.name], onClick = null) }
                categories.others?.let { o ->
                    CategoryLine(
                        o.copy(name = stringResource(R.string.summary_others)), biggest, OTHERS_COLOR, null,
                        subtitle = pluralStringResource(R.plurals.summary_others_count, categories.othersCount, categories.othersCount),
                    ) { nav.open(Sheet.AllCategories(f.from, f.to)) }
                }
            }
        }
        // 4) o que não é despesa ou ainda vai sair: metas e fatura
        val showGoals = goalMoves.saved > 0L || goalMoves.withdrawn > 0L
        if (showGoals || cardSpend != null) item {
            Panel {
                if (showGoals) PanelRow(
                    stringResource(R.string.summary_goals_saved), subtitle = stringResource(R.string.summary_goals_hint), icon = Ico.GOAL, tone = Tone.GOAL, first = true,
                    trailing = { MoneyText(goalMoves.net, style = MaterialTheme.typography.bodyLarge) },
                )
                cardSpend?.let { c ->
                    PanelRow(
                        "No cartão", subtitle = if (c.invoiceDue != null) "Dos gastos, entra na fatura de ${c.invoiceDue.format(DM)}" else "Parte dos gastos do período", icon = Ico.CARD, tone = Tone.CARD, first = !showGoals,
                        trailing = { MoneyText(c.amount, style = MaterialTheme.typography.bodyLarge) },
                    )
                }
            }
        }
        if (evolution.isNotEmpty()) item {
            Glass(padding = 18.dp) {
                Text(if (evolution.size > 1) "Últimos ${evolution.size} meses" else "Seu primeiro mês", style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp), modifier = Modifier.semantics { heading() })
                EvolutionChart(evolution, hide) { m -> nav.open(Sheet.MonthDetail(m.ym.year, m.ym.monthValue)) }
            }
        }
    }
}

/** Cores das barras de "Para onde foi": uma por categoria, com claridades parecidas nos temas claros e escuros. */
private val CATEGORY_COLORS = listOf(0xFF5B7FE0, 0xFF3F9F78, 0xFF8A63DC, 0xFFD98A3A, 0xFFD3647A, 0xFF3D94A8, 0xFFB98516, 0xFFB05FB8, 0xFF6F9A3C, 0xFFC4683F).map { Color(it) }
private val OTHERS_COLOR = Color(0xFF8790A5)

/** Cada categoria recebe uma cor pelo nome (a mesma todo mês) e, se já estiver em uso na lista, a próxima livre. */
private fun categoryColors(names: List<String>): Map<String, Color> {
    val preferred = mapOf(Ico.HOME to 0, Ico.FOOD to 1, Ico.EDUCATION to 2, Ico.LEISURE to 3, Ico.HEALTH to 4, Ico.SUBSCRIPTIONS to 5, Ico.TRANSPORT to 6)
    val used = HashSet<Int>()
    return names.sorted().associateWith { n ->
        val want = com.finanplus.ui.components.categoryIcon(n)?.let { preferred[it] } ?: Math.floorMod(n.hashCode(), CATEGORY_COLORS.size)
        val k = (0 until CATEGORY_COLORS.size).map { (want + it) % CATEGORY_COLORS.size }.firstOrNull { it !in used } ?: want
        used += k; CATEGORY_COLORS[k]
    }
}

/** Uma linha de "Para onde foi": nome, valor e barra na cor da categoria (a maior ocupa a largura toda). */
@Composable
private fun CategoryLine(row: SummaryView.CatRow, biggest: Long, color: Color, limit: Long?, subtitle: String? = null, detailed: Boolean = false, onClick: (() -> Unit)?) {
    val p = Fin.c
    val hide = LocalPrivacy.current
    val over = limit != null && row.value > limit
    Column(
        Modifier.fillMaxWidth().padding(top = 6.dp).then(if (onClick != null) Modifier.clip(RoundedCornerShape(14.dp)).clickable(role = Role.Button, onClick = onClick) else Modifier)
            .heightIn(min = if (onClick != null) 48.dp else 0.dp).padding(vertical = 4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (row.name == SummaryView.NO_CATEGORY) stringResource(R.string.summary_no_category) else row.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
            MoneyText(row.value, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp))
            if (onClick != null) AppIcon(Ico.NEXT, p.muted, Modifier.padding(start = 4.dp), size = 16.dp)
        }
        Bar(row.value.toFloat() / biggest, color, Modifier.padding(top = 6.dp).sensitive(hide), height = 8.dp)
        val sub = listOfNotNull(
            subtitle ?: row.cards.takeIf { detailed && it.isNotEmpty() }?.let { pluralStringResource(R.plurals.summary_in_cards, it.size, it.joinToString(", ")) },
            // no Resumo, o limite só é citado quando passou; a lista completa mostra sempre
            limit?.takeIf { over || detailed }?.let { stringResource(if (over) R.string.summary_limit_over else R.string.summary_limit_ok, if (hide) "R$ ••••" else Money.format(it)) },
        )
        if (sub.isNotEmpty()) Text(sub.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = if (over) p.red else p.muted, modifier = Modifier.padding(top = 4.dp))
    }
}

/** Evolução dos últimos meses com lançamentos: o mês atual em cor cheia, os outros mais claros; tocar em um abre o detalhe. */
@Composable
private fun EvolutionChart(months: List<SummaryView.EvoMonth>, hide: Boolean, onMonth: (SummaryView.EvoMonth) -> Unit) {
    val p = Fin.c
    val max = maxOf(1L, months.maxOf { maxOf(it.income, it.expense) })
    val monthFmt = DateTimeFormatter.ofPattern("MMMM yyyy", com.finanplus.ui.components.BR)
    val desc = months.joinToString("; ") { m -> m.ym.format(monthFmt) + if (hide) "" else ": receitas ${Money.format(m.income)}, despesas ${Money.format(m.expense)}" }
    val chartDesc = stringResource(R.string.summary_evolution_chart_desc, desc)
    val barArea = 100.dp
    Row(Modifier.fillMaxWidth().padding(top = 12.dp).semantics { contentDescription = chartDesc }, horizontalArrangement = Arrangement.SpaceEvenly) {
        months.forEach { m ->
            val name = m.ym.format(monthFmt)
            val itemDesc = if (hide) stringResource(R.string.summary_evolution_month_desc_hidden, name)
                else stringResource(R.string.summary_evolution_month_desc, name, Money.format(m.income), Money.format(m.expense))
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).clickable(role = Role.Button) { onMonth(m) }
                    .semantics(mergeDescendants = true) { contentDescription = itemDesc }.padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(Modifier.height(barArea + 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom) {
                    listOf(m.income to p.green, m.expense to p.red).forEach { (v, color) ->
                        // mês sem valor não ganha barra; valor pequeno ganha um traço mínimo
                        Box(Modifier.width(15.dp).height(if (v > 0) maxOf(3f, barArea.value * v / max).dp else 0.dp).sensitive(hide).clip(RoundedCornerShape(6.dp)).background(color.copy(alpha = if (m.current) 1f else 0.45f)))
                    }
                }
                Text(
                    m.ym.format(DateTimeFormatter.ofPattern("MMM", com.finanplus.ui.components.BR)).removeSuffix("."),
                    style = MaterialTheme.typography.bodySmall, color = if (m.current) p.accent else p.muted, fontWeight = if (m.current) FontWeight.SemiBold else FontWeight.Normal,
                    textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
    }
    Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(9.dp).clip(RoundedCornerShape(50)).background(p.green))
        Text("Receitas", Modifier.padding(start = 6.dp, end = 16.dp), style = MaterialTheme.typography.bodySmall, color = p.muted)
        Box(Modifier.size(9.dp).clip(RoundedCornerShape(50)).background(p.red))
        Text("Despesas", Modifier.padding(start = 6.dp), style = MaterialTheme.typography.bodySmall, color = p.muted)
    }
}

// ------------------------------------------------------------------ folhas do Resumo

/** Botão "info" do cabeçalho: o que entra neste resumo. */
@Composable
fun SummaryInfoSheet() {
    Header(stringResource(R.string.summary_info_title), "")
    Panel {
        listOf(
            Triple(R.string.summary_info_realized, Ico.CHECK_CIRCLE, Tone.POSITIVE), Triple(R.string.summary_info_expenses, Ico.CARD, Tone.CARD),
            Triple(R.string.summary_info_goals, Ico.GOAL, Tone.GOAL), Triple(R.string.summary_info_month, Ico.CALENDAR, Tone.PRIMARY),
        ).forEachIndexed { i, (id, icon, tone) ->
            if (i > 0) RowRule()
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                IconTile(icon, tone.color(), tone.wash())
                Text(stringResource(id), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp))
            }
        }
    }
}

/** "Outras": a lista completa de categorias do período. */
@Composable
fun AllCategoriesSheet(s: AppState, from: LocalDate?, to: LocalDate?) {
    val rows = remember(s, from, to) {
        val list = s.txs.filter { (from == null || !it.date.isBefore(from)) && (to == null || !it.date.isAfter(to)) }
        SummaryView.categories(s, list)
    }
    Header(stringResource(R.string.summary_all_categories), Period.label(from, to))
    if (rows.all.isEmpty()) return
    val colors = categoryColors(rows.all.map { it.name })
    Glass(padding = 18.dp) { rows.all.forEach { r -> CategoryLine(r, rows.all.maxOf { it.value }.coerceAtLeast(1L), colors.getValue(r.name), s.limits[r.name], detailed = true, onClick = null) } }
}

/** Evolução › toque em um mês: receitas, despesas, guardado em metas e o resultado. */
@Composable
fun MonthDetailSheet(s: AppState, ym: YearMonth, close: () -> Unit) {
    val p = Fin.c
    val nav = LocalNav.current
    val today = LocalToday.current
    val txs = remember(s, ym) { s.txs.filter { it.date.ym() == ym } }
    val fl = remember(txs) { Finance.flow(txs) }
    val g = remember(txs) { Finance.goalMoves(txs) }
    Header(MonthCalendar.monthTitle(ym), if (ym == today.ym()) stringResource(R.string.summary_month_until, today.dayOfMonth) else if (ym.isBefore(today.ym())) stringResource(R.string.summary_status_closed) else "")
    Glass(padding = 18.dp, brush = if (fl.balance < 0) heroBrush() else washBrush(Tone.POSITIVE, Tone.PRIMARY)) {
        Text(stringResource(R.string.summary_month_result), style = MaterialTheme.typography.bodyMedium, color = p.muted)
        MoneyText(fl.balance, color = if (fl.balance < 0) p.red else p.text, style = BigMoney.copy(fontSize = 35.sp), modifier = Modifier.padding(bottom = 10.dp))
        val style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        KeyValue("Receitas") { MoneyText(fl.income, color = p.green, style = style) }
        KeyValue("Despesas") { MoneyText(fl.expense, color = p.red, style = style) }
        if (g.saved > 0L || g.withdrawn > 0L) KeyValue(stringResource(R.string.summary_goals_saved)) { MoneyText(g.net, color = p.goal, style = style) }
    }
    Spacer(Modifier.height(14.dp))
    com.finanplus.ui.components.PrimaryButton(stringResource(R.string.summary_month_detail_open)) { openMoves(nav, null, ym.atDay(1), ym.atEndOfMonth()); close() }
}
