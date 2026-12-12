// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.finanplus.core.Donation
import com.finanplus.ui.components.Ico
import com.finanplus.ui.components.Pill
import com.finanplus.ui.theme.Fin

/**
 * Ajustes › Aplicativo › Sobre: "Apoiar o Finan+" (DOACAO.md). Discreto, sem lembretes: só copia o Pix
 * (copia e cola, sem valor fixo) ou a chave. Nada é enviado; o código é montado no próprio app.
 */
@Composable
fun DonationSection() {
    val ctx = LocalContext.current
    val p = Fin.c
    Column(Modifier.padding(top = 14.dp)) {
        Text("Apoiar o Finan+", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
        Text(
            "O Finan+ é gratuito, sem anúncios e sem coleta de dados. Se ele ajuda você, dá para apoiar o desenvolvimento com um Pix de qualquer valor. É opcional e nada muda no app.",
            style = MaterialTheme.typography.bodySmall, color = p.muted, modifier = Modifier.padding(top = 2.dp, bottom = 8.dp),
        )
        Pill("Copiar Pix copia e cola", Modifier.fillMaxWidth(), selected = true, icon = Ico.HEALTH) {
            copy(ctx, "Pix Finan+", Donation.pixCode, "Pix copiado. Cole no app do seu banco e escolha o valor.")
        }
        Pill("Copiar chave Pix", Modifier.fillMaxWidth().padding(top = 6.dp)) {
            copy(ctx, "Chave Pix Finan+", Donation.PIX_KEY, "Chave Pix (aleatória) copiada.")
        }
    }
}

private fun copy(ctx: Context, label: String, text: String, message: String) {
    ctx.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(ctx, message, Toast.LENGTH_SHORT).show()
}
