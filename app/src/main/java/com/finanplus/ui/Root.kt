// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui

import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.graphicsLayer
import android.Manifest
import android.os.Build
import androidx.compose.ui.res.stringResource
import com.finanplus.R
import androidx.compose.animation.core.tween
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.animation.togetherWith
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finanplus.MainActivity
import com.finanplus.core.isProjected
import com.finanplus.core.AppState
import com.finanplus.core.Kind
import com.finanplus.core.Ops
import com.finanplus.core.Tx
import com.finanplus.data.DevicePrefs
import com.finanplus.data.DeviceSettings
import com.finanplus.data.LoadProblem
import com.finanplus.data.Repo
import com.finanplus.notify.Reminders
import com.finanplus.security.AppLock
import com.finanplus.ui.components.AppBackground
import com.finanplus.ui.components.DialogHost
import com.finanplus.ui.components.Dialogs
import com.finanplus.ui.components.LocalDialogs
import com.finanplus.ui.components.LocalPrivacy
import com.finanplus.ui.components.MoneyText
import com.finanplus.ui.components.br
import com.finanplus.ui.components.glassBorder
import com.finanplus.ui.screens.AccountsScreen
import com.finanplus.ui.screens.HomeScreen
import com.finanplus.ui.screens.LockScreen
import com.finanplus.ui.screens.MovesScreen
import com.finanplus.ui.screens.ReportsScreen
import com.finanplus.ui.screens.SettingsScreen
import com.finanplus.ui.screens.SheetHost
import com.finanplus.ui.theme.Fin
import com.finanplus.ui.theme.FinanTheme
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class Tab(val label: String, val icon: com.finanplus.ui.components.Ico) {
    HOME("Início", com.finanplus.ui.components.Ico.HOME), MOVES("Lançamentos", com.finanplus.ui.components.Ico.MOVES),
    ACCOUNTS("Meu dinheiro", com.finanplus.ui.components.Ico.WALLET), REPORTS("Resumo", com.finanplus.ui.components.Ico.REPORTS), PREFS("Ajustes", com.finanplus.ui.components.Ico.SETTINGS),
}

/** Folhas (formulários) abertas. Serializable para sobreviver a girar a tela e ao bloqueio. */
sealed interface Sheet : java.io.Serializable {
    /** [date]: data inicial de um lançamento novo (ex.: o dia escolhido no calendário) */
    data object AddChoice : Sheet
    /** [refundCard] = abrir já como estorno neste cartão (ESTORNOS.md) */
    data class TxEdit(val kind: Kind, val id: String? = null, val date: LocalDate? = null, val category: String? = null, val refundCard: String? = null) : Sheet
    /** [name]/[target]/[monthly]: valores iniciais de uma meta nova (ex.: vindos do simulador) */
    data class GoalEdit(val id: String? = null, val name: String = "", val target: Long = 0, val monthly: Long = 0) : Sheet
    data class AccountEdit(val id: String? = null) : Sheet
    data class CardEdit(val id: String? = null) : Sheet
    data class RecurringEdit(val id: String? = null) : Sheet
    data class LimitEdit(val category: String? = null) : Sheet
    data class PayInvoice(val cardId: String) : Sheet
    /** antecipar parcelas de uma compra no cartão ([txId] = qualquer parcela da compra; ANTECIPAR.md) */
    data class AnticipateParcels(val txId: String) : Sheet
    /** transferência entre contas: [id] = transferId (null = nova) */
    data class TransferEdit(val id: String? = null) : Sheet
    /** Meu dinheiro: detalhe do cartão (fatura, compras, histórico e editar) */
    data class CardDetail(val id: String) : Sheet
    /** assistente: perguntas, resumo e todas as dicas */
    data object Assistant : Sheet
    /** Início: como o saldo previsto do fim do mês é calculado */
    data object ForecastInfo : Sheet
    /** Resumo: o que entra neste resumo (botão "info" do cabeçalho) */
    data object SummaryInfo : Sheet
    /** Resumo: todas as categorias de despesa do período (toque em "Outras") */
    data class AllCategories(val from: java.time.LocalDate?, val to: java.time.LocalDate?) : Sheet
    /** Resumo › Evolução: detalhe de um mês (receitas, despesas, metas) */
    data class MonthDetail(val year: Int, val month: Int) : Sheet
    /** exportar relatório em PDF (período inicial opcional) */
    data class ReportPdf(val from: java.time.LocalDate? = null, val to: java.time.LocalDate? = null) : Sheet
    /** Lançamentos › Lista: período livre e situação (o ícone de ajuste ao lado do mês) */
    data object MovesFilters : Sheet
    /** simulador "E se…?" ([scenario]: save, buy, income, debt; null = escolher) */
    data class Simulator(val scenario: String? = null) : Sheet
    /**
     * ler fatura ou boleto: [cardId] = fatura deste cartão (opcional);
     * [sharedUri] = PDF recebido por "Compartilhar → Finan+" (content://, só leitura)
     */
    data class BillImport(val cardId: String? = null, val sharedUri: String? = null) : Sheet
    /** despesas compartilhadas: histórico, formulário ([id] null = nova), detalhe e pagamento de um participante */
    data object SharedList : Sheet
    data class SharedEdit(val id: String? = null) : Sheet
    data class SharedDetail(val id: String) : Sheet
    data class SharedPay(val expenseId: String, val personId: String) : Sheet
}

/** Filtros da aba Lançamentos (o período também vale para Relatórios). */
class Filters {
    var from by mutableStateOf<LocalDate?>(LocalDate.now().withDayOfMonth(1))
    var to by mutableStateOf<LocalDate?>(LocalDate.now().let { it.withDayOfMonth(it.lengthOfMonth()) })
    var query by mutableStateOf("")
    var kind by mutableStateOf<Kind?>(null)
    /** null = todos, true = realizados, false = pendentes */
    var paid by mutableStateOf<Boolean?>(null)
    fun inRange(t: Tx) = (from == null || !t.date.isBefore(from)) && (to == null || !t.date.isAfter(to))
    fun thisMonth() { val n = LocalDate.now(); from = n.withDayOfMonth(1); to = n.withDayOfMonth(n.lengthOfMonth()) }
}

/** Modo de exibição da aba Lançamentos. */
enum class MovesView { LIST, CALENDAR }

class Nav {
    var tab by mutableStateOf(Tab.HOME)
    var sheet by mutableStateOf<Sheet?>(null)
    val filters = Filters()
    /** Lançamentos: lista ou calendário */
    var movesView by mutableStateOf(MovesView.LIST)
    /** calendário: mês mostrado e dia escolhido (null = nenhum) */
    var calMonth by mutableStateOf(java.time.YearMonth.now())
    var calDay by mutableStateOf<LocalDate?>(LocalDate.now())
    /** Meu dinheiro: tela aberta (contas, dividas, limites, metas, categorias; null = visão geral) */
    var moneyPage by mutableStateOf<String?>(null)
    fun open(s: Sheet) { sheet = s }

    companion object {
        /** Aba, folha aberta e filtros sobrevivem a girar a tela, mudar a fonte e ao bloqueio do app. */
        val Saver = listSaver<Nav, Any?>(
            save = { n -> listOf(n.tab.name, n.sheet, n.filters.from, n.filters.to, n.filters.query, n.filters.kind?.name, n.filters.paid, n.movesView.name, n.calMonth, n.calDay, n.moneyPage) },
            restore = { l ->
                Nav().apply {
                    tab = runCatching { Tab.valueOf(l[0] as String) }.getOrDefault(Tab.HOME)
                    sheet = l[1] as Sheet?
                    filters.from = l[2] as LocalDate?
                    filters.to = l[3] as LocalDate?
                    filters.query = l[4] as String? ?: ""
                    filters.kind = (l[5] as String?)?.let { runCatching { Kind.valueOf(it) }.getOrNull() }
                    filters.paid = l[6] as Boolean?
                    movesView = runCatching { MovesView.valueOf(l.getOrNull(7) as String) }.getOrDefault(MovesView.LIST)
                    calMonth = l.getOrNull(8) as java.time.YearMonth? ?: java.time.YearMonth.now()
                    calDay = if (l.size > 9) l[9] as LocalDate? else LocalDate.now()
                    moneyPage = l.getOrNull(10) as String?
                }
            },
        )
    }
}

val LocalNav = staticCompositionLocalOf { Nav() }
internal val LocalTxSnackbar = staticCompositionLocalOf { SnackbarHostState() }
/** Escopo que vive tanto quanto a tela principal: o snackbar de "Despesa salva" sobrevive ao fechar o formulário. */
internal val LocalUiScope = staticCompositionLocalOf<kotlinx.coroutines.CoroutineScope?> { null }

/** Respiro no fim de toda lista: o último item sempre pode rolar até ficar acima da barra (e do + no centro dela). */
@Composable
fun bottomSpace(): Dp = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 132.dp

@Composable
fun screenPadding() = PaddingValues(start = 18.dp, end = 18.dp, top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 14.dp, bottom = bottomSpace())

@Composable
fun FinanRoot(activity: MainActivity) {
    val s by Repo.state.collectAsStateWithLifecycle()
    val dev by DevicePrefs.get(activity).flow.collectAsStateWithLifecycle()
    val locked by AppLock.locked.collectAsStateWithLifecycle()
    FinanTheme(s.theme, dev.glass) {
        val dark = Fin.c.dark
        LaunchedEffect(dark) {
            val t = android.graphics.Color.TRANSPARENT
            val style = if (dark) SystemBarStyle.dark(t) else SystemBarStyle.light(t, t)
            activity.enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
        }
        val dialogs = remember { Dialogs() }
        val nav = rememberSaveable(saver = Nav.Saver) { Nav() }
        // guarda o estado "salvável" da tela principal enquanto ela está fora da composição (app bloqueado):
        // ao desbloquear, a folha aberta e o que foi digitado continuam lá
        val holder = rememberSaveableStateHolder()
        val showLock = locked && dev.lockEnabled
        // boas-vindas: primeira abertura (sem lançamentos) ou "Ver apresentação" em Ajustes; quem já tem dados não vê
        val prefs = DevicePrefs.get(activity)
        var firstRun by rememberSaveable { mutableStateOf(!prefs.welcomeSeen && s.txs.isEmpty()) }
        LaunchedEffect(Unit) { if (!firstRun && !prefs.welcomeSeen) prefs.welcomeSeen = true }
        val reopen by com.finanplus.ui.screens.Welcome.reopen.collectAsStateWithLifecycle()
        val showWelcome = firstRun || reopen
        // Bloqueou: fecha qualquer diálogo aberto. Um AlertDialog é uma janela própria e ficaria utilizável por cima
        // da tela de bloqueio (ex.: "Definir PIN" deixado aberto permitia trocar o PIN sem saber o atual).
        LaunchedEffect(showLock) { if (showLock) dialogs.close() }
        // busca de atualizações no GitHub (ATUALIZACOES.md): só se o usuário ligou, no máximo uma vez por dia
        LaunchedEffect(dev.updateCheck) { if (dev.updateCheck) com.finanplus.data.Updates.checkIfDue(activity) }
        // PDF recebido por "Compartilhar → Finan+": abre a leitura da fatura só depois do desbloqueio
        val shared by com.finanplus.ui.screens.SharedBill.pending.collectAsStateWithLifecycle()
        LaunchedEffect(shared, showLock) {
            val p = shared
            if (p != null && !showLock) { nav.open(p); com.finanplus.ui.screens.SharedBill.pending.value = null }
        }
        // atalho do ícone do app (ATALHOS.md): abre a tela pedida só depois do desbloqueio e fora das boas-vindas
        val shortcut by com.finanplus.ui.screens.AppShortcuts.pending.collectAsStateWithLifecycle()
        LaunchedEffect(shortcut, showLock, showWelcome) {
            val p = shortcut
            if (p != null && !showLock && !showWelcome) { nav.open(p); com.finanplus.ui.screens.AppShortcuts.pending.value = null }
        }
        CompositionLocalProvider(LocalDialogs provides dialogs, LocalPrivacy provides s.privacy) {
            AppBackground {
                // Bloqueado: o conteúdo do app nem é composto (nada acessível por trás).
                if (showLock) LockScreen(activity, dev)
                else if (showWelcome) com.finanplus.ui.screens.WelcomeScreen { restore ->
                    prefs.welcomeSeen = true; firstRun = false; com.finanplus.ui.screens.Welcome.reopen.value = false
                    nav.tab = if (restore) Tab.PREFS else Tab.HOME
                }
                else holder.SaveableStateProvider("main") { MainScaffold(s, dev, activity, nav) }
            }
            if (!showLock) DialogHost(dialogs)
            // acesso pela rede: "Permitir <navegador>?" aparece em qualquer tela, só com o app desbloqueado
            if (!showLock) com.finanplus.lan.LanPairPrompt(dialogs)
        }
    }
}

@Composable
private fun MainScaffold(s: AppState, dev: DeviceSettings, activity: MainActivity, nav: Nav) {
    // Voltar: fecha a folha aberta (o próprio ModalBottomSheet trata) e depois volta para o Início.
    BackHandler(enabled = nav.tab != Tab.HOME && nav.sheet == null) { nav.tab = Tab.HOME }

    // Android 13+: pede a permissão de notificação na primeira abertura (uma vez só).
    val ctx = LocalContext.current
    val txSnackbarState = remember { SnackbarHostState() }
    val uiScope = rememberCoroutineScope()
    val prefs = DevicePrefs.get(ctx)
    val askNotif = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted -> prefs.update { it.copy(notifications = granted) } }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 && dev.notifications && !Reminders.canNotify(ctx) && !prefs.askedNotifications) {
            prefs.askedNotifications = true
            askNotif.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    // cartão e limite especial deixam de ser categorias; Empréstimo vira Dívidas. Roda sempre que as categorias
    // mudam (abrir o app, desbloquear, restaurar um backup): os dados podem chegar depois da primeira composição.
    LaunchedEffect(s.cats) { if (com.finanplus.core.TxForm.migrate(Repo.state.value) != null) Repo.migrateCategories() }

    // "hoje" dinâmico: muda na meia-noite, ao voltar ao app e se a data do aparelho mudar
    val today = com.finanplus.ui.components.rememberToday()
    LaunchedEffect(today) {
        Repo.runRecurring(today) // virou o mês com o app aberto
        // o filtro estava no mês anterior inteiro (o padrão "este mês" de ontem): acompanha a virada
        val prev = today.minusMonths(1)
        val f = nav.filters
        if (f.from == prev.withDayOfMonth(1) && f.to == prev.withDayOfMonth(prev.lengthOfMonth())) f.thisMonth()
        // calendário parado em "hoje" (ontem): acompanha a virada do dia e do mês
        val yesterday = today.minusDays(1)
        if (nav.calDay == yesterday && nav.calMonth == java.time.YearMonth.from(yesterday)) {
            nav.calDay = today; nav.calMonth = java.time.YearMonth.from(today)
        }
    }
    var reaskProblem by remember { mutableIntStateOf(0) }
    // Abas lado a lado: deslizar para o lado passa para a vizinha.
    // Os botões da barra inferior continuam funcionando; os dois caminhos mudam o mesmo nav.tab.
    val homeListState = rememberLazyListState()
    val movesListState = rememberLazyListState()
    // Ajustes não é aba da barra (fica na engrenagem do Início, NAVEGACAO.md): o deslize lateral passa só
    // pelas 4 abas e para em Resumo; Ajustes abre por cima, sem página "fantasma" depois de Resumo.
    val swipeTabs = Tab.entries.filter { it != Tab.PREFS }
    val pager = androidx.compose.foundation.pager.rememberPagerState(initialPage = swipeTabs.indexOf(nav.tab).coerceAtLeast(0)) { swipeTabs.size }
    // tocou num botão da barra (ou "Voltar" para o Início): leva o pager até a aba
    LaunchedEffect(nav.tab) {
        val i = swipeTabs.indexOf(nav.tab)
        if (i >= 0 && pager.currentPage != i) pager.animateScrollToPage(i)
    }
    // O pager parou: a aba atual passa a ser a página em que ele parou.
    // Observa o PAR (rolando?, página onde parou): com gestos rápidos em sequência, a página pode mudar
    // ainda durante o próximo gesto; observando só a página, essa parada final se perdia e a barra
    // ficava marcando outra aba (e o app tentava voltar para ela, brigando com o dedo).
    LaunchedEffect(pager) {
        androidx.compose.runtime.snapshotFlow { pager.isScrollInProgress to pager.settledPage }.collect { (moving, page) ->
            if (!moving && nav.tab != Tab.PREFS && nav.tab != swipeTabs[page]) nav.tab = swipeTabs[page]
        }
    }
    // a barra acompanha o gesto na hora: marca a página para onde o pager está indo
    val shownTab = if (nav.tab == Tab.PREFS) Tab.PREFS else swipeTabs[pager.targetPage]
    // Barra que recolhe ao rolar a lista para baixo e volta inteira ao rolar para cima (ou ao trocar de aba).
    // Só olha o movimento vertical: o deslize entre abas (horizontal) não mexe nela.
    val navCollapsed = remember { mutableStateOf(false) }
    val collapseOnScroll = remember {
        object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
            override fun onPreScroll(available: androidx.compose.ui.geometry.Offset, source: androidx.compose.ui.input.nestedscroll.NestedScrollSource): androidx.compose.ui.geometry.Offset {
                if (available.y < -8f) navCollapsed.value = true else if (available.y > 8f) navCollapsed.value = false
                return androidx.compose.ui.geometry.Offset.Zero
            }
        }
    }
    LaunchedEffect(shownTab, nav.sheet) { navCollapsed.value = false }
    CompositionLocalProvider(
        LocalNav provides nav,
        LocalTxSnackbar provides txSnackbarState,
        LocalUiScope provides uiScope,
        com.finanplus.ui.components.LocalToday provides today,
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            androidx.compose.foundation.pager.HorizontalPager(
                pager, Modifier.fillMaxSize().nestedScroll(collapseOnScroll), key = { swipeTabs[it].name },
                // folha (formulário) ou Ajustes aberto: sem troca de aba por gesto por trás
                userScrollEnabled = nav.sheet == null && nav.tab != Tab.PREFS,
            ) { page ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    when (swipeTabs[page]) {
                        Tab.HOME -> HomeScreen(s, homeListState)
                        Tab.MOVES -> MovesScreen(s, movesListState)
                        Tab.ACCOUNTS -> AccountsScreen(s)
                        Tab.REPORTS -> ReportsScreen(s)
                        Tab.PREFS -> Unit
                    }
                }
            }
            // Ajustes: por cima das abas, aberto pela engrenagem; "Voltar" leva ao Início, como antes.
            // Abre como um círculo que cresce a partir da engrenagem e, ao voltar, encolhe até ela.
            val prefsOpen = nav.tab == Tab.PREFS
            val reveal = remember { androidx.compose.animation.core.Animatable(if (prefsOpen) 1f else 0f) }
            LaunchedEffect(prefsOpen) {
                reveal.animateTo(
                    if (prefsOpen) 1f else 0f,
                    tween(if (prefsOpen) 460 else 320, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                )
            }
            if (prefsOpen || reveal.value > 0f) Box(
                Modifier.fillMaxSize()
                    .graphicsLayer { clip = true; shape = RevealShape(reveal.value, com.finanplus.ui.screens.SettingsOpen.origin.value) }
                    .background(Fin.c.bg).nestedScroll(collapseOnScroll),
                contentAlignment = Alignment.TopCenter,
            ) { SettingsScreen(s, dev, activity) }
            // Faixa atrás da barra de status: o conteúdo rolado não fica sob os ícones do sistema.
            // com o efeito vidro, levemente translúcida: os brilhos do fundo continuam até o topo
            Box(Modifier.align(Alignment.TopCenter).fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(if (Fin.c.glass) Fin.c.bg.copy(alpha = 0.9f) else Fin.c.bg))
            // voltar ao topo (barra recolhida): só as listas do Início e de Lançamentos
            val topList = when (shownTab) { Tab.HOME -> homeListState; Tab.MOVES -> movesListState; else -> null }
            BottomNav(
                nav, shownTab, collapsed = navCollapsed.value,
                onExpand = { navCollapsed.value = false },
                onTop = topList?.let { l -> { uiScope.launch { l.animateScrollToItem(0) }; navCollapsed.value = false } },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
            SnackbarHost(
                hostState = txSnackbarState,
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                    .padding(start = 12.dp, end = 12.dp, bottom = 116.dp).widthIn(max = 420.dp),
            )
            SaveErrorBanner(Modifier.align(Alignment.TopCenter)) { reaskProblem++ }
            // Receita e Despesa (novo e editar): tela cheia por cima de tudo (LANCAMENTO-NOVA-TELA.md)
            nav.sheet?.let { sh -> if (sh is Sheet.TxEdit && com.finanplus.ui.screens.usesTxScreen(s, sh)) key(sh) { com.finanplus.ui.screens.TxScreen(s, sh) { nav.sheet = null } } }
        }
        nav.sheet?.let { sh -> if (!(sh is Sheet.TxEdit && com.finanplus.ui.screens.usesTxScreen(s, sh))) key(sh) { SheetHost(s, sh) { nav.sheet = null } } }
        ProblemNotice(reaskProblem)
    }
}

/**
 * Barra inferior (NAVEGACAO.md): Início, Lançamentos, o + no centro, Meu dinheiro e Resumo. Ajustes fica na
 * engrenagem do topo do Início (e deslizando além do Resumo). Tocar no + abre o menu de movimentações; segurar
 * abre direto uma despesa nova. Ao rolar uma lista para baixo, a barra recolhe numa pílula com a aba atual,
 * o + e "voltar ao topo"; volta inteira ao rolar para cima, tocar na aba ou trocar de aba.
 */
@Composable
private fun BottomNav(nav: Nav, shown: Tab, collapsed: Boolean, onExpand: () -> Unit, onTop: (() -> Unit)?, modifier: Modifier) {
    val p = Fin.c
    // Sem faixa de fundo atrás da barra: ela flutua sobre o fundo (como na web e na barra recolhida). A faixa
    // antiga, com o espaço extra para o + subir, aparecia como um retângulo claro acima da barra, que não
    // acompanhava o degradê do fundo. O respiro no fim das listas (bottomSpace) evita o conteúdo preso atrás dela.
    Box(
        modifier.fillMaxWidth().navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.animation.AnimatedContent(
            targetState = collapsed,
            transitionSpec = {
                (androidx.compose.animation.fadeIn(tween(180)) + androidx.compose.animation.scaleIn(tween(180), initialScale = 0.92f))
                    .togetherWith(androidx.compose.animation.fadeOut(tween(120)))
            },
            contentAlignment = Alignment.BottomCenter,
            label = "barra recolhida",
        ) { small ->
            if (small) CollapsedNav(nav, shown, onExpand, onTop)
            else Row(
                Modifier.padding(horizontal = 12.dp, vertical = 12.dp).widthIn(max = 536.dp).fillMaxWidth()
                    // sem recorte (clip): sombras e áreas de toque permanecem visíveis.
                    .shadow(16.dp, RoundedCornerShape(32.dp), clip = false, ambientColor = p.accent, spotColor = p.accent)
                    .background(p.surface.compositeOver(p.bg), RoundedCornerShape(32.dp)).glassBorder(p, RoundedCornerShape(32.dp))
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NavItem(Tab.HOME, nav, shown, Modifier.weight(1f))
                NavItem(Tab.MOVES, nav, shown, Modifier.weight(1f))
                // o + fica centralizado na barra, na mesma linha das abas
                AddButton(nav, Modifier.padding(horizontal = 4.dp), size = 56.dp)
                NavItem(Tab.ACCOUNTS, nav, shown, Modifier.weight(1f))
                NavItem(Tab.REPORTS, nav, shown, Modifier.weight(1f))
            }
        }
    }
}

/** Barra recolhida: a aba atual (toque abre a barra inteira), o + e "voltar ao topo". */
@Composable
private fun CollapsedNav(nav: Nav, shown: Tab, onExpand: () -> Unit, onTop: (() -> Unit)?) {
    val p = Fin.c
    Row(
        Modifier.padding(bottom = 14.dp)
            .shadow(12.dp, RoundedCornerShape(26.dp), clip = false)
            .background(p.surface.compositeOver(p.bg), RoundedCornerShape(26.dp)).glassBorder(p, RoundedCornerShape(26.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClickLabel = "Mostrar a navegação", onClick = onExpand)
                .semantics { contentDescription = "${shown.label}: mostrar a navegação" },
            contentAlignment = Alignment.Center,
        ) { com.finanplus.ui.components.AppIcon(shown.icon, p.accent, size = 22.dp, filled = true) }
        AddButton(nav, size = 44.dp)
        if (onTop != null) Box(
            Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onTop)
                .semantics { contentDescription = "Voltar ao topo" },
            contentAlignment = Alignment.Center,
        ) { com.finanplus.ui.components.AppIcon(com.finanplus.ui.components.Ico.UP, p.muted, size = 22.dp) }
    }
}

/** O + da barra: toque abre o menu de movimentações; segurar abre direto uma despesa nova. */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun AddButton(nav: Nav, modifier: Modifier = Modifier, size: Dp) {
    val p = Fin.c
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    Box(
        modifier.size(size)
            .shadow(8.dp, CircleShape)
            .clip(CircleShape)
            .background(p.fab ?: p.accent)
            .combinedClickable(
                role = Role.Button,
                onClickLabel = "Adicionar movimentação",
                onLongClickLabel = "Nova despesa",
                onLongClick = {
                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                    nav.open(Sheet.TxEdit(Kind.EXPENSE))
                },
                onClick = { nav.open(Sheet.AddChoice) },
            )
            .semantics { contentDescription = "Adicionar movimentação" },
        contentAlignment = Alignment.Center,
    ) {
        com.finanplus.ui.components.AppIcon(com.finanplus.ui.components.Ico.ADD, p.onFab ?: p.onAccent, size = if (size >= 56.dp) 28.dp else 24.dp)
    }
}

/** Uma aba da barra inferior. */
@Composable
private fun NavItem(t: Tab, nav: Nav, shown: Tab, modifier: Modifier) {
    val p = Fin.c
    val on = shown == t
    Column(
        modifier.height(58.dp).clip(RoundedCornerShape(20.dp))
            .background(if (on) p.navActive ?: p.accent.copy(alpha = 0.15f) else androidx.compose.ui.graphics.Color.Transparent)
            .clickable(role = Role.Tab) { nav.tab = t }
            .semantics { selected = on; contentDescription = t.label },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // temas pastel: a aba ativa usa a cor do texto sobre o fundo suave (navActive)
        val onColor = if (p.navActive != null) p.text else p.accent
        com.finanplus.ui.components.AppIcon(t.icon, if (on) onColor else p.muted, size = 22.dp, filled = on)
        Text(
            t.label,
            fontSize = 10.sp,
            color = if (on) onColor else p.muted,
            fontWeight = if (on) FontWeight.ExtraBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Linha de lançamento: toque abre a edição; a ação textual pede confirmação antes de mudar a situação. */
@Composable
fun TxRow(t: Tx, s: AppState, onToggle: () -> Unit, onOpen: () -> Unit) {
    val p = Fin.c
    val today = com.finanplus.ui.components.LocalToday.current
    val nav = LocalNav.current
    val dialogs = LocalDialogs.current
    val scope = rememberCoroutineScope()
    val snackbar = LocalTxSnackbar.current
    // recorrência prevista (mês que ainda não chegou): não existe no estado; tocar abre a recorrência
    val projected = t.isProjected
    // transferência entre contas: os dois lados aparecem (um em cada conta), em cor neutra
    val transfer = if (t.isTransfer) com.finanplus.core.Transfers.legsOf(s, t) else null
    val open: () -> Unit = if (projected) ({ nav.open(Sheet.RecurringEdit(t.recurringId)) }) else onOpen
    val status = when {
        projected -> "Prevista · recorrência"
        t.isGoal -> if (t.kind == Kind.EXPENSE) "Guardado na meta" else "Retirado da meta"
        t.isTransfer -> transfer?.let { l ->
            if (t.kind == Kind.EXPENSE) stringResource(R.string.transfer_row_sent, s.account(l.toId)?.name ?: "Conta")
            else stringResource(R.string.transfer_row_received, s.account(l.fromId)?.name ?: "Conta")
        } ?: stringResource(R.string.transfer_title)
        t.isRefund -> "Estorno no cartão"
        t.isCard -> "No cartão"
        !t.paid && t.date.isBefore(today) -> if (t.kind == Kind.INCOME) "Vencida · a receber" else "Vencida · a pagar"
        !t.paid -> if (t.kind == Kind.INCOME) "A receber" else "A pagar"
        t.kind == Kind.INCOME -> "Recebida"
        else -> "Paga"
    }
    val statusColor = when {
        t.isGoal -> p.goal
        t.isTransfer -> p.muted
        !t.paid && t.date.isBefore(today) -> p.red
        t.paid && t.kind == Kind.INCOME -> p.green
        t.paid && t.kind == Kind.EXPENSE -> p.green
        t.isCard -> p.card
        else -> p.muted
    }
    val dateLabel = buildString {
        append(t.date.br())
        if (t.paid && t.scheduledDate != null) append(" · previsto ").append(t.scheduledDate.br())
    }
    // a conta só aparece quando existe mais de uma; o cartão aparece sempre (é a forma de pagamento)
    val where = if (t.isCard) "Cartão " + (s.card(t.cardId)?.name ?: "") else if (s.accounts.size > 1) s.account(t.accountId)?.name ?: "Conta" else null
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(20.dp)).background(p.surface).glassBorder(p, RoundedCornerShape(20.dp)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier.weight(1f).clickable(role = Role.Button, onClick = open).padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // ícone da categoria num quadrado na cor do tipo (despesa, receita, meta; previsto = neutro)
            com.finanplus.ui.components.CategoryTile(com.finanplus.core.TxForm.displayCategory(t.category), com.finanplus.ui.components.txTone(t.kind, t.isGoal, neutral = projected || t.isTransfer, card = t.isCard || t.cardPayment.isNotEmpty()))
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                // nome em até duas linhas, sem cortar no meio (PDF de redesign)
                Text(com.finanplus.core.Words.ordinal(t.desc), fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(listOfNotNull(com.finanplus.core.Words.ordinal(com.finanplus.core.TxForm.displayCategory(t.category)), where).joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = p.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                // anotação (ANOTACOES.md): só a primeira linha com texto, em itálico
                val noteLine = t.note.lineSequence().firstOrNull { it.isNotBlank() }?.trim()
                if (noteLine != null) Text(noteLine, style = MaterialTheme.typography.bodySmall.copy(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic), color = p.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("$status · $dateLabel", style = MaterialTheme.typography.bodySmall, color = statusColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            // reserva para meta: sai do saldo ("−"), no âmbar das metas; nunca é chamada de despesa;
            // retirada da meta: volta para a conta, então "+" em verde, como uma entrada
            // estorno no cartão: valor que volta na fatura ("+" em verde; o dado é negativo, ESTORNOS.md)
            MoneyText(kotlin.math.abs(t.value), prefix = when { t.isRefund -> "+ "; t.kind == Kind.EXPENSE -> "− "; else -> "+ " },
                color = when { t.isTransfer -> p.text; t.isRefund -> p.green; t.isGoal && t.kind == Kind.EXPENSE -> p.goal; t.kind == Kind.EXPENSE -> p.red; else -> p.green },
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.ExtraBold))
        }
        // compra no cartão e pagamento de fatura não alternam pago/pendente (ver Ops.canTogglePaid)
        if (projected) Box(Modifier.size(48.dp).semantics { contentDescription = "Previsto: lançamento criado quando o mês chegar" }, contentAlignment = Alignment.Center) {
            com.finanplus.ui.components.AppIcon(com.finanplus.ui.components.Ico.REPEAT, p.muted, size = 20.dp)
        }
        else if (!Ops.canTogglePaid(t)) Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            com.finanplus.ui.components.AppIcon(if (t.isGoal) com.finanplus.ui.components.Ico.GOAL else if (t.isTransfer) com.finanplus.ui.components.Ico.TRANSFER else com.finanplus.ui.components.Ico.CARD, p.muted, size = 20.dp)
        }
        else {
            val action = if (t.kind == Kind.INCOME) "recebido" else "pago"
            Box(
                Modifier.padding(end = 4.dp).size(48.dp).clip(CircleShape)
                    .clickable(role = Role.Button) {
                        dialogs.confirm(
                            if (t.paid) "Desfazer confirmação?" else if (t.kind == Kind.INCOME) "Confirmar recebimento?" else "Confirmar pagamento?",
                            if (t.paid) "Marcar “${t.desc}” como pendente novamente?" else "Marcar “${t.desc}” como $action?",
                            ok = if (t.paid) "Marcar pendente" else "Confirmar",
                            danger = t.paid,
                            onOk = {
                                onToggle()
                                scope.launch {
                                    val result = snackbar.showSnackbar(
                                        message = if (t.paid) "Movimentação voltou para pendente." else "Movimentação marcada como $action.",
                                        actionLabel = "Desfazer",
                                        withDismissAction = true,
                                        duration = SnackbarDuration.Short,
                                    )
                                    if (result == SnackbarResult.ActionPerformed) onToggle()
                                }
                            },
                        )
                    }
                    .semantics {
                        contentDescription = if (t.paid) "Desfazer confirmação: $action" else "Marcar como $action"
                        stateDescription = status
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier.size(34.dp).clip(CircleShape)
                        .background(if (t.paid) p.green else androidx.compose.ui.graphics.Color.Transparent)
                        .border(2.dp, if (t.paid) p.green else p.muted, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (t.paid) com.finanplus.ui.components.AppIcon(com.finanplus.ui.components.Ico.CHECK, p.onAccent, size = 19.dp)
                }
            }
        }
    }
}


/** Aviso fixo no topo quando as alterações não estão sendo salvas (falha de gravação ou arquivo pendente de decisão). */
@Composable
private fun SaveErrorBanner(modifier: Modifier, onResolve: () -> Unit) {
    val err by Repo.saveError.collectAsStateWithLifecycle()
    val problem by Repo.problem.collectAsStateWithLifecycle()
    val msg = err ?: return
    val p = Fin.c
    Row(
        modifier.padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 6.dp, start = 12.dp, end = 12.dp)
            .widthIn(max = 600.dp).fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(p.red.copy(alpha = 0.16f).compositeOver(p.bg))
            .border(1.dp, p.red.copy(alpha = 0.5f), RoundedCornerShape(18.dp)).padding(horizontal = 12.dp, vertical = 10.dp)
            .semantics { liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        com.finanplus.ui.components.AppIcon(com.finanplus.ui.components.Ico.WARNING, p.red, size = 20.dp)
        Text(msg, Modifier.weight(1f).padding(horizontal = 10.dp), style = MaterialTheme.typography.bodySmall, color = p.text)
        if (problem != null) com.finanplus.ui.components.Pill("Resolver", onClick = onResolve)
    }
}

/**
 * Problemas ao abrir os dados. Nada é gravado por cima do arquivo até o usuário escolher:
 * "Tentar de novo" (erro do Keystore), "Começar do zero" (com cópia cifrada guardada) ou salvar a cópia.
 * "Decidir depois" fecha o aviso; o aviso fixo no topo continua e reabre esta pergunta.
 */
@Composable
private fun ProblemNotice(reask: Int) {
    val problem by Repo.problem.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val dialogs = LocalDialogs.current
    val scope = rememberCoroutineScope()
    val saveCopy = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        com.finanplus.security.AppLock.endExternal()
        val p = Repo.problem.value
        if (uri != null && p is LoadProblem.Invalid) {
            val ok = runCatching { ctx.contentResolver.openOutputStream(uri, "wt")?.use { it.write(p.raw.toByteArray()) } != null }.getOrDefault(false)
            if (ok) Repo.startFresh() else dialogs.notice("Não foi possível salvar", "A cópia não foi gravada. Escolha outro local e tente de novo.")
        }
    }
    LaunchedEffect(problem, reask) {
        when (val p = problem) {
            null -> {}
            is LoadProblem.KeystoreError -> dialogs.confirm(
                "Chave de criptografia indisponível",
                "O Android não liberou a chave que protege seus dados agora (isso pode acontecer logo após ligar ou atualizar o aparelho). " +
                    "Seus dados continuam guardados e nada foi alterado. Tente de novo; se continuar, reinicie o aparelho.",
                ok = "Tentar de novo", cancel = "Outras opções",
                onCancel = {
                    dialogs.confirm(
                        "Outras opções",
                        "Começar do zero deixa o app vazio. O arquivo atual fica guardado, cifrado, e pode voltar a abrir depois. " +
                            "Se você tem um Backup JSON, restaure-o em Ajustes › Dados.",
                        ok = "Começar do zero", cancel = "Decidir depois", danger = true,
                    ) { Repo.startFresh() }
                },
            ) {
                scope.launch(kotlinx.coroutines.Dispatchers.IO) { Repo.retryLoad() }
            }
            is LoadProblem.Unreadable -> dialogs.confirm(
                "Dados não puderam ser abertos",
                "Os dados salvos neste aparelho não puderam ser decifrados (isso acontece, por exemplo, depois de restaurar o sistema). " +
                    (if (p.copied) "Uma cópia cifrada do arquivo foi guardada. " else "Não foi possível guardar uma cópia do arquivo (verifique o espaço livre); começar do zero o descarta. ") +
                    "Nada é salvo até você escolher. Se você tem um Backup JSON, comece do zero e restaure-o em Ajustes › Dados.",
                ok = "Começar do zero", cancel = "Decidir depois", danger = !p.copied,
            ) { Repo.startFresh() }
            is LoadProblem.Invalid -> dialogs.confirm(
                "Dados danificados",
                "Os dados salvos estavam danificados e não puderam ser abertos. Deseja salvar o conteúdo original num arquivo, para tentar recuperá-lo?",
                ok = "Salvar cópia", cancel = "Outras opções",
                onCancel = {
                    dialogs.confirm(
                        "Outras opções",
                        "Começar do zero deixa o app vazio. Se você tem um Backup JSON, restaure-o em Ajustes › Dados.",
                        ok = "Começar do zero", cancel = "Decidir depois", danger = true,
                        // com a cópia cifrada guardada, fecha o aviso; se a gravação estiver bloqueada, o aviso fixo no topo reabre a pergunta
                        onCancel = { Repo.dismissProblem() },
                    ) { Repo.startFresh() }
                },
            ) {
                com.finanplus.security.AppLock.allowExternalOnce()
                saveCopy.launch("finan-plus-dados-danificados-${LocalDate.now()}.json")
            }
            is LoadProblem.Dropped -> { dialogs.notice("Dados revisados", "${com.finanplus.core.Words.count(p.count, "registro inválido foi ignorado", "registros inválidos foram ignorados")} ao abrir os dados."); Repo.dismissProblem() }
        }
    }
}

/**
 * Círculo que cresce de [origin] (a engrenagem do Início) até cobrir a tela: [progress] 0 = um ponto, 1 = tela toda.
 * Sem origem conhecida (ex.: aberto por "Recursos do app" antes de o Início aparecer), parte do canto superior direito.
 */
private class RevealShape(private val progress: Float, private val origin: androidx.compose.ui.geometry.Offset?) : androidx.compose.ui.graphics.Shape {
    override fun createOutline(
        size: androidx.compose.ui.geometry.Size,
        layoutDirection: androidx.compose.ui.unit.LayoutDirection,
        density: androidx.compose.ui.unit.Density,
    ): androidx.compose.ui.graphics.Outline {
        if (progress >= 1f) return androidx.compose.ui.graphics.Outline.Rectangle(size.toRect())
        val o = origin ?: androidx.compose.ui.geometry.Offset(size.width - with(density) { 44.dp.toPx() }, with(density) { 72.dp.toPx() })
        val far = kotlin.math.hypot(kotlin.math.max(o.x, size.width - o.x), kotlin.math.max(o.y, size.height - o.y))
        val r = far * progress
        return androidx.compose.ui.graphics.Outline.Generic(
            androidx.compose.ui.graphics.Path().apply { addOval(androidx.compose.ui.geometry.Rect(o, r)) },
        )
    }
}
