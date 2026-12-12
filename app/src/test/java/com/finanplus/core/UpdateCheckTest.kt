// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.core

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Busca de atualizações no GitHub (ATUALIZACOES.md): só as regras puras, sem rede. */
class UpdateCheckTest {
    private val sample = """
        {"tag_name":"v1.16.0","name":"Finan+ 1.16.0","draft":false,"prerelease":false,
         "html_url":"https://github.com/finanplus-web/finan_plus_android/releases/tag/v1.16.0",
         "assets":[{"name":"finan-plus_1.16.0.apk.sha256","browser_download_url":"https://github.com/finanplus-web/finan_plus_android/releases/download/v1.16.0/finan-plus_1.16.0.apk.sha256"},
                   {"name":"finan-plus_1.16.0.apk","browser_download_url":"https://github.com/finanplus-web/finan_plus_android/releases/download/v1.16.0/finan-plus_1.16.0.apk"}]}
    """.trimIndent()

    @Test fun leAVersaoEOApk() {
        val r = UpdateCheck.parse(sample)!!
        assertEquals("1.16.0", r.version)
        assertEquals("https://github.com/finanplus-web/finan_plus_android/releases/tag/v1.16.0", r.pageUrl)
        assertEquals("https://github.com/finanplus-web/finan_plus_android/releases/download/v1.16.0/finan-plus_1.16.0.apk", r.apkUrl)
        assertEquals(r.apkUrl, r.downloadUrl)
    }

    @Test fun semApkLevaParaAPagina() {
        val r = UpdateCheck.parse("""{"tag_name":"v2.0","html_url":"https://github.com/finanplus-web/finan_plus_android/releases/tag/v2.0","assets":[]}""")!!
        assertNull(r.apkUrl)
        assertEquals(r.pageUrl, r.downloadUrl)
    }

    @Test fun recusaRascunhoPreVersaoERespostaInvalida() {
        assertNull(UpdateCheck.parse(sample.replace("\"draft\":false", "\"draft\":true")))
        assertNull(UpdateCheck.parse(sample.replace("\"prerelease\":false", "\"prerelease\":true")))
        assertNull(UpdateCheck.parse("""{"tag_name":"nightly"}"""))
        assertNull(UpdateCheck.parse("não é json"))
        assertNull(UpdateCheck.parse("[]"))
    }

    @Test fun soAbreLinksDoGithub() {
        val evil = sample.replace("https://github.com/finanplus-web/finan_plus_android/releases/download/v1.16.0/finan-plus_1.16.0.apk\"", "https://exemplo.com/app.apk\"")
            .replace("\"html_url\":\"https://github.com/", "\"html_url\":\"http://github.com/")
        val r = UpdateCheck.parse(evil)!!
        assertNull(r.apkUrl) // o .apk de fora do github.com é ignorado (o .sha256 não é APK)
        assertEquals("${UpdateCheck.RELEASES_URL}/tag/v1.16.0", r.pageUrl)
    }

    @Test fun comparaVersoes() {
        assertTrue(UpdateCheck.isNewer("1.16.0", "1.15.0"))
        assertTrue(UpdateCheck.isNewer("1.15.1", "1.15.0"))
        assertTrue(UpdateCheck.isNewer("1.10.0", "1.9.9"))
        assertTrue(UpdateCheck.isNewer("2.0", "1.15.0"))
        assertFalse(UpdateCheck.isNewer("1.15.0", "1.15.0"))
        assertFalse(UpdateCheck.isNewer("1.15", "1.15.0"))
        assertFalse(UpdateCheck.isNewer("1.14.0", "1.15.0"))
        assertEquals(0, UpdateCheck.compare("v1.15.0", "1.15.0"))
    }

    @Test fun buscaNoMaximoUmaVezPorDia() {
        val day = UpdateCheck.INTERVAL_MS
        assertTrue(UpdateCheck.due(0, 1_000))
        assertFalse(UpdateCheck.due(10 * day, 10 * day + day - 1))
        assertTrue(UpdateCheck.due(10 * day, 11 * day))
        assertTrue(UpdateCheck.due(10 * day, 9 * day)) // relógio voltou no tempo
    }

    @Test fun avisoSomeQuandoDispensadoOuAtualizado() {
        val r = UpdateCheck.parse(sample)
        assertTrue(UpdateCheck.shouldShow(r, "1.15.0", ""))
        assertFalse(UpdateCheck.shouldShow(r, "1.15.0", "1.16.0"))
        assertTrue(UpdateCheck.shouldShow(r, "1.15.0", "1.15.5")) // dispensou outra versão
        assertFalse(UpdateCheck.shouldShow(r, "1.16.0", ""))
        assertFalse(UpdateCheck.shouldShow(null, "1.15.0", ""))
    }

    @Test fun lembreteSoParaQuemNaoAtualizaPorLoja() {
        assertTrue(UpdateCheck.shouldRemind(enabled = false, reminderDismissed = false, installer = null))
        assertTrue(UpdateCheck.shouldRemind(false, false, "com.google.android.packageinstaller"))
        assertFalse(UpdateCheck.shouldRemind(true, false, null))
        assertFalse(UpdateCheck.shouldRemind(false, true, null))
        assertFalse(UpdateCheck.shouldRemind(false, false, "org.fdroid.fdroid"))
        assertFalse(UpdateCheck.shouldRemind(false, false, "com.android.vending"))
    }

    /** Nome do APK baixado: só versões válidas, nunca um caminho (ex.: "../x"). */
    @Test fun nomeDoApkBaixado() {
        assertEquals("finan-plus_1.17.0.apk", UpdateCheck.apkFileName("1.17.0"))
        assertNull(UpdateCheck.apkFileName("../1.17.0"))
        assertNull(UpdateCheck.apkFileName("1.17.0/x"))
        assertNull(UpdateCheck.apkFileName(""))
    }
}
