package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.media.ExifInterface
import androidx.test.core.app.ApplicationProvider
import com.example.creator.BackgroundMode
import com.example.creator.CanvasBackground
import com.example.creator.CanvasRatio
import com.example.creator.ColorPaletteGroup
import com.example.creator.CreatorBlendMode
import com.example.creator.CreatorFont
import com.example.creator.CreatorPalette
import com.example.creator.CreatorPhotoFilter
import com.example.creator.CreatorTextAlign
import com.example.creator.CreatorTexture
import com.example.creator.CropAspectPreset
import com.example.creator.DesignCanvasRenderer
import com.example.creator.DesignHistoryManager
import com.example.creator.DesignProject
import com.example.creator.DesignProjectOps
import com.example.creator.DesignProjectSerializer
import com.example.creator.DesignProjectsRepository
import com.example.creator.ExportFormat
import com.example.creator.ExportResolution
import com.example.creator.FontStyleGroup
import com.example.creator.ImageLayer
import com.example.creator.LayerHorizontalAlign
import com.example.creator.LayerVerticalAlign
import com.example.creator.OrnamentCategory
import com.example.creator.OrnamentLayer
import com.example.creator.PakpakOrnamentElement
import com.example.creator.ProjectStatus
import com.example.creator.TextLayer
import com.example.poster.PosterBitmapRenderer
import com.example.poster.PosterRenderConfig
import com.example.poster.PosterTemplate
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DesignCreatorEngineTest {

  private fun appContext(): Context = ApplicationProvider.getApplicationContext()

  @Test
  fun `canvas ratios and export resolutions Standar Tinggi Ultra guard against OOM`() {
    assertEquals(
      listOf("1:1", "4:5", "9:16", "16:9"),
      CanvasRatio.entries.map { it.shortLabel },
    )
    assertEquals(listOf("Standar", "Tinggi", "Ultra"), ExportResolution.entries.map { it.label })
    ExportResolution.entries.forEach { res ->
      CanvasRatio.entries.forEach { ratio ->
        val safeScale = DesignCanvasRenderer.computeSafeExportScale(ratio, res.scaleMultiplier)
        val totalPixels = (ratio.widthPx * safeScale) * (ratio.heightPx * safeScale)
        assertTrue("Pixel budget exceeded for $ratio x $res: $totalPixels", totalPixels <= 4_810_000f)
      }
    }
  }

  @Test
  fun `font catalog covers all 8 styles and color palettes cover 7 groups plus combos`() {
    assertEquals(12, CreatorFont.entries.size)
    assertEquals(FontStyleGroup.entries.toSet(), CreatorFont.entries.map { it.styleGroup }.toSet())
    assertEquals(ColorPaletteGroup.entries.toSet(), CreatorPalette.groupedColors.keys)
    assertTrue(CreatorPalette.colorCombinations.size >= 8)
  }

  @Test
  fun `pakpak ornament catalog contains authentic Pakpak elements and official logo without Batak Toba mislabeling`() {
    val pakpakItems = PakpakOrnamentElement.entries.filter { it.category == OrnamentCategory.PAKPAK }
    assertTrue(pakpakItems.size >= 7)
    assertTrue(pakpakItems.contains(PakpakOrnamentElement.LOGO_QUOTES_PAKPAK))
    PakpakOrnamentElement.entries.forEach { elem ->
      val lower = elem.label.lowercase()
      assertFalse("Unexpected Batak Toba motif claim: ${elem.label}", lower.contains("toba") || lower.contains("gorga"))
    }
  }

  @Test
  fun `new blank design starts completely empty and history supports undo redo reset`() {
    val initial = DesignProject(title = "Awal")
    assertTrue(initial.layers.isEmpty())
    assertFalse(initial.showTopPakpakLogo)
    assertFalse(initial.showBottomWatermark)
    assertEquals(4, DesignProject.defaultStarterLayers().size)

    val history = DesignHistoryManager(initial)
    assertFalse(history.canUndo)
    assertFalse(history.canRedo)

    val addedText = TextLayer(id = "text_2", text = "Horas & Njuah-njuah", font = CreatorFont.CINZEL)
    history.commit(DesignProjectOps.addLayer(history.current, addedText))
    assertTrue(history.canUndo)
    assertFalse(history.canRedo)
    assertEquals(1, history.current.layers.size)

    // Continuous drag snapshot groups multiple delta updates into a single Undo step
    history.pushUndoSnapshot()
    history.commit(
      DesignProjectOps.updateLayer(history.current, "text_2") { it.copyTransform(xFraction = 0.65f, yFraction = 0.30f) },
      recordUndo = false,
    )
    history.commit(
      DesignProjectOps.updateLayer(history.current, "text_2") { it.copyTransform(xFraction = 0.72f, yFraction = 0.25f) },
      recordUndo = false,
    )
    assertEquals(0.72f, history.current.layers.last().xFraction, 0.001f)

    val undoneDrag = history.undo()
    assertNotNull(undoneDrag)
    assertEquals(0.5f, undoneDrag!!.layers.last().xFraction, 0.001f)
    assertTrue(history.canRedo)

    val redoneDrag = history.redo()
    assertNotNull(redoneDrag)
    assertEquals(0.72f, redoneDrag!!.layers.last().xFraction, 0.001f)

    val reset = history.resetAll(DesignProject())
    assertFalse(history.canUndo)
    assertFalse(history.canRedo)
    assertEquals(0, reset.layers.size)
  }

  @Test
  fun `layer operations handle forward, backward, lock, visibility, duplicate, and delete`() {
    val l1 = TextLayer(id = "l1", name = "Teks 1", text = "Satu")
    val l2 = OrnamentLayer(id = "l2", name = "Sapo", element = PakpakOrnamentElement.SAPO_PAKPAK)
    val l3 = ImageLayer(id = "l3", name = "Foto 1", localPath = "/tmp/sample.png")
    var project = DesignProject(layers = listOf(l1, l2, l3))

    project = DesignProjectOps.sendBackward(project, "l3")
    assertEquals(listOf("l1", "l3", "l2"), project.layers.map { it.id })

    project = DesignProjectOps.bringForward(project, "l3")
    assertEquals(listOf("l1", "l2", "l3"), project.layers.map { it.id })

    project = DesignProjectOps.toggleLock(project, "l1")
    assertTrue(project.layers.first { it.id == "l1" }.isLocked)

    project = DesignProjectOps.toggleVisibility(project, "l2")
    assertFalse(project.layers.first { it.id == "l2" }.isVisible)

    val (withDup, dupId) = DesignProjectOps.duplicateLayer(project, "l1")
    assertNotNull(dupId)
    assertEquals(4, withDup.layers.size)
    assertFalse(withDup.layers.first { it.id == dupId }.isLocked)

    val afterDelete = DesignProjectOps.deleteLayer(withDup, dupId!!)
    assertEquals(3, afterDelete.layers.size)

    val renamed = DesignProjectOps.renameLayer(afterDelete, "l1", "Kutipan Utama")
    assertEquals("Kutipan Utama", renamed.layers.first { it.id == "l1" }.name)

    val aligned = DesignProjectOps.alignLayer(renamed, "l1", LayerHorizontalAlign.LEFT, LayerVerticalAlign.BOTTOM)
    val alignedL1 = aligned.layers.first { it.id == "l1" }
    assertEquals(0.22f, alignedL1.xFraction, 0.001f)
    assertEquals(0.80f, alignedL1.yFraction, 0.001f)

    val croppedSquare = DesignProjectOps.applyCropPreset(l3.copy(aspectRatio = 1.6f), CropAspectPreset.SQUARE)
    assertEquals(CropAspectPreset.SQUARE, croppedSquare.cropPreset)
    assertTrue(croppedSquare.cropLeft > 0f && croppedSquare.cropRight < 1f)
    assertEquals(0f, croppedSquare.cropTop, 0.001f)
    assertEquals(1f, croppedSquare.cropBottom, 0.001f)
  }

  @Test
  fun `moshi offline serializer preserves all layer types, status, letterSpacing, pakpak characters, and background`() {
    val original =
      DesignProject(
        id = "proj_test_001",
        title = "Karya Ulang Tahun Pakpak",
        status = ProjectStatus.COMPLETED,
        canvasRatio = CanvasRatio.RATIO_4_5,
        showTopPakpakLogo = false,
        thumbnailPath = "/data/user/0/app/files/thumb.png",
        background =
          CanvasBackground(
            mode = BackgroundMode.IMAGE,
            solidColorArgb = 0xFF9E1B1E,
            imageLocalPath = "/data/user/0/app/files/bg.png",
            imageDimmerAlpha = 0.42f,
            imageBlurAmount = 0.25f,
            imageFilter = CreatorPhotoFilter.WARM,
          ),
        layers =
          listOf(
            ImageLayer(
              id = "img_1",
              localPath = "/data/user/0/app/files/photo.png",
              widthFraction = 0.60f,
              cropLeft = 0.1f,
              cropTop = 0.05f,
              cropRight = 0.9f,
              cropBottom = 0.95f,
              cornerRadiusFraction = 0.15f,
              filter = CreatorPhotoFilter.SEPIA,
            ),
            OrnamentLayer(
              id = "orn_1",
              element = PakpakOrnamentElement.LOGO_QUOTES_PAKPAK,
              primaryColorArgb = 0xFF9E1B1E,
              secondaryColorArgb = 0xFFE3BE4B,
              sizeFraction = 0.40f,
            ),
            TextLayer(
              id = "txt_1",
              text = "Njuah-njuah mo kita karina!\nTaba-taba i kuta & perantauan — é.",
              font = CreatorFont.DANCING_SCRIPT,
              fontSizeSp = 48f,
              colorArgb = 0xFFFAF6EE,
              isBold = true,
              isItalic = true,
              alignment = CreatorTextAlign.LEFT,
              lineHeightMultiplier = 1.35f,
              letterSpacingEm = 0.12f,
              outlineWidthPx = 4f,
              outlineColorArgb = 0xFF1C1714,
              backgroundColorArgb = 0xFF9E1B1E,
              backgroundAlpha = 0.8f,
            ),
          ),
      )

    val json = DesignProjectSerializer.toJson(original)
    val decoded = requireNotNull(DesignProjectSerializer.fromJson(json))
    assertEquals(original.id, decoded.id)
    assertEquals(original.title, decoded.title)
    assertEquals(ProjectStatus.COMPLETED, decoded.status)
    assertEquals(original.thumbnailPath, decoded.thumbnailPath)
    assertEquals(original.canvasRatio, decoded.canvasRatio)
    assertFalse(decoded.showTopPakpakLogo)
    assertEquals(original.background, decoded.background)
    assertEquals(original.layers.size, decoded.layers.size)
    assertEquals(original.layers, decoded.layers)
  }

  @Test
  fun `offline repository auto-draft recovery avoids duplicates, separates status, and safely garbage-collects shared assets`() =
    runTest {
      val ctx = appContext()
      val repo = DesignProjectsRepository(ctx)
      val assetsDir = File(ctx.filesDir, "design_assets").apply { mkdirs() }
      val sharedPhoto = File(assetsDir, "shared_test_asset.png")
      val srcBmp = Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.RED) }
      FileOutputStream(sharedPhoto).use { out -> srcBmp.compress(Bitmap.CompressFormat.PNG, 100, out) }
      srcBmp.recycle()

      // 1. Save draft & auto-update same draft ID without duplicating
      val draft1 =
        DesignProject(
          id = "draft_auto_01",
          title = "Draft Sedang Dikerjakan",
          status = ProjectStatus.DRAFT,
          canvasRatio = CanvasRatio.RATIO_9_16,
          layers = listOf(ImageLayer(id = "img_shared", localPath = sharedPhoto.absolutePath)),
        )
      assertTrue(repo.saveProject(draft1).isSuccess)
      assertTrue(repo.saveProject(draft1.copy(title = "Draft Diperbarui")).isSuccess)

      val recovered = repo.loadRecoverableDraft()
      assertNotNull(recovered)
      assertEquals("draft_auto_01", recovered!!.id)
      assertEquals("Draft Diperbarui", recovered.title)
      assertEquals(1, repo.listSavedProjects().count { it.id == "draft_auto_01" })

      // 2. Duplicate work & verify asset is shared cleanly across deletion of original
      val dupCopy = repo.duplicateProject("draft_auto_01").getOrThrow()
      assertNotEquals(draft1.id, dupCopy.id)
      assertTrue(File(dupCopy.thumbnailPath!!).isFile)

      // Mark duplicate as COMPLETED
      val completed = repo.saveProject(dupCopy.copy(status = ProjectStatus.COMPLETED)).getOrThrow()
      assertEquals(ProjectStatus.COMPLETED, completed.status)

      // Deleting original draft removes draft + thumbnail, but KEEPS sharedPhoto because completed work uses it!
      assertTrue(repo.deleteProject("draft_auto_01").isSuccess)
      assertNull(repo.loadProject("draft_auto_01"))
      assertTrue("Shared asset must remain while duplicate still references it", sharedPhoto.exists())

      // Deleting the last remaining work removes both work & now-orphaned sharedPhoto
      assertTrue(repo.deleteProject(completed.id).isSuccess)
      assertNull(repo.loadProject(completed.id))
      assertFalse("Orphaned asset should be cleaned up once no projects reference it", sharedPhoto.exists())
    }

  @Test
  fun `all 15 poster templates and custom creator render non-empty PNG bitmaps with top logo toggle`() {
    val ctx = appContext()
    assertEquals(15, PosterTemplate.entries.size)

    PosterTemplate.entries.forEach { tpl ->
      val cfg =
        PosterRenderConfig(
          pakpakText = "Njuah-njuah mo kita karina",
          indonesianTranslation = "Semoga kita selalu diberkati",
          categoryLabel = tpl.label,
          template = tpl,
          textColor = tpl.defaultTextColor,
          fontOption = tpl.defaultFont,
          ornamentStyle = tpl.defaultOrnament,
          layoutStyle = tpl.defaultLayout,
          showTopLogo = true,
        )
      val bmp = PosterBitmapRenderer.renderPosterBitmap(ctx, cfg, scaleFactor = 0.22f)
      assertTrue("Template $tpl width invalid", bmp.width > 100)
      assertTrue("Template $tpl height invalid", bmp.height > 100)
      bmp.recycle()
    }

    val configWithLogo =
      PosterRenderConfig(
        pakpakText = "Njuah-njuah mo kita karina",
        indonesianTranslation = "Semoga kita selalu diberkati",
        categoryLabel = "Budaya Pakpak",
        showTopLogo = true,
      )
    val configWithoutLogo = configWithLogo.copy(showTopLogo = false)

    val bmpWithLogo = PosterBitmapRenderer.renderPosterBitmap(ctx, configWithLogo, scaleFactor = 0.25f)
    val bmpWithoutLogo = PosterBitmapRenderer.renderPosterBitmap(ctx, configWithoutLogo, scaleFactor = 0.25f)
    val topScanEndY = (bmpWithLogo.height * 0.35f).toInt()
    val topSampleDiffers =
      (0 until topScanEndY step 2).any { y ->
        (0 until bmpWithLogo.width step 2).any { x ->
          bmpWithLogo.getPixel(x, y) != bmpWithoutLogo.getPixel(x, y)
        }
      }
    assertTrue("Top logo toggle should alter rendered poster pixels", topSampleDiffers)
    bmpWithLogo.recycle()
    bmpWithoutLogo.recycle()

    val samplePhoto = File(ctx.cacheDir, "unit_test_photo.png")
    val srcBmp = Bitmap.createBitmap(120, 90, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.rgb(158, 27, 30)) }
    FileOutputStream(samplePhoto).use { out -> srcBmp.compress(Bitmap.CompressFormat.PNG, 100, out) }
    srcBmp.recycle()

    CanvasRatio.entries.forEach { ratio ->
      val creatorProject =
        DesignProject(
          canvasRatio = ratio,
          showTopPakpakLogo = true,
          showBottomWatermark = true,
          background =
            CanvasBackground(
              mode = BackgroundMode.GRADIENT,
              texturePattern = CreatorTexture.OLES_WEAVE,
              textureAlpha = 0.25f,
            ),
          layers =
            DesignProject.defaultStarterLayers() +
              OrnamentLayer(element = PakpakOrnamentElement.LOGO_QUOTES_PAKPAK) +
              ImageLayer(
                localPath = samplePhoto.absolutePath,
                xFraction = 0.5f,
                yFraction = 0.35f,
                cropLeft = 0.1f,
                cropTop = 0.1f,
                cropRight = 0.9f,
                cropBottom = 0.9f,
                flipHorizontal = true,
                brightness = 0.1f,
                contrast = 1.15f,
                saturation = 1.2f,
                exposure = 0.05f,
                temperature = 0.1f,
                sharpness = 0.4f,
                vignetteAmount = 0.35f,
                blendMode = CreatorBlendMode.MULTIPLY,
              ),
        )
      val outBmp = DesignCanvasRenderer.renderProjectBitmap(ctx, creatorProject, requestedScale = 0.3f)
      assertTrue(outBmp.width >= 240 && outBmp.height >= 240)
      val pngBytes = ByteArrayOutputStream().apply { outBmp.compress(Bitmap.CompressFormat.PNG, 100, this) }.toByteArray()
      val jpgBytes = ByteArrayOutputStream().apply { outBmp.compress(Bitmap.CompressFormat.JPEG, 95, this) }.toByteArray()
      assertTrue("PNG export should produce non-trivial image bytes", pngBytes.size > 500)
      assertTrue("JPG export should produce non-trivial image bytes", jpgBytes.size > 400)
      outBmp.recycle()
    }
    samplePhoto.delete()
  }

  @Test
  fun `posterConfig converts cleanly to editable multi-layer project`() {
    val cfg =
      PosterRenderConfig(
        pakpakText = "Njuah-njuah mo kita karina",
        indonesianTranslation = "Salam sejahtera untuk kita semua",
        categoryLabel = "Quotes Pakpak",
        template = PosterTemplate.BUDAYA_PAKPAK,
        showTopLogo = true,
        showAppLogo = true,
      )
    val converted = DesignCanvasRenderer.fromPosterConfig(cfg)
    assertTrue(converted.showTopPakpakLogo)
    assertTrue(converted.showBottomWatermark)
    assertTrue(converted.layers.any { it is TextLayer && it.text.contains(cfg.pakpakText) })
    assertTrue(converted.layers.any { it is OrnamentLayer })
    assertEquals(ExportFormat.PNG.mimeType, "image/png")
    assertEquals(ExportFormat.JPG.mimeType, "image/jpeg")
  }

  @Test
  fun `measureTextLayerBoxLocal reflects left and right alignments accurately`() {
    val ctx = appContext()
    val shortLeft =
      TextLayer(
        text = "Horas",
        fontSizeSp = 36f,
        widthFraction = 0.85f,
        alignment = CreatorTextAlign.LEFT,
      )
    val shortRight = shortLeft.copy(alignment = CreatorTextAlign.RIGHT)

    val leftRect = DesignCanvasRenderer.measureTextLayerBoxLocal(ctx, shortLeft, canvasWidth = 1080, s = 1f)
    val rightRect = DesignCanvasRenderer.measureTextLayerBoxLocal(ctx, shortRight, canvasWidth = 1080, s = 1f)

    assertTrue("Left-aligned box should extend left of center", leftRect.centerX() < rightRect.centerX())
    assertTrue("Measured box width and height must be positive", leftRect.width() > 40f && leftRect.height() > 20f)
  }

  @Test
  fun `applyExifOrientation rotates portrait 90-deg bitmap cleanly and disposes source`() {
    val src = Bitmap.createBitmap(120, 60, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.BLUE) }
    val rotated = DesignCanvasRenderer.applyExifOrientation(src, ExifInterface.ORIENTATION_ROTATE_90)
    try {
      assertTrue("Original bitmap should be recycled after rotation", src.isRecycled)
      assertFalse(rotated.isRecycled)
      assertEquals(60, rotated.width)
      assertEquals(120, rotated.height)
    } finally {
      if (!rotated.isRecycled) rotated.recycle()
    }
  }
}
