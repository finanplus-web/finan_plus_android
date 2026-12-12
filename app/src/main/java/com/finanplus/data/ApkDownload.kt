// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.data

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import com.finanplus.core.UpdateCheck

/**
 * "Baixar" do aviso de versão nova (ATUALIZACOES.md): entrega o download do APK ao gerenciador de downloads
 * do Android em vez de abrir o navegador. Alguns navegadores (Brave, Firefox) travam em 100% com APKs do GitHub.
 * O sistema mostra o progresso na notificação; ao terminar, tocar nela abre o instalador do Android, que confere
 * a assinatura e pede a confirmação. O app não instala nada sozinho nem pede permissão de instalar apps.
 */
object ApkDownload {
    /** Começa o download. false = sem APK na versão ou sem gerenciador de downloads (quem chama abre o navegador). */
    fun start(ctx: Context, r: UpdateCheck.Release): Boolean {
        val url = r.apkUrl ?: return false
        val name = UpdateCheck.apkFileName(r.version) ?: return false
        val dm = ctx.getSystemService(DownloadManager::class.java) ?: return false
        val req = DownloadManager.Request(Uri.parse(url))
            .setTitle("Finan+ ${r.version}")
            .setDescription("Toque quando terminar para instalar")
            .setMimeType(UpdateCheck.APK_MIME)
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        // Android 10+: pasta Downloads sem pedir permissão; antes disso, a pasta do próprio app (também sem permissão)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name)
        else req.setDestinationInExternalFilesDir(ctx, Environment.DIRECTORY_DOWNLOADS, name)
        return runCatching { dm.enqueue(req); true }.getOrDefault(false)
    }
}
