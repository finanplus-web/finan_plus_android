// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

/**
 * Busca de atualizações no GitHub (ATUALIZACOES.md): regras puras, sem rede.
 * A busca é opcional e vem DESLIGADA; quem liga é o usuário, em Ajustes › Aplicativo.
 * O app só lê a última versão publicada (releases/latest) do repositório oficial: não manda nenhum dado do usuário.
 */
object UpdateCheck {
    /** Repositório oficial de onde sai o APK (o mesmo da página de Releases). */
    const val REPO = "finanplus-web/finan_plus_android"
    const val API_URL = "https://api.github.com/repos/$REPO/releases/latest"
    const val RELEASES_URL = "https://github.com/$REPO/releases"
    /** No máximo uma busca automática por dia (ao abrir o app). "Verificar agora" ignora o intervalo. */
    const val INTERVAL_MS = 24L * 60 * 60 * 1000

    /** Lojas que já atualizam o app sozinhas: quem instalou por elas não recebe o lembrete de ativar a busca. */
    private val STORES = setOf("org.fdroid.fdroid", "org.fdroid.basic", "com.looker.droidify", "com.machiav3lli.fdroid", "dev.imranr.obtainium", "com.android.vending")

    data class Release(
        /** versão sem o "v" (ex.: 1.16.0) */
        val version: String,
        /** página da versão no GitHub (novidades e arquivos) */
        val pageUrl: String,
        /** link direto do APK, quando a versão tem um */
        val apkUrl: String?,
    ) {
        /** Para onde o botão "Baixar" leva: o APK, se houver; senão a página da versão. */
        val downloadUrl get() = apkUrl ?: pageUrl
    }

    /**
     * Lê a resposta de releases/latest. null = resposta inválida, rascunho, pré-versão ou link fora do GitHub
     * (nunca abrimos um endereço que não seja do github.com).
     */
    fun parse(text: String): Release? {
        val o = runCatching { Json.parse(text) }.getOrNull() as? Map<*, *> ?: return null
        if (o["draft"] == true || o["prerelease"] == true) return null
        val tag = (o["tag_name"] as? String)?.trim().orEmpty()
        val version = tag.removePrefix("v").removePrefix("V")
        if (parts(version) == null) return null
        val page = (o["html_url"] as? String)?.takeIf(::isGithub) ?: "$RELEASES_URL/tag/$tag"
        val apk = (o["assets"] as? List<*>).orEmpty().mapNotNull { a ->
            val m = a as? Map<*, *> ?: return@mapNotNull null
            val name = m["name"] as? String ?: return@mapNotNull null
            val url = m["browser_download_url"] as? String ?: return@mapNotNull null
            if (name.endsWith(".apk", ignoreCase = true) && isGithub(url)) url else null
        }.firstOrNull()
        return Release(version, page, apk)
    }

    private fun isGithub(url: String) = url.startsWith("https://github.com/")

    /** "1.15.0" → [1, 15, 0]; aceita 1 a 4 números. null = não é uma versão. */
    private fun parts(v: String): List<Int>? {
        val p = v.split('.')
        if (p.size !in 1..4) return null
        return p.map { it.toIntOrNull()?.takeIf { n -> n >= 0 } ?: return null }
    }

    /** a < b → negativo; iguais (1.15 == 1.15.0) → 0; versão inválida conta como 0.0.0. */
    fun compare(a: String, b: String): Int {
        val x = parts(a.removePrefix("v")) ?: listOf(0)
        val y = parts(b.removePrefix("v")) ?: listOf(0)
        for (i in 0 until maxOf(x.size, y.size)) {
            val c = (x.getOrElse(i) { 0 }).compareTo(y.getOrElse(i) { 0 })
            if (c != 0) return c
        }
        return 0
    }

    fun isNewer(latest: String, current: String) = compare(latest, current) > 0

    /** Hora de buscar de novo? (relógio voltando no tempo também libera a busca) */
    fun due(lastCheckMs: Long, nowMs: Long) = lastCheckMs <= 0 || nowMs < lastCheckMs || nowMs - lastCheckMs >= INTERVAL_MS

    /** A versão encontrada aparece no Início? Só se for mais nova que a instalada e o usuário não tiver dispensado ESSA versão. */
    fun shouldShow(r: Release?, current: String, dismissed: String) = r != null && isNewer(r.version, current) && compare(r.version, dismissed) != 0

    /** Lembrete único no Início: busca desligada, lembrete não dispensado e o app não veio de uma loja que já atualiza. */
    fun shouldRemind(enabled: Boolean, reminderDismissed: Boolean, installer: String?) =
        !enabled && !reminderDismissed && installer !in STORES

    const val APK_MIME = "application/vnd.android.package-archive"

    /** Nome do APK baixado (ex.: finan-plus_1.17.0.apk). null se a versão não for só números e pontos. */
    fun apkFileName(version: String): String? = if (parts(version) == null) null else "finan-plus_$version.apk"
}
