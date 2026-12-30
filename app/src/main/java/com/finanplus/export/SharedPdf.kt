// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.export

import android.content.Context
import com.finanplus.core.Cents
import com.finanplus.core.Money
import com.finanplus.core.PersonStatus
import com.finanplus.core.Shared
import com.finanplus.core.SharedExpense
import com.finanplus.core.SharedSummary
import com.finanplus.core.SplitMode
import com.finanplus.export.Ink.Align.RIGHT
import com.finanplus.export.PdfPen.Companion.CW
import com.finanplus.export.PdfPen.Companion.M
import com.finanplus.export.PdfPen.Companion.W
import com.finanplus.export.PdfPen.Row
import java.io.OutputStream
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Comprovante de uma despesa compartilhada em PDF (A4 retrato), com as mesmas peças do relatório
 * (Desenho.kt): quanto falta receber, dados da despesa, a parte de cada participante, o que cada um
 * já devolveu, quem deve a quem e os pagamentos registrados.
 */
object SharedPdf {
    private val DMY = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private val STAMP = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm")
    private fun LocalDate.br() = format(DMY)
    private fun m(c: Cents) = Money.format(c)
    private const val TITLE = "Comprovante de despesa compartilhada"

    private fun footer(version: String, now: LocalDateTime) = "Gerado pelo Finan+${if (version.isNotEmpty()) " $version" else ""} em ${now.format(STAMP)}"

    fun write(ctx: Context, out: OutputStream, e: SharedExpense, appVersion: String = "") =
        PdfPen.write(ctx, out, footer(appVersion, LocalDateTime.now()), e.name, e.date.br()) { layout(it, e) }

    /** As mesmas folhas, em outro lugar que não um PDF (fotos dos testes). */
    internal fun sheets(ctx: Context, to: Sheets, e: SharedExpense, now: LocalDateTime = LocalDateTime.now()) =
        PdfPen.run(ctx, to, footer("", now), e.name, e.date.br()) { layout(it, e) }

    /** Cor e fundo de cada situação, iguais no comprovante e na imagem. */
    internal fun tone(s: PersonStatus.State): Pair<Int, Int> = when (s) {
        PersonStatus.State.PAID -> Cor.GREEN_STRONG to Cor.WASH_GREEN
        PersonStatus.State.PENDING -> Cor.RED_STRONG to Cor.WASH_RED
        else -> Cor.ACCENT to Cor.WASH_BLUE
    }

    /** Cor e fundo do círculo de cada pessoa, pela ordem na despesa. */
    internal val PEOPLE = listOf(
        Cor.ACCENT to Cor.WASH_BLUE, 0xFF7446D0.toInt() to Cor.WASH_CARD, Cor.GREEN to Cor.WASH_GREEN, Cor.GOAL to Cor.WASH_GOAL, Cor.RED to Cor.WASH_RED,
    )

    /** Frase embaixo da barra: quanto já voltou para quem pagou. */
    internal fun progress(st: SharedSummary): String = when {
        st.toReceive == 0L -> "Ninguém deve nada."
        st.state == SharedSummary.State.SETTLED -> "Todo mundo já devolveu a sua parte."
        st.received == 0L -> "Nada voltou ainda, de ${m(st.toReceive)}"
        else -> "Já voltaram ${m(st.received)} de ${m(st.toReceive)}"
    }

    internal fun fraction(st: SharedSummary) = if (st.toReceive <= 0) 1f else (st.received.toFloat() / st.toReceive).coerceIn(0f, 1f)

    private fun layout(pen: PdfPen, e: SharedExpense) {
        val st = Shared.summary(e)
        val settled = st.state == SharedSummary.State.SETTLED

        // ---- topo
        pen.ink.backdrop(W, 640f, Cor.SHARED, Cor.WHITE)
        pen.brand(TITLE)
        for (l in pen.ink.wrap(e.name, CW - 8, 31f, 700, maxLines = 3)) pen.y += pen.ink.text(l, M + 4, pen.y, 31f, 700)
        pen.y += pen.ink.text("Data da despesa: ${e.date.br()}", M + 4, pen.y + 2, 15f, color = Cor.SOFT) + 20
        pen.y += pen.ink.text(if (settled) "Total da despesa" else "Falta receber", M + 4, pen.y, 16f, 500)
        pen.y += pen.ink.value(m(if (settled) e.total else st.pending), M + 1, pen.y, 76f, CW - 8) + 8
        pen.ink.bar(M + 4, pen.y, CW - 8, 10f, fraction(st), Cor.GREEN, Cor.TRACK_ON)
        pen.y += 18
        pen.y += pen.ink.text("${progress(st).removeSuffix(".")} · ${st.state.label}", M + 4, pen.y, 15f, color = Cor.SOFT) + 14
        val w3 = (CW - 20) / 3
        listOf(
            "Valor total" to m(e.total), "Pago por" to pen.ink.fit(e.payer?.name ?: "—", w3 - 32, 18f, 700),
            "Divisão" to if (e.split == SplitMode.EQUAL) "Igual, ${e.people.size} pessoas" else "Valor de cada um",
        ).forEachIndexed { i, (l, v) -> pen.inset(M + i * (w3 + 10), w3, 68f, l, v) }
        pen.y += 80

        // ---- participantes
        pen.section("Participantes", keep = 130f)
        val ends = floatArrayOf(0.28f, 0.45f, 0.62f, 0.79f, 1f)
        pen.panel(st.people.map { ps ->
            Row(37f) { x0, x1, y ->
                val ink = pen.ink
                val w = x1 - x0
                fun cell(i: Int, t: String, color: Int = Cor.TEXT, weight: Int = 400) = ink.value(t, x0 + w * ends[i], y + 8, 15f, w * 0.17f - 8, color, weight, RIGHT)
                ink.text(ps.person.name, x0, y + 8, 15f, 700, max = w * ends[0] - 8)
                cell(1, m(ps.person.share))
                cell(2, if (ps.isPayer) "—" else m(ps.paid), if (ps.paid > 0) Cor.GREEN_STRONG else Cor.TEXT)
                cell(3, if (ps.isPayer) "—" else m(ps.remaining), if (ps.remaining > 0) Cor.RED_STRONG else Cor.TEXT, if (ps.remaining > 0) 700 else 400)
                val (fg, bg) = tone(ps.state)
                ink.chip(label(ps), x1, y + 18.5f, 13f, fg, bg)
            }
        }) {
            Row(28f) { x0, x1, y ->
                listOf("Nome", "Parte", "Devolveu", "Falta", "Situação").forEachIndexed { i, n ->
                    if (i == 0) pen.ink.text(n, x0, y + 6, 12f, 500, Cor.MUTED) else pen.ink.text(n, x0 + (x1 - x0) * ends[i], y + 6, 12f, 500, Cor.MUTED, RIGHT)
                }
            }
        }

        // ---- quem deve a quem
        val payer = e.payer?.name ?: "quem pagou"
        val debtors = st.people.withIndex().filter { it.value.remaining > 0 }
        if (debtors.isNotEmpty()) {
            pen.section("Quem deve e quanto", keep = 74f)
            pen.pairs(debtors, 74f) { (i, d), x, y, w ->
                val ink = pen.ink
                ink.rect(x, y, w, 74f, 26f, Cor.WASH_RED)
                ink.initial(d.person.name, x + 36, y + 37, 36f, PEOPLE[i % PEOPLE.size].first, Cor.WHITE)
                ink.text("${d.person.name} deve a $payer", x + 66, y + 14, 14f, color = Cor.SOFT, max = w - 84)
                ink.value(m(d.remaining), x + 66, y + 33, 20f, w - 84)
            }
            pen.y += 4
        }

        // ---- pagamentos registrados
        if (e.payments.isNotEmpty()) {
            pen.section("Pagamentos registrados")
            pen.panel(e.payments.sortedWith(compareBy({ it.date }, { it.id })).map { pay ->
                Row(34f) { x0, x1, y ->
                    val w = x1 - x0
                    pen.ink.text(e.person(pay.personId)?.name ?: "Participante", x0, y + 7, 15f, 500, max = w * 0.4f - 8)
                    pen.ink.text(pay.date.br(), x0 + w * 0.4f, y + 7, 15f, color = Cor.MUTED)
                    pen.ink.value(m(pay.value), x1, y + 7, 15f, w * 0.3f, Cor.GREEN_STRONG, align = RIGHT)
                }
            }) {
                Row(28f) { x0, x1, y ->
                    pen.ink.text("Quem", x0, y + 6, 12f, 500, Cor.MUTED)
                    pen.ink.text("Data", x0 + (x1 - x0) * 0.4f, y + 6, 12f, 500, Cor.MUTED)
                    pen.ink.text("Valor", x1, y + 6, 12f, 500, Cor.MUTED, RIGHT)
                }
            }
        }

        // ---- observação e anexo
        if (e.note.isNotBlank()) {
            pen.need(44f)
            pen.y += pen.ink.text("Observação", M + 4, pen.y, 15f, 700)
            for (l in pen.ink.wrap(e.note.trim(), CW - 8, 14f)) { pen.need(19f); pen.y += pen.ink.text(l, M + 4, pen.y, 14f, color = Cor.SOFT) }
            pen.y += 10
        }
        if (e.receipt.isNotEmpty()) {
            pen.need(20f)
            pen.y += pen.ink.text("Há uma nota fiscal ou comprovante anexado a esta despesa no Finan+.", M + 4, pen.y, 13f, color = Cor.MUTED)
        }
    }

    /** Quem não pagou a conta e não tem parte nela não "pagou a despesa". */
    internal fun label(ps: PersonStatus) = if (ps.state == PersonStatus.State.NONE && !ps.isPayer) "Não deve" else ps.state.label
}
