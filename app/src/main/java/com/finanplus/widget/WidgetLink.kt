// Finan+ — Copyright (C) 2026 bezkyn
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.finanplus.MainActivity
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * O que abre ao tocar em um widget. Como nos atalhos do ícone (ATALHOS.md), a MainActivity só guarda o pedido em
 * [pending] e o Root abre depois do desbloqueio. O pedido nunca muda dados: [SHOW] ainda pergunta antes.
 */
data class WidgetLink(val target: Target, val id: String = "") {
    enum class Target(val path: String) { HOME("inicio"), BILLS("contas"), INVOICE("fatura"), GOAL("meta"), LIMITS("limites"), SHOW("mostrar") }

    fun intent(context: Context): Intent = Intent(context, MainActivity::class.java)
        .setAction(ACTION)
        .setData(Uri.Builder().scheme("finanplus").authority("widget").appendPath(target.path).apply { if (id.isNotEmpty()) appendPath(id) }.build())
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    companion object {
        const val ACTION = "com.finanplus.action.ABRIR_WIDGET"
        val pending = MutableStateFlow<WidgetLink?>(null)

        fun parse(action: String?, path: List<String>?): WidgetLink? {
            if (action != ACTION) return null
            val target = Target.entries.firstOrNull { it.path == path?.firstOrNull() } ?: return null
            return WidgetLink(target, path?.getOrNull(1).orEmpty())
        }
    }
}
