package com.example

import android.content.ComponentCallbacks2
import android.content.Context
import android.graphics.Bitmap
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.creator.BackgroundMode
import com.example.creator.CanvasBackground
import com.example.creator.CanvasRatio
import com.example.creator.DesignProject
import com.example.creator.DesignProjectSerializer
import com.example.creator.ProjectStatus
import com.example.creator.TextLayer
import com.example.data.local.AppDatabase
import com.example.data.local.QuoteRepository
import com.example.util.BitmapMemoryCache
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MemoryAndStartupOptimizationTest {

  private lateinit var context: Context
  private lateinit var db: AppDatabase
  private lateinit var repository: QuoteRepository

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    BitmapMemoryCache.clearAll()
    db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
    repository = QuoteRepository(db.quoteDao())
  }

  @After
  fun tearDown() {
    BitmapMemoryCache.clearAll()
    db.close()
  }

  @Test
  fun `application trim memory clears cached UI and thumbnail bitmaps`() {
    val app = context as QuotesPakpakApplication
    val sampled =
      BitmapMemoryCache.getOrDecodeSampledResource(
        context = context,
        resId = R.drawable.ic_pakpak_emblem,
        reqWidthPx = 192,
        reqHeightPx = 192,
      )
    assertNotNull(sampled)
    val thumb = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888)
    BitmapMemoryCache.thumbnailCache.put("sample_key", thumb)
    assertTrue(BitmapMemoryCache.getUiCacheSizeKb() > 0)
    assertTrue(BitmapMemoryCache.getThumbnailCacheSizeKb() > 0)

    app.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN)
    assertEquals(0, BitmapMemoryCache.getUiCacheSizeKb())

    app.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_BACKGROUND)
    assertEquals(0, BitmapMemoryCache.getThumbnailCacheSizeKb())
  }

  @Test
  fun `computeInSampleSize returns optimal power of two downsampling`() {
    assertEquals(1, BitmapMemoryCache.computeInSampleSize(512, 512, 512, 512))
    assertEquals(2, BitmapMemoryCache.computeInSampleSize(1024, 1024, 512, 512))
    assertEquals(4, BitmapMemoryCache.computeInSampleSize(1600, 1200, 300, 300))
  }

  @Test
  fun `lightweight snippet queries and mood tag matching work without loading full table`() = runTest {
    repository.ensureSeeded()
    val totalVerified = repository.getVerifiedCountOnce()
    assertTrue(totalVerified > 0)

    val snippet = repository.getVerifiedSnippetAtOffset(0)
    assertNotNull(snippet)
    val byId = repository.getVerifiedSnippetById(snippet!!.id)
    assertEquals(snippet.id, byId?.id)
    assertEquals(snippet.pakpakText, byId?.pakpakText)

    assertTrue(QuoteRepository.hasMoodTag("motivasi, bijak , rindu", "bijak"))
    assertTrue(!QuoteRepository.hasMoodTag("motivasi, rindu", "bijak"))
    assertTrue(QuoteRepository.formatTodayDateKey(0L).matches(Regex("\\d{4}-\\d{2}-\\d{2}")))
  }

  @Test
  fun `moshi design project serializer round-trip succeeds cleanly`() {
    val project =
      DesignProject(
        id = "opt_test_1",
        title = "Uji Memori",
        status = ProjectStatus.DRAFT,
        createdAtMs = 1000L,
        updatedAtMs = 2000L,
        canvasRatio = CanvasRatio.RATIO_1_1,
        background = CanvasBackground(mode = BackgroundMode.SOLID, solidColorArgb = 0xFF1C1714),
        layers = listOf(TextLayer(id = "t1", name = "Teks 1", text = "Njuah-njuah")),
      )
    val json = DesignProjectSerializer.toJson(project)
    val restored = DesignProjectSerializer.fromJson(json)
    assertNotNull(restored)
    assertEquals(project.id, restored?.id)
    assertEquals("Njuah-njuah", (restored?.layers?.firstOrNull() as? TextLayer)?.text)
  }
}
