// Finan+ — Copyright (C) 2026 bezkyn
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.test.core.app.ApplicationProvider
import com.finanplus.core.ThemeId
import com.finanplus.ui.theme.Ground
import com.finanplus.ui.theme.Palette
import com.finanplus.ui.theme.glassy
import com.finanplus.ui.theme.paletteFor
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertTrue

/** Textos sobre os fundos coloridos e os blocos pintados: contraste de pelo menos 4,5:1 em todos os temas, com e sem vidro. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class PaletteContrastTest {
    private fun ratio(a: Color, b: Color): Float {
        val x = a.luminance(); val y = b.luminance()
        return (maxOf(x, y) + 0.05f) / (minOf(x, y) + 0.05f)
    }

    @Test fun textosLegiveisEmTodosOsFundos() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        val low = mutableListOf<String>()
        for (theme in ThemeId.entries) for (dark in listOf(false, true)) for (glass in listOf(false, true)) {
            val plain = paletteFor(theme, ctx, dark).let { if (glass) it.glassy() else it }
            val p = plain.onGround()
            fun check(where: String, back: Color, inks: Map<String, Color>) = inks.forEach { (n, ink) ->
                val r = ratio(ink, back)
                if (r < 4.5f) low += "$theme escuro=$dark vidro=$glass $n em $where: %.2f".format(r)
            }
            val basic = mapOf("texto" to p.text, "apoio" to p.muted)
            val tones = mapOf("azul" to p.accent, "vermelho" to p.red, "verde" to p.green, "metas" to p.goal, "cartao" to p.card)
            for (g in Ground.entries) p.back(g).let { b ->
                for ((n, c) in mapOf("a" to b.a, "b" to b.b, "m" to b.m)) {
                    check("$g.$n", c, basic + tones)
                    check("$g.$n bloco claro", p.inset.compositeOver(c), basic + tones)
                    check("$g.$n bloco", plain.surface.compositeOver(c), if (glass) basic + tones else emptyMap())
                }
            }
            val washes = mapOf("azul" to p.washBlue, "vermelho" to p.washRed, "verde" to p.washGreen, "metas" to p.washGoal, "cartao" to p.washCard)
            for ((n, w) in washes) {
                check("bloco $n", w.compositeOver(p.bg), basic + mapOf(n to tones.getValue(n)))
            }
            check("bloco cinza", p.washGray.compositeOver(p.bg), basic)
        }
        assertTrue(low.isEmpty(), "Contraste baixo (${low.size}): " + low.distinct().take(40).joinToString(" | "))
    }
}
