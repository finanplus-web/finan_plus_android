// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.SheetValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.finanplus.R
import com.finanplus.core.AppState
import com.finanplus.core.Finance
import com.finanplus.core.Kind
import com.finanplus.core.Money
import com.finanplus.core.Ops
import com.finanplus.core.Outcome
import com.finanplus.core.RepsMode
import com.finanplus.core.TxDraft
import com.finanplus.data.Repo
import com.finanplus.ui.LocalNav
import com.finanplus.ui.Sheet
import androidx.compose.ui.unit.sp
import com.finanplus.ui.components.DateField
import com.finanplus.ui.components.Ico
import com.finanplus.ui.components.PanelRow
import com.finanplus.ui.components.Tone
import com.finanplus.ui.components.color
import com.finanplus.ui.components.wash
import com.finanplus.ui.components.Dialogs
import com.finanplus.ui.components.Field
import com.finanplus.ui.components.Glass
import com.finanplus.ui.components.LocalDialogs
import com.finanplus.ui.components.MoneyField
import com.finanplus.ui.components.PrimaryButton
import com.finanplus.ui.components.SelectField
import com.finanplus.ui.components.SwitchRow
import com.finanplus.ui.components.br
import com.finanplus.ui.theme.Fin
import com.finanplus.ui.theme.Ground
import java.time.LocalDate

/** Aplica a operação: sucesso fecha a folha, erro mostra a mensagem e mantém o formulário. */
internal fun apply(o: Outcome, dialogs: Dialogs, close: () -> Unit) {
    val err = Repo.commit(o)
    if (err == null) close() else dialogs.notice(err.title, err.message)
}

/** O formulário aberto avisa se tem alterações não salvas (para perguntar antes de descartar). */
class SheetGuard { var dirty = false }
val LocalSheetGuard = staticCompositionLocalOf { SheetGuard() }

@Composable
fun SheetHost(s: AppState, sheet: Sheet, onClose: () -> Unit) {
    val guard = remember { SheetGuard() }
    val dialogs = LocalDialogs.current
    // Deslizar para baixo, tocar fora ou voltar com alterações não salvas: pergunta antes de descartar.
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true, confirmValueChange = { v ->
        if (v == SheetValue.Hidden && guard.dirty) {
            dialogs.confirm("Descartar alterações?", "O que você digitou neste formulário será perdido.", ok = "Descartar", cancel = "Continuar editando", danger = true) {
                guard.dirty = false; onClose()
            }
            false
        } else true
    })
    androidx.compose.runtime.CompositionLocalProvider(LocalSheetGuard provides guard) {
    ModalBottomSheet(onDismissRequest = onClose, sheetState = state, containerColor = Fin.c.sheet, shape = com.finanplus.ui.components.SheetShape, modifier = Modifier.statusBarsPadding(), dragHandle = null) { com.finanplus.ui.components.SheetSurface(sheetGround(s, sheet)) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).imePadding().navigationBarsPadding().padding(start = 18.dp, end = 18.dp, bottom = 24.dp)) {
            when (sheet) {
                Sheet.AddChoice -> AddChoiceEditor()
                is Sheet.TxEdit -> TxEditor(s, sheet, onClose)
                is Sheet.GoalEdit -> GoalEditor(s, sheet, onClose)
                is Sheet.GoalShort -> GoalShortSheet(s, sheet.id, onClose)
                is Sheet.AccountEdit -> AccountEditor(s, sheet.id, onClose)
                is Sheet.CardEdit -> CardEditor(s, sheet.id, onClose)
                is Sheet.RecurringEdit -> RecurringEditor(s, sheet.id, onClose)
                is Sheet.LimitEdit -> LimitEditor(s, sheet.category, onClose)
                is Sheet.PayInvoice -> PayInvoiceEditor(s, sheet.cardId, sheet.due, onClose)
                is Sheet.AnticipateParcels -> AnticipateParcelsEditor(s, sheet.txId, onClose)
                is Sheet.TransferEdit -> TransferEditor(s, sheet.id, onClose)
                is Sheet.CardDetail -> CardDetailSheet(s, sheet.id, onClose)
                is Sheet.Assistant -> AssistantSheet(s, onClose)
                Sheet.ForecastInfo -> ForecastInfoSheet(s)
                Sheet.SummaryInfo -> SummaryInfoSheet()
                is Sheet.AllCategories -> AllCategoriesSheet(s, sheet.from, sheet.to)
                is Sheet.MonthDetail -> MonthDetailSheet(s, java.time.YearMonth.of(sheet.year, sheet.month), onClose)
                is Sheet.ReportPdf -> ReportExportSheet(s, sheet.from, sheet.to, onClose)
                is Sheet.MovesFilters -> MovesFiltersSheet(s, onClose)
                is Sheet.Simulator -> SimulatorSheet(s, sheet, onClose)
                is Sheet.BillImport -> BillImportSheet(s, sheet, onClose)
                Sheet.SharedList -> SharedListSheet(s)
                is Sheet.SharedEdit -> SharedEditor(s, sheet.id, onClose)
                is Sheet.SharedDetail -> SharedDetailSheet(s, sheet.id, onClose)
                is Sheet.SharedPay -> SharedPaySheet(s, sheet.expenseId, sheet.personId)
            }
        }
    } }
    }
}

/** O fundo de cada folha: a cor do assunto dela. */
private fun sheetGround(s: AppState, sheet: Sheet): Ground = when (sheet) {
    Sheet.AddChoice, is Sheet.Assistant, is Sheet.AllCategories, is Sheet.ReportPdf -> Ground.BASE
    is Sheet.TxEdit -> s.txs.firstOrNull { it.id == sheet.id }.let { t ->
        when { t?.isGoal == true -> Ground.GOAL; t?.isTransfer == true -> Ground.BLUE; t?.cardPayment?.isNotEmpty() == true -> Ground.CARD; else -> Ground.RED }
    }
    is Sheet.GoalEdit, is Sheet.GoalShort -> Ground.GOAL
    is Sheet.CardEdit, is Sheet.PayInvoice, is Sheet.AnticipateParcels, is Sheet.CardDetail -> Ground.CARD
    is Sheet.AccountEdit, is Sheet.RecurringEdit, is Sheet.LimitEdit, is Sheet.TransferEdit, Sheet.ForecastInfo, is Sheet.MovesFilters -> Ground.BLUE
    Sheet.SummaryInfo, is Sheet.MonthDetail, Sheet.SharedList, is Sheet.SharedEdit, is Sheet.SharedDetail, is Sheet.SharedPay -> Ground.GREEN
    is Sheet.BillImport -> Ground.GRAY
    is Sheet.Simulator -> simulatorGround(sheet)
}

@Composable
private fun AddChoiceEditor() {
    val nav = com.finanplus.ui.LocalNav.current
    val st = com.finanplus.data.Repo.state.value
    val today = com.finanplus.ui.components.LocalToday.current
    fun visible(f: com.finanplus.core.Feature) = com.finanplus.core.Features.visible(st, f)
    Header("O que você quer lançar?", "Dica: segure o + para lançar uma despesa direto.")
    androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        com.finanplus.ui.components.TilePair(
            { m -> ChoiceTile(Ico.DOWN, Tone.NEGATIVE, "Despesa", "Dinheiro que saiu", m) { nav.open(Sheet.TxEdit(Kind.EXPENSE)) } },
            { m -> ChoiceTile(Ico.UP, Tone.POSITIVE, "Receita", "Dinheiro que entrou", m) { nav.open(Sheet.TxEdit(Kind.INCOME)) } },
        )
        com.finanplus.ui.components.TilePair(
            { m -> ChoiceTile(Ico.MOVES, Tone.PRIMARY, "Transferir", "Entre as suas contas", m) { nav.open(Sheet.TransferEdit()) } },
            { m -> ChoiceTile(Ico.BARCODE, Tone.NEUTRAL, "Ler boleto", "PDF, código ou Pix", m) { nav.open(Sheet.BillImport()) } },
        )
        val invoice = remember(st, today) { com.finanplus.core.MoneyView.cards(st, today).firstOrNull { it.invoice != null } }
        val rows = buildList<@Composable (Boolean) -> Unit> {
            if (visible(com.finanplus.core.Feature.CARDS)) {
                if (invoice != null) add { f -> PanelRow("Pagar fatura", subtitle = invoice.card.name, icon = Ico.CARD, tone = Tone.CARD, first = f, chevron = true, onClick = { nav.open(Sheet.PayInvoice(invoice.card.id)) }) }
                // estorno no cartão (ESTORNOS.md): só com cartão cadastrado; abre no primeiro cartão (dá para trocar em "Pagar com")
                st.cards.firstOrNull()?.let { c ->
                    add { f -> PanelRow("Estorno no cartão", subtitle = "Valor devolvido na fatura", icon = Ico.UNDO, tone = Tone.CARD, first = f, chevron = true, onClick = { nav.open(Sheet.TxEdit(Kind.EXPENSE, refundCard = c.id)) }) }
                }
            }
            if (visible(com.finanplus.core.Feature.RECURRING)) add { f -> PanelRow("Nova recorrência", subtitle = "Algo que se repete todo mês", icon = Ico.REPEAT, tone = Tone.PRIMARY, first = f, chevron = true, onClick = { nav.open(Sheet.RecurringEdit()) }) }
            if (visible(com.finanplus.core.Feature.SHARED)) add { f -> PanelRow("Despesa compartilhada", subtitle = "Dividir com outras pessoas", icon = Ico.GROUP, tone = Tone.POSITIVE, first = f, chevron = true, onClick = { nav.open(Sheet.SharedEdit()) }) }
        }
        if (rows.isNotEmpty()) com.finanplus.ui.components.Panel { rows.forEachIndexed { i, r -> r(i == 0) } }
    }
}

/** Uma das quatro ações do menu do +: ícone em cima, nome e apoio embaixo. */
@Composable
private fun ChoiceTile(icon: Ico, tone: Tone, title: String, support: String, modifier: Modifier, onClick: () -> Unit) {
    Glass(modifier, padding = 0.dp, onClick = onClick, wash = tone.wash()) {
        Column(Modifier.fillMaxWidth().fillMaxHeight().heightIn(min = 124.dp).padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
            androidx.compose.foundation.layout.Box(Modifier.size(44.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Fin.c.inset), contentAlignment = Alignment.Center) {
                com.finanplus.ui.components.AppIcon(icon, tone.color(), size = 22.dp)
            }
            Column(Modifier.padding(top = 18.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp), fontWeight = FontWeight.Bold)
                Text(support, style = MaterialTheme.typography.bodySmall, color = Fin.c.muted)
            }
        }
    }
}

/** O valor de cada formulário (pagar fatura, transferir, limite): o número grande no meio, solto no fundo da folha. */
@Composable
internal fun AmountBlock(label: String, amount: String, onChange: (String) -> Unit, modifier: Modifier = Modifier, negative: Boolean = false) {
    Column(modifier.fillMaxWidth().padding(top = 6.dp, bottom = 14.dp)) {
        Text(label, Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp), fontWeight = FontWeight.Medium, color = Fin.c.muted)
        AmountEntry(amount, onChange, Fin.c.text, autoFocus = false, description = label, negative = negative)
    }
}

@Composable
internal fun Header(title: String, subtitle: String) {
    Text(title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 4.dp).semantics { heading() })
    if (subtitle.isNotEmpty()) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Fin.c.muted, modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 3.dp))
    Spacer(Modifier.height(12.dp))
}

/** Excluir no fim do formulário, em vermelho suave. Quem chama sempre confirma antes. */
@Composable
internal fun DeleteButton(label: String, onClick: () -> Unit) {
    val p = Fin.c
    Row(
        Modifier.fillMaxWidth().padding(top = 10.dp).clip(RoundedCornerShape(50)).background(p.washRed).heightIn(min = 50.dp)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        com.finanplus.ui.components.AppIcon(Ico.TRASH, p.red, size = 20.dp)
        Text(label, Modifier.padding(start = 8.dp), color = p.red, fontWeight = FontWeight.Medium, fontSize = 15.sp)
    }
}

@Composable
private fun Segmented(options: List<Pair<Kind, String>>, selected: Kind, onSelect: (Kind) -> Unit) =
    com.finanplus.ui.components.SegmentedChoice(options, selected, onSelect = onSelect)

@Composable
internal fun CheckRow(text: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    // liga/desliga no padrão único: switch (não checkbox)
    com.finanplus.ui.components.SwitchRow(text, null, checked, onChange)
}

// ------------------------------------------------------------------ lançamento
@Composable
private fun TxEditor(s: AppState, sheet: Sheet.TxEdit, close: () -> Unit) {
    val dialogs = LocalDialogs.current
    val tx = sheet.id?.let { id -> s.txs.firstOrNull { it.id == id } }
    if (tx != null && tx.isGoal) { GoalMoveView(s, tx, close); return }
    // um dos lados de uma transferência entre contas: abre a transferência inteira
    if (tx != null && tx.isTransfer) { TransferEditor(s, tx.transferId, close); return }
    val isPayment = tx?.cardPayment?.isNotEmpty() == true
    val today = LocalDate.now()
    var kind by rememberSaveable { mutableStateOf(tx?.kind ?: sheet.kind) }
    var desc by rememberSaveable { mutableStateOf(tx?.desc ?: "") }
    var value by rememberSaveable { mutableStateOf(tx?.let { Money.input(it.value) } ?: "") }
    var category by rememberSaveable { mutableStateOf(tx?.category ?: s.cats.of(kind)[0]) }
    var date by rememberSaveable { mutableStateOf<LocalDate?>(tx?.date ?: sheet.date ?: today) }
    // Novos lançamentos só são considerados realizados por padrão quando a data é hoje.
    var paid by rememberSaveable { mutableStateOf(tx?.paid ?: Ops.defaultPaid(date, today)) }
    // Se o usuário escolher explicitamente o status, mudanças de data não sobrescrevem essa escolha.
    var paymentStatusTouched by rememberSaveable { mutableStateOf(false) }
    var useCard by rememberSaveable { mutableStateOf(tx?.isCard == true) }
    var accountId by rememberSaveable { mutableStateOf(tx?.accountId ?: s.accounts[0].id) }
    var cardId by rememberSaveable { mutableStateOf(tx?.cardId?.ifEmpty { null } ?: s.cards.firstOrNull()?.id ?: "") }
    var reps by rememberSaveable { mutableStateOf("1") }
    var repsMode by rememberSaveable { mutableStateOf(RepsMode.TOTAL) }
    var recurring by rememberSaveable { mutableStateOf(false) }
    var advancedExpanded by rememberSaveable(sheet.id) { mutableStateOf(tx != null) }
    val initialKind = tx?.kind ?: sheet.kind
    val initialDate = tx?.date ?: sheet.date ?: today
    val initialPaid = tx?.paid ?: Ops.defaultPaid(initialDate, today)
    val initialAccountId = tx?.accountId ?: s.accounts[0].id
    val initialCardId = tx?.cardId?.ifEmpty { null } ?: s.cards.firstOrNull()?.id ?: ""
    val initialUseCard = tx?.isCard == true
    val initialInvoice = tx?.invoice?.toString() ?: ""
    var paidInvoice by rememberSaveable { mutableStateOf(initialInvoice) }
    val initialCategory = tx?.category ?: s.cats.of(kind)[0]
    val guard = LocalSheetGuard.current
    SideEffect {
        guard.dirty = kind != initialKind || desc != (tx?.desc ?: "") ||
            value != (tx?.let { Money.input(it.value) } ?: "") || category != initialCategory || date != initialDate ||
            paid != initialPaid || useCard != initialUseCard || accountId != initialAccountId || cardId != initialCardId || paidInvoice != initialInvoice ||
            (tx == null && (reps != "1" || repsMode != RepsMode.TOTAL || recurring))
    }

    val canCard = kind == Kind.EXPENSE && s.cards.isNotEmpty() && !isPayment
    val card = useCard && canCard
    val cats = s.cats.of(kind).let { if (category !in it) it + category else it }
    val title = when {
        isPayment -> "Pagamento de fatura"
        tx == null && kind == Kind.INCOME -> "Nova receita"
        tx == null -> "Nova despesa"
        kind == Kind.INCOME -> "Editar receita"
        else -> "Editar despesa"
    }
    val subtitle = when (kind) {
        Kind.INCOME -> "Registre uma entrada de dinheiro"
        Kind.EXPENSE -> "Registre uma saída de dinheiro"
    }

    Header(title, if (isPayment) "" else subtitle)
    if (tx == null && kind == Kind.EXPENSE) {
        val nav = com.finanplus.ui.LocalNav.current
        // atalho: preencher a partir de uma fatura em PDF, linha digitável do boleto ou Pix copia e cola (FATURAS.md)
        com.finanplus.ui.components.Pill("Ler fatura ou boleto", Modifier.fillMaxWidth(), icon = com.finanplus.ui.components.Ico.RECEIPT) {
            guard.dirty = false; nav.open(Sheet.BillImport())
        }
    }
    if (isPayment) {
        Glass(Modifier.padding(top = 4.dp), radius = com.finanplus.ui.theme.FinRadius.card, padding = 13.dp) {
            Text("Este pagamento abate o valor da fatura e da conta, sem registrar uma nova despesa.", style = MaterialTheme.typography.bodySmall, color = Fin.c.muted)
        }
        // qual fatura este pagamento abate (ADIANTAR-FATURA.md); os antigos ficam na automática
        s.card(tx!!.cardPayment)?.let { paidCard ->
            val months = Finance.cardStatus(s, paidCard, today).invoices.map { it.ym }.toMutableList()
            tx.invoice?.let { if (it !in months) months.add(it) }
            SelectField(
                stringResource(R.string.pay_edit_invoice),
                listOf("" to stringResource(R.string.pay_edit_auto)) + months.sortedDescending().map { it.toString() to "${monthAndYear(it)} · vence ${Finance.invoiceDue(paidCard, it).br()}" },
                paidInvoice, { paidInvoice = it },
            )
        }
    } else {
        Segmented(listOf(Kind.EXPENSE to "Despesa", Kind.INCOME to "Receita"), kind) { k ->
            if (k != kind) { kind = k; if (category !in s.cats.of(k)) category = s.cats.of(k)[0] }
        }
    }

    Glass(Modifier.padding(top = 8.dp), radius = com.finanplus.ui.theme.FinRadius.card, padding = 14.dp) {
        MoneyField(if (kind == Kind.INCOME) "Valor da receita (R$)" else "Valor da despesa (R$)", value, { value = it })
    }

    Glass(Modifier.padding(top = 10.dp), radius = com.finanplus.ui.theme.FinRadius.card, padding = 14.dp) {
        // Assistente: sugere categoria com base na descrição, sem preencher dados financeiros fictícios.
        if (!isPayment) CategoryHint(s, kind, desc, category, enabled = tx == null || desc != tx.desc) { category = it }
        SelectField("Categoria", cats.map { it to it }, category, { category = it })
        DateField("Data", date, { selectedDate ->
            date = selectedDate
            if (tx == null && !paymentStatusTouched) paid = Ops.defaultPaid(selectedDate, today)
        })
        Field("Descrição (opcional)", desc, { desc = it }, placeholder = if (kind == Kind.INCOME) "Ex.: Salário" else "Ex.: Mercado")
        TextButton(onClick = { advancedExpanded = !advancedExpanded }) {
            Text(if (advancedExpanded) "Menos opções" else "Mais opções")
            com.finanplus.ui.components.AppIcon(com.finanplus.ui.components.Ico.DROPDOWN, Fin.c.accent, size = 18.dp)
        }
    }

    AnimatedVisibility(visible = advancedExpanded) {
        Column {
            Glass(Modifier.padding(top = 10.dp), radius = com.finanplus.ui.theme.FinRadius.card, padding = 14.dp) {
                Text("Detalhes adicionais", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                if (canCard) SelectField("Forma de pagamento", listOf(false to "Conta / dinheiro", true to "Cartão de crédito"), card, { useCard = it })
                if (card) SelectField("Cartão", s.cards.map { it.id to it.name }, cardId, { cardId = it })
                else SelectField(if (kind == Kind.INCOME) "Conta de destino" else "Conta", s.accounts.map { it.id to it.name }, accountId, { accountId = it })
                if (tx?.scheduledDate != null) Text(
                    "Data prevista original: ${tx.scheduledDate.br()}. Ela será restaurada se o lançamento voltar a ficar pendente.",
                    style = MaterialTheme.typography.bodySmall, color = Fin.c.muted,
                )
            }

            if (!card && !isPayment) {
                val settled = if (kind == Kind.INCOME) "Já recebida" else "Já paga"
                val pending = if (kind == Kind.INCOME) "A receber" else "A pagar"
                Glass(Modifier.padding(top = 10.dp), radius = com.finanplus.ui.theme.FinRadius.card, padding = 14.dp) {
                    Text(if (kind == Kind.INCOME) "Situação da receita" else "Situação da despesa", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                    PaymentStatusChoice(settled, paid) { paid = true; paymentStatusTouched = true }
                    PaymentStatusChoice(pending, !paid) { paid = false; paymentStatusTouched = true }
                    Text(
                        if (paid) "O valor será considerado no saldo realizado da conta." else "O valor ficará pendente até ser recebido ou pago.",
                        style = MaterialTheme.typography.bodySmall, color = Fin.c.muted, modifier = Modifier.padding(start = 4.dp, top = 2.dp),
                    )
                }
            }

            if (tx == null) {
                Glass(Modifier.padding(top = 10.dp), radius = com.finanplus.ui.theme.FinRadius.card, padding = 14.dp) {
                    Text("Parcelamento e repetição", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                    Field("Número de parcelas", reps, { reps = it.filter(Char::isDigit) }, keyboard = KeyboardType.Number, maxLength = 2)
                    if ((reps.toIntOrNull() ?: 1) > 1) SelectField(
                        "O valor informado é", listOf(RepsMode.TOTAL to "O total da compra (divide entre as parcelas)", RepsMode.EACH to "O valor de cada parcela"), repsMode, { repsMode = it },
                    )
                    CheckRow(if (kind == Kind.INCOME) "Repetir esta receita mensalmente" else "Repetir esta despesa mensalmente", recurring) { recurring = it }
                }
            }
        }
    }

    Spacer(Modifier.height(12.dp))
    PrimaryButton(when { isPayment -> "Registrar pagamento"; kind == Kind.INCOME -> "Salvar receita"; else -> "Salvar despesa" }) {
        val draft = TxDraft(kind, desc, value, category, date, paid, accountId, if (card) cardId else "", reps.toIntOrNull() ?: 1, repsMode, recurring,
            invoice = paidInvoice.takeIf { isPayment && it.isNotEmpty() }?.let(java.time.YearMonth::parse), invoiceSet = isPayment)
        apply(Ops.saveTx(Repo.state.value, tx?.id, draft), dialogs, close)
    }
    if (tx != null) DeleteButton("Excluir lançamento") {
        dialogs.confirm("Excluir lançamento", "Excluir este lançamento?", ok = "Excluir", danger = true) {
            val later = Ops.laterParcels(Repo.state.value, tx.id)
            if (later.isEmpty()) { Repo.replace(Ops.deleteTx(Repo.state.value, tx.id, false)); close() }
            else dialogs.confirm(
                "Parcelas", "Excluir também " + (if (later.size == 1) "a parcela seguinte?" else "as ${later.size} parcelas seguintes?"), ok = "Excluir também", cancel = "Só esta",
                onCancel = { Repo.replace(Ops.deleteTx(Repo.state.value, tx.id, false)); close() },
            ) { Repo.replace(Ops.deleteTx(Repo.state.value, tx.id, true)); close() }
        }
    }
}

@Composable
internal fun PaymentStatusChoice(label: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.RadioButton, onClick = onSelect)
            .semantics { this.selected = selected }
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 8.dp))
    }
}

/** Lançamento de reserva para meta: só consulta e exclusão (o valor muda pela meta). */
@Composable
private fun GoalMoveView(s: AppState, tx: com.finanplus.core.Tx, close: () -> Unit) {
    val dialogs = LocalDialogs.current
    val nav = com.finanplus.ui.LocalNav.current
    val goal = s.goals.firstOrNull { it.id == tx.goalId }
    val saved = tx.kind == Kind.EXPENSE
    Header(if (saved) "Guardado na meta" else "Retirado da meta", goal?.name ?: "Meta excluída")
        com.finanplus.ui.components.Giant(if (saved) "Saiu da conta" else "Voltou para a conta", tx.value)
        Text("${tx.date.br()} · ${s.account(tx.accountId)?.name ?: "Conta"}", Modifier.padding(horizontal = 4.dp), style = MaterialTheme.typography.bodyMedium, color = Fin.c.muted)
        Text(
            if (saved) "Este valor saiu do saldo da conta para a meta. Não conta como despesa, nem nos limites ou no assistente."
            else "Este valor voltou da meta para o saldo da conta. Não conta como receita.",
            style = MaterialTheme.typography.bodySmall, color = Fin.c.muted, modifier = Modifier.padding(top = 6.dp, start = 4.dp, end = 4.dp),
        )
    Spacer(Modifier.height(16.dp))
    if (goal != null) PrimaryButton("Abrir a meta") { close(); nav.openGoal(goal.id) }
    DeleteButton("Excluir lançamento") {
        val what = if (goal == null) "O saldo da conta volta ao que era antes deste lançamento."
        else if (saved) "O valor guardado na meta diminui ${Money.format(tx.value)} e volta para o saldo da conta."
        else "O valor guardado na meta aumenta ${Money.format(tx.value)} e sai de novo do saldo da conta."
        dialogs.confirm("Excluir lançamento", what, ok = "Excluir", danger = true) { Repo.replace(Ops.deleteTx(Repo.state.value, tx.id, false)); close() }
    }
}

// ------------------------------------------------------------------ meta
@Composable
private fun GoalEditor(s: AppState, sheet: Sheet.GoalEdit, close: () -> Unit) {
    val dialogs = LocalDialogs.current
    val g = sheet.id?.let { x -> s.goals.firstOrNull { it.id == x } }
    // meta nova pode vir preenchida (simulador "E se…?" › Transformar em meta)
    var name by rememberSaveable { mutableStateOf(g?.name ?: sheet.name) }
    var target by rememberSaveable { mutableStateOf(g?.let { Money.input(it.target) } ?: sheet.target.takeIf { it > 0 }?.let { Money.input(it) } ?: "") }
    var move by rememberSaveable { mutableStateOf("") }
    var deadline by rememberSaveable { mutableStateOf(g?.deadline) }
    var monthly by rememberSaveable { mutableStateOf(g?.monthly?.takeIf { it > 0 }?.let { Money.input(it) } ?: sheet.monthly.takeIf { it > 0 }?.let { Money.input(it) } ?: "") }
    // reserva para meta (1.7.0): o valor guardado sai da conta, sem contar como despesa
    var fromAccount by rememberSaveable { mutableStateOf(g?.outside != true) }
    var goalAccount by rememberSaveable { mutableStateOf(g?.let { com.finanplus.core.GoalMonths.account(s, it).id } ?: s.accounts[0].id) }
    var outside by rememberSaveable { mutableStateOf(g?.outside ?: false) }
    val today = com.finanplus.ui.components.LocalToday.current
    val hide = com.finanplus.ui.components.LocalPrivacy.current
    if (g == null) androidx.compose.runtime.LaunchedEffect(Unit) { if (sheet.start > 0 && move.isEmpty()) move = Money.input(sheet.start) }
    Header(if (g == null) "Criar meta" else "Editar meta", if (g == null) "" else "Guardado até agora: ${if (hide) "R$ ••••" else Money.format(g.saved)}")
    AmountBlock("Quanto quer juntar", target, { target = it })
    Field("Nome", name, { name = it }, maxLength = 60)
    if (com.finanplus.ui.components.bigText()) {
        MoneyField("Por mês", monthly, { monthly = it })
        DateField("Prazo (opcional)", deadline, { deadline = it }, allowClear = true)
    } else Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MoneyField("Por mês", monthly, { monthly = it }, Modifier.weight(1f))
        DateField("Prazo (opcional)", deadline, { deadline = it }, Modifier.weight(1f), allowClear = true)
    }
    com.finanplus.ui.components.GroupTitle("Onde você guarda")
    val name1 = s.account(goalAccount)?.name ?: s.accounts[0].name
    Choice(!outside, if (s.accounts.size > 1) "Sai da conta" else "Sai de $name1", "Ao marcar o mês, o valor sai do saldo.") { outside = false; fromAccount = true }
    Choice(outside, "Guardo por fora", "Cofrinho ou outro banco. O saldo não muda.") { outside = true; fromAccount = false }
    if (!outside && s.accounts.size > 1) SelectField("Conta", s.accounts.map { it.id to it.name }, goalAccount, { goalAccount = it })
    if (g == null) {
        MoneyField("Começar com (opcional)", move, { move = it })
        if ((Money.parse(move) ?: 0L) > 0) Text(if (outside) "A meta já começa com esse valor." else "Esse valor sai de $name1 ao criar a meta.",
            style = MaterialTheme.typography.bodyMedium, color = Fin.c.muted, modifier = Modifier.padding(horizontal = 4.dp))
    }
    // quando a meta termina, com o que está no formulário
    val t = Money.parse(target) ?: 0L; val m = Money.parse(monthly) ?: 0L
    val begin = if (g == null) (Money.parse(move) ?: 0L).coerceAtLeast(0L) else g.saved
    if (t > begin && m > 0) {
        val draft = (g ?: com.finanplus.core.Goal("", "", t, 0, null, m)).copy(target = t, monthly = m, saved = begin, deadline = deadline)
        // numa meta nova, o valor inicial já conta como guardado neste mês
        val plan = if (g == null) com.finanplus.core.Finance.goalPlan(draft, today, minOf(maxOf(0L, m - begin), t - begin)) else com.finanplus.core.Finance.goalPlan(s, draft, today)
        plan.eta?.let { eta ->
            Glass(Modifier.padding(top = 8.dp), padding = 18.dp, wash = Fin.c.washGoal) {
                Text("Termina em", style = MaterialTheme.typography.bodyMedium, color = Fin.c.muted)
                Text(com.finanplus.core.Simulator.monthYear(eta), style = com.finanplus.ui.theme.MidMoney)
                Text(
                    (if (plan.late) "Passa do prazo. " else "") + (if (outside) "Marcar o mês não mexe no saldo." else "Cada mês marcado tira ${Money.format(m)} do saldo."),
                    style = MaterialTheme.typography.bodyMedium, color = if (plan.late) Fin.c.warning else Fin.c.muted,
                )
            }
        }
    }
    if (g != null) Glass(Modifier.padding(top = 8.dp), padding = 16.dp) {
        Text("Guardar ou retirar agora", style = MaterialTheme.typography.titleMedium)
        MoneyField("Valor (R$)", move, { move = it }, placeholder = "Ex.: 100 ou -50")
        val mv = Money.parse(move)
        if (mv != null && mv != 0L) Column(Modifier.padding(top = 6.dp)) {
            val withdraw = mv < 0
            SwitchRow(
                if (withdraw) "Devolver para a conta" else "Tirar da conta",
                if (fromAccount) (if (withdraw) "O valor volta para o saldo da conta." else "O valor sai do saldo da conta, mas não conta como despesa.")
                else "Só o valor guardado na meta muda; o saldo da conta continua igual.",
                fromAccount,
            ) { fromAccount = it }
            if (fromAccount && s.accounts.size > 1 && outside) SelectField("Conta", s.accounts.map { it.id to it.name }, goalAccount, { goalAccount = it })
        }
    }
    Spacer(Modifier.height(14.dp))
    val nav = LocalNav.current
    fun save() {
        val before = Repo.state.value
        apply(Ops.saveGoal(before, g?.id, name, target, move, deadline, monthly, fromAccount, goalAccount, today, outside), dialogs) {
            close()
            // meta nova: abre a tela dela, com os meses para marcar
            if (g == null) Repo.state.value.goals.firstOrNull { n -> before.goals.none { it.id == n.id } }?.let { nav.openGoal(it.id) }
        }
    }
    PrimaryButton(if (g == null) "Criar meta" else "Salvar") {
        val first = if (g == null && !outside) Money.parse(move) ?: 0L else 0L
        val acc = s.account(goalAccount) ?: s.accounts[0]
        // o valor inicial sai da conta na hora: confirma, e avisa quando ele não cabe
        if (first <= 0) save() else {
            val balance = com.finanplus.core.Finance.accountBalance(s, acc); val free = com.finanplus.core.GoalMonths.free(s, acc.id, today)
            fun f(v: Long) = if (hide) "R$ ••••" else Money.format(v)
            dialogs.confirm("Guardar ${f(first)} agora?", "O valor sai de ${acc.name} e vai para a meta." + when {
                first > balance -> " A conta ficaria negativa em ${f(first - balance)}."
                first > free -> " Vão faltar ${f(first - free)} para as contas que ainda vencem neste mês."
                else -> ""
            }, ok = "Guardar e criar", danger = first > balance) { save() }
        }
    }
    if (g != null) DeleteButton("Excluir meta") {
        val back = Ops.goalFromAccounts(Repo.state.value, g.id)
        val msg = if (back > 0) "Excluir a meta “${g.name}”? ${Money.format(back)} que saíram das contas para ela voltam para a conta." else "Excluir a meta “${g.name}”?"
        dialogs.confirm("Excluir meta", msg, ok = "Excluir", danger = true) { Repo.replace(Ops.deleteGoal(Repo.state.value, g.id)); close() }
    }
}

// ------------------------------------------------------------------ conta
@Composable
private fun AccountEditor(s: AppState, id: String?, close: () -> Unit) {
    val dialogs = LocalDialogs.current
    val a = id?.let { s.account(it) }
    var name by rememberSaveable { mutableStateOf(a?.name ?: "") }
    var initial by rememberSaveable { mutableStateOf(a?.let { Money.input(it.initial) } ?: "") }
    var inTotal by rememberSaveable { mutableStateOf(a?.inTotal ?: true) }
    Header(if (a == null) "Nova conta" else "Editar conta", "O saldo inicial entra no saldo atual.")
    AmountBlock("Saldo inicial", initial, { initial = it }, negative = true)
    Field("Nome", name, { name = it }, maxLength = 40)
    // conta isolada do Saldo atual do Início (SALDO-ISOLADO.md): só muda a soma, nada nos lançamentos
    Glass(Modifier.padding(vertical = 5.dp), padding = 0.dp) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 2.dp)) {
            SwitchRow(
                androidx.compose.ui.res.stringResource(com.finanplus.R.string.account_in_total),
                androidx.compose.ui.res.stringResource(if (inTotal) com.finanplus.R.string.account_in_total_on else com.finanplus.R.string.account_in_total_off),
                inTotal,
            ) { inTotal = it }
        }
    }
    Text(androidx.compose.ui.res.stringResource(com.finanplus.R.string.account_in_total_hint), style = MaterialTheme.typography.bodySmall, color = Fin.c.muted, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
    Spacer(Modifier.height(8.dp))
    PrimaryButton("Salvar") { apply(Ops.saveAccount(Repo.state.value, a?.id, name, initial, inTotal), dialogs, close) }
    if (a != null && s.accounts.size > 1) DeleteButton("Excluir conta") {
        when (val o = Ops.deleteAccount(Repo.state.value, a.id)) {
            is Outcome.Err -> dialogs.notice(o.title, o.message)
            is Outcome.Ok -> dialogs.confirm("Excluir conta", "Excluir a conta “${a.name}”?", ok = "Excluir", danger = true) { Repo.replace(o.state); close() }
        }
    }
}

// ------------------------------------------------------------------ cartão
@Composable
private fun CardEditor(s: AppState, id: String?, close: () -> Unit) {
    val dialogs = LocalDialogs.current
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val c = id?.let { s.card(it) }
    var name by rememberSaveable { mutableStateOf(c?.name ?: "") }
    var limit by rememberSaveable { mutableStateOf(c?.let { Money.input(it.limit) } ?: "") }
    var close_ by rememberSaveable { mutableStateOf((c?.close ?: 5).toString()) }
    var due by rememberSaveable { mutableStateOf((c?.due ?: 12).toString()) }
    Header(if (c == null) "Novo cartão" else "Editar cartão", "Compras feitas após o dia de fechamento entram na fatura seguinte.")
    AmountBlock("Limite", limit, { limit = it })
    Field("Nome", name, { name = it }, maxLength = 40)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Field("Fecha dia", close_, { close_ = it.filter(Char::isDigit) }, Modifier.weight(1f), keyboard = KeyboardType.Number, maxLength = 2)
        Field("Vence dia", due, { due = it.filter(Char::isDigit) }, Modifier.weight(1f), keyboard = KeyboardType.Number, maxLength = 2)
    }
    if (c != null) {
        val vault = remember { com.finanplus.data.BillPasswords.get(ctx) }
        var hasPw by remember { mutableStateOf(vault.has(c.id)) }
        val nav = com.finanplus.ui.LocalNav.current
        Spacer(Modifier.height(4.dp))
        com.finanplus.ui.components.Pill("Ler a fatura deste cartão (PDF)", Modifier.fillMaxWidth(), icon = com.finanplus.ui.components.Ico.RECEIPT) { nav.open(Sheet.BillImport(cardId = c.id)) }
        // senha do PDF da fatura lembrada só neste aparelho (FATURAS.md): a pessoa pode esquecer a qualquer momento
        if (hasPw) Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Senha do PDF da fatura lembrada neste aparelho", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = Fin.c.muted)
            com.finanplus.ui.components.Pill("Esquecer senha", danger = true) { vault.remove(c.id); hasPw = false }
        }
    }
    Spacer(Modifier.height(8.dp))
    PrimaryButton("Salvar") { apply(Ops.saveCard(Repo.state.value, c?.id, name, limit, close_, due), dialogs, close) }
    if (c != null) DeleteButton("Excluir cartão") {
        when (val o = Ops.deleteCard(Repo.state.value, c.id)) {
            is Outcome.Err -> dialogs.notice(o.title, o.message)
            is Outcome.Ok -> dialogs.confirm("Excluir cartão", "Excluir o cartão “${c.name}”?", ok = "Excluir", danger = true) {
                Repo.replace(o.state)
                com.finanplus.data.BillPasswords.get(ctx).remove(c.id)
                close()
            }
        }
    }
}

// ------------------------------------------------------------------ fatura
@Composable
private fun PayInvoiceEditor(s: AppState, cardId: String, due: LocalDate?, close: () -> Unit) {
    val dialogs = LocalDialogs.current
    val today = com.finanplus.ui.components.LocalToday.current
    val fmt = rememberMoneyFmt()
    val c = s.card(cardId)
    val status = c?.let { Finance.cardStatus(s, it, today) }
    val opened = status?.invoices.orEmpty().filter { it.open > 0 }
    val first = opened.firstOrNull { it.due == due } ?: status?.current
    if (c == null || first == null) { Header("Fatura", "Não há fatura em aberto neste cartão."); PrimaryButton("Fechar", onClick = close); return }
    var pick by rememberSaveable { mutableStateOf(first.ym.toString()) }
    val inv = opened.firstOrNull { it.ym.toString() == pick } ?: first
    var whole by rememberSaveable { mutableStateOf(true) }
    var typed by rememberSaveable { mutableStateOf("") }
    var all by rememberSaveable { mutableStateOf(false) }
    var acc by rememberSaveable { mutableStateOf(s.accounts[0].id) }
    var date by rememberSaveable { mutableStateOf<LocalDate?>(today) }
    val value = if (whole) Money.input(inv.open) else typed
    val several = opened.size > 1
    Header("Pagar fatura", if (several) c.name else "${c.name} · fatura de ${inv.ym.label()} · vence ${inv.due.br()} · em aberto ${fmt(inv.open)}")

    // qual fatura: a mais próxima ou uma dos próximos meses (ADIANTAR-FATURA.md)
    if (several) {
        PayTitle(stringResource(R.string.pay_which))
        val shown = if (all || opened.size <= PAY_SHOWN + 1) opened else opened.filterIndexed { i, o -> i < PAY_SHOWN || o.ym == inv.ym }
        Glass(padding = 6.dp) {
            Column(Modifier.selectableGroup()) { shown.forEach { o -> InvoiceChoice(o, o.ym == inv.ym) { pick = o.ym.toString() } } }
        }
        if (shown.size < opened.size) com.finanplus.ui.components.Pill(stringResource(R.string.pay_show_all, opened.size), Modifier.fillMaxWidth().padding(top = 8.dp)) { all = true }
    }

    // quanto: o que está em aberto na fatura ou um valor digitado
    PayTitle(stringResource(R.string.pay_how_much))
    com.finanplus.ui.components.SegmentedChoice(listOf(true to stringResource(R.string.pay_whole), false to stringResource(R.string.pay_other)), whole) {
        if (it != whole) { whole = it; if (!it) typed = "" }
    }
    AmountBlock("Valor pago", value, { typed = it; whole = false })

    val before = opened.filter { it.ym < inv.ym }
    if (before.isNotEmpty()) Glass(padding = 14.dp, wash = Tone.CARD.wash()) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            com.finanplus.ui.components.AppIcon(Ico.WARNING, Tone.CARD.color(), size = 20.dp, filled = true)
            Text(
                if (before.size == 1) stringResource(R.string.pay_before_one, com.finanplus.core.MonthCalendar.monthName(before[0].ym), fmt(before[0].open), com.finanplus.core.MoneyView.dm(before[0].due))
                else stringResource(R.string.pay_before_many, fmt(before.sumOf { it.open })),
                Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
    SelectField("Pago com a conta", s.accounts.map { it.id to it.name }, acc, { acc = it })
    DateField("Data do pagamento", date, { date = it })

    val cents = Money.parse(value)?.takeIf { it > 0 }
    if (cents != null) {
        val after = remember(s, inv.ym, cents, today) { Finance.payPreview(s, c, inv.ym, cents, today) }
        val month = com.finanplus.core.MonthCalendar.monthName(inv.ym)
        Glass(Modifier.padding(top = 10.dp), padding = 16.dp) {
            PayLine(stringResource(R.string.pay_leaves), cents)
            if (c.limit > 0) PayLine(stringResource(R.string.pay_limit_after), after.available, color = Fin.c.green)
            PayLine(stringResource(R.string.pay_invoice_after, month), after.open, strong = true)
        }
        Text(
            when {
                cents > inv.open -> stringResource(R.string.pay_note_over)
                after.open > 0 -> stringResource(R.string.pay_note_part, month)
                inv.closed -> stringResource(R.string.pay_note)
                else -> stringResource(R.string.pay_note_whole)
            },
            Modifier.padding(horizontal = 4.dp, vertical = 8.dp), style = MaterialTheme.typography.bodySmall, color = Fin.c.muted,
        )
    }
    Spacer(Modifier.height(8.dp))
    PrimaryButton("Registrar pagamento") { apply(Ops.payInvoice(Repo.state.value, c.id, value, acc, date, inv.ym), dialogs, close) }
}

/** Faturas mostradas de início em "Qual fatura?"; o resto abre em "Mostrar todas". */
private const val PAY_SHOWN = 3

@Composable
private fun PayTitle(text: String) =
    Text(text, Modifier.padding(start = 6.dp, top = 8.dp, bottom = 6.dp).semantics { heading() }, style = MaterialTheme.typography.titleMedium)

@Composable
private fun PayLine(label: String, value: Long, strong: Boolean = false, color: androidx.compose.ui.graphics.Color = Fin.c.text) =
    com.finanplus.ui.components.KeyValue(label, strong = strong) {
        com.finanplus.ui.components.MoneyText(value, color = color, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (strong) FontWeight.Bold else FontWeight.Medium))
    }

/** Uma fatura em "Qual fatura?": mês, vencimento e fechamento, e quanto está em aberto. */
@Composable
private fun InvoiceChoice(inv: com.finanplus.core.Invoice, on: Boolean, onPick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    val money: @Composable () -> Unit = { com.finanplus.ui.components.MoneyText(inv.open, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)) }
    val big = com.finanplus.ui.components.bigText()
    Row(
        Modifier.fillMaxWidth().clip(shape).background(if (on) Tone.CARD.wash() else androidx.compose.ui.graphics.Color.Transparent)
            .selectable(selected = on, role = Role.RadioButton, onClick = onPick).heightIn(min = 62.dp).padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RadioButton(selected = on, onClick = null, colors = androidx.compose.material3.RadioButtonDefaults.colors(selectedColor = Tone.CARD.color(), unselectedColor = Fin.c.muted))
        Column(Modifier.weight(1f)) {
            Text(monthAndYear(inv.ym), style = MaterialTheme.typography.bodyLarge, fontWeight = if (on) FontWeight.Bold else FontWeight.Medium)
            Text(
                stringResource(if (inv.closed) R.string.pay_choice_closed else R.string.pay_choice_open, com.finanplus.core.MoneyView.dm(inv.due), com.finanplus.core.MoneyView.dm(inv.closeDate)),
                style = MaterialTheme.typography.bodySmall, color = Fin.c.muted,
            )
            if (big) money()
        }
        if (!big) money()
    }
}

/** "Fevereiro de 2027" */
private fun monthAndYear(ym: java.time.YearMonth) = "${com.finanplus.core.MonthCalendar.monthName(ym).replaceFirstChar { it.uppercase() }} de ${ym.year}"

// ------------------------------------------------------------------ antecipar parcelas (ANTECIPAR.md)
@Composable
private fun AnticipateParcelsEditor(s: AppState, txId: String, close: () -> Unit) {
    val dialogs = LocalDialogs.current
    val today = LocalDate.now()
    val future = Ops.futureParcels(s, txId, today)
    val first = s.txs.firstOrNull { it.id == txId }
    val card = first?.let { s.card(it.cardId) }
    if (future.isEmpty() || first == null || card == null) {
        Header("Antecipar parcelas", "Esta compra não tem parcelas em faturas futuras para antecipar.")
        PrimaryButton("Fechar", onClick = close); return
    }
    var count by rememberSaveable { mutableStateOf(future.size) }
    var discount by rememberSaveable { mutableStateOf("") }
    val prefs = com.finanplus.data.DevicePrefs.get(androidx.compose.ui.platform.LocalContext.current)
    // lembra a última escolha neste cartão (no Nubank sai da conta na hora; na maioria dos bancos vai para a fatura)
    var payNow by rememberSaveable { mutableStateOf(first?.cardId?.let(prefs::anticipatePayNow) ?: false) }
    var acc by rememberSaveable { mutableStateOf(first?.accountId?.takeIf { id -> s.account(id) != null } ?: s.accounts[0].id) }
    val chosen = future.takeLast(count.coerceIn(1, future.size))
    val sum = chosen.sumOf { it.value }
    val off = Money.parse(discount)?.takeIf { it in 0 until sum } ?: 0L
    val name = com.finanplus.core.Debts.baseName(first.desc)
    val openYm = Finance.invoiceYm(card, today)
    Header("Antecipar parcelas", "$name · ${card.name}. Como no app do banco: as últimas parcelas vão para a fatura aberta e o desconto entra junto.")
    com.finanplus.ui.components.Giant(
        if (payNow) "Sai da conta hoje" else "Na fatura de ${openYm.label()}", sum - off,
        support = if (off > 0) "${Money.format(sum)} − ${Money.format(off)} de desconto" else null,
    )
    Spacer(Modifier.height(6.dp))
    com.finanplus.ui.components.Stepper("Parcelas a antecipar", count, 1..future.size, { count = it }) { "$it de ${future.size}" }
    val nums = chosen.map { it.parcelN }.filter { it > 0 }
    if (nums.isNotEmpty()) Text(
        "Parcelas " + (if (nums.size == 1) "${nums[0]}" else "${nums.first()} a ${nums.last()}") + " de ${first.parcelTotal} · ${Money.format(sum)}",
        style = MaterialTheme.typography.bodyMedium, color = Fin.c.muted, modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 8.dp),
    )
    MoneyField("Desconto recebido (R$)", discount, { discount = it })
    Text(
        "O app do banco mostra o desconto ao antecipar. Ele entra como estorno no cartão, na mesma categoria. Deixe em branco se não teve desconto.",
        style = MaterialTheme.typography.bodySmall, color = Fin.c.muted, modifier = Modifier.padding(start = 4.dp, top = 2.dp),
    )
    Glass(Modifier.padding(vertical = 8.dp), padding = 0.dp) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 2.dp)) {
            SwitchRow(
                "Pagar agora com o saldo da conta",
                if (payNow) "Sai da conta hoje e o limite do cartão volta." else "Fica na fatura de ${openYm.label()} e sai da conta quando você pagar a fatura.",
                payNow,
            ) { payNow = it }
        }
    }
    if (payNow && s.accounts.size > 1) SelectField("Pago com a conta", s.accounts.map { it.id to it.name }, acc, { acc = it })
    Spacer(Modifier.height(12.dp))
    PrimaryButton(if (count == 1) "Antecipar 1 parcela" else "Antecipar $count parcelas") {
        val err = Repo.commit(Ops.anticipateParcels(Repo.state.value, txId, count, discount, today, payNow, acc))
        if (err == null) { prefs.setAnticipatePayNow(card.id, payNow); close() } else dialogs.notice(err.title, err.message)
    }
}

// ------------------------------------------------------------------ recorrência
@Composable
private fun RecurringEditor(s: AppState, id: String?, close: () -> Unit) {
    val dialogs = LocalDialogs.current
    val r = id?.let { x -> s.recurring.firstOrNull { it.id == x } }
    var kind by rememberSaveable { mutableStateOf(r?.kind ?: Kind.EXPENSE) }
    var desc by rememberSaveable { mutableStateOf(r?.desc ?: "") }
    var value by rememberSaveable { mutableStateOf(r?.let { Money.input(it.value) } ?: "") }
    var day by rememberSaveable { mutableStateOf((r?.day ?: 1).toString()) }
    var category by rememberSaveable { mutableStateOf(r?.category ?: s.cats.of(kind)[0]) }
    var acc by rememberSaveable { mutableStateOf(r?.accountId ?: s.accounts[0].id) }
    var card by rememberSaveable { mutableStateOf(r?.cardId ?: "") }
    var active by rememberSaveable { mutableStateOf(r?.active ?: true) }
    var start by rememberSaveable { mutableStateOf<LocalDate?>(LocalDate.now()) }
    val cats = s.cats.of(kind).let { if (category !in it) it + category else it }
    Header(if (r == null) "Nova recorrência" else "Editar recorrência", "Cria um lançamento pendente por mês, a partir da data de início.")
    AmountBlock("Valor", value, { value = it })
    Field("Descrição", desc, { desc = it }, maxLength = 120)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SelectField("Tipo", listOf(Kind.EXPENSE to "Despesa", Kind.INCOME to "Receita"), kind, { k -> kind = k; if (category !in s.cats.of(k)) category = s.cats.of(k)[0] }, Modifier.weight(1f))
        Field("Dia do mês", day, { day = it.filter(Char::isDigit) }, Modifier.weight(1f), keyboard = KeyboardType.Number, maxLength = 2)
    }
    SelectField("Categoria", cats.map { it to it }, category, { category = it })
    SelectField("Conta", s.accounts.map { it.id to it.name }, acc, { acc = it })
    if (kind == Kind.EXPENSE && s.cards.isNotEmpty()) SelectField("Cartão (opcional)", listOf("" to "Nenhum (debita da conta)") + s.cards.map { it.id to it.name }, card, { card = it })
    if (r != null) Glass(Modifier.padding(vertical = 5.dp), padding = 0.dp) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 2.dp)) { SwitchRow("Ativa", "Pausada não gera novos lançamentos", active) { active = it } }
    }
    else DateField("Começa em", start, { start = it })
    Spacer(Modifier.height(8.dp))
    PrimaryButton("Salvar") {
        apply(Ops.saveRecurring(Repo.state.value, r?.id, kind, desc, value, day, category, acc, card, active, start, LocalDate.now()), dialogs, close)
    }
    if (r != null) DeleteButton("Excluir recorrência") {
        dialogs.confirm("Excluir recorrência", "Excluir esta recorrência? Os lançamentos já criados serão mantidos.", ok = "Excluir", danger = true) {
            Repo.replace(Ops.deleteRecurring(Repo.state.value, r.id)); close()
        }
    }
}

// ------------------------------------------------------------------ limite
@Composable
private fun LimitEditor(s: AppState, current: String?, close: () -> Unit) {
    val dialogs = LocalDialogs.current
    var cat by rememberSaveable { mutableStateOf(current ?: s.cats.expense[0]) }
    var value by rememberSaveable { mutableStateOf(current?.let { s.limits[it] }?.let { Money.input(it) } ?: "") }
    Header(if (current == null) "Novo limite" else "Editar limite", "Valor máximo mensal da categoria. Despesas pendentes do mês também contam.")
    AmountBlock("Valor mensal", value, { value = it })
    SelectField("Categoria", s.cats.expense.map { it to it }, cat, { cat = it })
    Spacer(Modifier.height(8.dp))
    PrimaryButton("Salvar") { apply(Ops.saveLimit(Repo.state.value, current, cat, value), dialogs, close) }
    if (current != null) DeleteButton("Excluir limite") {
        dialogs.confirm("Excluir limite", "Excluir o limite de “$current”?", ok = "Excluir", danger = true) { Repo.replace(Ops.deleteLimit(Repo.state.value, current)); close() }
    }
}
