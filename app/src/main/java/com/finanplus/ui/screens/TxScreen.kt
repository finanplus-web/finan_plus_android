// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finanplus.R
import com.finanplus.ui.components.SwitchRow
import com.finanplus.ui.components.Stepper
import com.finanplus.ui.components.SegmentedChoice
import com.finanplus.core.Words
import androidx.compose.ui.graphics.graphicsLayer
import com.finanplus.core.AmountInput
import com.finanplus.core.AppState
import com.finanplus.core.Kind
import com.finanplus.core.Ops
import com.finanplus.core.RepsMode
import com.finanplus.core.Tx
import com.finanplus.core.TxDraft
import com.finanplus.core.TxForm
import com.finanplus.data.Repo
import com.finanplus.ui.LocalTxSnackbar
import com.finanplus.ui.LocalUiScope
import com.finanplus.ui.Sheet
import com.finanplus.ui.components.AppIcon
import com.finanplus.ui.components.Field
import com.finanplus.ui.components.Glass
import com.finanplus.ui.components.Ico
import com.finanplus.ui.components.LocalDialogs
import com.finanplus.ui.components.LocalToday
import com.finanplus.ui.components.SelectField
import com.finanplus.ui.components.br
import com.finanplus.ui.theme.Fin
import com.finanplus.ui.components.BlockButton
import com.finanplus.ui.components.IconTile
import com.finanplus.ui.components.Panel
import com.finanplus.ui.components.PanelRow
import com.finanplus.ui.components.Pill
import com.finanplus.ui.components.RowRule
import com.finanplus.ui.components.Tone
import com.finanplus.ui.components.TopAction
import com.finanplus.ui.components.TopActions
import com.finanplus.ui.components.ScreenBackdrop
import com.finanplus.ui.theme.Ground
import com.finanplus.ui.theme.LocalPlain
import androidx.compose.foundation.layout.widthIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * A tela de Receita e Despesa (novo e editar) é a tela cheia abaixo. Pagamento de fatura, reserva para meta e transferência
 * continuam no formulário em folha de antes (não são "lançar uma receita ou despesa").
 */
fun usesTxScreen(s: AppState, sheet: Sheet.TxEdit): Boolean {
    val tx = sheet.id?.let { id -> s.txs.firstOrNull { it.id == id } }
    return tx == null || (!tx.isGoal && !tx.isTransfer && tx.cardPayment.isEmpty())
}

/** Cor do texto sobre um fundo colorido: branco, ou o escuro do tema quando o branco não chega a 4,5:1. */
@Composable
internal fun onFill(fill: Color): Color {
    fun contrast(a: Color, b: Color): Float { val l1 = a.luminance() + 0.05f; val l2 = b.luminance() + 0.05f; return if (l1 > l2) l1 / l2 else l2 / l1 }
    val white = Color.White
    if (contrast(white, fill) >= 4.5f) return white
    val dark = Fin.c.bg
    return if (contrast(dark, fill) >= contrast(Color.Black, fill)) dark else Color.Black
}


@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TxScreen(s: AppState, sheet: Sheet.TxEdit, close: () -> Unit) {
    val p = Fin.c
    val dialogs = LocalDialogs.current
    val today = LocalToday.current
    val tx = sheet.id?.let { id -> s.txs.firstOrNull { it.id == id } }
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val haptic = LocalHapticFeedback.current
    val snackbar = LocalTxSnackbar.current
    val uiScope = LocalUiScope.current

    // ---- estado (sobrevive a girar a tela)
    val initialKind = tx?.kind ?: sheet.kind
    val initialDate = tx?.date ?: sheet.date ?: today
    val initialAmount = tx?.let { AmountInput.fromCents(it.value) } ?: ""
    // novo: pré-seleção = última categoria usada do tipo (ou a pedida por quem abriu, ex.: Dívidas)
    val initialCategory = tx?.category ?: sheet.category
        ?: TxForm.recentCategories(s.txs, initialKind, TxForm.choices(s.cats.of(initialKind)), 1).firstOrNull() ?: ""
    val initialPaid = tx?.paid ?: Ops.defaultPaid(initialDate, today)
    val initialAccount = tx?.accountId ?: s.accounts[0].id
    // aberto por "Lançar estorno neste cartão": já no cartão e marcado como estorno (ESTORNOS.md)
    val refundCard = sheet.refundCard?.takeIf { tx == null && s.card(it) != null }
    val initialCard = refundCard ?: tx?.cardId?.ifEmpty { null } ?: s.cards.firstOrNull()?.id ?: ""
    val initialUseCard = tx?.isCard == true || refundCard != null
    val initialRefund = tx?.isRefund == true || refundCard != null
    var kind by rememberSaveable { mutableStateOf(initialKind) }
    var amount by rememberSaveable { mutableStateOf(initialAmount) }
    var category by rememberSaveable { mutableStateOf(initialCategory) }
    var date by rememberSaveable { mutableStateOf<LocalDate?>(initialDate) }
    var desc by rememberSaveable { mutableStateOf(tx?.desc ?: "") }
    var note by rememberSaveable { mutableStateOf(tx?.note ?: "") }
    var paid by rememberSaveable { mutableStateOf(initialPaid) }
    // Se a pessoa escolher a situação, mudar a data não a sobrescreve.
    var paidTouched by rememberSaveable { mutableStateOf(false) }
    var useCard by rememberSaveable { mutableStateOf(initialUseCard) }
    var accountId by rememberSaveable { mutableStateOf(initialAccount) }
    var cardId by rememberSaveable { mutableStateOf(initialCard) }
    var refund by rememberSaveable { mutableStateOf(initialRefund) }
    // fatura escolhida à mão (FATURA-DA-COMPRA.md): "" = automática; guardada como "2027-01" para sobreviver a girar a tela
    val initialInvoice = tx?.invoice?.toString() ?: ""
    var invoicePick by rememberSaveable { mutableStateOf(initialInvoice) }
    var reps by rememberSaveable { mutableStateOf(1) }
    var repsMode by rememberSaveable { mutableStateOf(RepsMode.TOTAL) }
    var recurring by rememberSaveable { mutableStateOf(false) }
    var moreOpen by rememberSaveable(sheet.id) { mutableStateOf(false) }
    var dayPicker by rememberSaveable { mutableStateOf(false) }
    var drawer by rememberSaveable { mutableStateOf(false) }
    var payPicker by rememberSaveable { mutableStateOf(false) }
    var datePicker by rememberSaveable { mutableStateOf(false) }
    val nav = com.finanplus.ui.LocalNav.current

    val dirty = kind != initialKind || amount != initialAmount || category != initialCategory || date != initialDate ||
        desc != (tx?.desc ?: "") || note != (tx?.note ?: "") || paid != initialPaid || useCard != initialUseCard || accountId != initialAccount || cardId != initialCard || refund != initialRefund || invoicePick != initialInvoice ||
        (tx == null && (reps != 1 || repsMode != RepsMode.TOTAL || recurring))
    fun leaveThen(after: () -> Unit) {
        if (dirty) dialogs.confirm("Descartar alterações?", "O que você digitou neste formulário será perdido.", ok = "Descartar", cancel = "Continuar editando", danger = true) { close(); after() }
        else { close(); after() }
    }
    val leave: () -> Unit = { leaveThen { } }
    BackHandler(onBack = leave)

    val isExpense = kind == Kind.EXPENSE
    // Cartões oculto (RECURSOS.md): "Pagar com" só oferece contas, a não ser que este lançamento já seja no cartão
    val canCard = isExpense && s.cards.isNotEmpty() && (com.finanplus.core.Features.visible(s, com.finanplus.core.Feature.CARDS) || tx?.isCard == true)
    val card = useCard && canCard
    // estorno só existe no cartão: trocar para conta ou receita desliga sem perder a escolha
    val isRefund = refund && card
    val canSave = AmountInput.isPositive(amount)
    val choices = TxForm.choices(s.cats.of(kind)).let { l ->
        val cur = TxForm.displayCategory(category)
        if (category.isNotBlank() && cur !in l) l + cur else l
    }

    val savedExpense = stringResource(R.string.tx_saved_expense)
    val savedIncome = stringResource(R.string.tx_saved_income)
    val savedRefund = stringResource(R.string.tx_saved_refund)
    val undoLabel = stringResource(R.string.cats_undo)
    fun save() {
        // sem categoria escolhida, salva em "Outros" (ou na primeira do tipo, se não houver "Outros")
        val cats = s.cats.of(kind)
        val cat = category.ifBlank { cats.firstOrNull { it == TxForm.OTHERS } ?: cats[0] }
        val draft = TxDraft(kind, desc, amount, cat, date, paid, accountId, if (card) cardId else "",
            if (isRefund) 1 else reps, repsMode, recurring && !isRefund, refund = isRefund, note = note,
            invoice = invoicePick.takeIf { it.isNotEmpty() }?.let(java.time.YearMonth::parse), invoiceSet = card && invoicePick != initialInvoice)
        val before = Repo.state.value
        val err = Repo.commit(Ops.saveTx(before, tx?.id, draft))
        if (err == null) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            val msg = if (isRefund) savedRefund else if (isExpense) savedExpense else savedIncome
            close()
            // aviso com "Desfazer": volta ao estado de antes de salvar
            uiScope?.launch {
                if (snackbar.showSnackbar(msg, actionLabel = undoLabel, withDismissAction = true) == androidx.compose.material3.SnackbarResult.ActionPerformed) Repo.replace(before)
            }
        } else dialogs.notice(err.title, err.message)
    }

    ScreenBackdrop(if (isRefund) Ground.CARD else if (isExpense) Ground.RED else Ground.GREEN, Modifier.pointerInput(Unit) { detectTapGestures { } }) {
        // dentro do fundo colorido, as cores fortes do tema
        val p = Fin.c
        Column(Modifier.align(Alignment.TopCenter).widthIn(max = 600.dp).fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()) {
            // ---- topo: título, "Ler boleto" (despesa nova) e fechar
            Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp, top = 12.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(if (tx != null) R.string.tx_title_edit else if (isRefund) R.string.tx_title_new_refund else if (isExpense) R.string.tx_title_new_expense else R.string.tx_title_new_income),
                    Modifier.weight(1f).padding(end = 8.dp).semantics { heading() },
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 27.sp, lineHeight = 33.sp), maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                TopActions {
                    if (tx == null && isExpense && !isRefund) TopAction(Ico.BARCODE, stringResource(R.string.tx_read_bill)) { leaveThen { nav.open(Sheet.BillImport()) } }
                    TopAction(Ico.CLOSE, stringResource(R.string.tx_close), onClick = leave)
                }
            }

            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // ---- Despesa / Receita (segmentado)
                KindSwitch(kind) { k ->
                    if (k != kind) {
                        kind = k
                        category = TxForm.categoryAfterKindChange(category, TxForm.choices(s.cats.of(k)))
                            .ifBlank { TxForm.recentCategories(s.txs, k, TxForm.choices(s.cats.of(k)), 1).firstOrNull() ?: "" }
                        if (k == Kind.INCOME) useCard = false
                    }
                }

                // ---- valor: o número grande, solto no fundo (rosa = saiu, verde = entrou, lilás = estorno no cartão)
                Column(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 12.dp)) {
                    Text(stringResource(if (isRefund) R.string.tx_amount_title_refund else R.string.tx_amount_title), Modifier.fillMaxWidth(), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp), fontWeight = FontWeight.Medium, color = p.muted)
                    AmountEntry(amount, { amount = it }, p.text, autoFocus = tx == null)
                    if (AmountInput.isZeroTyped(amount)) Text(
                        stringResource(R.string.tx_amount_error), style = MaterialTheme.typography.bodySmall, color = p.red, textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Erro: valor igual a zero" },
                    )
                }

                // ---- categoria: as quatro mais usadas; "Todas" abre a busca e a criação
                val chips = remember(s.txs, kind, choices, category) {
                    val recent = TxForm.recentCategories(s.txs, kind, choices, 4)
                    val base = (recent + choices).distinct().take(4)
                    val cur = TxForm.displayCategory(category)
                    if (category.isNotBlank() && cur !in base) listOf(cur) + base.take(3) else base
                }
                Glass(padding = 0.dp) {
                    Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 10.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.tx_category), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp), fontWeight = FontWeight.SemiBold)
                        Box(
                            Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(24.dp)).testTag(TxTags.ALL_CATEGORIES)
                                .clickable(role = Role.Button) { focus.clearFocus(); keyboard?.hide(); drawer = true }.padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) { Text(stringResource(R.string.tx_all_categories), color = p.accent, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium) }
                    }
                    Row(Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, bottom = 12.dp).testTag(TxTags.CATEGORY_ROW), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        chips.forEach { c ->
                            val on = category.isNotBlank() && TxForm.displayCategory(category) == c
                            CategoryTile(Words.ordinal(c), on, TxIcons.forCategory(c), Modifier.weight(1f).testTag(TxTags.chip(c))) { category = c }
                        }
                    }
                }

                // ---- o resto em um painel: conta ou cartão, data, descrição e mais opções
                val payName = if (card) s.card(cardId)?.name ?: "" else s.account(accountId)?.name ?: ""
                val payLabel = stringResource(if (isExpense) R.string.tx_pay_with else R.string.tx_receive_in)
                val invoiceYm = if (card) s.card(cardId)?.let { c -> invoicePick.takeIf { it.isNotEmpty() }?.let(java.time.YearMonth::parse) ?: date?.let { com.finanplus.core.Finance.invoiceYm(c, it) } } else null
                val status = when { isRefund -> stringResource(R.string.tx_refund_short); card -> stringResource(R.string.tx_more_card); paid -> stringResource(if (isExpense) R.string.tx_paid else R.string.tx_received); else -> stringResource(if (isExpense) R.string.tx_to_pay else R.string.tx_to_receive) }
                Panel {
                    FieldRow(
                        if (card) Ico.CARD else Ico.BANK, if (card) Tone.CARD else Tone.PRIMARY,
                        payLabel + (invoiceYm?.let { " · fatura de ${it.short()}" } ?: ""), payName, Modifier.testTag(TxTags.PAY_ROW), first = true,
                    ) { focus.clearFocus(); keyboard?.hide(); payPicker = true }
                    val d = date
                    FieldRow(
                        Ico.CALENDAR, Tone.PRIMARY,
                        if (d == null || (d != today && d != today.minusDays(1))) stringResource(R.string.tx_date) else com.finanplus.core.MonthCalendar.dayTitle(d, today),
                        when (d) { null -> "Sem data"; today -> stringResource(R.string.tx_today); today.minusDays(1) -> stringResource(R.string.tx_yesterday); else -> d.br() },
                    ) { focus.clearFocus(); keyboard?.hide(); dayPicker = true }
                    RowRule()
                    val hint = stringResource(R.string.tx_description_placeholder)
                    Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(start = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconTile(Ico.TEXT, p.muted, p.washGray)
                        TextField(
                            desc, { desc = it.take(Ops.TX_DESC_MAX) }, Modifier.weight(1f).semantics { contentDescription = hint },
                            label = { Text(stringResource(R.string.tx_description_hint)) }, placeholder = { Text(hint) }, singleLine = true,
                            colors = inlineFieldColors(),
                        )
                    }
                    val suggestions = remember(s.txs, kind) { TxForm.descriptionSuggestions(s.txs, kind) }
                    if (suggestions.isNotEmpty()) {
                        val sugLabel = stringResource(R.string.tx_description_suggestions)
                        LazyRow(
                            Modifier.fillMaxWidth().padding(bottom = 6.dp).semantics { contentDescription = sugLabel },
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) { items(suggestions) { x -> Pill(Words.ordinal(x)) { desc = x.take(Ops.TX_DESC_MAX) } } }
                    }
                    // Assistente: sugere categoria com base na descrição (como antes)
                    Box(Modifier.padding(horizontal = 18.dp)) { CategoryHint(s, kind, desc, category, enabled = tx == null || desc != tx.desc) { category = it } }
                    val parts = (if (reps > 1 && !isRefund) "${reps}x" else stringResource(R.string.tx_single)) + (if (recurring && !isRefund) " · repete todo mês" else "") + (if (note.isNotBlank()) " · com anotação" else "")
                    PanelRow(
                        stringResource(R.string.tx_more), subtitle = listOf(status, parts).filter { it.isNotBlank() }.joinToString(" · ").replaceFirstChar { it.uppercase() },
                        icon = Ico.TUNE, tone = Tone.NEUTRAL, chevron = true, onClick = { focus.clearFocus(); keyboard?.hide(); moreOpen = true },
                    )
                }
                // compra parcelada no cartão com parcelas em faturas futuras: antecipar (ANTECIPAR.md)
                if (tx != null && Ops.futureParcels(s, tx.id, today).isNotEmpty()) {
                    val nav = com.finanplus.ui.LocalNav.current
                    BlockButton(stringResource(R.string.tx_anticipate), Modifier.fillMaxWidth().testTag(TxTags.ANTICIPATE), icon = Ico.CARD, quiet = true) { nav.open(Sheet.AnticipateParcels(tx.id)) }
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
                Spacer(Modifier.height(12.dp))
            }

            // ---- Salvar: botão principal (cor primária), fixo no rodapé; desabilitado até haver valor
            Button(
                onClick = { save() }, enabled = canSave,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).heightIn(min = 56.dp).testTag(TxTags.SAVE),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = p.fab ?: LocalPlain.current.accent, contentColor = p.onFab ?: p.onAccent,
                    disabledContainerColor = p.track, disabledContentColor = p.muted,
                ),
            ) { Text(stringResource(if (isRefund) R.string.tx_save_refund else if (isExpense) R.string.tx_save_expense else R.string.tx_save_income), fontWeight = FontWeight.Medium, fontSize = 16.sp) }
        }
    }

    // ---- seletor de categoria (folha com busca e check)
    if (drawer) CategoryDrawer(
        kind = kind, choices = choices,
        current = TxForm.displayCategory(category).takeIf { category.isNotBlank() },
        onPick = { category = it; drawer = false }, onClose = { drawer = false },
        onManage = { drawer = false; leaveThen { nav.tab = com.finanplus.ui.Tab.ACCOUNTS; nav.moneyPage = PAGE_CATEGORIES } },
        // nova categoria criada aqui mesmo: entra na lista, já fica escolhida e o formulário não se perde
        onCreate = { name ->
            when (val r = Ops.addCategory(Repo.state.value, kind, name)) {
                is com.finanplus.core.Outcome.Err -> dialogs.notice(r.title, r.message)
                is com.finanplus.core.Outcome.Ok -> {
                    Repo.replace(r.state)
                    category = name.trim().take(40)
                    drawer = false
                }
            }
        },
    )
    // ---- mais opções: fatura, situação, parcelas, repetição e anotações
    if (moreOpen) androidx.compose.material3.ModalBottomSheet(
        onDismissRequest = { moreOpen = false }, sheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = p.sheet, shape = com.finanplus.ui.components.SheetShape, dragHandle = null, modifier = Modifier.statusBarsPadding(),
    ) {
        com.finanplus.ui.components.SheetSurface(if (isRefund) Ground.CARD else if (isExpense) Ground.RED else Ground.GREEN) {
            val p = Fin.c
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).imePadding().navigationBarsPadding().padding(start = 18.dp, end = 18.dp, bottom = 20.dp)) {
                Header(stringResource(R.string.tx_more), "")
                // estorno no cartão (ESTORNOS.md): valor devolvido na fatura, abate a fatura e o gasto da categoria
                if (card) SwitchRow(stringResource(R.string.tx_refund), stringResource(R.string.tx_refund_hint), refund) { refund = it }
                // em qual fatura a compra entra (FATURA-DA-COMPRA.md)
                val invCard = if (card) s.card(cardId) else null
                val invDate = date
                if (invCard != null && invDate != null) InvoicePicker(invCard, invDate, invoicePick.takeIf { it.isNotEmpty() }?.let(java.time.YearMonth::parse)) { ym ->
                    invoicePick = ym?.toString() ?: ""
                }
                if (!card) {
                    FormLabel(stringResource(if (isExpense) R.string.tx_status_expense else R.string.tx_status_income))
                    SegmentedChoice(
                        listOf(true to stringResource(if (isExpense) R.string.tx_paid_cap else R.string.tx_received_cap), false to stringResource(if (isExpense) R.string.tx_to_pay_cap else R.string.tx_to_receive_cap)),
                        paid,
                    ) { paid = it; paidTouched = true }
                }
                if (tx?.scheduledDate != null) Text(
                    "Data prevista original: ${tx.scheduledDate.br()}. Ela será restaurada se o lançamento voltar a ficar pendente.",
                    style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(top = 8.dp),
                )
                if (tx == null && !isRefund) {
                    Stepper(stringResource(R.string.tx_parcels), reps, 1..48, { reps = it }, Modifier.padding(top = 8.dp)) { if (it == 1) "À vista" else "${it}x" }
                    if (reps > 1) SegmentedChoice(
                        listOf(RepsMode.TOTAL to stringResource(R.string.tx_reps_total), RepsMode.EACH to stringResource(R.string.tx_reps_each)), repsMode,
                    ) { repsMode = it }
                    SwitchRow(stringResource(if (kind == Kind.INCOME) R.string.tx_repeat_income else R.string.tx_repeat_expense), null, recurring) { recurring = it }
                }
                // anotações (opcional): texto livre, várias linhas, fora de qualquer cálculo (ANOTACOES.md)
                val noteHint = stringResource(R.string.tx_note_placeholder)
                val noteLen = note.codePointCount(0, note.length)
                TextField(
                    note, { v -> note = if (v.codePointCount(0, v.length) <= Tx.NOTE_MAX) v else v.substring(0, v.offsetByCodePoints(0, Tx.NOTE_MAX)) },
                    Modifier.fillMaxWidth().padding(top = 10.dp).semantics { contentDescription = noteHint },
                    label = { Text(stringResource(R.string.tx_note_label)) }, placeholder = { Text(noteHint) }, minLines = 2, maxLines = 8, shape = RoundedCornerShape(20.dp),
                    colors = inlineFieldColors(Fin.c.surface),
                )
                // contador só perto do limite, como no web
                if (noteLen >= Tx.NOTE_MAX * 8 / 10) Text(
                    stringResource(R.string.tx_note_count, noteLen, Tx.NOTE_MAX),
                    Modifier.padding(start = 4.dp, top = 4.dp).semantics { liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite },
                    style = MaterialTheme.typography.bodySmall, color = p.muted,
                )
                Spacer(Modifier.height(14.dp))
                com.finanplus.ui.components.PrimaryButton("Pronto") { moreOpen = false }
            }
        }
    }
    // ---- data: hoje, ontem ou escolher no calendário
    if (dayPicker) com.finanplus.ui.components.OptionSheet(
        stringResource(R.string.tx_date), listOf(0 to stringResource(R.string.tx_today), 1 to stringResource(R.string.tx_yesterday), 2 to "Escolher no calendário"),
        when (date) { today -> 0; today.minusDays(1) -> 1; else -> 2 }, onClose = { dayPicker = false }, icon = { Ico.CALENDAR },
    ) { k ->
        dayPicker = false
        if (k == 2) datePicker = true
        else today.minusDays(k.toLong()).let { d -> date = d; if (tx == null && !paidTouched) paid = Ops.defaultPaid(d, today) }
    }
    // ---- pagar com / receber em
    if (payPicker) PayWithSheet(s, isExpense, canCard, card, cardId, accountId, onClose = { payPicker = false }) { isCard, id ->
        if (isCard) { useCard = true; cardId = id } else { useCard = false; accountId = id }
        payPicker = false
    }
    // ---- seletor de data nativo do Material
    if (datePicker) {
        val st = rememberDatePickerState(initialSelectedDateMillis = (date ?: today).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
        DatePickerDialog(
            onDismissRequest = { datePicker = false },
            confirmButton = {
                TextButton({
                    st.selectedDateMillis?.let { ms ->
                        val d = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate()
                        date = d
                        if (tx == null && !paidTouched) paid = Ops.defaultPaid(d, today)
                    }
                    datePicker = false
                }) { Text(stringResource(R.string.tx_date_ok)) }
            },
            dismissButton = { TextButton({ datePicker = false }) { Text(stringResource(R.string.tx_date_cancel)) } },
        ) { DatePicker(st) }
    }
}


/** Campo de texto sem moldura, dentro de uma linha de painel ou sobre um bloco. */
@Composable
private fun inlineFieldColors(bg: Color = Color.Transparent) = TextFieldDefaults.colors(
    focusedContainerColor = bg, unfocusedContainerColor = bg,
    focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
    focusedTextColor = Fin.c.text, unfocusedTextColor = Fin.c.text, cursorColor = Fin.c.accent,
    focusedLabelColor = Fin.c.muted, unfocusedLabelColor = Fin.c.muted,
    focusedPlaceholderColor = Fin.c.muted, unfocusedPlaceholderColor = Fin.c.muted,
)
