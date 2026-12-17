package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.entity.QuoteEntity
import java.util.Calendar

object QuotesNotificationHelper {
  const val CHANNEL_DAILY_QUOTE = "daily_quote_channel"
  const val EXTRA_QUOTE_ID = "extra_quote_id"
  private const val DAILY_REQUEST_CODE = 4101
  private const val DAILY_NOTIF_ID = 5101

  fun ensureChannels(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
      val dailyChannel =
        NotificationChannel(
          CHANNEL_DAILY_QUOTE,
          "Kutipan Harian Pakpak",
          NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
          description = "Pengingat harian Quotes, Umpama & Pantun Pakpak pilihan."
        }
      manager.createNotificationChannel(dailyChannel)
    }
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  fun scheduleDailyNotification(context: Context, hour: Int, minute: Int) {
    ensureChannels(context)
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val intent = Intent(context, DailyQuoteNotificationReceiver::class.java)
    val pendingIntent =
      PendingIntent.getBroadcast(
        context,
        DAILY_REQUEST_CODE,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val cal =
      Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
        set(Calendar.MINUTE, minute.coerceIn(0, 59))
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (timeInMillis <= System.currentTimeMillis()) {
          add(Calendar.DAY_OF_YEAR, 1)
        }
      }

    // Battery-friendly inexact repeating alarm (requires zero exact-alarm restricted permissions)
    alarmManager.setInexactRepeating(
      AlarmManager.RTC_WAKEUP,
      cal.timeInMillis,
      AlarmManager.INTERVAL_DAY,
      pendingIntent,
    )
  }

  fun cancelDailyNotification(context: Context) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val intent = Intent(context, DailyQuoteNotificationReceiver::class.java)
    val pendingIntent =
      PendingIntent.getBroadcast(
        context,
        DAILY_REQUEST_CODE,
        intent,
        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
      )
    if (pendingIntent != null) {
      alarmManager.cancel(pendingIntent)
      pendingIntent.cancel()
    }
  }

  fun showDailyQuoteNotification(context: Context, quote: QuoteEntity) {
    showDailyQuoteNotification(
      context = context,
      quoteId = quote.id,
      pakpakText = quote.pakpakText,
      indonesianTranslation = quote.indonesianTranslation,
    )
  }

  fun showDailyQuoteNotification(
    context: Context,
    quoteId: String,
    pakpakText: String,
    indonesianTranslation: String,
  ) {
    if (!hasNotificationPermission(context)) return
    ensureChannels(context)
    val tapIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        putExtra(EXTRA_QUOTE_ID, quoteId)
      }
    val pendingIntent =
      PendingIntent.getActivity(
        context,
        DAILY_NOTIF_ID,
        tapIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val notification =
      NotificationCompat.Builder(context, CHANNEL_DAILY_QUOTE)
        .setSmallIcon(R.drawable.ic_notif_pakpak)
        .setContentTitle("Kutipan Hari Ini • QUOTES PAKPAK")
        .setContentText("“$pakpakText”")
        .setStyle(
          NotificationCompat.BigTextStyle().bigText(
            if (indonesianTranslation.isNotBlank()) {
              "“$pakpakText”\n\n$indonesianTranslation"
            } else {
              "“$pakpakText”"
            }
          )
        )
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .build()

    try {
      NotificationManagerCompat.from(context).notify(DAILY_NOTIF_ID, notification)
    } catch (_: SecurityException) {
      // Permission revoked mid-flight
    }
  }
}
