// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.screens

import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.unit.sp
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.finanplus.ui.components.AppIcon
import com.finanplus.ui.components.Ico
import com.finanplus.ui.components.IconTile
import com.finanplus.ui.components.PrimaryButton
import com.finanplus.ui.theme.Fin
import com.finanplus.ui.theme.Ground
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/**
 * Boas-vindas: o que o Finan+ faz, em 4 páginas. Aparece na primeira abertura (sem lançamentos) e pode
 * ser revista em Ajustes › Sobre. Só apresenta: não pede dados nem permissões.
 */
object Welcome {
    /** "Ver apresentação" em Ajustes */
    val reopen = MutableStateFlow(false)
}

private data class Point(val icon: Ico, val text: String)
private data class Page(val ground: Ground, val icon: Ico, val eyebrow: String, val title: String, val lead: String, val points: List<Point>)

private val PAGES = listOf(
    Page(Ground.BASE, Ico.WALLET, "Bem-vindo", "Seu dinheiro, sem complicação.",
        "O Finan+ mostra quanto você tem, quanto vai pagar e quanto vai sobrar no mês.",
        listOf(
            Point(Ico.ADD, "Registre receitas e despesas em poucos toques"),
            Point(Ico.FORECAST, "Veja o saldo de hoje e o previsto até o fim do mês"),
            Point(Ico.CALENDAR, "Acompanhe vencimentos na lista ou no calendário"),
            Point(Ico.TUNE, "Veja cada mês isolado ou com o saldo acumulado dos meses anteriores"),
        )),
    Page(Ground.CARD, Ico.CARD, "Contas e cartões", "Tudo num lugar só.",
        "Contas, dinheiro e cartões de crédito juntos, com as faturas organizadas.",
        listOf(
            Point(Ico.BANK, "Várias contas, cada uma com seu saldo"),
            Point(Ico.CARD, "Cartões com fatura, limite, parcelas e vencimento"),
            Point(Ico.RECEIPT, "Leia uma fatura ou boleto em PDF para preencher o lançamento"),
            Point(Ico.REPEAT, "Salário, aluguel e assinaturas como recorrências"),
        )),
    Page(Ground.GOAL, Ico.REPORTS, "Planejamento", "Saiba para onde vai o dinheiro.",
        "Resumos claros e ferramentas para decidir com calma.",
        listOf(
            Point(Ico.REPORTS, "Resumo do mês por categoria, com relatório em PDF"),
            Point(Ico.LIMIT, "Limites por categoria, com aviso antes de passar"),
            Point(Ico.GOAL, "Metas para guardar dinheiro com prazo"),
            Point(Ico.GROUP, "Despesas compartilhadas: divida com amigos e família e veja quem já pagou"),
            Point(Ico.ASSIST, "Assistente e simulador \"E se…?\", sem enviar nada para fora"),
        )),
    Page(Ground.GREEN, Ico.SHIELD, "Privacidade", "Seus dados ficam com você.",
        "Sem cadastro, sem anúncios e sem servidor. Código aberto (GPL-3.0).",
        listOf(
            Point(Ico.SHIELD, "Tudo criptografado neste celular"),
            Point(Ico.FINGERPRINT, "Bloqueio com PIN ou digital e \"Ocultar valores\""),
            Point(Ico.SETTINGS, "Temas claros e escuros, com efeito vidro opcional"),
            Point(Ico.REPEAT, "Backup automático criptografado numa pasta sua, até no Google Drive"),
            Point(Ico.WALLET, "Backup em arquivo, que também abre no Finan+ web e no Linux"),
        )),
)

/** [onDone] com `true` = "Já tenho um backup" (o app abre em Ajustes para restaurar). */
@Composable
fun WelcomeScreen(onDone: (restore: Boolean) -> Unit) {
    val p = Fin.c
    val pager = rememberPagerState { PAGES.size }
    val scope = rememberCoroutineScope()
    val last = pager.currentPage == PAGES.lastIndex
    BackHandler(enabled = pager.currentPage > 0) { scope.launch { pager.animateScrollToPage(pager.currentPage - 1) } }

    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    // o fundo é o do assunto da página
    com.finanplus.ui.components.ScreenBackdrop(PAGES[pager.currentPage].ground, height = 520.dp) {
        val p = Fin.c
        Column(Modifier.align(Alignment.TopCenter).widthIn(max = 600.dp).fillMaxSize().padding(top = top + 8.dp, bottom = bottom + 16.dp)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Finan+", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (!last) TextButton({ onDone(false) }) { Text("Pular", color = p.text, fontWeight = FontWeight.Bold) }
            }
            HorizontalPager(pager, Modifier.weight(1f).fillMaxWidth()) { i -> PageView(PAGES[i]) }
            // indicador de página (decorativo; a posição é anunciada no botão)
            Row(Modifier.fillMaxWidth().padding(vertical = 12.dp).clearAndSetSemantics { }, horizontalArrangement = Arrangement.Center) {
                PAGES.indices.forEach { i ->
                    val on = i == pager.currentPage
                    Box(Modifier.padding(horizontal = 4.dp).height(8.dp).width(if (on) 24.dp else 8.dp).clip(CircleShape)
                        .background(if (on) p.accent else p.muted.copy(alpha = 0.35f)))
                }
            }
            Column(Modifier.padding(horizontal = 18.dp)) {
                if (last) {
                    com.finanplus.ui.components.BlockButton("Já tenho um backup", Modifier.fillMaxWidth().padding(bottom = 8.dp), quiet = true) { onDone(true) }
                    PrimaryButton("Começar") { onDone(false) }
                } else {
                    PrimaryButton("Continuar", Modifier.semantics { contentDescription = "Continuar, página ${pager.currentPage + 1} de ${PAGES.size}" }) {
                        scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                    }
                }
            }
        }
    }
}

@Composable
private fun PageView(pg: Page) {
    val p = Fin.c
    val ink = when (pg.ground) { Ground.CARD -> p.card; Ground.GOAL -> p.goal; Ground.GREEN -> p.green; else -> p.accent }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp)) {
        Column(Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 14.dp, bottom = 18.dp)) {
            AppIcon(pg.icon, ink, size = 84.dp, filled = true)
            Text(pg.eyebrow, Modifier.padding(top = 22.dp), style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp), color = p.muted, fontWeight = FontWeight.Bold)
            Text(pg.title, style = MaterialTheme.typography.headlineLarge.copy(fontSize = 43.sp, lineHeight = 48.sp, letterSpacing = (-1.2).sp), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp).semantics { heading() })
            Text(pg.lead, style = MaterialTheme.typography.bodyLarge, color = p.muted, modifier = Modifier.padding(top = 10.dp))
        }
        com.finanplus.ui.components.Panel {
            pg.points.forEachIndexed { i, pt ->
                if (i > 0) com.finanplus.ui.components.RowRule()
                Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = 18.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                    AppIcon(Ico.CHECK_CIRCLE, p.green, size = 22.dp, filled = true)
                    Text(pt.text, Modifier.weight(1f).padding(start = 12.dp), style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp))
                }
            }
        }
        if (pg === PAGES.last()) Text(
            "Desenvolvido de forma independente por bezkyn.",
            style = MaterialTheme.typography.labelSmall, color = p.muted, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        )
    }
}
