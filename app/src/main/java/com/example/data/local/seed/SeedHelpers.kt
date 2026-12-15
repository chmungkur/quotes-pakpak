package com.example.data.local.seed

import com.example.data.local.QuoteDeduplicator
import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.data.model.MoodType
import com.example.data.model.SubCategory
import com.example.data.model.VerificationStatus

internal fun seedEntry(
  id: String,
  main: MainCategory,
  sub: SubCategory,
  title: String,
  pakpakText: String,
  indonesianTranslation: String,
  meaningExplanation: String,
  keywords: String,
  moods: List<MoodType>,
): QuoteEntity {
  return QuoteEntity(
    id = id,
    mainCategory = main.code,
    subCategory = sub.code,
    title = title.trim(),
    pakpakText = pakpakText.trim(),
    indonesianTranslation = indonesianTranslation.trim(),
    meaningExplanation = meaningExplanation.trim(),
    keywords = keywords.trim(),
    moodTags = moods.joinToString(",") { it.code },
    verificationStatus = VerificationStatus.TERVERIFIKASI.code,
    collectedDate = "2026-12-04",
    normalizedKey = QuoteDeduplicator.normalizeText(pakpakText),
    isFavorite = false,
  )
}

internal fun formatPakpakTitleCase(raw: String): String {
  return raw
    .trim()
    .lines()
    .joinToString("\n") { line ->
      val trimmedLine = line.trim().replace(Regex("\\s+"), " ")
      if (trimmedLine.isEmpty()) {
        ""
      } else {
        buildString(trimmedLine.length) {
          var capitalizeNext = true
          for (ch in trimmedLine) {
            when {
              ch.isLetter() -> {
                append(if (capitalizeNext) ch.titlecaseChar() else ch.lowercaseChar())
                capitalizeNext = false
              }
              ch == ' ' || ch == '-' || ch == '/' || ch == '(' || ch == '“' || ch == '"' -> {
                append(ch)
                capitalizeNext = true
              }
              else -> {
                append(ch)
                capitalizeNext = false
              }
            }
          }
        }
      }
    }
}
