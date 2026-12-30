// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import com.finanplus.core.Cents
import com.finanplus.core.Money
import com.finanplus.core.PersonStatus
import com.finanplus.core.Shared
import com.finanplus.core.SharedExpense
import com.finanplus.core.SharedSummary
import com.finanplus.core.SplitMode
import com.finanplus.export.Ink.Align.RIGHT
import java.io.ByteArrayOutputStream
import java.time.format.DateTimeFormatter

/**
 * Resumo de uma despesa compartilhada como imagem (PNG, 1080 px de largura), para mandar no WhatsApp,
 * Telegram etc. No visual do app: fundo verde no topo, quanto falta receber gigante, blocos claros e um
 * painel com cada pessoa, com um anel que mostra quanto ela já devolveu.
 *
 * Desenhado com o Canvas do Android (sem bibliotecas), com as peças de Desenho.kt. O desenho roda duas
 * vezes: a primeira só mede a altura, que cresce com o número de participantes.
 */
object SharedImage {
    private const val W = 1080
    private const val M = 56f
    private const val CW = W - 2 * M
    private const val PAD = 40f

    private val DMY = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    const val SITE = "finanplus-web.github.io"

    private fun m(c: Cents) = Money.format(c)

    /** PNG pronto para compartilhar. */
    fun png(ctx: Context, e: SharedExpense): ByteArray {
        val bmp = render(ctx, e)
        return try {
            ByteArrayOutputStream().also { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
        } finally {
            bmp.recycle()
        }
    }

    fun render(ctx: Context, e: SharedExpense): Bitmap {
        val h = draw(Ink(ctx, null), e)
        val bmp = Bitmap.createBitmap(W, h.toInt(), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Cor.BG)
        draw(Ink(ctx, c), e)
        return bmp
    }

    /** Desenha tudo e devolve a altura usada. */
    private fun draw(ink: Ink, e: SharedExpense): Float {
        val st = Shared.summary(e)
        val settled = st.state == SharedSummary.State.SETTLED
        ink.backdrop(W.toFloat(), 1200f, Cor.SHARED, Cor.BG)

        // ---- marca
        ink.logo(M, 64f, 100f)
        ink.text("Finan+", M + 126, 69f, 44f, 700)
        ink.text("Despesa compartilhada", M + 126, 121f, 30f, color = Cor.SOFT)

        // ---- despesa
        val x = M + 8
        val inner = CW - 16
        var y = 216f
        for (l in ink.wrap(e.name, inner, 62f, 700, maxLines = 2)) y += ink.text(l, x, y, 62f, 700)
        y += 8
        val split = if (e.split == SplitMode.EQUAL) "dividida igualmente" else "valor de cada um"
        y += ink.text("${e.date.format(DMY)} · pago por ${e.payer?.name ?: "—"} · $split", x, y, 31f, color = Cor.SOFT, max = inner) + 40

        // ---- número principal
        y += ink.text(if (settled) "Total da despesa" else "Falta receber", x, y, 36f, 500)
        y += ink.value(m(if (settled) e.total else st.pending), x - 6, y, 156f, inner) + 14
        ink.bar(x, y, inner, 20f, SharedPdf.fraction(st), Cor.GREEN, Cor.TRACK_ON)
        y += 34
        y += ink.text(SharedPdf.progress(st), x, y, 31f, color = Cor.SOFT) + 26

        // ---- blocos
        val w3 = (CW - 40) / 3
        val blocks = if (settled) listOf("Recebido" to m(st.received), "Pendente" to m(st.pending), "Situação" to st.state.label)
        else listOf("Total" to m(e.total), "Recebido" to m(st.received), "Situação" to st.state.label)
        blocks.forEachIndexed { i, (l, v) ->
            val bx = M + i * (w3 + 20)
            ink.rect(bx, y, w3, 142f, 40f, Cor.INSET)
            ink.text(l, bx + 30, y + 26, 28f, color = Cor.SOFT)
            ink.value(v, bx + 30, y + 71, 42f, w3 - 56)
        }
        y += 168

        // ---- pessoas
        val head = 90f
        val panelH = head + st.people.size * ROW + 10
        ink.rect(M, y, CW, panelH, 56f, Cor.WHITE)
        ink.text(if (settled) "Quem participou" else "Quem deve e quanto", M + PAD, y + 32, 38f, 700)
        y += head
        st.people.forEachIndexed { i, ps ->
            if (i > 0) ink.line(M + PAD, W - M - PAD, y, 2f)
            person(ink, ps, i, y, st, settled)
            y += ROW
        }
        y += 10 + 60

        // ---- rodapé
        ink.logo(x, y, 76f)
        ink.text("Feito com Finan+", x + 98, y, 32f, 700)
        ink.text("Finanças pessoais livres e privadas", x + 98, y + 39, 27f, color = Cor.MUTED)
        ink.text(SITE, W - M - 8, y + 21, 28f, 500, Cor.ACCENT, RIGHT)
        return y + 76 + 56
    }

    private const val ROW = 156f

    /** Uma pessoa: anel e inicial, nome, parte e quanto devolveu; à direita a situação e o que falta. */
    private fun person(ink: Ink, ps: PersonStatus, i: Int, top: Float, st: SharedSummary, settled: Boolean) {
        val x0 = M + PAD
        val x1 = W - M - PAD
        val cy = top + ROW / 2
        val (fg, bg) = SharedPdf.PEOPLE[i % SharedPdf.PEOPLE.size]
        if (ps.owed > 0) ink.ring(x0 + 52, cy, 104f, 8f, (ps.paid.toFloat() / ps.owed).coerceIn(0f, 1f), Cor.GREEN, Cor.TRACK)
        ink.initial(ps.person.name, x0 + 52, cy, 76f, fg, bg)

        val label = if (ps.isPayer) "Pagou" else SharedPdf.label(ps)
        val (cor, wash) = SharedPdf.tone(ps.state)
        val chip = ink.chip(label, x1, cy - 27, 27f, cor, wash)
        val amount = when {
            ps.isPayer -> (if (settled) "recebeu " else "recebe ") + m(st.toReceive)
            ps.remaining > 0 -> "falta ${m(ps.remaining)}"
            else -> m(ps.owed)
        }
        val nx = x0 + 130
        val az = ink.fitSize(amount, (x1 - nx) * 0.55f, 34f, 700)
        ink.text(amount, x1, cy + 41 - az * (if (az >= 29f) 0.91f else 1.02f), az, 700, if (!ps.isPayer && ps.remaining > 0) Cor.RED_STRONG else Cor.TEXT, RIGHT)

        // o que a pessoa devolveu vai para a linha de baixo quando os valores são grandes
        val room = x1 - ink.width(amount, az, 700) - 20 - nx
        val one = if (ps.isPayer || ps.owed == 0L) listOf("Parte ${m(ps.person.share)}") else listOf("Parte ${m(ps.owed)} · devolveu ${m(ps.paid)}")
        val lines = if (ink.width(one[0], 29f) <= room || ps.isPayer) one else listOf("Parte ${m(ps.owed)}", "devolveu ${m(ps.paid)}")
        var y = if (lines.size == 1) cy - 45 else cy - 64
        y += ink.text(ps.person.name, nx, y, 40f, 700, max = x1 - chip - 24 - nx) + 6
        for (l in lines) y += ink.value(l, nx, y, 28f, room, Cor.MUTED, 400)
    }
}
