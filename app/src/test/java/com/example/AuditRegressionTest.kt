package com.example

import android.app.AlarmManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.ads.AdConfig
import com.example.ads.findActivity
import com.example.creator.CanvasRatio
import com.example.creator.DesignCanvasRenderer
import com.example.creator.DesignProject
import com.example.creator.DesignProjectsRepository
import com.example.creator.ImageLayer
import com.example.creator.ProjectStatus
import com.example.data.local.AppDatabase
import com.example.data.local.entity.FavoriteFolderEntity
import com.example.data.local.entity.QuoteEntity
import com.example.data.local.entity.QuoteFolderCrossRefEntity
import com.example.data.model.MainCategory
import com.example.data.model.VerificationStatus
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.notifications.DailyQuoteNotificationReceiver
import com.example.ui.screens.RandomQuoteScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.QuotesPakpakTheme
import com.example.ui.theme.ThemeMode
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditRegressionTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `findActivity unwraps nested ContextWrapper and returns null for application context`() {
    val appCtx = ApplicationProvider.getApplicationContext<Context>()
    assertNull(appCtx.findActivity())

    val wrappedApp = ContextWrapper(ContextWrapper(appCtx))
    assertNull(wrappedApp.findActivity())

    val activity = Robolectric.buildActivity(ComponentActivity::class.java).get()
    val wrappedActivity = ContextWrapper(ContextWrapper(activity))
    assertSame(activity, wrappedActivity.findActivity())
  }

  @Test
  fun `designProjectsRepository handles concurrent IO writes duplicates and deletes safely`() =
    runBlocking {
      val ctx = ApplicationProvider.getApplicationContext<Context>()
      val repo = DesignProjectsRepository(ctx)

      val jobs =
        (1..6).map { index ->
          async(Dispatchers.IO) {
            val project =
              DesignProject(
                id = if (index % 2 == 0) "conc_even" else "conc_odd",
                title = "Karya Konkuren $index",
                status = if (index % 2 == 0) ProjectStatus.COMPLETED else ProjectStatus.DRAFT,
                canvasRatio = CanvasRatio.RATIO_1_1,
              )
            repo.saveProject(project).getOrThrow()
          }
        }
      jobs.awaitAll()

      val listAfterWrites = repo.listSavedProjects()
      assertTrue(listAfterWrites.any { it.id == "conc_even" })
      assertTrue(listAfterWrites.any { it.id == "conc_odd" })
      assertNotNull(repo.loadRecoverableDraft())

      val duplicated = repo.duplicateProject("conc_even").getOrThrow()
      assertTrue(repo.loadProject(duplicated.id) != null)

      assertTrue(repo.deleteProject("conc_even").isSuccess)
      assertTrue(repo.deleteProject("conc_odd").isSuccess)
      assertTrue(repo.deleteProject(duplicated.id).isSuccess)
    }

  @Test
  fun `applyFastBlur preserves dimensions and leaves source bitmap intact`() {
    val source = Bitmap.createBitmap(120, 80, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.DKGRAY) }
    try {
      listOf(0.05f, 0.5f, 1.0f).forEach { amount ->
        val blurred = DesignCanvasRenderer.applyFastBlur(source, amount)
        try {
          assertFalse(source.isRecycled)
          assertFalse(blurred.isRecycled)
          assertEquals(120, blurred.width)
          assertEquals(80, blurred.height)
        } finally {
          if (blurred !== source && !blurred.isRecycled) {
            blurred.recycle()
          }
        }
      }
    } finally {
      if (!source.isRecycled) {
        source.recycle()
      }
    }
  }

  @Test
  @Config(qualifiers = "w390dp-h844dp-xxhdpi")
  fun `randomQuoteScreen card and next button fit proportionally inside compact viewport`() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val pantunSample =
      QuoteEntity(
        id = "pantun_prop_test",
        mainCategory = MainCategory.PANTUN_PAKPAK.code,
        subCategory = MainCategory.PANTUN_PAKPAK.defaultSubCategoryCode,
        title = "Doa dan Berkat Tuhan",
        pakpakText =
          "Merpola mi kuta liang,\nMerpolet mi lae mbulan.\nUlang lupa mertangiang,\nAsa dapet pasu-pasu Tuhan.",
        indonesianTranslation =
          "Menyadap nira ke Kuta Liang,\nMemasang jerat ke Lae Mbulan.\nJanganlah lupa berdoa kepada Yang Kuasa,\nAgar memperoleh berkat dari Tuhan.",
        meaningExplanation =
          "Mpama nasihat dan doa masyarakat Pakpak agar setiap usaha selalu diawali dengan doa.",
        verificationStatus = VerificationStatus.TERVERIFIKASI.code,
        collectedDate = "2026-12-08",
        normalizedKey = "pantun_prop_test",
      )

    composeTestRule.setContent {
      QuotesPakpakTheme {
        Box(modifier = Modifier.size(width = 360.dp, height = 640.dp)) {
          RandomQuoteScreen(
            quote = pantunSample,
            onPickNext = { _, _ -> },
            onToggleFavorite = {},
            onOpenQuoteDetail = {},
            onOpenPoster = {},
            onShowMessage = {},
          )
        }
      }
    }

    composeTestRule.onNodeWithTag("random_quote_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("random_favorite_btn").assertIsDisplayed()
    composeTestRule.onNodeWithTag("random_copy_btn").assertIsDisplayed()
    composeTestRule.onNodeWithTag("random_share_btn").assertIsDisplayed()
    composeTestRule.onNodeWithTag("random_poster_btn").assertIsDisplayed()
    composeTestRule.onNodeWithTag("random_next_button").assertIsDisplayed()

    val cardBounds = composeTestRule.onNodeWithTag("random_quote_card").getUnclippedBoundsInRoot()
    val cardHeight = cardBounds.bottom - cardBounds.top
    assertTrue("Expected card height <= 430.dp, got $cardHeight", cardHeight <= 430.dp)

    val nextBtnBounds = composeTestRule.onNodeWithTag("random_next_button").getUnclippedBoundsInRoot()
    assertTrue(
      "Expected next button bottom <= 640.dp (cardHeight=$cardHeight), got ${nextBtnBounds.bottom}",
      nextBtnBounds.bottom <= 640.dp,
    )
  }

  @Test
  fun `randomQuoteScreen renders empty filter state with reset action when quote is null and ready`() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    var resetCalled = false

    composeTestRule.setContent {
      QuotesPakpakTheme {
        RandomQuoteScreen(
          quote = null,
          isCollectionReady = true,
          onPickNext = { cat, mood ->
            if (cat == null && mood == null) resetCalled = true
          },
          onToggleFavorite = {},
          onOpenQuoteDetail = {},
          onOpenPoster = {},
          onShowMessage = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("random_empty_filter_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("random_reset_filter_btn").performClick()
    assertTrue("Clicking Reset Filter should request unfiltered next quote", resetCalled)
  }

  @Test
  fun `settingsScreen allows switching theme mode between system light and dark`() {
    var pickedTheme = ThemeMode.SYSTEM

    composeTestRule.setContent {
      QuotesPakpakTheme {
        SettingsScreen(
          preferences = AppPreferences(themeMode = ThemeMode.SYSTEM),
          totalQuotesCount = 70,
          quotesPakpakCount = 25,
          umpamaPakpakCount = 25,
          pantunPakpakCount = 20,
          dedupReport = null,
          onSetDailyNotificationEnabled = {},
          onSetDailyNotificationTime = { _, _ -> },
          onSetThemeMode = { pickedTheme = it },
          onBack = {},
          onShowMessage = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("settings_theme_dark").performClick()
    assertEquals(ThemeMode.DARK, pickedTheme)
    composeTestRule.onNodeWithTag("settings_theme_light").performClick()
    assertEquals(ThemeMode.LIGHT, pickedTheme)
  }

  @Test
  fun `room migration 5 to 6 drops legacy contribution artifacts while preserving favorites and folder links`() =
    runBlocking {
      val ctx = ApplicationProvider.getApplicationContext<Context>()
      val dbName = "migration_5_6_test.db"
      ctx.deleteDatabase(dbName)

      val openHelper =
        FrameworkSQLiteOpenHelperFactory().create(
          SupportSQLiteOpenHelper.Configuration.builder(ctx)
            .name(dbName)
            .callback(
              object : SupportSQLiteOpenHelper.Callback(5) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                  db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS quotes (
                      id TEXT NOT NULL PRIMARY KEY,
                      mainCategory TEXT NOT NULL,
                      subCategory TEXT NOT NULL,
                      title TEXT NOT NULL,
                      pakpakText TEXT NOT NULL,
                      indonesianTranslation TEXT NOT NULL,
                      meaningExplanation TEXT NOT NULL,
                      keywords TEXT NOT NULL DEFAULT '',
                      moodTags TEXT NOT NULL DEFAULT '',
                      verificationStatus TEXT NOT NULL,
                      sourceReference TEXT NOT NULL,
                      sourceUrl TEXT,
                      sourceType TEXT NOT NULL,
                      isCommunityApproved INTEGER NOT NULL,
                      contributorName TEXT NOT NULL DEFAULT '',
                      collectedDate TEXT NOT NULL,
                      normalizedKey TEXT NOT NULL,
                      isFavorite INTEGER NOT NULL
                    )
                    """.trimIndent()
                  )
                  db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS favorite_folders (
                      id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                      name TEXT NOT NULL,
                      createdAtMs INTEGER NOT NULL
                    )
                    """.trimIndent()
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
                    """.trimIndent()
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
                    """.trimIndent()
                  )
                  db.execSQL(
                    """
                    INSERT INTO quotes VALUES (
                      'umpama_keep', 'UMPAMA', 'nasihat', 'Keep Me',
                      'Njuah-njuah', 'Semoga sehat', 'Makna luhur', 'doa,adat', 'bijak', 'TERVERIFIKASI',
                      'Buku Lama', NULL, 'TERBITAN', 1, 'Anonim', '2026-01-01',
                      'njuah njuah', 1
                    )
                    """.trimIndent()
                  )
                  db.execSQL(
                    """
                    INSERT INTO quotes VALUES (
                      'local_contrib_drop', 'QUOTES', 'umum', 'Drop Me',
                      'Contrib text', 'Contrib arti', '', '', '', 'belum_terverifikasi',
                      '', NULL, 'KOMUNITAS', 1, 'Tester', '2026-01-02',
                      'contrib text', 1
                    )
                    """.trimIndent()
                  )
                  db.execSQL("INSERT INTO favorite_folders (id, name, createdAtMs) VALUES (1, 'Favorit Pilihan', 1000)")
                  db.execSQL("INSERT INTO quote_folder_cross_ref (folderId, quoteId, addedAtMs) VALUES (1, 'umpama_keep', 1000)")
                  db.execSQL("INSERT INTO quote_folder_cross_ref (folderId, quoteId, addedAtMs) VALUES (1, 'local_contrib_drop', 1000)")
                  db.execSQL("INSERT INTO quote_change_history VALUES (1, 'umpama_keep', 'Old', '2026-01-01')")
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
              }
            )
            .build()
        )
      openHelper.writableDatabase.close()

      val migratedDb =
        Room.databaseBuilder(ctx, AppDatabase::class.java, dbName)
          .addMigrations(AppDatabase.MIGRATION_5_6)
          .allowMainThreadQueries()
          .build()

      try {
        val dao = migratedDb.quoteDao()
        val kept = dao.getQuoteById("umpama_keep")
        assertNotNull("Valid favorite quote must survive migration", kept)
        assertTrue(kept!!.isFavorite)
        assertNull("Legacy local_contrib_ row must be deleted", dao.getQuoteById("local_contrib_drop"))

        val folderQuotes = dao.observeQuotesInFolder(1L).first()
        assertEquals(listOf("umpama_keep"), folderQuotes.map { it.id })

        val sqlDb = migratedDb.openHelper.readableDatabase
        val tables =
          buildSet {
            sqlDb.query("SELECT name FROM sqlite_master WHERE type='table'").use { c ->
              while (c.moveToNext()) add(c.getString(0))
            }
          }
        assertFalse("quote_change_history table must be dropped", "quote_change_history" in tables)

        val quoteColumns =
          buildSet {
            sqlDb.query("PRAGMA table_info(quotes)").use { c ->
              val nameIdx = c.getColumnIndex("name")
              while (c.moveToNext()) add(c.getString(nameIdx))
            }
          }
        assertFalse("contributorName column must be removed", "contributorName" in quoteColumns)
        assertFalse("sourceReference column must be removed", "sourceReference" in quoteColumns)
      } finally {
        migratedDb.close()
        ctx.deleteDatabase(dbName)
      }
    }

  @Test
  fun `observeFoldersWithCounts only counts verified quotes`() {
    runBlocking {
      val ctx = ApplicationProvider.getApplicationContext<Context>()
      val db = Room.inMemoryDatabaseBuilder(ctx, AppDatabase::class.java).allowMainThreadQueries().build()
      try {
        val dao = db.quoteDao()
        dao.upsertQuotes(
          listOf(
            QuoteEntity(
              id = "q_verified",
              mainCategory = MainCategory.QUOTES_PAKPAK.code,
              subCategory = MainCategory.QUOTES_PAKPAK.defaultSubCategoryCode,
              title = "Verified",
              pakpakText = "Njuah-njuah",
              indonesianTranslation = "Sehat selalu",
              meaningExplanation = "",
              verificationStatus = VerificationStatus.TERVERIFIKASI.code,
              collectedDate = "2026-12-08",
              normalizedKey = "q_verified",
            ),
            QuoteEntity(
              id = "q_unverified",
              mainCategory = MainCategory.QUOTES_PAKPAK.code,
              subCategory = MainCategory.QUOTES_PAKPAK.defaultSubCategoryCode,
              title = "Draft",
              pakpakText = "Draft text",
              indonesianTranslation = "",
              meaningExplanation = "",
              verificationStatus = VerificationStatus.BELUM_TERVERIFIKASI.code,
              collectedDate = "2026-12-08",
              normalizedKey = "q_unverified",
            ),
          )
        )
        val folderId = dao.insertFolder(FavoriteFolderEntity(name = "Koleksi Terverifikasi", createdAtMs = 1L))
        dao.addQuoteToFolder(QuoteFolderCrossRefEntity(folderId = folderId, quoteId = "q_verified", addedAtMs = 1L))
        dao.addQuoteToFolder(QuoteFolderCrossRefEntity(folderId = folderId, quoteId = "q_unverified", addedAtMs = 2L))

        val folders = dao.observeFoldersWithCounts().first()
        assertEquals(1, folders.size)
        assertEquals(1, folders.first().itemCount)
      } finally {
        db.close()
      }
    }
  }

  @Test
  fun `designProjectsRepository imports opaque as jpg, transparent as png, and cleans idle orphans`() {
    runBlocking {
      val ctx = ApplicationProvider.getApplicationContext<Context>()
      val repo1 = DesignProjectsRepository.getInstance(ctx)
      val repo2 = DesignProjectsRepository.getInstance(ctx)
      assertSame(repo1, repo2)

      val opaqueSrc = File(ctx.cacheDir, "opaque_src.png")
      val opaqueBmp = Bitmap.createBitmap(48, 48, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.BLUE) }
      FileOutputStream(opaqueSrc).use { opaqueBmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
      opaqueBmp.recycle()

      val alphaSrc = File(ctx.cacheDir, "alpha_src.png")
      val alphaBmp =
        Bitmap.createBitmap(48, 48, Bitmap.Config.ARGB_8888).apply {
          eraseColor(Color.TRANSPARENT)
          setPixel(10, 10, Color.RED)
        }
      FileOutputStream(alphaSrc).use { alphaBmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
      alphaBmp.recycle()

      val opaqueImport = repo1.importPickedPhoto(Uri.fromFile(opaqueSrc)).getOrThrow()
      val alphaImport = repo1.importPickedPhoto(Uri.fromFile(alphaSrc)).getOrThrow()
      assertTrue("Opaque photo should be saved as .jpg", opaqueImport.localPath.endsWith(".jpg"))
      assertTrue("Transparent image should preserve alpha as .png", alphaImport.localPath.endsWith(".png"))

      val keptProject =
        DesignProject(
          id = "keep_alpha_proj",
          title = "Keep Alpha",
          status = ProjectStatus.COMPLETED,
          layers = listOf(ImageLayer(id = "img_a", localPath = alphaImport.localPath)),
        )
      repo1.saveProject(keptProject).getOrThrow()

      // opaqueImport is unreferenced; cleanup with minAgeMs=0 deletes opaqueImport but preserves alphaImport
      repo1.cleanupOrphanedAssetsIfIdle(minAgeMs = 0L)
      assertFalse("Unreferenced asset should be cleaned up", File(opaqueImport.localPath).exists())
      assertTrue("Referenced asset must stay intact", File(alphaImport.localPath).exists())

      repo1.deleteProject(keptProject.id).getOrThrow()
      opaqueSrc.delete()
      alphaSrc.delete()
    }
  }

  @Test
  fun `dailyQuoteNotificationReceiver reschedules repeating alarm on BOOT_COMPLETED when enabled`() {
    runBlocking {
      val ctx = ApplicationProvider.getApplicationContext<Context>()
      val prefsRepo = UserPreferencesRepository(ctx)
      prefsRepo.setDailyNotificationEnabled(true)
      prefsRepo.setDailyNotificationTime(8, 30)

      val receiver = DailyQuoteNotificationReceiver()
      receiver.onReceive(ctx, Intent(Intent.ACTION_BOOT_COMPLETED))

      val alarmManager = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
      val shadowAlarmManager = org.robolectric.Shadows.shadowOf(alarmManager)
      repeat(20) {
        if (shadowAlarmManager.scheduledAlarms.isNotEmpty()) return@repeat
        kotlinx.coroutines.delay(100L)
      }
      assertTrue(
        "BOOT_COMPLETED should reschedule repeating daily alarm",
        shadowAlarmManager.scheduledAlarms.isNotEmpty(),
      )

      prefsRepo.setDailyNotificationEnabled(false)
    }
  }

  @Test
  @Config(qualifiers = "w390dp-h844dp-xxhdpi")
  fun `randomQuoteScreen remains proportional even for extra-long multi-stanza pantun`() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val extraLongPantun =
      QuoteEntity(
        id = "pantun_extra_long",
        mainCategory = MainCategory.PANTUN_PAKPAK.code,
        subCategory = MainCategory.PANTUN_PAKPAK.defaultSubCategoryCode,
        title = "Pantun Panjang",
        pakpakText =
          (1..8).joinToString("\n") { "Baris pantun pakpak ke-$it asa tetap njuah-njuah mo kita karina." },
        indonesianTranslation =
          "Terjemahan panjang baris demi baris untuk menguji batas tinggi kartu pada layar kompak.",
        meaningExplanation = "Penjelasan makna adat Pakpak.",
        verificationStatus = VerificationStatus.TERVERIFIKASI.code,
        collectedDate = "2026-12-08",
        normalizedKey = "pantun_extra_long",
      )

    composeTestRule.setContent {
      QuotesPakpakTheme {
        Box(modifier = Modifier.size(width = 360.dp, height = 640.dp)) {
          RandomQuoteScreen(
            quote = extraLongPantun,
            onPickNext = { _, _ -> },
            onToggleFavorite = {},
            onOpenQuoteDetail = {},
            onOpenPoster = {},
            onShowMessage = {},
          )
        }
      }
    }

    composeTestRule.onNodeWithTag("random_quote_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("random_next_button").assertIsDisplayed()
    val cardBounds = composeTestRule.onNodeWithTag("random_quote_card").getUnclippedBoundsInRoot()
    val cardHeight = cardBounds.bottom - cardBounds.top
    assertTrue("Expected card height <= 430.dp for extra-long pantun, got $cardHeight", cardHeight <= 430.dp)
    val nextBtnBounds = composeTestRule.onNodeWithTag("random_next_button").getUnclippedBoundsInRoot()
    assertTrue("Expected next button bottom <= 640.dp, got ${nextBtnBounds.bottom}", nextBtnBounds.bottom <= 640.dp)
  }

  @Test
  fun `debug build uses official Google AdMob test IDs and excludes interstitial or production IDs`() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val appInfo =
      ctx.packageManager.getApplicationInfo(
        ctx.packageName,
        android.content.pm.PackageManager.GET_META_DATA,
      )
    val manifestAppId = appInfo.metaData?.getString("com.google.android.gms.ads.APPLICATION_ID")

    assertEquals("ca-app-pub-3940256099942544~3347511713", manifestAppId)
    assertTrue(AdConfig.isTestMode)
    assertEquals("ca-app-pub-3940256099942544/6300978111", AdConfig.bannerUnitId)
    assertEquals("ca-app-pub-3940256099942544/2247696110", AdConfig.nativeUnitId)
    assertFalse(AdConfig.bannerUnitId.contains("4431273557001325"))
    assertFalse(AdConfig.nativeUnitId.contains("4431273557001325"))
  }

  @Test
  fun `adConfig initializeIfNeeded and nativeAdPool handle robolectric offline context safely without crash`() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    AdConfig.initializeIfNeeded(ctx)
    AdConfig.ensureNativePoolWarmed(ctx)
    AdConfig.nativeAdPool.destroyAll()
    assertEquals(0, AdConfig.nativeAdPool.currentPoolSize)
  }
}
