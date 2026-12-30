// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.screens

import com.finanplus.ui.components.Panel
import com.finanplus.ui.components.PanelRow
import com.finanplus.ui.components.Tile
import com.finanplus.ui.components.TilePair
import com.finanplus.ui.components.TopAction
import com.finanplus.ui.components.TopActions
import com.finanplus.ui.components.Tone
import com.finanplus.ui.theme.BigMoney
import com.finanplus.ui.theme.MidMoney
import com.finanplus.ui.theme.TileMoney
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finanplus.core.MoneyView
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.foundation.clickable
import com.finanplus.ui.components.AppIcon
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.finanplus.R
import com.finanplus.core.Debts
import com.finanplus.core.Words
import com.finanplus.ui.components.BackLink
import com.finanplus.core.AppState
import com.finanplus.core.Finance
import com.finanplus.core.Kind
import com.finanplus.core.Money
import com.finanplus.core.Ops
import com.finanplus.core.Outcome
import com.finanplus.core.ym
import com.finanplus.ui.LocalNav
import com.finanplus.ui.Sheet
import com.finanplus.ui.components.Bar
import com.finanplus.ui.components.BR
import com.finanplus.ui.components.Eyebrow
import com.finanplus.ui.components.Field
import com.finanplus.ui.components.Glass
import com.finanplus.ui.components.Ico
import com.finanplus.ui.components.IconTile
import com.finanplus.ui.components.LocalDialogs
import com.finanplus.ui.components.LocalPrivacy
import com.finanplus.ui.components.ManageItem
import com.finanplus.ui.components.MoneyText
import com.finanplus.ui.components.Pill
import com.finanplus.ui.components.PrimaryButton
import com.finanplus.ui.components.SelectField
import com.finanplus.ui.components.br
import com.finanplus.ui.components.sensitive
import com.finanplus.ui.screenPadding
import com.finanplus.ui.theme.Fin

/**
 * Meu dinheiro (REDESIGN-COERENCIA.md): resumo no topo (saldo nas contas, fatura aberta e guardado em metas),
 * alerta de meta fora do prazo e cards de navegação. Cada card abre a sua tela, com "‹ Meu dinheiro" para voltar.
 */
@Composable
fun AccountsScreen(s: AppState) {
    val nav = LocalNav.current
    val page = nav.moneyPage
    androidx.activity.compose.BackHandler(enabled = page != null) { nav.moneyPage = if (page!!.startsWith(PAGE_GOAL) || page == PAGE_WHATIF_SAVE) PAGE_GOALS else null }
    val list = rememberLazyListState()
    androidx.compose.runtime.LaunchedEffect(page) { list.scrollToItem(0) }
    LazyColumn(state = list, contentPadding = screenPadding(), modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
        val goal = page?.takeIf { it.startsWith(PAGE_GOAL) }?.removePrefix(PAGE_GOAL)?.let { id -> s.goals.firstOrNull { it.id == id } }
        when {
            goal != null -> item(key = page) { GoalDetailContent(s, goal) }
            page == PAGE_WHATIF || page == PAGE_WHATIF_SAVE -> item(key = page) {
                Column { SimulatorSheet(s, Sheet.Simulator(if (page == PAGE_WHATIF_SAVE) "save" else null), close = {}, onExit = { nav.moneyPage = if (page == PAGE_WHATIF_SAVE) PAGE_GOALS else null }) }
            }
            // meta excluída com a tela dela aberta: volta para a lista
            page?.startsWith(PAGE_GOAL) == true || page == PAGE_GOALS -> item { PageHead(stringResource(R.string.money_goals), if (s.goals.isEmpty()) stringResource(R.string.money_goals_empty) else ""); GoalsListContent(s) }
            else -> when (page) {
            PAGE_ACCOUNTS -> accountsPage(s)
            PAGE_DEBTS -> debtsPage(s)
            PAGE_LIMITS -> item { PageHead(stringResource(R.string.money_limits), stringResource(R.string.limits_sheet_subtitle)); LimitsListContent(s) }
            PAGE_CATEGORIES -> item { PageHead(stringResource(R.string.cats_title), stringResource(R.string.cats_subtitle)); CategoriesPage(s) }
            else -> overview(s)
            }
        }
    }
}

internal const val PAGE_ACCOUNTS = "contas"
internal const val PAGE_DEBTS = "dividas"
internal const val PAGE_LIMITS = "limites"
internal const val PAGE_GOALS = "metas"
/** seguido do id da meta */
internal const val PAGE_GOAL = "meta:"
internal const val PAGE_WHATIF = "ese"
/** "E se eu economizar…" aberto por Metas */
internal const val PAGE_WHATIF_SAVE = "ese:save"
internal const val PAGE_CATEGORIES = "categorias"

/** Cabeçalho das telas de Meu dinheiro: "‹ Meu dinheiro", título e linha de apoio. */
@Composable
private fun PageHead(title: String, subtitle: String) {
    val nav = LocalNav.current
    BackLink(stringResource(R.string.money_title)) { nav.moneyPage = null }
    Column(Modifier.padding(start = 4.dp, bottom = 10.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall.copy(fontSize = 25.sp), modifier = Modifier.semantics { heading() })
        if (subtitle.isNotEmpty()) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Fin.c.muted)
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.overview(s: AppState) {
    item {
        val hide = LocalPrivacy.current
        Row(Modifier.fillMaxWidth().padding(start = 4.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.money_title), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.semantics { heading() })
                Text(stringResource(R.string.money_subtitle), style = MaterialTheme.typography.bodyMedium, color = Fin.c.muted)
            }
            TopActions {
                TopAction(if (hide) Ico.EYE_OFF else Ico.EYE, if (hide) "Mostrar valores financeiros" else "Ocultar valores financeiros") {
                    com.finanplus.data.Repo.update { it.copy(privacy = !it.privacy) }
                }
            }
        }
    }
    item { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { OverviewBlocks(s) } }
}

/** Os blocos da visão geral: contas, cartões e um bloco por assunto, cada um já com o número que importa. */
@Composable
private fun OverviewBlocks(s: AppState) {
    val nav = LocalNav.current
    val p = Fin.c
    val hide = LocalPrivacy.current
    val today = com.finanplus.ui.components.LocalToday.current
    val o = remember(s, today) { MoneyView.overview(s, today) }
    val usage = remember(s, today) { Finance.budgetUsage(s, today.ym()) }
    fun money(v: Long) = if (hide) "R$ ••••" else Money.format(v)
    fun visible(f: com.finanplus.core.Feature) = com.finanplus.core.Features.visible(s, f)

    Glass(padding = 0.dp, onClick = { nav.moneyPage = PAGE_ACCOUNTS }) {
        Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 16.dp, top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.money_in_accounts_title), style = MaterialTheme.typography.bodyMedium, color = p.muted)
                MoneyText(o.inAccounts, color = if (o.inAccounts < 0) p.red else p.text, style = BigMoney.copy(fontSize = 35.sp))
            }
            // o bloco inteiro abre "Contas e cartões"; a seta diz isso
            AppIcon(Ico.NEXT, p.muted, size = 20.dp, description = stringResource(R.string.money_accounts_cards))
        }
        Column(Modifier.padding(top = 4.dp, bottom = 6.dp)) {
            s.accounts.forEachIndexed { i, a ->
                val v = Finance.accountBalance(s, a)
                PanelRow(
                    a.name, subtitle = if (a.inTotal) null else stringResource(R.string.money_account_isolated), icon = if (i == 0) Ico.BANK else Ico.EXTRA, tone = if (i == 0) Tone.PRIMARY else Tone.POSITIVE, first = i == 0,
                    onClick = { nav.open(Sheet.AccountEdit(a.id)) },
                    trailing = { MoneyText(v, color = if (v < 0) p.red else p.text, style = MaterialTheme.typography.bodyLarge) },
                )
            }
        }
    }
    if (visible(com.finanplus.core.Feature.GOALS)) GoalAlert(s)
    if (visible(com.finanplus.core.Feature.CARDS)) {
        val cards = remember(s, today) { MoneyView.cards(s, today) }
        cards.forEach { r -> CardCard(r, onOpen = { nav.open(Sheet.CardDetail(r.card.id)) }, onPay = { nav.open(Sheet.PayInvoice(r.card.id)) }) }
        if (cards.isEmpty()) Panel { PanelRow("Cadastrar um cartão", subtitle = "Para acompanhar fatura, limite e vencimento", icon = Ico.CARD, tone = Tone.CARD, first = true, chevron = true, onClick = { nav.open(Sheet.CardEdit()) }) }
    }
    // recursos ocultos (RECURSOS.md) não aparecem aqui; os blocos se reorganizam sem deixar buraco
    val tiles = buildList<@Composable (Modifier) -> Unit> {
        if (visible(com.finanplus.core.Feature.GOALS)) add { m ->
            Tile(Ico.GOAL, Tone.GOAL, stringResource(R.string.money_goals), m, note = s.goals.size.takeIf { it > 0 }?.toString(),
                support = if (s.goals.isEmpty()) stringResource(R.string.money_goals_empty) else "guardados", onClick = { nav.moneyPage = PAGE_GOALS },
                value = if (s.goals.isEmpty()) null else ({ MoneyText(o.inGoals, style = TileMoney) }))
        }
        if (visible(com.finanplus.core.Feature.LIMITS)) add { m ->
            val over = s.limits.count { (c, l) -> (usage[c] ?: 0L) > l }
            val near = s.limits.count { (c, l) -> l > 0 && (usage[c] ?: 0L) in (l * 8 / 10)..l }
            Tile(Ico.SPEED, if (over > 0) Tone.NEGATIVE else Tone.PRIMARY, "Limites", m, note = s.limits.size.takeIf { it > 0 }?.toString(),
                support = when { s.limits.isEmpty() -> stringResource(R.string.money_limits_none); over > 0 -> "acima do limite"; near > 0 -> "perto do limite"; else -> "nenhum perto do teto" },
                onClick = { nav.moneyPage = PAGE_LIMITS },
                value = if (s.limits.isEmpty()) null else ({ Text(if (over > 0) Words.count(over, "categoria", "categorias") else if (near > 0) Words.count(near, "categoria", "categorias") else "Tudo dentro", style = MaterialTheme.typography.bodyLarge) }))
        }
        if (visible(com.finanplus.core.Feature.DEBTS)) add { m ->
            Tile(Ico.DEBT, Tone.NEGATIVE, stringResource(R.string.money_debts), m, support = Debts.summary(s, hide) ?: stringResource(R.string.money_debts_empty), minHeight = 104.dp, onClick = { nav.moneyPage = PAGE_DEBTS })
        }
        if (visible(com.finanplus.core.Feature.SHARED)) add { m ->
            Tile(Ico.GROUP, Tone.POSITIVE, "Compartilhadas", m, support = if (s.shared.isEmpty()) "Divida contas e veja quem já pagou" else sharedCardSubtitle(s, hide), minHeight = 104.dp, onClick = { nav.open(Sheet.SharedList) })
        }
        if (visible(com.finanplus.core.Feature.SIMULATOR)) add { m ->
            Tile(Ico.SCIENCE, Tone.NEUTRAL, stringResource(R.string.money_whatif), m, support = "teste antes de decidir", minHeight = 104.dp, onClick = { nav.moneyPage = PAGE_WHATIF })
        }
        add { m -> Tile(Ico.TAG, Tone.NEUTRAL, stringResource(R.string.cats_title), m, support = "${s.cats.expense.size} de despesa · ${s.cats.income.size} de receita", minHeight = 104.dp, onClick = { nav.moneyPage = PAGE_CATEGORIES }) }
    }
    tiles.chunked(2).forEach { row -> if (row.size == 2) TilePair(row[0], row[1]) else row[0](Modifier.fillMaxWidth()) }
    FeaturesHint(s)
}

/** Meta fora do prazo vira alerta com ação ("Ajustar contribuição"). Mostra a mais urgente. */
@Composable
private fun GoalAlert(s: AppState) {
    val p = Fin.c
    val nav = LocalNav.current
    val hide = LocalPrivacy.current
    val today = com.finanplus.ui.components.LocalToday.current
    val (goal, plan) = s.goals.asSequence().map { it to Finance.goalPlan(s, it, today) }
        .filter { (_, pl) -> !pl.done && (pl.late || pl.pastDue) }.minByOrNull { (g, _) -> g.deadline ?: java.time.LocalDate.MAX } ?: return
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(p.warningContainer).padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp),
        verticalAlignment = Alignment.Top,
    ) {
        AppIcon(Ico.WARNING, p.warning, size = 22.dp)
        Column(Modifier.weight(1f).padding(start = 10.dp)) {
            Text(
                if (plan.pastDue) stringResource(R.string.money_goal_past, goal.name) else stringResource(R.string.money_goal_late, goal.name),
                style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = p.text,
            )
            val needed = plan.needed
            if (needed != null && goal.deadline != null) Text(
                stringResource(R.string.money_goal_needed, com.finanplus.core.MonthCalendar.monthName(goal.deadline.ym()) + " de " + goal.deadline.year, if (hide) "R$ ••••" else Money.format(needed)),
                style = MaterialTheme.typography.bodyMedium, color = p.text,
            )
            androidx.compose.material3.TextButton(onClick = { nav.open(Sheet.GoalEdit(goal.id)) }, Modifier.heightIn(min = 48.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                Text(stringResource(R.string.money_goal_adjust), color = p.warning, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** Contas e cartões: contas em linhas tocáveis e um card por cartão com a fatura dentro. */
private fun androidx.compose.foundation.lazy.LazyListScope.accountsPage(s: AppState) {
    item { PageHead(stringResource(R.string.money_accounts_cards), "") }
    item {
        val nav = LocalNav.current
        val p = Fin.c
        val hide = LocalPrivacy.current
        SectionAdd(stringResource(R.string.money_accounts), stringResource(R.string.money_add_account), stringResource(R.string.money_add_account_cd)) { nav.open(Sheet.AccountEdit()) }
        Panel {
            if (s.accounts.isEmpty()) Text(stringResource(R.string.money_accounts_empty), style = MaterialTheme.typography.bodyMedium, color = p.muted, modifier = Modifier.padding(18.dp))
            s.accounts.forEachIndexed { i, a ->
                val reserved = MoneyView.reservedFrom(s, a)
                val v = Finance.accountBalance(s, a)
                PanelRow(
                    a.name, icon = if (i == 0) Ico.BANK else Ico.EXTRA, tone = if (i == 0) Tone.PRIMARY else Tone.POSITIVE, first = i == 0,
                    subtitle = when {
                        !a.inTotal -> stringResource(R.string.money_account_isolated)
                        reserved > 0 -> stringResource(R.string.money_account_reserved, if (hide) "R$ ••••" else Money.format(reserved))
                        else -> stringResource(R.string.money_account_balance)
                    },
                    onClick = { nav.open(Sheet.AccountEdit(a.id)) },
                    trailing = { MoneyText(v, color = if (v < 0) p.red else p.text, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)) },
                )
            }
        }
        // transferência entre contas (TRANSFERENCIAS.md): só faz sentido com duas contas ou mais
        if (s.accounts.size > 1) com.finanplus.ui.components.BlockButton(stringResource(R.string.transfer_choice), Modifier.fillMaxWidth().padding(top = 10.dp), icon = Ico.MOVES, quiet = true) {
            nav.open(Sheet.TransferEdit())
        }
    }
    // Cartões oculto (RECURSOS.md): a seção some; as faturas continuam em Próximos vencimentos no Início
    if (com.finanplus.core.Features.visible(s, com.finanplus.core.Feature.CARDS)) item {
        val nav = LocalNav.current
        SectionAdd(stringResource(R.string.money_cards), stringResource(R.string.money_add_card), stringResource(R.string.money_add_card_cd)) { nav.open(Sheet.CardEdit()) }
        if (s.cards.isEmpty()) Text(stringResource(R.string.money_cards_empty), style = MaterialTheme.typography.bodySmall, color = Fin.c.muted, modifier = Modifier.padding(start = 4.dp, top = 4.dp))
    }
    if (com.finanplus.core.Features.visible(s, com.finanplus.core.Feature.CARDS)) item {
        val nav = LocalNav.current
        val today = com.finanplus.ui.components.LocalToday.current
        val cards = remember(s, today) { MoneyView.cards(s, today) }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { cards.forEach { r -> CardCard(r, onOpen = { nav.open(Sheet.CardDetail(r.card.id)) }, onPay = { nav.open(Sheet.PayInvoice(r.card.id)) }) } }
    }
}

/** Dívidas: empréstimos e financiamentos montados das parcelas da categoria Dívidas. */
private fun androidx.compose.foundation.lazy.LazyListScope.debtsPage(s: AppState) {
    item { PageHead(stringResource(R.string.money_debts), stringResource(R.string.debts_subtitle)) }
    item {
        val nav = LocalNav.current
        val p = Fin.c
        val hide = LocalPrivacy.current
        val debts = remember(s) { Debts.list(s) }
        val open = debts.filter { !it.done }.sumOf { it.pendingTotal }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (open > 0) Glass(padding = 18.dp, brush = com.finanplus.ui.components.heroBrush()) {
                Text("Falta pagar", style = MaterialTheme.typography.bodyMedium, color = p.muted)
                MoneyText(open, style = BigMoney.copy(fontSize = 35.sp))
            }
            if (debts.isEmpty()) Glass(padding = 18.dp) { Text(stringResource(R.string.debts_empty), style = MaterialTheme.typography.bodyMedium, color = p.muted) }
            debts.forEach { d ->
                val next = d.next
                Glass(padding = 18.dp, onClick = { (next ?: d.parcels.last()).let { nav.open(Sheet.TxEdit(it.kind, it.id)) } }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconTile(Ico.BANK, if (d.done) p.green else p.red, if (d.done) p.washGreen else p.washRed)
                        Text(com.finanplus.core.Words.ordinal(d.name), Modifier.weight(1f).padding(horizontal = 12.dp), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(stringResource(R.string.debts_progress, d.paidCount, d.totalCount), style = MaterialTheme.typography.bodySmall, color = p.muted)
                    }
                    Bar(if (d.totalCount > 0) d.paidCount.toFloat() / d.totalCount else 0f, if (d.done) p.green else p.red, Modifier.padding(top = 12.dp, bottom = 8.dp).sensitive(hide))
                    Row(Modifier.fillMaxWidth()) {
                        Text(
                            if (next == null) stringResource(R.string.debts_done)
                            else stringResource(R.string.debts_next, if (hide) "R$ ••••" else Money.format(next.value), next.date.br()),
                            Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = if (next != null && next.date.isBefore(com.finanplus.ui.components.LocalToday.current)) p.red else p.muted,
                        )
                        if (!d.done) Text(stringResource(R.string.debts_left, if (hide) "R$ ••••" else Money.format(d.pendingTotal)), style = MaterialTheme.typography.bodyMedium, color = p.muted)
                    }
                }
            }
            com.finanplus.ui.components.BlockButton(stringResource(R.string.debts_new), Modifier.fillMaxWidth(), icon = Ico.ADD, quiet = true) { nav.open(Sheet.TxEdit(com.finanplus.core.Kind.EXPENSE, category = Debts.CATEGORY)) }
        }
    }
}

/** Título de seção com o botão "+" à direita (contentDescription "Adicionar …"). */
@Composable
private fun SectionAdd(title: String, addLabel: String, addDescription: String, onAdd: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f).padding(start = 6.dp).semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        Pill(addLabel, Modifier.semantics { contentDescription = addDescription }, icon = Ico.ADD, onClick = onAdd)
    }
}

/** Cartão de crédito: nome e vencimento em cima, a fatura aberta com "Pagar fatura" e o uso do limite. */
@Composable
private fun CardCard(r: MoneyView.CardRow, onOpen: () -> Unit, onPay: () -> Unit) {
    val p = Fin.c
    val hide = LocalPrivacy.current
    Glass(Modifier.testTag("money_card_" + r.card.id), padding = 18.dp, onClick = onOpen, wash = p.washCard) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIcon(Ico.CARD, p.card, size = 22.dp, filled = true)
            Text(r.card.name, Modifier.weight(1f).padding(horizontal = 8.dp), style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp), fontWeight = FontWeight.Medium, maxLines = if (com.finanplus.ui.components.bigText()) 3 else 1, overflow = TextOverflow.Ellipsis)
            val d = r.daysToDue
            if (r.invoice != null) Text(
                modifier = if (com.finanplus.ui.components.bigText()) Modifier.weight(1f) else Modifier, textAlign = TextAlign.End,
                text = when { d == null -> ""; d < 0 -> "venceu em ${MoneyView.dm(r.invoice.due)}"; d == 0L -> "vence hoje"; d == 1L -> "vence amanhã"; else -> "vence em $d dias" },
                style = MaterialTheme.typography.bodySmall, color = if (d != null && d <= 3) p.red else p.muted, fontWeight = if (d != null && d <= 3) FontWeight.SemiBold else FontWeight.Normal,
            )
        }
        if (r.invoice != null) {
            val value: @Composable (Modifier) -> Unit = { m -> MoneyText(r.open, m, style = MidMoney) }
            val pay: @Composable () -> Unit = { com.finanplus.ui.components.BlockButton(stringResource(R.string.money_card_pay), onClick = onPay) }
            if (androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f) { value(Modifier.padding(vertical = 6.dp)); pay() }
            else Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) { value(Modifier.weight(1f)); pay() }
        } else Text(stringResource(R.string.money_card_no_invoice), Modifier.padding(top = 6.dp), style = MaterialTheme.typography.bodyMedium, color = p.muted)
        // uso do limite
        val barCd = MoneyView.barDescription(r, hide)
        Column(Modifier.padding(top = 12.dp).semantics(mergeDescendants = true) { contentDescription = barCd }) {
            Bar(r.pct / 100f, if (r.band == MoneyView.Band.NORMAL) p.card else p.warning, Modifier.sensitive(hide))
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (r.band == MoneyView.Band.CRITICAL) AppIcon(Ico.WARNING, p.warning, Modifier.padding(end = 4.dp), size = 16.dp, filled = true)
                Text(
                    if (hide) stringResource(R.string.money_card_limit_hidden) else stringResource(R.string.money_card_limit_line, r.pct, Money.format(r.available)),
                    style = MaterialTheme.typography.bodyMedium, color = if (r.band == MoneyView.Band.CRITICAL) p.text else p.muted,
                )
            }
        }
        Text(stringResource(R.string.money_card_cycle, r.card.close, r.card.due), Modifier.padding(top = 2.dp), style = MaterialTheme.typography.bodySmall, color = p.muted)
    }
}
