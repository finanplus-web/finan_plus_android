// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.em
import com.finanplus.R
import com.finanplus.core.AmountInput
import com.finanplus.core.AppState
import com.finanplus.core.Kind
import com.finanplus.core.TxForm
import com.finanplus.core.assist.Text as AssistText
import com.finanplus.ui.components.AppIcon
import com.finanplus.ui.components.Ico
import com.finanplus.ui.components.IconTile
import com.finanplus.ui.components.categoryIcon
import com.finanplus.ui.theme.Fin
import com.finanplus.ui.components.color
import com.finanplus.ui.components.wash

/** Tags usadas pelos testes de interface. */
internal object TxTags {
    const val AMOUNT = "tx_amount"
    const val SAVE = "tx_save"
    const val ANTICIPATE = "tx_anticipate"
    const val CATEGORY_ROW = "tx_category_row"
    const val DRAWER = "tx_drawer"
    const val CREATE_CATEGORY = "tx_create_category"
    const val NEW_CATEGORY = "tx_new_category"
    const val KIND_EXPENSE = "tx_kind_expense"
    const val KIND_INCOME = "tx_kind_income"
    const val ALL_CATEGORIES = "tx_all_categories"
    const val PAY_ROW = "tx_pay_row"
    const val INVOICE = "tx_invoice"
    fun invoice(ym: java.time.YearMonth) = "tx_invoice_$ym"
    fun cell(name: String) = "tx_cat_$name"
    fun chip(name: String) = "tx_chip_$name"
}

/** Ícones da tela de lançamento (mapeamento da proposta; o resto cai no ícone geral da categoria e, por fim, em more_horiz). */
internal object TxIcons {
    fun forCategory(category: String): Ico {
        if (category.isBlank()) return Ico.OTHER
        val c = AssistText.fold(TxForm.displayCategory(category)).trim()
        return when {
            c.startsWith("13") -> Ico.GIFTS
            c == "alimentacao" -> Ico.RESTAURANT
            c == "transporte" -> Ico.TRANSPORT
            c == "moradia" -> Ico.HOME
            c == "saude" -> Ico.HEALTH
            c == "lazer" -> Ico.GAMES
            c == "educacao" -> Ico.EDUCATION
            c == "emprestimo" || c == "emprestimos" -> Ico.BANK
            c == "cartao" -> Ico.CARD
            c == "salario" -> Ico.SALARY
            c == "investimentos" || c == "investimento" -> Ico.TREND
            c == "outros" -> Ico.OTHER
            else -> categoryIcon(category) ?: Ico.OTHER
        }
    }
}

/** Seletor Despesa | Receita (segmentado). */
@Composable
internal fun KindSwitch(kind: Kind, onChange: (Kind) -> Unit) {
    val p = Fin.c
    Row(Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(50)).background(p.surface).padding(4.dp)) {
        listOf(Kind.EXPENSE to R.string.tx_kind_expense, Kind.INCOME to R.string.tx_kind_income).forEach { (k, label) ->
            val on = k == kind
            val bg by animateColorAsState(if (on) p.ink else p.ink.copy(alpha = 0f), tween(200), label = "metade $k")
            Box(
                Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(50)).background(bg)
                    .testTag(if (k == Kind.EXPENSE) TxTags.KIND_EXPENSE else TxTags.KIND_INCOME)
                    .semantics { selected = on }
                    .clickable(role = Role.Tab) { onChange(k) },
                contentAlignment = Alignment.Center,
            ) { Text(stringResource(label), color = if (on) p.onInk else p.muted, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyLarge) }
        }
    }
}

/** Categoria em círculo com o nome embaixo, na cor da categoria. Selecionada = cor de ação. Área de toque de 48dp ou mais. */
@Composable
internal fun CategoryTile(label: String, selected: Boolean, icon: Ico?, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = Fin.c
    val tone = com.finanplus.ui.components.categoryTone(label)
    Column(
        modifier.clip(RoundedCornerShape(18.dp)).semantics { this.selected = selected }
            .clickable(role = Role.RadioButton, onClick = onClick).padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        IconTile(icon ?: Ico.OTHER, if (selected) p.onFab ?: p.onAccent else tone.color(), if (selected) p.fab ?: p.accent else tone.wash(), size = 58.dp, iconSize = 27.dp)
        Spacer(Modifier.height(7.dp))
        Text(
            label, color = if (selected) p.accent else p.text, fontSize = 12.sp, lineHeight = 15.sp, letterSpacing = 0.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

/** Rótulo pequeno de cada bloco do formulário. */
@Composable
internal fun FormLabel(text: String) =
    Text(text, Modifier.padding(top = 14.dp, bottom = 6.dp, start = 2.dp), style = MaterialTheme.typography.labelLarge, color = Fin.c.muted, fontWeight = FontWeight.SemiBold)

/** Chip do formulário: selecionado = azul suave. Área de toque de 48dp. */
@Composable
internal fun FormChip(label: String, selected: Boolean, icon: Ico?, modifier: Modifier = Modifier, trailing: Ico? = null, onClick: () -> Unit) {
    val p = Fin.c
    Box(modifier.heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
        Row(
            Modifier.clip(RoundedCornerShape(50)).background(if (selected) p.washBlue else com.finanplus.ui.components.controlColor())
                .semantics { this.selected = selected }.clickable(role = Role.RadioButton, onClick = onClick)
                .heightIn(min = 42.dp).padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) { AppIcon(icon, if (selected) p.accent else p.muted, size = 18.dp); Spacer(Modifier.width(6.dp)) }
            Text(label, color = if (selected) p.accent else p.text, style = MaterialTheme.typography.labelLarge, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium, maxLines = 1)
            if (trailing != null) { Spacer(Modifier.width(4.dp)); AppIcon(trailing, if (selected) p.accent else p.muted, size = 18.dp) }
        }
    }
}

/**
 * Valor em destaque: 60sp, "R$" menor ao lado, formatação pt-BR enquanto digita. [negative] aceita o sinal de menos.
 * Com fonte grande do sistema ou valor longo, a fonte do valor encolhe para caber na largura.
 */
@Composable
internal fun AmountEntry(amount: String, onChange: (String) -> Unit, tone: Color, autoFocus: Boolean, modifier: Modifier = Modifier, description: String? = null, negative: Boolean = false) {
    val label = description ?: stringResource(R.string.tx_amount_label)
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    var field by remember { mutableStateOf(TextFieldValue(amount, TextRange(amount.length))) }
    if (field.text != amount) field = TextFieldValue(amount, TextRange(amount.length))
    LaunchedEffect(Unit) { if (autoFocus) { runCatching { focus.requestFocus() }; keyboard?.show() } }

    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val density = LocalDensity.current
        val shown = amount.ifEmpty { "0,00" }
        // largura aproximada de um algarismo ≈ 0,6 do tamanho da fonte; reserva espaço para o "R$"
        val basePx = with(density) { 60.sp.toPx() }
        val available = with(density) { maxWidth.toPx() } * 0.78f
        val needed = (shown.length.coerceAtLeast(4)) * 0.6f * basePx
        val scale = if (needed > available) (available / needed).coerceAtLeast(0.45f) else 1f
        val size = (60f * scale).sp
        val fieldMax = maxWidth * 0.82f
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Text(stringResource(R.string.tx_currency), color = tone, fontWeight = FontWeight.Bold, fontSize = (28f * scale.coerceAtLeast(0.7f)).sp,
                modifier = Modifier.padding(end = 6.dp, top = 6.dp))
            BasicTextField(
                value = field,
                onValueChange = { v ->
                    val f = (if (negative && v.text.trimStart().startsWith("-")) "-" else "") + AmountInput.format(v.text)
                    field = TextFieldValue(f, TextRange(f.length)); onChange(f)
                },
                // só a largura do que foi digitado, para o R$ ficar encostado no número
                modifier = Modifier.focusRequester(focus).widthIn(min = 48.dp, max = fieldMax).width(androidx.compose.foundation.layout.IntrinsicSize.Min).heightIn(min = 64.dp)
                    .testTag(TxTags.AMOUNT).semantics { contentDescription = label },
                singleLine = true,
                textStyle = TextStyle(color = tone, fontSize = size, fontWeight = FontWeight.Bold, letterSpacing = (-0.03).em, textAlign = TextAlign.Start),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                cursorBrush = SolidColor(tone),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.Center) {
                        if (amount.isEmpty()) Text(stringResource(R.string.tx_amount_placeholder), color = tone.copy(alpha = 0.55f),
                            fontSize = size, fontWeight = FontWeight.Bold, letterSpacing = (-0.03).em, maxLines = 1)
                        inner()
                    }
                },
            )
        }
    }
}

/** Linha do painel do formulário: ícone em círculo, valor escolhido e, embaixo, o que ele é. */
@Composable
internal fun FieldRow(
    icon: Ico, tone: com.finanplus.ui.components.Tone, label: String, value: String,
    modifier: Modifier = Modifier, first: Boolean = false, onClick: () -> Unit,
) = com.finanplus.ui.components.PanelRow(value, modifier, subtitle = label, icon = icon, tone = tone, first = first, chevron = true, onClick = onClick)

/** Seletor de categoria (folha): busca, lista com ícone e check na escolhida e "Gerenciar categorias". */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CategoryDrawer(
    kind: Kind, choices: List<String>, current: String?, onPick: (String) -> Unit, onClose: () -> Unit, onManage: () -> Unit,
    onCreate: (String) -> Unit = {},
) {
    val p = Fin.c
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by rememberSaveable { mutableStateOf("") }
    // "Nova categoria": leva ao campo de busca, que vira o nome da categoria nova
    var creating by rememberSaveable { mutableStateOf(false) }
    val searchFocus = remember { FocusRequester() }
    val shown = TxForm.filter(choices, query)
    val closeLabel = stringResource(R.string.tx_close)
    ModalBottomSheet(onDismissRequest = onClose, sheetState = state, containerColor = Fin.c.sheet, shape = com.finanplus.ui.components.SheetShape, dragHandle = null, modifier = Modifier.statusBarsPadding().testTag(TxTags.DRAWER)) { com.finanplus.ui.components.SheetSurface(if (kind == Kind.EXPENSE) com.finanplus.ui.theme.Ground.RED else com.finanplus.ui.theme.Ground.GREEN) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(0.85f).navigationBarsPadding().padding(horizontal = 16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.tx_category), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f).semantics { heading() })
                Box(Modifier.size(48.dp).clip(RoundedCornerShape(24.dp)).clickable(role = Role.Button, onClick = onClose).semantics { contentDescription = closeLabel },
                    contentAlignment = Alignment.Center) { AppIcon(Ico.CLOSE, p.text, size = 24.dp) }
            }
            val searchLabel = stringResource(R.string.tx_drawer_search)
            val clearLabel = stringResource(R.string.tx_drawer_search_clear)
            TextField(
                query, { query = it }, Modifier.fillMaxWidth().padding(top = 4.dp).focusRequester(searchFocus).semantics { contentDescription = searchLabel },
                placeholder = { Text(if (creating) stringResource(R.string.tx_drawer_new_placeholder) else searchLabel) }, singleLine = true, shape = RoundedCornerShape(20.dp),
                leadingIcon = { AppIcon(Ico.SEARCH, p.muted, size = 22.dp) },
                trailingIcon = if (query.isEmpty()) null else ({
                    Box(Modifier.size(48.dp).clickable(role = Role.Button) { query = "" }.semantics { contentDescription = clearLabel }, contentAlignment = Alignment.Center) {
                        AppIcon(Ico.CLOSE, p.muted, size = 20.dp)
                    }
                }),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = p.surface, unfocusedContainerColor = p.surface,
                    focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = p.text, unfocusedTextColor = p.text, cursorColor = p.accent,
                    focusedPlaceholderColor = p.muted, unfocusedPlaceholderColor = p.muted,
                ),
            )
            // botão sempre visível: deixa claro que dá para criar a categoria sem sair do lançamento
            if (query.isBlank()) Row(
                Modifier.fillMaxWidth().padding(top = 10.dp).heightIn(min = 48.dp).clip(RoundedCornerShape(16.dp))
                    .testTag(TxTags.NEW_CATEGORY).clickable(role = Role.Button) { creating = true; searchFocus.requestFocus() }
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconTile(Ico.ADD, p.accent, p.washBlue, size = 38.dp, iconSize = 20.dp)
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(stringResource(R.string.tx_drawer_new), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = p.accent)
                    Text(stringResource(R.string.tx_drawer_new_sub), style = MaterialTheme.typography.bodySmall, color = p.muted)
                }
            }
            SectionLabel(stringResource(if (kind == Kind.EXPENSE) R.string.tx_drawer_expenses else R.string.tx_drawer_incomes))
            androidx.compose.foundation.lazy.LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
                // criar a categoria aqui mesmo, sem sair do lançamento (o que já foi preenchido continua): aparece quando o
                // texto da busca não bate com nenhuma categoria existente
                val typed = query.trim()
                val exists = typed.isEmpty() || choices.any { com.finanplus.core.assist.Text.fold(it) == com.finanplus.core.assist.Text.fold(typed) }
                if (!exists) item {
                    val createLabel = stringResource(R.string.tx_drawer_create, typed.take(40))
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(RoundedCornerShape(16.dp)).background(p.accent2)
                            .testTag(TxTags.CREATE_CATEGORY).clickable(role = Role.Button) { onCreate(typed) }.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconTile(Ico.ADD, p.onAccent, p.accent, size = 38.dp, iconSize = 20.dp)
                        Text(createLabel, Modifier.weight(1f).padding(start = 12.dp), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = p.accent)
                    }
                }
                if (shown.isEmpty() && exists) item { Text(stringResource(R.string.tx_drawer_empty), color = p.muted, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 16.dp)) }
                items(shown.size, key = { shown[it] }) { i ->
                    val c = shown[i]
                    val on = c == current
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(RoundedCornerShape(16.dp))
                            .background(if (on) p.washBlue else Color.Transparent)
                            .testTag(TxTags.cell(c)).semantics { selected = on }
                            .clickable(role = Role.RadioButton) { onPick(c) }.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        com.finanplus.ui.components.categoryTone(c).let { IconTile(TxIcons.forCategory(c), it.color(), it.wash()) }
                        Text(com.finanplus.core.Words.ordinal(c), Modifier.weight(1f).padding(start = 12.dp), style = MaterialTheme.typography.bodyLarge, fontWeight = if (on) FontWeight.Bold else FontWeight.Normal)
                        if (on) AppIcon(Ico.CHECK, p.accent, size = 22.dp, description = "Selecionada")
                    }
                }
                item {
                    Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                        androidx.compose.material3.TextButton(onClick = onManage, Modifier.heightIn(min = 48.dp)) {
                            Text(stringResource(R.string.tx_manage_categories), color = p.accent, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    } }
}

@Composable
private fun SectionLabel(text: String) =
    Text(text, Modifier.padding(top = 10.dp, bottom = 2.dp).semantics { heading() }, style = MaterialTheme.typography.titleSmall, color = Fin.c.muted)

/** "Pagar com" (contas e cartões) ou "Receber em" (contas), com os cadastros que já existem. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PayWithSheet(
    s: AppState, isExpense: Boolean, canCard: Boolean, card: Boolean, cardId: String, accountId: String,
    onClose: () -> Unit, onPick: (isCard: Boolean, id: String) -> Unit,
) {
    val p = Fin.c
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onClose, sheetState = state, containerColor = Fin.c.sheet, shape = com.finanplus.ui.components.SheetShape, dragHandle = null) {
        com.finanplus.ui.components.SheetSurface(com.finanplus.ui.theme.Ground.BLUE) { Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(start = 18.dp, end = 18.dp, bottom = 20.dp)) {
            Text(stringResource(if (isExpense) R.string.tx_pay_with else R.string.tx_receive_in), style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp).semantics { heading() })
            if (isExpense && canCard) com.finanplus.ui.components.GroupTitle(stringResource(R.string.tx_pay_accounts))
            val hide = com.finanplus.ui.components.LocalPrivacy.current
            fun money(v: Long) = if (hide) "R$ ••••" else com.finanplus.core.Money.format(v)
            com.finanplus.ui.components.Panel {
                s.accounts.forEachIndexed { i, a -> PickRow(Ico.BANK, com.finanplus.ui.components.Tone.PRIMARY, a.name, money(com.finanplus.core.Finance.accountBalance(s, a)), i == 0, !card && a.id == accountId) { onPick(false, a.id) } }
            }
            if (canCard) {
                com.finanplus.ui.components.GroupTitle(stringResource(R.string.tx_pay_cards))
                val today = com.finanplus.ui.components.LocalToday.current
                com.finanplus.ui.components.Panel {
                    s.cards.forEachIndexed { i, c ->
                        val r = com.finanplus.core.MoneyView.cardRow(s, c, today)
                        PickRow(Ico.CARD, com.finanplus.ui.components.Tone.CARD, c.name, "disponível ${money(r.available)}", i == 0, card && c.id == cardId) { onPick(true, c.id) }
                    }
                }
            }
        } }
    }
}

@Composable
private fun PickRow(icon: Ico, tone: com.finanplus.ui.components.Tone, name: String, support: String, first: Boolean, on: Boolean, onClick: () -> Unit) =
    com.finanplus.ui.components.PanelRow(
        name, Modifier.semantics { selected = on }, subtitle = support, icon = icon, tone = tone, first = first, onClick = onClick,
        trailing = if (on) ({ AppIcon(Ico.CHECK_CIRCLE, Fin.c.accent, size = 24.dp, filled = true, description = "Selecionado") }) else null,
    )

/** "dez/2026" */
internal fun java.time.YearMonth.short(): String =
    format(java.time.format.DateTimeFormatter.ofPattern("MMM/yyyy", java.util.Locale.forLanguageTag("pt-BR"))).replace(".", "")

/**
 * Fatura da compra no cartão (FATURA-DA-COMPRA.md): a anterior, a da data (automática) e a seguinte.
 * [picked] null = automática. Com uma escolha à mão, um aviso diz qual seria pela data.
 */
@Composable
internal fun InvoicePicker(card: com.finanplus.core.Card, date: java.time.LocalDate, picked: java.time.YearMonth?, onPick: (java.time.YearMonth?) -> Unit) {
    val p = Fin.c
    val auto = com.finanplus.core.Finance.invoiceYm(card, date)
    val current = picked ?: auto
    val options = (listOf(auto.minusMonths(1), auto, auto.plusMonths(1)) + listOfNotNull(picked)).distinct().sorted()
    Row(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("Fatura", Modifier.weight(1f).padding(start = 2.dp), style = MaterialTheme.typography.labelLarge, color = p.muted, fontWeight = FontWeight.SemiBold)
        if (picked != null) Text(
            "Usar automático", color = p.accent, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable(role = Role.Button) { onPick(null) }.padding(horizontal = 6.dp, vertical = 12.dp),
        )
    }
    Row(Modifier.fillMaxWidth().testTag(TxTags.INVOICE), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { ym ->
            val on = ym == current
            val due = com.finanplus.core.Finance.invoiceDue(card, ym)
            Column(
                Modifier.weight(1f).heightIn(min = 60.dp).clip(RoundedCornerShape(18.dp))
                    .background(if (on) p.washBlue else com.finanplus.ui.components.controlColor())
                    .clickable(role = Role.RadioButton) { onPick(if (ym == auto) null else ym) }
                    .semantics { selected = on }.testTag(TxTags.invoice(ym)).padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(ym.short(), fontWeight = FontWeight.SemiBold, color = if (on) p.accent else p.text, maxLines = 1)
                Text("vence ${due.dayOfMonth.toString().padStart(2, '0')}/${due.monthValue.toString().padStart(2, '0')}", style = MaterialTheme.typography.bodySmall, color = p.muted, maxLines = 1)
            }
        }
    }
    Text(
        if (picked == null) "Automática: pela data da compra e o fechamento no dia ${card.close}. Se o banco colocou a compra em outra fatura, toque nela."
        else "Pela data, entraria na fatura de ${auto.short()}. O Finan+ vai manter a de ${picked.short()}.",
        style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(start = 2.dp, top = 6.dp),
    )
}
