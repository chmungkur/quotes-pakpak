package com.example.data.local

import com.example.data.local.entity.QuoteEntity
import kotlin.math.max

sealed interface DuplicationStatus {
  data object Unique : DuplicationStatus

  data class ExactDuplicate(val matchedQuoteId: String, val reason: String) : DuplicationStatus

  data class NearTextDuplicate(
    val matchedQuoteId: String,
    val similarity: Double,
    val reason: String,
  ) : DuplicationStatus

  data class SimilarMeaningWarning(
    val matchedQuoteId: String,
    val similarity: Double,
    val reason: String,
  ) : DuplicationStatus
}

data class DeduplicationAuditReport(
  val totalInput: Int,
  val acceptedCount: Int,
  val rejectedExactCount: Int,
  val rejectedNearTextCount: Int,
  val meaningWarnings: List<DuplicationStatus.SimilarMeaningWarning>,
)

/**
 * Automatic multi-layer deduplication engine:
 * 1. Exact text match
 * 2. Case-insensitive match
 * 3. Whitespace & punctuation normalized match
 * 4. Sentence similarity check (detects 1-2 word variations via token Jaccard & Levenshtein ratio)
 * 5. Meaning similarity check (flags semantic duplicates for manual review)
 */
object QuoteDeduplicator {

  private const val NEAR_TEXT_THRESHOLD = 0.72
  private const val MEANING_SIMILARITY_THRESHOLD = 0.80

  fun normalizeText(raw: String): String {
    return raw
      .lowercase()
      .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
      .replace(Regex("\\s+"), " ")
      .trim()
  }

  private fun tokenizeWords(normalized: String): HashSet<String> {
    if (normalized.isEmpty()) return HashSet(0)
    val result = HashSet<String>()
    var start = -1
    for (i in normalized.indices) {
      if (normalized[i] == ' ') {
        if (start >= 0) {
          result.add(normalized.substring(start, i))
          start = -1
        }
      } else if (start < 0) {
        start = i
      }
    }
    if (start >= 0) {
      result.add(normalized.substring(start))
    }
    return result
  }

  private fun jaccardSets(a: Set<String>, b: Set<String>): Double {
    if (a.isEmpty() || b.isEmpty()) return 0.0
    val (smaller, larger) = if (a.size <= b.size) a to b else b to a
    var intersection = 0
    for (token in smaller) {
      if (token in larger) intersection++
    }
    if (intersection == 0) return 0.0
    val union = a.size + b.size - intersection
    return intersection.toDouble() / union.toDouble()
  }

  fun checkCandidate(
    pakpakText: String,
    indonesianMeaning: String,
    existingQuotes: List<QuoteEntity>,
  ): DuplicationStatus {
    val trimmedRaw = pakpakText.trim()
    val normalizedCandidate = normalizeText(pakpakText)
    val normalizedMeaning = normalizeText(indonesianMeaning)

    val existingNorms = ArrayList<String>(existingQuotes.size)
    for (existing in existingQuotes) {
      val existingTrimmed = existing.pakpakText.trim()
      // 1. Exact text
      if (existingTrimmed == trimmedRaw) {
        return DuplicationStatus.ExactDuplicate(
          existing.id,
          "Teks Pakpak sama persis dengan entri ${existing.id}",
        )
      }
      // 2. Case-insensitive match
      if (existingTrimmed.equals(trimmedRaw, ignoreCase = true)) {
        return DuplicationStatus.ExactDuplicate(
          existing.id,
          "Teks Pakpak sama (hanya berbeda huruf besar/kecil) dengan ${existing.id}",
        )
      }
      // 3. Whitespace & punctuation normalized match
      val existingNorm = existing.normalizedKey.ifBlank { normalizeText(existing.pakpakText) }
      if (existingNorm == normalizedCandidate && normalizedCandidate.isNotEmpty()) {
        return DuplicationStatus.ExactDuplicate(
          existing.id,
          "Teks Pakpak sama setelah normalisasi spasi & tanda baca dengan ${existing.id}",
        )
      }
      existingNorms.add(existingNorm)
    }

    // 4. Sentence similarity check (catches minor 1-2 word substitutions)
    val candTokens = tokenizeWords(normalizedCandidate)
    for (i in existingQuotes.indices) {
      val existing = existingQuotes[i]
      val existingNorm = existingNorms[i]
      val lenMax = max(normalizedCandidate.length, existingNorm.length)
      val levUpperBound =
        if (lenMax == 0) 1.0
        else 1.0 - (kotlin.math.abs(normalizedCandidate.length - existingNorm.length).toDouble() / lenMax)
      // Since jaccard <= 1.0, skip tokenization completely if upper bound cannot reach threshold
      if ((0.55 + (levUpperBound * 0.45)) < NEAR_TEXT_THRESHOLD) continue

      val existingTokens = tokenizeWords(existingNorm)
      val jaccard = jaccardSets(candTokens, existingTokens)
      if ((jaccard * 0.55) + (levUpperBound * 0.45) >= NEAR_TEXT_THRESHOLD) {
        val lev = levenshteinSimilarity(normalizedCandidate, existingNorm)
        val textSim = (jaccard * 0.55) + (lev * 0.45)
        if (textSim >= NEAR_TEXT_THRESHOLD) {
          return DuplicationStatus.NearTextDuplicate(
            existing.id,
            textSim,
            "Kemiripan kalimat Pakpak ${(textSim * 100).toInt()}% dengan ${existing.id}",
          )
        }
      }
    }

    // 5. Meaning similarity check for manual review warning
    if (normalizedMeaning.isNotBlank()) {
      val candMeaningTokens = tokenizeWords(normalizedMeaning)
      for (existing in existingQuotes) {
        val existingMeaningNorm = normalizeText(existing.indonesianTranslation)
        val meaningSim = jaccardSets(candMeaningTokens, tokenizeWords(existingMeaningNorm))
        if (meaningSim >= MEANING_SIMILARITY_THRESHOLD) {
          return DuplicationStatus.SimilarMeaningWarning(
            existing.id,
            meaningSim,
            "Kemiripan makna terjemahan ${(meaningSim * 100).toInt()}% dengan ${existing.id} (perlu pemeriksaan manual)",
          )
        }
      }
    }

    return DuplicationStatus.Unique
  }

  private class IndexedAccepted(
    val id: String,
    val normalizedText: String,
    val textTokens: Set<String>,
    val meaningTokens: Set<String>,
  )

  fun deduplicateBatch(candidates: List<QuoteEntity>): Pair<List<QuoteEntity>, DeduplicationAuditReport> {
    val accepted = ArrayList<QuoteEntity>(candidates.size)
    val acceptedMeta = ArrayList<IndexedAccepted>(candidates.size)
    val seenRaw = HashSet<String>(candidates.size)
    val seenLower = HashSet<String>(candidates.size)
    val seenNorm = HashSet<String>(candidates.size)
    var rejectedExact = 0
    var rejectedNear = 0
    val warnings = mutableListOf<DuplicationStatus.SimilarMeaningWarning>()

    for (candidate in candidates) {
      val trimmedRaw = candidate.pakpakText.trim()
      val lowerRaw = trimmedRaw.lowercase()
      val normalizedCandidate = candidate.normalizedKey.ifBlank { normalizeText(trimmedRaw) }

      if (
        trimmedRaw in seenRaw ||
          lowerRaw in seenLower ||
          (normalizedCandidate.isNotEmpty() && normalizedCandidate in seenNorm)
      ) {
        rejectedExact++
        continue
      }

      val candTokens = tokenizeWords(normalizedCandidate)
      var isNearDup = false
      for (meta in acceptedMeta) {
        val lenMax = max(normalizedCandidate.length, meta.normalizedText.length)
        val levUpperBound =
          if (lenMax == 0) 1.0
          else 1.0 - (kotlin.math.abs(normalizedCandidate.length - meta.normalizedText.length).toDouble() / lenMax)
        if ((0.55 + (levUpperBound * 0.45)) < NEAR_TEXT_THRESHOLD) continue

        val jaccard = jaccardSets(candTokens, meta.textTokens)
        if ((jaccard * 0.55) + (levUpperBound * 0.45) >= NEAR_TEXT_THRESHOLD) {
          val lev = levenshteinSimilarity(normalizedCandidate, meta.normalizedText)
          val textSim = (jaccard * 0.55) + (lev * 0.45)
          if (textSim >= NEAR_TEXT_THRESHOLD) {
            isNearDup = true
            break
          }
        }
      }

      if (isNearDup) {
        rejectedNear++
        continue
      }

      val normalizedMeaning = normalizeText(candidate.indonesianTranslation)
      val meaningTokens = tokenizeWords(normalizedMeaning)
      if (meaningTokens.isNotEmpty()) {
        for (meta in acceptedMeta) {
          if (meta.meaningTokens.isEmpty()) continue
          val meaningSim = jaccardSets(meaningTokens, meta.meaningTokens)
          if (meaningSim >= MEANING_SIMILARITY_THRESHOLD) {
            warnings.add(
              DuplicationStatus.SimilarMeaningWarning(
                meta.id,
                meaningSim,
                "Kemiripan makna terjemahan ${(meaningSim * 100).toInt()}% dengan ${meta.id} (perlu pemeriksaan manual)",
              )
            )
            break
          }
        }
      }

      seenRaw.add(trimmedRaw)
      seenLower.add(lowerRaw)
      if (normalizedCandidate.isNotEmpty()) seenNorm.add(normalizedCandidate)
      accepted.add(candidate)
      acceptedMeta.add(
        IndexedAccepted(
          id = candidate.id,
          normalizedText = normalizedCandidate,
          textTokens = candTokens,
          meaningTokens = meaningTokens,
        )
      )
    }

    return accepted to
      DeduplicationAuditReport(
        totalInput = candidates.size,
        acceptedCount = accepted.size,
        rejectedExactCount = rejectedExact,
        rejectedNearTextCount = rejectedNear,
        meaningWarnings = warnings,
      )
  }

  fun combinedSentenceSimilarity(a: String, b: String): Double {
    if (a.isEmpty() || b.isEmpty()) return 0.0
    if (a == b) return 1.0
    val jaccard = tokenJaccard(a, b)
    val lev = levenshteinSimilarity(a, b)
    return (jaccard * 0.55) + (lev * 0.45)
  }

  fun tokenJaccard(a: String, b: String): Double {
    val tokensA = tokenizeWords(a)
    val tokensB = tokenizeWords(b)
    return jaccardSets(tokensA, tokensB)
  }

  fun levenshteinSimilarity(a: String, b: String): Double {
    val maxLen = max(a.length, b.length)
    if (maxLen == 0) return 1.0
    val dp = IntArray(b.length + 1) { it }
    for (i in 1..a.length) {
      var prev = dp[0]
      dp[0] = i
      for (j in 1..b.length) {
        val temp = dp[j]
        val cost = if (a[i - 1] == b[j - 1]) 0 else 1
        dp[j] = minOf(dp[j] + 1, dp[j - 1] + 1, prev + cost)
        prev = temp
      }
    }
    return 1.0 - (dp[b.length].toDouble() / maxLen.toDouble())
  }
}
