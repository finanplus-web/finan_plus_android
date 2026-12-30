// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finanplus.core.AppState
import com.finanplus.core.Cents
import com.finanplus.core.Finance
import com.finanplus.core.Money
import com.finanplus.core.Simulation
import com.finanplus.core.Simulator
import com.finanplus.ui.LocalNav
import com.finanplus.ui.Sheet
import com.finanplus.ui.components.AppIcon
import com.finanplus.ui.components.Field
import com.finanplus.ui.components.Ico
import com.finanplus.ui.components.LocalPrivacy
import com.finanplus.ui.components.MoneyField
import com.finanplus.ui.components.MoneyText
import com.finanplus.ui.components.PrimaryButton
import com.finanplus.ui.components.sensitive
import com.finanplus.ui.theme.Fin
import com.finanplus.ui.theme.Ground
import com.finanplus.ui.components.Giant
import com.finanplus.ui.components.GiantWord
import com.finanplus.ui.components.InsetStat
import com.finanplus.ui.components.TilePair
import com.finanplus.ui.components.color
import com.finanplus.ui.components.wash

/*
 * Simulador "E se…?" (Relatórios › E se…?). Só faz contas: nada aqui muda o seu dinheiro.
 * Saídas: "Criar meta com isso", que abre o formulário de meta já preenchido (e ainda pede para salvar), e
 * "Salvar para rever depois", que guarda só a simulação, sem mexer em saldo, metas ou lançamentos. As contas ficam em core/Simulator.kt; regras e exemplos em SIMULADOR.md.
 */

private enum class Scen(val key: String, val title: String, val sub: String, val icon: Ico) {
    SAVE("save", "E se eu economizar…", "Ex.: R$ 200 por mês, por 12 meses", Ico.INVEST),
    BUY("buy", "Quanto tempo para comprar…", "Ex.: um computador de R$ 4.500", Ico.SHOPPING),
    INCOME("income", "E se minha renda mudar…", "Ex.: diminuir 15% a partir do mês que vem", Ico.WORK),
    DEBT("debt", "E se eu antecipar uma dívida…", "Parcelas que faltam, valor para quitar e quanto sobra", Ico.BANK),
}

/** A cor do fundo do simulador acompanha a pergunta aberta (a página fica dentro de Meu dinheiro). */
internal object SimulatorShown { val ground = mutableStateOf(Ground.CARD) }

private fun scenarioGround(key: String?): Ground = when (key) {
    Scen.SAVE.key, Scen.DEBT.key -> Ground.GREEN
    Scen.INCOME.key -> Ground.RED
    else -> Ground.CARD
}

internal fun simulatorGround(sheet: Sheet.Simulator): Ground = scenarioGround(sheet.scenario)

@Composable
fun SimulatorSheet(s: AppState, sheet: Sheet.Simulator, close: () -> Unit, onExit: (() -> Unit)? = null) {
    val p = Fin.c
    val hide = LocalPrivacy.current
    val nav = LocalNav.current
    val today = com.finanplus.ui.components.LocalToday.current
    val auto = remember(s, today) { Simulator.base(s, today) }
    var scen by rememberSaveable { mutableStateOf(sheet.scenario) }
    // ajuste manual da base (quem tem pouco histórico ou quer testar outros números)
    var incTxt by rememberSaveable { mutableStateOf("") }
    var expTxt by rememberSaveable { mutableStateOf("") }
    val base = Simulator.Base(Money.parse(incTxt) ?: auto.income, Money.parse(expTxt) ?: auto.expense, auto.months)
    val m: (Cents) -> String = { if (hide) "R$ ••••" else Money.format(it) }
    val current = Scen.entries.firstOrNull { it.key == scen }
    var saved by rememberSaveable { mutableStateOf(false) }
    // simulação salva aberta para rever (vazio = nova)
    var simId by rememberSaveable { mutableStateOf("") }
    val sim = s.sims.firstOrNull { it.id == simId }
    androidx.compose.runtime.SideEffect { SimulatorShown.ground.value = if (saved) Ground.GREEN else scenarioGround(scen) }
    // aberto direto em uma pergunta (por Metas), voltar sai; aberto pela lista, volta para ela
    val direct = onExit != null && sheet.scenario != null
    val back: (() -> Unit)? = when {
        saved -> ({ saved = false })
        current != null && !direct -> ({ scen = null; simId = "" })
        else -> onExit
    }
    androidx.activity.compose.BackHandler(enabled = back != null && (saved || current != null || onExit != null)) { back?.invoke() }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { if (back != null) com.finanplus.ui.components.BackLink(if (saved || !direct && current != null) "E se…?" else if (direct) "Metas" else "Meu dinheiro", onClick = back) }
    }
    Text(
        if (saved) "Simulações salvas" else current?.title?.removeSuffix("…")?.let { if (current == Scen.BUY) "Quanto tempo para comprar?" else "$it…?" } ?: "E se…?",
        style = MaterialTheme.typography.headlineSmall.copy(fontSize = 27.sp, lineHeight = 33.sp), modifier = Modifier.padding(start = 4.dp, bottom = 2.dp).semantics { heading() },
    )
    if (saved) {
        SavedList(s, base, m, onOpen = { x -> simId = x.id; scen = if (x.buy) "buy" else "save"; saved = false }) { x ->
            close(); nav.open(Sheet.GoalEdit(name = ownName(x), target = x.target, monthly = x.per, start = x.start))
        }
        return
    }
    if (current == null) Text("Teste decisões antes de tomá-las.", color = p.muted, modifier = Modifier.padding(start = 4.dp))
    if (current != Scen.SAVE) SafeBadge()
    val onSaved = { id: String -> simId = id; saved = true }

    when (current) {
        null -> {
            BaseCard(base, auto, m, hide)
            BaseAdjust(auto, incTxt, { incTxt = it }, expTxt, { expTxt = it })
            Text("Escolha uma pergunta", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 14.dp, bottom = 4.dp).semantics { heading() })
            Scen.entries.chunked(2).forEach { pair ->
                val tile: @Composable (Scen, Modifier) -> Unit = { sc, md ->
                    val tone = when (sc) { Scen.SAVE -> com.finanplus.ui.components.Tone.POSITIVE; Scen.BUY -> com.finanplus.ui.components.Tone.PRIMARY; Scen.INCOME -> com.finanplus.ui.components.Tone.GOAL; Scen.DEBT -> com.finanplus.ui.components.Tone.NEGATIVE }
                    com.finanplus.ui.components.Glass(md, padding = 14.dp, onClick = { scen = sc.key }, wash = tone.wash()) {
                        com.finanplus.ui.components.IconTile(sc.icon, tone.color(), Fin.c.inset, size = 44.dp)
                        Text(sc.title, Modifier.padding(top = 14.dp), style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp))
                        Text(sc.sub, Modifier.padding(top = 2.dp), style = MaterialTheme.typography.bodySmall, color = Fin.c.muted)
                    }
                }
                Box(Modifier.padding(bottom = 10.dp)) { TilePair({ md -> tile(pair[0], md) }, { md -> tile(pair[1], md) }) }
            }
            if (s.sims.isNotEmpty()) com.finanplus.ui.components.Panel {
                com.finanplus.ui.components.PanelRow("Simulações salvas", subtitle = plural(s.sims.size, "simulação", "simulações"), icon = Ico.ARCHIVE, tone = com.finanplus.ui.components.Tone.NEUTRAL, first = true, chevron = true, onClick = { saved = true })
            }
        }
        Scen.SAVE -> androidx.compose.runtime.key(simId) { SaveScenario(s, base, sim, m, today, close, onSaved) }
        Scen.BUY -> androidx.compose.runtime.key(simId) { BuyScenario(base, sim, m, today, close, onSaved) }
        Scen.INCOME -> IncomeScenario(s, base, m)
        Scen.DEBT -> DebtScenario(s, m, today)
    }
}

@Composable
private fun SafeBadge() {
    val p = Fin.c
    Row(
        // selo em tom neutro (não é um "sucesso", só informa)
        Modifier.padding(top = 8.dp).clip(RoundedCornerShape(99.dp)).background(p.inset).padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(Ico.SHIELD, p.muted, size = 15.dp)
        Spacer(Modifier.width(6.dp))
        Text("Simulação: seus dados não mudam", color = p.text, style = MaterialTheme.typography.labelLarge)
    }
}

/** Bloco da simulação. A resposta fica fora dele, solta no fundo ([Result]). */
@Composable
private fun Box2(padding: androidx.compose.ui.unit.Dp = 18.dp, content: @Composable () -> Unit) =
    com.finanplus.ui.components.Glass(Modifier.padding(top = 10.dp), padding = padding) { content() }

/** O que falta preencher para haver resultado, no lugar do número. */
@Composable
private fun Missing(text: String) = Giant("Resultado") { GiantWord(text) }

@Composable
private fun BaseCard(base: Simulator.Base, auto: Simulator.Base, m: (Cents) -> String, hide: Boolean) {
    val p = Fin.c
    Giant(
        if (base.left < 0) "Falta por mês" else "Sobra por mês", kotlin.math.abs(base.left), color = if (base.left < 0) p.red else p.text,
        support = if (auto.months > 0) (if (auto.months == 1) "Sua base: média do último mês" else "Sua base: média dos últimos ${auto.months} meses") else "Sua base",
    )
    TilePair(
        { md -> InsetStat(Ico.UP, p.green, "Entra", base.income, md) },
        { md -> InsetStat(Ico.DOWN, p.red, "Sai", base.expense, md) },
    )
    if (auto.months == 0 && base.income == 0L && base.expense == 0L)
        Text("Ainda não há meses completos com valores realizados. Informe abaixo quanto entra e sai num mês típico.", style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(top = 8.dp, start = 4.dp))
    if (auto.months in 1..2) Text("Pouco histórico: a média usa só ${auto.months} ${if (auto.months == 1) "mês" else "meses"}. Os resultados são aproximados.",
        style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(top = 8.dp, start = 4.dp))
}

@Composable
private fun BaseAdjust(auto: Simulator.Base, inc: String, onInc: (String) -> Unit, exp: String, onExp: (String) -> Unit) {
    val p = Fin.c
    var open by rememberSaveable { mutableStateOf(auto.months == 0) }
    Text(if (open) "Ocultar ajuste da base" else "Ajustar a base", color = p.accent, fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 4.dp).clip(RoundedCornerShape(10.dp)).clickable(role = Role.Button) { open = !open }.padding(vertical = 8.dp, horizontal = 2.dp))
    if (open) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MoneyField("Entra por mês", inc, onInc, Modifier.weight(1f), placeholder = Money.input(auto.income))
            MoneyField("Sai por mês", exp, onExp, Modifier.weight(1f), placeholder = Money.input(auto.expense))
        }
        Text("Vazio = usa a média. Vale só para esta simulação.", style = MaterialTheme.typography.labelSmall, color = p.muted)
    }
}

/** Número grande do resultado e a frase que o explica. */
@Composable
private fun Result(label: String, big: String, sentence: String? = null, color: Color = Fin.c.text) =
    Giant(label, support = sentence) { GiantWord(big, color) }

@Composable
private fun Line(label: String, value: String, color: Color = Color.Unspecified) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = color)
    }
}

@Composable
private fun Why(text: String) = Text(text, style = MaterialTheme.typography.labelSmall, color = Fin.c.muted, modifier = Modifier.padding(top = 10.dp, start = 6.dp, end = 6.dp))

private fun plural(n: Int, one: String, many: String) = if (n == 1) "1 $one" else "$n $many"

// ------------------------------------------------------------------ economizar
/** Valor no campo com o ponto do milhar: "18.848,80". */
private fun typed(c: Cents) = Money.format(c).filter { it.isDigit() || it in ".," }

/** Nome dado pela pessoa; vazio quando é o automático ("Guardar R$ … por mês"), que não serve de nome para uma meta. */
private fun ownName(x: Simulation) = if (x.name == com.finanplus.core.Ops.simulationName(x.per, x.buy)) "" else x.name

/** Linha com um número para digitar ou ajustar no − e no +. */
@Composable
private fun StepRow(label: String, text: String, onText: (String) -> Unit, unit: String?, decimal: Boolean, first: Boolean = false, onLess: () -> Unit, onMore: () -> Unit) {
    val p = Fin.c
    if (!first) com.finanplus.ui.components.RowRule()
    Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 8.dp, top = 5.dp, bottom = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = p.muted)
            Row(verticalAlignment = Alignment.CenterVertically) {
                val style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = p.text)
                if (decimal) Text("R$ ", style = style)
                androidx.compose.foundation.text.BasicTextField(
                    text, { v -> onText(v.filter { it.isDigit() || decimal && it in ".," }.take(if (decimal) 15 else 3)) },
                    (if (decimal) Modifier.weight(1f) else Modifier.width(androidx.compose.foundation.layout.IntrinsicSize.Min)).heightIn(min = 30.dp).semantics { contentDescription = label },
                    textStyle = style, singleLine = true, cursorBrush = androidx.compose.ui.graphics.SolidColor(p.accent),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number),
                    decorationBox = { inner -> Box(contentAlignment = Alignment.CenterStart) { inner() } },
                )
                if (unit != null) Text(" $unit", style = style)
            }
        }
        StepIcon(Ico.REMOVE, "Diminuir: $label", onLess)
        StepIcon(Ico.ADD, "Aumentar: $label", onMore)
    }
}

@Composable
private fun StepIcon(icon: Ico, description: String, onClick: () -> Unit) = Box(
    Modifier.size(48.dp).clip(androidx.compose.foundation.shape.CircleShape).clickable(role = Role.Button, onClick = onClick).semantics { contentDescription = description },
    contentAlignment = Alignment.Center,
) { AppIcon(icon, Fin.c.accent, size = 22.dp) }

@Composable
private fun SaveScenario(s: AppState, base: Simulator.Base, sim: Simulation?, m: (Cents) -> String, today: java.time.LocalDate, close: () -> Unit, onSaved: (String) -> Unit) {
    val p = Fin.c
    val nav = LocalNav.current
    val dialogs = com.finanplus.ui.components.LocalDialogs.current
    var name by rememberSaveable { mutableStateOf(sim?.let { ownName(it) } ?: "") }
    var start by rememberSaveable { mutableStateOf(typed(sim?.start ?: 0L)) }
    var per by rememberSaveable { mutableStateOf(typed(sim?.per ?: 20000L)) }
    var months by rememberSaveable { mutableStateOf((sim?.months ?: 12).toString()) }
    val st = (Money.parse(start) ?: 0L).coerceAtLeast(0L)
    val v = (Money.parse(per) ?: 0L).coerceAtLeast(0L)
    val n = (months.toIntOrNull() ?: 0).coerceIn(0, 600)
    val total = st + v * n
    val balance = remember(s) { Finance.currentBalance(Finance.homeView(s)) }
    val free = remember(s, today) { com.finanplus.core.GoalMonths.freeTotal(s, today) }

    if (v <= 0 || n <= 0) Missing("Informe quanto guardar")
    else {
        Result("Em ${plural(n, "mês", "meses")} você teria", m(total))
        FitText(base, v, m)
    }
    Field("Para quê? (opcional)", name, { name = it }, Modifier.padding(top = 6.dp), placeholder = "Ex.: Computador", maxLength = 40)
    Box2(padding = 0.dp) {
        fun money(x: Cents) = typed(x.coerceIn(0L, Money.MAX_ABS))
        StepRow("Começar com", start, { start = it }, null, true, first = true, { start = money(st - 10000) }) { start = money(st + 10000) }
        StepRow("Guardar por mês", per, { per = it }, null, true, onLess = { per = money(maxOf(v - 5000, minOf(v, 5000L))) }) { per = money(v + 5000) }
        StepRow("Por quanto tempo", months, { months = it }, if (n == 1) "mês" else "meses", false, onLess = { months = maxOf(1, n - 1).toString() }) { months = minOf(600, n + 1).toString() }
    }
    // o saldo de hoje sem o que ainda vai sair neste mês: dá para usar sem faltar para as contas
    val on = free > 0 && st == free
    val shape = RoundedCornerShape(28.dp)
    if (free > 0) Row(
        Modifier.fillMaxWidth().padding(top = 10.dp).clip(shape).background(if (on) p.washBlue else p.surface).then(if (on) Modifier.border(2.dp, p.accent, shape) else Modifier)
            .clickable(role = Role.Button) { start = typed(if (on) 0L else free) }.semantics { selected = on }.padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text("Usar o que está livre", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(if (balance > free) "Saldo de ${m(balance)} menos ${m(balance - free)} de contas a pagar" else "Seu saldo de hoje, sem contas a pagar neste mês", style = MaterialTheme.typography.bodyMedium, color = p.muted)
        }
        MoneyText(free, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold))
    } else Text("As contas deste mês usam todo o saldo de hoje.", Modifier.padding(start = 6.dp, top = 8.dp), style = MaterialTheme.typography.bodyMedium, color = p.muted)
    Text("É só uma simulação: seu dinheiro continua onde está. Não considera rendimento.", Modifier.padding(horizontal = 6.dp, vertical = 10.dp), style = MaterialTheme.typography.bodyMedium, color = p.muted)
    if (v > 0 && n > 0) {
        PrimaryButton("Criar meta com isso") { close(); nav.open(Sheet.GoalEdit(name = name.trim(), target = total, monthly = v, start = st)) }
        SaveSim(sim, dialogs, onSaved) { id -> com.finanplus.core.Ops.saveSimulation(com.finanplus.data.Repo.state.value, id, name, st, v, n, total, false, today) }
    }
}

/** Diz se o valor cabe no que sobra em um mês típico. */
@Composable
private fun FitText(base: Simulator.Base, per: Cents, m: (Cents) -> String) {
    val p = Fin.c
    val none = base.income == 0L && base.expense == 0L
    val ok = per <= base.left
    Text(
        when { none -> "Ainda não há um mês completo para dizer se cabe."; ok -> "Cabe no seu mês: ainda sobram ${m(base.left - per)}."; else -> "Não cabe no seu mês: faltam ${m(per - base.left)}." },
        Modifier.padding(start = 4.dp, end = 4.dp, bottom = 6.dp), style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp), fontWeight = if (none || ok) FontWeight.Normal else FontWeight.SemiBold, color = if (none) p.muted else if (ok) p.text else p.warning,
    )
}

/** "Salvar para rever depois": cria a simulação salva ou atualiza a que está aberta. */
@Composable
private fun SaveSim(sim: Simulation?, dialogs: com.finanplus.ui.components.Dialogs, onSaved: (String) -> Unit, build: (String?) -> com.finanplus.core.Outcome) {
    com.finanplus.ui.components.BlockButton(if (sim == null) "Salvar para rever depois" else "Salvar mudanças", Modifier.fillMaxWidth().padding(top = 8.dp), quiet = true) {
        val err = com.finanplus.data.Repo.commit(build(sim?.id))
        if (err != null) dialogs.notice(err.title, err.message) else onSaved("")
    }
}

/** Simulações salvas: cada uma diz se ainda cabe no mês de hoje. */
@Composable
private fun SavedList(s: AppState, base: Simulator.Base, m: (Cents) -> String, onOpen: (Simulation) -> Unit, onGoal: (Simulation) -> Unit) {
    val p = Fin.c
    val dialogs = com.finanplus.ui.components.LocalDialogs.current
    Text("O app confere se cada plano ainda cabe no seu mês.", Modifier.padding(start = 4.dp), style = MaterialTheme.typography.bodyMedium, color = p.muted)
    s.sims.forEach { x ->
        val f = Simulator.fit(base, x)
        val none = base.income == 0L && base.expense == 0L
        Box2 {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(x.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    Text("${x.created.dayOfMonth} de ${com.finanplus.core.MonthCalendar.monthName(java.time.YearMonth.from(x.created))} de ${x.created.year}", style = MaterialTheme.typography.bodySmall, color = p.muted)
                }
                Box(
                    Modifier.size(48.dp).clip(androidx.compose.foundation.shape.CircleShape).clickable(role = Role.Button) {
                        dialogs.confirm("Excluir esta simulação?", "${x.name}: some da lista e não dá para desfazer. Seu saldo, suas metas e seus lançamentos continuam iguais.", ok = "Excluir", danger = true) {
                            com.finanplus.data.Repo.replace(com.finanplus.core.Ops.deleteSimulation(com.finanplus.data.Repo.state.value, x.id))
                        }
                    }.semantics { contentDescription = "Excluir a simulação ${x.name}" },
                    contentAlignment = Alignment.Center,
                ) { AppIcon(Ico.TRASH, p.muted, size = 20.dp) }
            }
            Text(m(x.target), style = com.finanplus.ui.theme.BigMoney)
            Text("${m(x.per)} por mês, por ${plural(x.months, "mês", "meses")}" + if (x.start > 0) ", começando com ${m(x.start)}" else "", style = MaterialTheme.typography.bodyMedium, color = p.muted)
            val ok = f.ok || none
            Text(
                when {
                    none -> "Ainda não há um mês completo para dizer se cabe."
                    f.ok -> "Cabe no seu mês. Hoje sobram ${m(f.spare)} por mês."
                    f.alt > 0 -> "Não cabe no seu mês de hoje: faltam ${m(f.missing)}. Com ${m(f.alt)} por mês, leva ${plural(f.altMonths, "mês", "meses")}."
                    else -> "Não cabe no seu mês de hoje: faltam ${m(f.missing)}."
                },
                Modifier.fillMaxWidth().padding(vertical = 10.dp).clip(RoundedCornerShape(18.dp)).background(if (none) p.washGray else if (ok) p.washGreen else p.warningContainer).padding(horizontal = 14.dp, vertical = 10.dp),
                style = MaterialTheme.typography.bodyMedium, color = if (none) p.text else if (ok) p.green else p.warning,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                com.finanplus.ui.components.BlockButton("Rever", Modifier.weight(1f), quiet = true) { onOpen(x) }
                com.finanplus.ui.components.BlockButton("Criar meta", Modifier.weight(1f)) { onGoal(x) }
            }
        }
    }
    if (s.sims.isEmpty()) Box2 { Text("Nenhuma simulação salva.", color = p.muted) }
}

// ------------------------------------------------------------------ comprar
@Composable
private fun BuyScenario(base: Simulator.Base, sim: Simulation?, m: (Cents) -> String, today: java.time.LocalDate, close: () -> Unit, onSaved: (String) -> Unit) {
    val dialogs = com.finanplus.ui.components.LocalDialogs.current
    val p = Fin.c
    val nav = LocalNav.current
    val hide = LocalPrivacy.current
    var what by rememberSaveable { mutableStateOf(sim?.name ?: "") }
    var price by rememberSaveable { mutableStateOf(sim?.let { Money.input(it.target) } ?: "") }
    var have by rememberSaveable { mutableStateOf(sim?.start?.takeIf { it > 0 }?.let { Money.input(it) } ?: "") }
    var per by rememberSaveable { mutableStateOf(sim?.let { Money.input(it.per) } ?: "") }
    val pr = Money.parse(price)?.takeIf { it > 0 }
    val hv = Money.parse(have)?.coerceAtLeast(0) ?: 0
    val pm = Money.parse(per) ?: 0
    val r = if (pr == null) null else Simulator.buy(pr, hv, pm, today)
    when {
        pr == null -> Missing("Informe o preço")
        r == null -> Missing("Informe quanto guardar")
        r.months == 0 -> Result("Resultado", "Já dá", "Você já tem o valor.")
        else -> Result("Tempo para juntar", plural(r.months, "mês", "meses"), "Você teria o valor em ${Simulator.monthYear(r.doneYm)}.")
    }
    Field("O que", what, { what = it }, Modifier.padding(top = 10.dp), placeholder = "Ex.: Computador", maxLength = 40)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MoneyField("Preço (R$)", price, { price = it }, Modifier.weight(1f))
        MoneyField("Já tenho (R$)", have, { have = it }, Modifier.weight(1f), placeholder = "0,00")
    }
    MoneyField("Guardar por mês (R$)", per, { per = it })
    if (pm > 0 && base.left > 0 && !hide) Text("${Math.round(pm * 100.0 / base.left)}% do que sobra por mês (${Money.format(base.left)})", style = MaterialTheme.typography.labelSmall, color = p.muted)
    if (pr != null && r != null && r.months > 0) Box2 {
        // acúmulo mês a mês (até 36 barras); a última, quando o valor fica completo, em verde
        val bars = minOf(r.months, 36)
        Canvas(Modifier.fillMaxWidth().height(80.dp).padding(top = 8.dp).sensitive(hide).semantics { contentDescription = "Gráfico do valor juntado mês a mês" }) {
            val slot = size.width / bars; val w = slot * 0.7f
            for (i in 0 until bars) {
                val frac = (i + 1f) / bars
                val h = size.height * (0.12f + 0.88f * frac)
                drawRoundRect(if (i == bars - 1) p.green else p.accent.copy(alpha = 0.45f), Offset(i * slot, size.height - h), Size(w, h), CornerRadius(6f, 6f))
            }
        }
        listOf(pm * 2, pm / 2).filter { it > 0 }.forEach { alt ->
            Simulator.buy(pr, hv, alt, today)?.let { a -> Line("Guardando ${m(alt)}/mês", "${plural(a.months, "mês", "meses")} · ${Simulator.monthYear(a.doneYm)}") }
        }
        Why("Conta: falta ${m(r.missing)} ÷ ${m(pm)} por mês = ${plural(r.months, "mês", "meses")} (arredondado para cima), começando no mês que vem. Não considera rendimento nem mudança de preço.")
    }
    if (pr != null && pm > 0) {
        PrimaryButton("Criar meta com isso", Modifier.padding(top = 12.dp)) { close(); nav.open(Sheet.GoalEdit(name = what.trim().ifEmpty { "Compra" }, target = pr, monthly = pm, start = hv.takeIf { it < pr } ?: 0L)) }
        val months = Simulator.buy(pr, hv, pm, today)?.months ?: 0
        if (months in 1..600) SaveSim(sim, dialogs, onSaved) { id -> com.finanplus.core.Ops.saveSimulation(com.finanplus.data.Repo.state.value, id, what, hv, pm, months, pr, true, today) }
    }
}

// ------------------------------------------------------------------ renda
@Composable
private fun IncomeScenario(s: AppState, base: Simulator.Base, m: (Cents) -> String) {
    val p = Fin.c
    var pct by rememberSaveable { mutableStateOf("-15") }
    val v = pct.replace(',', '.').toDoubleOrNull()?.takeIf { it > -100.0 && it <= 1000.0 }
    val r = if (v == null || base.income == 0L) null else Simulator.income(base, v, Simulator.goalsMonthly(s))
    when {
        v == null -> Missing("Informe a mudança")
        r == null -> Giant("Resultado", support = "Ajuste a base em \"E se…?\".") { GiantWord("Sem renda na base") }
        else -> Result(if (r.newLeft >= 0) "Passaria a sobrar por mês" else "Faltariam por mês", m(kotlin.math.abs(r.newLeft)), color = if (r.newLeft < 0) p.red else p.text)
    }
    Field("Mudança na renda (%)", pct, { pct = it.filter { c -> c.isDigit() || c in "-,." } }, Modifier.padding(top = 6.dp), placeholder = "Ex.: -15 ou 10", keyboard = KeyboardType.Number, maxLength = 6)
    if (r != null && v != null) {
        Box2 {
            Line("Renda por mês hoje", m(base.income))
            Line("Renda por mês depois", m(r.newIncome))
            Line("Diferença por mês", (if (r.diff >= 0) "+ " else "− ") + m(kotlin.math.abs(r.diff)), if (r.diff < 0) p.red else p.green)
            Line("Em 12 meses", (if (r.yearDiff >= 0) "+ " else "− ") + m(kotlin.math.abs(r.yearDiff)), if (r.yearDiff < 0) p.red else p.green)
        }
        if (r.goalsMonthly > 0) Text(
            if (r.newLeft >= r.goalsMonthly) "Suas metas pedem ${m(r.goalsMonthly)} por mês: ainda cabe no que sobra."
            else "Suas metas pedem ${m(r.goalsMonthly)} por mês: não cabe no que sobraria. Os prazos das metas atrasariam.",
            style = MaterialTheme.typography.bodyMedium, color = if (r.newLeft >= r.goalsMonthly) p.muted else p.red, modifier = Modifier.padding(top = 10.dp, start = 6.dp, end = 6.dp),
        )
        Why("Conta: renda da base × (1 ${if (v >= 0) "+" else "−"} ${kotlin.math.abs(v)}%), com as despesas da base iguais. Começa a valer no mês que vem.")
    }
}

// ------------------------------------------------------------------ dívida
@Composable
private fun DebtScenario(s: AppState, m: (Cents) -> String, today: java.time.LocalDate) {
    val p = Fin.c
    val debts = remember(s, today) { Simulator.debts(s, today) }
    if (debts.isEmpty()) {
        Box2 { Text("Nenhuma compra parcelada com parcelas a pagar. As parcelas aparecem aqui quando um lançamento é feito com \"Parcelas\" maior que 1.", color = p.muted) }
        return
    }
    var sel by rememberSaveable { mutableStateOf(debts[0].groupId) }
    val d = debts.firstOrNull { it.groupId == sel } ?: debts[0]
    var payTxt by rememberSaveable(d.groupId) { mutableStateOf(Money.input(d.left)) }
    val pay = Money.parse(payTxt)?.takeIf { it > 0 }
    val r = if (pay == null) null else Simulator.payoff(d, pay, Finance.currentBalance(s))
    when {
        r == null -> Missing("Informe o valor")
        r.saved > 0 -> Result("Você economizaria", m(r.saved), "a menos do que pagar as ${plural(r.months, "parcela", "parcelas")}.", p.green)
        else -> Result("Resultado", "Sem desconto", "Pagar hoje o mesmo valor só adianta a saída do dinheiro.")
    }
    Text("Qual parcelamento", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
    debts.forEach { x ->
        val on = x.groupId == d.groupId
        Row(
            Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(24.dp)).background(if (on) p.washBlue else p.surface)
                .clickable(role = Role.RadioButton) { sel = x.groupId }.semantics { selected = on }.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(x.name, fontWeight = FontWeight.Bold)
                Text("${plural(x.remaining, "parcela restante", "parcelas restantes")} de ${m(x.parcel)}${if (x.card) " · cartão" else ""}", style = MaterialTheme.typography.bodySmall, color = p.muted)
            }
            MoneyText(x.left, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
        }
    }
    MoneyField("Valor para quitar hoje (R$)", payTxt, { payTxt = it }, Modifier.padding(top = 8.dp))
    Text("Use o valor que o credor ou o banco oferecer para quitar.", style = MaterialTheme.typography.labelSmall, color = p.muted)
    if (r != null) {
        Box2 {
        Line("Pagaria hoje", m(r.payNow))
        Line("Deixaria de pagar", "${plural(r.months, "parcela", "parcelas")} de ${m(d.parcel)}")
        Line("A partir do mês que vem, sobra a mais", "+ ${m(r.freedPerMonth)} por mês", p.green)
        Line("Saldo das contas depois de pagar", m(r.balanceAfter), if (r.balanceAfter < 0) p.red else Color.Unspecified)
        if (r.balanceAfter < 0) Text("O saldo atual não cobre esse pagamento.", color = p.red, style = MaterialTheme.typography.bodySmall)
        }
        Why("O Finan+ não conhece os juros do parcelamento: a economia é só a diferença entre o que falta (${m(d.left)}) e o valor para quitar. " +
            if (d.card) "No cartão, a antecipação é feita com o banco do cartão." else "Confirme o valor com o credor.")
    }
}
