// Finan+ — Copyright (C) 2026 bezkyn
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finanplus.ui.theme.Fin
import com.finanplus.ui.theme.GiantMoney

/**
 * O número da tela, solto no fundo colorido: rótulo em cima, valor gigante e apoio embaixo.
 * [extra] fica na linha do rótulo, à direita (dias que faltam, total, botão de informação).
 */
@Composable
fun Giant(
    label: String, modifier: Modifier = Modifier, support: String? = null, supportColor: Color = Fin.c.muted, centered: Boolean = false,
    extra: (@Composable () -> Unit)? = null, value: @Composable () -> Unit,
) {
    Column(modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 6.dp), horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start) {
        val title: @Composable (Modifier) -> Unit = { m ->
            Text(label, m, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp, lineHeight = 20.sp), fontWeight = FontWeight.Medium, color = Fin.c.text, textAlign = if (centered) TextAlign.Center else null)
        }
        if (extra == null) title(Modifier)
        else if (bigText()) { title(Modifier); extra() }
        else Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) { title(Modifier.weight(1f)); extra() }
        value()
        if (support != null) Text(support, Modifier.padding(top = 2.dp), style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp, lineHeight = 20.sp), color = supportColor, textAlign = if (centered) TextAlign.Center else null)
    }
}

/** [Giant] com um valor em reais, em vermelho quando é negativo. */
@Composable
fun Giant(
    label: String, value: Long, modifier: Modifier = Modifier, support: String? = null, supportColor: Color = Fin.c.muted, centered: Boolean = false,
    color: Color = if (value < 0) Fin.c.red else Fin.c.text, extra: (@Composable () -> Unit)? = null,
) = Giant(label, modifier, support, supportColor, centered, extra) { MoneyText(value, color = color, style = GiantMoney) }

/** Texto que encolhe para caber em uma linha, no lugar de um valor ("Sem desconto", "12 meses"). */
@Composable
fun GiantWord(text: String, color: Color = Fin.c.text, style: TextStyle = GiantMoney) =
    Text(text, color = color, style = if (text.length > 11) style.copy(fontSize = 38.sp) else style)

/** Valor pequeno em um bloco claro que deixa passar a cor do fundo. Dois por linha, com [TilePair]. */
@Composable
fun InsetStat(
    icon: Ico?, tint: Color, label: String, value: Long, modifier: Modifier = Modifier, prefix: String = "",
    color: Color = Fin.c.text, onClick: (() -> Unit)? = null,
) {
    val p = Fin.c
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier.clip(shape).background(p.inset).glassBorder(p, shape)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .semantics(mergeDescendants = true) {}.heightIn(min = 58.dp).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (icon != null) AppIcon(icon, tint, size = 22.dp)
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = p.muted)
            MoneyText(value, prefix = prefix, color = color, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold))
        }
    }
}

/** Anel de progresso, com o ícone do assunto (ou a porcentagem) no meio. */
@Composable
fun Ring(fraction: Float, color: Color, modifier: Modifier = Modifier, size: Dp = 52.dp, stroke: Dp = 6.dp, content: @Composable () -> Unit = {}) {
    val track = Fin.c.text.copy(alpha = if (Fin.c.dark) 0.14f else 0.12f)
    val shown = if (LocalPrivacy.current) 0f else fraction.coerceIn(0f, 1f)
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = stroke.toPx(); val s = Size(this.size.width - w, this.size.height - w); val o = Offset(w / 2, w / 2)
            drawArc(track, 0f, 360f, false, o, s, style = Stroke(w))
            if (shown > 0f) drawArc(color, -90f, 360f * shown, false, o, s, style = Stroke(w, cap = StrokeCap.Round))
        }
        content()
    }
}

/** Porcentagem ao lado dos anéis; com valores ocultos, só os pontos. */
@Composable
fun Percent(fraction: Float, modifier: Modifier = Modifier, color: Color = Fin.c.text, size: Int = 15) =
    Text(
        if (LocalPrivacy.current) "••" else "${(fraction * 100 + 0.01f).toInt()}%", modifier, color = color, maxLines = 1,
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = size.sp, lineHeight = (size * 1.33f).sp), fontWeight = FontWeight.Bold,
    )

/** Blocos de assunto que passam para o lado. Com letra muito grande, ou se todos cabem, ficam um embaixo do outro ou dividem a linha. */
@Composable
fun Carousel(items: List<@Composable (Modifier) -> Unit>) {
    when {
        items.isEmpty() -> Unit
        items.size == 1 -> items[0](Modifier.fillMaxWidth())
        bigText() -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { items.forEach { it(Modifier.fillMaxWidth()) } }
        items.size == 2 -> TilePair(items[0], items[1])
        else -> Row(
            Modifier.bleed(16.dp).horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp).height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) { items.forEach { it(Modifier.width(152.dp).fillMaxHeight()) } }
    }
}

/** Ocupa também a margem lateral da tela, para o que passa para o lado não ser cortado antes da borda. */
fun Modifier.bleed(side: Dp): Modifier = layout { m, c ->
    val extra = side.roundToPx() * 2
    val placed = m.measure(c.copy(minWidth = c.maxWidth + extra, maxWidth = c.maxWidth + extra))
    layout(c.maxWidth, placed.height) { placed.place(-extra / 2, 0) }
}
