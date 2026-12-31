// Finan+ — Copyright (C) 2026 bezkyn
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finanplus.core.AppState
import com.finanplus.core.Cume
import com.finanplus.core.CumePlan
import com.finanplus.core.Money
import com.finanplus.core.MonthCalendar
import com.finanplus.core.ym
import com.finanplus.data.Repo
import com.finanplus.ui.LocalNav
import com.finanplus.ui.LocalTxSnackbar
import com.finanplus.ui.components.AppIcon
import com.finanplus.ui.components.BackLink
import com.finanplus.ui.components.Bar
import com.finanplus.ui.components.BlockButton
import com.finanplus.ui.components.Field
import com.finanplus.ui.components.Giant
import com.finanplus.ui.components.GiantWord
import com.finanplus.ui.components.Glass
import com.finanplus.ui.components.GroupTitle
import com.finanplus.ui.components.Ico
import com.finanplus.ui.components.LocalDialogs
import com.finanplus.ui.components.LocalPrivacy
import com.finanplus.ui.components.LocalToday
import com.finanplus.ui.components.MoneyField
import com.finanplus.ui.components.MoneyText
import com.finanplus.ui.components.OptionSheet
import com.finanplus.ui.components.Panel
import com.finanplus.ui.components.PanelRow
import com.finanplus.ui.components.PrimaryButton
import com.finanplus.ui.components.SheetShape
import com.finanplus.ui.components.SheetSurface
import com.finanplus.ui.components.Stepper
import com.finanplus.ui.components.Tile
import com.finanplus.ui.components.TilePair
import com.finanplus.ui.components.Tone
import com.finanplus.ui.components.categoryIcon
import com.finanplus.ui.components.categoryTone
import com.finanplus.ui.components.color
import com.finanplus.ui.components.sensitive
import com.finanplus.ui.theme.BigMoney
import com.finanplus.ui.theme.Fin
import com.finanplus.ui.theme.Ground
import com.finanplus.ui.theme.TileMoney
import kotlinx.coroutines.launch

/* Cume (CUME.md): fase, próximo passo e divisão do mês. As contas ficam em core/Cume.kt. */

private fun save(f: (CumePlan) -> CumePlan) = Repo.update { it.copy(cume = f(it.cume)) }

private val Cume.Part.icon: Ico get() = when (this) {
    Cume.Part.SELF -> Ico.INVEST; Cume.Part.GIVE -> Ico.DONATE; Cume.Part.BILLS -> Ico.RECEIPT
    Cume.Part.INVEST -> Ico.TREND; Cume.Part.DREAMS -> Ico.GOAL; Cume.Part.FREE -> Ico.GIFTS
}
private val Cume.Part.tone: Tone get() = when (this) {
    Cume.Part.SELF -> Tone.CARD; Cume.Part.GIVE -> Tone.NEGATIVE; Cume.Part.BILLS -> Tone.PRIMARY
    Cume.Part.INVEST -> Tone.POSITIVE; Cume.Part.DREAMS -> Tone.GOAL; Cume.Part.FREE -> Tone.NEUTRAL
}

@Composable
private fun CumeHead(title: String, subtitle: String, back: String, onBack: () -> Unit) {
    BackLink(back, onClick = onBack)
    Column(Modifier.padding(start = 4.dp, bottom = 10.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall.copy(fontSize = 27.sp, lineHeight = 33.sp), modifier = Modifier.semantics { heading() })
        if (subtitle.isNotEmpty()) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Fin.c.muted)
    }
}

@Composable
internal fun CumeScreen(s: AppState) = Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    val nav = LocalNav.current
    val p = Fin.c
    val hide = LocalPrivacy.current
    val today = LocalToday.current
    val now = remember(s, today) { Cume.now(s, today) }
    val next = now.next
    fun money(v: Long) = if (hide) "R$ ••••" else Money.format(v)

    Column { CumeHead("Cume", "", "Meu dinheiro") { nav.moneyPage = null } }
    Mountain(now, hide)
    Column {
        Giant(
            if (hide) "Sua fase" else Cume.PHASES[now.phase].name,
            support = when {
                hide -> null
                next == null -> "Você chegou ao topo da montanha."
                now.phase == 0 -> Cume.PHASES[0].say
                else -> "Faltam ${Cume.points(next.from - now.factor, up = true)} para chegar em ${next.name}"
            },
        ) { GiantWord(if (hide) "••" else Cume.points(now.factor) + if (now.factor == 1.0) " ponto" else " pontos") }
        if (now.phase > 0 && next != null) Bar(now.inPhase, p.accent, Modifier.padding(horizontal = 4.dp, vertical = 6.dp).sensitive(hide))
    }

    // o que fazer agora: um passo só
    Glass(padding = 18.dp) {
        val c = Fin.c
        Text("Próximo passo", style = MaterialTheme.typography.bodyMedium, color = c.muted)
        val need = now.needed
        val (big, say) = when {
            now.income <= 0 -> "Diga quanto você ganha" to "Ainda não há um mês completo de lançamentos. Dá para digitar os números."
            now.rate <= 0 -> "Diga quanto rende" to "É o rendimento do seu investimento, já sem a inflação."
            now.invest <= 0 -> "Comece a investir" to "Qualquer valor já tira você do zero. Se você já investe, confira em \"Onde entra cada coisa\"."
            next == null -> "Continue assim" to Cume.PHASES.last().say
            need != null && need <= now.income -> "Investir ${money(need)} por mês" to "Hoje são ${money(now.invest)} por mês${if (s.cume.invest == null) ", em média" else ""}. ${Cume.PHASES[now.phase].say}"
            else -> "Ganhar mais" to "Só com a renda de hoje não dá para chegar na próxima fase. O caminho é aumentar a renda e investir a diferença."
        }
        Text(big, Modifier.padding(top = 2.dp), style = MaterialTheme.typography.titleLarge)
        Text(say, Modifier.padding(top = 4.dp), style = MaterialTheme.typography.bodyMedium, color = c.muted)
        if (now.income <= 0 || now.rate <= 0) BlockButton("Informar", Modifier.fillMaxWidth().padding(top = 12.dp)) { nav.moneyPage = PAGE_CUME_NUMBERS }
        else if (now.invest <= 0) BlockButton("Onde entra cada coisa", Modifier.fillMaxWidth().padding(top = 12.dp)) { nav.moneyPage = PAGE_CUME_PARTS }
    }
    MonthBlock(s, hide)
    GroupTitle("Seu ritmo")
    TilePair(
        { m -> Tile(Ico.SALARY, Tone.POSITIVE, "Ganho por mês", m, minHeight = 124.dp, onClick = { nav.moneyPage = PAGE_CUME_NUMBERS }) { MoneyText(now.income, style = TileMoney) } },
        { m -> Tile(Ico.TREND, Tone.GOAL, "Rende por ano", m, support = "acima da inflação", minHeight = 124.dp, onClick = { nav.moneyPage = PAGE_CUME_NUMBERS }) { Text(if (now.rate > 0) Cume.rateText(now.rate) + "%" else "Informar", style = TileMoney) } },
    )
    if (now.invest > 0) Glass(padding = 18.dp, wash = p.washCard) {
        Text("Se continuar assim, em 10 anos", style = MaterialTheme.typography.bodyMedium, color = Fin.c.muted)
        MoneyText(Cume.after(now.invest, now.rate, 10), style = BigMoney)
        Text("Só com o que você investir daqui em diante, em dinheiro de hoje. O rendimento pode mudar, e impostos ficam de fora.", style = MaterialTheme.typography.bodySmall, color = Fin.c.muted)
    }

    Panel {
        PanelRow("Onde entra cada coisa", subtitle = "Categorias, metas e contas de cada parte", icon = Ico.TAG, tone = Tone.NEUTRAL, first = true, chevron = true, onClick = { nav.moneyPage = PAGE_CUME_PARTS })
        PanelRow("Ajustar números", subtitle = "Renda, investimento e rendimento", icon = Ico.TUNE, tone = Tone.NEUTRAL, chevron = true, onClick = { nav.moneyPage = PAGE_CUME_NUMBERS })
    }
    Text(
        "Inspirado no livro Fator de Enriquecimento, de Paulo Vieira (Editora Gente, 2016). Sem vínculo com o autor ou a editora. O Cume organiza e calcula: não é recomendação de investimento.",
        Modifier.padding(horizontal = 6.dp, vertical = 6.dp), style = MaterialTheme.typography.bodySmall, color = p.muted,
    )
}

/** O mês inteiro, um de cada vez: o que entra, o que sai e o que alocar em cada uma das seis partes. */
@Composable
private fun MonthBlock(s: AppState, hide: Boolean) {
    val today = LocalToday.current
    val snackbar = LocalTxSnackbar.current
    val scope = rememberCoroutineScope()
    // passo a partir do mês atual: na virada do mês, a tela acompanha
    var step by rememberSaveable { mutableStateOf(0) }
    val ym = today.ym().plusMonths(step.toLong())
    val m = remember(s, today, step) { Cume.month(s, ym, today) }
    var pick by rememberSaveable { mutableStateOf(false) }
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    val plan = s.cume
    val planned = ym in plan.alloc
    fun money(v: Long) = if (hide) "R$ ••••" else Money.format(v)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Arrow(Ico.PREV, "Mês anterior", step > 0) { step-- }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    MonthCalendar.monthName(ym).replaceFirstChar { it.uppercase() } + if (ym.year != today.year) " de ${ym.year}" else "",
                    Modifier.semantics { heading(); liveRegion = LiveRegionMode.Polite }, style = MaterialTheme.typography.titleLarge,
                )
                Text(if (step == 0) "Mês atual" else if (planned) "Planejado" else "Previsão", style = MaterialTheme.typography.bodySmall, color = Fin.c.muted)
            }
            Arrow(Ico.NEXT, "Próximo mês", step < MAX_AHEAD) { step++ }
        }
        TilePair(
            { mod -> Tile(Ico.INCOME, Tone.POSITIVE, "Entra no mês", mod, minHeight = 124.dp, support = when { m.estimated -> "estimado: nada previsto"; m.toReceive > 0 -> "${money(m.toReceive)} a receber"; else -> "tudo recebido" }) { MoneyText(m.income, style = TileMoney) } },
            { mod -> Tile(Ico.EXPENSE, Tone.NEGATIVE, "Sai no mês", mod, minHeight = 124.dp, support = if (m.ahead > 0) "${money(m.ahead)} por sair" else "nada por sair") { MoneyText(m.done + m.ahead, style = TileMoney) } },
        )
        if (m.estimated) Text(
            "Não há entrada lançada neste mês. Usei a sua renda de costume. Salário cadastrado como recorrente aparece aqui sozinho.",
            Modifier.padding(horizontal = 6.dp), style = MaterialTheme.typography.bodyMedium, color = Fin.c.muted,
        )
        val idea = remember(m) { Cume.suggest(m) }
        Glass(padding = 18.dp) {
            Text(if (m.left < 0) "Falta dinheiro no mês" else if (m.left == 0L && m.income > 0) "Tudo alocado" else "Falta alocar", style = MaterialTheme.typography.bodyMedium, color = Fin.c.muted)
            MoneyText(kotlin.math.abs(m.left), color = if (m.left < 0) Fin.c.red else Fin.c.text, style = BigMoney)
            Text(
                when {
                    m.income <= 0 -> "Lance ou digite a sua renda para calcular a divisão."
                    m.free < 0 -> "O que sai já passa do que entra. Comece cortando ou adiando alguma conta."
                    m.left < 0 -> "Você alocou mais do que entra. Diminua alguma parte."
                    m.left == 0L -> "Cada real deste mês já tem destino."
                    idea != null && m.slices.sumOf { maxOf(0L, it.target - it.committed) } > m.free -> "Não cobre tudo o que o cálculo pede. Posso dividir o que sobra na mesma proporção."
                    else -> "É o que entra menos o que já saiu, vai sair ou foi alocado."
                },
                Modifier.padding(top = 2.dp), style = MaterialTheme.typography.bodyMedium, color = Fin.c.muted,
            )
            if (idea != null && idea != plan.alloc[ym]) BlockButton(if (planned) "Refazer pelo cálculo" else "Alocar pelo cálculo", Modifier.fillMaxWidth().padding(top = 12.dp)) {
                val before = plan.alloc[ym].orEmpty()
                save { Cume.allocate(it, ym, idea) }
                scope.launch {
                    if (snackbar.showSnackbar("Mês alocado pelo cálculo.", actionLabel = "Desfazer", withDismissAction = true) == SnackbarResult.ActionPerformed) save { Cume.allocate(it, ym, before) }
                }
            }
            if (planned) BlockButton("Limpar alocação", Modifier.fillMaxWidth().padding(top = 8.dp), quiet = true) {
                val before = plan.alloc[ym].orEmpty()
                save { Cume.allocate(it, ym, emptyMap()) }
                scope.launch {
                    if (snackbar.showSnackbar("Alocação do mês apagada.", actionLabel = "Desfazer", withDismissAction = true) == SnackbarResult.ActionPerformed) save { Cume.allocate(it, ym, before) }
                }
            }
        }
        Panel {
            PanelRow("Divisão: ${plan.level.title}", subtitle = "Vale para todos os meses", icon = Ico.STACK, tone = Tone.PRIMARY, first = true, chevron = true, onClick = { pick = true })
            m.slices.forEach { x ->
                val red = x.over > 0
                PanelRow(
                    x.part.title, icon = x.part.icon, tone = x.part.tone, onClick = { editing = x.part.id },
                    subtitle = (if (x.part == Cume.Part.BILLS) "Até " else "Cálculo: ") + money(x.target) + " · ${x.pct}%",
                    trailing = { MoneyText(x.set, color = if (red) Fin.c.red else Fin.c.text, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)) },
                )
                Column(Modifier.padding(start = 70.dp, end = 18.dp, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (x.target > 0) Bar(x.set.toFloat() / x.target, if (red) Fin.c.red else x.part.tone.color(), Modifier.sensitive(hide), height = 6.dp)
                    val detail = listOfNotNull(
                        x.done.takeIf { it > 0 }?.let { "já saiu ${money(it)}" }, x.ahead.takeIf { it > 0 }?.let { "vai sair ${money(it)}" }, x.reserved.takeIf { it > 0 }?.let { "alocado a usar ${money(it)}" },
                    ).joinToString(" · ").replaceFirstChar { it.uppercase() }
                    if (detail.isNotEmpty()) Text(detail, style = MaterialTheme.typography.bodySmall, color = Fin.c.muted)
                    if (red && !hide) Text("Passou ${Money.format(x.over)} do teto", style = MaterialTheme.typography.bodySmall, color = Fin.c.red)
                }
            }
        }
        if (plan.level == Cume.Level.STARTER && m.slices.any { it.over > 0 }) Text(
            "Se 60% ainda não cabe para as contas, escolha Sob medida e vá baixando aos poucos.",
            Modifier.padding(horizontal = 6.dp), style = MaterialTheme.typography.bodyMedium, color = Fin.c.muted,
        )
        if (plan.level == Cume.Level.CUSTOM) Glass(padding = 18.dp) {
            Cume.Part.entries.forEachIndexed { i, part ->
                Stepper(part.title, plan.custom[i] / 5, 0..20, { v -> save { c -> c.copy(custom = c.custom.toMutableList().also { it[i] = v * 5 }) } }) { "${it * 5}%" }
            }
            val total = plan.custom.sum()
            Text(
                if (total == 100) "Fecha em 100%." else "Está em $total%. Ajuste para fechar em 100%.", Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.bodyMedium, color = if (total == 100) Fin.c.muted else Fin.c.red, fontWeight = if (total == 100) FontWeight.Normal else FontWeight.SemiBold,
            )
        }
    }
    if (pick) OptionSheet("Divisão do mês", Cume.Level.entries.map { l -> l to if (l.pct.isEmpty()) l.title else "${l.title}: ${l.pct[2]}% contas, ${l.pct[3]}% investir" }, plan.level, onClose = { pick = false }) { l -> save { it.copy(level = l) }; pick = false }
    m.slices.firstOrNull { it.part.id == editing }?.let { x ->
        AllocSheet(x, m, hide, onClose = { editing = null }) { v ->
            save { c -> Cume.allocate(c, ym, c.alloc[ym].orEmpty().let { if (v == null) it - x.part else it + (x.part to v) }) }; editing = null
        }
    }
}

/** até onde dá para olhar para a frente */
private const val MAX_AHEAD = 12

@Composable
private fun Arrow(icon: Ico, label: String, on: Boolean, onClick: () -> Unit) = Box(
    Modifier.size(48.dp).clip(CircleShape).then(if (on) Modifier.background(Fin.c.inset).clickable(role = Role.Button, onClick = onClick).semantics { contentDescription = label } else Modifier),
    contentAlignment = Alignment.Center,
) { if (on) AppIcon(icon, Fin.c.text, size = 20.dp) }

/** Quanto alocar em uma parte do mês. [onSave] com null tira a alocação. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AllocSheet(x: Cume.Slice, m: Cume.Month, hide: Boolean, onClose: () -> Unit, onSave: (Long?) -> Unit) {
    val dialogs = LocalDialogs.current
    var text by rememberSaveable(x.part, m.ym) { mutableStateOf(x.alloc?.let { Money.input(it) } ?: "") }
    fun money(v: Long) = if (hide) "R$ ••••" else Money.format(v)
    // o que dá para pôr aqui sem faltar nas outras partes
    val room = x.set + m.left
    ModalBottomSheet(
        onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = Fin.c.sheet,
        shape = SheetShape, modifier = Modifier.statusBarsPadding(), dragHandle = null,
    ) { SheetSurface(Ground.BLUE) {
        Column(Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text(x.part.title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
                Text(x.part.hint, style = MaterialTheme.typography.bodyMedium, color = Fin.c.muted)
            }
            Panel {
                @Composable fun line(t: String, v: Long, first: Boolean = false) = PanelRow(t, first = first, trailing = { MoneyText(v, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)) })
                line("O cálculo pede (${x.pct}%)", x.target, first = true)
                line("Já saiu", x.done)
                line("Previsto para sair", x.ahead)
            }
            MoneyField("Alocar neste mês (R$)", text, { text = it }, placeholder = if (hide) "••••" else Money.input(x.set))
            if (x.target > 0) BlockButton("Usar ${money(x.target)}", Modifier.fillMaxWidth(), quiet = true) { text = Money.input(x.target) }
            Text(
                (if (room > 0) "Dá para alocar até ${money(room)} aqui sem tirar das outras partes. " else "") + "É só o plano: o dinheiro continua na conta até você pagar, guardar na meta ou transferir.",
                Modifier.padding(horizontal = 4.dp), style = MaterialTheme.typography.bodyMedium, color = Fin.c.muted,
            )
            PrimaryButton("Alocar") {
                val v = Money.parse(text)
                when {
                    text.isBlank() -> onSave(null)
                    v == null || v < 0 -> dialogs.notice("Confira o valor", "Digite um valor ou deixe em branco para tirar a alocação.")
                    v < x.committed -> dialogs.notice("Valor abaixo do previsto", "${x.part.title} já tem ${money(x.committed)} entre o que saiu e o que vai sair neste mês.")
                    else -> onSave(v)
                }
            }
        }
    } }
}

/** Em qual das seis partes entra cada categoria, meta e conta de guardar. */
@Composable
internal fun CumeParts(s: AppState) = Column {
    val nav = LocalNav.current
    CumeHead("Onde entra cada coisa", "O Cume usa isto para somar o que você já lançou.", "Cume") { nav.moneyPage = PAGE_CUME }
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    var title by rememberSaveable { mutableStateOf("") }
    fun edit(key: String, name: String) { title = name; editing = key }
    GroupTitle("Categorias de despesa")
    Panel {
        s.cats.expense.forEachIndexed { i, c ->
            PanelRow(c, subtitle = Cume.partOfCategory(s, c).title, icon = categoryIcon(c) ?: Ico.OTHER, tone = categoryTone(c), first = i == 0, chevron = true, onClick = { edit(Cume.catKey(c), c) })
        }
    }
    if (s.goals.isNotEmpty()) {
        GroupTitle("Metas")
        Panel { s.goals.forEachIndexed { i, g -> PanelRow(g.name, subtitle = Cume.partOfGoal(s, g.id).title, icon = Ico.GOAL, tone = Tone.GOAL, first = i == 0, chevron = true, onClick = { edit(Cume.goalKey(g.id), g.name) }) } }
    }
    if (s.accounts.size > 1) {
        GroupTitle("Contas de guardar")
        Text("Se você transfere para uma corretora ou poupança, marque a conta. O que entrar nela passa a contar.", Modifier.padding(start = 4.dp, end = 4.dp, bottom = 8.dp), style = MaterialTheme.typography.bodyMedium, color = Fin.c.muted)
        Panel { s.accounts.forEachIndexed { i, a -> PanelRow(a.name, subtitle = Cume.partOfAccount(s, a.id)?.title ?: "Conta comum, não conta", icon = Ico.BANK, first = i == 0, chevron = true, onClick = { edit(Cume.accKey(a.id), a.name) }) } }
    }
    val key = editing
    if (key != null) {
        val isAccount = key == Cume.accKey(key.substringAfter(':'))
        val current: Cume.Part? = when {
            isAccount -> Cume.partOfAccount(s, key.substringAfter(':'))
            key == Cume.goalKey(key.substringAfter(':')) -> Cume.partOfGoal(s, key.substringAfter(':'))
            else -> Cume.partOfCategory(s, key.substringAfter(':'))
        }
        val options: List<Pair<Cume.Part?, String>> = (if (isAccount) listOf(null to "Conta comum, não conta") else emptyList()) + Cume.Part.entries.map { it to it.title }
        OptionSheet(title, options, current, onClose = { editing = null }, icon = { it?.icon ?: Ico.BANK }) { part ->
            save { c -> c.copy(parts = if (part == null) c.parts - key else c.parts + (key to part)) }; editing = null
        }
    }
}

/** Renda, investimento e rendimento digitados. Vazio = média dos lançamentos. */
@Composable
internal fun CumeNumbers(s: AppState) = Column {
    val nav = LocalNav.current
    val dialogs = LocalDialogs.current
    val today = LocalToday.current
    val auto = remember(s, today) { Cume.now(s.copy(cume = s.cume.copy(income = null, invest = null)), today) }
    val hide = LocalPrivacy.current
    var income by rememberSaveable { mutableStateOf(s.cume.income?.let { Money.input(it) } ?: "") }
    var invest by rememberSaveable { mutableStateOf(s.cume.invest?.let { Money.input(it) } ?: "") }
    var rate by rememberSaveable { mutableStateOf(s.cume.rate?.let { Cume.rateText(it) } ?: "") }
    var full by rememberSaveable { mutableStateOf("") }
    var infl by rememberSaveable { mutableStateOf("") }
    fun number(t: String) = t.filter { it.isDigit() || it in ",." }
    CumeHead("Ajustar números", if (auto.months > 0) "Deixe em branco para usar a média dos seus lançamentos." else "Ainda não há um mês completo de lançamentos.", "Cume") { nav.moneyPage = PAGE_CUME }
    MoneyField("Ganho por mês (R$)", income, { income = it }, placeholder = if (hide) "••••" else Money.input(auto.income))
    MoneyField("Invisto por mês (R$)", invest, { invest = it }, placeholder = if (hide) "••••" else Money.input(auto.invest))
    Field("Rende ao ano, acima da inflação (%)", rate, { rate = number(it) }, placeholder = "Ex.: 4", keyboard = KeyboardType.Decimal, maxLength = 6)
    Glass(Modifier.padding(top = 8.dp), padding = 18.dp) {
        Text("Só sei a taxa cheia", style = MaterialTheme.typography.titleMedium)
        Text("Eu desconto a inflação para você.", style = MaterialTheme.typography.bodyMedium, color = Fin.c.muted)
        Field("Taxa cheia ao ano (%)", full, { full = number(it) }, keyboard = KeyboardType.Decimal, maxLength = 6)
        Field("Inflação no ano (%)", infl, { infl = number(it) }, keyboard = KeyboardType.Decimal, maxLength = 6)
        val f = Cume.parseRate(full); val i = Cume.parseRate(infl)
        if (f != null && i != null) {
            val r = Cume.real(f, i)
            if (r > 0) BlockButton("Usar ${Cume.rateText(r)}%", Modifier.fillMaxWidth().padding(top = 8.dp)) { rate = Cume.rateText(r) }
            else Text("Esse investimento não passa da inflação. No Cume, conta como zero.", Modifier.padding(top = 8.dp), style = MaterialTheme.typography.bodyMedium, color = Fin.c.red)
        }
    }
    PrimaryButton("Salvar", Modifier.padding(top = 14.dp)) {
        val a = Money.parse(income); val b = Money.parse(invest); val r = Cume.parseRate(rate)
        when {
            income.isNotBlank() && (a == null || a <= 0) -> dialogs.notice("Confira a renda", "Digite um valor maior que zero ou deixe em branco.")
            invest.isNotBlank() && (b == null || b < 0) -> dialogs.notice("Confira o investimento", "Digite um valor ou deixe em branco.")
            rate.isNotBlank() && r == null -> dialogs.notice("Confira o rendimento", "Digite uma porcentagem de 0 a 100.")
            else -> { save { it.copy(income = a, invest = b, rate = r) }; nav.moneyPage = PAGE_CUME }
        }
    }
}

// ------------------------------------------------------------------ montanha
private const val W = 360f
// iguais em todos os temas: o sol e a barraca não dizem nada sobre o dinheiro
private val SUN = Color(0xFFFFCB62)
private val TENT = Color(0xFFEE7F45)
private const val TRAIL = "M40 187C90 179 150 185 178 171S232 151 198 141 140 129 158 115 222 105 214 91 182 79 190 67 206 53 200 40"
private fun shape(d: String): Path = PathParser().parsePathString(d).toPath()

/** A montanha com a trilha: o trecho já subido fica cheio, e a pessoa aparece na altura em que está. Cores do tema. */
@Composable
private fun Mountain(now: Cume.Now, hide: Boolean) {
    val p = Fin.c
    val far = remember { shape("M0 200V128L44 92 86 126 128 78 170 120 236 84 282 118 322 80 360 112V200Z") }
    val mount = remember { shape("M14 200C70 178 104 142 132 108L168 62 200 28 228 66 262 108C290 142 318 174 358 200Z") }
    val shade = remember { shape("M200 28 228 66 262 108C290 142 318 174 358 200H252C264 170 226 152 236 126S212 86 219 62Z") }
    val snow = remember { shape("M200 28 228 66 233 72 220 69 210 80 200 68 189 81 180 70 163 68Z") }
    val tent = remember { shape("M12 194 28 170 44 194Z") }
    val flag = remember { shape("M200 6 220 13 200 20Z") }
    val trail = remember { shape(TRAIL) }
    val rock = lerp(p.washBlue, p.accent, if (p.dark) 0.5f else 0.78f)
    val light = if (p.dark) p.text else Color.White
    val label = if (hide) "Montanha com a trilha do Cume" else "Montanha: você está em ${Cume.PHASES[now.phase].name}, fase ${now.phase + 1} de ${Cume.PHASES.size}"
    Canvas(
        Modifier.fillMaxWidth().aspectRatio(W / 200f).clip(RoundedCornerShape(28.dp)).background(p.washBlue).semantics { contentDescription = label },
    ) {
        val k = size.width / W
        withTransform({ scale(k, k, Offset.Zero) }) {
            drawCircle(SUN, 19f, Offset(304f, 46f))
            drawPath(far, lerp(p.washBlue, p.accent, 0.22f))
            drawPath(mount, rock)
            drawPath(shade, lerp(rock, if (p.dark) p.washBlue else p.text, 0.28f))
            drawPath(snow, light)
            drawPath(trail, light.copy(alpha = 0.75f), style = Stroke(2.6f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.5f, 7f))))
            val m = PathMeasure().apply { setPath(trail, false) }
            val at = m.length * if (hide) 0f else now.height
            val climbed = Path(); m.getSegment(0f, at, climbed, true)
            if (at > 0f) drawPath(climbed, light, style = Stroke(3.6f, cap = StrokeCap.Round))
            drawLine(p.text, Offset(200f, 28f), Offset(200f, 6f), 2.4f, StrokeCap.Round)
            drawPath(flag, p.red)
            drawPath(tent, TENT)
            // a pessoa: um selo claro com a figura, apoiado na trilha
            val o = m.getPosition(at) + Offset(0f, -17f)
            val ink = p.text
            drawCircle(if (p.dark) Color.Black else Color.White, 15f, o)
            drawCircle(TENT, 15f, o, style = Stroke(2.6f))
            fun line(ax: Float, ay: Float, bx: Float, by: Float, w: Float = 2.4f, c: Color = ink) = drawLine(c, o + Offset(ax, ay), o + Offset(bx, by), w, StrokeCap.Round)
            drawCircle(ink, 3.2f, o + Offset(0f, -7f))
            line(0f, -2.5f, 0f, 3f, 4.6f, TENT)
            line(-0.5f, 3.5f, -3f, 9f); line(0.5f, 3.5f, 3.4f, 9f)
            line(0f, -1f, 6f, 1.5f, 1.8f); line(6.4f, -2.5f, 7f, 9f, 1.5f)
        }
    }
}
