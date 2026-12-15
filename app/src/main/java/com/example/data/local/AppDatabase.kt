package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.QuoteDao
import com.example.data.local.entity.FavoriteFolderEntity
import com.example.data.local.entity.QuoteEntity
import com.example.data.local.entity.QuoteFolderCrossRefEntity

@Database(
  entities = [
    QuoteEntity::class,
    FavoriteFolderEntity::class,
    QuoteFolderCrossRefEntity::class,
  ],
  version = 6,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun quoteDao(): QuoteDao

  companion object {
    @Volatile private var INSTANCE: AppDatabase? = null

    val MIGRATION_1_2 =
      object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL("ALTER TABLE quotes ADD COLUMN keywords TEXT NOT NULL DEFAULT ''")
          db.execSQL("ALTER TABLE quotes ADD COLUMN moodTags TEXT NOT NULL DEFAULT ''")
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS favorite_folders (
              id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
              name TEXT NOT NULL,
              createdAtMs INTEGER NOT NULL
            )
            """
              .trimIndent()
          )
          db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS index_favorite_folders_name ON favorite_folders(name)"
          )
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS quote_folder_cross_ref (
              folderId INTEGER NOT NULL,
              quoteId TEXT NOT NULL,
              addedAtMs INTEGER NOT NULL,
              PRIMARY KEY(folderId, quoteId),
              FOREIGN KEY(folderId) REFERENCES favorite_folders(id) ON DELETE CASCADE,
              FOREIGN KEY(quoteId) REFERENCES quotes(id) ON DELETE CASCADE
            )
            """
              .trimIndent()
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS index_quote_folder_cross_ref_quoteId ON quote_folder_cross_ref(quoteId)"
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS index_quote_folder_cross_ref_folderId ON quote_folder_cross_ref(folderId)"
          )
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS quote_change_history (
              id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
              quoteId TEXT NOT NULL,
              changeSummary TEXT NOT NULL,
              changedAt TEXT NOT NULL
            )
            """
              .trimIndent()
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS index_quote_change_history_quoteId ON quote_change_history(quoteId)"
          )
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS submission_history (
              id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
              submissionType TEXT NOT NULL,
              senderName TEXT NOT NULL,
              mainCategory TEXT NOT NULL,
              subCategory TEXT NOT NULL,
              pakpakText TEXT NOT NULL,
              indonesianText TEXT NOT NULL,
              targetQuoteId TEXT NOT NULL,
              trackingId TEXT NOT NULL,
              issueNumber INTEGER NOT NULL,
              statusCode TEXT NOT NULL,
              statusDetail TEXT NOT NULL,
              createdAt TEXT NOT NULL
            )
            """
              .trimIndent()
          )
        }
      }

    val MIGRATION_2_3 =
      object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL("ALTER TABLE quotes ADD COLUMN contributorName TEXT NOT NULL DEFAULT ''")
        }
      }

    val MIGRATION_3_4 =
      object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL("ALTER TABLE submission_history ADD COLUMN meaningNote TEXT NOT NULL DEFAULT ''")
          db.execSQL("ALTER TABLE submission_history ADD COLUMN sourceNote TEXT NOT NULL DEFAULT ''")
        }
      }

    val MIGRATION_4_5 =
      object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL("DROP TABLE IF EXISTS submission_history")
          db.execSQL("DELETE FROM quotes WHERE id LIKE 'local_contrib_%'")
        }
      }

    val MIGRATION_5_6 =
      object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS quotes_new (
              id TEXT NOT NULL,
              mainCategory TEXT NOT NULL,
              subCategory TEXT NOT NULL,
              title TEXT NOT NULL,
              pakpakText TEXT NOT NULL,
              indonesianTranslation TEXT NOT NULL,
              meaningExplanation TEXT NOT NULL,
              keywords TEXT NOT NULL,
              moodTags TEXT NOT NULL,
              verificationStatus TEXT NOT NULL,
              collectedDate TEXT NOT NULL,
              normalizedKey TEXT NOT NULL,
              isFavorite INTEGER NOT NULL,
              PRIMARY KEY(id)
            )
            """
              .trimIndent()
          )
          db.execSQL(
            """
            INSERT INTO quotes_new (
              id, mainCategory, subCategory, title, pakpakText,
              indonesianTranslation, meaningExplanation, keywords, moodTags,
              verificationStatus, collectedDate, normalizedKey, isFavorite
            )
            SELECT
              id, mainCategory, subCategory, title, pakpakText,
              indonesianTranslation, meaningExplanation, keywords, moodTags,
              verificationStatus, collectedDate, normalizedKey, isFavorite
            FROM quotes
            WHERE id NOT LIKE 'local_contrib_%'
            """
              .trimIndent()
          )
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS quote_folder_cross_ref_backup (
              folderId INTEGER NOT NULL,
              quoteId TEXT NOT NULL,
              addedAtMs INTEGER NOT NULL
            )
            """
              .trimIndent()
          )
          db.execSQL(
            """
            INSERT INTO quote_folder_cross_ref_backup (folderId, quoteId, addedAtMs)
            SELECT r.folderId, r.quoteId, r.addedAtMs
            FROM quote_folder_cross_ref r
            INNER JOIN quotes_new q ON r.quoteId = q.id
            """
              .trimIndent()
          )
          db.execSQL("DELETE FROM quote_folder_cross_ref")
          db.execSQL("DROP TABLE quotes")
          db.execSQL("ALTER TABLE quotes_new RENAME TO quotes")
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS index_quotes_mainCategory ON quotes(mainCategory)"
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS index_quotes_subCategory ON quotes(subCategory)"
          )
          db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS index_quotes_normalizedKey ON quotes(normalizedKey)"
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS index_quotes_isFavorite ON quotes(isFavorite)"
          )
          db.execSQL(
            """
            INSERT OR IGNORE INTO quote_folder_cross_ref (folderId, quoteId, addedAtMs)
            SELECT folderId, quoteId, addedAtMs FROM quote_folder_cross_ref_backup
            """
              .trimIndent()
          )
          db.execSQL("DROP TABLE IF EXISTS quote_folder_cross_ref_backup")
          db.execSQL("DROP TABLE IF EXISTS quote_change_history")
        }
      }

    fun getInstance(context: Context): AppDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "quotes_pakpak.db",
              )
              .addMigrations(
                MIGRATION_1_2,
                MIGRATION_2_3,
                MIGRATION_3_4,
                MIGRATION_4_5,
                MIGRATION_5_6,
              )
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}
