// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.semantics.selected
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isSpecified
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finanplus.core.Cents
import com.finanplus.core.Money
import com.finanplus.ui.theme.Fin
import com.finanplus.ui.theme.FinRadius
import com.finanplus.ui.theme.FinSpace
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

val BR: Locale = Locale.forLanguageTag("pt-BR")
val DMY: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
fun LocalDate.br(): String = format(DMY)

/** Privacidade ("Ocultar valores") disponível em toda a árvore. */
val LocalPrivacy = staticCompositionLocalOf { false }

/**
 * Valor em reais que respeita "Ocultar valores". Nunca é cortado com "…": se não couber na largura
 * (tela estreita, fonte grande, valores altos), a fonte diminui aos poucos até caber (mínimo 11sp).
 */
@Composable
fun MoneyText(c: Cents, modifier: Modifier = Modifier, style: TextStyle = MaterialTheme.typography.bodyLarge, color: Color = Color.Unspecified, prefix: String = "") {
    val hide = LocalPrivacy.current
    val text = if (hide) "R$ ••••" else prefix + Money.format(c)
    val base: TextUnit = if (style.fontSize.isSpecified) style.fontSize else 16.sp
    var size by remember(text, base) { mutableStateOf(base) }
    var fits by remember(text, base) { mutableStateOf(false) }
    // largura em que o tamanho atual foi calculado: se ela aumentar (ex.: girar a tela), recomeça do tamanho normal
    var measuredAt by remember(text, base) { mutableStateOf(-1) }
    Text(
        text,
        modifier.semantics { if (hide) contentDescription = "Valor oculto" }.drawWithContent { if (fits) drawContent() },
        // algarismos de mesma largura (tnum): valores alinhados em colunas e listas
        style = style.copy(fontSize = size, fontFeatureSettings = "tnum"), color = color, maxLines = 1, softWrap = false, overflow = TextOverflow.Clip,
        onTextLayout = { r ->
            val w = r.layoutInput.constraints.maxWidth
            val grew = measuredAt in 0 until w && size.value < base.value
            measuredAt = w
            when {
                grew -> { size = base; fits = false }
                r.didOverflowWidth && size.value > 11f -> size = (size.value * 0.9f).coerceAtLeast(11f).sp
                else -> fits = true
            }
        },
    )
}

/** Gráficos e barras: desfocados quando os valores estão ocultos. */
fun Modifier.sensitive(hide: Boolean): Modifier = if (!hide) this
    else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) this.blur(10.dp) else this.alpha(0.1f)

/** Fundo com os brilhos radiais, adaptado à paleta ativa. */
@Composable
fun AppBackground(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().appBackground(Fin.c)) { content() }
}

/**
 * O desenho do fundo. Também pinta a faixa da barra de status e a tela de Ajustes: como os brilhos partem
 * do topo e dependem só da largura, os três se encaixam sem emenda.
 */
fun Modifier.appBackground(p: com.finanplus.ui.theme.Palette): Modifier = background(p.bg).drawBehind {
    if (p.glass) {
        // efeito vidro: brilhos suaves nas cores do tema (já "desfocados": gradiente radial até transparente).
        // Nos temas escuros ficam bem mais fracos; no preto puro (OLED), quase apagados.
        val k = when { !p.dark -> 1f; p.bg.luminance() < 0.01f -> 0.35f; else -> 0.55f }
        val violet = androidx.compose.ui.graphics.lerp(p.accent, p.red, 0.45f)
        fun orb(c: Color, a: Float, fx: Float, fy: Float, fr: Float) {
            val center = Offset(size.width * fx, size.height * fy)
            val r = size.width * fr
            drawCircle(Brush.radialGradient(listOf(c.copy(alpha = a * k), Color.Transparent), center, r), r, center)
        }
        orb(p.accent, 0.32f, 0.95f, 0.04f, 0.75f)
        orb(p.red, 0.13f, 0.0f, 0.24f, 0.65f)
        orb(violet, 0.20f, 1.0f, 0.48f, 0.62f)
        orb(p.green, 0.15f, 0.05f, 0.68f, 0.68f)
        orb(p.accent, 0.24f, 0.9f, 0.95f, 0.7f)
    } else {
        // dois brilhos no topo: a cor do tema à esquerda e um segundo tom à direita
        val r = size.width.coerceAtMost(620.dp.toPx())
        if (p.glowB != p.bg) drawCircle(Brush.radialGradient(listOf(p.glowB, p.glowB.copy(alpha = 0f)), Offset(size.width, 0f), r), r, Offset(size.width, 0f))
        if (p.glowA != p.bg) drawCircle(Brush.radialGradient(listOf(p.glowA, p.glowA.copy(alpha = 0f)), Offset(0f, 0f), r * 1.05f), r * 1.05f, Offset(0f, 0f))
    }
}

/** Borda dos blocos: só aparece com o efeito vidro, mais clara em cima e mais fraca embaixo (reflexo da borda do vidro). */
fun Modifier.glassBorder(p: com.finanplus.ui.theme.Palette, shape: androidx.compose.ui.graphics.Shape): Modifier =
    if (p.glass) border(1.dp, Brush.verticalGradient(listOf(p.rim, p.rim.copy(alpha = p.rim.alpha * 0.35f))), shape) else this

/** Dentro de um bloco, os controles (chips, campos, seletores) usam um fundo cinza-azulado; fora, o fundo do próprio bloco. */
val LocalInBlock = staticCompositionLocalOf { false }

/** Fundo dos controles conforme o lugar em que estão (veja [LocalInBlock]). */
@Composable
fun controlColor(): Color = if (LocalInBlock.current) Fin.c.washGray else Fin.c.surface

/** Dentro das folhas e dos diálogos os blocos são sólidos: não há brilho do fundo para deixar passar. */
@Composable
fun SheetSurface(content: @Composable () -> Unit) {
    val p = Fin.c
    androidx.compose.runtime.CompositionLocalProvider(
        com.finanplus.ui.theme.LocalPalette provides p.copy(surface = p.solid), LocalInBlock provides false, content = content,
    )
}

/** Degradê do bloco principal: do vermelho suave ao azul (ou às cores do tema pastel). Um por tela. */
@Composable
fun heroBrush(): Brush = Fin.c.let { p -> Brush.linearGradient(listOf(p.washRed, p.heroEnd)) }

/**
 * Bloco: a unidade do visual "Hoje em um relance". Cantos grandes e sem contorno.
 * [brush] pinta o bloco principal; [wash] acende um canto na cor do assunto (fatura, meta, limites…).
 */
@Composable
fun Glass(
    modifier: Modifier = Modifier, radius: Dp = FinRadius.card, padding: Dp = FinSpace.lg, onClick: (() -> Unit)? = null,
    brush: Brush? = null, wash: Color? = null, content: @Composable ColumnScope.() -> Unit,
) {
    val p = Fin.c
    val shape = RoundedCornerShape(radius)
    androidx.compose.runtime.CompositionLocalProvider(LocalInBlock provides true) {
        Column(
            modifier.fillMaxWidth().clip(shape)
                .then(if (brush != null) Modifier.background(brush, shape) else Modifier.background(p.surface, shape))
                .then(if (wash == null) Modifier else Modifier.drawBehind {
                    val r = size.width * 0.78f; val c = Offset(size.width * 1.06f, size.height * 0.45f)
                    drawCircle(Brush.radialGradient(0.22f to wash, 1f to wash.copy(alpha = 0f), center = c, radius = r), r, c)
                })
                .glassBorder(p, shape)
                .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
                .padding(padding),
            content = content,
        )
    }
}

/** Painel de linhas: um bloco só para uma lista, com um fio entre as linhas (veja [PanelRow]). */
@Composable
fun Panel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) =
    Glass(modifier, padding = 0.dp) { Column(Modifier.fillMaxWidth().padding(vertical = 4.dp), content = content) }

/**
 * Fatia de um painel comprido em uma LazyColumn: cada linha é um item, e só a primeira e a última arredondam.
 * Assim a lista continua sendo montada aos poucos, mesmo com anos de lançamentos.
 */
@Composable
fun PanelSlice(first: Boolean = false, last: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    val top = if (first) FinRadius.card else 0.dp; val bottom = if (last) FinRadius.card else 0.dp
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(top, top, bottom, bottom)).background(Fin.c.surface)
            .padding(top = if (first) 4.dp else 0.dp, bottom = if (last) 4.dp else 0.dp),
        content = content,
    )
}

/** Fio entre as linhas de um painel, alinhado ao texto quando a linha tem ícone. */
@Composable
fun RowRule(start: Dp = 18.dp) = Box(Modifier.fillMaxWidth().padding(start = start, end = 18.dp).height(1.dp).background(Fin.c.border))

/** Letra do sistema bem grande: o que ficaria lado a lado passa para baixo, em vez de ser cortado. */
@Composable
fun bigText(): Boolean = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f

/** Linha de painel: ícone em círculo, título, apoio e, à direita, valor ou seta. */
@Composable
fun PanelRow(
    title: String, modifier: Modifier = Modifier, subtitle: String? = null, icon: Ico? = null, tone: Tone = Tone.PRIMARY,
    first: Boolean = false, chevron: Boolean = false, onClick: (() -> Unit)? = null, trailing: (@Composable () -> Unit)? = null,
) {
    val p = Fin.c
    if (!first) RowRule()
    Row(
        modifier.fillMaxWidth().heightIn(min = 60.dp).then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(horizontal = 18.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (icon != null) IconTile(icon, tone.color(), tone.wash())
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = p.muted)
            if (bigText()) trailing?.invoke()
        }
        if (!bigText()) trailing?.invoke()
        if (chevron) AppIcon(Ico.NEXT, p.muted, size = 18.dp)
    }
}

/** Bloco pequeno, dois por linha: ícone e assunto em cima, valor e apoio embaixo, com a cor do assunto no canto. */
@Composable
fun Tile(
    icon: Ico, tone: Tone, title: String, modifier: Modifier = Modifier, note: String? = null, support: String? = null,
    minHeight: Dp = 116.dp, onClick: (() -> Unit)? = null, value: (@Composable () -> Unit)? = null,
) {
    val p = Fin.c
    Glass(modifier, padding = 0.dp, onClick = onClick, wash = tone.wash()) {
        Column(Modifier.fillMaxWidth().heightIn(min = minHeight).padding(horizontal = 16.dp, vertical = 15.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // as setas ficam em linha: preenchidas, viram um bloco
                AppIcon(icon, tone.color(), size = 22.dp, filled = icon != Ico.UP && icon != Ico.DOWN && icon != Ico.MOVES)
                Text(title, Modifier.weight(1f).padding(start = 8.dp, end = if (note != null) 6.dp else 0.dp), style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp), fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (note != null) Text(note, style = MaterialTheme.typography.bodySmall, color = p.muted, maxLines = 1)
            }
            Column(Modifier.padding(top = 10.dp)) {
                value?.invoke()
                if (support != null) Text(support, style = MaterialTheme.typography.bodySmall, color = p.muted, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** Dois blocos lado a lado, com a mesma altura. Com letra muito grande, um embaixo do outro. */
@Composable
fun TilePair(a: @Composable (Modifier) -> Unit, b: @Composable (Modifier) -> Unit) {
    if (androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.45f) Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { a(Modifier.fillMaxWidth()); b(Modifier.fillMaxWidth()) }
    else Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) { a(Modifier.weight(1f)); b(Modifier.weight(1f)) }
}

/** Linha "nome … valor" dentro de um bloco. */
@Composable
fun KeyValue(label: String, modifier: Modifier = Modifier, strong: Boolean = false, value: @Composable () -> Unit) {
    Row(modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f).padding(end = 12.dp), style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp), fontWeight = if (strong) FontWeight.SemiBold else FontWeight.Normal)
        value()
    }
}

/** Botões do topo das telas, juntos em uma pílula. */
@Composable
fun TopActions(modifier: Modifier = Modifier, content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    val p = Fin.c
    Row(modifier.clip(RoundedCornerShape(50)).background(p.surface).glassBorder(p, RoundedCornerShape(50)).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically, content = content)
}

/** Um botão da pílula do topo. */
@Composable
fun TopAction(icon: Ico, description: String, tint: Color = Fin.c.text, onClick: () -> Unit) {
    Box(
        Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onClick).semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) { AppIcon(icon, tint, size = 22.dp) }
}

/** Título de um grupo entre os blocos. */
@Composable
fun GroupTitle(text: String, modifier: Modifier = Modifier) =
    Text(text, modifier.padding(start = 6.dp, top = 14.dp, bottom = 6.dp).semantics { heading() }, style = MaterialTheme.typography.titleMedium)

@Composable
fun Eyebrow(text: String, modifier: Modifier = Modifier) =
    Text(text, modifier, style = MaterialTheme.typography.bodyMedium, color = Fin.c.muted)

@Composable
fun SectionHead(eyebrow: String?, title: String, action: String? = null, actionIcon: Ico? = null, onAction: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(top = FinSpace.xl, bottom = FinSpace.sm), verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f)) {
            if (eyebrow != null) Eyebrow(eyebrow)
            Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
        }
        if (action != null && onAction != null) Pill(action, icon = actionIcon, onClick = onAction)
    }
}

/** Ícone preenchido dentro de um círculo suave na cor do assunto. */
@Composable
fun IconTile(icon: Ico, tint: Color, bg: Color, size: Dp = 38.dp, iconSize: Dp = size * 0.55f) {
    Box(Modifier.size(size).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
        AppIcon(icon, tint, size = iconSize, filled = true)
    }
}

/**
 * Atalho redondo com nome embaixo (REDESENHO.md, "o mais usado na mão"): círculo de vidro com o ícone na cor
 * do significado (vermelho despesa, verde receita, azul ação). Abre as mesmas telas do menu do +.
 */
@Composable
fun ShortcutButton(icon: Ico, label: String, tint: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = Fin.c
    Column(
        modifier.widthIn(min = 72.dp).clip(RoundedCornerShape(FinRadius.field)).clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(60.dp).shadow(6.dp, CircleShape, clip = false, ambientColor = p.accent, spotColor = p.accent)
                .clip(CircleShape).background(p.surface.compositeOver(p.bg)).glassBorder(p, CircleShape),
            contentAlignment = Alignment.Center,
        ) { AppIcon(icon, tint, size = 24.dp) }
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = p.text, maxLines = 1, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

/** Botão em pílula. [icon] opcional (Phosphor) antes do texto. Área de toque de pelo menos 48dp. */
@Composable
fun Pill(text: String, modifier: Modifier = Modifier, selected: Boolean = false, danger: Boolean = false, icon: Ico? = null, onClick: () -> Unit) {
    val p = Fin.c
    val bg = when { danger -> p.washRed; selected -> p.washBlue; else -> controlColor() }
    val fg = when { danger -> p.red; selected -> p.accent; else -> p.text }
    // minimumInteractiveComponentSize reserva 48dp de altura para o toque sem mudar o desenho da pílula
    Row(
        modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(50)).background(bg).clickable(role = Role.Button, onClick = onClick)
            .semantics { if (selected) stateDescription = "selecionado" }.heightIn(min = 42.dp).padding(horizontal = 14.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) { AppIcon(icon, fg, size = 18.dp); Spacer(Modifier.width(6.dp)) }
        Text(text, color = fg, fontWeight = FontWeight.Medium, fontSize = 14.sp, letterSpacing = 0.sp, maxLines = 1)
    }
}

/** Botão principal: um por tela, em pílula, na cor de ação. Excluir vem em vermelho suave. */
@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, danger: Boolean = false, onClick: () -> Unit) {
    val p = Fin.c
    Button(
        onClick, modifier.fillMaxWidth().heightIn(min = 54.dp),
        shape = RoundedCornerShape(50),
        colors = if (danger) ButtonDefaults.buttonColors(containerColor = p.washRed, contentColor = p.red)
        else ButtonDefaults.buttonColors(containerColor = p.fab ?: p.accent, contentColor = p.onFab ?: p.onAccent),
    ) { Text(text, fontWeight = FontWeight.SemiBold, fontSize = 16.5.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center) }
}

/** Botão de dentro de um bloco ("Já paguei", "Pagar fatura"): escuro, na cor do texto. [quiet] = o secundário, claro. */
@Composable
fun BlockButton(text: String, modifier: Modifier = Modifier, icon: Ico? = null, quiet: Boolean = false, onClick: () -> Unit) {
    val p = Fin.c
    val fg = if (quiet) p.text else p.onInk
    Row(
        modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(50)).background(if (quiet) controlColor() else p.ink)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) { AppIcon(icon, fg, size = 19.dp); Spacer(Modifier.width(8.dp)) }
        Text(text, color = fg, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1)
    }
}

/** Barra de progresso simples (orçamento, metas, comparação). */
@Composable
fun Bar(fraction: Float, color: Color, modifier: Modifier = Modifier, height: Dp = 8.dp) {
    val p = Fin.c
    Box(modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(height)).background(p.track)) {
        Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).fillMaxHeight().clip(RoundedCornerShape(height)).background(color))
    }
}

// ------------------------------------------------------------------ campos
@Composable
private fun fieldColors() = controlColor().let { bg ->
    androidx.compose.material3.TextFieldDefaults.colors(
        focusedContainerColor = bg, unfocusedContainerColor = bg, disabledContainerColor = bg,
        focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent, disabledIndicatorColor = Color.Transparent,
        focusedLabelColor = Fin.c.muted, unfocusedLabelColor = Fin.c.muted, unfocusedPlaceholderColor = Fin.c.muted, focusedPlaceholderColor = Fin.c.muted,
    )
}

private val FieldShape = RoundedCornerShape(20.dp)

/** Campo em uso: contorno na cor de ação (os campos não têm contorno em repouso). */
@Composable
private fun Modifier.focusRing(source: androidx.compose.foundation.interaction.MutableInteractionSource): Modifier {
    val on by source.collectIsFocusedAsState()
    return if (on) border(2.dp, Fin.c.accent, FieldShape) else this
}

@Composable
fun Field(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier, placeholder: String = "", keyboard: KeyboardType = KeyboardType.Text, password: Boolean = false, maxLength: Int = 200) {
    val source = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    androidx.compose.material3.TextField(
        value, { onChange(it.take(maxLength)) }, modifier.fillMaxWidth().padding(vertical = 5.dp).focusRing(source),
        label = { Text(label) }, placeholder = { if (placeholder.isNotEmpty()) Text(placeholder) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        visualTransformation = if (password) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        shape = FieldShape, colors = fieldColors(), interactionSource = source,
    )
}

@Composable
fun MoneyField(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier, placeholder: String = "0,00") {
    val source = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    androidx.compose.material3.TextField(
        value,
        { v -> onChange(v.filter { it.isDigit() || it in ".,-" }.take(18)) },
        modifier.fillMaxWidth().padding(vertical = 5.dp).focusRing(source),
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle = MaterialTheme.typography.titleLarge,
        shape = FieldShape,
        colors = fieldColors(), interactionSource = source,
    )
}

/** Campo de leitura que abre algo ao tocar (data, seleção). */
@Composable
private fun TapField(label: String, value: String, modifier: Modifier, onTap: () -> Unit) {
    Box(modifier.fillMaxWidth().padding(vertical = 5.dp)) {
        androidx.compose.material3.TextField(value, {}, Modifier.fillMaxWidth(), label = { Text(label) }, readOnly = true, singleLine = true,
            trailingIcon = { AppIcon(Ico.DROPDOWN, Fin.c.muted, size = 20.dp) }, shape = FieldShape, colors = fieldColors())
        Box(Modifier.matchParentSize().clip(FieldShape).clickable(role = Role.DropdownList, onClick = onTap).semantics { contentDescription = "$label: $value" })
    }
}

/**
 * Seletor no padrão único (REDESIGN-COERENCIA.md): toque abre uma folha com as opções, a escolhida com check
 * e busca quando há muitas. Substitui os menus nativos estreitos.
 */
@Composable
fun <T> SelectField(label: String, options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        TapField(label, options.firstOrNull { it.first == selected }?.second ?: "", Modifier) { open = true }
    }
    if (open) OptionSheet(label, options, selected, onClose = { open = false }) { onSelect(it); open = false }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun <T> OptionSheet(title: String, options: List<Pair<T, String>>, selected: T?, onClose: () -> Unit, icon: ((T) -> Ico?)? = null, onPick: (T) -> Unit) {
    val p = Fin.c
    var query by remember { mutableStateOf("") }
    val shown = if (query.isBlank()) options else {
        val q = com.finanplus.core.assist.Text.fold(query)
        options.filter { com.finanplus.core.assist.Text.fold(it.second).contains(q) }
    }
    androidx.compose.material3.ModalBottomSheet(
        onDismissRequest = onClose, sheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = p.sheet, shape = SheetShape, modifier = Modifier.statusBarsPadding(),
    ) { SheetSurface {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp).semantics { heading() })
            if (options.size > 7) androidx.compose.material3.TextField(
                query, { query = it }, Modifier.fillMaxWidth().padding(bottom = 6.dp), placeholder = { Text("Buscar") }, singleLine = true,
                leadingIcon = { AppIcon(Ico.SEARCH, p.muted, size = 20.dp) }, shape = FieldShape, colors = fieldColors(),
            )
            androidx.compose.foundation.lazy.LazyColumn(Modifier.fillMaxWidth().heightIn(max = 520.dp)) {
                items(shown.size) { i ->
                    val (v, l) = shown[i]
                    val on = v == selected
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(RoundedCornerShape(18.dp))
                            .background(if (on) p.washBlue else Color.Transparent)
                            .clickable(role = Role.RadioButton) { onPick(v) }.semantics { this.selected = on }.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        icon?.invoke(v)?.let { IconTile(it, p.accent, p.washBlue); Spacer(Modifier.width(12.dp)) }
                        Text(l, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, fontWeight = if (on) FontWeight.Bold else FontWeight.Normal)
                        if (on) AppIcon(Ico.CHECK, p.accent, size = 20.dp)
                    }
                }
            }
        }
    } }
}

/** Cantos das folhas que sobem de baixo. */
val SheetShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)

/** Número pequeno (parcelas, meses): − valor + (substitui o campo de texto). */
@Composable
fun Stepper(label: String, value: Int, range: IntRange, onChange: (Int) -> Unit, modifier: Modifier = Modifier, format: (Int) -> String = { it.toString() }) {
    val p = Fin.c
    Column(modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = p.muted, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(controlColor()).padding(4.dp)
                .semantics(mergeDescendants = true) { stateDescription = format(value) },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StepButton(Ico.REMOVE, "Diminuir $label", value > range.first) { onChange(value - 1) }
            Text(format(value), Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            StepButton(Ico.ADD, "Aumentar $label", value < range.last) { onChange(value + 1) }
        }
    }
}

@Composable
private fun StepButton(icon: Ico, description: String, enabled: Boolean, onClick: () -> Unit) {
    val p = Fin.c
    Box(
        Modifier.size(48.dp).clip(CircleShape).clickable(enabled = enabled, role = Role.Button, onClick = onClick).semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) { AppIcon(icon, if (enabled) p.accent else p.disabled, size = 22.dp) }
}

/** 2–3 opções: controle segmentado (substitui os radios). */
@Composable
fun <T> SegmentedChoice(options: List<Pair<T, String>>, selected: T, modifier: Modifier = Modifier, onSelect: (T) -> Unit) {
    val p = Fin.c
    Row(modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(50)).background(controlColor()).padding(4.dp)) {
        options.forEach { (k, l) ->
            val on = k == selected
            Box(
                Modifier.weight(1f).heightIn(min = 44.dp).clip(RoundedCornerShape(50)).background(if (on) p.ink else Color.Transparent)
                    .clickable(role = Role.RadioButton) { onSelect(k) }.semantics { this.selected = on },
                contentAlignment = Alignment.Center,
            ) { Text(l, fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = if (on) p.onInk else p.muted, maxLines = 1) }
        }
    }
}

/** Ação destrutiva no padrão único: texto discreto em vermelho; quem chama confirma antes de excluir. */
@Composable
fun DangerText(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    androidx.compose.material3.TextButton(onClick = onClick, modifier = modifier.heightIn(min = 48.dp)) {
        Text(label, color = Fin.c.red, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun DateField(label: String, date: LocalDate?, onChange: (LocalDate?) -> Unit, modifier: Modifier = Modifier, allowClear: Boolean = false) {
    var open by remember { mutableStateOf(false) }
    TapField(label, date?.br() ?: "Sem data", modifier) { open = true }
    if (open) {
        val st = rememberDatePickerState(initialSelectedDateMillis = (date ?: LocalDate.now()).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
        DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = { TextButton({ st.selectedDateMillis?.let { onChange(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()) }; open = false }) { Text("OK") } },
            dismissButton = {
                Row {
                    if (allowClear) TextButton({ onChange(null); open = false }) { Text("Sem data") }
                    TextButton({ open = false }) { Text("Cancelar") }
                }
            },
        ) { DatePicker(st) }
    }
}

@Composable
fun SwitchRow(title: String, subtitle: String? = null, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        // toggleable: o TalkBack anuncia "ativado"/"desativado" (com clickable só dizia "interruptor")
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).toggleable(value = checked, role = Role.Switch, onValueChange = onChange).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Fin.c.muted)
        }
        Spacer(Modifier.padding(4.dp))
        Switch(
            checked, null,
            colors = androidx.compose.material3.SwitchDefaults.colors(
                checkedTrackColor = Fin.c.accent, checkedThumbColor = Fin.c.onAccent, uncheckedTrackColor = Fin.c.track,
                uncheckedThumbColor = if (Fin.c.dark) Fin.c.muted else Color.White, uncheckedBorderColor = Fin.c.muted.copy(alpha = 0.6f),
            ),
        )
    }
}

/** Linha de item gerenciável em Ajustes (conta, cartão, limite, categoria...). */
@Composable
fun ManageItem(title: String, subtitle: String, actions: @Composable () -> Unit) {
    val p = Fin.c
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(20.dp)).background(controlColor()).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = p.muted)
        }
        actions()
    }
}

// ------------------------------------------------------------------ diálogos
data class DialogSpec(
    val title: String,
    val message: String,
    val ok: String = "OK",
    val cancel: String? = null,
    val danger: Boolean = false,
    val input: String? = null,
    val inputLabel: String = "",
    val password: Boolean = false,
    /** senha de texto (backup criptografado): qualquer caractere, oculta */
    val secret: Boolean = false,
    val onOk: (String) -> Unit = {},
    val onCancel: () -> Unit = {},
)

/** Avisos, confirmações e perguntas com campo, no estilo do app (substitui alert/confirm/prompt). */
class Dialogs {
    var current by mutableStateOf<DialogSpec?>(null); private set
    fun notice(title: String, message: String) { current = DialogSpec(title, message) }
    fun confirm(title: String, message: String, ok: String = "Confirmar", cancel: String = "Cancelar", danger: Boolean = false, onCancel: () -> Unit = {}, onOk: () -> Unit) {
        current = DialogSpec(title, message, ok, cancel, danger, onOk = { onOk() }, onCancel = onCancel)
    }
    fun input(title: String, message: String, label: String, value: String = "", ok: String = "OK", password: Boolean = false, secret: Boolean = false, onOk: (String) -> Unit) {
        current = DialogSpec(title, message, ok, "Cancelar", input = value, inputLabel = label, password = password, secret = secret, onOk = onOk)
    }
    fun close() { current = null }
}

val LocalDialogs = staticCompositionLocalOf { Dialogs() }

@Composable
fun DialogHost(d: Dialogs) {
    val spec = d.current ?: return
    var text by remember(spec) { mutableStateOf(spec.input ?: "") }
    val p = Fin.c
    val cancel = { d.close(); spec.onCancel() }
    androidx.compose.ui.window.Dialog(onDismissRequest = cancel) {
        SheetSurface {
            // rola quando não cabe (letra grande, celular deitado)
            Column(
                Modifier.widthIn(max = 420.dp).fillMaxWidth().clip(RoundedCornerShape(30.dp)).background(p.sheet)
                    .verticalScroll(rememberScrollState()).padding(24.dp),
            ) {
                Text(spec.title, style = MaterialTheme.typography.titleLarge, color = p.text, modifier = Modifier.semantics { heading() })
                if (spec.message.isNotEmpty()) Text(spec.message, Modifier.padding(top = 10.dp), color = p.muted, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp))
                if (spec.input != null) Field(
                    spec.inputLabel, text, { v -> text = if (spec.password) v.filter { it.isDigit() } else v }, Modifier.padding(top = 10.dp),
                    keyboard = when { spec.password -> KeyboardType.NumberPassword; spec.secret -> KeyboardType.Password; else -> KeyboardType.Text },
                    password = spec.password || spec.secret, maxLength = when { spec.password -> 8; spec.secret -> 128; else -> 40 },
                )
                Spacer(Modifier.height(18.dp))
                val ok: @Composable (Modifier) -> Unit = { m ->
                    DialogButton(spec.ok, if (spec.danger) p.washRed else p.fab ?: p.accent, if (spec.danger) p.red else p.onFab ?: p.onAccent, m) { d.close(); spec.onOk(text) }
                }
                when {
                    spec.cancel == null -> ok(Modifier.fillMaxWidth())
                    // textos longos ou letra grande: um embaixo do outro, para nenhum ser cortado
                    spec.ok.length + spec.cancel.length > 24 || androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f -> {
                        ok(Modifier.fillMaxWidth()); Spacer(Modifier.height(8.dp))
                        DialogButton(spec.cancel, p.surface, p.text, Modifier.fillMaxWidth(), cancel)
                    }
                    else -> Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DialogButton(spec.cancel, p.surface, p.text, Modifier.weight(1f), cancel); ok(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogButton(text: String, bg: Color, fg: Color, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.heightIn(min = 50.dp).clip(RoundedCornerShape(50)).background(bg).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, color = fg, fontWeight = FontWeight.SemiBold, fontSize = 15.5.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center) }
}

val ContentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 120.dp)
