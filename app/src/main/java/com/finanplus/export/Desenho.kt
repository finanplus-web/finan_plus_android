// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import androidx.annotation.DrawableRes
import com.finanplus.ui.components.Tone
import java.io.OutputStream

/**
 * O que as exportações têm em comum (relatório, comprovante e imagem), no visual do app (docs/design/EXPORTACOES.md):
 * cores do tema Claro, fundo colorido no topo, número gigante, blocos claros e painéis.
 *
 * As cores são fixas de propósito: o arquivo sai igual em qualquer tema, pronto para tela e papel.
 * As medidas são em px de 1/96 de polegada, e a folha A4 tem 794 × 1123.
 */
internal object Cor {
    const val TEXT = 0xFF182238.toInt()
    const val MUTED = 0xFF56607A.toInt()
    /** apoio escrito direto sobre o fundo colorido */
    const val SOFT = 0xFF434C66.toInt()
    const val ACCENT = 0xFF3A5FC8.toInt()
    const val GREEN = 0xFF1B7351.toInt()
    const val GREEN_STRONG = 0xFF125A3E.toInt()
    const val RED = 0xFFAD374C.toInt()
    const val RED_STRONG = 0xFF96243A.toInt()
    const val GOAL = 0xFFA44F08.toInt()
    const val WASH_BLUE = 0xFFDBE5FE.toInt()
    const val WASH_GREEN = 0xFFD6EFE2.toInt()
    const val WASH_RED = 0xFFFBE1E5.toInt()
    const val WASH_GOAL = 0xFFF9E7CA.toInt()
    const val WASH_CARD = 0xFFE6DCFB.toInt()
    const val PANEL = 0xFFF4F6FC.toInt()
    const val BG = 0xFFF1F4FB.toInt()
    const val TRACK = 0xFFDFE5F1.toInt()
    const val WHITE = 0xFFFFFFFF.toInt()
    const val LINE = 0x1A182238
    const val TRACK_ON = 0x1F182238
    /** bloco claro que deixa a cor do fundo aparecer */
    const val INSET = 0xA8FFFFFF.toInt()

    /** fundos do topo: os mesmos do Início e das telas verdes do app (Palette.back) */
    val HOME = intArrayOf(0xFFB9CCFF.toInt(), 0xFFFFC4D0.toInt(), 0xFFDCCFFB.toInt())
    val SHARED = intArrayOf(0xFFB4E6CB.toInt(), 0xFFC4DDFF.toInt(), 0xFFD0EEDF.toInt())

    fun of(t: Tone): Int = when (t) {
        Tone.PRIMARY -> ACCENT; Tone.POSITIVE -> GREEN; Tone.NEGATIVE -> RED
        Tone.GOAL -> GOAL; Tone.CARD -> 0xFF7446D0.toInt(); Tone.NEUTRAL -> MUTED
    }

    fun wash(t: Tone): Int = when (t) {
        Tone.PRIMARY -> WASH_BLUE; Tone.POSITIVE -> WASH_GREEN; Tone.NEGATIVE -> WASH_RED
        Tone.GOAL -> WASH_GOAL; Tone.CARD -> WASH_CARD; Tone.NEUTRAL -> 0xFFE4E9F3.toInt()
    }
}

/** Desenha em [c]; com null, só mede (serve para contar páginas e calcular a altura da imagem). */
internal class Ink(val ctx: Context, val c: Canvas?) {
    enum class Align { LEFT, CENTER, RIGHT }

    /** Paint novo a cada texto: reaproveitar um só deixava o alinhamento de um "vazar" para o seguinte. */
    private fun paint(z: Float, w: Int, color: Int = Cor.TEXT) =
        Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG or Paint.LINEAR_TEXT_FLAG).apply {
            textSize = z; typeface = face(w); this.color = color
            if (z >= 50f) letterSpacing = -0.03f
        }

    /** A fonte do app no peso pedido (antes do Android 9 não há pesos intermediários pelo número). */
    private fun face(w: Int): Typeface = when {
        w <= 400 -> Typeface.DEFAULT
        Build.VERSION.SDK_INT >= 28 -> Typeface.create(Typeface.DEFAULT, w, false)
        w < 700 -> Typeface.create("sans-serif-medium", Typeface.NORMAL)
        else -> Typeface.DEFAULT_BOLD
    }

    private fun fill(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; style = Paint.Style.FILL }

    fun width(t: String, z: Float, w: Int = 400) = paint(z, w).measureText(t)

    /** Corta com "…" para caber em [max]. */
    fun fit(t: String, max: Float, z: Float, w: Int = 400): String {
        val p = paint(z, w)
        if (p.measureText(t) <= max) return t
        var s = t
        while (s.isNotEmpty() && p.measureText("$s…") > max) s = s.dropLast(1)
        return s.trimEnd() + "…"
    }

    /** Tamanho em que [t] cabe em [max]: para valores, que nunca podem ser cortados. */
    fun fitSize(t: String, max: Float, z: Float, w: Int): Float {
        val real = width(t, z, w)
        return if (real <= max) z else z * max / real * 0.99f
    }

    /** Quebra em linhas; a última de [maxLines] leva "…" se ainda sobrar texto. */
    fun wrap(t: String, max: Float, z: Float, w: Int = 400, maxLines: Int = Int.MAX_VALUE): List<String> {
        val lines = ArrayList<String>()
        for (para in t.split('\n')) {
            var cur = ""
            for (word in para.split(' ')) {
                val next = if (cur.isEmpty()) word else "$cur $word"
                if (width(next, z, w) <= max || cur.isEmpty()) cur = next else { lines += cur; cur = word }
            }
            lines += cur
        }
        val shown = if (lines.size <= maxLines) lines else lines.take(maxLines - 1) + lines.drop(maxLines - 1).joinToString(" ")
        return shown.map { fit(it, max, z, w) } // palavra sozinha maior que a linha também é cortada
    }

    /** Uma linha de texto com o topo em [top]. Devolve a altura da linha. */
    fun text(t: String, x: Float, top: Float, z: Float, w: Int = 400, color: Int = Cor.TEXT, align: Align = Align.LEFT, max: Float = 0f): Float {
        val big = z >= 29f
        c?.let {
            val s = if (max > 0f) fit(t, max, z, w) else t
            val p = paint(z, w, color)
            p.textAlign = when (align) { Align.LEFT -> Paint.Align.LEFT; Align.CENTER -> Paint.Align.CENTER; Align.RIGHT -> Paint.Align.RIGHT }
            it.drawText(s, x, top + z * if (big) 0.91f else 1.02f, p)
        }
        return z * if (big) 1.14f else 1.35f
    }

    /** Valor: diminui para caber em [max], sem cortar. A base continua a mesma do tamanho cheio. */
    fun value(t: String, x: Float, top: Float, z: Float, max: Float, color: Int = Cor.TEXT, w: Int = 700, align: Align = Align.LEFT): Float {
        val k = fitSize(t, max, z, w)
        val base = top + z * if (z >= 29f) 0.91f else 1.02f
        text(t, x, base - k * if (k >= 29f) 0.91f else 1.02f, k, w, color, align)
        return z * if (z >= 29f) 1.14f else 1.35f
    }

    fun rect(x: Float, top: Float, w: Float, h: Float, r: Float, color: Int) {
        c?.drawRoundRect(RectF(x, top, x + w, top + h), r, r, fill(color))
    }

    fun line(x0: Float, x1: Float, y: Float, w: Float = 1f) {
        c?.drawLine(x0, y, x1, y, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Cor.LINE; strokeWidth = w; style = Paint.Style.STROKE })
    }

    /** [f] de 0 a 1. */
    fun bar(x: Float, top: Float, w: Float, h: Float, f: Float, color: Int, track: Int = Cor.TRACK) {
        rect(x, top, w, h, h / 2, track)
        if (f > 0f) rect(x, top, maxOf(h, w * f.coerceAtMost(1f)), h, h / 2, color)
    }

    fun ring(cx: Float, cy: Float, size: Float, stroke: Float, f: Float, color: Int, track: Int = Cor.TRACK_ON) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = stroke; this.color = track }
        val r = (size - stroke) / 2
        c?.drawCircle(cx, cy, r, p)
        if (f <= 0f) return
        p.color = color; p.strokeCap = Paint.Cap.ROUND
        if (f >= 1f) c?.drawCircle(cx, cy, r, p) else c?.drawArc(RectF(cx - r, cy - r, cx + r, cy + r), -90f, 360f * f, false, p)
    }

    /** Ícone do app como traçado, para o PDF não guardar uma imagem borrada. */
    fun icon(@DrawableRes res: Int, cx: Float, cy: Float, size: Float, color: Int) {
        val c = c ?: return
        c.save()
        c.translate(cx - size / 2, cy - size / 2)
        c.scale(size / ICON_BOX, size / ICON_BOX)
        for (p in iconPaths(ctx, res)) c.drawPath(p, fill(color))
        c.restore()
    }

    /** Círculo com o ícone dentro. */
    fun dot(@DrawableRes res: Int, x: Float, top: Float, size: Float, color: Int, wash: Int) {
        rect(x, top, size, size, size / 2, wash)
        icon(res, x + size / 2, top + size / 2, size * 0.52f, color)
    }

    /** Círculo com a inicial da pessoa. */
    fun initial(name: String, cx: Float, cy: Float, size: Float, color: Int, wash: Int) {
        rect(cx - size / 2, cy - size / 2, size, size, size / 2, wash)
        val z = size * 0.46f
        // letra maiúscula: a metade da altura dela é perto de 0,36 do tamanho
        val base = cy + z * 0.36f
        text(name.trim().take(1).uppercase().ifEmpty { "?" }, cx, base - z * if (z >= 29f) 0.91f else 1.02f, z, 700, color, Align.CENTER)
    }

    fun logo(x: Float, top: Float, size: Float) { c?.let { drawAppIcon(ctx, it, RectF(x, top, x + size, top + size)) } }

    /** Etiqueta em pílula com a borda direita em [right], centralizada em [cy]. Devolve a largura. */
    fun chip(t: String, right: Float, cy: Float, z: Float, color: Int, wash: Int): Float {
        val w = width(t, z, 500) + z * 1.7f
        val h = z * 1.75f
        rect(right - w, cy - h / 2, w, h, h / 2, wash)
        text(t, right - w / 2, cy - z * 0.675f, z, 500, color, Align.CENTER)
        return w
    }

    /** Fundo do topo: as três cores de um assunto, descendo até [end]. */
    fun backdrop(w: Float, h: Float, colors: IntArray, end: Int) {
        val c = c ?: return
        val r = RectF(0f, 0f, w, h)
        fun paint(s: Shader) = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG).apply { shader = s }
        fun glow(cx: Float, rx: Float, ry: Float, color: Int) = RadialGradient(0f, 0f, rx, color, color and 0x00FFFFFF, Shader.TileMode.CLAMP).apply {
            setLocalMatrix(Matrix().apply { setScale(1f, ry / rx); postTranslate(cx, 0f) })
        }
        c.drawRect(r, paint(LinearGradient(0f, 0f, 0f, h, colors[2], end, Shader.TileMode.CLAMP)))
        c.drawRect(r, paint(glow(w, w, h * 0.97f, colors[1])))
        c.drawRect(r, paint(glow(0f, w * 1.15f, h * 0.96f, colors[0])))
    }

    companion object { private const val ICON_BOX = 256f }
}

/** De onde saem as folhas: do PdfDocument, de lugar nenhum (contagem) ou de imagens (testes). */
internal interface Sheets {
    /** abre a folha [n] (a partir de 1); null = só medir */
    fun start(n: Int): Canvas?
    fun finish() {}

    object Count : Sheets { override fun start(n: Int): Canvas? = null }
}

/**
 * Caneta das folhas A4: abre páginas, repete o cabeçalho curto e o rodapé e quebra os painéis que não cabem.
 * O desenho roda duas vezes: a primeira só conta as páginas, para o rodapé "Página n de N".
 */
internal class PdfPen(private val ctx: Context, private val sheets: Sheets, private val total: Int, private val footer: String, private val title: String, private val right: String) {
    var pages = 0; private set
    var y = 0f
    lateinit var ink: Ink; private set
    private var top = 0f

    fun newPage() {
        close()
        pages++
        val c = sheets.start(pages)
        c?.scale(PT, PT)
        ink = Ink(ctx, c)
        y = 40f
        if (pages > 1) {
            ink.logo(M, 40f, 24f)
            ink.text("Finan+", M + 32, 42.5f, 14f, 700)
            ink.text(right, W - M, 42.5f, 14f, color = Cor.MUTED, align = Ink.Align.RIGHT)
            val x = M + 40 + ink.width("Finan+", 14f, 700)
            ink.text(title, x, 42.5f, 14f, color = Cor.MUTED, max = W - M - x - 16 - ink.width(right, 14f))
            y = 86f
        }
        top = y
    }

    private fun close() {
        if (pages == 0) return
        ink.text(footer, M, H - 48, 12f, color = Cor.MUTED)
        ink.text("Página $pages de ${if (total > 0) total else pages}", W - M, H - 48, 12f, 500, Cor.MUTED, Ink.Align.RIGHT)
        sheets.finish()
    }

    fun finish() = close()

    /** Garante [h] livres; senão, começa outra página. */
    fun need(h: Float) { if (y + h > BOTTOM && y > top) newPage() }

    /** Título de seção; [keep] é o que precisa caber junto, para ele não ficar sozinho no pé da página. */
    fun section(t: String, sub: String = "", keep: Float = 90f) {
        need(60f + keep)
        if (y > top) y += 12f
        y += ink.text(t, M + 4, y, 21f, 700)
        if (sub.isNotEmpty()) for (l in ink.wrap(sub, CW - 8, 13f)) y += ink.text(l, M + 4, y + 2, 13f, color = Cor.MUTED)
        y += if (sub.isEmpty()) 10f else 14f
    }

    fun note(t: String) { panel(listOf(Row(38f) { x, _, y0 -> ink.text(t, x, y0 + 9, 14f, color = Cor.MUTED) })) }

    /** Linha de um painel: [draw] recebe a esquerda, a direita e o topo. */
    class Row(val h: Float, val draw: (Float, Float, Float) -> Unit)

    /**
     * Painel com um fio entre as linhas. O que não couber continua na página seguinte, e [head] (que recebe
     * o número da parte, a partir de 0) se repete em cada uma.
     */
    fun panel(rows: List<Row>, side: Float = 20f, head: ((Int) -> Row)? = null) {
        var i = 0
        var part = 0
        while (i < rows.size) {
            val hd = head?.invoke(part)
            val free = BOTTOM - y - 16f - (hd?.h ?: 0f)
            var k = 0; var sum = 0f
            while (i + k < rows.size && sum + rows[i + k].h <= free) { sum += rows[i + k].h; k++ }
            // não deixa só o começo de uma lista no pé da página
            if (y > top && k < minOf(3, rows.size - i)) { newPage(); continue }
            if (k == 0) { sum = rows[i].h; k = 1 }
            val h = sum + 16f + (hd?.h ?: 0f)
            ink.rect(M, y, CW, h, minOf(26f, h / 2), Cor.PANEL)
            var yy = y + 8f
            hd?.let { it.draw(M + side, W - M - side, yy); yy += it.h }
            for (j in i until i + k) {
                if (j > i || hd != null) ink.line(M + side, W - M - side, yy)
                rows[j].draw(M + side, W - M - side, yy)
                yy += rows[j].h
            }
            y += h
            i += k; part++
            if (i < rows.size) newPage()
        }
        y += 14f
    }

    /** Blocos em duas colunas, sem partir nenhum entre páginas. [draw] recebe o item, a esquerda, o topo e a largura. */
    fun <T> pairs(items: List<T>, h: Float, draw: (T, Float, Float, Float) -> Unit) {
        val w = (CW - 10f) / 2
        for (two in items.chunked(2)) {
            need(h)
            two.forEachIndexed { i, t -> draw(t, M + i * (w + 10f), y, w) }
            y += h + 10f
        }
    }

    /** Bloco claro sobre o fundo: rótulo, valor e apoio. */
    fun inset(x: Float, w: Float, h: Float, label: String, value: String, sub: String = "", z: Float = 18f, @DrawableRes icon: Int = 0, color: Int = Cor.TEXT) {
        ink.rect(x, y, w, h, 22f, Cor.INSET)
        var yy = y + 12f
        val lx = if (icon != 0) x + 41 else x + 16
        if (icon != 0) ink.icon(icon, x + 25, yy + 9.5f, 18f, color)
        yy += ink.text(label, lx, yy, if (icon != 0) 14f else 13f, color = Cor.SOFT, max = x + w - 14 - lx) + 2f
        yy += ink.value(value, x + 16, yy, z, w - 32) + 1f
        if (sub.isNotEmpty()) ink.text(sub, x + 16, yy, 13f, color = Cor.SOFT, max = w - 30)
    }

    /** Cabeçalho da primeira página: marca à esquerda e um texto curto à direita. */
    fun brand(right: String) {
        ink.logo(M, y, 44f)
        ink.text("Finan+", M + 56, y + 8.5f, 20f, 700)
        ink.text(right, W - M, y + 13f, 14f, color = Cor.SOFT, align = Ink.Align.RIGHT)
        y += 68f
    }

    companion object {
        const val PT = 0.75f
        const val W = 595f / PT
        const val H = 842f / PT
        const val M = 48f
        const val CW = W - 2 * M
        /** até onde o conteúdo pode ir, acima do rodapé */
        const val BOTTOM = H - 66f

        fun write(ctx: Context, out: OutputStream, footer: String, title: String, right: String, draw: (PdfPen) -> Unit) {
            val doc = PdfDocument()
            try {
                run(ctx, object : Sheets {
                    var page: PdfDocument.Page? = null
                    override fun start(n: Int): Canvas = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, n).create()).also { page = it }.canvas
                    override fun finish() { page?.let { doc.finishPage(it) }; page = null }
                }, footer, title, right, draw)
                doc.writeTo(out)
            } finally {
                doc.close()
            }
        }

        fun run(ctx: Context, sheets: Sheets, footer: String, title: String, right: String, draw: (PdfPen) -> Unit) {
            val total = PdfPen(ctx, Sheets.Count, 0, footer, title, right).also { it.newPage(); draw(it); it.finish() }.pages
            PdfPen(ctx, sheets, total, footer, title, right).also { it.newPage(); draw(it); it.finish() }
        }
    }
}
