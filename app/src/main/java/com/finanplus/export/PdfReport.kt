// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.export

import android.content.Context
import com.finanplus.R
import com.finanplus.core.AppState
import com.finanplus.core.Cents
import com.finanplus.core.Kind
import com.finanplus.core.Money
import com.finanplus.core.Tx
import com.finanplus.core.Words
import com.finanplus.core.assist.Br
import com.finanplus.core.report.CategoryRow
import com.finanplus.core.report.GoalRow
import com.finanplus.core.report.MonthRow
import com.finanplus.core.report.Report
import com.finanplus.core.report.Reports
import com.finanplus.core.ym
import com.finanplus.export.Ink.Align.CENTER
import com.finanplus.export.Ink.Align.RIGHT
import com.finanplus.export.PdfPen.Companion.CW
import com.finanplus.export.PdfPen.Companion.M
import com.finanplus.export.PdfPen.Companion.W
import com.finanplus.export.PdfPen.Row
import com.finanplus.ui.components.Ico
import com.finanplus.ui.components.categoryIcon
import com.finanplus.ui.components.categoryTone
import java.io.OutputStream
import java.time.LocalDateTime
import java.time.YearMonth

/**
 * Relatório financeiro em PDF (A4 retrato), desenhado com o PdfDocument do próprio Android:
 * sem bibliotecas, sem internet. Os números vêm de [Reports.build] (core, testado).
 *
 * A primeira página abre com o saldo do período gigante sobre o fundo do Início; as outras têm fundo
 * branco, para gastar menos tinta. As peças do desenho estão em Desenho.kt.
 */
object PdfReport {
    /** cor da barra pela posição na lista; da sétima em diante, cinza */
    private val EXPENSES = intArrayOf(0xFF5B7BE0.toInt(), 0xFF3E9E74.toInt(), 0xFF8B62D8.toInt(), 0xFFD4893B.toInt(), 0xFFB88518.toInt(), 0xFFD0627A.toInt(), 0xFF8790A5.toInt())
    private val INCOMES = intArrayOf(Cor.GREEN, 0xFF3E9E74.toInt(), 0xFF5B7BE0.toInt(), 0xFF8790A5.toInt())

    data class Options(val includeTransactions: Boolean = true, val appVersion: String = "")

    fun write(ctx: Context, out: OutputStream, r: Report, s: AppState, opt: Options) {
        val now = LocalDateTime.now()
        PdfPen.write(ctx, out, FOOTER, TITLE, period(r)) { layout(it, r, s, opt, now) }
    }

    /** As mesmas folhas, em outro lugar que não um PDF (fotos dos testes). */
    internal fun sheets(ctx: Context, to: Sheets, r: Report, s: AppState, opt: Options, now: LocalDateTime = LocalDateTime.now()) =
        PdfPen.run(ctx, to, FOOTER, TITLE, period(r)) { layout(it, r, s, opt, now) }

    private const val TITLE = "Relatório financeiro"
    private const val FOOTER = "Gerado no aparelho pelo Finan+ · os dados não saem do celular"

    private fun period(r: Report) = "${Br.date(r.from)} a ${Br.date(r.to)}"
    private fun money(c: Cents) = Money.format(c)
    private fun pct(v: Double) = (Math.round(v * 10) / 10.0).toString().replace('.', ',') + "%"
    private fun count(n: Int) = Words.count(n, "lançamento", "lançamentos")

    private fun change(v: Double?): String = when {
        v == null -> "sem base no período anterior"
        Math.round(v * 10) == 0L -> "igual ao período anterior"
        else -> pct(Math.abs(v)) + (if (v > 0) " a mais" else " a menos") + " que no período anterior"
    }

    private fun result(r: Report): String = when {
        r.income <= 0 && r.expense <= 0 -> "Nada recebido nem pago no período."
        r.income <= 0 -> "Nenhuma receita recebida no período."
        r.balance < 0 -> "As despesas passaram das receitas."
        r.balance == 0L -> "Saiu o mesmo valor que entrou."
        else -> "Sobraram ${pct(r.savingsRate ?: 0.0)} do que entrou."
    }

    private fun layout(pen: PdfPen, r: Report, s: AppState, opt: Options, now: LocalDateTime) {
        top(pen, r, now)

        pen.section("Para onde foi", "Despesas pagas no período, por categoria.")
        if (r.expenseByCategory.isEmpty()) pen.note("Sem despesas realizadas no período.")
        else categories(pen, r.expenseByCategory, EXPENSES)

        val several = r.months.size > 1
        pen.section("Mês a mês", "Receitas recebidas e despesas pagas em cada mês.", keep = if (several) 300f else 90f)
        if (several) monthChart(pen, r)
        monthTable(pen, r)

        pen.section("De onde veio", "Receitas recebidas no período, por categoria.")
        if (r.incomeByCategory.isEmpty()) pen.note("Sem receitas recebidas no período.")
        else categories(pen, r.incomeByCategory, INCOMES)

        pen.section("Maiores despesas", "As ${Reports.TOP} maiores despesas pagas do período.", keep = 140f)
        if (r.topExpenses.isEmpty()) pen.note("Sem despesas realizadas no período.") else topTable(pen, r.topExpenses)

        pen.section("Contas e metas", "Saldos de hoje, ${Br.date(now.toLocalDate())}. Não dependem do período.")
        accountsAndGoals(pen, r)

        if (opt.includeTransactions) {
            pen.section("Lançamentos", "${count(r.txs.size)}, incluindo os pendentes. Pagamentos de fatura aparecem, mas não contam como despesa.", keep = 150f)
            if (r.txs.isEmpty()) pen.note("Nenhum lançamento no período.") else transactions(pen, r, s)
        }
        howToRead(pen, r)
    }

    // ------------------------------------------------------------------ primeira página

    private fun top(pen: PdfPen, r: Report, now: LocalDateTime) {
        pen.ink.backdrop(W, if (r.accumulated != null) 800f else 720f, Cor.HOME, Cor.WHITE)
        pen.brand("Gerado em ${Br.date(now.toLocalDate())} às %02d:%02d".format(now.hour, now.minute))
        val ink = pen.ink
        pen.y += ink.text(TITLE, M + 4, pen.y, 31f, 700) + 2
        pen.y += ink.text("${period(r)} · ${Words.count(r.days, "dia", "dias")}", M + 4, pen.y, 15f, color = Cor.SOFT) + 22
        pen.y += ink.text("Saldo do período", M + 4, pen.y, 16f, 500)
        pen.y += ink.value(money(r.balance), M + 1, pen.y, 76f, CW - 8)
        pen.y += ink.text(result(r), M + 4, pen.y, 16f, color = Cor.SOFT) + 18

        val w2 = (CW - 10) / 2
        pen.inset(M, w2, 95f, "Receitas", money(r.income), change(r.change(r.income, r.prevIncome)), 24f, R.drawable.ph_arrow_up, Cor.GREEN_STRONG)
        pen.inset(M + w2 + 10, w2, 95f, "Despesas", money(r.expense), change(r.change(r.expense, r.prevExpense)), 24f, R.drawable.ph_arrow_down, Cor.RED_STRONG)
        pen.y += 109
        // saldo acumulado (opção ligada): o que vem dos meses anteriores e o saldo das contas ao fim do período
        if (r.carried != null && r.accumulated != null) {
            pen.inset(M, w2, 86f, "Saldo anterior", money(r.carried), "Nas contas em ${Br.date(r.from.minusDays(1))}")
            pen.inset(M + w2 + 10, w2, 86f, "Saldo acumulado", money(r.accumulated), "Nas contas em ${Br.date(r.to)}")
            pen.y += 100
        }
        val w4 = (CW - 30) / 4
        listOf(
            "A receber" to money(r.pendingIncome), "A pagar" to money(r.pendingExpense),
            "Média por dia" to money(r.dailyAverage), "Lançamentos" to r.txs.size.toString(),
        ).forEachIndexed { i, (l, v) -> pen.inset(M + i * (w4 + 10), w4, 68f, l, v) }
        pen.y += 82
    }

    // ------------------------------------------------------------------ painéis

    private fun categories(pen: PdfPen, rows: List<CategoryRow>, series: IntArray) {
        val max = rows.maxOf { it.value }
        pen.panel(rows.mapIndexed { i, row ->
            Row(67f) { x0, x1, y ->
                val ink = pen.ink
                val tone = categoryTone(row.name)
                ink.dot((categoryIcon(row.name) ?: Ico.OTHER).filled, x0, y + 13.5f, 40f, Cor.of(tone), Cor.wash(tone))
                val x = x0 + 54
                val value = money(row.value)
                ink.text(value, x1, y + 9, 15f, 700, align = RIGHT)
                val px = x1 - maxOf(114f, ink.width(value, 15f, 700) + 12)
                ink.text(pct(row.percent), px, y + 10.5f, 13f, color = Cor.MUTED, align = RIGHT)
                ink.text(row.name, x, y + 9, 15f, 500, max = px - 56 - x)
                ink.bar(x, y + 33, x1 - x, 8f, (row.value.toDouble() / max).toFloat(), series[minOf(i, series.lastIndex)])
                val sub = "${count(row.count)} · média de ${money(row.monthlyAverage)} por mês"
                ink.text(sub, x, y + 44, 12f, color = Cor.MUTED)
                row.monthlyLimit?.let {
                    val sx = x + ink.width(sub, 12f)
                    ink.text(" · limite de ${money(it)}" + if (row.overLimit) ", acima" else "", sx, y + 44, 12f, 500, if (row.overLimit) Cor.RED_STRONG else Cor.MUTED, max = x1 - sx)
                }
            }
        })
    }

    private fun monthChart(pen: PdfPen, r: Report) {
        val months = r.months.takeLast(Reports.MAX_CHART_MONTHS)
        val max = months.maxOf { maxOf(it.income, it.expense) }
        val step = Reports.niceStep(max)
        val top = maxOf(step, (max + step - 1) / step * step)
        val ch = 200f
        pen.need(ch + 112)
        val ink = pen.ink
        val y = pen.y
        ink.rect(M, y, CW, ch + 96, 26f, Cor.PANEL)
        val x0 = M + 20; val x1 = W - M - 20; val y0 = y + 36; val y1 = y0 + ch
        var v = 0L
        while (v <= top) {
            val yy = y1 - (ch * v / top)
            ink.line(x0, x1, yy)
            ink.text(Reports.compact(v), x0, yy - 17, 12f, color = Cor.MUTED)
            v += step
        }
        val left = x0 + 80
        val slot = (x1 - left) / months.size
        val bw = minOf(44f, slot * 0.34f)
        val gap = if (bw >= 30) 14f else minOf(3f, slot * 0.06f)
        months.forEachIndexed { i, m ->
            val cx = left + slot * (i + 0.5f)
            fun column(x: Float, value: Cents, color: Int) {
                if (value <= 0) return
                val h = maxOf(2f, ch * value / top)
                val rad = minOf(14f, bw / 2, h)
                ink.rect(x, y1 - h, bw, h, rad, color)
                if (h > rad) ink.rect(x, y1 - h + rad, bw, h - rad, minOf(4f, (h - rad) / 2), color)
                // o valor em cima da barra só quando cabe sem encostar no vizinho
                if (months.size <= 3) ink.value(money(value), x + bw / 2, y1 - h - 19, 12f, bw + gap + 10, color, 500, CENTER)
            }
            column(cx - gap / 2 - bw, m.income, Cor.GREEN)
            column(cx + gap / 2, m.expense, Cor.RED)
            val label = if (months.size <= 4) Br.MONTHS[m.ym.monthValue - 1].replaceFirstChar { it.uppercase() } else short(m.ym)
            if (months.size <= 12 || i % 2 == 0) ink.text(label, cx, y1 + 8, if (months.size <= 6) 14f else 12f, 500, align = CENTER)
        }
        val ly = y1 + 34
        ink.rect(x0, ly + 4, 10f, 10f, 5f, Cor.GREEN); ink.text("Receitas", x0 + 16, ly, 13f, color = Cor.MUTED)
        ink.rect(x0 + 90, ly + 4, 10f, 10f, 5f, Cor.RED); ink.text("Despesas", x0 + 106, ly, 13f, color = Cor.MUTED)
        if (r.months.size > months.size) ink.text("Últimos ${months.size} meses. A tabela abaixo traz todos.", x1, ly, 12f, color = Cor.MUTED, align = RIGHT)
        pen.y += ch + 110
    }

    private fun short(ym: YearMonth) = Br.MONTHS[ym.monthValue - 1].take(3) + "/" + (ym.year % 100).toString().padStart(2, '0')
    private fun month(ym: YearMonth) = Br.MONTHS[ym.monthValue - 1].replaceFirstChar { it.uppercase() } + " de ${ym.year}"

    /** Título das colunas; [ends] são os limites de cada uma (fração da largura), e de [right] em diante o texto fica à direita. */
    private fun PdfPen.heads(names: List<String>, ends: FloatArray, right: Int, x0: Float, x1: Float, y: Float) = names.forEachIndexed { i, n ->
        val w = x1 - x0
        if (i >= right) ink.text(n, x0 + w * ends[i], y + 6, 12f, 500, Cor.MUTED, RIGHT)
        else ink.text(n, x0 + w * (if (i == 0) 0f else ends[i - 1]), y + 6, 12f, 500, Cor.MUTED)
    }

    private fun monthTable(pen: PdfPen, r: Report) {
        val acc = r.months.any { it.accumulated != null }
        val ends = if (acc) floatArrayOf(0.24f, 0.43f, 0.62f, 0.81f, 1f) else floatArrayOf(0.34f, 0.56f, 0.78f, 1f)
        val names = listOf("Mês", "Receitas", "Despesas", "Saldo") + if (acc) listOf("Acumulado") else emptyList()
        fun row(name: String, inc: Cents, exp: Cents, accumulated: Cents?, bold: Boolean) = Row(42f) { x0, x1, y ->
            val w = x1 - x0
            val weight = if (bold) 700 else 400
            val cell = w * (ends[1] - ends[0]) - 10
            pen.ink.text(name, x0, y + 11, 15f, if (bold) 700 else 500, max = w * ends[0] - 8)
            pen.ink.value(money(inc), x0 + w * ends[1], y + 11, 15f, cell, Cor.GREEN_STRONG, weight, RIGHT)
            pen.ink.value(money(exp), x0 + w * ends[2], y + 11, 15f, cell, Cor.RED_STRONG, weight, RIGHT)
            pen.ink.value(money(inc - exp), x0 + w * ends[3], y + 11, 15f, cell, if (inc < exp) Cor.RED_STRONG else Cor.TEXT, 700, RIGHT)
            if (acc && accumulated != null) pen.ink.value(money(accumulated), x1, y + 11, 15f, cell, if (accumulated < 0) Cor.RED_STRONG else Cor.ACCENT, 700, RIGHT)
        }
        val rows = r.months.map { m: MonthRow -> row(month(m.ym), m.income, m.expense, m.accumulated, false) }
        val total = if (r.months.size > 1) listOf(row("Total", r.income, r.expense, null, true)) else emptyList()
        pen.panel(rows + total) { Row(28f) { x0, x1, y -> pen.heads(names, ends, 1, x0, x1, y) } }
    }

    private fun topTable(pen: PdfPen, list: List<Tx>) {
        val ends = floatArrayOf(0.42f, 0.63f, 0.80f, 1f)
        pen.panel(list.map { t ->
            Row(42f) { x0, x1, y ->
                val w = x1 - x0
                pen.ink.text(t.desc, x0, y + 11, 15f, 500, max = w * 0.42f - 10)
                pen.ink.text(t.category, x0 + w * 0.42f, y + 11, 15f, color = Cor.MUTED, max = w * 0.21f - 10)
                pen.ink.text(Br.date(t.date), x0 + w * 0.63f, y + 11, 15f, color = Cor.MUTED)
                pen.ink.value(money(t.value), x1, y + 11, 15f, w * 0.20f, align = RIGHT)
            }
        }) { Row(28f) { x0, x1, y -> pen.heads(listOf("Descrição", "Categoria", "Data", "Valor"), ends, 3, x0, x1, y) } }
    }

    private fun accountsAndGoals(pen: PdfPen, r: Report) {
        pen.pairs(r.accounts.withIndex().toList(), 76f) { (i, account), x, y, w ->
            val (name, bal) = account
            val ink = pen.ink
            ink.rect(x, y, w, 76f, 26f, Cor.WASH_BLUE)
            ink.dot((if (i == 0) Ico.BANK else Ico.EXTRA).filled, x + 18, y + 16, 44f, Cor.ACCENT, Cor.WHITE)
            ink.text(name, x + 76, y + 15, 14f, color = Cor.SOFT, max = w - 94)
            ink.value(money(bal), x + 76, y + 34, 20f, w - 94, if (bal < 0) Cor.RED_STRONG else Cor.TEXT)
        }
        if (r.goals.isEmpty()) { pen.note("Nenhuma meta cadastrada."); return }
        pen.pairs(r.goals, 94f) { g: GoalRow, x, y, w ->
            val ink = pen.ink
            ink.rect(x, y, w, 94f, 26f, Cor.WASH_GOAL)
            ink.ring(x + 48, y + 47, 60f, 7f, (g.percent / 100).toFloat(), Cor.GOAL)
            ink.text("${g.percent.toInt()}%", x + 48, y + 38.5f, 13f, 700, align = CENTER)
            ink.text(g.name, x + 92, y + 15, 14f, color = Cor.SOFT, max = w - 110)
            ink.value(money(g.saved), x + 92, y + 34, 20f, w - 110)
            ink.text("de ${money(g.target)}" + (g.deadline?.let { " · até ${Br.date(it)}" } ?: ""), x + 92, y + 61, 13f, color = Cor.SOFT, max = w - 108)
        }
        pen.y += 4
    }

    private fun transactions(pen: PdfPen, r: Report, s: AppState) {
        val ends = floatArrayOf(0.08f, 0.36f, 0.55f, 0.71f, 0.85f, 1f)
        val names = listOf("Data", "Descrição", "Categoria", "Conta ou cartão", "Situação", "Valor")
        val balances = r.months.associate { it.ym to it.balance }
        for ((ym, txs) in r.txs.groupBy { it.date.ym() }) {
            pen.panel(txs.map { t -> Row(22f) { x0, x1, y -> transaction(pen, t, s, ends, x0, x1, y) } }, side = 18f) { part ->
                Row(55f) { x0, x1, y ->
                    val right = "${count(txs.size)} · saldo de ${money(balances[ym] ?: 0)}"
                    pen.ink.text(month(ym) + if (part > 0) ", continuação" else "", x0, y + 4, 15f, 700)
                    pen.ink.text(right, x1, y + 6, 12f, color = Cor.MUTED, align = RIGHT)
                    pen.heads(names, ends, 5, x0, x1, y + 29)
                }
            }
        }
    }

    private fun transaction(pen: PdfPen, t: Tx, s: AppState, ends: FloatArray, x0: Float, x1: Float, y: Float) {
        val ink = pen.ink
        val w = x1 - x0
        val payment = !t.isFlow
        val plus = t.kind == Kind.INCOME || t.isRefund
        val where = if (t.isCard) s.card(t.cardId)?.name ?: "Cartão" else s.account(t.accountId)?.name ?: ""
        val status = when {
            t.isGoal -> if (t.kind == Kind.EXPENSE) "Meta" else "Da meta"
            t.isTransfer -> if (t.kind == Kind.EXPENSE) "Transf. enviada" else "Transf. recebida"
            t.isRefund -> "Estorno"
            payment -> "Pag. fatura"
            t.isCard -> "Cartão"
            t.paid -> if (t.kind == Kind.INCOME) "Recebido" else "Pago"
            else -> if (t.kind == Kind.INCOME) "A receber" else "A pagar"
        }
        fun cell(i: Int, text: String, weight: Int = 400, color: Int = Cor.MUTED) {
            val a = if (i == 0) 0f else ends[i - 1]
            ink.text(text, x0 + w * a, y + 3, 12f, weight, color, max = w * (ends[i] - a) - 8)
        }
        cell(0, "%02d/%02d".format(t.date.dayOfMonth, t.date.monthValue))
        cell(1, t.desc, if (payment) 400 else 500, if (payment) Cor.MUTED else Cor.TEXT)
        cell(2, t.category)
        cell(3, where)
        if (!t.paid && !payment && !t.isCard) ink.chip(status, x0 + w * ends[3] + ink.width(status, 12f, 500) + 12 * 1.7f, y + 11, 12f, Cor.ACCENT, Cor.WASH_BLUE)
        else cell(4, status)
        // estorno no cartão: valor devolvido na fatura, com "+" (o dado é negativo)
        ink.value((if (plus) "+ " else "− ") + money(Math.abs(t.value)), x1, y + 3, 12f, w * 0.15f - 4,
            when { payment -> Cor.MUTED; plus -> Cor.GREEN_STRONG; else -> Cor.TEXT }, if (payment) 400 else 700, RIGHT)
    }

    private fun howToRead(pen: PdfPen, r: Report) {
        val z = 13f
        val lines = listOf(
            "Receitas e despesas consideram só o que foi pago ou recebido. O que está pendente aparece em “A receber” e “A pagar”.",
            "Compras no cartão contam na data da compra; o pagamento da fatura não é uma despesa nova.",
            "A comparação usa o período anterior com o mesmo número de dias (${Br.date(r.prevFrom)} a ${Br.date(r.prevTo)}).",
            "Média por mês é o valor da categoria dividido pelos meses do período. Meses incompletos contam pela fração de dias.",
        ).map { pen.ink.wrap(it, CW - 58, z) }
        val h = 56 + lines.sumOf { it.size } * 19f
        pen.need(h)
        pen.ink.rect(M, pen.y, CW, h, 26f, Cor.WASH_BLUE)
        pen.ink.text("Como ler este relatório", M + 20, pen.y + 15, 16f, 700)
        var y = pen.y + 41
        for (item in lines) item.forEachIndexed { i, l ->
            if (i == 0) pen.ink.text("•", M + 22, y, z, color = Cor.SOFT)
            pen.ink.text(l, M + 38, y, z, color = Cor.SOFT)
            y += 19
        }
        pen.y += h + 14
    }
}
