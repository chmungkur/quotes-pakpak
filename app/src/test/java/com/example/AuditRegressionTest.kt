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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.creator.CanvasRatio
import com.example.creator.CreatorLaunchBridge
import com.example.creator.CreatorLaunchRequest
import com.example.util.findActivity
import com.example.creator.DesignCanvasRenderer
import com.example.creator.DesignEditorViewModel
import com.example.creator.DesignProject
import com.example.creator.DesignProjectsRepository
import com.example.creator.ImageLayer
import com.example.creator.ProjectStatus
import com.example.creator.TextLayer
import com.example.ui.creator.CanvasDragMode
import com.example.ui.creator.computeScaledLayerRect
import com.example.ui.creator.hitTestLayerHandle
import com.example.ui.creator.hitTestTopLayer
import com.example.data.local.AppDatabase
import com.example.data.local.PakpakCorpusSeed
import com.example.data.local.QuoteRepository
import com.example.data.local.entity.FavoriteFolderEntity
import com.example.data.local.entity.QuoteEntity
import com.example.data.local.entity.QuoteFolderCrossRefEntity
import com.example.data.model.MainCategory
import com.example.data.model.MoodType
import com.example.data.model.VerificationStatus
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.notifications.DailyQuoteNotificationReceiver
import com.example.ui.screens.HomeScreen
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
  fun `settings about section automatically displays build versionName 1_1_3 and versionCode 3`() {
    assertEquals(3, BuildConfig.VERSION_CODE)
    assertEquals("1.1.3", BuildConfig.VERSION_NAME)

    composeTestRule.setContent {
      QuotesPakpakTheme {
        SettingsScreen(
          preferences = AppPreferences(),
          totalQuotesCount = 541,
          quotesPakpakCount = 194,
          umpamaPakpakCount = 229,
          pantunPakpakCount = 118,
          dedupReport = null,
          onSetDailyNotificationEnabled = {},
          onSetDailyNotificationTime = { _, _ -> },
          onBack = {},
          onShowMessage = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("settings_about_btn").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Versi ${BuildConfig.VERSION_NAME} • Warisan Sastra Pakpak").assertIsDisplayed()

    composeTestRule.onNodeWithTag("settings_about_btn").performClick()
    composeTestRule.onNodeWithText("QUOTES PAKPAK • Versi ${BuildConfig.VERSION_NAME}").assertIsDisplayed()
  }

  @Test
  fun `16_9 creator stage hit-testing matches canvasRatio widthPx scale rather than hardcoded 1080`() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    val textLayer =
      TextLayer(
        id = "t_16_9",
        text = "Njuah-njuah mo kita karina",
        xFraction = 0.5f,
        yFraction = 0.5f,
        fontSizeSp = 44f,
      )
    val project = DesignProject(canvasRatio = CanvasRatio.RATIO_16_9, layers = listOf(textLayer))
    val stageW = 960f
    val stageH = 540f
    val stageScale = stageW / project.canvasRatio.widthPx.toFloat() // 0.5f, not 960/1080=0.889f
    val stemLen = 24f

    val drawnRect = computeScaledLayerRect(ctx, textLayer, stageW, stageH, stageScale)
    val wrongRect1080 = computeScaledLayerRect(ctx, textLayer, stageW, stageH, stageW / 1080f)
    assertTrue(
      "16:9 rect height (${drawnRect.height()}) must be noticeably smaller than legacy 1080-scaled height (${wrongRect1080.height()})",
      drawnRect.height() < wrongRect1080.height() * 0.7f,
    )

    // Tapping at the top-right drawn corner must hit RESIZE handle under project stageScale
    val topRightStagePt = Offset(stageW * 0.5f + drawnRect.right, stageH * 0.5f + drawnRect.top)
    val handleHit =
      hitTestLayerHandle(
        context = ctx,
        layer = textLayer,
        tap = topRightStagePt,
        stageW = stageW,
        stageH = stageH,
        stageScale = stageScale,
        stemLenPx = stemLen,
        tolerancePx = 20f,
      )
    assertEquals(CanvasDragMode.RESIZE, handleHit)

    // Tapping inside the drawn text bounds selects the layer, whereas outside (where old 1080 box reached) misses
    assertSame(textLayer, hitTestTopLayer(ctx, project, Offset(stageW * 0.5f, stageH * 0.5f), stageW, stageH))
    val outsideDrawnBottom = Offset(stageW * 0.5f, stageH * 0.5f + drawnRect.bottom + 45f)
    assertNull(hitTestTopLayer(ctx, project, outsideDrawnBottom, stageW, stageH))
  }

  @Test
  fun `applyFastBlur and applySharpen safely return source when bitmap is recycled or amount is zero`() {
    val valid = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.GREEN) }
    val zeroBlur = DesignCanvasRenderer.applyFastBlur(valid, 0f)
    assertFalse(zeroBlur.isRecycled)
    assertEquals(32, zeroBlur.width)
    if (zeroBlur !== valid) zeroBlur.recycle()

    val zeroSharp = DesignCanvasRenderer.applySharpen(valid, 0f)
    assertSame(valid, zeroSharp)

    valid.recycle()
    assertSame(valid, DesignCanvasRenderer.applyFastBlur(valid, 0.5f))
    assertSame(valid, DesignCanvasRenderer.applyFastBlur(valid, 0f))
    assertSame(valid, DesignCanvasRenderer.applySharpen(valid, 0.8f))
  }

  @Test
  fun `creatorLaunchBridge bounds pending requests and consumes keys once`() {
    CreatorLaunchBridge.clearForTests()
    try {
      val keys = (1..12).map { CreatorLaunchBridge.put(CreatorLaunchRequest.NewBlankCanvas) }
      assertEquals(8, CreatorLaunchBridge.pendingCount())
      // Oldest 4 were evicted, newest 8 remain consumable once
      assertNull(CreatorLaunchBridge.consume(keys.first()))
      assertNotNull(CreatorLaunchBridge.consume(keys.last()))
      assertNull(CreatorLaunchBridge.consume(keys.last()))
      assertEquals(7, CreatorLaunchBridge.pendingCount())
    } finally {
      CreatorLaunchBridge.clearForTests()
    }
  }

  @Test
  fun `designEditorViewModel duplicateSelectedLayer selects duplicate and flushAutoSave safely serializes`() {
    runBlocking {
      val ctx = ApplicationProvider.getApplicationContext<Context>()
      val repo = DesignProjectsRepository(ctx)
      val vm = DesignEditorViewModel(repo)
      vm.addTextLayer("Umpama Pakpak")
      val firstId = vm.uiState.value.selectedLayerId
      assertNotNull(firstId)

      vm.duplicateSelectedLayer()
      val stateAfterDup = vm.uiState.value
      assertEquals(2, stateAfterDup.project.layers.size)
      assertTrue(stateAfterDup.selectedLayerId != null && stateAfterDup.selectedLayerId != firstId)

      vm.flushAutoSave(cleanupOrphansAfterFlush = false)
      kotlinx.coroutines.delay(150L)
      repo.deleteProject(stateAfterDup.project.id)
    }
  }

  @Test
  fun `quoteRepository ensureSeeded handles concurrent seeding calls idempotently without duplicates`() =
    runBlocking {
      val ctx = ApplicationProvider.getApplicationContext<Context>()
      val db = Room.inMemoryDatabaseBuilder(ctx, AppDatabase::class.java).allowMainThreadQueries().build()
      val prefs = UserPreferencesRepository(ctx)
      try {
        val expectedCount = PakpakCorpusSeed.deduplicatedSeed().first.size
        val dao = db.quoteDao()

        val reports =
          (1..6).map {
            async(Dispatchers.IO) {
              QuoteRepository(dao, prefs).ensureSeeded()
            }
          }.awaitAll()

        assertEquals(6, reports.size)
        assertEquals(expectedCount, dao.getTotalCountOnce())
      } finally {
        db.close()
      }
    }

  @Test
  fun `quoteRepository setQuoteFolderMembership runs atomically and quoteDao snippet queries work`() =
    runBlocking {
      val ctx = ApplicationProvider.getApplicationContext<Context>()
      val db = Room.inMemoryDatabaseBuilder(ctx, AppDatabase::class.java).allowMainThreadQueries().build()
      try {
        val dao = db.quoteDao()
        val repo = QuoteRepository(dao)
        dao.upsertQuotes(
          listOf(
            QuoteEntity(
              id = "snippet_q1",
              mainCategory = MainCategory.QUOTES_PAKPAK.code,
              subCategory = MainCategory.QUOTES_PAKPAK.defaultSubCategoryCode,
              title = "Uji Snippet",
              pakpakText = "Njuah-njuah mo kita",
              indonesianTranslation = "Sehat selalu bagi kita semua",
              meaningExplanation = "Salam Pakpak",
              verificationStatus = VerificationStatus.TERVERIFIKASI.code,
              collectedDate = "2026-12-17",
              normalizedKey = "snippet_q1",
              isFavorite = false,
            )
          )
        )

        val folderId = repo.createFolder("Pilihan Adat").getOrThrow()
        repo.setQuoteFolderMembership(folderId, "snippet_q1", include = true)

        val updated = dao.getQuoteById("snippet_q1")
        assertNotNull(updated)
        assertTrue(updated!!.isFavorite)
        assertEquals(listOf("snippet_q1"), repo.observeQuotesInFolder(folderId).first().map { it.id })

        val snippetById = repo.getVerifiedSnippetById("snippet_q1")
        assertNotNull(snippetById)
        assertEquals("Njuah-njuah mo kita", snippetById!!.pakpakText)

        val snippetAtOffset = repo.getVerifiedSnippetAtOffset(0)
        assertEquals("snippet_q1", snippetAtOffset?.id)

        repo.setQuoteFolderMembership(folderId, "snippet_q1", include = false)
        assertTrue(repo.observeQuotesInFolder(folderId).first().isEmpty())
      } finally {
        db.close()
      }
    }

  @Test
  @Config(qualifiers = "w390dp-h844dp-xxhdpi")
  fun `homeScreen mood chips enforce 48dp minimum touch target height`() {
    val sampleQuote =
      QuoteEntity(
        id = "home_mood_q",
        mainCategory = MainCategory.QUOTES_PAKPAK.code,
        subCategory = MainCategory.QUOTES_PAKPAK.defaultSubCategoryCode,
        title = "Sambutan Hangat",
        pakpakText = "Njuah-njuah mo kita karina",
        indonesianTranslation = "Semoga kita semua selalu sejahtera",
        meaningExplanation = "Salam khas Pakpak",
        verificationStatus = VerificationStatus.TERVERIFIKASI.code,
        collectedDate = "2026-12-17",
        normalizedKey = "home_mood_q",
      )

    composeTestRule.setContent {
      QuotesPakpakTheme {
        HomeScreen(
          dailyQuote = sampleQuote,
          allQuotes = listOf(sampleQuote),
          quotesCount = 1,
          umpamaCount = 0,
          pantunCount = 0,
          onOpenSearch = {},
          onOpenQuoteDetail = {},
          onOpenCategory = {},
          onOpenMood = {},
          onOpenPoster = {},
          onToggleFavorite = {},
          onShowMessage = {},
        )
      }
    }

    val firstMoodTag = "home_mood_${MoodType.entries.first().code}"
    val chipNode = composeTestRule.onNodeWithTag(firstMoodTag).performScrollTo().assertIsDisplayed()
    val bounds = chipNode.getUnclippedBoundsInRoot()
    val height = bounds.bottom - bounds.top
    assertTrue("Expected home mood chip height >= 48.dp, got $height", height >= 48.dp)
  }
}
