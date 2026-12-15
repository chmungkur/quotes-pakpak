package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "quotes",
  indices = [
    Index(value = ["mainCategory"]),
    Index(value = ["subCategory"]),
    Index(value = ["normalizedKey"], unique = true),
    Index(value = ["isFavorite"]),
  ],
)
data class QuoteEntity(
  @PrimaryKey val id: String,
  val mainCategory: String,
  val subCategory: String,
  val title: String,
  val pakpakText: String,
  val indonesianTranslation: String,
  val meaningExplanation: String,
  val keywords: String = "",
  val moodTags: String = "",
  val verificationStatus: String,
  val collectedDate: String,
  val normalizedKey: String,
  val isFavorite: Boolean = false,
)

@Entity(
  tableName = "favorite_folders",
  indices = [Index(value = ["name"], unique = true)],
)
data class FavoriteFolderEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val name: String,
  val createdAtMs: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "quote_folder_cross_ref",
  primaryKeys = ["folderId", "quoteId"],
  foreignKeys = [
    ForeignKey(
      entity = FavoriteFolderEntity::class,
      parentColumns = ["id"],
      childColumns = ["folderId"],
      onDelete = ForeignKey.CASCADE,
    ),
    ForeignKey(
      entity = QuoteEntity::class,
      parentColumns = ["id"],
      childColumns = ["quoteId"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
  indices = [Index(value = ["quoteId"]), Index(value = ["folderId"])],
)
data class QuoteFolderCrossRefEntity(
  val folderId: Long,
  val quoteId: String,
  val addedAtMs: Long = System.currentTimeMillis(),
)
