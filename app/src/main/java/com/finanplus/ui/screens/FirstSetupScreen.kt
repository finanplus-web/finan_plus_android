// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.finanplus.core.FirstSetup
import com.finanplus.core.Money
import com.finanplus.data.Repo
import com.finanplus.ui.components.AppIcon
import com.finanplus.ui.components.Field
import com.finanplus.ui.components.Glass
import com.finanplus.ui.components.Ico
import com.finanplus.ui.components.IconTile
import com.finanplus.ui.components.LocalDialogs
import com.finanplus.ui.components.MoneyField
import com.finanplus.ui.components.PrimaryButton
import com.finanplus.ui.components.Stepper
import com.finanplus.ui.theme.Fin
import java.time.LocalDate

/**
 * Primeira abertura (PRIMEIRO-MINUTO.md): em vez de apresentar o app e abrir o Início zerado, monta o mês em três
 * perguntas (saldo de hoje, salário, contas fixas). Embaixo, o "Previsto em 31/12" já muda a cada resposta.
 * Tudo é opcional: "Pular" abre o app vazio, como antes, e "Já tenho um backup" leva para restaurar.
 * A apresentação dos recursos continua em Ajustes › Sobre › Ver apresentação ([WelcomeScreen]).
 *
 * [onDone] com `true` = "Já tenho um backup" (o app abre em Ajustes para restaurar).
 */
@Composable
fun FirstSetupScreen(onDone: (restore: Boolean) -> Unit) {
    val p = Fin.c
    val dialogs = LocalDialogs.current
    var step by rememberSaveable { mutableIntStateOf(0) }
    // o rascunho fica só na memória da tela; nada é gravado até "Ver meu mês"
    var draft by remember { mutableStateOf(FirstSetup.Draft()) }
    val today = remember { LocalDate.now() }
    BackHandler(enabled = step > 0) { step-- }

    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Box(Modifier.fillMaxSize().imePadding(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 600.dp).fillMaxSize().padding(top = top + 8.dp, bottom = bottom + 16.dp)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (step == 0) "Finan+" else "Passo $step de 3",
                    style = if (step == 0) MaterialTheme.typography.titleLarge else MaterialTheme.typography.labelLarge,
                    fontWeight = if (step == 0) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = if (step == 0) p.text else p.muted, modifier = Modifier.weight(1f),
                )
                TextButton({ onDone(false) }) { Text("Pular", color = p.muted, fontWeight = FontWeight.Bold) }
            }
            if (step > 0) Progress(step)

            AnimatedContent(step, Modifier.weight(1f).fillMaxWidth(), label = "passo") { s ->
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 8.dp)) {
                    when (s) {
                        0 -> Intro()
                        1 -> BalanceStep(draft) { draft = it }
                        2 -> SalaryStep(draft) { draft = it }
                        else -> BillsStep(draft) { draft = it }
                    }
                }
            }

            Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (step > 0) Preview(FirstSetup.preview(Repo.state.value, draft, today), today)
                when (step) {
                    0 -> {
                        PrimaryButton("Montar meu mês") { step = 1 }
                        TextButton({ onDone(true) }, Modifier.fillMaxWidth()) { Text("Já tenho um backup", color = p.accent, fontWeight = FontWeight.Bold) }
                    }
                    3 -> PrimaryButton("Ver meu mês") {
                        val err = Repo.commit(FirstSetup.apply(Repo.state.value, draft, today))
                        if (err == null) onDone(false) else dialogs.notice(err.title, err.message)
                    }
                    else -> PrimaryButton("Continuar", Modifier.semantics { contentDescription = "Continuar, passo $step de 3" }) { step++ }
                }
            }
        }
    }
}

@Composable
private fun Progress(step: Int) {
    val p = Fin.c
    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(3) { i ->
            Box(Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(50)).background(if (i < step) p.accent else p.accent2))
        }
    }
}

@Composable
private fun Title(text: String, lead: String) {
    val p = Fin.c
    Text(text, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 8.dp).semantics { heading() })
    Text(lead, style = MaterialTheme.typography.bodyMedium, color = p.muted, modifier = Modifier.padding(top = 6.dp, bottom = 12.dp))
}

@Composable
private fun Intro() {
    val p = Fin.c
    Spacer(Modifier.height(12.dp))
    IconTile(Ico.WALLET, p.accent, p.accent2, size = 72.dp, iconSize = 36.dp)
    Spacer(Modifier.height(18.dp))
    Text("Quanto vai sobrar no fim do mês?", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, modifier = Modifier.semantics { heading() })
    Text(
        "Responda três perguntas rápidas e o Finan+ já mostra a sua previsão, antes do primeiro lançamento.",
        style = MaterialTheme.typography.bodyLarge, color = p.muted, modifier = Modifier.padding(top = 8.dp),
    )
    Glass(Modifier.padding(top = 18.dp), padding = 14.dp) {
        listOf(
            Ico.WALLET to "Quanto você tem hoje",
            Ico.TREND to "Quando cai o seu salário",
            Ico.REPEAT to "Quais contas se repetem todo mês",
        ).forEachIndexed { i, (ic, t) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                IconTile(ic, p.accent, p.accent2, size = 36.dp, iconSize = 19.dp)
                Text("${i + 1}. $t", Modifier.weight(1f).padding(start = 12.dp), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            }
        }
    }
    Text(
        "Sem cadastro e sem servidor: tudo fica neste celular. Dá pra mudar qualquer resposta depois.",
        style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(top = 14.dp),
    )
}

@Composable
private fun BalanceStep(d: FirstSetup.Draft, set: (FirstSetup.Draft) -> Unit) {
    Title("Quanto você tem hoje?", "Some o que está na sua conta agora. Se preferir, deixe em branco e comece do zero.")
    MoneyField("Saldo de hoje", d.balance, { set(d.copy(balance = it)) })
    Hint("Fica como saldo da Conta principal. Dá pra ajustar em Meu dinheiro › Contas.")
}

@Composable
private fun SalaryStep(d: FirstSetup.Draft, set: (FirstSetup.Draft) -> Unit) {
    Title("Quando cai o seu salário?", "Não tem salário fixo? Deixe o valor em branco e continue.")
    MoneyField("Salário por mês", d.salary, { set(d.copy(salary = it)) })
    Stepper("Dia em que cai", d.salaryDay, 1..31, { set(d.copy(salaryDay = it)) }, format = { "Todo dia $it" })
    Hint("Vira uma receita que se repete todo mês. Se o salário deste mês já caiu, ele já está no saldo de hoje e só entra de novo no mês que vem.")
}

@Composable
private fun BillsStep(d: FirstSetup.Draft, set: (FirstSetup.Draft) -> Unit) {
    val p = Fin.c
    Title("Quais contas se repetem todo mês?", "Marque as suas e informe o valor. As que já foram pagas neste mês só voltam no mês que vem.")
    fun update(i: Int, b: FirstSetup.Bill) = set(d.copy(bills = d.bills.toMutableList().also { it[i] = b }))
    Glass(padding = 8.dp) {
        d.bills.forEachIndexed { i, b ->
            val custom = i >= FirstSetup.SUGGESTED.size
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .clickable(role = Role.Checkbox) { update(i, b.copy(on = !b.on)) }
                    .semantics(mergeDescendants = true) { stateDescription = if (b.on) "marcada" else "desmarcada" }
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(b.on, null, colors = CheckboxDefaults.colors(checkedColor = p.accent, checkmarkColor = p.onAccent))
                Text(b.name.ifBlank { "Outra conta" }, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                if (b.on && b.value.isNotBlank()) Text("dia ${b.day}", style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(end = 10.dp))
            }
            if (b.on) Column(Modifier.padding(start = 12.dp, end = 4.dp, bottom = 8.dp)) {
                if (custom) Field("Nome da conta", b.name, { update(i, b.copy(name = it)) }, maxLength = 40)
                MoneyField("Valor de ${b.name.ifBlank { "conta" }}", b.value, { update(i, b.copy(value = it)) })
                Stepper("Vence", b.day, 1..31, { update(i, b.copy(day = it)) }, format = { "Todo dia $it" })
            }
        }
        if (d.bills.size < FirstSetup.SUGGESTED.size + 5) Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                .clickable(role = Role.Button) { set(d.copy(bills = d.bills + FirstSetup.Bill("", "Outros", on = true))) }
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIcon(Ico.ADD, p.accent, size = 20.dp)
            Spacer(Modifier.width(10.dp))
            Text("Outra conta", color = p.accent, fontWeight = FontWeight.Bold)
        }
    }
    Hint("Cada conta vira uma despesa que se repete. Você pode editar ou pausar em Meu dinheiro › Recorrências.")
}

@Composable
private fun Hint(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = Fin.c.muted, modifier = Modifier.padding(top = 10.dp, bottom = 8.dp))
}

/** "Previsto em 31/12": o mesmo número do Início, recalculado a cada resposta. */
@Composable
private fun Preview(value: Long?, today: LocalDate) {
    val p = Fin.c
    val end = today.withDayOfMonth(today.lengthOfMonth())
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(p.accent2).padding(horizontal = 18.dp, vertical = 14.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("Previsto em %02d/%02d".format(end.dayOfMonth, end.monthValue), style = MaterialTheme.typography.labelLarge, color = p.muted)
            Text(
                if (value == null) "Revise os valores" else Money.format(value),
                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold,
                color = if (value != null && value < 0) p.red else p.text,
            )
        }
        AppIcon(Ico.FORECAST, p.accent, size = 26.dp)
    }
}
