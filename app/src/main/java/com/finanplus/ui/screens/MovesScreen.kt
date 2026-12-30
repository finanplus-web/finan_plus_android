// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import com.finanplus.ui.components.Ico
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.compositeOver
import com.finanplus.core.AppState
import com.finanplus.core.Finance
import com.finanplus.core.Kind
import com.finanplus.core.Money
import com.finanplus.core.Ops
import com.finanplus.core.totalOf
import com.finanplus.data.Repo
import com.finanplus.ui.LocalNav
import com.finanplus.ui.Sheet
import com.finanplus.ui.TxRow
import com.finanplus.ui.components.Bar
import com.finanplus.ui.components.BR
import com.finanplus.ui.components.DateField
import com.finanplus.ui.components.Eyebrow
import com.finanplus.ui.components.Field
import com.finanplus.ui.components.Glass
import com.finanplus.ui.components.LocalPrivacy
import com.finanplus.ui.components.MoneyText
import com.finanplus.ui.components.Pill
import com.finanplus.ui.components.SectionHead
import com.finanplus.ui.components.SelectField
import com.finanplus.ui.components.sensitive
import com.finanplus.ui.screenPadding
import com.finanplus.ui.theme.Fin
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.focus.focusRequester
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import java.time.LocalDate

@Composable
fun PageTitle(eyebrow: String, title: String, subtitle: String) {
    Eyebrow(eyebrow)
    Text(title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Fin.c.muted, modifier = Modifier.padding(bottom = 14.dp))
}

@Composable
fun MovesScreen(s: AppState, listState: LazyListState = rememberLazyListState()) {
    val nav = LocalNav.current
    val f = nav.filters
    val p = Fin.c
    val hide = LocalPrivacy.current
    // busca sem diferenciar acento: "cafe" encontra "Café"
    val q = com.finanplus.core.assist.Text.fold(f.query)
    // texto de busca já normalizado, calculado uma vez por versão dos dados (não a cada tecla, para cada lançamento)
    val folded = androidx.compose.runtime.remember(s.txs) { s.txs.associate { it.id to com.finanplus.core.assist.Text.fold(it.desc + " " + it.category + " " + it.note) } }
    val today0 = com.finanplus.ui.components.LocalToday.current
    val list = androidx.compose.runtime.remember(s, f.from, f.to, f.paid, f.kind, q, today0) {
        // recorrências previstas dos meses que ainda não chegaram (só com fim de período definido; não são gravadas)
        val projected = f.to?.let { to -> com.finanplus.core.Projection.between(s, f.from ?: today0, to, today0) } ?: emptyList()
        (s.txs + projected).filter {
            f.inRange(it) && (f.paid == null || it.paid == f.paid) && (f.kind == null || (it.kind == f.kind && !it.isTransfer)) &&
                (q.isEmpty() || (folded[it.id] ?: com.finanplus.core.assist.Text.fold(it.desc + " " + it.category + " " + it.note)).contains(q))
        }.sortedWith(compareByDescending<com.finanplus.core.Tx> { it.date }.thenByDescending { it.id })
    }
    val flow = androidx.compose.runtime.remember(list) { Finance.flow(list) }
    val pending = androidx.compose.runtime.remember(list) { com.finanplus.core.Period.pending(list) }
    // opção "Acumular saldo entre os meses" (Ajustes › Cálculo do saldo; desligada por padrão)
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val accumulate = com.finanplus.data.DevicePrefs.get(ctx).flow.collectAsStateWithLifecycle().value.accumulateBalance
    // com filtro de tipo, situação ou busca o saldo acumulado não faria sentido: fica a visão do período
    val filtered = f.kind != null || f.paid != null || q.isNotEmpty()
    val accumulated = androidx.compose.runtime.remember(s, f.to, accumulate, filtered, today0) {
        if (!accumulate || filtered) null
        else {
            // sem fim de período: até o último lançamento (ou hoje); sem recorrências previstas, como a lista
            val until = f.to ?: maxOf(today0, s.txs.maxOfOrNull { it.date } ?: today0)
            Accumulated(Finance.balanceAt(s, until), Finance.forecastAt(s, until, today0, withProjection = f.to != null))
        }
    }
    // lista agrupada por dia (a ordem do mapa segue a lista: mais recentes primeiro)
    val groups = androidx.compose.runtime.remember(list) { list.groupBy { it.date } }
    // Calendário oculto (RECURSOS.md): só a lista, sem o seletor
    val calendarOn = com.finanplus.core.Features.visible(s, com.finanplus.core.Feature.CALENDAR)
    val calendar = calendarOn && nav.movesView == com.finanplus.ui.MovesView.CALENDAR
    // busca recolhível: o texto fica nos filtros (vale ao trocar de mês); aberta, "Voltar" só recolhe o campo
    var searchOpen by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    androidx.activity.compose.BackHandler(enabled = searchOpen && !calendar) { searchOpen = false }
    val today = com.finanplus.ui.components.LocalToday.current
    // calendário: dias do mês mostrado (calculado só nessa visão)
    val days = if (calendar) androidx.compose.runtime.remember(s, nav.calMonth, today) { com.finanplus.core.MonthCalendar.build(s, nav.calMonth, today) } else emptyMap()

    LazyColumn(state = listState, contentPadding = screenPadding(), modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
        item(key = "moves-heading") {
            Row(
                Modifier.fillMaxWidth().padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (calendarOn) MovesViewSwitch(nav, Modifier.weight(1f, fill = false))
                else Text("Lançamentos", Modifier.weight(1f).padding(start = 4.dp).semantics { heading() }, style = MaterialTheme.typography.headlineMedium, maxLines = 1)
                if (calendarOn) Spacer(Modifier.weight(0.01f))
                // busca e filtros só na lista (o calendário mostra o mês inteiro)
                if (!calendar) com.finanplus.ui.components.TopActions {
                    // destacado com a busca aberta ou com texto buscado (a lista está filtrada mesmo com o campo recolhido)
                    val label = androidx.compose.ui.res.stringResource(com.finanplus.R.string.moves_search_open)
                    com.finanplus.ui.components.TopAction(Ico.SEARCH, label, if (searchOpen || f.query.isNotEmpty()) p.accent else p.text) { searchOpen = !searchOpen }
                    // destacado quando há período livre ou "Realizados" (o que os botões rápidos não mostram)
                    val custom = com.finanplus.core.Period.fullMonth(f.from, f.to) == null || f.paid == true
                    Box(Modifier.semantics { if (custom) stateDescription = "filtro ativo" }) {
                        com.finanplus.ui.components.TopAction(Ico.TUNE, "Período e filtros", if (custom) p.accent else p.text) { nav.open(Sheet.MovesFilters) }
                    }
                }
            }
        }
        if (!calendar) item(key = "moves-search") {
            androidx.compose.animation.AnimatedVisibility(
                visible = searchOpen,
                enter = androidx.compose.animation.expandVertically(androidx.compose.animation.core.tween(160)) + androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(160)),
                exit = androidx.compose.animation.shrinkVertically(androidx.compose.animation.core.tween(140)) + androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(120)),
            ) {
                SearchField(f.query, { f.query = it }) { f.query = ""; searchOpen = false }
            }
        }
        if (calendar) {
            calendarItems(s, nav, days, today, hide)
            return@LazyColumn
        }
        // mês inteiro sem filtro: os números do glossário único (os mesmos do Início e do calendário)
        val monthOnly = com.finanplus.core.Period.fullMonth(f.from, f.to)
        if (monthOnly != null && !filtered) item {
            val totals = androidx.compose.runtime.remember(s, monthOnly, today0) { com.finanplus.core.Totals.month(s, monthOnly, today0) }
            MonthSummaryCard(totals, accumulate) { MonthArrows(nav, today) }
        } else item { PeriodSummary(flow, pending, hide, accumulated, accumulate && filtered) { MonthArrows(nav, today) } }
        item { FilterChips(nav) }
        if (list.isEmpty()) item { EmptyMoves(searching = q.isNotEmpty(), onlyPending = f.paid == false, nav = nav) }
        // um painel só para o período: cada dia tem o seu título, e as linhas são separadas por um fio
        val lastDay = groups.keys.lastOrNull()
        groups.entries.forEachIndexed { gi, (date, txs) ->
            item(key = "dia-$date") {
                com.finanplus.ui.components.PanelSlice(first = gi == 0) { DayGroupHeader(date, com.finanplus.core.Period.dayTotal(txs), today, hide, first = gi == 0) }
            }
            items(txs.size, key = { txs[it].id }) { i ->
                val t = txs[i]
                com.finanplus.ui.components.PanelSlice(last = date == lastDay && i == txs.lastIndex) {
                    TxRow(t, s, first = i == 0, onToggle = { Repo.update { Ops.togglePaid(it, t.id) } }, onOpen = { nav.open(Sheet.TxEdit(t.kind, t.id)) })
                }
            }
        }
    }
}

/** Lista vazia: diz por que está vazia e oferece o próximo passo. */
@Composable
private fun EmptyMoves(searching: Boolean, onlyPending: Boolean, nav: com.finanplus.ui.Nav) {
    val p = Fin.c
    Glass(padding = 20.dp) {
        val (title, hint) = when {
            searching -> androidx.compose.ui.res.stringResource(com.finanplus.R.string.moves_search_empty) to androidx.compose.ui.res.stringResource(com.finanplus.R.string.moves_search_empty_hint)
            onlyPending -> "Nada pendente neste período" to "Tudo o que está lançado já foi pago ou recebido."
            else -> "Nenhum lançamento neste período" to "Troque o mês ou ajuste os filtros. Você também pode começar por aqui:"
        }
        Box(Modifier.align(Alignment.CenterHorizontally)) {
            if (onlyPending && !searching) com.finanplus.ui.components.IconTile(Ico.CHECK_CIRCLE, p.green, p.washGreen, size = 60.dp)
            else com.finanplus.ui.components.IconTile(if (searching) Ico.SEARCH else Ico.MOVES, p.accent, p.washBlue, size = 60.dp)
        }
        Text(title, style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp), textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 12.dp))
        Text(hint, color = p.muted, style = MaterialTheme.typography.bodyMedium, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
        if (!searching && !onlyPending) Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            com.finanplus.ui.components.BlockButton("Receita", Modifier.weight(1f), icon = Ico.UP) { nav.open(Sheet.TxEdit(Kind.INCOME)) }
            com.finanplus.ui.components.BlockButton("Despesa", Modifier.weight(1f), icon = Ico.DOWN) { nav.open(Sheet.TxEdit(Kind.EXPENSE)) }
        }
    }
}

/** ‹ Outubro de 2026 › no topo do bloco do resumo. As setas andam um mês inteiro. */
@Composable
private fun MonthArrows(nav: com.finanplus.ui.Nav, today: LocalDate) {
    val f = nav.filters
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        ArrowButton(Ico.PREV, "Mês anterior") { shiftPeriod(nav, -1, today) }
        Text(
            com.finanplus.core.Period.label(f.from, f.to), Modifier.weight(1f).semantics { heading(); liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite },
            style = MaterialTheme.typography.titleMedium, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        )
        ArrowButton(Ico.NEXT, "Próximo mês") { shiftPeriod(nav, 1, today) }
    }
}

/** Anda um mês inteiro (Lançamentos e Resumo usam o mesmo período). */
internal fun shiftPeriod(nav: com.finanplus.ui.Nav, by: Long, today: LocalDate) {
    val f = nav.filters
    val (a, b) = com.finanplus.core.Period.shift(f.from, f.to, by, today)
    f.from = a; f.to = b
}

/** Seta do mês, com área de toque de 48dp. */
@Composable
internal fun ArrowButton(icon: Ico, description: String, onClick: () -> Unit) = Box(
    Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onClick).semantics { contentDescription = description },
    contentAlignment = Alignment.Center,
) { com.finanplus.ui.components.AppIcon(icon, Fin.c.text, size = 20.dp) }

/** Campo da busca: aparece abaixo do cabeçalho com foco e teclado; "X" limpa e recolhe. */
@Composable
private fun SearchField(value: String, onChange: (String) -> Unit, onClose: () -> Unit) {
    val p = Fin.c
    val focus = androidx.compose.runtime.remember { androidx.compose.ui.focus.FocusRequester() }
    val keyboard = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
    androidx.compose.runtime.LaunchedEffect(Unit) { focus.requestFocus(); keyboard?.show() }
    androidx.compose.material3.TextField(
        value, { onChange(it.take(60)) }, Modifier.fillMaxWidth().padding(bottom = 10.dp).border(2.dp, p.accent, RoundedCornerShape(50)).focusRequester(focus),
        placeholder = { Text(androidx.compose.ui.res.stringResource(com.finanplus.R.string.moves_search_placeholder)) }, singleLine = true,
        leadingIcon = { com.finanplus.ui.components.AppIcon(com.finanplus.ui.components.Ico.SEARCH, p.muted, size = 20.dp) },
        trailingIcon = {
            val clear = androidx.compose.ui.res.stringResource(com.finanplus.R.string.moves_search_clear)
            androidx.compose.foundation.layout.Box(
                Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button) { keyboard?.hide(); onClose() }
                    .semantics { contentDescription = clear },
                contentAlignment = Alignment.Center,
            ) { com.finanplus.ui.components.AppIcon(com.finanplus.ui.components.Ico.CLOSE, p.muted, size = 20.dp) }
        },
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Search),
        keyboardActions = androidx.compose.foundation.text.KeyboardActions(onSearch = { keyboard?.hide() }),
        shape = RoundedCornerShape(50),
        colors = androidx.compose.material3.TextFieldDefaults.colors(
            focusedContainerColor = p.solid, unfocusedContainerColor = p.solid,
            focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent, unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
        ),
    )
}

/**
 * Filtros de um toque: Todos, Receitas, Despesas, Pendentes.
 * Receitas/Despesas e Pendentes combinam (ex.: despesas pendentes). "Realizados" fica no botão de ajuste.
 */
@Composable
private fun FilterChips(nav: com.finanplus.ui.Nav) {
    val f = nav.filters
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        Pill("Todos", selected = f.kind == null && f.paid == null) { f.kind = null; f.paid = null }
        Pill("Receitas", selected = f.kind == Kind.INCOME) { f.kind = if (f.kind == Kind.INCOME) null else Kind.INCOME }
        Pill("Despesas", selected = f.kind == Kind.EXPENSE) { f.kind = if (f.kind == Kind.EXPENSE) null else Kind.EXPENSE }
        Pill("Pendentes", selected = f.paid == false) { f.paid = if (f.paid == false) null else false }
    }
}

/** Saldo das contas ao fim do período somando os meses anteriores: realizado e previsto. */
private data class Accumulated(val balance: Long, val forecast: Long)

/**
 * Receitas, despesas e saldo do período (realizados) e, embaixo, o que está pendente.
 * Com [acc] (opção "Acumular saldo entre os meses"), a coluna Saldo mostra o saldo das contas ao fim do
 * período, com o saldo inicial e os meses anteriores; receitas e despesas continuam sendo só as do período.
 */
@Composable
private fun PeriodSummary(flow: com.finanplus.core.Flow, pending: com.finanplus.core.Pending, hide: Boolean, acc: Accumulated? = null, accOffByFilter: Boolean = false, top: @Composable () -> Unit) {
    val p = Fin.c
    val balance = acc?.balance ?: flow.balance
    val forecast = acc?.forecast ?: (flow.balance + pending.toReceive - pending.toPay)
    Glass(padding = 0.dp) { Column(Modifier.padding(start = 6.dp, end = 6.dp, top = 6.dp)) { top() }
        Column(Modifier.padding(start = 18.dp, end = 18.dp, bottom = 16.dp, top = 4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SummaryCol("Receitas", flow.income, p.green, "a receber", pending.toReceive, p.green, Modifier.weight(1f))
            SummaryCol("Despesas", flow.expense, p.red, "a pagar", pending.toPay, p.red, Modifier.weight(1f))
            SummaryCol("Saldo", balance, if (balance < 0) p.red else p.text, "previsto", forecast, if (forecast < 0) p.red else p.accent, Modifier.weight(1f),
                showSub = if (acc != null) forecast != balance else pending.toReceive > 0 || pending.toPay > 0)
        }
        if ((flow.income > 0 || flow.expense > 0) && !hide) Text(
            when {
                flow.income == flow.expense -> "Neste período, você gastou o mesmo valor que recebeu."
                flow.expense > flow.income -> "Você gastou ${Money.format(flow.expense - flow.income)} a mais do que recebeu."
                else -> "Depois das despesas, sobraram ${Money.format(flow.income - flow.expense)}."
            },
            style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(top = 10.dp),
        )
        if (acc != null || accOffByFilter) Text(
            if (acc != null) "Saldo acumulado: inclui o saldo das contas que vem dos meses anteriores."
            else "Com filtro, o saldo mostra só este período (sem acumular).",
            style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(top = 6.dp),
        )
        } }
}

@Composable
private fun SummaryCol(
    label: String, value: Long, color: androidx.compose.ui.graphics.Color, subLabel: String, sub: Long, subColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier, showSub: Boolean = sub > 0,
) {
    val p = Fin.c
    androidx.compose.foundation.layout.Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = p.muted, maxLines = 1)
        MoneyText(value, color = color, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
        if (showSub) {
            Text(subLabel, style = MaterialTheme.typography.labelSmall, color = p.muted, maxLines = 1, modifier = Modifier.padding(top = 2.dp))
            MoneyText(sub, color = subColor, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
        }
    }
}

/** Título de cada dia dentro do painel: "Quinta, 15 de outubro" e o saldo do dia (mesma regra do calendário). */
@Composable
internal fun DayGroupHeader(date: LocalDate, total: com.finanplus.core.DayTotal, today: LocalDate, hide: Boolean, first: Boolean) {
    val p = Fin.c
    Row(Modifier.fillMaxWidth().padding(top = if (first) 12.dp else 18.dp, bottom = 2.dp, start = 18.dp, end = 18.dp), verticalAlignment = Alignment.CenterVertically) {
        val title = com.finanplus.core.MonthCalendar.dayTitle(date, today)
        Text(
            when (date) { today -> "Hoje, "; today.minusDays(1) -> "Ontem, "; today.plusDays(1) -> "Amanhã, "; else -> null }?.let { it + title.replaceFirstChar { c -> c.lowercase() } } ?: title,
            Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp), fontWeight = FontWeight.SemiBold, color = p.muted,
        )
        if (!hide) {
            // total do dia: só receitas e despesas; reservas para meta aparecem em âmbar
            val net = total.net
            val parts = buildList {
                if (total.hasFlow) add(((if (net > 0) "+ " else if (net < 0) "− " else "") + Money.format(kotlin.math.abs(net))) to p.muted)
                if (total.goals != 0L) add(androidx.compose.ui.res.stringResource(
                    if (total.goals > 0) com.finanplus.R.string.day_goals_saved else com.finanplus.R.string.day_goals_withdrawn, Money.format(kotlin.math.abs(total.goals)),
                ) to if (total.goals > 0) p.goal else p.green)
            }
            Column(horizontalAlignment = Alignment.End) { parts.forEach { (text, color) -> Text(text, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp), color = color) } }
        }
    }
}

/** Folha "Período e filtros": datas livres, atalhos e situação (inclui "Realizados"). As mudanças valem na hora. */
@Composable
fun MovesFiltersSheet(s: AppState, close: () -> Unit) {
    val f = LocalNav.current.filters
    Header("Período e filtros", "O período também vale para o Resumo.")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        DateField("De", f.from, { f.from = it }, Modifier.weight(1f), allowClear = true)
        DateField("Até", f.to, { f.to = it }, Modifier.weight(1f), allowClear = true)
    }
    Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        Pill("Este mês", Modifier.weight(1f)) { f.thisMonth() }
        Pill("30 dias", Modifier.weight(1f)) { val t = LocalDate.now(); f.to = t; f.from = t.minusDays(29) }
        Pill("Tudo", Modifier.weight(1f)) { val ds = s.txs.map { it.date }; f.from = ds.minOrNull(); f.to = ds.maxOrNull() }
    }
    com.finanplus.ui.components.GroupTitle("Situação")
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        listOf<Pair<Boolean?, String>>(null to "Todos", true to "Realizados", false to "Pendentes").forEach { (v, l) -> Pill(l, selected = f.paid == v) { f.paid = v } }
    }
    Spacer(Modifier.height(12.dp))
    com.finanplus.ui.components.PrimaryButton("Pronto", onClick = close)
}

@Composable
fun Column2(eyebrow: String, title: String, modifier: Modifier = Modifier) {
    androidx.compose.foundation.layout.Column(modifier) {
        Eyebrow(eyebrow)
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 10.dp).semantics { heading() })
    }
}
