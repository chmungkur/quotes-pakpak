package com.example.creator

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.graphics.get
import androidx.core.graphics.scale
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Pure DTO layer so Moshi serialization of sealed [DesignLayer] subtypes stays R8/ProGuard-safe
 * and backward-compatible across app updates.
 */
data class DesignProjectRecord(
  val id: String,
  val title: String,
  val status: String = ProjectStatus.DRAFT.name,
  val createdAtMs: Long,
  val updatedAtMs: Long,
  val canvasRatio: String,
  val background: CanvasBackgroundRecord,
  val showTopPakpakLogo: Boolean = false,
  val showBottomWatermark: Boolean = false,
  val thumbnailPath: String? = null,
  val layers: List<DesignLayerRecord> = emptyList(),
)

data class CanvasBackgroundRecord(
  val mode: String,
  val solidColorArgb: Long,
  val gradientStartArgb: Long,
  val gradientEndArgb: Long,
  val gradientAngleDeg: Float = 135f,
  val imageLocalPath: String? = null,
  val imageDimmerAlpha: Float = 0.28f,
  val imageBlurAmount: Float = 0f,
  val imageScale: Float = 1f,
  val imageOffsetXFraction: Float = 0f,
  val imageOffsetYFraction: Float = 0f,
  val imageRotationDeg: Float = 0f,
  val imageFilter: String = CreatorPhotoFilter.NONE.name,
  val imageBrightness: Float = 0f,
  val imageContrast: Float = 1f,
  val imageSaturation: Float = 1f,
  val imageExposure: Float = 0f,
  val imageTemperature: Float = 0f,
  val imageSharpness: Float = 0f,
  val imageVignette: Float = 0f,
  val texturePattern: String = CreatorTexture.NONE.name,
  val textureAlpha: Float = 0.22f,
)

data class DesignLayerRecord(
  val type: String, // TEXT, IMAGE, ORNAMENT
  val id: String,
  val name: String,
  val xFraction: Float,
  val yFraction: Float,
  val scale: Float,
  val rotationDeg: Float,
  val opacity: Float,
  val isLocked: Boolean,
  val isVisible: Boolean,
  // Text fields
  val text: String? = null,
  val font: String? = null,
  val fontSizeSp: Float? = null,
  val colorArgb: Long? = null,
  val isBold: Boolean? = null,
  val isItalic: Boolean? = null,
  val isUppercase: Boolean? = null,
  val alignment: String? = null,
  val lineHeightMultiplier: Float? = null,
  val letterSpacingEm: Float? = null,
  val outlineWidthPx: Float? = null,
  val outlineColorArgb: Long? = null,
  val shadowRadius: Float? = null,
  val shadowOffsetX: Float? = null,
  val shadowOffsetY: Float? = null,
  val shadowColorArgb: Long? = null,
  val backgroundColorArgb: Long? = null,
  val backgroundAlpha: Float? = null,
  val backgroundCornerRadiusDp: Float? = null,
  val widthFraction: Float? = null,
  // Image fields
  val localPath: String? = null,
  val aspectRatio: Float? = null,
  val cropLeft: Float? = null,
  val cropTop: Float? = null,
  val cropRight: Float? = null,
  val cropBottom: Float? = null,
  val cropPreset: String? = null,
  val flipHorizontal: Boolean? = null,
  val flipVertical: Boolean? = null,
  val cornerRadiusFraction: Float? = null,
  val filter: String? = null,
  val brightness: Float? = null,
  val contrast: Float? = null,
  val saturation: Float? = null,
  val exposure: Float? = null,
  val temperature: Float? = null,
  val sharpness: Float? = null,
  val vignetteAmount: Float? = null,
  val blendMode: String? = null,
  // Ornament fields
  val element: String? = null,
  val primaryColorArgb: Long? = null,
  val secondaryColorArgb: Long? = null,
  val sizeFraction: Float? = null,
)

object DesignProjectSerializer {
  private val moshi: Moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
  private val adapter: JsonAdapter<DesignProjectRecord> = moshi.adapter(DesignProjectRecord::class.java)

  fun toJson(project: DesignProject): String = adapter.toJson(project.toRecord())

  fun fromJson(json: String): DesignProject? =
    runCatching { adapter.fromJson(json)?.toDomain() }.getOrNull()

  private fun DesignProject.toRecord(): DesignProjectRecord =
    DesignProjectRecord(
      id = id,
      title = title,
      status = status.name,
      createdAtMs = createdAtMs,
      updatedAtMs = updatedAtMs,
      canvasRatio = canvasRatio.name,
      background =
        CanvasBackgroundRecord(
          mode = background.mode.name,
          solidColorArgb = background.solidColorArgb,
          gradientStartArgb = background.gradientStartArgb,
          gradientEndArgb = background.gradientEndArgb,
          gradientAngleDeg = background.gradientAngleDeg,
          imageLocalPath = background.imageLocalPath,
          imageDimmerAlpha = background.imageDimmerAlpha,
          imageBlurAmount = background.imageBlurAmount,
          imageScale = background.imageScale,
          imageOffsetXFraction = background.imageOffsetXFraction,
          imageOffsetYFraction = background.imageOffsetYFraction,
          imageRotationDeg = background.imageRotationDeg,
          imageFilter = background.imageFilter.name,
          imageBrightness = background.imageBrightness,
          imageContrast = background.imageContrast,
          imageSaturation = background.imageSaturation,
          imageExposure = background.imageExposure,
          imageTemperature = background.imageTemperature,
          imageSharpness = background.imageSharpness,
          imageVignette = background.imageVignette,
          texturePattern = background.texturePattern.name,
          textureAlpha = background.textureAlpha,
        ),
      showTopPakpakLogo = showTopPakpakLogo,
      showBottomWatermark = showBottomWatermark,
      thumbnailPath = thumbnailPath,
      layers = layers.map { it.toRecord() },
    )

  private fun DesignLayer.toRecord(): DesignLayerRecord =
    when (this) {
      is TextLayer ->
        DesignLayerRecord(
          type = "TEXT",
          id = id,
          name = name,
          xFraction = xFraction,
          yFraction = yFraction,
          scale = scale,
          rotationDeg = rotationDeg,
          opacity = opacity,
          isLocked = isLocked,
          isVisible = isVisible,
          text = text,
          font = font.name,
          fontSizeSp = fontSizeSp,
          colorArgb = colorArgb,
          isBold = isBold,
          isItalic = isItalic,
          isUppercase = isUppercase,
          alignment = alignment.name,
          lineHeightMultiplier = lineHeightMultiplier,
          letterSpacingEm = letterSpacingEm,
          outlineWidthPx = outlineWidthPx,
          outlineColorArgb = outlineColorArgb,
          shadowRadius = shadowRadius,
          shadowOffsetX = shadowOffsetX,
          shadowOffsetY = shadowOffsetY,
          shadowColorArgb = shadowColorArgb,
          backgroundColorArgb = backgroundColorArgb,
          backgroundAlpha = backgroundAlpha,
          backgroundCornerRadiusDp = backgroundCornerRadiusDp,
          widthFraction = widthFraction,
        )
      is ImageLayer ->
        DesignLayerRecord(
          type = "IMAGE",
          id = id,
          name = name,
          xFraction = xFraction,
          yFraction = yFraction,
          scale = scale,
          rotationDeg = rotationDeg,
          opacity = opacity,
          isLocked = isLocked,
          isVisible = isVisible,
          localPath = localPath,
          widthFraction = widthFraction,
          aspectRatio = aspectRatio,
          cropLeft = cropLeft,
          cropTop = cropTop,
          cropRight = cropRight,
          cropBottom = cropBottom,
          cropPreset = cropPreset.name,
          flipHorizontal = flipHorizontal,
          flipVertical = flipVertical,
          cornerRadiusFraction = cornerRadiusFraction,
          filter = filter.name,
          brightness = brightness,
          contrast = contrast,
          saturation = saturation,
          exposure = exposure,
          temperature = temperature,
          sharpness = sharpness,
          vignetteAmount = vignetteAmount,
          blendMode = blendMode.name,
        )
      is OrnamentLayer ->
        DesignLayerRecord(
          type = "ORNAMENT",
          id = id,
          name = name,
          xFraction = xFraction,
          yFraction = yFraction,
          scale = scale,
          rotationDeg = rotationDeg,
          opacity = opacity,
          isLocked = isLocked,
          isVisible = isVisible,
          element = element.name,
          primaryColorArgb = primaryColorArgb,
          secondaryColorArgb = secondaryColorArgb,
          sizeFraction = sizeFraction,
        )
    }

  private fun DesignProjectRecord.toDomain(): DesignProject =
    DesignProject(
      id = id,
      title = title,
      status = ProjectStatus.entries.firstOrNull { it.name == status } ?: ProjectStatus.DRAFT,
      createdAtMs = createdAtMs,
      updatedAtMs = updatedAtMs,
      canvasRatio = CanvasRatio.entries.firstOrNull { it.name == canvasRatio } ?: CanvasRatio.RATIO_1_1,
      background =
        CanvasBackground(
          mode = BackgroundMode.entries.firstOrNull { it.name == background.mode } ?: BackgroundMode.SOLID,
          solidColorArgb = background.solidColorArgb,
          gradientStartArgb = background.gradientStartArgb,
          gradientEndArgb = background.gradientEndArgb,
          gradientAngleDeg = background.gradientAngleDeg,
          imageLocalPath = background.imageLocalPath,
          imageDimmerAlpha = background.imageDimmerAlpha,
          imageBlurAmount = background.imageBlurAmount,
          imageScale = background.imageScale,
          imageOffsetXFraction = background.imageOffsetXFraction,
          imageOffsetYFraction = background.imageOffsetYFraction,
          imageRotationDeg = background.imageRotationDeg,
          imageFilter =
            CreatorPhotoFilter.entries.firstOrNull { it.name == background.imageFilter }
              ?: CreatorPhotoFilter.NONE,
          imageBrightness = background.imageBrightness,
          imageContrast = background.imageContrast,
          imageSaturation = background.imageSaturation,
          imageExposure = background.imageExposure,
          imageTemperature = background.imageTemperature,
          imageSharpness = background.imageSharpness,
          imageVignette = background.imageVignette,
          texturePattern =
            CreatorTexture.entries.firstOrNull { it.name == background.texturePattern }
              ?: CreatorTexture.NONE,
          textureAlpha = background.textureAlpha,
        ),
      showTopPakpakLogo = showTopPakpakLogo,
      showBottomWatermark = showBottomWatermark,
      thumbnailPath = thumbnailPath,
      layers = layers.mapNotNull { it.toDomain() },
    )

  private fun DesignLayerRecord.toDomain(): DesignLayer? =
    when (type) {
      "TEXT" ->
        TextLayer(
          id = id,
          name = name,
          xFraction = xFraction,
          yFraction = yFraction,
          scale = scale,
          rotationDeg = rotationDeg,
          opacity = opacity,
          isLocked = isLocked,
          isVisible = isVisible,
          text = text ?: "",
          font = CreatorFont.entries.firstOrNull { it.name == font } ?: CreatorFont.PLAYFAIR,
          fontSizeSp = fontSizeSp ?: 42f,
          colorArgb = colorArgb ?: 0xFFFAF6EE,
          isBold = isBold ?: false,
          isItalic = isItalic ?: false,
          isUppercase = isUppercase ?: false,
          alignment = CreatorTextAlign.entries.firstOrNull { it.name == alignment } ?: CreatorTextAlign.CENTER,
          lineHeightMultiplier = lineHeightMultiplier ?: 1.2f,
          letterSpacingEm = letterSpacingEm ?: 0f,
          outlineWidthPx = outlineWidthPx ?: 0f,
          outlineColorArgb = outlineColorArgb ?: 0xFF1C1714,
          shadowRadius = shadowRadius ?: 0f,
          shadowOffsetX = shadowOffsetX ?: 0f,
          shadowOffsetY = shadowOffsetY ?: 2f,
          shadowColorArgb = shadowColorArgb ?: 0x99000000,
          backgroundColorArgb = backgroundColorArgb,
          backgroundAlpha = backgroundAlpha ?: 0.72f,
          backgroundCornerRadiusDp = backgroundCornerRadiusDp ?: 16f,
          widthFraction = widthFraction ?: 0.80f,
        )
      "IMAGE" ->
        localPath?.let { path ->
          ImageLayer(
            id = id,
            name = name,
            xFraction = xFraction,
            yFraction = yFraction,
            scale = scale,
            rotationDeg = rotationDeg,
            opacity = opacity,
            isLocked = isLocked,
            isVisible = isVisible,
            localPath = path,
            widthFraction = widthFraction ?: 0.56f,
            aspectRatio = aspectRatio ?: 1f,
            cropLeft = (cropLeft ?: 0f).coerceIn(0f, 0.85f),
            cropTop = (cropTop ?: 0f).coerceIn(0f, 0.85f),
            cropRight = (cropRight ?: 1f).coerceIn(0.15f, 1f),
            cropBottom = (cropBottom ?: 1f).coerceIn(0.15f, 1f),
            cropPreset =
              CropAspectPreset.entries.firstOrNull { it.name == cropPreset } ?: CropAspectPreset.FREE,
            flipHorizontal = flipHorizontal ?: false,
            flipVertical = flipVertical ?: false,
            cornerRadiusFraction = (cornerRadiusFraction ?: 0.04f).coerceIn(0f, 0.5f),
            filter = CreatorPhotoFilter.entries.firstOrNull { it.name == filter } ?: CreatorPhotoFilter.NONE,
            brightness = (brightness ?: 0f).coerceIn(-0.6f, 0.6f),
            contrast = (contrast ?: 1f).coerceIn(0.4f, 1.9f),
            saturation = (saturation ?: 1f).coerceIn(0f, 2f),
            exposure = (exposure ?: 0f).coerceIn(-1f, 1f),
            temperature = (temperature ?: 0f).coerceIn(-1f, 1f),
            sharpness = (sharpness ?: 0f).coerceIn(0f, 1f),
            vignetteAmount = (vignetteAmount ?: 0f).coerceIn(0f, 1f),
            blendMode =
              CreatorBlendMode.entries.firstOrNull { it.name == blendMode } ?: CreatorBlendMode.NORMAL,
          )
        }
      "ORNAMENT" ->
        OrnamentLayer(
          id = id,
          name = name,
          xFraction = xFraction,
          yFraction = yFraction,
          scale = scale,
          rotationDeg = rotationDeg,
          opacity = opacity,
          isLocked = isLocked,
          isVisible = isVisible,
          element =
            PakpakOrnamentElement.entries.firstOrNull { it.name == element }
              ?: PakpakOrnamentElement.SAPO_PAKPAK,
          primaryColorArgb = primaryColorArgb ?: 0xFFE3BE4B,
          secondaryColorArgb = secondaryColorArgb ?: 0xFF9E1B1E,
          sizeFraction = sizeFraction ?: 0.24f,
        )
      else -> null
    }
}

/**
 * Offline-only local repository storing private personal design works (`filesDir/design_projects`),
 * compact gallery thumbnails (`filesDir/design_thumbnails`), downsampled user gallery assets
 * (`filesDir/design_assets`), and crash-safe active draft recovery pointer (`active_design_draft.txt`).
 */
class DesignProjectsRepository(context: Context) {
  private val context: Context = context.applicationContext

  private val projectsDir: File
    get() = File(context.filesDir, "design_projects").apply { mkdirs() }

  private val thumbnailsDir: File
    get() = File(context.filesDir, "design_thumbnails").apply { mkdirs() }

  private val assetsDir: File
    get() = File(context.filesDir, "design_assets").apply { mkdirs() }

  private val activeDraftPointerFile: File
    get() = File(context.filesDir, "active_design_draft.txt")

  private val ioMutex: Mutex = sharedIoMutex

  private fun sanitizeId(id: String): String = id.replace(Regex("[^a-zA-Z0-9_-]"), "_")

  private fun writeActiveDraftPointerLocked(projectId: String) {
    val tempFile = File(context.filesDir, "active_design_draft.txt.tmp")
    tempFile.writeText(projectId)
    if (!tempFile.renameTo(activeDraftPointerFile)) {
      activeDraftPointerFile.writeText(projectId)
      tempFile.delete()
    }
  }

  suspend fun listSavedProjects(): List<SavedDesignSummary> =
    withContext(Dispatchers.IO) {
      ioMutex.withLock {
        projectsDir
          .listFiles { _, name -> name.endsWith(".json") }
          ?.mapNotNull { file ->
            runCatching { DesignProjectSerializer.fromJson(file.readText()) }
              .getOrNull()
              ?.let { proj ->
                val resolvedThumb =
                  proj.thumbnailPath?.takeIf { File(it).isFile }
                    ?: File(thumbnailsDir, "${sanitizeId(proj.id)}.png").takeIf { it.isFile }?.absolutePath
                SavedDesignSummary(
                  id = proj.id,
                  title = proj.title.ifBlank { "Tanpa Judul" },
                  status = proj.status,
                  createdAtMs = proj.createdAtMs,
                  updatedAtMs = proj.updatedAtMs,
                  ratio = proj.canvasRatio,
                  layerCount = proj.layers.size,
                  thumbnailPath = resolvedThumb,
                )
              }
          }
          ?.sortedByDescending { it.updatedAtMs }
          .orEmpty()
      }
    }

  suspend fun saveProject(
    project: DesignProject,
    generateThumbnail: Boolean = true,
    updateActiveDraftPointer: Boolean = project.status == ProjectStatus.DRAFT,
  ): Result<DesignProject> =
    withContext(Dispatchers.IO) {
      ioMutex.withLock {
        runCatching {
          saveProjectLocked(project, generateThumbnail, updateActiveDraftPointer)
        }
      }
    }

  private fun saveProjectLocked(
    project: DesignProject,
    generateThumbnail: Boolean,
    updateActiveDraftPointer: Boolean,
  ): DesignProject {
    val safeId = sanitizeId(project.id)
    var thumbPath = project.thumbnailPath
    if (generateThumbnail) {
      val renderedThumb = DesignCanvasRenderer.renderProjectBitmap(context, project, requestedScale = 0.28f)
      try {
        val thumbFile = File(thumbnailsDir, "$safeId.png")
        val thumbTmp = File(thumbnailsDir, "$safeId.png.tmp")
        FileOutputStream(thumbTmp).use { out ->
          renderedThumb.compress(Bitmap.CompressFormat.PNG, 90, out)
        }
        if (!thumbTmp.renameTo(thumbFile)) {
          FileOutputStream(thumbFile).use { out ->
            renderedThumb.compress(Bitmap.CompressFormat.PNG, 90, out)
          }
          thumbTmp.delete()
        }
        thumbPath = thumbFile.absolutePath
      } finally {
        if (!renderedThumb.isRecycled) renderedThumb.recycle()
      }
    }

    val updated =
      project.copy(
        updatedAtMs = System.currentTimeMillis(),
        thumbnailPath = thumbPath,
      )
    val outFile = File(projectsDir, "$safeId.json")
    val tempFile = File(projectsDir, "$safeId.json.tmp")
    val jsonText = DesignProjectSerializer.toJson(updated)
    tempFile.writeText(jsonText)
    if (!tempFile.renameTo(outFile)) {
      outFile.writeText(jsonText)
      tempFile.delete()
    }

    if (updateActiveDraftPointer && updated.status == ProjectStatus.DRAFT) {
      writeActiveDraftPointerLocked(updated.id)
    } else if (updated.status == ProjectStatus.COMPLETED) {
      val currentPointer = runCatching { activeDraftPointerFile.readText().trim() }.getOrNull()
      if (currentPointer != null && sanitizeId(currentPointer) == safeId && activeDraftPointerFile.exists()) {
        activeDraftPointerFile.delete()
      }
    }
    return updated
  }

  private fun loadProjectLocked(projectId: String): DesignProject? {
    val safeId = sanitizeId(projectId)
    val file = File(projectsDir, "$safeId.json")
    if (!file.isFile) return null
    return runCatching { DesignProjectSerializer.fromJson(file.readText()) }.getOrNull()
  }

  suspend fun loadProject(projectId: String): DesignProject? =
    withContext(Dispatchers.IO) {
      ioMutex.withLock { loadProjectLocked(projectId) }
    }

  suspend fun loadRecoverableDraft(): DesignProject? =
    withContext(Dispatchers.IO) {
      ioMutex.withLock {
        if (!activeDraftPointerFile.isFile) return@withLock null
        val draftId = runCatching { activeDraftPointerFile.readText().trim() }.getOrNull().orEmpty()
        if (draftId.isBlank()) return@withLock null
        val loaded = loadProjectLocked(draftId) ?: return@withLock null
        if (loaded.status == ProjectStatus.DRAFT) loaded else null
      }
    }

  suspend fun clearActiveDraftPointer() =
    withContext(Dispatchers.IO) {
      ioMutex.withLock {
        if (activeDraftPointerFile.exists()) {
          runCatching { activeDraftPointerFile.delete() }
        }
      }
    }

  suspend fun duplicateProject(projectId: String): Result<DesignProject> =
    withContext(Dispatchers.IO) {
      ioMutex.withLock {
        runCatching {
          val source = loadProjectLocked(projectId) ?: throw IllegalStateException("Karya tidak ditemukan.")
          val now = System.currentTimeMillis()
          val copy =
            source.copy(
              id = UUID.randomUUID().toString(),
              title = "${source.title.ifBlank { "Karya Pakpak" }} (Salinan)",
              createdAtMs = now,
              updatedAtMs = now,
              thumbnailPath = null,
            )
          saveProjectLocked(copy, generateThumbnail = true, updateActiveDraftPointer = false)
        }
      }
    }

  suspend fun deleteProject(projectId: String): Result<Unit> =
    withContext(Dispatchers.IO) {
      ioMutex.withLock {
        runCatching {
          val safeId = sanitizeId(projectId)
          val file = File(projectsDir, "$safeId.json")
          if (file.exists()) file.delete()

          val thumbFile = File(thumbnailsDir, "$safeId.png")
          if (thumbFile.exists()) thumbFile.delete()

          val activeId = runCatching { activeDraftPointerFile.readText().trim() }.getOrNull()
          if (activeId != null && sanitizeId(activeId) == safeId && activeDraftPointerFile.exists()) {
            activeDraftPointerFile.delete()
          }

          cleanupOrphanedAssetsLocked(minAgeMs = 0L)
          Unit
        }
      }
    }

  suspend fun cleanupOrphanedAssetsIfIdle(minAgeMs: Long = 0L) =
    withContext(Dispatchers.IO) {
      ioMutex.withLock {
        runCatching { cleanupOrphanedAssetsLocked(minAgeMs = minAgeMs) }
      }
    }

  private fun cleanupOrphanedAssetsLocked(minAgeMs: Long) {
    val referencedPaths =
      projectsDir
        .listFiles { _, name -> name.endsWith(".json") }
        ?.flatMap { jsonFile ->
          val proj = runCatching { DesignProjectSerializer.fromJson(jsonFile.readText()) }.getOrNull()
          if (proj == null) emptyList()
          else {
            buildList {
              proj.background.imageLocalPath?.let { add(it) }
              proj.layers.filterIsInstance<ImageLayer>().forEach { add(it.localPath) }
            }
          }
        }
        ?.toSet()
        .orEmpty()

    val now = System.currentTimeMillis()
    assetsDir.listFiles()?.forEach { asset ->
      if (asset.isFile && asset.absolutePath !in referencedPaths) {
        if (minAgeMs <= 0L || (now - asset.lastModified()) >= minAgeMs) {
          runCatching { asset.delete() }
        }
      }
    }
  }

  private fun hasAnyTransparentPixel(bitmap: Bitmap): Boolean {
    if (!bitmap.hasAlpha()) return false
    val w = bitmap.width
    val h = bitmap.height
    if (w <= 0 || h <= 0) return false
    val stepX = (w / 24).coerceAtLeast(1)
    val stepY = (h / 24).coerceAtLeast(1)
    var y = 0
    while (y < h) {
      var x = 0
      while (x < w) {
        if ((bitmap[x, y] ushr 24) < 250) {
          return true
        }
        x += stepX
      }
      y += stepY
    }
    return false
  }

  data class ImportedImageResult(
    val localPath: String,
    val aspectRatio: Float,
  )

  suspend fun importPickedPhoto(uri: Uri, maxDimPx: Int = 1600): Result<ImportedImageResult> =
    withContext(Dispatchers.IO) {
      runCatching {
        val resolver = context.contentResolver
        val exifOrientation = DesignCanvasRenderer.readExifOrientation(resolver, uri)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val rawW = bounds.outWidth
        val rawH = bounds.outHeight
        if (rawW <= 0 || rawH <= 0) {
          throw IllegalStateException("Foto tidak dapat dibaca.")
        }
        var sample = 1
        while (rawW / (sample * 2) >= maxDimPx || rawH / (sample * 2) >= maxDimPx) {
          sample *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        val rawDecoded =
          resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOpts) }
            ?: throw IllegalStateException("Gagal memuat gambar.")
        val decoded = DesignCanvasRenderer.applyExifOrientation(rawDecoded, exifOrientation)

        val result =
          try {
            val scale = minOf(1f, maxDimPx.toFloat() / maxOf(decoded.width, decoded.height).toFloat())
            val outW = (decoded.width * scale).toInt().coerceAtLeast(1)
            val outH = (decoded.height * scale).toInt().coerceAtLeast(1)
            val finalBmp =
              if (scale < 0.99f) decoded.scale(outW, outH, true) else decoded
            try {
              val keepAlphaPng = hasAnyTransparentPixel(finalBmp)
              val ext = if (keepAlphaPng) "png" else "jpg"
              val destFile = File(assetsDir, "img_${UUID.randomUUID()}.$ext")
              FileOutputStream(destFile).use { out ->
                if (keepAlphaPng) {
                  finalBmp.compress(Bitmap.CompressFormat.PNG, 100, out)
                } else {
                  finalBmp.compress(Bitmap.CompressFormat.JPEG, 92, out)
                }
              }
              ImportedImageResult(
                localPath = destFile.absolutePath,
                aspectRatio = (finalBmp.width.toFloat() / finalBmp.height.toFloat()).coerceIn(0.25f, 4f),
              )
            } finally {
              if (finalBmp !== decoded && !finalBmp.isRecycled) finalBmp.recycle()
            }
          } finally {
            if (!decoded.isRecycled) decoded.recycle()
          }
        result
      }
    }

  companion object {
    private val sharedIoMutex = Mutex()

    @SuppressLint("StaticFieldLeak")
    @Volatile
    private var instance: DesignProjectsRepository? = null

    fun getInstance(context: Context): DesignProjectsRepository {
      return instance
        ?: synchronized(this) {
          instance ?: DesignProjectsRepository(context.applicationContext).also { instance = it }
        }
    }
  }
}
