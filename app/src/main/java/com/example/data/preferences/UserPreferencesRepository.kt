package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "quotes_pakpak_prefs")

data class AppPreferences(
  val dailyNotificationEnabled: Boolean = false,
  val dailyNotificationHour: Int = 7,
  val dailyNotificationMinute: Int = 0,
  val randomTapCount: Int = 0,
  val dailyQuoteDate: String = "",
  val dailyQuoteId: String = "",
  val posterShowTopLogo: Boolean = true,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
)

class UserPreferencesRepository(private val context: Context) {

  private object Keys {
    val DAILY_NOTIF_ENABLED = booleanPreferencesKey("daily_notif_enabled")
    val DAILY_NOTIF_HOUR = intPreferencesKey("daily_notif_hour")
    val DAILY_NOTIF_MINUTE = intPreferencesKey("daily_notif_minute")
    val RANDOM_TAP_COUNT = intPreferencesKey("random_tap_count")
    val DAILY_QUOTE_DATE = stringPreferencesKey("daily_quote_date")
    val DAILY_QUOTE_ID = stringPreferencesKey("daily_quote_id")
    val POSTER_SHOW_TOP_LOGO = booleanPreferencesKey("poster_show_top_logo")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val SEED_FINGERPRINT = stringPreferencesKey("corpus_seed_fingerprint")
  }

  val preferencesFlow: Flow<AppPreferences> =
    context.dataStore.data.map { prefs ->
      val savedTheme = prefs[Keys.THEME_MODE]
      val parsedTheme =
        ThemeMode.entries.firstOrNull { it.name == savedTheme } ?: ThemeMode.SYSTEM
      AppPreferences(
        dailyNotificationEnabled = prefs[Keys.DAILY_NOTIF_ENABLED] ?: false,
        dailyNotificationHour = (prefs[Keys.DAILY_NOTIF_HOUR] ?: 7).coerceIn(0, 23),
        dailyNotificationMinute = (prefs[Keys.DAILY_NOTIF_MINUTE] ?: 0).coerceIn(0, 59),
        randomTapCount = prefs[Keys.RANDOM_TAP_COUNT] ?: 0,
        dailyQuoteDate = prefs[Keys.DAILY_QUOTE_DATE] ?: "",
        dailyQuoteId = prefs[Keys.DAILY_QUOTE_ID] ?: "",
        posterShowTopLogo = prefs[Keys.POSTER_SHOW_TOP_LOGO] ?: true,
        themeMode = parsedTheme,
      )
    }

  suspend fun setDailyNotificationEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.DAILY_NOTIF_ENABLED] = enabled }
  }

  suspend fun setDailyNotificationTime(hour: Int, minute: Int) {
    context.dataStore.edit {
      it[Keys.DAILY_NOTIF_HOUR] = hour.coerceIn(0, 23)
      it[Keys.DAILY_NOTIF_MINUTE] = minute.coerceIn(0, 59)
    }
  }

  suspend fun incrementRandomTapCount(): Int {
    var updated = 0
    context.dataStore.edit { prefs ->
      updated = (prefs[Keys.RANDOM_TAP_COUNT] ?: 0) + 1
      prefs[Keys.RANDOM_TAP_COUNT] = updated
    }
    return updated
  }

  suspend fun saveDailyQuote(date: String, quoteId: String) {
    context.dataStore.edit {
      it[Keys.DAILY_QUOTE_DATE] = date
      it[Keys.DAILY_QUOTE_ID] = quoteId
    }
  }

  suspend fun setPosterShowTopLogo(show: Boolean) {
    context.dataStore.edit { it[Keys.POSTER_SHOW_TOP_LOGO] = show }
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun getSeedFingerprint(): String {
    return context.dataStore.data.first()[Keys.SEED_FINGERPRINT] ?: ""
  }

  suspend fun saveSeedFingerprint(fingerprint: String) {
    context.dataStore.edit { it[Keys.SEED_FINGERPRINT] = fingerprint }
  }
}
