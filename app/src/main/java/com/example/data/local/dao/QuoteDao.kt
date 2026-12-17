package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.data.local.entity.FavoriteFolderEntity
import com.example.data.local.entity.QuoteEntity
import com.example.data.local.entity.QuoteFolderCrossRefEntity
import kotlinx.coroutines.flow.Flow

data class SubCategoryCount(
  val subCategory: String,
  val total: Int,
)

data class FolderWithCount(
  val id: Long,
  val name: String,
  val createdAtMs: Long,
  val itemCount: Int,
)

data class QuoteSnippet(
  val id: String,
  val pakpakText: String,
  val indonesianTranslation: String,
  val mainCategory: String,
)

@Dao
interface QuoteDao {

  @Query("SELECT * FROM quotes WHERE verificationStatus = 'TERVERIFIKASI' ORDER BY id ASC")
  fun observeAllQuotes(): Flow<List<QuoteEntity>>

  @Query(
    "SELECT * FROM quotes WHERE mainCategory = :mainCategory AND verificationStatus = 'TERVERIFIKASI' ORDER BY id ASC"
  )
  fun observeByMainCategory(mainCategory: String): Flow<List<QuoteEntity>>

  @Query(
    "SELECT * FROM quotes WHERE subCategory = :subCategory AND verificationStatus = 'TERVERIFIKASI' ORDER BY id ASC"
  )
  fun observeBySubCategory(subCategory: String): Flow<List<QuoteEntity>>

  @Query(
    "SELECT * FROM quotes WHERE isFavorite = 1 AND verificationStatus = 'TERVERIFIKASI' ORDER BY id ASC"
  )
  fun observeFavorites(): Flow<List<QuoteEntity>>

  @Query(
    """
    SELECT * FROM quotes
    WHERE verificationStatus = 'TERVERIFIKASI'
      AND (
        pakpakText LIKE '%' || :query || '%'
        OR indonesianTranslation LIKE '%' || :query || '%'
        OR title LIKE '%' || :query || '%'
        OR keywords LIKE '%' || :query || '%'
        OR mainCategory LIKE '%' || :query || '%'
        OR subCategory LIKE '%' || :query || '%'
        OR meaningExplanation LIKE '%' || :query || '%'
      )
    ORDER BY id ASC
    """
  )
  fun searchQuotes(query: String): Flow<List<QuoteEntity>>

  @Query("SELECT * FROM quotes WHERE id = :id AND verificationStatus = 'TERVERIFIKASI' LIMIT 1")
  fun observeQuoteById(id: String): Flow<QuoteEntity?>

  @Query("SELECT * FROM quotes WHERE id = :id AND verificationStatus = 'TERVERIFIKASI' LIMIT 1")
  suspend fun getQuoteById(id: String): QuoteEntity?

  @Query("SELECT * FROM quotes WHERE verificationStatus = 'TERVERIFIKASI' ORDER BY id ASC")
  suspend fun getVerifiedQuotesOnce(): List<QuoteEntity>

  @Query("SELECT COUNT(*) FROM quotes WHERE verificationStatus = 'TERVERIFIKASI'")
  suspend fun getVerifiedCountOnce(): Int

  @Query(
    "SELECT * FROM quotes WHERE verificationStatus = 'TERVERIFIKASI' ORDER BY id ASC LIMIT 1 OFFSET :offset"
  )
  suspend fun getVerifiedQuoteAtOffset(offset: Int): QuoteEntity?

  @Query(
    "SELECT id, pakpakText, indonesianTranslation, mainCategory FROM quotes WHERE verificationStatus = 'TERVERIFIKASI' ORDER BY id ASC LIMIT 1 OFFSET :offset"
  )
  suspend fun getVerifiedSnippetAtOffset(offset: Int): QuoteSnippet?

  @Query(
    "SELECT id, pakpakText, indonesianTranslation, mainCategory FROM quotes WHERE id = :id AND verificationStatus = 'TERVERIFIKASI' LIMIT 1"
  )
  suspend fun getVerifiedSnippetById(id: String): QuoteSnippet?

  @Query("SELECT * FROM quotes")
  suspend fun getAllQuotesOnce(): List<QuoteEntity>

  @Query(
    "SELECT subCategory, COUNT(*) AS total FROM quotes WHERE verificationStatus = 'TERVERIFIKASI' GROUP BY subCategory"
  )
  fun observeCountsBySubCategory(): Flow<List<SubCategoryCount>>

  @Query("SELECT COUNT(*) FROM quotes WHERE verificationStatus = 'TERVERIFIKASI'")
  fun observeTotalCount(): Flow<Int>

  @Query("SELECT COUNT(*) FROM quotes")
  suspend fun getTotalCountOnce(): Int

  @Query(
    "SELECT COUNT(*) FROM quotes WHERE mainCategory = :mainCategory AND verificationStatus = 'TERVERIFIKASI'"
  )
  fun observeCountByMainCategory(mainCategory: String): Flow<Int>

  @Query("UPDATE quotes SET isFavorite = :isFavorite WHERE id = :id")
  suspend fun updateFavorite(id: String, isFavorite: Boolean)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertQuotesIgnore(quotes: List<QuoteEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertQuote(quote: QuoteEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertQuotes(quotes: List<QuoteEntity>)

  // Favorite Folders
  @Query(
    """
    SELECT f.id, f.name, f.createdAtMs, COUNT(q.id) AS itemCount
    FROM favorite_folders f
    LEFT JOIN quote_folder_cross_ref r ON f.id = r.folderId
    LEFT JOIN quotes q ON r.quoteId = q.id AND q.verificationStatus = 'TERVERIFIKASI'
    GROUP BY f.id
    ORDER BY f.createdAtMs ASC
    """
  )
  fun observeFoldersWithCounts(): Flow<List<FolderWithCount>>

  @Query(
    """
    SELECT q.* FROM quotes q
    INNER JOIN quote_folder_cross_ref r ON q.id = r.quoteId
    WHERE r.folderId = :folderId AND q.verificationStatus = 'TERVERIFIKASI'
    ORDER BY r.addedAtMs DESC
    """
  )
  fun observeQuotesInFolder(folderId: Long): Flow<List<QuoteEntity>>

  @Query("SELECT folderId FROM quote_folder_cross_ref WHERE quoteId = :quoteId")
  fun observeFolderIdsForQuote(quoteId: String): Flow<List<Long>>

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertFolder(folder: FavoriteFolderEntity): Long

  @Query("UPDATE favorite_folders SET name = :newName WHERE id = :folderId")
  suspend fun renameFolder(folderId: Long, newName: String)

  @Query("DELETE FROM favorite_folders WHERE id = :folderId")
  suspend fun deleteFolder(folderId: Long)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun addQuoteToFolder(ref: QuoteFolderCrossRefEntity)

  @Query("DELETE FROM quote_folder_cross_ref WHERE folderId = :folderId AND quoteId = :quoteId")
  suspend fun removeQuoteFromFolder(folderId: Long, quoteId: String)

  @Query("SELECT * FROM quotes WHERE normalizedKey = :normalizedKey LIMIT 1")
  suspend fun getQuoteByNormalizedKey(normalizedKey: String): QuoteEntity?

  @Query("DELETE FROM quotes WHERE id = :id")
  suspend fun deleteQuoteById(id: String)

  @Transaction
  suspend fun syncBundledSeedChanges(
    removedSeedIds: List<String>,
    toInsert: List<QuoteEntity>,
    metadataUpdates: List<QuoteEntity>,
  ) {
    if (removedSeedIds.isNotEmpty()) {
      removedSeedIds.forEach { deleteQuoteById(it) }
    }
    if (toInsert.isNotEmpty()) {
      insertQuotesIgnore(toInsert)
    }
    if (metadataUpdates.isNotEmpty()) {
      upsertQuotes(metadataUpdates)
    }
  }

  @Transaction
  suspend fun setQuoteFolderMembership(folderId: Long, quoteId: String, include: Boolean) {
    if (include) {
      updateFavorite(quoteId, true)
      addQuoteToFolder(QuoteFolderCrossRefEntity(folderId = folderId, quoteId = quoteId))
    } else {
      removeQuoteFromFolder(folderId = folderId, quoteId = quoteId)
    }
  }
}
