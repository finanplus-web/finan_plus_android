// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui

import com.finanplus.core.Kind
import com.finanplus.ui.screens.AppShortcuts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Atalhos ao segurar o ícone (ATALHOS.md). */
class AppShortcutsTest {
    @Test fun cadaAtalhoAbreSuaTela() {
        assertEquals(Sheet.TxEdit(Kind.EXPENSE), AppShortcuts.sheetFor(AppShortcuts.EXPENSE))
        assertEquals(Sheet.TxEdit(Kind.INCOME), AppShortcuts.sheetFor(AppShortcuts.INCOME))
        assertEquals(Sheet.TransferEdit(), AppShortcuts.sheetFor(AppShortcuts.TRANSFER))
        assertEquals(Sheet.BillImport(), AppShortcuts.sheetFor(AppShortcuts.BILL))
    }

    @Test fun abrirOAppNormalmenteNaoAbreTela() {
        assertNull(AppShortcuts.sheetFor(null))
        assertNull(AppShortcuts.sheetFor("android.intent.action.MAIN"))
        assertNull(AppShortcuts.sheetFor("android.intent.action.SEND"))
    }

    /** O XML dos atalhos usa exatamente as ações que o app reconhece, apontando para a MainActivity. */
    @Test fun xmlDosAtalhosBateComOCodigo() {
        val xml = listOf("src/main/res/xml/shortcuts.xml", "app/src/main/res/xml/shortcuts.xml").map(::File).first { it.exists() }.readText()
        val actions = Regex("android:action=\"([^\"]+)\"").findAll(xml).map { it.groupValues[1] }.toList()
        assertEquals(listOf(AppShortcuts.EXPENSE, AppShortcuts.INCOME, AppShortcuts.TRANSFER, AppShortcuts.BILL), actions)
        assertEquals(4, Regex("android:targetClass=\"com.finanplus.MainActivity\"").findAll(xml).count())
        assertTrue(actions.all { AppShortcuts.sheetFor(it) != null })
    }
}
