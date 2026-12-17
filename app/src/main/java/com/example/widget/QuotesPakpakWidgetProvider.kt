package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.RemoteViews
import com.example.BuildConfig
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.local.QuoteRepository
import com.example.data.preferences.UserPreferencesRepository
import com.example.notifications.QuotesNotificationHelper
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class QuotesPakpakWidgetProvider : AppWidgetProvider() {

  override fun onUpdate(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
  ) {
    val appContext = context.applicationContext
    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        withTimeoutOrNull(8_000L) {
          updateWidgets(appContext, appWidgetManager, appWidgetIds, pickRandom = false)
        }
      } catch (e: Exception) {
        if (BuildConfig.DEBUG) {
          Log.w("QuotesWidget", "Widget onUpdate skipped: ${e.message}", e)
        }
      } finally {
        pendingResult.finish()
      }
    }
  }

  override fun onReceive(context: Context, intent: Intent) {
    super.onReceive(context, intent)
    if (intent.action == ACTION_NEXT_QUOTE) {
      val appContext = context.applicationContext
      val pendingResult = goAsync()
      CoroutineScope(Dispatchers.IO).launch {
        try {
          withTimeoutOrNull(8_000L) {
            val manager = AppWidgetManager.getInstance(appContext)
            val ids = manager.getAppWidgetIds(ComponentName(appContext, QuotesPakpakWidgetProvider::class.java))
            if (ids.isNotEmpty()) {
              updateWidgets(appContext, manager, ids, pickRandom = true)
            }
          }
        } catch (e: Exception) {
          if (BuildConfig.DEBUG) {
            Log.w("QuotesWidget", "Widget action skipped: ${e.message}", e)
          }
        } finally {
          pendingResult.finish()
        }
      }
    }
  }

  companion object {
    const val ACTION_NEXT_QUOTE = "com.gplonly.quotespakpak.ACTION_WIDGET_NEXT_QUOTE"

    private suspend fun updateWidgets(
      context: Context,
      manager: AppWidgetManager,
      appWidgetIds: IntArray,
      pickRandom: Boolean,
    ) {
      val db = AppDatabase.getInstance(context)
      val dao = db.quoteDao()
      val repo = QuoteRepository(dao, UserPreferencesRepository(context))
      repo.ensureSeeded()
      val totalVerified = dao.getVerifiedCountOnce()
      if (totalVerified <= 0) return

      val offset =
        if (pickRandom) {
          Random.nextInt(totalVerified)
        } else {
          val today = QuoteRepository.formatTodayDateKey()
          val daySeed =
            today.hashCode().let { if (it == Int.MIN_VALUE) 0 else kotlin.math.abs(it) }
          daySeed % totalVerified
        }
      val selected = dao.getVerifiedSnippetAtOffset(offset) ?: return

      for (appWidgetId in appWidgetIds) {
        val views = RemoteViews(context.packageName, R.layout.widget_quotes_pakpak)
        views.setTextViewText(R.id.widget_pakpak_text, "“${selected.pakpakText}”")
        if (selected.indonesianTranslation.isNotBlank()) {
          views.setViewVisibility(R.id.widget_indo_text, android.view.View.VISIBLE)
          views.setTextViewText(R.id.widget_indo_text, selected.indonesianTranslation)
        } else {
          views.setViewVisibility(R.id.widget_indo_text, android.view.View.GONE)
        }

        val openAppIntent =
          Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(QuotesNotificationHelper.EXTRA_QUOTE_ID, selected.id)
          }
        val openPending =
          PendingIntent.getActivity(
            context,
            appWidgetId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
          )
        views.setOnClickPendingIntent(R.id.widget_root, openPending)

        val nextIntent =
          Intent(context, QuotesPakpakWidgetProvider::class.java).apply {
            action = ACTION_NEXT_QUOTE
          }
        val nextPending =
          PendingIntent.getBroadcast(
            context,
            appWidgetId + 1000,
            nextIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
          )
        views.setOnClickPendingIntent(R.id.widget_next_btn, nextPending)

        manager.updateAppWidget(appWidgetId, views)
      }
    }
  }
}
