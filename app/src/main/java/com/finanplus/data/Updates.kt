// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.data

import android.content.Context
import android.os.Build
import com.finanplus.BuildConfig
import com.finanplus.core.UpdateCheck
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/**
 * Busca de atualizações no GitHub (ATUALIZACOES.md). Só roda se o usuário ligar em Ajustes › Aplicativo.
 * Faz um GET em releases/latest do repositório oficial, sem cookies nem dados do usuário (só o cabeçalho
 * User-Agent com a versão do app, que a API do GitHub exige). Nada é baixado nem instalado sozinho:
 * o Início mostra o aviso e o botão abre a página ou o APK no navegador.
 */
object Updates {
    sealed interface Result {
        data class Available(val release: UpdateCheck.Release) : Result
        data object UpToDate : Result
        data class Failed(val message: String) : Result
    }

    private val _available = MutableStateFlow<UpdateCheck.Release?>(null)
    /** versão nova encontrada nesta abertura do app (null = nenhuma, ou a busca está desligada) */
    val available: StateFlow<UpdateCheck.Release?> = _available

    /** Ao abrir o app: busca se estiver ligada e já tiver passado um dia desde a última. */
    suspend fun checkIfDue(ctx: Context) {
        val prefs = DevicePrefs.get(ctx)
        if (!prefs.value.updateCheck) return
        // a versão achada antes continua no Início até a próxima busca (sem rede a cada abertura)
        if (_available.value == null) prefs.knownUpdate.takeIf { it.isNotEmpty() }?.let { v ->
            if (UpdateCheck.isNewer(v, BuildConfig.VERSION_NAME))
                _available.value = UpdateCheck.Release(v, "${UpdateCheck.RELEASES_URL}/tag/v$v", null)
        }
        if (UpdateCheck.due(prefs.lastUpdateCheck, System.currentTimeMillis())) check(ctx)
    }

    /** Busca agora ("Verificar agora" em Ajustes ou a automática). */
    suspend fun check(ctx: Context): Result {
        val prefs = DevicePrefs.get(ctx)
        val r = withContext(Dispatchers.IO) { fetch() }
        if (r !is Result.Failed) prefs.lastUpdateCheck = System.currentTimeMillis()
        when (r) {
            is Result.Available -> { prefs.knownUpdate = r.release.version; _available.value = r.release }
            Result.UpToDate -> { prefs.knownUpdate = ""; _available.value = null }
            is Result.Failed -> Unit
        }
        return r
    }

    /** Desligar a busca tira o aviso do Início na hora. */
    fun clear(ctx: Context) {
        DevicePrefs.get(ctx).knownUpdate = ""
        _available.value = null
    }

    private fun fetch(): Result = try {
        val c = (URL(UpdateCheck.API_URL).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000; readTimeout = 10_000
            instanceFollowRedirects = true
            useCaches = false
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "FinanPlus-Android/${BuildConfig.VERSION_NAME}")
        }
        try {
            when (val code = c.responseCode) {
                200 -> {
                    // resposta limitada a 1 MB (releases/latest tem poucos KB)
                    val text = c.inputStream.use { it.readNBytesCompat(1 shl 20) }.toString(Charsets.UTF_8)
                    val rel = UpdateCheck.parse(text)
                    when {
                        rel == null -> Result.Failed("Não foi possível ler a resposta do GitHub.")
                        UpdateCheck.isNewer(rel.version, BuildConfig.VERSION_NAME) -> Result.Available(rel)
                        else -> Result.UpToDate
                    }
                }
                404 -> Result.UpToDate // nenhuma versão publicada ainda
                403, 429 -> Result.Failed("O GitHub limitou as consultas por agora. Tente mais tarde.")
                else -> Result.Failed("O GitHub respondeu com erro ($code).")
            }
        } finally { c.disconnect() }
    } catch (e: java.io.IOException) {
        Result.Failed("Sem conexão com o GitHub. Verifique a internet e tente de novo.")
    } catch (e: Exception) {
        Result.Failed("Não foi possível verificar atualizações.")
    }

    private fun java.io.InputStream.readNBytesCompat(max: Int): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        val buf = ByteArray(8192)
        while (out.size() < max) {
            val n = read(buf, 0, minOf(buf.size, max - out.size()))
            if (n < 0) break
            out.write(buf, 0, n)
        }
        return out.toByteArray()
    }

    /** Pacote que instalou o app (F-Droid, Play, navegador...). null = desconhecido ou instalado por arquivo. */
    fun installer(ctx: Context): String? = runCatching {
        val pm = ctx.packageManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) pm.getInstallSourceInfo(ctx.packageName).installingPackageName
        else @Suppress("DEPRECATION") pm.getInstallerPackageName(ctx.packageName)
    }.getOrNull()
}
