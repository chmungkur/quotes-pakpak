package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.PakpakCorpusSeed
import com.example.data.local.QuoteRepository
import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.data.model.VerificationStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class QuotesPakpakRobolectricTest {

  private lateinit var db: AppDatabase
  private lateinit var repository: QuoteRepository

  @Before
  fun setup() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
    repository = QuoteRepository(db.quoteDao())
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun `app name matches Quotes Pakpak and enriched corpus seeds cleanly`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("Quotes Pakpak", context.getString(R.string.app_name))

    val report = repository.ensureSeeded()
    assertTrue("Expected enriched corpus >= 70 entries, got ${report.acceptedCount}", report.acceptedCount >= 70)

    val all = repository.allQuotes.first()
    assertEquals(report.acceptedCount, all.size)

    // Ensure all 3 main categories are well represented
    MainCategory.entries.forEach { category ->
      val items = repository.observeByMainCategory(category).first()
      assertTrue("Category $category should contain at least 15 entries", items.size >= 15)
    }

    // Test search by Pakpak text and Indonesian translation
    val pakpakHit = repository.searchQuotes("Njuah-njuah").first()
    assertTrue(pakpakHit.isNotEmpty())

    val indoHit = repository.searchQuotes("keringat").first()
    assertTrue(indoHit.isNotEmpty())

    // Test favorite toggle
    val target = all.first()
    repository.toggleFavorite(target)
    val favs = repository.favoriteQuotes.first()
    assertEquals(1, favs.size)
    assertEquals(target.id, favs.first().id)
  }

  @Test
  fun `ensureSeeded is idempotent and preserves user favorites without legacy contribution records`() =
    runTest {
      val legacySynthetic =
        QuoteEntity(
          id = "pantun_001",
          mainCategory = MainCategory.PANTUN_PAKPAK.code,
          subCategory = MainCategory.PANTUN_PAKPAK.defaultSubCategoryCode,
          title = "Sintetis Lama",
          pakpakText = "Laus mi deleng menimba lae, singgah sebentar i teruh rimo.",
          indonesianTranslation = "Pergi ke gunung menimba air.",
          meaningExplanation = "Data lama sintetis",
          verificationStatus = VerificationStatus.TERVERIFIKASI.code,
          collectedDate = "2026-12-01",
          normalizedKey = "laus mi deleng menimba lae singgah sebentar i teruh rimo",
          isFavorite = true,
        )
      val favoriteValid =
        PakpakCorpusSeed.rawSeedEntries().first { it.id == "umpama_001" }.copy(isFavorite = true)

      db.quoteDao().insertQuotesIgnore(listOf(legacySynthetic, favoriteValid))

      val firstSeed = repository.ensureSeeded()
      val secondSeed = repository.ensureSeeded()
      assertEquals(firstSeed.acceptedCount, secondSeed.acceptedCount)

      assertNull(db.quoteDao().getQuoteById("pantun_001"))
      val authenticPantun = repository.observeByMainCategory(MainCategory.PANTUN_PAKPAK).first()
      assertTrue(authenticPantun.any { it.id == "pantun_nasihat_001" })
      assertTrue(authenticPantun.any { it.id == "pantun_adat_001" })
      assertTrue(authenticPantun.any { it.id == "pantun_kasih_001" })
      assertTrue(authenticPantun.any { it.id == "pantun_canda_001" })
      assertEquals(true, db.quoteDao().getQuoteById("umpama_001")?.isFavorite)
    }
}
