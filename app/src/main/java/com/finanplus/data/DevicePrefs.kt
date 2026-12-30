// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.data

import android.content.Context
import androidx.core.content.edit
import com.finanplus.security.AppLock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Configurações que pertencem a ESTE aparelho e nunca vão para o backup:
 * PIN, biometria, bloqueio automático, notificações, widget, bloqueio de capturas de tela, opções do assistente
 * e como a aba Lançamentos mostra o saldo dos meses.
 * O PIN é guardado só como hash PBKDF2 com sal.
 */
data class DeviceSettings(
    val pinHash: String = "",
    val biometric: Boolean = false,
    val notifications: Boolean = true,
    val widgetValues: Boolean = true,
    /** como estava "Mostrar valores no widget" antes do PIN ou da digital, para voltar quando o bloqueio sair (WIDGETS.md) */
    val widgetValuesUnlocked: Boolean = false,
    val secureScreen: Boolean = true,
    /**
     * Bloqueio automático ao voltar do segundo plano: [AppLock.AUTOLOCK_IMMEDIATE] (padrão), N minutos ou
     * [AppLock.AUTOLOCK_ON_OPEN] (só ao abrir o app). Fica no aparelho: restaurar um backup não muda a segurança.
     */
    val autoLock: Int = AppLock.AUTOLOCK_IMMEDIATE,
    // ---- assistente (cada função pode ser desligada separadamente) ----
    /** sugerir categoria pela descrição ao criar lançamentos */
    val assistCategory: Boolean = true,
    /** resumo do mês e dicas no Início */
    val assistTips: Boolean = true,
    /** perguntas rápidas */
    val assistAsk: Boolean = true,
    /** dicas que o usuário dispensou (ids estáveis, ver core/assist/Insights.kt) */
    val dismissedTips: Set<String> = emptySet(),
    /**
     * Lançamentos: o saldo do período soma o saldo das contas que vem dos meses anteriores (saldo inicial incluído).
     * Desligado por padrão: cada mês mostra só o que entrou e saiu nele (visão isolada).
     */
    val accumulateBalance: Boolean = false,
    /** efeito vidro (Ajustes › Aparência): opcional, desligado por padrão, vale para todos os temas */
    val glass: Boolean = false,
    /** Meu dinheiro: seções Contas e Cartões abertas (padrão: as duas abertas; ver MEU-DINHEIRO.md) */
    val moneyAccountsOpen: Boolean = true,
    val moneyCardsOpen: Boolean = true,
    /** busca de atualizações no GitHub (ATUALIZACOES.md): opcional, DESLIGADA por padrão */
    val updateCheck: Boolean = false,
    /** o lembrete do Início ("dá para ativar a busca de atualizações") já foi dispensado ou atendido */
    val updateReminderDismissed: Boolean = false,
    /** o que entra no aviso de vencimentos, antecedência e dias da semana (NOTIFICACOES.md) */
    val notify: com.finanplus.core.NotifyOptions = com.finanplus.core.NotifyOptions(),
) {
    val hasPin get() = pinHash.isNotEmpty()
    /** O app pede desbloqueio se houver PIN, digital, ou os dois. */
    val lockEnabled get() = hasPin || biometric

    /**
     * Liga ou desliga o PIN e a digital. Ligar qualquer um esconde os valores dos widgets, que ficam na tela inicial,
     * fora do bloqueio. Tirar o último devolve a opção como estava antes: sem isso, o widget seguia em "R$ ••••".
     */
    fun withLock(pinHash: String = this.pinHash, biometric: Boolean = this.biometric): DeviceSettings {
        val n = copy(pinHash = pinHash, biometric = biometric)
        val added = (n.hasPin && !hasPin) || (n.biometric && !this.biometric)
        return when {
            added -> n.copy(widgetValues = false, widgetValuesUnlocked = if (lockEnabled) widgetValuesUnlocked || widgetValues else widgetValues)
            lockEnabled && !n.lockEnabled -> n.copy(widgetValues = widgetValues || widgetValuesUnlocked, widgetValuesUnlocked = false)
            else -> n
        }
    }

    /** A escolha feita à mão vale mesmo depois de tirar o bloqueio. */
    fun withWidgetValues(show: Boolean) = copy(widgetValues = show, widgetValuesUnlocked = show && lockEnabled)
}

class DevicePrefs private constructor(context: Context) {
    private val sp = context.getSharedPreferences("finanplus_device", Context.MODE_PRIVATE)
    private val _flow = MutableStateFlow(load())
    val flow: StateFlow<DeviceSettings> = _flow
    val value get() = _flow.value

    private fun load() = DeviceSettings(
        pinHash = sp.getString("pin", "") ?: "",
        biometric = sp.getBoolean("biometric", false),
        notifications = sp.getBoolean("notifications", true),
        widgetValues = sp.getBoolean("widgetValues", true),
        widgetValuesUnlocked = sp.getBoolean("widgetValuesUnlocked", false),
        secureScreen = sp.getBoolean("secureScreen", true),
        autoLock = sp.getInt("autoLock", AppLock.AUTOLOCK_IMMEDIATE).takeIf { it in AppLock.AUTOLOCK_OPTIONS } ?: AppLock.AUTOLOCK_IMMEDIATE,
        assistCategory = sp.getBoolean("assistCategory", true),
        assistTips = sp.getBoolean("assistTips", true),
        assistAsk = sp.getBoolean("assistAsk", true),
        dismissedTips = sp.getStringSet("dismissedTips", emptySet())?.toSet() ?: emptySet(),
        accumulateBalance = sp.getBoolean("accumulateBalance", false),
        glass = sp.getBoolean("glass", false),
        moneyAccountsOpen = sp.getBoolean("moneyAccountsOpen", true),
        moneyCardsOpen = sp.getBoolean("moneyCardsOpen", true),
        updateCheck = sp.getBoolean("updateCheck", false),
        updateReminderDismissed = sp.getBoolean("updateReminderDismissed", false),
        notify = com.finanplus.core.NotifyOptions(
            bills = sp.getBoolean("notifyBills", true),
            overdue = sp.getBoolean("notifyOverdue", true),
            income = sp.getBoolean("notifyIncome", true),
            invoices = sp.getBoolean("notifyInvoices", true),
            daysBefore = sp.getInt("notifyDaysBefore", 2).takeIf { it in com.finanplus.core.NotifyOptions.DAYS_BEFORE_OPTIONS } ?: 2,
            weekdays = sp.getStringSet("notifyWeekdays", null)?.mapNotNull { it.toIntOrNull()?.takeIf { d -> d in 1..7 } }?.toSet()
                ?: com.finanplus.core.NotifyOptions.ALL_DAYS,
            dueTodayAnyDay = sp.getBoolean("notifyDueTodayAnyDay", true),
        ),
    )

    fun update(f: (DeviceSettings) -> DeviceSettings) {
        val n = f(_flow.value)
        sp.edit(commit = true) {
            putString("pin", n.pinHash); putBoolean("biometric", n.biometric); putBoolean("notifications", n.notifications)
            putBoolean("widgetValues", n.widgetValues); putBoolean("widgetValuesUnlocked", n.widgetValuesUnlocked); putBoolean("secureScreen", n.secureScreen); putInt("autoLock", n.autoLock)
            remove("materialIcons") // preferência da fase de teste dos ícones, não é mais usada
            putBoolean("assistCategory", n.assistCategory); putBoolean("assistTips", n.assistTips); putBoolean("assistAsk", n.assistAsk)
            putBoolean("accumulateBalance", n.accumulateBalance)
            putBoolean("glass", n.glass)
            putBoolean("moneyAccountsOpen", n.moneyAccountsOpen); putBoolean("moneyCardsOpen", n.moneyCardsOpen)
            putBoolean("updateCheck", n.updateCheck); putBoolean("updateReminderDismissed", n.updateReminderDismissed)
            putBoolean("notifyBills", n.notify.bills); putBoolean("notifyOverdue", n.notify.overdue)
            putBoolean("notifyIncome", n.notify.income); putBoolean("notifyInvoices", n.notify.invoices)
            putInt("notifyDaysBefore", n.notify.daysBefore); putBoolean("notifyDueTodayAnyDay", n.notify.dueTodayAnyDay)
            putStringSet("notifyWeekdays", n.notify.weekdays.map { it.toString() }.toHashSet())
            // guarda só as últimas 200 dicas dispensadas (os ids incluem o mês, então as antigas deixam de importar)
            putStringSet("dismissedTips", HashSet(n.dismissedTips.toList().takeLast(200)))
        }
        _flow.value = n
    }

    /**
     * Antecipar parcelas (ANTECIPAR.md): a última escolha de "Pagar agora com o saldo da conta" neste cartão.
     * Desligado por padrão: na maioria dos bancos (Itaú, Inter, BB) o valor vai para a fatura atual; no Nubank sai da conta na hora.
     */
    fun anticipatePayNow(cardId: String): Boolean = sp.getBoolean("anticipatePayNow_$cardId", false)
    fun setAnticipatePayNow(cardId: String, v: Boolean) = sp.edit { putBoolean("anticipatePayNow_$cardId", v) }

    /** Já pedimos a permissão de notificação ao usuário (pede só uma vez). */
    var askedNotifications: Boolean
        get() = sp.getBoolean("askedNotifications", false)
        set(v) = sp.edit { putBoolean("askedNotifications", v) }

    /** A tela de boas-vindas já foi vista (ou o app já tinha dados quando ela chegou). */
    var welcomeSeen: Boolean
        get() = sp.getBoolean("welcomeSeen", false)
        set(v) = sp.edit(commit = true) { putBoolean("welcomeSeen", v) }

    /** A migração das categorias (cartão e limite especial fora da lista, Empréstimo → Dívidas) já rodou neste aparelho. */
    var categoriesMigrated: Boolean
        get() = sp.getBoolean("categoriesMigrated", false)
        set(v) = sp.edit(commit = true) { putBoolean("categoriesMigrated", v) }

    /** Última busca de atualizações que respondeu (ms); a automática roda no máximo uma vez por dia. */
    var lastUpdateCheck: Long
        get() = sp.getLong("lastUpdateCheck", 0L)
        set(v) = sp.edit { putLong("lastUpdateCheck", v) }

    /** Versão nova que o usuário dispensou no Início ("Agora não"): não aparece de novo até sair outra. */
    var dismissedUpdate: String
        get() = sp.getString("dismissedUpdate", "") ?: ""
        set(v) = sp.edit { putString("dismissedUpdate", v) }

    /** Última versão nova encontrada (para o aviso continuar no Início entre aberturas, sem buscar de novo). */
    var knownUpdate: String
        get() = sp.getString("knownUpdate", "") ?: ""
        set(v) = sp.edit { putString("knownUpdate", v) }

    /** Marca o que já foi notificado hoje, para não repetir a mesma notificação. */
    var lastNotified: String
        get() = sp.getString("lastNotified", "") ?: ""
        set(v) = sp.edit { putString("lastNotified", v) }

    /**
     * Migração da 1.1.1 (uma vez): o bloqueio automático saiu do AppState (que vai para o backup) e veio para cá;
     * o antigo "Desativado" (0) vira "Imediato". Quem já usa PIN/digital passa a ter os valores do widget ocultos.
     */
    fun migrate(legacyAutoLock: Int) {
        if (sp.getBoolean("migrated111", false)) return
        update { it.copy(autoLock = if (legacyAutoLock > 0) legacyAutoLock else AppLock.AUTOLOCK_IMMEDIATE, widgetValues = it.widgetValues && !it.lockEnabled) }
        sp.edit(commit = true) { putBoolean("migrated111", true) }
    }

    fun wipe() { sp.edit(commit = true) { clear() }; _flow.value = load() }

    companion object {
        @Volatile private var inst: DevicePrefs? = null
        fun get(context: Context): DevicePrefs = inst ?: synchronized(this) { inst ?: DevicePrefs(context.applicationContext).also { inst = it } }
    }
}
