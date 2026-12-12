// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.screenshots

import android.Manifest
import android.app.Application
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.finanplus.MainActivity
import com.finanplus.core.NotifyOptions
import com.finanplus.core.ThemeId
import com.finanplus.data.DevicePrefs
import com.finanplus.data.Repo
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Ajustes › Notificações e widget com as escolhas do aviso de vencimentos (NOTIFICACOES.md). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class, qualifiers = "w412dp-h915dp-port-xxhdpi")
@OptIn(ExperimentalRoborazziApi::class)
class NotificacoesVisualTest {
    @get:Rule val compose = createEmptyComposeRule()
    private val dir = File(System.getProperty("finan.screenshots.dir") ?: "build/screenshots").apply { mkdirs() }
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private fun has(text: String) = compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun escolhasDoAvisoDeVencimentos() {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        DevicePrefs.get(app).askedNotifications = true
        DevicePrefs.get(app).welcomeSeen = true
        DevicePrefs.get(app).update {
            it.copy(updateReminderDismissed = true, notifications = true,
                notify = NotifyOptions(daysBefore = 3, weekdays = setOf(1, 3, 5), income = false))
        }
        Repo.showForScreenshots(DemoData.state().copy(theme = ThemeId.LIGHT))
        ActivityScenario.launch(MainActivity::class.java).use {
            compose.onNode(hasContentDescription("Ajustes")).performClick()
            compose.waitForIdle()
            compose.onAllNodes(hasScrollToNodeAction() and androidx.compose.ui.test.hasAnyDescendant(hasText("Aparência"))).onLast().performScrollToNode(hasText("Notificações e widget"))
            compose.waitForIdle()
            assertTrue("resumo do item (desligado: ${has("Avisos de vencimento desligados")}; textos: ${compose.onAllNodes(hasText("Avisos", substring = true)).fetchSemanticsNodes().map { it.config }})", has("Avisos: seg, qua, sex · 3 dias antes"))
            compose.onNode(hasText("Notificações e widget") and androidx.compose.ui.test.hasClickAction()).performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
            compose.waitForIdle()
            assertTrue(has("Contas atrasadas") && has("Faturas do cartão") && has("3 dias antes") && has("Nos outros dias, avisar o que vence hoje"))
            captureScreenRoboImage(File(dir, "ajustes-notificacoes.png").path)
        }
        DevicePrefs.get(app).update { it.copy(notify = NotifyOptions()) }
    }
}
