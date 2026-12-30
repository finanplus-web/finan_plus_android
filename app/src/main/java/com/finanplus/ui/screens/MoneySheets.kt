// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.finanplus.R
import com.finanplus.core.AppState
import com.finanplus.core.Finance
import com.finanplus.core.Money
import com.finanplus.core.MoneyView
import com.finanplus.core.ym
import com.finanplus.ui.LocalNav
import com.finanplus.ui.Sheet
import com.finanplus.ui.components.BR
import com.finanplus.ui.components.Bar
import com.finanplus.ui.components.Glass
import com.finanplus.ui.components.Ico
import com.finanplus.ui.components.LocalPrivacy
import com.finanplus.ui.components.LocalToday
import com.finanplus.ui.components.MoneyText
import com.finanplus.ui.components.Pill
import com.finanplus.ui.components.PrimaryButton
import com.finanplus.ui.components.br
import com.finanplus.ui.components.sensitive
import com.finanplus.ui.theme.Fin

/** Detalhe do cartão: fatura aberta com "Pagar fatura", compras desta fatura, histórico e "Editar cartão". */
@Composable
internal fun CardDetailSheet(s: AppState, id: String, close: () -> Unit) {
    val nav = LocalNav.current
    val p = Fin.c
    val today = LocalToday.current
    val card = s.card(id) ?: run { Header("Cartão", "Este cartão não existe mais."); PrimaryButton("Fechar", onClick = close); return }
    val r = MoneyView.cardRow(s, card, today)
    val status = Finance.cardStatus(s, card, today)
    Header(card.name, stringResource(R.string.money_card_cycle, card.close, card.due))

    if (r.invoice != null) com.finanplus.ui.components.Giant(
        stringResource(R.string.money_card_due, MoneyView.dm(r.invoice.due)), r.open, support = MoneyView.dueSuffix(r.daysToDue)?.trim(' ', '·', '(', ')'),
        supportColor = if ((r.daysToDue ?: 99) <= 3) p.red else p.muted,
    ) else com.finanplus.ui.components.Giant(stringResource(R.string.money_card_no_invoice), r.open)
    Column(Modifier.padding(horizontal = 4.dp)) {
        Bar(r.pct / 100f, if (r.band == MoneyView.Band.NORMAL) p.card else p.warning, Modifier.padding(top = 6.dp, bottom = 8.dp).sensitive(LocalPrivacy.current), height = 14.dp)
        Text(
            if (LocalPrivacy.current) stringResource(R.string.money_card_limit_hidden) else stringResource(R.string.money_card_limit_line, r.pct, Money.format(r.available)),
            style = MaterialTheme.typography.bodyMedium, color = p.muted,
        )
    }
    if (r.invoice != null) com.finanplus.ui.components.BlockButton(stringResource(R.string.money_card_pay), Modifier.fillMaxWidth().padding(top = 14.dp)) { nav.open(Sheet.PayInvoice(card.id)) }

    // compras da fatura mostrada (começa na aberta; sem fatura aberta, na mais recente). As setas trocam de fatura e
    // tocar numa compra mostra "mover para a anterior / a seguinte" (FATURA-DA-COMPRA.md).
    val startYm = (r.invoice ?: status.invoices.lastOrNull())?.ym ?: Finance.invoiceYm(card, today)
    var shownKey by androidx.compose.runtime.saveable.rememberSaveable(card.id) { androidx.compose.runtime.mutableStateOf(startYm.toString()) }
    val shownYm = java.time.YearMonth.parse(shownKey)
    var openId by androidx.compose.runtime.saveable.rememberSaveable(card.id) { androidx.compose.runtime.mutableStateOf("") }
    var moved by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<Pair<String, AppState>?>(null) }
    val dialogs = com.finanplus.ui.components.LocalDialogs.current
    Text(stringResource(R.string.card_detail_purchases), Modifier.padding(start = 6.dp, top = 16.dp, bottom = 2.dp).semantics { heading() }, style = MaterialTheme.typography.titleMedium)
    Glass(Modifier.fillMaxWidth().padding(top = 6.dp), radius = com.finanplus.ui.theme.FinRadius.card, padding = 4.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundIconButton(Ico.PREV, "Fatura anterior") { shownKey = shownYm.minusMonths(1).toString(); openId = "" }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Fatura de ${shownYm.short()}", fontWeight = FontWeight.Bold)
                Text("fecha ${Finance.invoiceClose(card, shownYm).br()} · vence ${Finance.invoiceDue(card, shownYm).br()}", style = MaterialTheme.typography.bodySmall, color = p.muted)
            }
            RoundIconButton(Ico.NEXT, "Próxima fatura") { shownKey = shownYm.plusMonths(1).toString(); openId = "" }
        }
    }
    status.invoices.firstOrNull { it.ym == shownYm }?.let { inv -> InvoiceState(s, card, inv, isCurrent = inv.ym == r.invoice?.ym) { nav.open(Sheet.PayInvoice(card.id, inv.due)) } }
    val purchases = s.txs
        .filter { it.cardId == card.id && it.kind == com.finanplus.core.Kind.EXPENSE && Finance.txInvoiceYm(card, it) == shownYm }
        .sortedByDescending { it.date }
    if (purchases.isEmpty()) Text(stringResource(R.string.card_detail_no_purchases), style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(top = 6.dp))
    else Glass(Modifier.fillMaxWidth().padding(top = 6.dp), radius = com.finanplus.ui.theme.FinRadius.card, padding = 0.dp) {
        purchases.forEachIndexed { i, t ->
            if (i > 0) com.finanplus.ui.components.RowRule()
            val open = openId == t.id
            Column(Modifier.fillMaxWidth().clickable(role = androidx.compose.ui.semantics.Role.Button) { openId = if (open) "" else t.id }.padding(horizontal = 18.dp, vertical = 9.dp)) {
                Row(Modifier.fillMaxWidth().heightIn(min = 42.dp), verticalAlignment = Alignment.CenterVertically) {
                    com.finanplus.ui.components.CategoryTile(com.finanplus.core.TxForm.displayCategory(t.category), com.finanplus.ui.components.categoryTone(t.category))
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text(t.desc, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            "${t.date.br()} · ${com.finanplus.core.TxForm.displayCategory(t.category)}" + (if (t.invoice != null) " · fatura escolhida" else ""),
                            style = MaterialTheme.typography.bodySmall, color = p.muted, maxLines = 1,
                        )
                    }
                    // estorno: "− R$" em verde, como na fatura do banco
                    MoneyText(t.value, style = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.End), color = if (t.isRefund) p.green else androidx.compose.ui.graphics.Color.Unspecified)
                }
                if (open) Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    fun move(by: Int) {
                        val before = com.finanplus.data.Repo.state.value
                        val err = com.finanplus.data.Repo.commit(com.finanplus.core.Ops.moveInvoice(before, t.id, by))
                        if (err != null) dialogs.notice(err.title, err.message)
                        else { moved = "${com.finanplus.core.Debts.baseName(t.desc)} foi para a fatura de ${shownYm.plusMonths(by.toLong()).short()}." to before; openId = "" }
                    }
                    Pill("Para ${shownYm.minusMonths(1).short()}", Modifier.weight(1f), icon = Ico.PREV) { move(-1) }
                    Pill("Para ${shownYm.plusMonths(1).short()}", Modifier.weight(1f), selected = true, icon = Ico.NEXT) { move(1) }
                }
                if (open && t.groupId.isNotEmpty()) Text("As parcelas seguintes desta compra vão junto.", style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
    moved?.let { (msg, before) ->
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(msg, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
            Pill("Desfazer") { com.finanplus.data.Repo.replace(before); moved = null }
        }
    }
    Text(
        "Toque numa compra para mover para a fatura anterior ou para a próxima, quando o banco lançar em outra. A data da compra não muda.",
        style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(top = 6.dp),
    )
    com.finanplus.ui.components.BlockButton(stringResource(R.string.refund_new), Modifier.fillMaxWidth().padding(top = 10.dp), icon = Ico.UNDO, quiet = true) { nav.open(Sheet.TxEdit(com.finanplus.core.Kind.EXPENSE, refundCard = card.id)) }

    // histórico: uma linha por fatura (mais recente primeiro)
    if (status.invoices.isNotEmpty()) {
        Text(stringResource(R.string.card_detail_history), Modifier.padding(start = 6.dp, top = 16.dp, bottom = 2.dp).semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        Glass(Modifier.fillMaxWidth().padding(top = 6.dp), radius = com.finanplus.ui.theme.FinRadius.card, padding = 0.dp) {
            status.invoices.reversed().forEachIndexed { i, inv ->
                if (i > 0) com.finanplus.ui.components.RowRule()
                Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 18.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(inv.ym.label().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            if (inv.open <= 0) stringResource(R.string.card_detail_paid) + " · vence ${inv.due.br()}"
                            else stringResource(R.string.card_detail_open_value, if (LocalPrivacy.current) "R$ ••••" else Money.format(inv.open)) + " · vence ${inv.due.br()}",
                            style = MaterialTheme.typography.bodySmall, color = if (inv.open > 0) p.text else p.muted,
                        )
                    }
                    MoneyText(inv.total, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, textAlign = TextAlign.End))
                }
            }
        }
    }
    com.finanplus.ui.components.BlockButton(stringResource(R.string.card_detail_edit), Modifier.fillMaxWidth().padding(top = 16.dp), icon = Ico.EDIT, quiet = true) { nav.open(Sheet.CardEdit(card.id)) }
}

/** Situação da fatura mostrada: paga, ou o que falta com **Adiantar** (ou **Pagar**, se já fechou). Ver ADIANTAR-FATURA.md. */
@Composable
private fun InvoiceState(s: AppState, card: com.finanplus.core.Card, inv: com.finanplus.core.Invoice, isCurrent: Boolean, onPay: () -> Unit) {
    val p = Fin.c
    val fmt = rememberMoneyFmt()
    // a fatura que já abre a folha tem o valor e o botão lá em cima: aqui só entra o que já foi pago dela
    if (inv.total <= 0 || (isCurrent && inv.paid == 0L)) return
    val on = Finance.paidOn(s, card, inv)?.br()
    val paid = if (on != null) stringResource(R.string.card_detail_paid_on, fmt(inv.paid), on) else fmt(inv.paid)
    if (inv.open <= 0) Glass(Modifier.fillMaxWidth().padding(top = 6.dp), padding = 16.dp, wash = p.washGreen) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            com.finanplus.ui.components.AppIcon(Ico.CHECK_CIRCLE, p.green, size = 26.dp, filled = true)
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.card_detail_invoice_paid), style = MaterialTheme.typography.titleMedium)
                Text(paid, style = MaterialTheme.typography.bodySmall, color = p.muted)
            }
        }
    } else Glass(Modifier.fillMaxWidth().padding(top = 6.dp), padding = 16.dp, wash = p.washCard) {
        val info: @Composable (Modifier) -> Unit = { m ->
            Column(m) {
                Text(stringResource(R.string.card_detail_invoice_open), style = MaterialTheme.typography.bodySmall, color = p.muted)
                MoneyText(inv.open, style = com.finanplus.ui.theme.TileMoney)
                if (inv.paid > 0) Text(stringResource(R.string.card_detail_already_paid, paid), style = MaterialTheme.typography.bodySmall, color = p.muted)
            }
        }
        val label = stringResource(if (inv.closed) R.string.card_detail_pay else R.string.card_detail_advance)
        if (isCurrent) info(Modifier) else if (com.finanplus.ui.components.bigText()) Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            info(Modifier); com.finanplus.ui.components.BlockButton(label, Modifier.fillMaxWidth(), onClick = onPay)
        } else Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            info(Modifier.weight(1f)); com.finanplus.ui.components.BlockButton(label, onClick = onPay)
        }
    }
}

/** Meu dinheiro › Limites mensais. */
@Composable
internal fun LimitsListContent(s: AppState) {
    val nav = LocalNav.current
    val p = Fin.c
    val hide = LocalPrivacy.current
    val usage = Finance.budgetUsage(s, LocalToday.current.ym())
    fun money(v: Long) = if (hide) "R$ ••••" else Money.format(v)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (s.limits.isNotEmpty()) {
            val sum = MoneyView.limitsTotal(s, LocalToday.current)
            com.finanplus.ui.components.Giant(
                if (sum.free < 0) "Passou neste mês" else "Livres neste mês", kotlin.math.abs(sum.free), color = if (sum.free < 0) p.red else p.text,
                support = "${money(sum.used)} usados de ${money(sum.limit)}",
            )
        }
        s.limits.forEach { (category, limit) ->
            val spent = usage[category] ?: 0L
            val pct = if (limit > 0) spent * 100.0 / limit else 0.0
            val over = spent > limit
            val near = pct >= 80
            Glass(padding = 16.dp, onClick = { nav.open(Sheet.LimitEdit(category)) }, wash = if (near) p.washGoal else null) {
                val ink = com.finanplus.ui.theme.Fin.c
                val color = when { over -> ink.red; near -> ink.goal; else -> ink.accent }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    com.finanplus.ui.components.Ring((pct / 100).toFloat(), color, size = 64.dp, stroke = 8.dp) {
                        com.finanplus.ui.components.AppIcon(com.finanplus.ui.components.categoryIcon(category) ?: Ico.OTHER, color, size = 22.dp, filled = true)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(category, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text(
                            when {
                                over -> "passou ${money(spent - limit)}"
                                pct >= 100 -> "limite atingido"
                                near -> "só ${money(limit - spent)} livres"
                                else -> "${money(limit - spent)} livres"
                            },
                            style = MaterialTheme.typography.bodyMedium, fontWeight = if (near) FontWeight.SemiBold else FontWeight.Normal, color = if (over) ink.red else ink.text,
                        )
                        Text("${money(spent)} de ${money(limit)}", style = MaterialTheme.typography.bodySmall, color = ink.muted)
                    }
                    if (!hide) Text("${"%.0f".format(BR, pct)}%", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = if (over) ink.red else ink.text)
                }
            }
        }
        com.finanplus.ui.components.BlockButton(stringResource(R.string.limits_sheet_new), Modifier.fillMaxWidth(), icon = Ico.ADD, quiet = true) { nav.open(Sheet.LimitEdit()) }
    }
}
