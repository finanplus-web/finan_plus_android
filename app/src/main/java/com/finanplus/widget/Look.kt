// Finan+ — Copyright (C) 2026 bezkyn
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.widget

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.Icon
import android.os.Build
import android.util.TypedValue
import android.widget.RemoteViews
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.DpSize
import androidx.glance.unit.ColorProvider
import com.finanplus.R
import com.finanplus.core.ThemeId
import com.finanplus.ui.components.Tone
import com.finanplus.ui.theme.Ground
import com.finanplus.ui.theme.Palette
import com.finanplus.ui.theme.paletteFor

/**
 * As cores do tema escolhido no Finan+ para os widgets. No tema automático cada cor vai em par (claro e escuro) e,
 * no Android 12 ou superior, é a tela inicial que troca de uma para a outra, sem esperar o app acordar.
 */
class Look(private val context: Context, theme: ThemeId) {
    private val auto = theme == ThemeId.AUTO
    private val night = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
    private val a = paletteFor(theme, if (auto) false else night)
    private val b = paletteFor(theme, if (auto) true else night)
    private val now = if (night) b else a

    private fun pick(p: Palette.() -> Color): ColorProvider =
        if (auto) androidx.glance.color.ColorProvider(day = a.p(), night = b.p()) else ColorProvider(a.p())

    /** cor para o que fica direto no fundo colorido ou em um bloco claro */
    fun on(p: Palette.() -> Color) = pick { onGround().p() }
    /** cor para o que fica dentro do painel da lista */
    fun plain(p: Palette.() -> Color) = pick(p)

    /** bloco claro que deixa a cor do fundo aparecer */
    val inset: Int get() = if (auto) R.drawable.widget_inset_auto else if (a.dark) R.drawable.widget_inset_dark else R.drawable.widget_inset_light
    val circle: Int get() = if (auto) R.drawable.widget_circle_auto else if (a.dark) R.drawable.widget_circle_dark else R.drawable.widget_circle_light

    /** Imagem desenhada com as cores do tema; no automático leva as duas versões. */
    private fun image(draw: (Palette) -> Bitmap): RemoteViews = RemoteViews(context.packageName, R.layout.widget_image).apply {
        if (auto && Build.VERSION.SDK_INT >= 31) setIcon(R.id.widget_image, "setImageIcon", Icon.createWithBitmap(draw(a)), Icon.createWithBitmap(draw(b)))
        else setImageViewBitmap(R.id.widget_image, draw(now))
    }

    /** O fundo do assunto, com os dois brilhos do topo (SALDO-GIGANTE.md). */
    fun ground(g: Ground, size: DpSize): RemoteViews = image { p ->
        // só degradês suaves: uma imagem pequena esticada fica igual e pesa pouco. Antes do Android 12 o sistema
        // não arredonda o widget, então a imagem sai no tamanho dele, já com os cantos.
        val round = Build.VERSION.SDK_INT < 31
        val w = if (round) size.width.value.toInt().coerceIn(64, 800) else 96
        val h = if (round) size.height.value.toInt().coerceIn(40, 800) else 96
        groundBitmap(p, g, w, h, if (round) 28f else 0f)
    }

    fun ring(pct: Int, tone: Tone): RemoteViews = image { ringBitmap(it, pct, tone) }
    fun bar(pct: Int, over: Boolean, widthDp: Float): RemoteViews = image { barBitmap(it, pct, over, widthDp) }

    /**
     * Maior letra, em sp, com que [text] cabe em [widthDp]. O widget não encolhe o texto sozinho, e um valor cortado
     * ("R$ 12.3…") enganaria. Já considera o tamanho de letra do sistema.
     */
    fun fit(text: String, widthDp: Float, max: Float, min: Float = 12f): Float {
        val dm = context.resources.displayMetrics
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Typeface.DEFAULT_BOLD }
        val room = widthDp * dm.density * 0.96f
        var sp = max
        while (sp > min) {
            paint.textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, dm)
            if (paint.measureText(text) <= room) break
            sp -= 1f
        }
        return sp.coerceAtLeast(min)
    }

    val fontScale: Float get() = context.resources.configuration.fontScale.coerceAtLeast(1f)

    companion object {
        fun ink(p: Palette, t: Tone): Color = when (t) {
            Tone.NEGATIVE -> p.red; Tone.POSITIVE -> p.green; Tone.PRIMARY -> p.accent; Tone.NEUTRAL -> p.muted; Tone.GOAL -> p.goal; Tone.CARD -> p.card
        }
        fun wash(p: Palette, t: Tone): Color = when (t) {
            Tone.NEGATIVE -> p.washRed; Tone.POSITIVE -> p.washGreen; Tone.PRIMARY -> p.washBlue; Tone.NEUTRAL -> p.washGray; Tone.GOAL -> p.washGoal; Tone.CARD -> p.washCard
        }

        private fun groundBitmap(p: Palette, g: Ground, w: Int, h: Int, radius: Float): Bitmap {
            val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val c = Canvas(out)
            val box = RectF(0f, 0f, w.toFloat(), h.toFloat())
            if (radius > 0) c.clipPath(Path().apply { addRoundRect(box, radius, radius, Path.Direction.CW) })
            val back = p.back(g)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG)
            paint.shader = LinearGradient(0f, 0f, 0f, box.bottom, back.m.toArgb(), p.bg.toArgb(), Shader.TileMode.CLAMP)
            c.drawRect(box, paint)
            fun glow(color: Color, x: Float, rx: Float, ry: Float) {
                paint.shader = RadialGradient(0f, 0f, 1f, color.toArgb(), color.copy(alpha = 0f).toArgb(), Shader.TileMode.CLAMP)
                    .apply { setLocalMatrix(Matrix().apply { setScale(rx, ry); postTranslate(x, 0f) }) }
                c.drawRect(box, paint)
            }
            glow(back.b, box.right, w * 1f, h * 0.98f)
            glow(back.a, 0f, w * 1.15f, h * 0.95f)
            return out
        }

        private fun ringBitmap(p: Palette, pct: Int, tone: Tone): Bitmap {
            val q = p.onGround()
            val z = 156
            val stroke = 18f
            val out = Bitmap.createBitmap(z, z, Bitmap.Config.ARGB_8888)
            val c = Canvas(out)
            val box = RectF(stroke / 2, stroke / 2, z - stroke / 2, z - stroke / 2)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = stroke; strokeCap = Paint.Cap.ROUND }
            paint.color = q.track.toArgb(); c.drawOval(box, paint)
            if (pct > 0) { paint.color = ink(q, tone).toArgb(); c.drawArc(box, -90f, 3.6f * pct.coerceAtMost(100), false, paint) }
            return out
        }

        private fun barBitmap(p: Palette, pct: Int, over: Boolean, widthDp: Float): Bitmap {
            val q = p.onGround()
            val k = 3f
            val w = (widthDp * k).toInt().coerceIn(24, 1200)
            val h = (8 * k).toInt()
            val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val c = Canvas(out)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            paint.color = q.track.toArgb(); c.drawRoundRect(0f, 0f, w.toFloat(), h.toFloat(), h / 2f, h / 2f, paint)
            if (pct > 0) {
                paint.color = (if (over) q.red else q.accent).toArgb()
                c.drawRoundRect(0f, 0f, (w * pct.coerceAtMost(100) / 100f).coerceAtLeast(h.toFloat()), h.toFloat(), h / 2f, h / 2f, paint)
            }
            return out
        }
    }
}
