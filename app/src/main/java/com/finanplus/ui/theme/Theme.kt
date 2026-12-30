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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.finanplus.core.ThemeId

/** Assunto do fundo colorido de cada tela e folha (SALDO-GIGANTE.md). */
enum class Ground { BASE, BLUE, GREEN, RED, CARD, GOAL, GRAY }

/** As três cores de um fundo: [a] nasce no canto esquerdo, [b] no direito, e [m] desce até a cor do fundo do tema. */
@Immutable
data class Backdrop(val a: Color, val b: Color, val m: Color)

private fun drop(a: Long, b: Long, m: Long) = Backdrop(Color(a), Color(b), Color(m))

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
    /** borda dos blocos: só existe com o efeito vidro; sem ele, os blocos não têm contorno */
    val rim: Color = Color.Transparent,
    /** fundos coloridos com a cor do próprio tema; os outros assuntos são iguais em todos os temas claros e em todos os escuros */
    val backBase: Backdrop = if (dark) drop(0xFF1E3473, 0xFF5A1F38, 0xFF2A1D4D) else drop(0xFFB9CCFF, 0xFFFFC4D0, 0xFFDCCFFB),
    val backBlue: Backdrop = if (dark) drop(0xFF1E3473, 0xFF1B2A52, 0xFF16244D) else drop(0xFFB4C8FF, 0xFFC9D9FF, 0xFFCFE0FF),
    /** as mesmas cores de texto, um pouco mais fortes, para ler direto sobre os fundos coloridos (veja [onGround]) */
    val soft: Color = if (dark) Color(0xFFC3CADB) else Color(0xFF434C66),
    val accentStrong: Color = if (dark) Color(0xFFB0C4FF) else Color(0xFF2B4AA8),
    val redStrong: Color = if (dark) Color(0xFFFFA6AC) else Color(0xFF96243A),
    val greenStrong: Color = if (dark) Color(0xFF7BE0B5) else Color(0xFF125A3E),
) {
    val goalStrong: Color get() = if (dark) Color(0xFFF8BC86) else Color(0xFF824004)
    val cardStrong: Color get() = if (dark) Color(0xFFD2BDFF) else Color(0xFF5E35B5)
    /** bloco claro por cima do fundo colorido, que deixa a cor aparecer */
    val inset: Color get() = Color.White.copy(alpha = if (dark) 0.08f else if (glass) 0.45f else 0.62f)
    /** as três cores do fundo de cada assunto */
    fun back(g: Ground): Backdrop = when (g) {
        Ground.BASE -> backBase
        Ground.BLUE -> backBlue
        Ground.GREEN -> if (dark) drop(0xFF0F4A36, 0xFF14305A, 0xFF113628) else drop(0xFFB4E6CB, 0xFFC4DDFF, 0xFFD0EEDF)
        Ground.RED -> if (dark) drop(0xFF5A1F38, 0xFF3A1A3A, 0xFF401B28) else drop(0xFFFFC4D0, 0xFFF3D0EE, 0xFFFCD5DB)
        Ground.CARD -> if (dark) drop(0xFF3B2A73, 0xFF1E3473, 0xFF2A1D4D) else drop(0xFFD2BEFB, 0xFFBFD0FF, 0xFFDDD0FB)
        Ground.GOAL -> if (dark) drop(0xFF4F330E, 0xFF4A2420, 0xFF3F2A12) else drop(0xFFFCD795, 0xFFFFCFC0, 0xFFFBE3BC)
        Ground.GRAY -> if (dark) drop(0xFF2A3246, 0xFF222A3C, 0xFF1C2231) else drop(0xFFC6D1EA, 0xFFD5DDF0, 0xFFDCE3F1)
    }
    /** a paleta para o que é escrito direto no fundo colorido ou em um bloco pintado: textos fortes e trilhos translúcidos */
    fun onGround(): Palette = copy(
        muted = soft, accent = accentStrong, red = redStrong, green = greenStrong, goal = goalStrong, card = cardStrong,
        track = text.copy(alpha = if (dark) 0.14f else 0.12f), border = text.copy(alpha = if (dark) 0.10f else 0.09f),
    )
    /** bloco dentro das folhas: sem transparência, mesmo com o efeito vidro */
    val sheetBlock: Color get() = when { !dark -> Color.White; hero != null -> lerp(surface.copy(alpha = 1f), hero, 0.6f); else -> Color(0xFF151A26) }
    // ---- visual "Hoje em um relance": um fundo suave por assunto, com contraste de pelo menos 4,5:1 com a cor do assunto
    /** contas, ações e a aba ativa */
    val washBlue: Color get() = when { hero != null -> if (dark) heroInner ?: hero else hero; dark -> Color(0xFF1B2A52); else -> Color(0xFFDBE5FE) }
    /** dinheiro que entrou */
    val washGreen: Color get() = incomeBg ?: if (dark) Color(0xFF12352A) else Color(0xFFD6EFE2)
    /** dinheiro que saiu, atraso e exclusão */
    val washRed: Color get() = expenseBg ?: if (dark) Color(0xFF3A1A24) else Color(0xFFFBE1E5)
    /** metas */
    val washGoal: Color get() = if (dark) Color(0xFF3A2814) else Color(0xFFF9E7CA)
    /** cartão de crédito */
    val washCard: Color get() = if (dark) Color(0xFF2F2350) else Color(0xFFE6DCFB)
    /** o que não tem assunto próprio (opções, simulador, categorias) */
    val washGray: Color get() = if (hero != null) accent2 else if (dark) Color(0xFF222836) else Color(0xFFE4E9F3)
    /** segundo tom do bloco principal, ao lado do vermelho suave */
    val heroEnd: Color get() = when { hero != null -> if (dark) hero else heroInner ?: hero; dark -> Color(0xFF171F3B); else -> Color(0xFFE3E7FD) }
    /** botão escuro dos blocos ("Já paguei", "Pagar fatura") e a opção ativa dos seletores: a cor do texto, invertida */
    val ink: Color get() = text
    val onInk: Color get() = if (dark) Color(0xFF0B0E16) else Color.White
    /** bloco sem transparência: dentro das folhas, dos diálogos e da barra inferior */
    val solid: Color get() = if (dark) (if (hero != null) hero else Color(0xFF1B212E)) else Color.White
    /** fundo das folhas e dos diálogos */
    val sheet: Color get() = when { dark -> if (hero != null) surface.copy(alpha = 1f) else Color(0xFF0D111A); hero != null -> bg; else -> Color(0xFFF6F8FE) }
    val goalContainer: Color get() = washGoal
    val cardContainer: Color get() = washCard
    val primaryPressed: Color get() = if (dark) accent.copy(alpha = 0.82f) else Color(0xFF304FA9)
    val successContainer: Color get() = washGreen
    val dangerContainer: Color get() = washRed
    val warning: Color get() = if (dark) Color(0xFFF2C46D) else Color(0xFF8A5608)
    val warningContainer: Color get() = washGoal
    val disabled: Color get() = if (dark) Color(0xFF777E8B) else Color(0xFFA5AEC0)
    /** opção ativa dos seletores em pílula (lista/calendário, busca, filtros): o pastel com texto escuro nos temas
     *  pastel claros; nos outros, a cor de ação */
    val selected: Color get() = washBlue
    val onSelected: Color get() = accent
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

private val Light = Palette(false, bg = Color(0xFFF1F4FB), surface = Color.White, border = Color(0x17182238), text = Color(0xFF182238), muted = Color(0xFF56607A),
    accent = Color(0xFF3A5FC8), accent2 = Color(0xFFE6ECFA), onAccent = Color.White, red = Color(0xFFAD374C), green = Color(0xFF1B7351), track = Color(0xFFDFE5F1),
    glowA = Color(0xFFD5E2FF), glowB = Color(0xFFFBDFE3), goal = Color(0xFFA44F08), card = Color(0xFF7446D0))
private val Oled = Palette(true, bg = Color(0xFF000000), surface = Color(0xFF151A26), border = Color(0x1AFFFFFF), text = Color(0xFFEEF1F8), muted = Color(0xFFA4ADC0),
    accent = Color(0xFF8AA8FF), accent2 = Color(0xFF222836), onAccent = Color(0xFF0B0E16), red = Color(0xFFFF8A91), green = Color(0xFF63D6A5), track = Color(0xFF252C3B),
    glowA = Color(0xFF0F1A38), glowB = Color(0xFF1D1430), goal = Color(0xFFF5A35C), card = Color(0xFFC3A6FF))
/*
 * Temas pastel (mockup "Finan+ paletas pastel"): cada um tem versão clara e OLED, com as mesmas cores do mockup.
 * Claro: fundo leitoso, topo em pastel com texto escuro tingido; o + em pastel com ícone escuro.
 * OLED: fundo preto puro (pixels apagados), cartões escuros tingidos com a cor do tema e o pastel como destaque.
 */
private fun pastelLight(
    bg: Long, hero: Long, inner: Long, ink: Long, inkSoft: Long, fab: Long, active: Long,
    greenBg: Long, greenInk: Long, redBg: Long, redInk: Long, border: Long,
    base: Backdrop, blue: Backdrop, soft: Long, greenStrong: Long, redStrong: Long,
) = Palette(
    false, Color(bg), Color(0xFFFFFFFF), Color(border), Color(ink), Color(inkSoft),
    Color(ink), Color(inner), Color.White, Color(redInk), Color(greenInk), Color(border).let { lerp(it, Color(ink), 0.06f) }, Color(hero), Color(bg),
    goal = Color(0xFF9A4A07), card = Color(0xFF6B3FC4),
    hero = Color(hero), heroInner = Color(inner), heroText = Color(ink), heroMuted = Color(inkSoft),
    fab = Color(fab), onFab = Color(ink), navActive = Color(active), incomeBg = Color(greenBg), expenseBg = Color(redBg),
    backBase = base, backBlue = blue, soft = Color(soft), accentStrong = Color(ink), greenStrong = Color(greenStrong), redStrong = Color(redStrong),
)

private fun pastelOled(
    hero: Long, inner: Long, surface: Long, ink: Long, inkSoft: Long, accent: Long, fabInk: Long, active: Long,
    greenBg: Long, greenInk: Long, redBg: Long, redInk: Long,
    base: Backdrop, blue: Backdrop, soft: Long, accentStrong: Long, redStrong: Long,
) = Palette(
    true, Color(0xFF000000), Color(surface), Color(0x14FFFFFF), Color(ink), Color(inkSoft),
    Color(accent), Color(inner), Color(fabInk), Color(redInk), Color(greenInk), Color(inner), Color(hero), Color(0xFF000000),
    goal = Color(0xFFF5A35C), card = Color(0xFFC3A6FF),
    hero = Color(hero), heroInner = Color(inner), heroText = Color(ink), heroMuted = Color(inkSoft),
    fab = Color(accent), onFab = Color(fabInk), navActive = Color(active), incomeBg = Color(greenBg), expenseBg = Color(redBg),
    backBase = base, backBlue = blue, soft = Color(soft), accentStrong = Color(accentStrong), greenStrong = Color(greenInk), redStrong = Color(redStrong),
)

private val Lavanda = pastelLight(0xFFF5F4FC, 0xFFCFD2F5, 0xFFE2E4FA, 0xFF2B2D5C, 0xFF4E5080, 0xFFB9BDF0, 0xFFE6E7FA,
    0xFFE2F2E8, 0xFF2E6448, 0xFFF9E4E8, 0xFF8A3445, 0xFFE6E5F4,
    drop(0xFFBFC3F3, 0xFFDCCBF2, 0xFFCFD2F5), drop(0xFFBFC3F3, 0xFFCFD2F5, 0xFFD6D9F7), 0xFF454774, 0xFF28593F, 0xFF7C2A3B)
private val LavandaOled = pastelOled(0xFF1B1C33, 0xFF272948, 0xFF0F0F16, 0xFFE8E9FB, 0xFFA6A8D4, 0xFFB9BDF0, 0xFF1B1C33, 0xFF22244A,
    0xFF0E2018, 0xFF8DD3AC, 0xFF2A1419, 0xFFF0A6B2,
    drop(0xFF2B2E66, 0xFF4A2340, 0xFF242650), drop(0xFF2B2E66, 0xFF272948, 0xFF1F2140), 0xFFC2C4E8, 0xFFC6C9F5, 0xFFF5B3BE)
private val Salvia = pastelLight(0xFFF3F7F3, 0xFFCFE5D6, 0xFFE2F0E6, 0xFF213A2C, 0xFF47624F, 0xFFA9D3B8, 0xFFDDEEE2,
    0xFFE6F0DC, 0xFF2D5F35, 0xFFF8E3DE, 0xFF8A3B2E, 0xFFE3ECE5,
    drop(0xFFB7DCC3, 0xFFE6E3BE, 0xFFCFE6D7), drop(0xFFB7DCC3, 0xFFCFE5D6, 0xFFDAEBDF), 0xFF3E5847, 0xFF28562F, 0xFF7F3226)
private val SalviaOled = pastelOled(0xFF15241B, 0xFF1F3428, 0xFF0D120F, 0xFFE3F1E7, 0xFF9EBFA8, 0xFFA9D3B8, 0xFF15241B, 0xFF1C3024,
    0xFF142312, 0xFFA6D99A, 0xFF2A1612, 0xFFEFA99A,
    drop(0xFF1F4A31, 0xFF3E3B1C, 0xFF1B3325), drop(0xFF1F4A31, 0xFF1F3428, 0xFF192C21), 0xFFBCD6C5, 0xFFB5DDC3, 0xFFF3B3A5)
private val Pessego = pastelLight(0xFFFCF7F3, 0xFFF6D9C9, 0xFFFAE7DC, 0xFF4A2A1E, 0xFF6E4A3C, 0xFFF1C3AB, 0xFFF9E4D8,
    0xFFE3EFE2, 0xFF2F5E3A, 0xFFF7E0E0, 0xFF8C3640, 0xFFF2E6DE,
    drop(0xFFF6CDB6, 0xFFF6C9D0, 0xFFF9DDCF), drop(0xFFF6CDB6, 0xFFF6D9C9, 0xFFFAE3D7), 0xFF644032, 0xFF2A5534, 0xFF852F3A)
private val PessegoOled = pastelOled(0xFF2A1A13, 0xFF3A261C, 0xFF140E0B, 0xFFFBE9DF, 0xFFD2AE9C, 0xFFF1C3AB, 0xFF2A1A13, 0xFF382419,
    0xFF0F2014, 0xFF9DD3A6, 0xFF2B1417, 0xFFF2A9AF,
    drop(0xFF54301E, 0xFF52222C, 0xFF3A2219), drop(0xFF54301E, 0xFF3A261C, 0xFF2F1E16), 0xFFE3C6B8, 0xFFF4CDB8, 0xFFF5B5BA)
private val Ceu = pastelLight(0xFFF3F7FB, 0xFFCFE3F2, 0xFFE0EDF7, 0xFF1E3A52, 0xFF47647C, 0xFFF4E3A8, 0xFFDFEBF6,
    0xFFE2F1EA, 0xFF2A6049, 0xFFFAE5E1, 0xFF8F3B33, 0xFFE2EAF2,
    drop(0xFFBBD8EE, 0xFFF4E6B6, 0xFFCFE3F2), drop(0xFFBBD8EE, 0xFFCFE3F2, 0xFFDAE9F5), 0xFF3B566C, 0xFF255641, 0xFF82322B)
private val CeuOled = pastelOled(0xFF12222F, 0xFF1B3142, 0xFF0C1116, 0xFFE2EEF8, 0xFF9DB7CC, 0xFFF4E3A8, 0xFF2E2610, 0xFF1A2E40,
    0xFF0E2119, 0xFF92D2B5, 0xFF2B1513, 0xFFF2AFA6,
    drop(0xFF1D4058, 0xFF4A3D18, 0xFF1A2E40), drop(0xFF1D4058, 0xFF1B3142, 0xFF16293A), 0xFFB9CEDF, 0xFFF4E3A8, 0xFFF5BAB2)

val LocalPalette = staticCompositionLocalOf { Light }

/** A paleta do tema como ela é, antes de [Palette.onGround]: os blocos brancos voltam para ela. */
val LocalPlain = staticCompositionLocalOf { Light }

/**
 * Efeito vidro: a mesma paleta, com cartões mais translúcidos e borda clara (o brilho da borda do vidro).
 * Vale para qualquer tema; nos escuros a translucidez é menor, para o texto continuar legível.
 * O fundo ganha brilhos coloridos suaves (Modifier.backdrop), que aparecem através dos cartões.
 */
fun Palette.glassy(): Palette = if (glass) this else copy(
    glass = true,
    surface = if (dark) surface.compositeOver(bg).copy(alpha = 0.66f) else Color.White.copy(alpha = 0.55f),
    rim = if (dark) text.copy(alpha = 0.13f) else Color.White.copy(alpha = 0.85f),
    // o fundo colorido passa pelos blocos: os textos usam as cores mais fortes em qualquer lugar
    muted = soft, accent = accentStrong, red = redStrong, green = greenStrong, goal = goalStrong, card = cardStrong,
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
    return if (p.dark) darkColorScheme(
        primary = p.accent, onPrimary = p.onAccent, primaryContainer = p.washBlue, onPrimaryContainer = p.text,
        secondaryContainer = p.washBlue, onSecondaryContainer = p.text, background = p.bg, onBackground = p.text,
        surface = p.sheet, onSurface = p.text, surfaceVariant = p.accent2, onSurfaceVariant = p.muted,
        surfaceContainerHigh = p.sheet, surfaceContainerHighest = p.track, surfaceContainer = p.sheet, surfaceContainerLow = p.sheet,
        error = p.red, outline = p.muted, outlineVariant = p.border,
    ) else lightColorScheme(
        primary = p.accent, onPrimary = p.onAccent, primaryContainer = p.washBlue, onPrimaryContainer = p.text,
        secondaryContainer = p.washBlue, onSecondaryContainer = p.text, background = p.bg, onBackground = p.text,
        surface = p.sheet, onSurface = p.text, surfaceVariant = p.accent2, onSurfaceVariant = p.muted,
        surfaceContainerHigh = p.sheet, surfaceContainerHighest = p.track, surfaceContainer = p.sheet, surfaceContainerLow = p.sheet,
        error = p.red, outline = p.muted, outlineVariant = p.border,
    )
}

/** Títulos e valores em negrito, textos normais: o que importa é maior, não mais pesado. */
private val typography = Typography().let { t ->
    t.copy(
        headlineMedium = t.headlineMedium.copy(fontWeight = FontWeight.Bold, fontSize = 31.sp, lineHeight = 36.sp, letterSpacing = (-0.3).sp),
        headlineSmall = t.headlineSmall.copy(fontWeight = FontWeight.Bold, fontSize = 25.sp, lineHeight = 31.sp, letterSpacing = (-0.2).sp),
        titleLarge = t.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 21.sp),
        titleMedium = t.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        bodyLarge = t.bodyLarge.copy(letterSpacing = 0.05.sp),
        bodyMedium = t.bodyMedium.copy(letterSpacing = 0.05.sp),
        bodySmall = t.bodySmall.copy(fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.1.sp),
        labelMedium = t.labelMedium.copy(fontSize = 12.5.sp, letterSpacing = 0.1.sp),
        labelSmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.1.sp),
    )
}

/** O número de cada tela, solto no fundo colorido. A altura da linha acompanha quando ele encolhe para caber. */
val GiantMoney = TextStyle(fontSize = 54.sp, lineHeight = 1.15.em, fontWeight = FontWeight.Bold, letterSpacing = (-0.03).em)
/** Valor de um bloco em destaque. */
val BigMoney = TextStyle(fontSize = 37.sp, lineHeight = 43.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp)
/** Valor de um bloco inteiro (fatura, meta, simulação). */
val MidMoney = TextStyle(fontSize = 25.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.2).sp)
/** Valor de um bloco pequeno, dois por linha. */
val TileMoney = TextStyle(fontSize = 19.sp, lineHeight = 25.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.1).sp)

@Composable
fun FinanTheme(theme: ThemeId, glass: Boolean = false, content: @Composable () -> Unit) {
    val p = resolvePalette(theme).let { if (glass) it.glassy() else it }
    CompositionLocalProvider(LocalPalette provides p, LocalPlain provides p) {
        MaterialTheme(colorScheme = scheme(p), typography = typography) {
            CompositionLocalProvider(LocalContentColor provides p.text, content = content)
        }
    }
}
