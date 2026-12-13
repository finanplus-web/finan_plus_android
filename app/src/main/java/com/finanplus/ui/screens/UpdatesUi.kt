// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finanplus.BuildConfig
import com.finanplus.core.UpdateCheck
import com.finanplus.data.ApkDownload
import com.finanplus.data.DevicePrefs
import com.finanplus.data.Updates
import com.finanplus.security.AppLock
import com.finanplus.ui.components.AppIcon
import com.finanplus.ui.components.Glass
import com.finanplus.ui.components.Ico
import com.finanplus.ui.components.Pill
import com.finanplus.ui.components.SwitchRow
import com.finanplus.ui.theme.Fin
import kotlinx.coroutines.launch

/**
 * Início (ATUALIZACOES.md): o aviso de versão nova, quando a busca está ligada e achou uma; senão, uma única vez,
 * o lembrete de que dá para ligar a busca. Os dois somem com "Agora não".
 */
@Composable
fun HomeUpdateCards() {
    val ctx = LocalContext.current
    val prefs = DevicePrefs.get(ctx)
    val dev by prefs.flow.collectAsStateWithLifecycle()
    val found by Updates.available.collectAsStateWithLifecycle()
    var dismissed by remember { mutableStateOf(prefs.dismissedUpdate) }
    val installer = remember { Updates.installer(ctx) }
    val rel = found
    when {
        dev.updateCheck && rel != null && UpdateCheck.shouldShow(rel, BuildConfig.VERSION_NAME, dismissed) -> UpdateCard(
            icon = Ico.DOWN,
            title = "Versão ${rel.version} disponível",
            text = "Você usa a ${BuildConfig.VERSION_NAME}. A versão nova está no GitHub do Finan+. O download aparece nas notificações; quando terminar, toque nele para instalar.",
            action = "Baixar",
            onAction = { download(ctx, rel) },
            secondary = "Novidades",
            onSecondary = { openLink(ctx, rel.pageUrl) },
            onDismiss = { prefs.dismissedUpdate = rel.version; dismissed = rel.version },
        )
        prefs.welcomeSeen && UpdateCheck.shouldRemind(dev.updateCheck, dev.updateReminderDismissed, installer) -> UpdateCard(
            icon = Ico.BELL,
            title = "Avisos de versão nova",
            text = "Se quiser, o Finan+ pode avisar aqui quando sair uma versão nova no GitHub. A busca vem desligada e não envia nenhum dado seu. Dá para mudar depois em Ajustes › Aplicativo › Atualizações.",
            action = "Ativar",
            onAction = { prefs.update { it.copy(updateCheck = true, updateReminderDismissed = true) } },
            onDismiss = { prefs.update { it.copy(updateReminderDismissed = true) } },
        )
    }
}

@Composable
private fun UpdateCard(
    icon: Ico, title: String, text: String, action: String, onAction: () -> Unit,
    secondary: String? = null, onSecondary: (() -> Unit)? = null, onDismiss: () -> Unit,
) {
    val p = Fin.c
    Glass(Modifier.padding(top = 12.dp), radius = com.finanplus.ui.theme.FinRadius.card, padding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIcon(icon, p.accent, size = 22.dp, filled = true)
            Spacer(Modifier.width(8.dp))
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), modifier = Modifier.semantics { heading() })
        }
        Text(text, style = MaterialTheme.typography.bodyMedium, color = p.text, modifier = Modifier.padding(top = 6.dp))
        Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onAction, Modifier.heightIn(min = 48.dp), shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)) { Text(action, fontWeight = FontWeight.Bold) }
            if (secondary != null && onSecondary != null) TextButton(onClick = onSecondary, Modifier.heightIn(min = 48.dp)) { Text(secondary, color = p.accent, fontWeight = FontWeight.SemiBold) }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onDismiss, Modifier.heightIn(min = 48.dp)) { Text("Agora não", color = p.muted) }
        }
    }
}

/** Ajustes › Aplicativo › Atualizações. */
@Composable
fun UpdateSettings() {
    val ctx = LocalContext.current
    val p = Fin.c
    val prefs = DevicePrefs.get(ctx)
    val dev by prefs.flow.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var link by remember { mutableStateOf<UpdateCheck.Release?>(null) }
    val fromStore = remember { Updates.installer(ctx)?.let { !UpdateCheck.shouldRemind(false, false, it) } ?: false }

    SwitchRow(
        "Buscar atualizações no GitHub",
        "Uma vez por dia, ao abrir o app, consulta a página de versões do Finan+ no GitHub e avisa no Início se houver uma nova. Nada é baixado nem instalado sozinho, e nenhum dado seu é enviado.",
        dev.updateCheck,
    ) { on ->
        prefs.update { it.copy(updateCheck = on, updateReminderDismissed = true) }
        if (!on) { Updates.clear(ctx); status = null; link = null }
    }
    if (fromStore) Text(
        "Você instalou o Finan+ por uma loja (como o F-Droid), que já atualiza o app. Esta busca é útil para quem instalou o APK pelo GitHub.",
        style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(top = 2.dp, bottom = 6.dp),
    )
    if (dev.updateCheck) Column(Modifier.padding(top = 4.dp)) {
        Pill(if (busy) "Verificando…" else "Verificar agora", Modifier.fillMaxWidth(), icon = Ico.DOWN) {
            if (busy) return@Pill
            busy = true; status = null; link = null
            scope.launch {
                status = when (val r = Updates.check(ctx)) {
                    is Updates.Result.Available -> { link = r.release; "A versão ${r.release.version} está disponível (você usa a ${BuildConfig.VERSION_NAME})." }
                    Updates.Result.UpToDate -> "Você já usa a versão mais recente (${BuildConfig.VERSION_NAME})."
                    is Updates.Result.Failed -> r.message
                }
                busy = false
            }
        }
        status?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = p.text, modifier = Modifier.padding(top = 6.dp).semantics { liveRegion = LiveRegionMode.Polite }) }
        link?.let { r -> Pill("Baixar a ${r.version}", Modifier.fillMaxWidth().padding(top = 6.dp), selected = true) { download(ctx, r) } }
    }
}

/**
 * Baixa o APK pelo gerenciador de downloads do Android (ApkDownload). Se não der (versão sem APK, gerenciador
 * desativado), abre no navegador como antes.
 */
private fun download(ctx: Context, r: UpdateCheck.Release) {
    if (ApkDownload.start(ctx, r)) Toast.makeText(ctx, "Baixando a ${r.version}. Quando terminar, toque na notificação para instalar.", Toast.LENGTH_LONG).show()
    else openLink(ctx, r.downloadUrl)
}

/** Abre um link do GitHub no navegador (só https://github.com/, ver UpdateCheck.parse). */
private fun openLink(ctx: Context, url: String) {
    if (!url.startsWith("https://github.com/")) return
    AppLock.allowExternalOnce()
    try { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    catch (_: ActivityNotFoundException) { AppLock.endExternal() }
}
