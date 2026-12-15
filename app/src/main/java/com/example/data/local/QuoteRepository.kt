package com.example.data.local

import com.example.data.local.dao.FolderWithCount
import com.example.data.local.dao.QuoteDao
import com.example.data.local.dao.SubCategoryCount
import com.example.data.local.entity.FavoriteFolderEntity
import com.example.data.local.entity.QuoteEntity
import com.example.data.local.entity.QuoteFolderCrossRefEntity
import com.example.data.model.MainCategory
import com.example.data.model.MoodType
import com.example.data.model.SubCategory
import com.example.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class QuoteRepository(
  private val quoteDao: QuoteDao,
  private val prefsRepository: UserPreferencesRepository? = null,
) {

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
      val (deduped, report) = PakpakCorpusSeed.deduplicatedSeed()
      val fingerprint = PakpakCorpusSeed.corpusFingerprint()
      if (prefsRepository != null) {
        val savedFingerprint = prefsRepository.getSeedFingerprint()
        if (savedFingerprint == fingerprint && quoteDao.getTotalCountOnce() == deduped.size) {
          return@withContext report
        }
      }

      val existing = quoteDao.getAllQuotesOnce()
      if (existing.isEmpty()) {
        quoteDao.insertQuotesIgnore(deduped)
        prefsRepository?.saveSeedFingerprint(fingerprint)
        return@withContext report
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
      if (removedSeedIds.isNotEmpty()) {
        removedSeedIds.forEach { quoteDao.deleteQuoteById(it) }
      }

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

      if (toInsert.isNotEmpty()) {
        quoteDao.insertQuotesIgnore(toInsert)
      }
      if (metadataUpdates.isNotEmpty()) {
        quoteDao.upsertQuotes(metadataUpdates)
      }
      prefsRepository?.saveSeedFingerprint(fingerprint)
      report
    }

  fun observeByMainCategory(mainCategory: MainCategory): Flow<List<QuoteEntity>> =
    quoteDao.observeByMainCategory(mainCategory.code)

  fun observeBySubCategory(subCategory: SubCategory): Flow<List<QuoteEntity>> =
    quoteDao.observeBySubCategory(subCategory.code)

  fun observeByMood(mood: MoodType): Flow<List<QuoteEntity>> =
    allQuotes.map { quotes ->
      quotes.filter { quote ->
        val tags = quote.moodTags.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val sub = SubCategory.fromCode(quote.subCategory)
        mood.code in tags || sub in mood.relatedSubCategories
      }
    }.flowOn(Dispatchers.Default)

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
      val filteredByMain =
        if (mainFilter == null) list else list.filter { it.mainCategory == mainFilter.code }
      if (trimmed.isEmpty()) return@map filteredByMain

      val queryTokens = trimmed.split(Regex("\\s+")).filter { it.isNotBlank() }
      filteredByMain
        .mapNotNull { quote ->
          val mainName = MainCategory.fromCode(quote.mainCategory).displayName.lowercase()
          val subName = SubCategory.fromCode(quote.subCategory).displayName.lowercase()
          val pakpakLower = quote.pakpakText.lowercase()
          val indoLower = quote.indonesianTranslation.lowercase()
          val titleLower = quote.title.lowercase()
          val keywordsLower = quote.keywords.lowercase()
          val meaningLower = quote.meaningExplanation.lowercase()

          val searchable =
            "$pakpakLower $indoLower $titleLower $keywordsLower $mainName $subName $meaningLower"
          val matchesAll = queryTokens.all { token -> searchable.contains(token) }
          if (!matchesAll) return@mapNotNull null

          var score = 0
          if (pakpakLower.contains(trimmed)) score += 10
          if (titleLower.contains(trimmed)) score += 8
          if (indoLower.contains(trimmed)) score += 6
          if (keywordsLower.contains(trimmed)) score += 5
          if (subName.contains(trimmed) || mainName.contains(trimmed)) score += 4
          quote to score
        }
        .sortedByDescending { it.second }
        .map { it.first }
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
    if (include) {
      quoteDao.updateFavorite(quoteId, true)
      quoteDao.addQuoteToFolder(QuoteFolderCrossRefEntity(folderId = folderId, quoteId = quoteId))
    } else {
      quoteDao.removeQuoteFromFolder(folderId = folderId, quoteId = quoteId)
    }
  }
}
