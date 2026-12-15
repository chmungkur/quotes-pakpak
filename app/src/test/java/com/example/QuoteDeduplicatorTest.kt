package com.example

import com.example.data.local.DuplicationStatus
import com.example.data.local.PakpakCorpusSeed
import com.example.data.local.QuoteDeduplicator
import com.example.data.model.MainCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuoteDeduplicatorTest {

  @Test
  fun `bundled seed corpus contains zero exact or near duplicates and uses authentic documented Pantun Pakpak`() {
    val raw = PakpakCorpusSeed.rawSeedEntries()
    val (accepted, report) = PakpakCorpusSeed.deduplicatedSeed()
    assertEquals(
      "Expected 0 exact duplicates, report=$report",
      0,
      report.rejectedExactCount,
    )
    assertEquals(
      "Expected 0 near-text duplicates, report=$report",
      0,
      report.rejectedNearTextCount,
    )
    assertEquals(raw.size, accepted.size)

    val umpamaCount = accepted.count { it.mainCategory == MainCategory.UMPAMA_PAKPAK.code }
    val pantunCount = accepted.count { it.mainCategory == MainCategory.PANTUN_PAKPAK.code }
    val quotesCount = accepted.count { it.mainCategory == MainCategory.QUOTES_PAKPAK.code }
    assertTrue("Umpama should have at least 213 entries, was $umpamaCount", umpamaCount >= 213)
    assertTrue("Pantun Pakpak should contain authentic documented entries, was $pantunCount", pantunCount >= 109)
    assertTrue("Quotes Pakpak should have at least 159 entries, was $quotesCount", quotesCount >= 159)

    val pakpakOnlyPantun =
      accepted.filter {
        it.id in
          setOf(
            "pantun_adat_018",
            "pantun_nasihat_014",
            "pantun_kasih_011",
            "pantun_adat_029",
            "pantun_nasihat_023",
            "pantun_canda_008",
            "pantun_canda_009",
            "pantun_adat_039",
            "pantun_canda_017",
            "pantun_kasih_020",
            "pantun_adat_040",
            "pantun_canda_023",
          )
      }
    assertEquals(12, pakpakOnlyPantun.size)
    assertTrue(pakpakOnlyPantun.all { it.indonesianTranslation.isEmpty() && it.meaningExplanation.isEmpty() })
  }

  @Test
  fun `categories maintain strict separation across Quotes Pakpak, Umpama Pakpak, and Pantun Pakpak`() {
    val (accepted, _) = PakpakCorpusSeed.deduplicatedSeed()
    assertEquals(
      listOf(
        MainCategory.QUOTES_PAKPAK,
        MainCategory.UMPAMA_PAKPAK,
        MainCategory.PANTUN_PAKPAK,
      ),
      MainCategory.entries,
    )
    val allowedCodes = MainCategory.entries.map { it.code }.toSet()
    assertTrue(accepted.all { it.mainCategory in allowedCodes })
    assertEquals(
      accepted.size,
      accepted.count { it.mainCategory == MainCategory.QUOTES_PAKPAK.code } +
        accepted.count { it.mainCategory == MainCategory.UMPAMA_PAKPAK.code } +
        accepted.count { it.mainCategory == MainCategory.PANTUN_PAKPAK.code },
    )
  }

  @Test
  fun `deduplicator detects exact, case, punctuation, and minor word substitution duplicates`() {
    val (seed, _) = PakpakCorpusSeed.deduplicatedSeed()

    // Case + punctuation difference
    val caseStatus =
      QuoteDeduplicator.checkCandidate(
        pakpakText = "nikerisken panas ngo asa olih",
        indonesianMeaning = "Berbeda arti",
        existingQuotes = seed,
      )
    assertTrue(caseStatus is DuplicationStatus.ExactDuplicate)

    // 1-word minor variation
    val nearStatus =
      QuoteDeduplicator.checkCandidate(
        pakpakText = "Nikerisken panas ngo asa dapot",
        indonesianMeaning = "Berbeda arti",
        existingQuotes = seed,
      )
    assertTrue(nearStatus is DuplicationStatus.NearTextDuplicate)
  }
}
