// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finanplus.BuildConfig
import com.finanplus.MainActivity
import com.finanplus.core.AppState
import com.finanplus.core.Backup
import com.finanplus.core.BackupException
import com.finanplus.core.Csv
import com.finanplus.core.Finance
import com.finanplus.core.Kind
import com.finanplus.core.Money
import com.finanplus.core.ThemeId
import com.finanplus.data.DevicePrefs
import com.finanplus.data.DeviceSettings
import com.finanplus.data.Repo
import com.finanplus.notify.Reminders
import com.finanplus.security.AppLock
import com.finanplus.security.Pin
import com.finanplus.ui.LocalNav
import com.finanplus.ui.Sheet
import com.finanplus.ui.components.BackLink
import com.finanplus.ui.components.Eyebrow
import com.finanplus.ui.components.Glass
import com.finanplus.ui.components.LocalDialogs
import com.finanplus.ui.components.ManageItem
import com.finanplus.ui.components.Pill
import com.finanplus.ui.components.PrimaryButton
import com.finanplus.ui.components.SelectField
import com.finanplus.ui.components.SwitchRow
import com.finanplus.ui.screenPadding
import com.finanplus.ui.components.color
import com.finanplus.ui.components.wash
import com.finanplus.ui.theme.Fin
import com.finanplus.ui.theme.Ground
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate

private const val MAX_BACKUP_BYTES = 30_000_000

private val THEME_SWATCH = mapOf(
    ThemeId.AUTO to (0xFFE3EBFB to 0xFF11151F), ThemeId.LIGHT to (0xFFF1F4FB to 0xFF3A5FC8), ThemeId.OLED to (0xFF000000 to 0xFF8AA8FF),
    ThemeId.LAVANDA to (0xFFCFD2F5 to 0xFF2B2D5C), ThemeId.LAVANDA_OLED to (0xFF1B1C33 to 0xFFB9BDF0),
    ThemeId.SALVIA to (0xFFCFE5D6 to 0xFF213A2C), ThemeId.SALVIA_OLED to (0xFF15241B to 0xFFA9D3B8),
    ThemeId.PESSEGO to (0xFFF6D9C9 to 0xFF4A2A1E), ThemeId.PESSEGO_OLED to (0xFF2A1A13 to 0xFFF1C3AB),
    ThemeId.CEU to (0xFFCFE3F2 to 0xFFF4E3A8), ThemeId.CEU_OLED to (0xFF12222F to 0xFFF4E3A8),
)

/** O fundo de cada página de Ajustes, na cor do assunto. */
internal fun settingsGround(page: String?): Ground = when (page) {
    "Aparência", "Assistente" -> Ground.CARD
    "Notificações e widget", "Dados e backup" -> Ground.GOAL
    "Recorrências", "Privacidade e segurança" -> Ground.GREEN
    FEATURES_PAGE, "Cálculo do saldo", "Acesso pela rede", "Atualizações" -> Ground.BLUE
    DONATE_PAGE -> Ground.RED
    else -> Ground.BASE
}

@Composable
fun SettingsScreen(s: AppState, dev: DeviceSettings, activity: MainActivity) {
    val nav = LocalNav.current
    val dialogs = LocalDialogs.current
    val p = Fin.c
    val ctx = LocalContext.current
    val prefs = DevicePrefs.get(ctx)
    val scope = rememberCoroutineScope()

    // ---------- arquivos (Storage Access Framework: o usuário escolhe onde salvar) ----------
    // Grava com "wt" (trunca: sobrescrever um arquivo maior não deixa sobra no fim) e sempre avisa o resultado.
    fun saveTo(uri: android.net.Uri, what: String, bytes: () -> ByteArray) = scope.launch {
        val ok = withContext(Dispatchers.IO) {
            runCatching { ctx.contentResolver.openOutputStream(uri, "wt")?.use { it.write(bytes()) } != null }.getOrDefault(false)
        }
        if (ok) dialogs.notice("$what salvo", if (what == "Backup") "O arquivo não é criptografado: guarde em local seguro." else "Arquivo gravado no local escolhido.")
        else dialogs.notice("Não foi possível salvar", "O arquivo não foi gravado (sem espaço ou local indisponível). Tente de novo ou escolha outro local.")
    }
    val exportJson = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        com.finanplus.security.AppLock.endExternal()
        if (uri != null) saveTo(uri, "Backup") {
            val meta = linkedMapOf<String, Any?>("app" to "Finan+", "version" to Backup.VERSION, "appVersion" to BuildConfig.VERSION_NAME, "createdAt" to Instant.now().toString())
            Backup.toJson(Repo.state.value, meta).toByteArray()
        }
    }
    val exportCsv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        com.finanplus.security.AppLock.endExternal()
        if (uri != null) saveTo(uri, "CSV") { Csv.build(Repo.state.value).toByteArray() }
    }
    // revisão antes de substituir (backup comum ou já aberto com a senha)
    fun reviewRestore(text: String) = scope.launch {
        val n = withContext(Dispatchers.Default) {
            try { Backup.parse(text) } catch (e: BackupException) { null } catch (e: Throwable) { null } // inclui falta de memória
        }
        if (n == null) { dialogs.notice("Não foi possível restaurar", "Arquivo de backup inválido ou danificado. Nada foi alterado."); return@launch }
        val st = n.state
        val bad = n.dropped.total
        dialogs.confirm(
            "Revisar restauração",
            "Backup com ${st.txs.size} lançamentos, ${st.accounts.size} contas, ${st.cards.size} cartões e ${st.goals.size} metas." +
                (if (bad > 0) "\n" + (if (bad == 1) "1 item inválido será ignorado." else "$bad itens inválidos serão ignorados.") else "") +
                (if (n.newer) "\nEste backup foi feito por uma versão mais nova do Finan+: dados de recursos que esta versão não conhece serão ignorados." else "") +
                "\nSubstituir os dados atuais? O PIN e o bloqueio deste aparelho são mantidos.",
            ok = "Substituir", danger = true,
        ) { Repo.replace(Finance.generateRecurring(st, LocalDate.now()).first) }
    }
    val importJson = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        com.finanplus.security.AppLock.endExternal()
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            // lê no máximo o limite + 1 byte (nunca o arquivo inteiro antes de checar) e interpreta fora da thread da tela
            val text: String? = withContext(Dispatchers.IO) {
                runCatching {
                    ctx.contentResolver.openInputStream(uri)?.use { ins ->
                        val buf = java.io.ByteArrayOutputStream(); val chunk = ByteArray(64 * 1024); var total = 0
                        while (true) { val r = ins.read(chunk); if (r < 0) break; total += r; if (total > MAX_BACKUP_BYTES) return@use null; buf.write(chunk, 0, r) }
                        buf.toString(Charsets.UTF_8.name())
                    }
                }.getOrNull()
            }
            if (text == null) { dialogs.notice("Não foi possível restaurar", "Arquivo grande demais (máximo 30 MB) ou ilegível. Nada foi alterado."); return@launch }
            // backup automático (criptografado): pede a senha e abre antes de revisar
            if (withContext(Dispatchers.Default) { com.finanplus.core.BackupCrypto.isEncrypted(text) }) {
                dialogs.input("Backup criptografado", "Digite a senha do backup automático.", "Senha", ok = "Abrir", secret = true) { pw ->
                    scope.launch {
                        val plain = withContext(Dispatchers.Default) {
                            try { Result.success(com.finanplus.core.BackupCrypto.decrypt(text, pw)) } catch (e: BackupException) { Result.failure(e) } catch (e: Throwable) { Result.failure(e) }
                        }
                        plain.onSuccess { reviewRestore(it) }
                            .onFailure { dialogs.notice("Não foi possível abrir", (it as? BackupException)?.message ?: "Arquivo danificado. Nada foi alterado.") }
                    }
                }
                return@launch
            }
            reviewRestore(text)
        }
    }
    val notifPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        prefs.update { it.copy(notifications = granted) }
        if (!granted) dialogs.notice("Notificações desativadas", "Para receber avisos de vencimento, permita as notificações do Finan+ nas configurações do Android.")
    }

    // cada item abre a sua tela (o padrão "card de navegação"); Voltar ou "‹ Ajustes" retornam à lista
    val page = rememberSaveable { mutableStateOf<String?>(null) }
    // outra tela pediu para abrir uma página de Ajustes (ex.: "Escolher o que aparece" em Meu dinheiro)
    val requested by SettingsOpen.page.collectAsStateWithLifecycle()
    androidx.compose.runtime.LaunchedEffect(requested) { requested?.let { page.value = it; SettingsOpen.page.value = null } }
    androidx.activity.compose.BackHandler(enabled = page.value != null) { page.value = null }
    androidx.compose.runtime.SideEffect { SettingsOpen.shown.value = page.value }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    androidx.compose.runtime.LaunchedEffect(page.value) { listState.scrollToItem(0) }
    androidx.compose.runtime.CompositionLocalProvider(LocalSettingsPage provides page) {
    LazyColumn(state = listState, contentPadding = screenPadding(), modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
        if (page.value == null) item {
            BackLink("Início") { nav.tab = com.finanplus.ui.Tab.HOME }
            Text("Ajustes", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(start = 4.dp).semantics { heading() })
            Text("Tudo fica criptografado neste aparelho.", Modifier.padding(start = 4.dp, bottom = 6.dp), style = MaterialTheme.typography.bodyMedium, color = p.muted)
            if (!dev.lockEnabled && activity.canUseBiometric()) BiometricInvite {
                activity.promptBiometric(
                    title = "Ativar desbloqueio por digital", withPinFallback = false,
                    onSuccess = { prefs.update { it.withLock(biometric = true) }; scope.launch { com.finanplus.widget.Widgets.refresh(ctx) } },
                    onFail = { dialogs.notice("Digital", it) },
                )
            }
        }

        item { SettingsGroup("Personalização") {
            Collapsible("Aparência", first = true, summary =  "Tema: ${s.theme.label}" + if (dev.glass) " · efeito vidro" else "", block = false) {
                SettingsBlock {
                    SwitchRow(
                        "Efeito vidro",
                        "Cartões translúcidos sobre um fundo com brilhos suaves nas cores do tema. Vale para todos os temas.",
                        dev.glass,
                    ) { v -> prefs.update { it.copy(glass = v) } }
                }
                // amostras: o fundo do tema com a cor de destaque; a escolhida ganha contorno
                ThemeId.entries.chunked(3).forEach { row ->
                    Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { t ->
                            val on = s.theme == t
                            val (a, b) = THEME_SWATCH.getValue(t)
                            Column(
                                Modifier.weight(1f).clip(RoundedCornerShape(26.dp))
                                    .clickable(role = Role.RadioButton) { Repo.update { it.copy(theme = t) } }
                                    .semantics { stateDescription = if (on) "selecionado" else "" },
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    Modifier.fillMaxWidth().height(96.dp).clip(RoundedCornerShape(26.dp)).background(androidx.compose.ui.graphics.Color(a))
                                        .border(if (on) 3.dp else 1.dp, if (on) p.accent else p.border, RoundedCornerShape(26.dp)).padding(12.dp),
                                    contentAlignment = Alignment.BottomEnd,
                                ) { Box(Modifier.size(32.dp).clip(CircleShape).background(androidx.compose.ui.graphics.Color(b))) }
                                Text(t.label, Modifier.padding(top = 6.dp, bottom = 2.dp), style = MaterialTheme.typography.bodySmall, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal, color = if (on) p.accent else p.text)
                            }
                        }
                        repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
            // recursos opcionais (RECURSOS.md): o que aparece no app
            Collapsible(FEATURES_PAGE, if (s.hiddenFeatures.isEmpty()) "Tudo visível" else com.finanplus.core.Words.count(com.finanplus.core.Features.hidden(s).size, "recurso oculto", "recursos ocultos"), block = false) {
                FeaturesSettings(s)
            }
            val notifOn = dev.notifications && Reminders.canNotify(ctx)
            Collapsible("Notificações e widget", if (notifOn) "Avisos: " + com.finanplus.core.NotifyRules.daysLabel(dev.notify.weekdays).replaceFirstChar { it.lowercase() } + " · " + com.finanplus.core.NotifyRules.daysBeforeLabel(dev.notify.daysBefore).replaceFirstChar { it.lowercase() } else "Avisos de vencimento desligados", block = false) {
                SettingsBlock {
                    SwitchRow("Avisar vencimentos", "Por volta das 9h, só quando houver algo para avisar", notifOn) { v ->
                        if (v && Build.VERSION.SDK_INT >= 33 && !Reminders.canNotify(ctx)) notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        else prefs.update { it.copy(notifications = v) }
                    }
                }
                if (notifOn) NotifySettings(dev.notify) { f -> prefs.update { it.copy(notify = f(it.notify)) } }
                SettingsBlock(Modifier.padding(top = 12.dp)) {
                    SwitchRow("Mostrar valores no widget", "Desligado, o widget mostra “R$ ••••”", dev.widgetValues) { v ->
                        prefs.update { it.withWidgetValues(v) }
                        scope.launch { com.finanplus.widget.Widgets.refresh(ctx) }
                    }
                }
            }
        } }

        item { SettingsGroup("Planejamento e automação") {
            Collapsible("Cálculo do saldo", first = true, summary = if (dev.accumulateBalance) "Saldo acumulado entre os meses" else "Cada mês com o seu saldo") {
                SwitchRow(
                    "Acumular saldo entre os meses",
                    "Ligado, o saldo de cada mês em Lançamentos soma o saldo inicial das contas e o que sobrou dos meses anteriores. " +
                        "Desligado, cada mês mostra só o que entrou e saiu nele.",
                    dev.accumulateBalance,
                ) { v -> prefs.update { it.copy(accumulateBalance = v) } }
            }
            if (com.finanplus.core.Features.visible(s, com.finanplus.core.Feature.ASSISTANT)) Collapsible("Assistente", "${listOf(dev.assistCategory, dev.assistTips, dev.assistAsk).count { it }} de 3 funções ligadas") { AssistantSettings(s, dev) }
            if (com.finanplus.core.Features.visible(s, com.finanplus.core.Feature.RECURRING)) Collapsible("Recorrências", if (s.recurring.isEmpty()) "Nenhuma recorrência cadastrada" else (if (s.recurring.size == 1) "1 recorrência cadastrada" else "${s.recurring.size} recorrências cadastradas")) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { Pill("Nova", icon = com.finanplus.ui.components.Ico.ADD) { nav.open(Sheet.RecurringEdit()) } }
                if (s.recurring.isEmpty()) Text("Você também pode marcar “Repetir mensalmente” ao criar um lançamento.", style = MaterialTheme.typography.bodySmall, color = p.muted)
                s.recurring.forEach { r ->
                    val where = if (r.cardId.isNotEmpty()) "Cartão " + (s.card(r.cardId)?.name ?: "") else s.account(r.accountId)?.name ?: ""
                    val v = if (s.privacy) "R$ ••••" else Money.format(r.value)
                    ManageItem(r.desc, "${if (r.kind == Kind.INCOME) "Receita" else "Despesa"} · $v · dia ${r.day} · ${r.category} · $where${if (r.active) "" else " · pausada"}") {
                        Pill("Editar") { nav.open(Sheet.RecurringEdit(r.id)) }
                    }
                }
            }
        } }

        item { SettingsGroup("Segurança e dados") {
            Collapsible("Privacidade e segurança", first = true, summary = (if (dev.lockEnabled) "Bloqueio ativo" else "Bloqueio desativado") + if (s.privacy) " · valores ocultos" else "", block = false) {
                Glass(padding = 18.dp, wash = p.inset) {
                    Text("Bloqueio do app", fontWeight = FontWeight.SemiBold)
                    Text(
                        when {
                            dev.hasPin && dev.biometric -> "Ativo: PIN ou digital"
                            dev.hasPin -> "Ativo: PIN"
                            dev.biometric -> "Ativo: digital (alternativa: bloqueio de tela do Android)"
                            else -> "Desativado. Defina um PIN, ative a digital, ou os dois."
                        },
                        style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(bottom = 8.dp),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        com.finanplus.ui.components.BlockButton(if (dev.hasPin) "Remover PIN" else "Definir PIN", Modifier.weight(1f), icon = com.finanplus.ui.components.Ico.LOCK) {
                            if (dev.hasPin) dialogs.input("Remover PIN", "Digite o PIN atual para confirmar.", "PIN atual", password = true) { pin ->
                                val wait = AppLock.waitSeconds()
                                if (wait > 0) { dialogs.notice("Aguarde", "Muitas tentativas erradas. Tente de novo em ${waitText(wait)}."); return@input }
                                AppLock.registerAttempt() // mesmo limite de tentativas da tela de bloqueio
                                scope.launch {
                                    if (Pin.verify(pin, dev.pinHash)) { AppLock.resetFails(); prefs.update { it.withLock(pinHash = "") }; com.finanplus.widget.Widgets.refresh(ctx) }
                                    else dialogs.notice("Não foi possível remover", "PIN incorreto.")
                                }
                            } else dialogs.input("Definir PIN", "Use de 4 a 8 números.", "Novo PIN", password = true) { p1 ->
                                if (!Pin.isValidFormat(p1)) { dialogs.notice("PIN inválido", "Use de 4 a 8 números."); return@input }
                                dialogs.input("Confirmar PIN", "Digite o PIN de novo.", "Repita o PIN", password = true) { p2 ->
                                    if (p1 != p2) { dialogs.notice("PIN não definido", "Os PINs não conferem."); return@input }
                                    scope.launch {
                                        val h = Pin.hash(p1)
                                        val hadWidgetValues = prefs.value.widgetValues
                                        // com bloqueio, o widget passa a ocultar os valores (senão o saldo aparece na tela inicial sem PIN)
                                        prefs.update { it.withLock(pinHash = h) }
                                        com.finanplus.widget.Widgets.refresh(ctx)
                                        dialogs.notice("PIN ativado", "O PIN será pedido ao abrir o app." + if (hadWidgetValues) " Os valores do widget foram ocultados; dá para mostrar de novo em “Notificações e widget”." else "")
                                    }
                                }
                            }
                        }
                    }
                }
                SettingsBlock(Modifier.padding(top = 10.dp)) {
                    if (activity.canUseBiometric()) {
                        SwitchRow(
                            "Desbloquear com digital",
                            if (dev.hasPin) "Use a digital ou o PIN, o que preferir" else "Funciona sozinha ou junto com o PIN",
                            dev.biometric,
                        ) { v ->
                            // Confirma com a digital antes de ligar (garante que funciona) ou de desligar.
                            activity.promptBiometric(
                                title = if (v) "Ativar desbloqueio por digital" else "Desativar desbloqueio por digital",
                                withPinFallback = false,
                                onSuccess = {
                                    val hadWidgetValues = prefs.value.widgetValues
                                    prefs.update { it.withLock(biometric = v) }
                                    if (v && hadWidgetValues) dialogs.notice("Digital ativada", "Os valores do widget foram ocultados; dá para mostrar de novo em “Notificações e widget”.")
                                    scope.launch { com.finanplus.widget.Widgets.refresh(ctx) }
                                },
                                onFail = { dialogs.notice("Digital", it) },
                            )
                        }
                    } else if (dev.biometric) {
                        SwitchRow("Desbloquear com digital", "Nenhuma biometria forte (digital ou rosto 3D) disponível no aparelho agora", true) { prefs.update { it.withLock(biometric = false) }; scope.launch { com.finanplus.widget.Widgets.refresh(ctx) } }
                    } else {
                        Text("Para usar a digital, cadastre uma em Configurações do Android › Segurança.", style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(vertical = 6.dp))
                    }
                    SwitchRow("Ocultar valores", "Esconde os valores em reais na tela, no widget e nas notificações", s.privacy) { v -> Repo.update { it.copy(privacy = v) } }
                    if (dev.lockEnabled) SelectField(
                        "Pedir desbloqueio ao voltar ao app",
                        AppLock.AUTOLOCK_OPTIONS.map {
                            it to when (it) {
                                AppLock.AUTOLOCK_IMMEDIATE -> "Imediatamente"
                                AppLock.AUTOLOCK_ON_OPEN -> "Só ao abrir o app"
                                else -> "Após $it minuto${if (it > 1) "s" else ""} em segundo plano"
                            }
                        },
                        dev.autoLock, { v -> prefs.update { it.copy(autoLock = v) } },
                    )
                    SwitchRow("Bloquear capturas de tela", "Também esconde o conteúdo na lista de apps recentes", dev.secureScreen) { v -> prefs.update { it.copy(secureScreen = v) } }
                }
                Text(
                    "Os dados ficam criptografados (AES-256) com uma chave guardada no Android Keystore deste aparelho. O PIN e a biometria impedem o acesso pelo app; o PIN nunca vai para o backup.",
                    style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(top = 10.dp, start = 6.dp, end = 6.dp),
                )
            }
            val lan by com.finanplus.lan.Lan.ui.collectAsState()
            // oculto, mas ligado: continua aqui para poder desligar
            if (com.finanplus.core.Features.visible(s, com.finanplus.core.Feature.LAN) || lan.running) Collapsible("Acesso pela rede", if (lan.running) "Ligado · " + (if (lan.devices.size == 1) "1 aparelho conectado" else "${lan.devices.size} aparelhos conectados") else "Lançar e exportar pelo navegador de outro aparelho", block = false) {
                com.finanplus.lan.LanSettings(lan)
            }
            val auto by com.finanplus.data.AutoBackup.state.collectAsState()
            Collapsible("Dados e backup", if (auto.enabled) "Backup automático ligado · restauração, CSV e PDF" else "Backup, backup automático, restauração, CSV e PDF", block = false) {
                SettingsBlock {
                ActionRow(com.finanplus.ui.components.Ico.SAVE, com.finanplus.ui.components.Tone.PRIMARY, "Backup JSON", "Também abre no Finan+ web e no Linux", first = true) { AppLock.allowExternalOnce(); exportJson.launch("backup-finan-plus-${LocalDate.now()}.json") }
                ActionRow(com.finanplus.ui.components.Ico.RESTORE, com.finanplus.ui.components.Tone.CARD, "Restaurar", "De um arquivo de backup") { AppLock.allowExternalOnce(); importJson.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) }
                ActionRow(com.finanplus.ui.components.Ico.TABLE, com.finanplus.ui.components.Tone.POSITIVE, "Exportar CSV", "Para abrir em planilha") { AppLock.allowExternalOnce(); exportCsv.launch("lancamentos-${LocalDate.now()}.csv") }
                ActionRow(com.finanplus.ui.components.Ico.PDF, com.finanplus.ui.components.Tone.NEGATIVE, "Relatório em PDF", "Do período que você escolher") { nav.open(Sheet.ReportPdf()) }
                }
                AutoBackupSettings()
                Spacer(Modifier.height(16.dp))
                DeleteButton("Apagar tudo") {
                    dialogs.confirm("Apagar todos os dados", "Apagar TODOS os dados deste aparelho, inclusive o PIN? Faça um backup antes.", ok = "Apagar tudo", danger = true) {
                        Repo.wipe(); AppLock.unlock()
                        // desliga o acesso pela rede e apaga a autoridade (CA) deste celular
                        com.finanplus.lan.Lan.stop(ctx); scope.launch(Dispatchers.IO) { com.finanplus.lan.LanCa.reset(ctx) }
                    }
                }
            }
        } }

        item { SettingsGroup("Aplicativo") {
            Collapsible("Atualizações", first = true, summary = if (dev.updateCheck) "Busca no GitHub ligada" else "Busca no GitHub desligada") {
                UpdateSettings()
            }
            Collapsible(DONATE_PAGE, summary = "Doe por Pix, de qualquer valor", block = false) {
                DonationSection()
            }
            Collapsible("Sobre", summary = "Conheça o Finan+ · versão ${BuildConfig.VERSION_NAME}", block = false) {
                com.finanplus.ui.components.BlockButton("Ver apresentação", Modifier.fillMaxWidth().padding(bottom = 10.dp), icon = com.finanplus.ui.components.Ico.ASSIST, quiet = true) { Welcome.reopen.value = true }
                AboutText()
            }
        } }

    }
    }
}

/** Escolhas do aviso de vencimentos (NOTIFICACOES.md): o que avisar, com quanta antecedência e em que dias. */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun NotifySettings(o: com.finanplus.core.NotifyOptions, set: ((com.finanplus.core.NotifyOptions) -> com.finanplus.core.NotifyOptions) -> Unit) {
    val p = Fin.c
    val rules = com.finanplus.core.NotifyRules
    com.finanplus.ui.components.GroupTitle("Avisar sobre")
    SettingsBlock {
        SwitchRow("Contas a pagar", "Despesas pendentes que vencem em breve", o.bills) { v -> set { it.copy(bills = v) } }
        SwitchRow("Contas atrasadas", "Despesas vencidas que ainda não foram pagas", o.overdue) { v -> set { it.copy(overdue = v) } }
        SwitchRow("Valores a receber", "Receitas previstas para o dia", o.income) { v -> set { it.copy(income = v) } }
        SwitchRow("Faturas do cartão", "Faturas fechadas com valor a pagar", o.invoices) { v -> set { it.copy(invoices = v) } }
    }
    SelectField(
        "Avisar com antecedência",
        com.finanplus.core.NotifyOptions.DAYS_BEFORE_OPTIONS.map { it to rules.daysBeforeLabel(it) },
        o.daysBefore, { v -> set { it.copy(daysBefore = v) } }, Modifier.padding(top = 10.dp),
    )
    com.finanplus.ui.components.GroupTitle("Dias da semana")
    // sete na mesma linha; com letra muito grande, quatro por linha
    (1..7).chunked(if (com.finanplus.ui.components.bigText()) 4 else 7).forEach { days ->
        Row(Modifier.padding(bottom = 5.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            days.forEach { d ->
                val on = d in o.weekdays
                Box(
                    Modifier.weight(1f).height(50.dp).clip(RoundedCornerShape(50)).background(if (on) p.washBlue else p.surface)
                        .clickable(role = Role.Checkbox) { set { it.copy(weekdays = if (on) it.weekdays - d else it.weekdays + d) } }
                        .semantics { selected = on },
                    contentAlignment = Alignment.Center,
                ) { Text(rules.dayShort(d), color = if (on) p.accent else p.text, style = MaterialTheme.typography.labelLarge, fontWeight = if (on) FontWeight.Bold else FontWeight.Medium, maxLines = 1) }
            }
        }
    }
    Text(rules.daysLabel(o.weekdays), style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(start = 2.dp, bottom = 4.dp))
    if (o.weekdays != com.finanplus.core.NotifyOptions.ALL_DAYS) SettingsBlock(Modifier.padding(top = 6.dp)) {
        SwitchRow(
            "Nos outros dias, avisar o que vence hoje",
            "Fora dos dias escolhidos, o aviso sai só se alguma conta, fatura ou receita vencer no próprio dia",
            o.dueTodayAnyDay,
        ) { v -> set { it.copy(dueTodayAnyDay = v) } }
    }
}

/** Bloco branco de uma página de Ajustes. */
@Composable
internal fun SettingsBlock(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) =
    Glass(modifier, padding = 0.dp) { Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), content = content) }

/** Cabeçalho de grupo que facilita localizar preferências sem aumentar o número de telas. */
@Composable
private fun SettingsGroupHeader(title: String) = com.finanplus.ui.components.GroupTitle(title)

/** Tela aberta em Ajustes (null = lista). */
private val LocalSettingsPage = androidx.compose.runtime.compositionLocalOf<androidx.compose.runtime.MutableState<String?>> { mutableStateOf(null) }

/** Grupo de Ajustes: na lista, título e um card com as linhas; com uma tela aberta, só a tela. */
@Composable
private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    val page = LocalSettingsPage.current
    if (page.value != null) { Column(content = content); return }
    SettingsGroupHeader(title)
    com.finanplus.ui.components.Panel { content() }
}

/** Ação dentro de uma página de Ajustes, no mesmo desenho das linhas de painel. */
@Composable
private fun ActionRow(icon: com.finanplus.ui.components.Ico, tone: com.finanplus.ui.components.Tone, title: String, subtitle: String, first: Boolean = false, onClick: () -> Unit) {
    if (!first) com.finanplus.ui.components.RowRule(start = 0.dp)
    Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).clickable(role = Role.Button, onClick = onClick).padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        com.finanplus.ui.components.IconTile(icon, tone.color(), tone.wash())
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(title)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Fin.c.muted)
        }
        com.finanplus.ui.components.AppIcon(com.finanplus.ui.components.Ico.NEXT, Fin.c.muted, size = 18.dp)
    }
}

/** Convite discreto para ativar a digital (só quando não há bloqueio e o aparelho tem biometria forte). */
@Composable
private fun BiometricInvite(onEnable: () -> Unit) {
    val p = Fin.c
    Glass(Modifier.padding(top = 6.dp), padding = 0.dp, wash = p.inset) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            com.finanplus.ui.components.IconTile(com.finanplus.ui.components.Ico.FINGERPRINT, p.accent, p.inset, size = 44.dp)
            Text("Proteja o app com sua digital.", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp), fontWeight = FontWeight.Medium)
            com.finanplus.ui.components.BlockButton("Ativar", onClick = onEnable)
        }
    }
}

/**
 * Item de Ajustes no padrão "card de navegação": na lista, ícone, título, resumo e chevron; tocar abre a tela
 * do item, com "‹ Ajustes" para voltar. Um conceito, um ícone (REDESIGN-COERENCIA.md).
 */
@Composable
private fun Collapsible(title: String, summary: String, first: Boolean = false, block: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    val page = LocalSettingsPage.current
    val p = Fin.c
    val icon = when (title) {
        "Aparência" -> com.finanplus.ui.components.Ico.PALETTE
        "Privacidade e segurança" -> com.finanplus.ui.components.Ico.SHIELD
        "Notificações e widget" -> com.finanplus.ui.components.Ico.BELL
        "Cálculo do saldo" -> com.finanplus.ui.components.Ico.CALC
        "Assistente" -> com.finanplus.ui.components.Ico.ASSIST
        "Recorrências" -> com.finanplus.ui.components.Ico.REPEAT
        "Acesso pela rede" -> com.finanplus.ui.components.Ico.WIFI
        "Dados e backup" -> com.finanplus.ui.components.Ico.DATABASE
        FEATURES_PAGE -> com.finanplus.ui.components.Ico.TUNE
        "Atualizações" -> com.finanplus.ui.components.Ico.DOWN
        DONATE_PAGE -> com.finanplus.ui.components.Ico.DONATE
        else -> com.finanplus.ui.components.Ico.INFO
    }
    when (page.value) {
        null -> {
            val tone = when (icon) {
                com.finanplus.ui.components.Ico.PALETTE, com.finanplus.ui.components.Ico.ASSIST -> com.finanplus.ui.components.Tone.CARD
                com.finanplus.ui.components.Ico.BELL -> com.finanplus.ui.components.Tone.GOAL
                com.finanplus.ui.components.Ico.SHIELD, com.finanplus.ui.components.Ico.REPEAT, com.finanplus.ui.components.Ico.DATABASE -> com.finanplus.ui.components.Tone.POSITIVE
                com.finanplus.ui.components.Ico.DONATE -> com.finanplus.ui.components.Tone.NEGATIVE
                com.finanplus.ui.components.Ico.INFO -> com.finanplus.ui.components.Tone.NEUTRAL
                else -> com.finanplus.ui.components.Tone.PRIMARY
            }
            com.finanplus.ui.components.PanelRow(title, subtitle = summary, icon = icon, tone = tone, first = first, chevron = true, onClick = { page.value = title })
        }
        title -> {
            BackLink("Ajustes") { page.value = null }
            Text(title, style = MaterialTheme.typography.headlineSmall.copy(fontSize = 27.sp, lineHeight = 33.sp), modifier = Modifier.padding(start = 4.dp).semantics { heading() })
            Text(summary, style = MaterialTheme.typography.bodyMedium, color = p.muted, modifier = Modifier.padding(start = 4.dp, bottom = 12.dp))
            if (block) Glass(padding = 18.dp) { content() } else Column(Modifier.fillMaxWidth()) { content() }
        }
        else -> Unit
    }
}

@Composable
private fun AboutText() {
    val p = Fin.c
    val paras = listOf(
        "Finan+ organiza suas finanças pessoais de forma simples e leve: receitas, despesas, contas, cartões, metas, limites e lançamentos recorrentes, com saldos e relatórios.",
        "Funciona sem internet, sem conta e sem cadastro. Os dados ficam só no aparelho, criptografados (AES-256, com chave no Android Keystore). O acesso pela rede é opcional e funciona apenas na sua rede local.",
        "O assistente também roda no aparelho, com regras simples e código aberto, sem IA externa.",
    )
    Glass(padding = 18.dp) {
        paras.forEach { Text(it, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp), modifier = Modifier.padding(bottom = 10.dp)) }
        Text("Seus dados financeiros ficam no seu celular.", fontWeight = FontWeight.SemiBold)
    }
    com.finanplus.ui.components.GroupTitle("Desenvolvimento")
    Glass(padding = 18.dp, wash = p.washBlue) {
        Eyebrow("Idealizado e desenvolvido por")
        Text("bezkyn", style = MaterialTheme.typography.headlineSmall.copy(fontSize = 27.sp, lineHeight = 33.sp))
        Text(
            "Projeto independente de bezkyn, que concebe, decide e testa o app. A inteligência artificial ajuda a escrever e revisar o código.",
            style = MaterialTheme.typography.bodyMedium, color = Fin.c.muted, modifier = Modifier.padding(top = 6.dp),
        )
    }
    com.finanplus.ui.components.GroupTitle("Licença")
    Glass(padding = 18.dp) { LicenseNotice() }
}

/** Avisos legais exigidos pela GPL (seção 5d) e o texto completo da licença, que vai dentro do app. */
@Composable
private fun LicenseNotice() {
    val p = Fin.c
    var full by rememberSaveable { mutableStateOf(false) }
    Text(
        "Finan+ — Copyright (C) 2026 Juscelino Be.\n\n" +
            "Este programa é software livre: você pode redistribuí-lo e/ou modificá-lo sob os termos da Licença Pública Geral GNU (GNU GPL), " +
            "publicada pela Free Software Foundation, na versão 3 da licença ou (a seu critério) qualquer versão posterior.\n\n" +
            "Este programa é distribuído na esperança de que seja útil, mas SEM NENHUMA GARANTIA, nem mesmo a garantia implícita de " +
            "COMERCIABILIDADE ou de ADEQUAÇÃO A UMA FINALIDADE ESPECÍFICA. Veja a licença completa para mais detalhes.",
        color = p.muted, modifier = Modifier.padding(vertical = 8.dp),
    )
    Pill(if (full) "Ocultar licença completa" else "Ver licença completa (GNU GPL v3)") { full = !full }
    if (full) LicenseText("licenca/LICENSE.txt", "https://www.gnu.org/licenses/gpl-3.0.html")

    // componentes de terceiros que vão dentro do APK (lista completa em THIRD_PARTY_NOTICES.md)
    var apache by rememberSaveable { mutableStateOf(false) }
    var notices by rememberSaveable { mutableStateOf(false) }
    Text("Componentes de terceiros", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 18.dp))
    Text(
        "O Finan+ usa bibliotecas AndroidX (Jetpack) e Kotlin; PdfBox-Android (adaptação do Apache PDFBox por Tom Roush), com Bouncy Castle, para ler faturas em PDF; " +
            "e os ícones Phosphor Icons. Licenças: Apache 2.0, MIT, BSD, SIL OFL 1.1 e Unicode, todas compatíveis com a GPL v3. " +
            "Os avisos de copyright e os textos das licenças estão abaixo e funcionam sem internet.",
        color = p.muted, modifier = Modifier.padding(vertical = 8.dp),
    )
    Pill(if (notices) "Ocultar avisos de terceiros" else "Ver avisos de terceiros") { notices = !notices }
    if (notices) LicenseText("licenca/TERCEIROS.txt", "https://github.com/finanplus-web/finan_plus_android/blob/main/THIRD_PARTY_NOTICES.md")
    Spacer(Modifier.height(8.dp))
    Pill(if (apache) "Ocultar licença Apache 2.0" else "Ver licença Apache 2.0") { apache = !apache }
    if (apache) LicenseText("licenca/APACHE-2.0.txt", "https://www.apache.org/licenses/LICENSE-2.0")
}

@Composable
private fun LicenseText(asset: String, fallbackUrl: String) {
    val p = Fin.c
    val ctx = LocalContext.current
    val text = remember(asset) {
        runCatching { ctx.assets.open(asset).bufferedReader(Charsets.UTF_8).use { it.readText() } }.getOrElse { "Texto da licença: $fallbackUrl" }
    }
    // Linhas que começam com "# " (ou "## ", "### ") são títulos: aparecem em destaque e contam como
    // cabeçalho para leitores de tela. O resto vai como está: os textos das licenças mantêm o original.
    val blocks = remember(text) { licenseBlocks(text) }
    Column(Modifier.padding(top = 10.dp).fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(p.accent2.copy(alpha = 0.5f)).padding(12.dp)) {
        blocks.forEach { (heading, body) ->
            if (heading) {
                Text(
                    body, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 14.dp, bottom = 6.dp).semantics { heading() },
                )
            } else {
                Text(body, color = p.muted, fontSize = 11.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
            }
        }
    }
}

/** Divide o texto em títulos (linhas "# …") e trechos comuns, na ordem. */
private fun licenseBlocks(text: String): List<Pair<Boolean, String>> {
    val out = mutableListOf<Pair<Boolean, String>>()
    val buf = StringBuilder()
    fun flush() { val t = buf.toString().trim('\n'); if (t.isNotBlank()) out += false to t; buf.clear() }
    val title = Regex("^#{1,3} (.+)$")
    for (line in text.lines()) {
        val h = title.find(line)
        if (h != null) { flush(); out += true to h.groupValues[1].trim() } else buf.append(line).append('\n')
    }
    flush()
    return out
}
