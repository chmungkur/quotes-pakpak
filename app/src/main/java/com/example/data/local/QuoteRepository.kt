package com.example.data.local

import com.example.data.local.dao.FolderWithCount
import com.example.data.local.dao.QuoteDao
import com.example.data.local.dao.QuoteSnippet
import com.example.data.local.dao.SubCategoryCount
import com.example.data.local.entity.FavoriteFolderEntity
import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.data.model.MoodType
import com.example.data.model.SubCategory
import com.example.data.preferences.UserPreferencesRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class QuoteRepository(
  private val quoteDao: QuoteDao,
  private val prefsRepository: UserPreferencesRepository? = null,
) {

  private data class IndexedSearchQuote(
    val quote: QuoteEntity,
    val pakpakLower: String,
    val indoLower: String,
    val titleLower: String,
    val keywordsLower: String,
    val mainNameLower: String,
    val subNameLower: String,
    val searchableLower: String,
  )

  @Volatile private var cachedIndexPair: Pair<List<QuoteEntity>, List<IndexedSearchQuote>>? = null

  private fun getOrBuildSearchIndex(list: List<QuoteEntity>): List<IndexedSearchQuote> {
    val currentCache = cachedIndexPair
    if (currentCache != null && currentCache.first === list) {
      return currentCache.second
    }
    val built =
      list.map { quote ->
        val mainNameLower = MainCategory.fromCode(quote.mainCategory).displayName.lowercase()
        val subNameLower = SubCategory.fromCode(quote.subCategory).displayName.lowercase()
        val pakpakLower = quote.pakpakText.lowercase()
        val indoLower = quote.indonesianTranslation.lowercase()
        val titleLower = quote.title.lowercase()
        val keywordsLower = quote.keywords.lowercase()
        val meaningLower = quote.meaningExplanation.lowercase()
        IndexedSearchQuote(
          quote = quote,
          pakpakLower = pakpakLower,
          indoLower = indoLower,
          titleLower = titleLower,
          keywordsLower = keywordsLower,
          mainNameLower = mainNameLower,
          subNameLower = subNameLower,
          searchableLower = "$pakpakLower $indoLower $titleLower $keywordsLower $mainNameLower $subNameLower $meaningLower",
        )
      }
    cachedIndexPair = list to built
    return built
  }

  val allQuotes: Flow<List<QuoteEntity>> = quoteDao.observeAllQuotes()
  val favoriteQuotes: Flow<List<QuoteEntity>> = quoteDao.observeFavorites()
  val totalCount: Flow<Int> = quoteDao.observeTotalCount()
  val quotesPakpakCount: Flow<Int> =
    quoteDao.observeCountByMainCategory(MainCategory.QUOTES_PAKPAK.code)
  val umpamaPakpakCount: Flow<Int> =
    quoteDao.observeCountByMainCategory(MainCategory.UMPAMA_PAKPAK.code)
  val pantunPakpakCount: Flow<Int> =
    quoteDao.observeCountByMainCategory(MainCategory.PANTUN_PAKPAK.code)
  val foldersWithCounts: Flow<List<FolderWithCount>> = quoteDao.observeFoldersWithCounts()

  val subCategoryCounts: Flow<Map<SubCategory, Int>> =
    quoteDao.observeCountsBySubCategory().map { rows: List<SubCategoryCount> ->
      rows.associate { row -> SubCategory.fromCode(row.subCategory) to row.total }
    }

  suspend fun ensureSeeded(): DeduplicationAuditReport =
    withContext(Dispatchers.IO) {
      seedMutex.withLock {
        val (deduped, report) = PakpakCorpusSeed.deduplicatedSeed()
        val fingerprint = PakpakCorpusSeed.corpusFingerprint()
        if (prefsRepository != null) {
          val savedFingerprint = prefsRepository.getSeedFingerprint()
          if (savedFingerprint == fingerprint && quoteDao.getTotalCountOnce() == deduped.size) {
            return@withLock report
          }
        }

        val existing = quoteDao.getAllQuotesOnce()
        if (existing.isEmpty()) {
          quoteDao.insertQuotesIgnore(deduped)
          prefsRepository?.saveSeedFingerprint(fingerprint)
          return@withLock report
        }

        val dedupedIds = deduped.asSequence().map { it.id }.toHashSet()
        val removedSeedIds =
          existing
            .asSequence()
            .filter {
              it.id !in dedupedIds &&
                (it.id.startsWith("pantun_") ||
                  it.id.startsWith("umpama_") ||
                  it.id.startsWith("quote_") ||
                  it.id.startsWith("local_contrib_"))
            }
            .map { it.id }
            .toList()

        val remainingExisting =
          if (removedSeedIds.isEmpty()) existing
          else {
            val removedSet = removedSeedIds.toHashSet()
            existing.filterNot { it.id in removedSet }
          }
        val existingById = remainingExisting.associateBy { it.id }

        // Update metadata/text on bundled entries safely without wiping isFavorite or folder links
        val metadataUpdates = mutableListOf<QuoteEntity>()
        val toInsert = mutableListOf<QuoteEntity>()

        for (candidate in deduped) {
          val current = existingById[candidate.id]
          if (current != null) {
            val needsBundledContentSync =
              current.mainCategory != candidate.mainCategory ||
                current.subCategory != candidate.subCategory ||
                current.title != candidate.title ||
                current.pakpakText != candidate.pakpakText ||
                current.indonesianTranslation != candidate.indonesianTranslation ||
                current.meaningExplanation != candidate.meaningExplanation ||
                current.normalizedKey != candidate.normalizedKey
            if (current.keywords != candidate.keywords ||
              current.moodTags != candidate.moodTags ||
              needsBundledContentSync
            ) {
              metadataUpdates.add(
                current.copy(
                  mainCategory = candidate.mainCategory,
                  subCategory = candidate.subCategory,
                  title = candidate.title,
                  pakpakText = candidate.pakpakText,
                  indonesianTranslation = candidate.indonesianTranslation,
                  meaningExplanation = candidate.meaningExplanation,
                  keywords = candidate.keywords,
                  moodTags = candidate.moodTags,
                  normalizedKey = candidate.normalizedKey,
                )
              )
            }
          } else {
            val dupStatus =
              QuoteDeduplicator.checkCandidate(
                candidate.pakpakText,
                candidate.indonesianTranslation,
                remainingExisting,
              )
            if (dupStatus !is DuplicationStatus.ExactDuplicate &&
              dupStatus !is DuplicationStatus.NearTextDuplicate
            ) {
              toInsert.add(candidate)
            }
          }
        }

        quoteDao.syncBundledSeedChanges(
          removedSeedIds = removedSeedIds,
          toInsert = toInsert,
          metadataUpdates = metadataUpdates,
        )
        prefsRepository?.saveSeedFingerprint(fingerprint)
        report
      }
    }

  fun observeByMainCategory(mainCategory: MainCategory): Flow<List<QuoteEntity>> =
    quoteDao.observeByMainCategory(mainCategory.code)

  fun observeBySubCategory(subCategory: SubCategory): Flow<List<QuoteEntity>> =
    quoteDao.observeBySubCategory(subCategory.code)

  fun observeByMood(mood: MoodType): Flow<List<QuoteEntity>> =
    allQuotes.map { quotes ->
      quotes.filter { quote ->
        val sub = SubCategory.fromCode(quote.subCategory)
        sub in mood.relatedSubCategories || hasMoodTag(quote.moodTags, mood.code)
      }
    }.flowOn(Dispatchers.Default)

  suspend fun getVerifiedCountOnce(): Int = quoteDao.getVerifiedCountOnce()

  suspend fun getVerifiedQuoteAtOffset(offset: Int): QuoteEntity? =
    quoteDao.getVerifiedQuoteAtOffset(offset)

  suspend fun getVerifiedSnippetById(id: String): QuoteSnippet? =
    quoteDao.getVerifiedSnippetById(id)

  suspend fun getVerifiedSnippetAtOffset(offset: Int): QuoteSnippet? =
    quoteDao.getVerifiedSnippetAtOffset(offset)

  fun observeQuoteById(id: String): Flow<QuoteEntity?> = quoteDao.observeQuoteById(id)

  fun observeSimilarQuotes(targetId: String, limit: Int = 4): Flow<List<QuoteEntity>> =
    flow {
      val snapshot = withContext(Dispatchers.IO) { quoteDao.getVerifiedQuotesOnce() }
      val target = snapshot.firstOrNull { it.id == targetId }
      if (target == null) {
        emit(emptyList())
        return@flow
      }
      val similarIds =
        withContext(Dispatchers.Default) {
          val targetTokens =
            QuoteDeduplicator.normalizeText(
                "${target.indonesianTranslation} ${target.keywords} ${target.meaningExplanation}"
              )
              .split(" ")
              .filter { it.length >= 3 }
              .toSet()

          snapshot
            .asSequence()
            .filter { it.id != target.id }
            .map { candidate ->
              var score = 0.0
              if (candidate.mainCategory == target.mainCategory) score += 3.0
              val candTokens =
                QuoteDeduplicator.normalizeText(
                    "${candidate.indonesianTranslation} ${candidate.keywords} ${candidate.meaningExplanation}"
                  )
                  .split(" ")
                  .filter { it.length >= 3 }
                  .toSet()
              val overlap = targetTokens.intersect(candTokens).size
              score += overlap * 0.8
              candidate.id to score
            }
            .sortedByDescending { it.second }
            .take(limit)
            .map { it.first }
            .toList()
        }
      emitAll(
        allQuotes.map { all ->
          val byId = all.associateBy { it.id }
          similarIds.mapNotNull { id -> byId[id] }
        }
      )
    }

  /**
   * Smart search across Pakpak text, Indonesian translation, title, keywords,
   * meaning explanation, and human-readable category / subcategory names.
   */
  fun searchQuotes(query: String, mainFilter: MainCategory? = null): Flow<List<QuoteEntity>> {
    val trimmed = query.trim().lowercase()
    return allQuotes.map { list ->
      if (trimmed.isEmpty()) {
        return@map if (mainFilter == null) list else list.filter { it.mainCategory == mainFilter.code }
      }

      val indexed = getOrBuildSearchIndex(list)
      val queryTokens = trimmed.split(WHITESPACE_REGEX).filter { it.isNotBlank() }
      indexed
        .asSequence()
        .filter { mainFilter == null || it.quote.mainCategory == mainFilter.code }
        .mapNotNull { entry ->
          val matchesAll = queryTokens.all { token -> entry.searchableLower.contains(token) }
          if (!matchesAll) return@mapNotNull null

          var score = 0
          if (entry.pakpakLower.contains(trimmed)) score += 10
          if (entry.titleLower.contains(trimmed)) score += 8
          if (entry.indoLower.contains(trimmed)) score += 6
          if (entry.keywordsLower.contains(trimmed)) score += 5
          if (entry.subNameLower.contains(trimmed) || entry.mainNameLower.contains(trimmed)) score += 4
          entry.quote to score
        }
        .sortedByDescending { it.second }
        .map { it.first }
        .toList()
    }.flowOn(Dispatchers.Default)
  }

  suspend fun toggleFavorite(quote: QuoteEntity) {
    quoteDao.updateFavorite(quote.id, !quote.isFavorite)
  }

  fun observeQuotesInFolder(folderId: Long): Flow<List<QuoteEntity>> =
    quoteDao.observeQuotesInFolder(folderId)

  fun observeFolderIdsForQuote(quoteId: String): Flow<List<Long>> =
    quoteDao.observeFolderIdsForQuote(quoteId)

  suspend fun createFolder(name: String): Result<Long> {
    val clean = name.trim().take(40)
    if (clean.length < 2) return Result.failure(IllegalArgumentException("Nama folder minimal 2 karakter."))
    val id = quoteDao.insertFolder(FavoriteFolderEntity(name = clean))
    return if (id == -1L) {
      Result.failure(IllegalStateException("Folder dengan nama '$clean' sudah ada."))
    } else {
      Result.success(id)
    }
  }

  suspend fun renameFolder(folderId: Long, newName: String): Result<Unit> {
    val clean = newName.trim().take(40)
    if (clean.length < 2) return Result.failure(IllegalArgumentException("Nama folder minimal 2 karakter."))
    return runCatching { quoteDao.renameFolder(folderId, clean) }
      .recoverCatching { throw IllegalStateException("Nama folder '$clean' sudah digunakan.") }
  }

  suspend fun deleteFolder(folderId: Long) {
    quoteDao.deleteFolder(folderId)
  }

  suspend fun setQuoteFolderMembership(folderId: Long, quoteId: String, include: Boolean) {
    quoteDao.setQuoteFolderMembership(folderId = folderId, quoteId = quoteId, include = include)
  }

  companion object {
    private val seedMutex = Mutex()
    private val WHITESPACE_REGEX = Regex("\\s+")
    private val dateKeyFormatter =
      object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
      }

    fun formatTodayDateKey(nowMs: Long = System.currentTimeMillis()): String {
      return requireNotNull(dateKeyFormatter.get()).format(Date(nowMs))
    }

    internal fun hasMoodTag(csvTags: String, targetCode: String): Boolean {
      var start = 0
      val len = csvTags.length
      while (start <= len) {
        val comma = csvTags.indexOf(',', start)
        val end = if (comma == -1) len else comma
        var trimStart = start
        var trimEnd = end
        while (trimStart < trimEnd && csvTags[trimStart].isWhitespace()) trimStart++
        while (trimEnd > trimStart && csvTags[trimEnd - 1].isWhitespace()) trimEnd--
        if (trimEnd - trimStart == targetCode.length &&
          csvTags.regionMatches(trimStart, targetCode, 0, targetCode.length)
        ) {
          return true
        }
        if (comma == -1) break
        start = comma + 1
      }
      return false
    }
  }
}
