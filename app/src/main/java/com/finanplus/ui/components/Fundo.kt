// Finan+ — Copyright (C) 2026 bezkyn
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.finanplus.ui.theme.Backdrop
import com.finanplus.ui.theme.Ground
import com.finanplus.ui.theme.LocalPalette
import com.finanplus.ui.theme.LocalPlain
import com.finanplus.ui.theme.Palette

/** Um brilho que nasce em um canto do topo e some até a borda da elipse. */
private fun DrawScope.corner(color: Color, x: Float, rx: Float, ry: Float) {
    val c = Offset(x, 0f)
    withTransform({ scale(rx / ry, 1f, c) }) {
        drawCircle(Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), c, ry), ry, c)
    }
}

private fun DrawScope.drawBackdrop(back: Backdrop, base: Color, height: Dp) {
    val h = height.toPx()
    // em telas largas os brilhos crescem junto, para os dois lados continuarem se encontrando no meio
    val k = (size.width / 412.dp.toPx()).coerceAtLeast(1f)
    drawRect(Brush.verticalGradient(listOf(back.m, base), 0f, h), size = Size(size.width, h.coerceAtMost(size.height)))
    corner(back.b, size.width, 460.dp.toPx() * k, h - 20.dp.toPx())
    corner(back.a, 0f, 520.dp.toPx() * k, h - 40.dp.toPx())
}

/** Efeito vidro: três brilhos mais abaixo, para os blocos continuarem mostrando cor depois do topo. */
private fun DrawScope.drawOrbs(p: Palette) {
    val k = if (p.dark) 0.7f else 1f
    fun orb(c: Color, fx: Float, y: Dp, r: Dp) {
        val center = Offset(size.width * fx, y.toPx())
        drawCircle(Brush.radialGradient(listOf(c.copy(alpha = k), c.copy(alpha = 0f)), center, r.toPx()), r.toPx(), center)
    }
    orb(p.back(Ground.BLUE).m, 1f, 620.dp, 310.dp)
    orb(p.back(Ground.GREEN).m, 0f, 760.dp, 310.dp)
    orb(p.back(Ground.CARD).m, 0.9f, 1000.dp, 320.dp)
}

/**
 * O fundo colorido de uma tela ou folha. As medidas partem do topo e só dependem da largura: a faixa da barra
 * de status pinta o mesmo desenho e encaixa sem emenda.
 */
fun Modifier.backdrop(p: Palette, ground: Ground, height: Dp = 440.dp, base: Color = p.bg): Modifier =
    background(base).drawBehind {
        // sem o recorte, os brilhos passariam para a aba vizinha durante o deslize
        clipRect {
            drawBackdrop(p.back(ground), base, height)
            if (p.glass && base == p.bg) drawOrbs(p)
        }
    }

/** O que está direto no fundo colorido usa as cores de texto mais fortes (veja [Palette.onGround]). */
@Composable
fun OnGround(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalPalette provides LocalPlain.current.onGround(), LocalInBlock provides false, LocalInWash provides false, content = content,
    )
}

/**
 * Tela inteira com o fundo do assunto. O fundo fica parado enquanto o conteúdo rola, e uma faixa igual por cima
 * da barra de status evita que o conteúdo rolado apareça atrás dos ícones do sistema.
 */
@Composable
fun ScreenBackdrop(ground: Ground, modifier: Modifier = Modifier, height: Dp = 440.dp, content: @Composable BoxScope.() -> Unit) {
    val p = LocalPlain.current
    Box(modifier.fillMaxSize().backdrop(p, ground, height), contentAlignment = Alignment.TopCenter) {
        val scope = this
        OnGround { scope.content() }
        Box(Modifier.align(Alignment.TopCenter).fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).clipToBounds().backdrop(p, ground, height))
    }
}

/** Dentro das folhas os blocos são sólidos, e a folha tem o fundo do assunto dela no topo. */
@Composable
fun SheetSurface(ground: Ground = Ground.BASE, content: @Composable () -> Unit) {
    val p = LocalPlain.current
    SheetPalette {
        Column(Modifier.fillMaxWidth().backdrop(p, ground, 300.dp, p.sheet)) {
            Box(
                Modifier.align(Alignment.CenterHorizontally).padding(top = 12.dp, bottom = 10.dp).width(34.dp).height(4.dp)
                    .clip(RoundedCornerShape(2.dp)).background(p.soft),
            )
            OnGround(content)
        }
    }
}

/** Blocos sólidos para folhas e diálogos, sem o fundo colorido. */
@Composable
fun SheetPalette(content: @Composable () -> Unit) {
    val p = LocalPlain.current.let { it.copy(surface = it.sheetBlock) }
    CompositionLocalProvider(LocalPalette provides p, LocalPlain provides p, LocalInBlock provides false, LocalInWash provides false, content = content)
}
