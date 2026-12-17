package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.DeduplicationAuditReport
import com.example.data.local.QuoteRepository
import com.example.data.local.dao.FolderWithCount
import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.data.model.MoodType
import com.example.data.model.SubCategory
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.notifications.QuotesNotificationHelper
import com.example.ui.theme.ThemeMode
import java.util.Locale
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainQuotesViewModel(
  private val appContext: Context,
  private val quoteRepository: QuoteRepository,
  private val prefsRepository: UserPreferencesRepository,
) : ViewModel() {

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedSearchMainFilter = MutableStateFlow<MainCategory?>(null)
  val selectedSearchMainFilter: StateFlow<MainCategory?> = _selectedSearchMainFilter.asStateFlow()

  private val _randomQuote = MutableStateFlow<QuoteEntity?>(null)
  val randomQuote: StateFlow<QuoteEntity?> = _randomQuote.asStateFlow()

  private val _dedupReport = MutableStateFlow<DeduplicationAuditReport?>(null)
  val dedupReport: StateFlow<DeduplicationAuditReport?> = _dedupReport.asStateFlow()

  private val _uiFeedbackMessage = MutableStateFlow<String?>(null)
  val uiFeedbackMessage: StateFlow<String?> = _uiFeedbackMessage.asStateFlow()

  private val _isStartupReady = MutableStateFlow(false)
  val isStartupReady: StateFlow<Boolean> = _isStartupReady.asStateFlow()

  val preferences: StateFlow<AppPreferences> =
    prefsRepository.preferencesFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000L),
      initialValue = AppPreferences(),
    )

  val allQuotes: StateFlow<List<QuoteEntity>> =
    quoteRepository.allQuotes.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000L),
      initialValue = emptyList(),
    )

  val favoriteQuotes: StateFlow<List<QuoteEntity>> =
    quoteRepository.favoriteQuotes.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000L),
      initialValue = emptyList(),
    )

  val foldersWithCounts: StateFlow<List<FolderWithCount>> =
    quoteRepository.foldersWithCounts.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000L),
      initialValue = emptyList(),
    )

  val quotesPakpakList: StateFlow<List<QuoteEntity>> =
    quoteRepository
      .observeByMainCategory(MainCategory.QUOTES_PAKPAK)
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList(),
      )

  val umpamaPakpakList: StateFlow<List<QuoteEntity>> =
    quoteRepository
      .observeByMainCategory(MainCategory.UMPAMA_PAKPAK)
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList(),
      )

  val pantunPakpakList: StateFlow<List<QuoteEntity>> =
    quoteRepository
      .observeByMainCategory(MainCategory.PANTUN_PAKPAK)
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList(),
      )

  val quotesPakpakCount: StateFlow<Int> =
    quoteRepository.quotesPakpakCount.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000L),
      initialValue = 0,
    )

  val umpamaPakpakCount: StateFlow<Int> =
    quoteRepository.umpamaPakpakCount.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000L),
      initialValue = 0,
    )

  val pantunPakpakCount: StateFlow<Int> =
    quoteRepository.pantunPakpakCount.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000L),
      initialValue = 0,
    )

  val dailyQuote: StateFlow<QuoteEntity?> =
    combine(allQuotes, preferences) { quotes, prefs ->
        if (quotes.isEmpty()) return@combine null
        val today = QuoteRepository.formatTodayDateKey()
        if (prefs.dailyQuoteDate == today && prefs.dailyQuoteId.isNotBlank()) {
          quotes.firstOrNull { it.id == prefs.dailyQuoteId } ?: quotes.first()
        } else {
          val daySeed = today.hashCode().let { if (it == Int.MIN_VALUE) 0 else kotlin.math.abs(it) }
          quotes[daySeed % quotes.size]
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = null,
      )

  @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
  val searchResults: StateFlow<List<QuoteEntity>> =
    combine(
        _searchQuery.debounce { query -> if (query.isBlank()) 0L else 180L },
        _selectedSearchMainFilter,
      ) { q, filter -> q to filter }
      .flatMapLatest { (q, filter) -> quoteRepository.searchQuotes(q, filter) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList(),
      )

  init {
    viewModelScope.launch(Dispatchers.IO) {
      try {
        val report = quoteRepository.ensureSeeded()
        _dedupReport.value = report

        val totalVerified = quoteRepository.getVerifiedCountOnce()
        val prefs = prefsRepository.preferencesFlow.first()
        if (totalVerified > 0) {
          val today = QuoteRepository.formatTodayDateKey()
          val needsDailyRefresh =
            prefs.dailyQuoteDate != today ||
              prefs.dailyQuoteId.isBlank() ||
              quoteRepository.getVerifiedSnippetById(prefs.dailyQuoteId) == null
          if (needsDailyRefresh) {
            val daySeed = today.hashCode().let { if (it == Int.MIN_VALUE) 0 else kotlin.math.abs(it) }
            val chosen = quoteRepository.getVerifiedSnippetAtOffset(daySeed % totalVerified)
            if (chosen != null) {
              prefsRepository.saveDailyQuote(today, chosen.id)
            }
          }
          if (_randomQuote.value == null) {
            _randomQuote.value = quoteRepository.getVerifiedQuoteAtOffset(Random.nextInt(totalVerified))
          }
        }

        if (prefs.dailyNotificationEnabled) {
          QuotesNotificationHelper.scheduleDailyNotification(
            appContext,
            prefs.dailyNotificationHour,
            prefs.dailyNotificationMinute,
          )
        }
      } finally {
        _isStartupReady.value = true
      }
    }
  }

  fun clearFeedbackMessage() {
    _uiFeedbackMessage.value = null
  }

  fun observeByMainCategory(mainCategory: MainCategory): Flow<List<QuoteEntity>> =
    quoteRepository.observeByMainCategory(mainCategory)

  fun observeByMood(mood: MoodType): Flow<List<QuoteEntity>> = quoteRepository.observeByMood(mood)

  fun observeQuoteById(id: String): Flow<QuoteEntity?> = quoteRepository.observeQuoteById(id)

  fun observeSimilarQuotes(quoteId: String): Flow<List<QuoteEntity>> =
    quoteRepository.observeSimilarQuotes(quoteId)

  fun observeQuotesInFolder(folderId: Long): Flow<List<QuoteEntity>> =
    quoteRepository.observeQuotesInFolder(folderId)

  fun observeFolderIdsForQuote(quoteId: String): Flow<List<Long>> =
    quoteRepository.observeFolderIdsForQuote(quoteId)

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun setSearchMainFilter(mainCategory: MainCategory?) {
    _selectedSearchMainFilter.value = mainCategory
  }

  fun toggleFavorite(quote: QuoteEntity) {
    viewModelScope.launch { quoteRepository.toggleFavorite(quote) }
  }

  fun createFavoriteFolder(name: String) {
    viewModelScope.launch {
      quoteRepository
        .createFolder(name)
        .onSuccess { _uiFeedbackMessage.value = "Folder '$name' berhasil dibuat." }
        .onFailure { _uiFeedbackMessage.value = it.message ?: "Gagal membuat folder." }
    }
  }

  fun renameFavoriteFolder(folderId: Long, newName: String) {
    viewModelScope.launch {
      quoteRepository
        .renameFolder(folderId, newName)
        .onSuccess { _uiFeedbackMessage.value = "Nama folder diperbarui." }
        .onFailure { _uiFeedbackMessage.value = it.message ?: "Gagal mengubah nama folder." }
    }
  }

  fun deleteFavoriteFolder(folderId: Long) {
    viewModelScope.launch {
      quoteRepository.deleteFolder(folderId)
      _uiFeedbackMessage.value = "Folder dihapus (quotes favorit tetap tersimpan)."
    }
  }

  fun setQuoteFolderMembership(folderId: Long, quoteId: String, include: Boolean) {
    viewModelScope.launch {
      quoteRepository.setQuoteFolderMembership(folderId, quoteId, include)
    }
  }

  fun pickNextRandomQuote(filterMain: MainCategory? = null, filterMood: MoodType? = null) {
    val all = allQuotes.value
    if (all.isEmpty()) return
    val pool =
      all.let { list ->
        var filtered = if (filterMain == null) list else list.filter { it.mainCategory == filterMain.code }
        if (filterMood != null) {
          filtered =
            filtered.filter { q ->
              val sub = SubCategory.fromCode(q.subCategory)
              sub in moodSubCategories(filterMood) ||
                QuoteRepository.hasMoodTag(q.moodTags, filterMood.code)
            }
        }
        filtered
      }
    if (pool.isEmpty()) {
      _randomQuote.value = null
      return
    }
    val currentId = _randomQuote.value?.id
    val candidates = pool.filter { it.id != currentId }.ifEmpty { pool }
    _randomQuote.value = candidates.random()
  }

  fun setDailyNotificationEnabled(enabled: Boolean) {
    viewModelScope.launch {
      prefsRepository.setDailyNotificationEnabled(enabled)
      val prefs = prefsRepository.preferencesFlow.first()
      if (enabled) {
        QuotesNotificationHelper.scheduleDailyNotification(
          appContext,
          prefs.dailyNotificationHour,
          prefs.dailyNotificationMinute,
        )
        _uiFeedbackMessage.value =
          String.format(
            Locale.US,
            "Notifikasi harian dijadwalkan pukul %02d:%02d",
            prefs.dailyNotificationHour,
            prefs.dailyNotificationMinute,
          )
      } else {
        QuotesNotificationHelper.cancelDailyNotification(appContext)
        _uiFeedbackMessage.value = "Notifikasi kutipan harian dimatikan."
      }
    }
  }

  fun setDailyNotificationTime(hour: Int, minute: Int) {
    viewModelScope.launch {
      prefsRepository.setDailyNotificationTime(hour, minute)
      val prefs = prefsRepository.preferencesFlow.first()
      if (prefs.dailyNotificationEnabled) {
        QuotesNotificationHelper.scheduleDailyNotification(appContext, hour, minute)
      }
      _uiFeedbackMessage.value =
        String.format(Locale.US, "Waktu notifikasi diatur ke %02d:%02d", hour, minute)
    }
  }

  fun setPosterShowTopLogo(show: Boolean) {
    viewModelScope.launch { prefsRepository.setPosterShowTopLogo(show) }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { prefsRepository.setThemeMode(mode) }
  }

  private fun moodSubCategories(mood: MoodType): Set<SubCategory> = mood.relatedSubCategories
}
