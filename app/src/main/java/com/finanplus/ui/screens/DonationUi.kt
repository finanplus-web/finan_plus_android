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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finanplus.core.Donation
import com.finanplus.ui.components.Ico
import com.finanplus.ui.components.Pill
import com.finanplus.ui.theme.Fin

/** Título do item em Ajustes › Aplicativo, logo abaixo de Atualizações (DOACAO.md). */
const val DONATE_PAGE = "Apoiar o Finan+"

/**
 * Ajustes › Aplicativo › Apoiar o Finan+ (DOACAO.md). Fica à vista na lista de Ajustes, mas sem lembretes:
 * só copia o Pix (copia e cola, sem valor fixo) ou a chave. Nada é enviado; o código é montado no próprio app.
 */
@Composable
fun DonationSection() {
    val ctx = LocalContext.current
    val p = Fin.c
    Column {
        Column(Modifier.padding(start = 4.dp, end = 4.dp, top = 14.dp, bottom = 18.dp)) {
            com.finanplus.ui.components.AppIcon(Ico.HEALTH, p.red, size = 64.dp, filled = true)
            Text("Gratuito, sem anúncios e sem coleta de dados.", style = MaterialTheme.typography.headlineLarge.copy(fontSize = 33.sp, lineHeight = 39.sp, letterSpacing = (-0.6).sp), fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, modifier = Modifier.padding(top = 12.dp))
            Text("Se ele ajuda você, dá para apoiar o desenvolvimento com um Pix de qualquer valor. É opcional e nada muda no app.",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp), color = p.muted, modifier = Modifier.padding(top = 8.dp))
        }
        com.finanplus.ui.components.BlockButton("Copiar Pix copia e cola", Modifier.fillMaxWidth(), icon = Ico.PIX) {
            copy(ctx, "Pix Finan+", Donation.pixCode, "Pix copiado. Cole no app do seu banco e escolha o valor.")
        }
        com.finanplus.ui.components.BlockButton("Copiar chave Pix", Modifier.fillMaxWidth().padding(top = 10.dp), quiet = true) {
            copy(ctx, "Chave Pix Finan+", Donation.PIX_KEY, "Chave Pix (aleatória) copiada.")
        }
    }
}

private fun copy(ctx: Context, label: String, text: String, message: String) {
    ctx.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(ctx, message, Toast.LENGTH_SHORT).show()
}
