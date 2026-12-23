// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.data

import android.content.Context
import androidx.core.content.edit
import com.finanplus.BuildConfig
import com.finanplus.core.assist.AiContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/**
 * Configuração da IA externa (IA-EXTERNA.md). Fica só neste aparelho: não vai para o backup
 * (allowBackup=false no manifesto) nem para o arquivo exportado.
 */
data class AiSettings(
    val enabled: Boolean = false,
    /** base no formato da OpenAI, ex.: https://api.openai.com/v1 */
    val url: String = "",
    val model: String = "",
    val key: String = "",
) {
    val ready get() = enabled && AiContext.endpoint(url) != null && model.isNotBlank()
}

class AiPrefs private constructor(context: Context) {
    private val sp = context.getSharedPreferences("finanplus_ai", Context.MODE_PRIVATE)
    private val _flow = MutableStateFlow(load())
    val flow: StateFlow<AiSettings> = _flow

    private fun load() = AiSettings(
        enabled = sp.getBoolean("enabled", false),
        url = sp.getString("url", "") ?: "",
        model = sp.getString("model", "") ?: "",
        key = sp.getString("key", "") ?: "",
    )

    fun update(f: (AiSettings) -> AiSettings) {
        val n = f(_flow.value)
        sp.edit { putBoolean("enabled", n.enabled); putString("url", n.url); putString("model", n.model); putString("key", n.key) }
        _flow.value = n
    }

    /** Desliga e apaga endereço, modelo e chave. */
    fun clear() { sp.edit { clear() }; _flow.value = AiSettings() }

    companion object {
        @Volatile private var inst: AiPrefs? = null
        fun get(ctx: Context) = inst ?: synchronized(this) { inst ?: AiPrefs(ctx.applicationContext).also { inst = it } }
    }
}

object AiClient {
    sealed class Result {
        data class Ok(val text: String) : Result()
        data class Failed(val message: String) : Result()
    }

    /** Envia o resumo e a pergunta. Só HTTPS, sem cookies, resposta limitada a 1 MB. */
    suspend fun ask(cfg: AiSettings, summary: String, question: String): Result = withContext(Dispatchers.IO) {
        val url = AiContext.endpoint(cfg.url) ?: return@withContext Result.Failed("Endereço inválido. Use um endereço que comece com https://.")
        try {
            val c = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000; readTimeout = 90_000
                instanceFollowRedirects = false
                useCaches = false
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "FinanPlus-Android/${BuildConfig.VERSION_NAME}")
                if (cfg.key.isNotBlank()) setRequestProperty("Authorization", "Bearer ${cfg.key.trim()}")
            }
            try {
                c.outputStream.use { it.write(AiContext.requestBody(cfg.model, summary, question).toByteArray(Charsets.UTF_8)) }
                val code = c.responseCode
                val stream = if (code in 200..299) c.inputStream else c.errorStream
                val text = stream?.use { readLimited(it, 1 shl 20) }?.toString(Charsets.UTF_8) ?: ""
                when {
                    code in 200..299 -> AiContext.parseAnswer(text)?.let { Result.Ok(it) } ?: Result.Failed("O serviço respondeu num formato que o Finan+ não reconhece.")
                    code == 401 || code == 403 -> Result.Failed("Chave recusada pelo serviço (erro $code). Confira a chave em Ajustes › Assistente.")
                    code == 404 -> Result.Failed("Endereço ou modelo não encontrado (erro 404).")
                    code == 429 -> Result.Failed("O serviço limitou os pedidos por agora (erro 429). Tente mais tarde.")
                    else -> Result.Failed("O serviço respondeu com erro ($code)." + (AiContext.parseError(text)?.let { " $it" } ?: ""))
                }
            } finally { c.disconnect() }
        } catch (e: java.net.SocketTimeoutException) {
            Result.Failed("O serviço demorou demais para responder.")
        } catch (e: java.io.IOException) {
            Result.Failed("Sem conexão com o serviço. Confira a internet e o endereço.")
        } catch (e: Exception) {
            Result.Failed("Não foi possível falar com o serviço.")
        }
    }

    private fun readLimited(input: java.io.InputStream, max: Int): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        val buf = ByteArray(8192)
        while (out.size() < max) {
            val n = input.read(buf, 0, minOf(buf.size, max - out.size()))
            if (n < 0) break
            out.write(buf, 0, n)
        }
        return out.toByteArray()
    }
}
