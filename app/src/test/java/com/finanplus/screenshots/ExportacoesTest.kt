// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.screenshots

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.finanplus.core.Account
import com.finanplus.core.AppState
import com.finanplus.core.SharedExpense
import com.finanplus.core.SharedPayment
import com.finanplus.core.SharedPerson
import com.finanplus.core.SplitMode
import com.finanplus.core.report.Reports
import com.finanplus.core.ym
import com.finanplus.export.PdfReport
import com.finanplus.export.SharedImage
import com.finanplus.export.SharedPdf
import com.finanplus.export.Sheets
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Fotos das exportações (EXPORTACOES.md): cada folha do relatório e do comprovante e a imagem das despesas
 * compartilhadas, inclusive com valores enormes, nomes longos, muita gente e nenhum dado.
 * Só roda com `-PfinanScreenshots=true`; `FOTOS` = pasta de saída.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class)
class ExportacoesTest {
    private val ctx = ApplicationProvider.getApplicationContext<Application>()
    private val dir = File(System.getenv("FOTOS") ?: "build/fotos").apply { mkdirs() }
    private val today: LocalDate = LocalDate.now()

    private fun save(name: String, b: Bitmap) = File(dir, "$name.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }

    /** Folhas em imagem, no dobro do tamanho em pontos. Devolve quantas foram desenhadas. */
    private inner class Photos(val prefix: String) : Sheets {
        var n = 0
        private lateinit var bmp: Bitmap
        override fun start(n: Int): Canvas {
            this.n = n
            bmp = Bitmap.createBitmap(1190, 1684, Bitmap.Config.ARGB_8888)
            return Canvas(bmp).apply { drawColor(Color.WHITE); scale(2f, 2f) }
        }
        override fun finish() { save("$prefix-$n", bmp) }
    }

    private fun report(name: String, s: AppState, from: LocalDate, to: LocalDate, accumulate: Boolean = false, txs: Boolean = true): Int {
        val p = Photos(name)
        PdfReport.sheets(ctx, p, Reports.build(s, from, to, today, accumulate), s, PdfReport.Options(includeTransactions = txs))
        return p.n
    }

    @Test fun relatorio() {
        val m = today.ym()
        assertTrue(report("exporta-relatorio", DemoData.state(), m.minusMonths(2).atDay(1), m.atEndOfMonth()) >= 4)
    }

    @Test fun relatorioDoMesComSaldoAcumulado() {
        val m = today.ym()
        assertTrue(report("exporta-relatorio-acumulado", DemoData.state(), m.minusMonths(5).atDay(1), m.atEndOfMonth(), accumulate = true, txs = false) >= 2)
    }

    @Test fun relatorioVazio() {
        val m = today.ym()
        assertTrue(report("exporta-relatorio-vazio", AppState(accounts = listOf(Account("main", "Conta principal", 0))), m.atDay(1), m.atEndOfMonth()) >= 1)
    }

    @Test fun relatorioComValoresEnormes() {
        val m = today.ym()
        val s = DemoData.state().let { d ->
            d.copy(txs = d.txs.map { it.copy(value = it.value * 98_765, desc = it.desc + " com uma descrição bem comprida para não caber", category = if (it.category == "Lazer") "Passeios, viagens e fins de semana com a família" else it.category) })
        }
        assertTrue(report("exporta-relatorio-enorme", s, m.atDay(1), m.atEndOfMonth()) >= 3)
    }

    /** O arquivo PDF de verdade, quando o Robolectric consegue gravar um. */
    @Test fun arquivosPdf() {
        val m = today.ym()
        val s = DemoData.state()
        val made = runCatching {
            File(dir, "exporta-relatorio.pdf").outputStream().use { PdfReport.write(ctx, it, Reports.build(s, m.minusMonths(2).atDay(1), m.atEndOfMonth(), today), s, PdfReport.Options()) }
            File(dir, "exporta-comprovante.pdf").outputStream().use { SharedPdf.write(ctx, it, open) }
        }
        println("PDF no Robolectric: $made")
    }

    private val people = listOf("João", "Maria", "Pedro", "Ana").mapIndexed { i, n -> SharedPerson("p$i", n, 30000) }
    private val open = SharedExpense("s1", "Casa de praia", 120000, today.minusDays(4), "p0", people, note = "Aluguel da casa no fim de semana, sem a gasolina.",
        payments = listOf(SharedPayment("a", "p1", 30000, today.minusDays(3)), SharedPayment("b", "p2", 12000, today.minusDays(2))))

    private fun shared(name: String, e: SharedExpense): Int {
        save("exporta-imagem-$name", SharedImage.render(ctx, e))
        return Photos("exporta-comprovante-$name").also { SharedPdf.sheets(ctx, it, e) }.n
    }

    @Test fun compartilhadaEmAberto() = assertEquals(1, shared("aberta", open))

    @Test fun compartilhadaQuitada() = assertEquals(1, shared("quitada", open.copy(payments = people.drop(1).mapIndexed { i, p -> SharedPayment("q$i", p.id, p.share, today) })))

    @Test fun compartilhadaComMuitaGente() {
        val names = listOf("Maria Fernanda de Albuquerque Cavalcanti", "Zé", "Ana Beatriz", "Luís", "Érica", "Tiago", "Rafaela", "Bruno", "Camila", "Diego", "Helena", "Igor", "Júlia", "Karen", "Otávio", "Paula")
        val ps = names.mapIndexed { i, n -> SharedPerson("p$i", n, 123_456_789L + i) }
        val e = SharedExpense("s2", "Formatura da turma de 2026 com jantar, banda, fotografia e transporte para todo mundo", ps.sumOf { it.share }, today, "p0", ps, SplitMode.CUSTOM,
            note = "Cada um paga a sua parte até o fim do mês. ".repeat(6), receipt = "nota.pdf",
            payments = ps.drop(1).take(9).mapIndexed { i, p -> SharedPayment("m$i", p.id, if (i % 2 == 0) p.share else 98_765_432L, today) })
        assertTrue(shared("muita-gente", e) >= 2)
    }
}
