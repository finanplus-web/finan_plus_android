// Finan+ — Copyright (C) 2026 Juscelino Be
// SPDX-License-Identifier: GPL-3.0-or-later

package com.finanplus.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.glance.GlanceId
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.finanplus.core.AppState
import com.finanplus.core.WidgetView
import com.finanplus.data.DevicePrefs
import com.finanplus.data.DeviceSettings
import com.finanplus.data.Repo
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

/** O que cada widget mostra (WIDGETS.md). */
enum class WidgetKind { BALANCE, BILLS, NEXT, INVOICE, GOAL, LIMITS, ADD }

/**
 * Base dos widgets. Os dados são lidos dentro do conteúdo: enquanto a sessão do Glance está aberta (cerca de um minuto),
 * `update` só redesenha, sem passar de novo por [provideGlance], e o que fosse lido fora ficaria velho.
 */
abstract class FinanWidget(private val kind: WidgetKind) : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        Repo.init(context)
        val prefs = DevicePrefs.get(context)
        provideContent {
            val s by Repo.state.collectAsState()
            val dev by prefs.flow.collectAsState()
            WidgetContent(kind, s, dev)
        }
    }
}

/** Separado do widget para os testes de foto desenharem o mesmo conteúdo. */
@Composable
internal fun WidgetContent(kind: WidgetKind, s: AppState, dev: DeviceSettings, today: LocalDate = LocalDate.now()) {
    val view = remember(s, dev.widgetValues, today) { WidgetView.of(s, today, show = dev.widgetValues && !s.privacy) }
    WidgetBody(kind, view, Look(LocalContext.current, s.theme), LocalSize.current)
}

class BalanceWidget : FinanWidget(WidgetKind.BALANCE)
class BillsWidget : FinanWidget(WidgetKind.BILLS)
class NextWidget : FinanWidget(WidgetKind.NEXT)
class InvoiceWidget : FinanWidget(WidgetKind.INVOICE)
class GoalWidget : FinanWidget(WidgetKind.GOAL)
class LimitsWidget : FinanWidget(WidgetKind.LIMITS)
class AddWidget : FinanWidget(WidgetKind.ADD)

// Os quatro primeiros são o mesmo widget em tamanhos diferentes: o conteúdo segue o espaço que a pessoa der.
// Não renomeie BalanceWidgetReceiver: é o nome guardado pela tela inicial de quem já usa o widget.
class BalanceWidgetReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget: GlanceAppWidget = BalanceWidget() }
class BalanceLineReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget: GlanceAppWidget = BalanceWidget() }
class BalanceMonthReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget: GlanceAppWidget = BalanceWidget() }
class PanelReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget: GlanceAppWidget = BalanceWidget() }
class BillsReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget: GlanceAppWidget = BillsWidget() }
class NextReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget: GlanceAppWidget = NextWidget() }
class InvoiceReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget: GlanceAppWidget = InvoiceWidget() }
class GoalReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget: GlanceAppWidget = GoalWidget() }
class LimitsReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget: GlanceAppWidget = LimitsWidget() }
class AddReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget: GlanceAppWidget = AddWidget() }

object Widgets {
    internal val all: List<Pair<Class<out GlanceAppWidgetReceiver>, () -> FinanWidget>> = listOf(
        BalanceWidgetReceiver::class.java to ::BalanceWidget,
        BalanceLineReceiver::class.java to ::BalanceWidget,
        BalanceMonthReceiver::class.java to ::BalanceWidget,
        PanelReceiver::class.java to ::BalanceWidget,
        BillsReceiver::class.java to ::BillsWidget,
        NextReceiver::class.java to ::NextWidget,
        InvoiceReceiver::class.java to ::InvoiceWidget,
        GoalReceiver::class.java to ::GoalWidget,
        LimitsReceiver::class.java to ::LimitsWidget,
        AddReceiver::class.java to ::AddWidget,
    )

    /** Redesenha todos os widgets que estão na tela inicial. */
    suspend fun refresh(context: Context) {
        val app = context.applicationContext
        val system = AppWidgetManager.getInstance(app) ?: return // aparelho sem suporte a widgets
        val glance = GlanceAppWidgetManager(app)
        var any = false
        for ((receiver, make) in all) {
            val ids = try { system.getAppWidgetIds(ComponentName(app, receiver)) } catch (_: Exception) { continue }
            for (id in ids) {
                any = true
                // um widget com problema não impede os outros de atualizar
                try { make().update(app, glance.getGlanceIdBy(id)) } catch (_: Exception) { }
            }
        }
        if (any) scheduleMidnight(app)
    }

    /** Virou o dia: "Amanhã" vira "Hoje" e, na virada do mês, os totais recomeçam. */
    private fun scheduleMidnight(app: Context) {
        val now = LocalDateTime.now()
        val next = now.toLocalDate().plusDays(1).atTime(0, 1)
        try {
            WorkManager.getInstance(app).enqueueUniqueWork(
                "widgets-$next", ExistingWorkPolicy.KEEP,
                OneTimeWorkRequestBuilder<MidnightWorker>().setInitialDelay(Duration.between(now, next).toMillis(), TimeUnit.MILLISECONDS).build(),
            )
        } catch (_: Exception) { }
    }
}

class MidnightWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        Repo.init(applicationContext)
        Repo.runRecurring()
        Repo.flush()
        Widgets.refresh(applicationContext)
        return Result.success()
    }
}
