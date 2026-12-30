// Finan+ — Copyright (C) 2026 bezkyn
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.screenshots

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.widget.FrameLayout
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.ExperimentalGlanceRemoteViewsApi
import androidx.glance.appwidget.GlanceRemoteViews
import androidx.test.core.app.ApplicationProvider
import com.finanplus.core.Account
import com.finanplus.core.AppState
import com.finanplus.core.Card
import com.finanplus.core.Goal
import com.finanplus.core.Kind
import com.finanplus.core.ThemeId
import com.finanplus.core.Tx
import com.finanplus.data.DeviceSettings
import com.finanplus.widget.WidgetContent
import com.finanplus.widget.WidgetKind
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate

/** Fotos dos widgets (WIDGETS.md), montados como a tela inicial faz. Só roda com `-PfinanScreenshots=true`. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class, qualifiers = "w412dp-h892dp-port-xhdpi")
@OptIn(ExperimentalGlanceRemoteViewsApi::class)
class WidgetsTest {
    private val dir = File(System.getenv("FOTOS") ?: "build/fotos").apply { mkdirs() }
    private val today = LocalDate.of(2026, 3, 12)
    private fun d(day: Int) = LocalDate.of(2026, 3, day)

    // os mesmos valores inventados do desenho aprovado
    private val demo = AppState(
        txs = listOf(
            Tx("1", Kind.INCOME, 620000, d(5), "Salário", "Salário", true, "main"),
            Tx("2", Kind.INCOME, 80000, d(25), "Freela", "Extra", false, "main"),
            Tx("3", Kind.EXPENSE, 42000, d(7), "Mercado", "Mercado", true, "main"),
            Tx("4", Kind.EXPENSE, 18000, d(8), "Jantar", "Restaurante", true, "main"),
            Tx("5", Kind.EXPENSE, 9600, d(9), "Ônibus", "Transporte", true, "main"),
            Tx("6", Kind.EXPENSE, 90730, d(4), "Curso", "Educação", true, "main"),
            Tx("7", Kind.EXPENSE, 9990, d(14), "Internet", "Assinaturas", false, "main"),
            Tx("8", Kind.EXPENSE, 115000, d(15), "Aluguel", "Moradia", false, "main"),
            Tx("9", Kind.EXPENSE, 81420, d(2), "Celular", "Compras", true, "main", "azul"),
        ),
        accounts = listOf(Account("main", "Conta principal", -21420)),
        cards = listOf(Card("azul", "Cartão Azul", 300000, 5, 20)),
        goals = listOf(Goal("g1", "Viagem", 400000, 260000, null, 0)),
        limits = mapOf("Mercado" to 70000L, "Restaurante" to 25000L, "Transporte" to 20000L),
    )

    private data class W(val kind: WidgetKind, val w: Int, val h: Int)
    private val approved = listOf(
        W(WidgetKind.BALANCE, 380, 192), W(WidgetKind.INVOICE, 182, 192), W(WidgetKind.GOAL, 182, 192), W(WidgetKind.LIMITS, 380, 192), W(WidgetKind.ADD, 380, 88),
        W(WidgetKind.BALANCE, 380, 400), W(WidgetKind.BALANCE, 182, 192), W(WidgetKind.NEXT, 182, 192), W(WidgetKind.BALANCE, 380, 88), W(WidgetKind.BILLS, 380, 296),
    )

    /** Desenha um conjunto de widgets numa folha só, cada um do tamanho pedido. */
    private fun sheet(name: String, s: AppState, list: List<W> = approved, dev: DeviceSettings = DeviceSettings(), wall: Int = 0xFF7C8798.toInt()) {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val k = app.resources.displayMetrics.density
        val gap = 16
        val columns = 3
        val rows = list.chunked(columns)
        val out = Bitmap.createBitmap(((396 * columns + gap) * k).toInt(), ((rows.sumOf { r -> r.maxOf { it.h } + gap } + gap) * k).toInt(), Bitmap.Config.ARGB_8888)
        val c = Canvas(out).apply { drawColor(wall) }
        var y = gap
        for (r in rows) {
            r.forEachIndexed { i, w ->
                val rv = runBlocking { GlanceRemoteViews().compose(app, DpSize(w.w.dp, w.h.dp)) { WidgetContent(w.kind, s, dev, today) }.remoteViews }
                val parent = FrameLayout(app)
                val v = rv.apply(app, parent)
                parent.addView(v)
                val pw = (w.w * k).toInt(); val ph = (w.h * k).toInt()
                // os ícones com par claro/escuro chegam por mensagem
                org.robolectric.shadows.ShadowLooper.idleMainLooper()
                parent.measure(View.MeasureSpec.makeMeasureSpec(pw, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(ph, View.MeasureSpec.EXACTLY))
                parent.layout(0, 0, pw, ph)
                c.save(); c.translate((gap + 396 * i) * k, y * k)
                c.clipPath(android.graphics.Path().apply { addRoundRect(0f, 0f, pw.toFloat(), ph.toFloat(), 28 * k, 28 * k, android.graphics.Path.Direction.CW) })
                parent.draw(c); c.restore()
            }
            y += r.maxOf { it.h } + gap
        }
        File(dir, "widgets-$name.png").outputStream().use { out.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun claro() = sheet("claro", demo.copy(theme = ThemeId.LIGHT))
    @Test fun oled() = sheet("oled", demo.copy(theme = ThemeId.OLED), wall = 0xFF2B313C.toInt())
    @Test fun pessego() = sheet("pessego", demo.copy(theme = ThemeId.PESSEGO))
    @Test fun lavandaOled() = sheet("lavandaoled", demo.copy(theme = ThemeId.LAVANDA_OLED), wall = 0xFF2B313C.toInt())
    @Test fun automaticoClaro() = sheet("automatico-claro", demo.copy(theme = ThemeId.AUTO))
    @Test @Config(qualifiers = "w412dp-h892dp-port-night-xhdpi") fun automaticoEscuro() = sheet("automatico-escuro", demo.copy(theme = ThemeId.AUTO), wall = 0xFF2B313C.toInt())
    @Test fun oculto() = sheet("oculto", demo.copy(theme = ThemeId.LIGHT), dev = DeviceSettings(widgetValues = false))
    @Test fun vazio() = sheet("vazio", AppState(theme = ThemeId.LIGHT))

    /** Tamanhos que a pessoa pode dar ao arrastar as bordas, inclusive o do widget antigo ampliado. */
    @Test fun tamanhos() = sheet("tamanhos", demo.copy(theme = ThemeId.LIGHT), listOf(
        W(WidgetKind.BALANCE, 281, 234), W(WidgetKind.BALANCE, 330, 160), W(WidgetKind.BALANCE, 330, 120),
        W(WidgetKind.BALANCE, 330, 300), W(WidgetKind.BALANCE, 150, 60), W(WidgetKind.BALANCE, 380, 560),
        W(WidgetKind.BILLS, 281, 200), W(WidgetKind.BILLS, 330, 110), W(WidgetKind.LIMITS, 281, 150),
        W(WidgetKind.INVOICE, 330, 80), W(WidgetKind.GOAL, 150, 140), W(WidgetKind.NEXT, 330, 70),
        W(WidgetKind.ADD, 180, 80), W(WidgetKind.ADD, 330, 60), W(WidgetKind.LIMITS, 330, 80),
    ))

    @Test fun letraGrande() {
        RuntimeEnvironment.setFontScale(2f)
        try { sheet("letra200", demo.copy(theme = ThemeId.LIGHT)) } finally { RuntimeEnvironment.setFontScale(1f) }
    }

    /** Valor alto, passou do limite e nomes longos: nada pode ser cortado sem aviso. */
    @Test fun extremos() = sheet("extremos", demo.copy(
        theme = ThemeId.OLED, accounts = listOf(Account("main", "Conta", 123456789012)), limits = mapOf("Mercado" to 20000L, "Restaurante e delivery" to 25000L),
        goals = listOf(Goal("g", "Entrada do apartamento novo", 400000, 400000, null, 0)),
        txs = demo.txs + Tx("n", Kind.EXPENSE, 12345678, d(10), "Mensalidade da faculdade e material", "Educação", false, "main"),
    ))
}
