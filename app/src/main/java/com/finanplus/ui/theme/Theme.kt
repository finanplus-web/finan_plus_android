// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finanplus.core.ThemeId

/** Cores do Finan+ (as mesmas da versão web, com contraste ≥ 4,5:1). */
@Immutable
data class Palette(
    val dark: Boolean,
    val bg: Color,
    val surface: Color,
    val border: Color,
    val text: Color,
    val muted: Color,
    val accent: Color,
    val accent2: Color,
    val onAccent: Color,
    val red: Color,
    val green: Color,
    val track: Color,
    val glowA: Color,
    val glowB: Color,
    /** efeito vidro ligado (Ajustes › Aparência): cartões mais translúcidos sobre brilhos suaves no fundo */
    val glass: Boolean = false,
    /** metas (dinheiro separado): âmbar do tema; nunca a cor da marca (REDESIGN-COERENCIA.md) */
    val goal: Color = Color(0xFFB4580A),
    /** cartão de crédito (compras e fatura): lilás do tema */
    val card: Color = Color(0xFF7446D0),
    /** Temas pastel (Lavanda, Sálvia, Pêssego, Céu e manteiga): topo do Início em cor sólida suave com texto escuro
     *  (ou escuro tingido com texto claro, no OLED), em vez do azul com texto branco. null = desenho padrão. */
    val hero: Color? = null,
    val heroInner: Color? = null,
    val heroText: Color? = null,
    val heroMuted: Color? = null,
    /** botão + da barra: tom pastel com ícone escuro. null = cor de ação ([accent] e [onAccent]) */
    val fab: Color? = null,
    val onFab: Color? = null,
    /** fundo da aba ativa na barra inferior. null = [accent] translúcido */
    val navActive: Color? = null,
    /** fundo dos cartões "Falta receber" e "Falta pagar". null = superfície com um toque de verde ou vermelho */
    val incomeBg: Color? = null,
    val expenseBg: Color? = null,
) {
    val goalContainer: Color get() = goal.copy(alpha = if (dark) 0.18f else 0.13f)
    val cardContainer: Color get() = card.copy(alpha = if (dark) 0.18f else 0.12f)
    val primaryPressed: Color get() = if (dark) accent.copy(alpha = 0.82f) else Color(0xFF304FA9)
    val successContainer: Color get() = if (dark) green.copy(alpha = 0.18f) else Color(0xFFEAF7F0)
    val dangerContainer: Color get() = if (dark) red.copy(alpha = 0.18f) else Color(0xFFFFF0F2)
    val warning: Color get() = if (dark) Color(0xFFF2C46D) else Color(0xFFA36A13)
    val warningContainer: Color get() = if (dark) warning.copy(alpha = 0.18f) else Color(0xFFFFF4DD)
    val disabled: Color get() = if (dark) Color(0xFF777E8B) else Color(0xFFA5AEC0)
    /** opção ativa dos seletores em pílula (lista/calendário, busca, filtros): o pastel com texto escuro nos temas
     *  pastel claros; nos outros, a cor de ação */
    val selected: Color get() = if (hero != null && !dark) hero else accent
    val onSelected: Color get() = if (hero != null && !dark) text else onAccent
}

object FinSpace {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

object FinRadius {
    val field = 16.dp
    /** botões principais e pílulas: totalmente arredondados (REDESENHO.md) */
    val button = 28.dp
    /** cartões de vidro: cantos mais suaves (REDESENHO.md) */
    val card = 28.dp
    /** quadradinho de ícone: proporcional ao tamanho (IconTile) */
    val tileRatio = 0.32f
}

private val Light = Palette(false, Color(0xFFEEF4FF), Color(0xB8FFFFFF), Color(0xB8FFFFFF), Color(0xFF182238), Color(0xFF5B6579),
    Color(0xFF3A5FC8), Color(0xFFDFE8FF), Color.White, Color(0xFFB03A4F), Color(0xFF1B7351), Color(0xFFDFE5EF), Color(0xFFD9E5FF), Color(0xFFFFE7ED), goal = Color(0xFFB4580A), card = Color(0xFF7446D0))
private val Oled = Palette(true, Color(0xFF181A1F), Color(0xFF23262D), Color(0xFF353941), Color(0xFFF1F3F6), Color(0xFFA8ADB7),
    Color(0xFF8AA8FF), Color(0xFF30343D), Color(0xFF10131A), Color(0xFFFF8A91), Color(0xFF63D6A5), Color(0xFF353941), Color(0xFF181A1F), Color(0xFF181A1F), goal = Color(0xFFF5A35C), card = Color(0xFFC3A6FF))
/*
 * Temas pastel (mockup "Finan+ paletas pastel"): cada um tem versão clara e OLED, com as mesmas cores do mockup.
 * Claro: fundo leitoso, topo em pastel com texto escuro tingido; o + em pastel com ícone escuro.
 * OLED: fundo preto puro (pixels apagados), cartões escuros tingidos com a cor do tema e o pastel como destaque.
 */
private fun pastelLight(
    bg: Long, hero: Long, inner: Long, ink: Long, inkSoft: Long, fab: Long, active: Long,
    greenBg: Long, greenInk: Long, redBg: Long, redInk: Long, border: Long,
) = Palette(
    false, Color(bg), Color(0xFFFFFFFF), Color(border), Color(ink), Color(inkSoft),
    Color(ink), Color(inner), Color.White, Color(redInk), Color(greenInk), Color(inner), Color(hero), Color(redBg),
    hero = Color(hero), heroInner = Color(inner), heroText = Color(ink), heroMuted = Color(inkSoft),
    fab = Color(fab), onFab = Color(ink), navActive = Color(active), incomeBg = Color(greenBg), expenseBg = Color(redBg),
)

private fun pastelOled(
    hero: Long, inner: Long, surface: Long, ink: Long, inkSoft: Long, accent: Long, fabInk: Long, active: Long,
    greenBg: Long, greenInk: Long, redBg: Long, redInk: Long,
) = Palette(
    true, Color(0xFF000000), Color(surface), Color(0x14FFFFFF), Color(ink), Color(inkSoft),
    Color(accent), Color(inner), Color(fabInk), Color(redInk), Color(greenInk), Color(inner), Color(0xFF000000), Color(0xFF000000),
    goal = Color(0xFFF5A35C), card = Color(0xFFC3A6FF),
    hero = Color(hero), heroInner = Color(inner), heroText = Color(ink), heroMuted = Color(inkSoft),
    fab = Color(accent), onFab = Color(fabInk), navActive = Color(active), incomeBg = Color(greenBg), expenseBg = Color(redBg),
)

private val Lavanda = pastelLight(0xFFF5F4FC, 0xFFCFD2F5, 0xFFE2E4FA, 0xFF2B2D5C, 0xFF4E5080, 0xFFB9BDF0, 0xFFE6E7FA,
    0xFFE2F2E8, 0xFF2E6448, 0xFFF9E4E8, 0xFF8A3445, 0xFFE6E5F4)
private val LavandaOled = pastelOled(0xFF1B1C33, 0xFF272948, 0xFF0F0F16, 0xFFE8E9FB, 0xFFA6A8D4, 0xFFB9BDF0, 0xFF1B1C33, 0xFF22244A,
    0xFF0E2018, 0xFF8DD3AC, 0xFF2A1419, 0xFFF0A6B2)
private val Salvia = pastelLight(0xFFF3F7F3, 0xFFCFE5D6, 0xFFE2F0E6, 0xFF213A2C, 0xFF47624F, 0xFFA9D3B8, 0xFFDDEEE2,
    0xFFE6F0DC, 0xFF2D5F35, 0xFFF8E3DE, 0xFF8A3B2E, 0xFFE3ECE5)
private val SalviaOled = pastelOled(0xFF15241B, 0xFF1F3428, 0xFF0D120F, 0xFFE3F1E7, 0xFF9EBFA8, 0xFFA9D3B8, 0xFF15241B, 0xFF1C3024,
    0xFF142312, 0xFFA6D99A, 0xFF2A1612, 0xFFEFA99A)
private val Pessego = pastelLight(0xFFFCF7F3, 0xFFF6D9C9, 0xFFFAE7DC, 0xFF4A2A1E, 0xFF6E4A3C, 0xFFF1C3AB, 0xFFF9E4D8,
    0xFFE3EFE2, 0xFF2F5E3A, 0xFFF7E0E0, 0xFF8C3640, 0xFFF2E6DE)
private val PessegoOled = pastelOled(0xFF2A1A13, 0xFF3A261C, 0xFF140E0B, 0xFFFBE9DF, 0xFFD2AE9C, 0xFFF1C3AB, 0xFF2A1A13, 0xFF382419,
    0xFF0F2014, 0xFF9DD3A6, 0xFF2B1417, 0xFFF2A9AF)
private val Ceu = pastelLight(0xFFF3F7FB, 0xFFCFE3F2, 0xFFE0EDF7, 0xFF1E3A52, 0xFF47647C, 0xFFF4E3A8, 0xFFDFEBF6,
    0xFFE2F1EA, 0xFF2A6049, 0xFFFAE5E1, 0xFF8F3B33, 0xFFE2EAF2)
private val CeuOled = pastelOled(0xFF12222F, 0xFF1B3142, 0xFF0C1116, 0xFFE2EEF8, 0xFF9DB7CC, 0xFFF4E3A8, 0xFF2E2610, 0xFF1A2E40,
    0xFF0E2119, 0xFF92D2B5, 0xFF2B1513, 0xFFF2AFA6)

val LocalPalette = staticCompositionLocalOf { Light }

/**
 * Efeito vidro: a mesma paleta, com cartões mais translúcidos e borda clara (o brilho da borda do vidro).
 * Vale para qualquer tema; nos escuros a translucidez é menor, para o texto continuar legível.
 * O fundo ganha brilhos coloridos suaves (AppBackground), que aparecem desfocados através dos cartões.
 */
fun Palette.glassy(): Palette = if (glass) this else copy(
    glass = true,
    surface = if (dark) surface.compositeOver(bg).copy(alpha = 0.66f) else Color.White.copy(alpha = 0.52f),
    border = if (dark) text.copy(alpha = 0.13f) else Color.White.copy(alpha = 0.85f),
)

object Fin { val c: Palette @Composable get() = LocalPalette.current }

@Composable
fun resolvePalette(theme: ThemeId): Palette = paletteFor(theme, LocalContext.current, isSystemInDarkTheme())

/**
 * Escolha das cores de cada tema, fora do Compose. Usada pelo app e pelo acesso pela rede,
 * para o navegador mostrar exatamente as mesmas cores do celular.
 */
fun paletteFor(theme: ThemeId, ctx: Context, dark: Boolean): Palette = when (theme) {
    ThemeId.AUTO -> if (dark) Oled else Light
    ThemeId.LIGHT -> Light
    ThemeId.OLED -> Oled
    ThemeId.LAVANDA -> Lavanda
    ThemeId.LAVANDA_OLED -> LavandaOled
    ThemeId.SALVIA -> Salvia
    ThemeId.SALVIA_OLED -> SalviaOled
    ThemeId.PESSEGO -> Pessego
    ThemeId.PESSEGO_OLED -> PessegoOled
    ThemeId.CEU -> Ceu
    ThemeId.CEU_OLED -> CeuOled
}

private fun scheme(p: Palette): ColorScheme {
    val solidSurface = p.surface.compositeOver(p.bg)
    return if (p.dark) darkColorScheme(
        primary = p.accent, onPrimary = p.onAccent, primaryContainer = p.accent2, onPrimaryContainer = p.text,
        secondaryContainer = p.accent2, onSecondaryContainer = p.text, background = p.bg, onBackground = p.text,
        surface = solidSurface, onSurface = p.text, surfaceVariant = p.accent2, onSurfaceVariant = p.muted,
        surfaceContainerHigh = solidSurface, surfaceContainer = solidSurface, surfaceContainerLow = solidSurface,
        error = p.red, outline = p.muted, outlineVariant = p.border,
    ) else {
        // folhas e diálogos: o azul-claro padrão, ou o fundo leitoso do tema pastel
        val sheet = if (p.hero != null) p.bg else Color(0xFFF7F9FF)
        lightColorScheme(
        primary = p.accent, onPrimary = p.onAccent, primaryContainer = p.accent2, onPrimaryContainer = p.text,
        secondaryContainer = p.accent2, onSecondaryContainer = p.text, background = p.bg, onBackground = p.text,
        surface = sheet, onSurface = p.text, surfaceVariant = p.accent2, onSurfaceVariant = p.muted,
        surfaceContainerHigh = sheet, surfaceContainer = sheet, surfaceContainerLow = sheet,
        error = p.red, outline = p.muted, outlineVariant = if (p.hero != null) p.border else Color(0xFFD9DEEA),
        )
    }
}

private val typography = Typography().let { t ->
    t.copy(
        headlineMedium = t.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 29.sp),
        headlineSmall = t.headlineSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 26.sp),
        titleLarge = t.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 21.sp),
        titleMedium = t.titleMedium.copy(fontWeight = FontWeight.Bold),
        labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp),
    )
}

@Composable
fun FinanTheme(theme: ThemeId, glass: Boolean = false, content: @Composable () -> Unit) {
    val p = resolvePalette(theme).let { if (glass) it.glassy() else it }
    CompositionLocalProvider(LocalPalette provides p) {
        MaterialTheme(colorScheme = scheme(p), typography = typography) {
            CompositionLocalProvider(LocalContentColor provides p.text, content = content)
        }
    }
}
