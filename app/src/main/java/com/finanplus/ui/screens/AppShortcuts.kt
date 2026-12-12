// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.screens

import com.finanplus.core.Kind
import com.finanplus.ui.Sheet
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Atalhos ao segurar o ícone do Finan+ (ATALHOS.md, res/xml/shortcuts.xml). A MainActivity traduz a ação
 * do atalho numa tela e guarda em [pending]; o Root abre depois do desbloqueio (o PIN continua valendo).
 * As ações são estáveis: launchers guardam atalhos fixados na tela inicial com elas.
 */
object AppShortcuts {
    const val EXPENSE = "com.finanplus.action.NOVA_DESPESA"
    const val INCOME = "com.finanplus.action.NOVA_RECEITA"
    const val TRANSFER = "com.finanplus.action.TRANSFERENCIA"
    const val BILL = "com.finanplus.action.LER_BOLETO"

    val pending = MutableStateFlow<Sheet?>(null)

    /** Tela de cada atalho; null para qualquer outra ação (abrir o app normalmente). */
    fun sheetFor(action: String?): Sheet? = when (action) {
        EXPENSE -> Sheet.TxEdit(Kind.EXPENSE)
        INCOME -> Sheet.TxEdit(Kind.INCOME)
        TRANSFER -> Sheet.TransferEdit()
        BILL -> Sheet.BillImport()
        else -> null
    }
}
