// Finan+ — Copyright (C) 2026 bezkyn
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.widget

import android.content.Intent
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ColumnScope
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.finanplus.MainActivity
import com.finanplus.R
import com.finanplus.core.WidgetView
import com.finanplus.ui.components.Ico
import com.finanplus.ui.components.Tone
import com.finanplus.ui.components.categoryIcon
import com.finanplus.ui.components.categoryTone
import com.finanplus.ui.screens.AppShortcuts
import com.finanplus.ui.theme.Ground

/**
 * O desenho dos widgets (WIDGETS.md). Cada um olha o espaço que tem, descontando a letra aumentada do sistema, e mostra
 * o que cabe: nada é cortado, e um widget maior ganha mais conteúdo em vez de sobrar vazio.
 */
@Composable
internal fun WidgetBody(kind: WidgetKind, v: WidgetView, k: Look, size: DpSize) {
    val w = size.width.value
    val h = size.height.value
    when (kind) {
        WidgetKind.BALANCE -> Balance(v, k, w, h)
        WidgetKind.BILLS -> Bills(v, k, w, h)
        WidgetKind.NEXT -> Next(v, k, w, h)
        WidgetKind.INVOICE -> Ringed(v, k, w, h, v.invoice, Ground.CARD, Tone.CARD, Ico.CARD, WidgetLink.Target.INVOICE, "Tudo pago", "Nenhuma fatura em aberto")
        WidgetKind.GOAL -> Ringed(v, k, w, h, v.goal, Ground.GOAL, Tone.GOAL, Ico.GOAL, WidgetLink.Target.GOAL, "Sem metas", "Crie uma em Meu dinheiro")
        WidgetKind.LIMITS -> Limits(v, k, w, h)
        WidgetKind.ADD -> Add(k, w, h)
    }
}

// ---------------- peças ----------------

@Composable
private fun Frame(k: Look, g: Ground, w: Float, h: Float, pad: Dp, link: WidgetLink?, content: @Composable ColumnScope.() -> Unit) {
    val ctx = LocalContext.current
    var root = GlanceModifier.fillMaxSize().appWidgetBackground().cornerRadius(28.dp)
    if (link != null) root = root.clickable(actionStartActivity(link.intent(ctx)))
    Box(root) {
        AndroidRemoteViews(k.ground(g, DpSize(w.dp, h.dp)), GlanceModifier.fillMaxSize())
        Column(GlanceModifier.fillMaxSize().padding(pad), content = content)
    }
}

/** Com os valores ocultos, tocar em qualquer widget leva à pergunta "Mostrar valores no widget?". */
private fun link(v: WidgetView, target: WidgetLink.Target, id: String = "") = if (v.hidden) WidgetLink(WidgetLink.Target.SHOW) else WidgetLink(target, id)

@Composable
private fun T(text: String, color: ColorProvider, sp: Float, weight: FontWeight = FontWeight.Normal, m: GlanceModifier = GlanceModifier, lines: Int = 1, align: TextAlign = TextAlign.Start) =
    Text(text, m, TextStyle(color = color, fontSize = sp.sp, fontWeight = weight, textAlign = align), lines)

/** O número do widget: encolhe até caber na largura e, com [tall], também na altura. */
@Composable
private fun Money(text: String, k: Look, room: Float, max: Float, tall: Float = Float.MAX_VALUE) =
    T(text, k.on { this.text }, k.fit(text, room, minOf(max, tall / k.fontScale / LINE).coerceAtLeast(12f)), FontWeight.Bold)

/** altura de uma linha para cada sp de letra, com folga */
private const val LINE = 1.25f

/** Altura que sobra para o número em um widget baixo, depois da margem e do rótulo de 13 sp. */
private fun under(h: Float, k: Look, pad: Float) = h - 2 * pad - 13 * LINE * k.fontScale

@Composable
private fun Glyph(@DrawableRes res: Int, color: ColorProvider, size: Dp) =
    Image(ImageProvider(res), null, GlanceModifier.size(size), colorFilter = ColorFilter.tint(color))

/** Ícone no círculo claro, sobre o fundo colorido. */
@Composable
private fun Dot(k: Look, res: Int, color: ColorProvider, size: Dp = 36.dp) =
    Box(GlanceModifier.size(size).background(ImageProvider(k.circle)), Alignment.Center) { Glyph(res, color, (size.value * 0.52f).dp) }

@Composable private fun Gap(h: Int) = Spacer(GlanceModifier.height(h.dp))
@Composable private fun Side(w: Int) = Spacer(GlanceModifier.width(w.dp))
@Composable private fun ColumnScope.Push() = Spacer(GlanceModifier.defaultWeight())

/** Seta com traço cheio não existe em Phosphor Fill: estes ficam no Regular, como no app. */
private fun res(i: Ico, filled: Boolean = true) = if (filled && i.filled != 0) i.filled else i.res

// ---------------- saldo ----------------

@Composable
private fun Balance(v: WidgetView, k: Look, w: Float, h: Float) {
    // com a letra maior cabe menos: as medidas de decisão encolhem na mesma proporção
    val eh = h / k.fontScale
    val ew = w / k.fontScale
    val open = link(v, WidgetLink.Target.HOME)
    val text = k.on { this.text }
    val soft = k.on { muted }
    when {
        eh < 104 -> Frame(k, Ground.BASE, w, h, (if (h < 76) 10 else 14).dp, open) {
            Row(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                val wide = ew >= 230
                val room = if (wide) (w - 40) * 0.6f else w - 28
                Column(GlanceModifier.defaultWeight()) {
                    val pad = if (h < 76) 10f else 14f
                    val label = under(h, k, pad) >= 13 * LINE * k.fontScale
                    if (label) T("Saldo atual", soft, 13f, FontWeight.Medium)
                    Money(v.balance, k, room, 28f, if (label) under(h, k, pad) else h - 2 * pad)
                }
                if (wide) {
                    Side(8)
                    Column(horizontalAlignment = Alignment.End) {
                        T("Previsto em ${v.monthEnd}", soft, 12f)
                        T(v.forecast, text, k.fit(v.forecast, w - 40 - room, 15f), FontWeight.Bold)
                    }
                }
            }
        }
        ew < 230 -> Frame(k, Ground.BASE, w, h, 16.dp, open) {
            if (eh >= 150) Dot(k, res(if (v.hidden) Ico.EYE_OFF else Ico.WALLET, !v.hidden), k.on { accent })
            Push()
            T("Saldo atual", soft, 13f, FontWeight.Medium)
            Money(v.balance, k, w - 32, 28f)
            Gap(4)
            if (v.hidden) T("Toque para mostrar", soft, 12f, lines = 2)
            else { T("Previsto em ${v.monthEnd}", soft, 12f); T(v.forecast, text, k.fit(v.forecast, w - 32, 14f), FontWeight.Bold) }
        }
        else -> {
            val tight = eh < 181
            val pad = if (tight) 14 else 18
            // o painel entra quando sobra altura para o título e pelo menos uma linha
            val rows = if (v.hidden) 0 else ((eh - 236) / ROW).toInt().coerceIn(0, 6)
            val panel = eh >= 236 + ROW && !v.hidden
            Frame(k, Ground.BASE, w, h, pad.dp, open) {
                Row(GlanceModifier.fillMaxWidth()) {
                    Column(GlanceModifier.defaultWeight()) {
                        T("Saldo atual", soft, 14f, FontWeight.Medium)
                        Money(v.balance, k, w - 2 * pad - (if (panel) 60 else 0), if (tight) 28f else 40f)
                        Forecast(v, k, w - 2 * pad - (if (panel) 60 else 0))
                    }
                    if (panel) AddButton(k)
                }
                if (eh >= 150) {
                    if (panel) Gap(14) else Push()
                    if (v.hidden) Hint(k, tight) else InOut(v, k, w - 2 * pad, tight)
                }
                if (panel) {
                    Push()
                    T(if (v.bills.isEmpty()) "Nenhuma conta pendente" else "Próximas contas", text, 14f, FontWeight.Bold, GlanceModifier.padding(start = 4.dp))
                    Gap(6)
                    if (v.bills.isNotEmpty()) Rows(v, k, rows, w - 2 * pad)
                }
            }
        }
    }
}

@Composable
private fun Forecast(v: WidgetView, k: Look, room: Float) {
    val label = "Previsto em ${v.monthEnd}: "
    // o valor nunca é cortado: se a linha não couber, o rótulo encurta
    val short = k.fit(label + v.forecast, room, 13f, 11f) <= 11f
    Row {
        T(if (short) "Previsto: " else label, k.on { muted }, if (short) 12f else k.fit(label + v.forecast, room, 13f, 11f))
        T(v.forecast, k.on { text }, if (short) 12f else k.fit(label + v.forecast, room, 13f, 11f), FontWeight.Bold)
    }
}

@Composable
private fun AddButton(k: Look) {
    val ctx = LocalContext.current
    Box(
        GlanceModifier.size(48.dp).background(ImageProvider(R.drawable.widget_circle), colorFilter = ColorFilter.tint(k.plain { fab ?: accent }))
            .clickable(actionStartActivity(shortcut(ctx, AppShortcuts.EXPENSE))).semantics { contentDescription = "Nova despesa" },
        Alignment.Center,
    ) { Glyph(Ico.ADD.res, k.plain { onFab ?: onAccent }, 24.dp) }
}

@Composable
private fun InOut(v: WidgetView, k: Look, room: Float, tight: Boolean) = Row(GlanceModifier.fillMaxWidth()) {
    val each = (room - 10) / 2 - 24 - 27
    Stat(k, Ico.UP, k.on { green }, "Recebidos", v.income, each, tight, GlanceModifier.defaultWeight())
    Side(10)
    Stat(k, Ico.DOWN, k.on { red }, "Gastos", v.expense, each, tight, GlanceModifier.defaultWeight())
}

@Composable
private fun Stat(k: Look, icon: Ico, color: ColorProvider, label: String, value: String, room: Float, tight: Boolean, m: GlanceModifier) =
    Row(m.background(ImageProvider(k.inset)).padding(horizontal = 12.dp, vertical = if (tight) 4.dp else 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Glyph(icon.res, color, 18.dp)
        Side(9)
        Column { T(label, k.on { muted }, 12f); T(value, k.on { text }, k.fit(value, room, 15f, 10f), FontWeight.Bold) }
    }

/** Diz por que os valores não aparecem e o que fazer. */
@Composable
private fun Hint(k: Look, tight: Boolean) = Row(
    GlanceModifier.fillMaxWidth().background(ImageProvider(k.inset)).padding(horizontal = 14.dp, vertical = if (tight) 4.dp else 9.dp), verticalAlignment = Alignment.CenterVertically,
) {
    Glyph(Ico.EYE_OFF.res, k.on { accent }, 20.dp)
    Side(10)
    Column(GlanceModifier.defaultWeight()) { T("Valores ocultos", k.on { text }, 14f, FontWeight.Medium); T("Toque para mostrar", k.on { muted }, 12f) }
    Glyph(Ico.NEXT.res, k.on { muted }, 18.dp)
}

// ---------------- contas ----------------

/** altura de uma linha da lista, sem letra aumentada */
private const val ROW = 50f

@Composable
private fun Rows(v: WidgetView, k: Look, n: Int, room: Float) {
    Column(GlanceModifier.fillMaxWidth().background(ImageProvider(R.drawable.widget_panel), colorFilter = ColorFilter.tint(k.plain { sheetBlock })).padding(horizontal = 12.dp, vertical = 3.dp)) {
        v.bills.take(n).forEach { b ->
            Row(GlanceModifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                val tone = if (b.invoice) Tone.CARD else if (b.category.isEmpty()) Tone.NEUTRAL else categoryTone(b.category)
                Box(GlanceModifier.size(34.dp).background(ImageProvider(R.drawable.widget_circle), colorFilter = ColorFilter.tint(k.plain { Look.wash(this, tone) })), Alignment.Center) {
                    Glyph(res(if (b.invoice) Ico.CARD else categoryIcon(b.category) ?: Ico.RECEIPT), k.plain { Look.ink(this, tone) }, 18.dp)
                }
                Side(10)
                Column(GlanceModifier.defaultWeight()) {
                    T(b.title, k.plain { text }, 14f, FontWeight.Medium)
                    T(b.whenShort, k.plain { if (b.overdue) red else muted }, 12f)
                }
                Side(8)
                T(b.amount, k.plain { text }, k.fit(b.amount, (room - 24) * 0.42f, 14f, 10f), FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun Bills(v: WidgetView, k: Look, w: Float, h: Float) {
    if (v.bills.isEmpty()) return Empty(k, w, h, Ground.GREEN, Ico.CHECK, "Tudo em dia", "Nenhum pagamento pendente", WidgetLink(WidgetLink.Target.BILLS))
    val eh = h / k.fontScale
    val rows = ((eh - 92) / ROW).toInt().coerceIn(0, WidgetView.MAX_ROWS)
    // sem altura para a lista, mostra a conta que vence primeiro
    if (rows == 0) return Next(v, k, w, h)
    Frame(k, Ground.RED, w, h, 16.dp, link(v, WidgetLink.Target.BILLS)) {
        Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(GlanceModifier.defaultWeight()) {
                T("Falta pagar em ${v.monthName}", k.on { muted }, 13f, FontWeight.Medium)
                Money(v.toPay, k, w - 32 - 48, 30f)
            }
            Dot(k, res(if (v.hidden) Ico.EYE_OFF else Ico.CALENDAR, !v.hidden), k.on { red }, 40.dp)
        }
        Push()
        Rows(v, k, rows, w - 32)
    }
}

@Composable
private fun Next(v: WidgetView, k: Look, w: Float, h: Float) {
    val b = v.bills.firstOrNull() ?: return Empty(k, w, h, Ground.GREEN, Ico.CHECK, "Tudo em dia", "Nenhum pagamento pendente", WidgetLink(WidgetLink.Target.BILLS))
    val eh = h / k.fontScale
    Frame(k, Ground.RED, w, h, if (eh < 90) 12.dp else 16.dp, link(v, WidgetLink.Target.BILLS)) {
        if (eh >= 130) Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Dot(k, res(if (b.invoice) Ico.CARD else categoryIcon(b.category) ?: Ico.RECEIPT), k.on { red })
            Side(6)
            T(b.whenShort, k.on { red }, 13f, FontWeight.Medium, GlanceModifier.defaultWeight(), align = TextAlign.End)
        }
        Push()
        T(if (eh >= 130) b.title else "${b.title} · ${b.whenShort}", k.on { muted }, 13f, FontWeight.Medium)
        Money(b.amount, k, w - 32, 28f, if (eh < 104) under(h, k, if (eh < 90) 12f else 16f) else Float.MAX_VALUE)
        if (eh >= 104) { Gap(2); T(if (v.hidden) "Toque para mostrar" else b.whenFull, k.on { muted }, 12f) }
        if (eh < 104) Push()
    }
}

// ---------------- fatura e meta ----------------

@Composable
private fun Ringed(v: WidgetView, k: Look, w: Float, h: Float, b: WidgetView.Block?, g: Ground, tone: Tone, icon: Ico, target: WidgetLink.Target, emptyTitle: String, emptyText: String) {
    if (b == null) return Empty(k, w, h, g, icon, emptyTitle, emptyText, WidgetLink(target))
    val eh = h / k.fontScale
    Frame(k, g, w, h, if (eh < 90) 12.dp else 16.dp, link(v, target, b.id)) {
        if (eh >= 148) Row(GlanceModifier.fillMaxWidth()) {
            Box(GlanceModifier.size(52.dp), Alignment.Center) {
                AndroidRemoteViews(k.ring(b.pct ?: 0, tone), GlanceModifier.fillMaxSize())
                Glyph(res(icon), k.on { Look.ink(this, tone) }, 20.dp)
            }
            if (b.pct != null) Column(GlanceModifier.defaultWeight(), horizontalAlignment = Alignment.End) {
                T("${b.pct}%", k.on { text }, 15f, FontWeight.Bold)
                if (tone == Tone.CARD) T("do limite", k.on { muted }, 12f)
            }
        }
        Push()
        T(b.title, k.on { muted }, 13f, FontWeight.Medium)
        Money(b.amount, k, w - 32, 26f, if (eh < 104) under(h, k, if (eh < 90) 12f else 16f) else Float.MAX_VALUE)
        if (eh >= 104) { Gap(2); T(if (v.hidden) "Toque para mostrar" else b.support, k.on { muted }, 12f) } else Push()
    }
}

// ---------------- limites ----------------

@Composable
private fun Limits(v: WidgetView, k: Look, w: Float, h: Float) {
    val l = v.limits ?: return Empty(k, w, h, Ground.BLUE, Ico.LIMIT, "Sem limites", "Crie um em Meu dinheiro", WidgetLink(WidgetLink.Target.LIMITS))
    val eh = h / k.fontScale
    val pad = if (eh < 181) 14 else 18
    val n = ((eh - 2 * pad - 60) / 25).toInt().coerceIn(0, l.rows.size)
    Frame(k, Ground.BLUE, w, h, pad.dp, link(v, WidgetLink.Target.LIMITS)) {
        T(if (l.over) "Passou neste mês" else "Livres neste mês", k.on { if (l.over) red else muted }, 13f, FontWeight.Medium)
        Money(l.free, k, w - 2 * pad, 32f, under(h, k, pad.toFloat()))
        Push()
        if (v.hidden && eh >= 130) Hint(k, eh < 181)
        // coluna própria: o Glance aceita até 10 itens em cada uma
        if (n > 0) Column(GlanceModifier.fillMaxWidth()) { l.rows.take(n).forEach { r ->
            val room = w - 2 * pad
            val name = room * 0.3f
            val value = room * 0.26f
            val bar = room - 25 - name - value - 14
            Row(GlanceModifier.fillMaxWidth().padding(top = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                Glyph(res(categoryIcon(r.category) ?: Ico.TAG), k.on { if (r.over) red else accent }, 17.dp)
                Side(8)
                T(r.category, k.on { text }, 13f, FontWeight.Medium, GlanceModifier.width(name.dp))
                Side(6)
                AndroidRemoteViews(k.bar(r.pct, r.over, bar), GlanceModifier.width(bar.dp).height(8.dp))
                Side(8)
                val left = if (r.over) "+ ${r.left}" else r.left
                T(left, k.on { if (r.over) red else text }, k.fit(left, value, 13f, 9f), FontWeight.Bold, GlanceModifier.width(value.dp), align = TextAlign.End)
            }
        } }
    }
}

// ---------------- lançar ----------------

private fun shortcut(ctx: android.content.Context, action: String) = Intent(ctx, MainActivity::class.java).setAction(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

@Composable
private fun Add(k: Look, w: Float, h: Float) {
    val ctx = LocalContext.current
    val items = listOf(
        Triple(Ico.DOWN, R.string.shortcut_expense_short, AppShortcuts.EXPENSE) to k.on { red },
        Triple(Ico.UP, R.string.shortcut_income_short, AppShortcuts.INCOME) to k.on { green },
        Triple(Ico.TRANSFER, R.string.shortcut_transfer_short, AppShortcuts.TRANSFER) to k.on { accent },
        Triple(Ico.BARCODE, R.string.widget_bill_short, AppShortcuts.BILL) to k.on { card },
    )
    val n = (w / k.fontScale / 62).toInt().coerceIn(1, 4)
    val label = h >= 52 + 18 * k.fontScale
    Frame(k, Ground.BASE, w, h, 6.dp, null) {
        Row(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            items.take(n).forEach { (item, color) ->
                val (icon, name, action) = item
                val text = ctx.getString(name)
                Column(
                    GlanceModifier.defaultWeight().clickable(actionStartActivity(shortcut(ctx, action))).semantics { contentDescription = text },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Dot(k, icon.res, color, if (h < 80) 40.dp else 44.dp)
                    if (label) T(text, k.on { this.text }, 12f, FontWeight.Medium, GlanceModifier.padding(top = 3.dp))
                }
            }
        }
    }
}

// ---------------- sem dados ----------------

@Composable
private fun Empty(k: Look, w: Float, h: Float, g: Ground, icon: Ico, title: String, text: String, link: WidgetLink) {
    val eh = h / k.fontScale
    val tone = when (g) { Ground.GREEN -> Tone.POSITIVE; Ground.CARD -> Tone.CARD; Ground.GOAL -> Tone.GOAL; else -> Tone.PRIMARY }
    Frame(k, g, w, h, if (eh < 90) 12.dp else 16.dp, link) {
        if (eh >= 120) Dot(k, res(icon, icon != Ico.CHECK), k.on { Look.ink(this, tone) })
        Push()
        T(title, k.on { this.text }, k.fit(title, w - 32, 19f), FontWeight.Bold)
        if (eh >= 64) { Gap(2); T(text, k.on { muted }, 12.5f, lines = 2) } else Push()
    }
}
