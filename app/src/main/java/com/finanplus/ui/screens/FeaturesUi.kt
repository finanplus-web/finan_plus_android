// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.finanplus.core.AppState
import com.finanplus.core.Feature
import com.finanplus.core.Features
import com.finanplus.data.Repo
import com.finanplus.ui.LocalNav
import com.finanplus.ui.LocalTxSnackbar
import com.finanplus.ui.Tab
import com.finanplus.ui.components.AppIcon
import com.finanplus.ui.components.Ico
import com.finanplus.ui.components.LocalDialogs
import com.finanplus.ui.components.LocalToday
import com.finanplus.ui.components.SwitchRow
import com.finanplus.ui.theme.Fin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/** Nome da página de Ajustes com os recursos opcionais (RECURSOS.md). */
internal const val FEATURES_PAGE = "Recursos do app"

/** Pedido para abrir uma página de Ajustes a partir de outra tela (o SettingsScreen consome e limpa). */
object SettingsOpen {
    val page = MutableStateFlow<String?>(null)
    /** página mostrada agora (null = lista); a cor do fundo de Ajustes sai daqui */
    val shown = androidx.compose.runtime.mutableStateOf<String?>(null)
    /** centro da engrenagem do Início (coordenadas da raiz): Ajustes abre como um círculo crescendo dali */
    val origin = androidx.compose.runtime.mutableStateOf<androidx.compose.ui.geometry.Offset?>(null)
}

/** Abre Ajustes › Recursos do app. */
fun openFeaturesPage(nav: com.finanplus.ui.Nav) { SettingsOpen.page.value = FEATURES_PAGE; nav.tab = Tab.PREFS }

/**
 * Ajustes › Recursos do app: um interruptor por recurso, nos grupos de [Feature.groups].
 * Ocultar um recurso que tem dados pede confirmação, com o aviso de [Features.hideWarning].
 */
@Composable
fun FeaturesSettings(s: AppState) {
    val p = Fin.c
    val dialogs = LocalDialogs.current
    val today = LocalToday.current
    com.finanplus.ui.components.Glass(padding = 16.dp, wash = p.inset) { Text(
        "Escolha o que aparece no Finan+. Ocultar só tira da tela: nada é apagado, e as contas continuam certas. Itens ocultos somem do Início, de Meu dinheiro, do menu do + e das dicas do Assistente.",
        style = MaterialTheme.typography.bodyMedium,
    ) }
    Feature.groups.forEach { g ->
        com.finanplus.ui.components.GroupTitle(g)
        SettingsBlock {
            Feature.entries.filter { it.group == g }.forEach { f ->
                SwitchRow(f.title, f.desc, Features.visible(s, f)) { on ->
                    if (on) Repo.update { Features.set(it, f, true) }
                    else {
                        val warn = Features.hideWarning(s, f, today)
                        if (warn == null) Repo.update { Features.set(it, f, false) }
                        else dialogs.confirm("Ocultar ${f.title}?", "$warn Nada é apagado: dá para mostrar de novo aqui quando quiser.", ok = "Ocultar") {
                            Repo.update { Features.set(it, f, false) }
                        }
                    }
                }
            }
        }
    }
}

/** Fim de Meu dinheiro: atalho para escolher o que aparece (mostra quantos recursos estão ocultos). */
@Composable
fun FeaturesHint(s: AppState) {
    val p = Fin.c
    val nav = LocalNav.current
    val n = Features.hidden(s).size
    Row(
        Modifier.fillMaxWidth().padding(top = 10.dp).clip(RoundedCornerShape(14.dp)).heightIn(min = 48.dp)
            .clickable(role = Role.Button) { openFeaturesPage(nav) }.padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(Ico.TUNE, p.accent, size = 18.dp)
        Text(
            if (n == 0) "Escolher o que aparece no app" else "Escolher o que aparece no app · ${com.finanplus.core.Words.count(n, "recurso oculto", "recursos ocultos")}",
            Modifier.padding(start = 8.dp), style = MaterialTheme.typography.bodyMedium, color = p.accent, fontWeight = FontWeight.SemiBold,
        )
    }
}

/**
 * Botão de opções de um card do Início: "Ocultar <recurso> do app" (com Desfazer no aviso) e "Escolher recursos…".
 */
@Composable
fun FeatureCardMenu(f: Feature) {
    val p = Fin.c
    val nav = LocalNav.current
    val snackbar = LocalTxSnackbar.current
    val scope = rememberCoroutineScope()
    var open by remember { mutableStateOf(false) }
    Box {
        Box(
            Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button) { open = true }
                .semantics { contentDescription = "Opções do card ${f.title}" },
            contentAlignment = Alignment.Center,
        ) { AppIcon(Ico.TUNE, p.muted, size = 20.dp) }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text("Ocultar ${f.title} do app") },
                leadingIcon = { AppIcon(Ico.CLOSE, p.text, size = 18.dp) },
                onClick = {
                    open = false
                    Repo.update { Features.set(it, f, false) }
                    scope.launch {
                        val r = snackbar.showSnackbar("${f.title} oculto. Reative em Ajustes › $FEATURES_PAGE.", actionLabel = "Desfazer", withDismissAction = true)
                        if (r == SnackbarResult.ActionPerformed) Repo.update { Features.set(it, f, true) }
                    }
                },
            )
            DropdownMenuItem(
                text = { Text("Escolher recursos…") },
                leadingIcon = { AppIcon(Ico.TUNE, p.text, size = 18.dp) },
                onClick = { open = false; openFeaturesPage(nav) },
            )
        }
    }
}
