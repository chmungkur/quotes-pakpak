package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.example.data.local.AppDatabase
import com.example.data.local.QuoteRepository
import com.example.data.preferences.UserPreferencesRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class DailyQuoteNotificationReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent?) {
    val appContext = context.applicationContext
    val action = intent?.action
    val isBootOrUpdateReschedule =
      action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED
    val pendingResult: PendingResult? = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        withTimeoutOrNull(8_000L) {
          val prefsRepo = UserPreferencesRepository(appContext)
          val prefs = prefsRepo.preferencesFlow.first()
          if (!prefs.dailyNotificationEnabled) return@withTimeoutOrNull

          if (isBootOrUpdateReschedule) {
            QuotesNotificationHelper.scheduleDailyNotification(
              appContext,
              prefs.dailyNotificationHour,
              prefs.dailyNotificationMinute,
            )
            return@withTimeoutOrNull
          }

          val db = AppDatabase.getInstance(appContext)
          val repo = QuoteRepository(db.quoteDao(), prefsRepo)
          repo.ensureSeeded()
          val quotes = db.quoteDao().getVerifiedQuotesOnce()
          if (quotes.isEmpty()) return@withTimeoutOrNull

          val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
          val daily =
            if (prefs.dailyQuoteDate == today && prefs.dailyQuoteId.isNotBlank()) {
              quotes.firstOrNull { it.id == prefs.dailyQuoteId } ?: quotes.first()
            } else {
              val daySeed =
                today.hashCode().let { if (it == Int.MIN_VALUE) 0 else kotlin.math.abs(it) }
              quotes[daySeed % quotes.size]
            }
          QuotesNotificationHelper.showDailyQuoteNotification(appContext, daily)
        }
      } catch (e: Exception) {
        if (BuildConfig.DEBUG) {
          Log.w("DailyQuoteReceiver", "Daily notification skipped: ${e.message}", e)
        }
      } finally {
        pendingResult?.finish()
      }
    }
  }
}
