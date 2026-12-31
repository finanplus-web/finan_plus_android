// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.screenshots

import android.app.Application
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.finanplus.MainActivity
import com.finanplus.core.AppState
import com.finanplus.core.ThemeId
import com.finanplus.data.DevicePrefs
import com.finanplus.data.Repo
import com.finanplus.ui.Sheet
import com.finanplus.core.Kind
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Fotos do visual "Hoje em um relance" em todas as telas e nos temas, para conferir uma mudança de desenho de uma vez.
 * Só roda com `-PfinanScreenshots=true`. `FOTOS` = pasta de saída; `FOTOS_LETRA` = tamanho da letra do sistema (ex.: 2.0).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class, qualifiers = "w390dp-h844dp-port-xhdpi")
@OptIn(ExperimentalRoborazziApi::class)
class RelanceTest {
    @get:Rule val compose = createEmptyComposeRule()
    private val dir = File(System.getenv("FOTOS") ?: "build/fotos").apply { mkdirs() }

    // o vidro fica guardado no aparelho: sem isto, ele passaria para as fotos dos outros temas
    @org.junit.After fun semVidro() { DevicePrefs.get(ApplicationProvider.getApplicationContext<Application>()).update { it.copy(glass = false) } }

    private fun shot(name: String) { compose.waitForIdle(); captureScreenRoboImage(File(dir, "$name.png").path) }
    private fun tab(label: String) {
        compose.onNode(hasContentDescription(label) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)).performClick(); compose.waitForIdle()
    }

    private fun open(s: AppState, block: (ActivityScenario<MainActivity>) -> Unit) {
        System.getenv("FOTOS_LETRA")?.toFloatOrNull()?.let { RuntimeEnvironment.setFontScale(it) }
        val app = ApplicationProvider.getApplicationContext<Application>()
        DevicePrefs.get(app).askedNotifications = true
        DevicePrefs.get(app).welcomeSeen = true
        DevicePrefs.get(app).update { it.copy(updateReminderDismissed = true) }
        Repo.showForScreenshots(s)
        ActivityScenario.launch(MainActivity::class.java).use(block)
    }

    private fun abas(prefix: String, s: AppState) = open(s) {
        shot("$prefix-1-inicio")
        tab("Lançamentos"); shot("$prefix-2-lancamentos")
        tab("Meu dinheiro"); shot("$prefix-3-dinheiro")
        tab("Resumo"); shot("$prefix-4-resumo")
    }

    private val demo get() = DemoData.state()

    @Test fun claro() = abas("claro", demo.copy(theme = ThemeId.LIGHT))
    @Test fun oled() = abas("oled", demo.copy(theme = ThemeId.OLED))
    @Test fun salvia() = abas("salvia", demo.copy(theme = ThemeId.SALVIA))
    @Test fun pessegoOled() = abas("pessegooled", demo.copy(theme = ThemeId.PESSEGO_OLED))
    @Test fun lavanda() = abas("lavanda", demo.copy(theme = ThemeId.LAVANDA))
    @Test fun ceuOled() = abas("ceuoled", demo.copy(theme = ThemeId.CEU_OLED))
    @Test fun oculto() = abas("oculto", demo.copy(theme = ThemeId.LIGHT, privacy = true))
    @Test fun vazio() = abas("vazio", AppState(theme = ThemeId.LIGHT))
    @Test fun vidro() { DevicePrefs.get(ApplicationProvider.getApplicationContext<Application>()).update { it.copy(glass = true) }; abas("vidro", demo.copy(theme = ThemeId.LIGHT)) }

    /** Telas de dentro: calendário, páginas de Meu dinheiro e de Ajustes, e "Mais opções". */
    @Test fun paginas() = open(demo.copy(theme = ThemeId.LIGHT)) {
        fun desc(d: String) { compose.onNode(hasContentDescription(d) and androidx.compose.ui.test.hasClickAction()).performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick); compose.waitForIdle() }
        fun texto(t: String) { compose.onNode(androidx.compose.ui.test.hasText(t) and androidx.compose.ui.test.hasClickAction()).performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick); compose.waitForIdle() }
        fun bloco(t: String) { compose.onNode(androidx.compose.ui.test.hasText(t, substring = true) and androidx.compose.ui.test.hasClickAction()).performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick); compose.waitForIdle() }
        tab("Lançamentos"); desc("Visualização em calendário"); shot("claro-p-calendario"); desc("Visualização em lista")
        tab("Meu dinheiro"); desc("Contas e cartões"); shot("claro-p-contas"); desc("Voltar para Meu dinheiro")
        for (t in listOf("Metas", "Limites", "Dívidas", "Categorias")) { bloco(t); shot("claro-p-" + t.lowercase()); desc("Voltar para Meu dinheiro") }
        tab("Início"); desc("Ajustes"); shot("claro-p-ajustes")
        for (t in listOf("Aparência", "Recursos do app", "Privacidade e segurança", "Dados e backup", "Apoiar o Finan+")) { com.finanplus.ui.screens.SettingsOpen.page.value = t; compose.waitForIdle(); shot("claro-p-aj-" + t.take(6).trim()); desc("Voltar para Ajustes") }
        com.finanplus.ui.screens.AppShortcuts.pending.value = Sheet.TxEdit(Kind.EXPENSE); compose.waitForIdle()
        texto("Mais opções"); shot("claro-p-mais-opcoes")
    }

    /** Cume: tela, partes, números e o bloco em Meu dinheiro; trocar a divisão e salvar os números muda os dados. */
    private fun cume(prefix: String, base: AppState) = open(base) {
        fun tap(m: SemanticsMatcher) { compose.onNode(m and androidx.compose.ui.test.hasClickAction()).performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick); compose.waitForIdle() }
        fun texto(t: String) = tap(androidx.compose.ui.test.hasText(t, substring = true))
        fun ate(t: String) { compose.onNode(androidx.compose.ui.test.hasText(t, substring = true)).performScrollTo(); compose.waitForIdle() }
        tab("Meu dinheiro"); ate("Cume"); shot("$prefix-c-0-dinheiro"); texto("Cume"); shot("$prefix-c-1-cume")
        ate("Entra no mês"); shot("$prefix-c-2-mes"); ate("Pagar as contas"); shot("$prefix-c-2-partes")
        tap(hasContentDescription("Próximo mês")); ate("Entra no mês"); shot("$prefix-c-6-proximo")
        if (base.txs.isNotEmpty()) {
            texto("Alocar pelo cálculo"); kotlin.test.assertEquals(1, Repo.state.value.cume.alloc.size); shot("$prefix-c-7-alocado"); ate("Livre"); shot("$prefix-c-8-alocado")
            texto("Pagar a si mesmo"); shot("$prefix-c-9-folha"); tap(androidx.compose.ui.test.hasText("Alocar")); ate("Limpar"); texto("Limpar alocação")
        }
        ate("Paulo Vieira"); shot("$prefix-c-3-creditos")
        texto("Onde entra cada coisa"); shot("$prefix-c-4-partes"); tap(hasContentDescription("Voltar para Cume"))
        texto("Ajustar números"); shot("$prefix-c-5-numeros"); texto("Salvar")
        kotlin.test.assertEquals(base.cume, Repo.state.value.cume)
    }
    private val comCume get() = demo.copy(theme = ThemeId.LIGHT, cume = com.finanplus.core.CumePlan(on = true, rate = 400, parts = mapOf(com.finanplus.core.Cume.goalKey("g2") to com.finanplus.core.Cume.Part.INVEST), invest = 70000))
    @Test fun cumeClaro() = cume("claro", comCume)
    @Test fun cumeOled() = cume("oled", comCume.copy(theme = ThemeId.OLED))
    @Test fun cumePessego() = cume("pessego", comCume.copy(theme = ThemeId.PESSEGO))
    @Test fun cumeVazio() = cume("vazio", AppState(theme = ThemeId.LIGHT, cume = com.finanplus.core.CumePlan(on = true)))

    /** Metas do mês, meta mês a mês, saldo curto, "E se…?" e simulações salvas: cada passo confere o que mudou nos dados. */
    private fun metasMes(prefix: String, base: AppState) = open(base) {
        fun tap(m: SemanticsMatcher) { compose.onNode(m and androidx.compose.ui.test.hasClickAction()).performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick); compose.waitForIdle() }
        fun desc(d: String) = tap(hasContentDescription(d))
        fun texto(t: String) = tap(androidx.compose.ui.test.hasText(t))
        fun g1() = Repo.state.value.goals.first { it.id == "g1" }
        val before = Repo.state.value
        tab("Meu dinheiro"); tap(androidx.compose.ui.test.hasText("Metas", substring = true)); shot("$prefix-m-1-metas")
        desc("Guardar Viagem de férias"); shot("$prefix-m-2-guardado")
        kotlin.test.assertEquals(before.goals.first { it.id == "g1" }.saved + 60000, g1().saved)
        tap(androidx.compose.ui.test.hasText("Viagem de férias") and androidx.compose.ui.test.hasText("termina", substring = true)); shot("$prefix-m-3-meta")
        tap(androidx.compose.ui.test.hasText("guardado · desfazer", substring = true)); shot("$prefix-m-4-desmarcar")
        texto("Devolver para a conta"); kotlin.test.assertEquals(before.goals, Repo.state.value.goals); kotlin.test.assertEquals(before.txs, Repo.state.value.txs)
        com.finanplus.ui.screens.AppShortcuts.pending.value = Sheet.GoalEdit("g1"); compose.waitForIdle(); shot("$prefix-m-5-editar")
        com.finanplus.ui.screens.AppShortcuts.pending.value = Sheet.GoalEdit(name = "Computador", target = 450000, monthly = 25000); compose.waitForIdle(); shot("$prefix-m-6-criar")
    }
    @Test fun metasMesClaro() = metasMes("claro", demo.copy(theme = ThemeId.LIGHT))
    @Test fun metasMesOled() = metasMes("oled", demo.copy(theme = ThemeId.OLED))
    @Test fun metasMesLetraGrande() { RuntimeEnvironment.setFontScale(2f); metasMes("letra200", demo.copy(theme = ThemeId.LIGHT)); RuntimeEnvironment.setFontScale(1f) }

    /** Conta quase vazia: "Guardar" abre as três saídas, e "Pular" não mexe no dinheiro. */
    @Test fun saldoCurto() = open(demo.copy(theme = ThemeId.LIGHT, txs = demo.txs.filter { it.isGoal }, accounts = listOf(com.finanplus.core.Account("main", "Conta principal", 38000)), cards = emptyList(), recurring = emptyList())) {
        fun tap(m: SemanticsMatcher) { compose.onNode(m and androidx.compose.ui.test.hasClickAction()).performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick); compose.waitForIdle() }
        tab("Meu dinheiro"); tap(androidx.compose.ui.test.hasText("Metas", substring = true)); tap(hasContentDescription("Guardar Viagem de férias")); shot("claro-m-7-saldocurto")
        val before = Repo.state.value
        tap(androidx.compose.ui.test.hasText("Pular", substring = true) and androidx.compose.ui.test.hasText("Nada sai da conta."))
        tap(androidx.compose.ui.test.hasText("Pular", substring = true) and !androidx.compose.ui.test.hasText("Nada sai da conta."))
        kotlin.test.assertEquals(before.txs, Repo.state.value.txs); kotlin.test.assertEquals(1, Repo.state.value.goals.first { it.id == "g1" }.closed.size)
        shot("claro-m-8-pulado")
    }

    @Test fun simulacoesSalvas() = open(demo.copy(theme = ThemeId.LIGHT)) {
        fun tap(m: SemanticsMatcher) { compose.onNode(m and androidx.compose.ui.test.hasClickAction()).performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick); compose.waitForIdle() }
        fun texto(t: String) = tap(androidx.compose.ui.test.hasText(t))
        val before = Repo.state.value
        tab("Meu dinheiro"); texto("E se…?"); shot("claro-m-9-ese"); texto("E se eu economizar…"); shot("claro-m-10-economizar")
        texto("Usar o que está livre"); shot("claro-m-11-livre")
        texto("Salvar para rever depois"); shot("claro-m-12-salvas")
        kotlin.test.assertEquals(1, Repo.state.value.sims.size); kotlin.test.assertEquals(before, Repo.state.value.copy(sims = emptyList()))
        texto("Rever"); shot("claro-m-13-rever"); texto("Salvar mudanças"); kotlin.test.assertEquals(1, Repo.state.value.sims.size)
        texto("Criar meta"); shot("claro-m-14-criar")
        // o valor livre soma as contas; saindo de uma só, ela ficaria negativa: o app avisa antes
        val goals = Repo.state.value.goals.size
        compose.onAllNodes(androidx.compose.ui.test.hasText("Nome")).onFirst().performTextInput("Carro")
        // o botão da folha vem depois do que está na lista atrás dela
        compose.onAllNodes(androidx.compose.ui.test.hasText("Criar meta") and androidx.compose.ui.test.hasClickAction()).let { it[it.fetchSemanticsNodes().size - 1] }
            .performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick); compose.waitForIdle(); shot("claro-m-15-confirmar"); kotlin.test.assertEquals(goals, Repo.state.value.goals.size)
        texto("Guardar e criar"); kotlin.test.assertEquals(goals + 1, Repo.state.value.goals.size); shot("claro-m-16-criada")
    }

    /** Letra do sistema em 200%: nada pode ser cortado nem sumir. */
    @Test fun letraGrande() { RuntimeEnvironment.setFontScale(2f); abas("letra200", demo.copy(theme = ThemeId.LIGHT)); RuntimeEnvironment.setFontScale(1f) }

    /** Cada folha e formulário, aberta direto. */
    private fun folhas(prefix: String, base: AppState) {
        val s = base
        val sheets = listOf(
            "mais" to Sheet.AddChoice, "previsto" to Sheet.ForecastInfo, "despesa" to Sheet.TxEdit(Kind.EXPENSE), "receita" to Sheet.TxEdit(Kind.INCOME),
            "editar" to Sheet.TxEdit(Kind.EXPENSE, s.txs.last { it.paid && !it.isCard && !it.isGoal }.id), "transferir" to Sheet.TransferEdit(), "boleto" to Sheet.BillImport(),
            "cartao" to Sheet.CardDetail("nu"), "pagar" to Sheet.PayInvoice("nu"), "meta" to Sheet.GoalEdit("g1"), "conta" to Sheet.AccountEdit("main"),
            "editacartao" to Sheet.CardEdit("nu"), "recorrencia" to Sheet.RecurringEdit("r1"), "limite" to Sheet.LimitEdit("Lazer"), "assistente" to Sheet.Assistant,
            "infoResumo" to Sheet.SummaryInfo, "categorias" to Sheet.AllCategories(null, null), "pdf" to Sheet.ReportPdf(), "filtros" to Sheet.MovesFilters,
            "simulador" to Sheet.Simulator(), "economizar" to Sheet.Simulator("save"), "comprar" to Sheet.Simulator("buy"), "renda" to Sheet.Simulator("income"), "divida" to Sheet.Simulator("debt"),
            "compartilhadas" to Sheet.SharedList, "dividir" to Sheet.SharedEdit(),
        )
        open(s) {
            sheets.forEach { (n, sh) ->
                com.finanplus.ui.screens.AppShortcuts.pending.value = sh
                compose.waitForIdle(); shot("$prefix-f-$n")
            }
        }
    }
    /** Uma conta dividida com alguém que ainda deve: também é a imagem do README. */
    @Test fun dividida() {
        val people = listOf(com.finanplus.core.SharedPerson("me", "Eu", 6250), com.finanplus.core.SharedPerson("amor", "Amor", 6250))
        open(demo.copy(theme = ThemeId.LIGHT, shared = listOf(com.finanplus.core.SharedExpense("sh1", "Lanche", 12500, java.time.LocalDate.now(), "me", people)))) {
            com.finanplus.ui.screens.AppShortcuts.pending.value = Sheet.SharedDetail("sh1"); compose.waitForIdle(); shot("claro-f-dividida")
        }
    }

    /** Adiantar fatura (ADIANTAR-FATURA.md): escolher a fatura, outro valor, a fatura já paga e o pagamento aberto para editar. */
    private fun adiantar(prefix: String, base: AppState) {
        val today = java.time.LocalDate.now()
        val s0 = base.copy(accounts = base.accounts.map { if (it.id == "main") it.copy(initial = it.initial + 300000) else it })
        val open = com.finanplus.core.Finance.cardStatus(s0, s0.cards[0], today).invoices.filter { it.open > 0 }
        val last = open.last()
        val s = (com.finanplus.core.Ops.payInvoice(s0, "nu", com.finanplus.core.Money.input(last.open), "main", today, last.ym) as com.finanplus.core.Outcome.Ok).state
        fun sheet(sh: Sheet, name: String) { com.finanplus.ui.screens.AppShortcuts.pending.value = sh; compose.waitForIdle(); shot("$prefix-adiantar-$name") }
        open(s0) {
            sheet(Sheet.PayInvoice("nu", open[1].due), "1-escolher")
            compose.onNodeWithText("Outro valor").performScrollTo().performClick(); compose.waitForIdle(); shot("$prefix-adiantar-2-outro-valor")
        }
        open(s) {
            sheet(Sheet.CardDetail("nu"), "3-cartao")
            repeat(open.size - 1) { compose.onNode(hasContentDescription("Próxima fatura")).performScrollTo().performClick(); compose.waitForIdle() }
            shot("$prefix-adiantar-4-paga")
            compose.onNode(hasContentDescription("Fatura anterior")).performScrollTo().performClick(); compose.waitForIdle(); shot("$prefix-adiantar-5-adiantar")
            sheet(Sheet.TxEdit(Kind.EXPENSE, s.txs.last().id), "6-editar")
        }
    }
    @Test fun adiantarClaro() = adiantar("claro", demo.copy(theme = ThemeId.LIGHT))
    @Test fun adiantarOled() = adiantar("oled", demo.copy(theme = ThemeId.OLED))
    @Test fun adiantarLetraGrande() { RuntimeEnvironment.setFontScale(2f); adiantar("letra200", demo.copy(theme = ThemeId.LIGHT)); RuntimeEnvironment.setFontScale(1f) }

    @Test fun folhasClaro() = folhas("claro", demo.copy(theme = ThemeId.LIGHT))
    @Test fun folhasOled() = folhas("oled", demo.copy(theme = ThemeId.OLED))
    @Test fun folhasVidro() { DevicePrefs.get(ApplicationProvider.getApplicationContext<Application>()).update { it.copy(glass = true) }; folhas("vidro", demo.copy(theme = ThemeId.LIGHT)) }
}
