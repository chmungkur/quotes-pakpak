package com.example.creator

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.ExifInterface
import android.net.Uri
import android.text.StaticLayout
import android.text.TextPaint
import android.util.Log
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import androidx.core.graphics.toColorInt
import androidx.core.graphics.withSave
import androidx.core.graphics.withTranslation
import com.example.BuildConfig
import com.example.R
import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.poster.PosterBitmapRenderer
import com.example.poster.PosterFontOption
import com.example.poster.PosterFormat
import com.example.poster.PosterLanguageMode
import com.example.poster.PosterLayoutStyle
import com.example.poster.PosterOrnamentStyle
import com.example.poster.PosterRenderConfig
import com.example.poster.PosterTemplate
import com.example.poster.PosterTextAlignment
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

object DesignCanvasRenderer {

  private const val MAX_EXPORT_PIXELS = 4_800_000f
  private val fontCache = ConcurrentHashMap<Int, Typeface>()
  private val styledFontCache = ConcurrentHashMap<Long, Typeface>()

  fun computeSafeExportScale(ratio: CanvasRatio, requestedScale: Float): Float {
    val rawPixels = (ratio.widthPx * requestedScale) * (ratio.heightPx * requestedScale)
    if (rawPixels <= MAX_EXPORT_PIXELS) return requestedScale
    val clampFactor = sqrt(MAX_EXPORT_PIXELS / (ratio.widthPx.toFloat() * ratio.heightPx.toFloat()))
    return clampFactor.coerceAtMost(requestedScale)
  }

  fun renderProjectBitmap(
    context: Context,
    project: DesignProject,
    requestedScale: Float = 1.0f,
  ): Bitmap {
    val safeScale = computeSafeExportScale(project.canvasRatio, requestedScale)
    val width = max(240, (project.canvasRatio.widthPx * safeScale).roundToInt())
    val height = max(240, (project.canvasRatio.heightPx * safeScale).roundToInt())
    val s = width.toFloat() / project.canvasRatio.widthPx.toFloat()

    val bitmap = createBitmap(width, height)
    val canvas = Canvas(bitmap)

    // 1. Background
    drawBackground(context, canvas, project.background, width, height)

    // 1b. Optional procedural offline texture overlay
    drawTextureOverlay(canvas, project.background.texturePattern, project.background.textureAlpha, width, height, s)

    // 2. Layers in bottom-to-top Z-order
    project.layers.forEach { layer ->
      if (!layer.isVisible) return@forEach
      val cx = layer.xFraction * width
      val cy = layer.yFraction * height
      canvas.withSave {
        translate(cx, cy)
        rotate(layer.rotationDeg)
        scale(layer.scale, layer.scale)
        when (layer) {
          is ImageLayer -> drawImageLayer(canvas, layer, width, s)
          is OrnamentLayer -> drawOrnamentLayer(context, canvas, layer, width, height, s)
          is TextLayer -> drawTextLayer(context, canvas, layer, width, s)
        }
      }
    }

    // 3. Optional Top QUOTES PAKPAK crest logo
    if (project.showTopPakpakLogo) {
      drawTopLogoLockup(context, canvas, width, height, s)
    }

    // 4. Optional Bottom QUOTES PAKPAK watermark
    if (project.showBottomWatermark) {
      drawBottomWatermarkLockup(context, canvas, project.background, width, height, s)
    }

    return bitmap
  }

  fun drawTopLogoLockup(
    context: Context,
    canvas: Canvas,
    width: Int,
    height: Int,
    s: Float,
    cachedEmblem: Bitmap? = null,
  ) {
    val logoDia = min(width, height) * 0.068f
    val centerY = 34f * s + logoDia / 2f
    if (cachedEmblem != null && !cachedEmblem.isRecycled) {
      val radius = logoDia / 2f
      val cx = width / 2f
      val clipPath = Path().apply { addCircle(cx, centerY, radius, Path.Direction.CW) }
      val dstRect = RectF(cx - radius, centerY - radius, cx + radius, centerY + radius)
      canvas.withSave {
        clipPath(clipPath)
        drawBitmap(cachedEmblem, null, dstRect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
      }
      canvas.drawCircle(
        cx,
        centerY,
        radius,
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = "#E3BE4B".toColorInt()
          style = Paint.Style.STROKE
          strokeWidth = max(1.5f, 2.5f * s)
        },
      )
    } else {
      PosterBitmapRenderer.drawCircularEmblem(
        context = context,
        canvas = canvas,
        resId = R.drawable.ic_pakpak_emblem,
        centerX = width / 2f,
        centerY = centerY,
        diameter = logoDia,
        borderColor = "#E3BE4B".toColorInt(),
        borderWidth = max(1.5f, 2.5f * s),
      )
    }
    val sansTypeface = loadFont(context, R.font.cinzel, Typeface.SERIF)
    val labelPaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = "#E3BE4B".toColorInt()
        textSize = max(10f, 18f * s)
        typeface = sansTypeface
        letterSpacing = 0.2f
        textAlign = Paint.Align.CENTER
        setShadowLayer(4f * s, 0f, 1.5f * s, Color.argb(140, 0, 0, 0))
      }
    canvas.drawText("QUOTES PAKPAK", width / 2f, centerY + logoDia / 2f + 22f * s, labelPaint)
  }

  fun drawBottomWatermarkLockup(
    context: Context,
    canvas: Canvas,
    bg: CanvasBackground,
    width: Int,
    height: Int,
    s: Float,
  ) {
    val isLightSolid =
      bg.mode == BackgroundMode.SOLID && Color.luminance(bg.solidColorArgb.toInt()) > 0.62f
    val wmColor = if (isLightSolid) "#9E1B1E".toColorInt() else "#E3BE4B".toColorInt()
    val cinzelTypeface = loadFont(context, R.font.cinzel, Typeface.SERIF)
    val paint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = wmColor
        textSize = max(10f, 20f * s)
        typeface = cinzelTypeface
        letterSpacing = 0.22f
        textAlign = Paint.Align.CENTER
        if (!isLightSolid) {
          setShadowLayer(3f * s, 0f, 1f * s, Color.argb(130, 0, 0, 0))
        }
      }
    canvas.drawText("QUOTES PAKPAK", width / 2f, height - 34f * s, paint)
  }

  fun drawBackground(
    context: Context,
    canvas: Canvas,
    bg: CanvasBackground,
    width: Int,
    height: Int,
    cachedBitmap: Bitmap? = null,
    preProcessed: Boolean = false,
  ) {
    when (bg.mode) {
      BackgroundMode.SOLID -> {
        canvas.drawColor(bg.solidColorArgb.toInt())
      }
      BackgroundMode.GRADIENT -> {
        val rad = bg.gradientAngleDeg * (PI / 180.0)
        val dx = (cos(rad) * width * 0.5).toFloat()
        val dy = (sin(rad) * height * 0.5).toFloat()
        val cx = width / 2f
        val cy = height / 2f
        val paint =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader =
              LinearGradient(
                cx - dx,
                cy - dy,
                cx + dx,
                cy + dy,
                bg.gradientStartArgb.toInt(),
                bg.gradientEndArgb.toInt(),
                Shader.TileMode.CLAMP,
              )
          }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
      }
      BackgroundMode.IMAGE -> {
        val ownsDecoded = cachedBitmap == null || cachedBitmap.isRecycled
        val decoded =
          if (!ownsDecoded) cachedBitmap
          else bg.imageLocalPath?.let { decodeSampledFile(it, width, height) }
        if (decoded != null && !decoded.isRecycled) {
          var blurredBmp: Bitmap? = null
          var sharpenedBmp: Bitmap? = null
          try {
            val baseBmp =
              if (!preProcessed && bg.imageSharpness > 0.05f) {
                val sharp = applySharpen(decoded, bg.imageSharpness)
                if (sharp !== decoded) sharpenedBmp = sharp
                sharp
              } else {
                decoded
              }
            val renderBmp =
              if (!preProcessed && bg.imageBlurAmount > 0.03f) {
                val blurred = applyFastBlur(baseBmp, bg.imageBlurAmount)
                if (blurred !== baseBmp) blurredBmp = blurred
                blurred
              } else {
                baseBmp
              }
            val scale =
              max(width.toFloat() / renderBmp.width, height.toFloat() / renderBmp.height) *
                bg.imageScale.coerceIn(1f, 3.0f)
            val drawW = renderBmp.width * scale
            val drawH = renderBmp.height * scale
            val offsetX = bg.imageOffsetXFraction.coerceIn(-0.45f, 0.45f) * width
            val offsetY = bg.imageOffsetYFraction.coerceIn(-0.45f, 0.45f) * height
            val dst = RectF(-drawW / 2f, -drawH / 2f, drawW / 2f, drawH / 2f)
            val paint =
              Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                colorFilter =
                  buildPhotoColorFilter(
                    filter = bg.imageFilter,
                    brightness = bg.imageBrightness,
                    contrast = bg.imageContrast,
                    saturation = bg.imageSaturation,
                    exposure = bg.imageExposure,
                    temperature = bg.imageTemperature,
                  )
              }
            canvas.withSave {
              translate(width / 2f + offsetX, height / 2f + offsetY)
              if (bg.imageRotationDeg != 0f) {
                rotate(bg.imageRotationDeg)
              }
              drawBitmap(renderBmp, null, dst, paint)
            }
          } finally {
            blurredBmp?.let { if (!it.isRecycled) it.recycle() }
            sharpenedBmp?.let { if (!it.isRecycled) it.recycle() }
            if (ownsDecoded && !decoded.isRecycled) {
              decoded.recycle()
            }
          }
        } else {
          canvas.drawColor(bg.solidColorArgb.toInt())
        }

        if (bg.imageDimmerAlpha > 0.01f) {
          val alphaInt = (bg.imageDimmerAlpha.coerceIn(0f, 0.9f) * 255).toInt()
          canvas.drawRect(
            0f,
            0f,
            width.toFloat(),
            height.toFloat(),
            Paint().apply { color = Color.argb(alphaInt, 14, 11, 10) },
          )
        }
        if (bg.imageVignette > 0.02f) {
          drawVignette(canvas, RectF(0f, 0f, width.toFloat(), height.toFloat()), bg.imageVignette)
        }
      }
    }
  }

  fun drawTextureOverlay(
    canvas: Canvas,
    texture: CreatorTexture,
    alpha: Float,
    width: Int,
    height: Int,
    s: Float,
  ) {
    if (texture == CreatorTexture.NONE) return
    val clampedAlpha = alpha.coerceIn(0.02f, 0.75f)
    val aInt = (clampedAlpha * 255).toInt().coerceIn(4, 195)
    when (texture) {
      CreatorTexture.NONE -> Unit
      CreatorTexture.PAPER -> {
        val pLight = Paint().apply {
          color = Color.argb(aInt / 3, 255, 250, 236)
          strokeWidth = max(1f, 1.4f * s)
        }
        val pDark = Paint().apply {
          color = Color.argb(aInt / 4, 80, 62, 46)
          strokeWidth = max(1f, 1.2f * s)
        }
        val step = max(14f, 24f * s)
        var y = 0f
        var idx = 0
        while (y < height) {
          val offset = ((idx * 37) % 19) * s
          canvas.drawLine(0f, y, width.toFloat(), y + offset * 0.25f, if (idx % 2 == 0) pLight else pDark)
          y += step
          idx++
        }
      }
      CreatorTexture.CANVAS -> {
        val p = Paint().apply {
          color = Color.argb(aInt / 3, 245, 238, 224)
          strokeWidth = max(1f, 1.2f * s)
        }
        val pCross = Paint().apply {
          color = Color.argb(aInt / 4, 30, 24, 20)
          strokeWidth = max(1f, 1.2f * s)
        }
        val step = max(10f, 14f * s)
        var x = 0f
        while (x < width) {
          canvas.drawLine(x, 0f, x, height.toFloat(), p)
          x += step
        }
        var y = 0f
        while (y < height) {
          canvas.drawLine(0f, y, width.toFloat(), y, pCross)
          y += step
        }
      }
      CreatorTexture.GRAIN -> {
        val pWhite = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(aInt / 3, 255, 255, 255) }
        val pDark = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(aInt / 3, 18, 16, 15) }
        var seed = 0x5EED1234L
        val count = ((width * height) / 900).coerceIn(180, 1400)
        val dotR = max(0.8f, 1.3f * s)
        for (i in 0 until count) {
          seed = (seed * 6364136223846793005L + 1442695040888963407L)
          val px = (((seed ushr 16) and 0xFFFF).toFloat() / 65535f) * width
          seed = (seed * 6364136223846793005L + 1442695040888963407L)
          val py = (((seed ushr 16) and 0xFFFF).toFloat() / 65535f) * height
          canvas.drawCircle(px, py, dotR, if (i % 2 == 0) pWhite else pDark)
        }
      }
      CreatorTexture.OLES_WEAVE -> {
        val pCrimson = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.argb(aInt / 3, 158, 27, 30)
          style = Paint.Style.STROKE
          strokeWidth = max(1f, 1.6f * s)
        }
        val pGold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.argb(aInt / 3, 227, 190, 75)
          style = Paint.Style.STROKE
          strokeWidth = max(1f, 1.6f * s)
        }
        val step = max(36f, 64f * s)
        var y = step / 2f
        var row = 0
        while (y < height + step) {
          var x = if (row % 2 == 0) 0f else step / 2f
          while (x < width + step) {
            val r = step * 0.34f
            val path =
              Path().apply {
                moveTo(x, y - r)
                lineTo(x + r, y)
                lineTo(x, y + r)
                lineTo(x - r, y)
                close()
              }
            canvas.drawPath(path, if (row % 2 == 0) pGold else pCrimson)
            x += step
          }
          y += step * 0.7f
          row++
        }
      }
    }
  }

  fun drawImageLayer(
    canvas: Canvas,
    layer: ImageLayer,
    canvasWidth: Int,
    s: Float,
    cachedBitmap: Bitmap? = null,
    preSharpened: Boolean = false,
  ) {
    val targetW = (canvasWidth * layer.widthFraction).coerceAtLeast(48f * s)
    val ownsBitmap = cachedBitmap == null || cachedBitmap.isRecycled
    val safeAspect = if (layer.aspectRatio.isFinite()) layer.aspectRatio.coerceIn(0.1f, 10f) else 1f
    val bmp =
      if (!ownsBitmap) cachedBitmap
      else decodeSampledFile(layer.localPath, targetW.toInt(), (targetW / safeAspect).toInt())
    if (bmp == null || bmp.isRecycled) return
    var sharpenedBmp: Bitmap? = null
    try {
      val activeBmp =
        if (layer.sharpness > 0.05f && !preSharpened) {
          val sharp = applySharpen(bmp, layer.sharpness)
          if (sharp !== bmp) sharpenedBmp = sharp
          sharp
        } else {
          bmp
        }
      val leftPx = (layer.cropLeft.coerceIn(0f, 0.85f) * activeBmp.width).toInt()
      val topPx = (layer.cropTop.coerceIn(0f, 0.85f) * activeBmp.height).toInt()
      val rightPx = (layer.cropRight.coerceIn(0.15f, 1f) * activeBmp.width).toInt().coerceAtLeast(leftPx + 1)
      val bottomPx = (layer.cropBottom.coerceIn(0.15f, 1f) * activeBmp.height).toInt().coerceAtLeast(topPx + 1)
      val srcRect = Rect(leftPx, topPx, rightPx, bottomPx)
      val cropAspect = srcRect.width().toFloat() / srcRect.height().coerceAtLeast(1).toFloat()
      val targetH = targetW / cropAspect.coerceIn(0.25f, 4f)
      val halfW = targetW / 2f
      val halfH = targetH / 2f
      val dstRect = RectF(-halfW, -halfH, halfW, halfH)
      val cornerPx = min(halfW, halfH) * 2f * layer.cornerRadiusFraction.coerceIn(0f, 0.5f)
      val clipPath = Path().apply { addRoundRect(dstRect, cornerPx, cornerPx, Path.Direction.CW) }

      val xferMode = toPorterDuffMode(layer.blendMode)
      val useLayer = xferMode != null
      val saveId =
        if (useLayer) {
          val blendPaint = Paint().apply { xfermode = PorterDuffXfermode(xferMode) }
          canvas.saveLayer(dstRect, blendPaint)
        } else {
          canvas.save()
        }

      try {
        canvas.clipPath(clipPath)
        canvas.withSave {
          if (layer.flipHorizontal || layer.flipVertical) {
            scale(if (layer.flipHorizontal) -1f else 1f, if (layer.flipVertical) -1f else 1f)
          }
          val paint =
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
              alpha = (layer.opacity.coerceIn(0.05f, 1f) * 255).toInt()
              colorFilter =
                buildPhotoColorFilter(
                  filter = layer.filter,
                  brightness = layer.brightness,
                  contrast = layer.contrast,
                  saturation = layer.saturation,
                  exposure = layer.exposure,
                  temperature = layer.temperature,
                )
            }
          drawBitmap(activeBmp, srcRect, dstRect, paint)
        }
        if (layer.vignetteAmount > 0.02f) {
          drawVignette(canvas, dstRect, layer.vignetteAmount * layer.opacity.coerceIn(0.1f, 1f))
        }
      } finally {
        canvas.restoreToCount(saveId)
      }
    } finally {
      sharpenedBmp?.let { if (!it.isRecycled) it.recycle() }
      if (ownsBitmap && !bmp.isRecycled) bmp.recycle()
    }
  }

  private fun toPorterDuffMode(blendMode: CreatorBlendMode): PorterDuff.Mode? =
    when (blendMode) {
      CreatorBlendMode.NORMAL -> null
      CreatorBlendMode.MULTIPLY -> PorterDuff.Mode.MULTIPLY
      CreatorBlendMode.SCREEN -> PorterDuff.Mode.SCREEN
      CreatorBlendMode.OVERLAY -> PorterDuff.Mode.OVERLAY
      CreatorBlendMode.DARKEN -> PorterDuff.Mode.DARKEN
      CreatorBlendMode.LIGHTEN -> PorterDuff.Mode.LIGHTEN
    }

  private fun drawVignette(canvas: Canvas, bounds: RectF, intensity: Float) {
    val clamped = intensity.coerceIn(0f, 1f)
    if (clamped < 0.02f) return
    val maxR = max(bounds.width(), bounds.height()) * 0.72f
    val alphaEdge = (clamped * 225).toInt().coerceIn(0, 235)
    val vignettePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader =
          RadialGradient(
            bounds.centerX(),
            bounds.centerY(),
            max(10f, maxR),
            intArrayOf(
              Color.argb(0, 0, 0, 0),
              Color.argb((alphaEdge * 0.25f).toInt(), 8, 6, 6),
              Color.argb(alphaEdge, 8, 6, 6),
            ),
            floatArrayOf(0.42f, 0.72f, 1.0f),
            Shader.TileMode.CLAMP,
          )
      }
    canvas.drawRect(bounds, vignettePaint)
  }

  fun drawOrnamentLayer(
    context: Context,
    canvas: Canvas,
    layer: OrnamentLayer,
    canvasWidth: Int,
    canvasHeight: Int,
    s: Float,
    cachedEmblem: Bitmap? = null,
  ) {
    val boxSize = min(canvasWidth, canvasHeight) * layer.sizeFraction.coerceIn(0.06f, 0.96f)
    val alphaInt = (layer.opacity.coerceIn(0.05f, 1f) * 255).toInt()
    val sansTypeface = loadFont(context, R.font.plus_jakarta_sans, Typeface.SANS_SERIF)
    val serifTypeface = loadFont(context, R.font.playfair_display, Typeface.SERIF)

    drawPakpakOrnamentCanvas(
      canvas = canvas,
      element = layer.element,
      boxW = boxSize,
      boxH = boxSize,
      primaryArgb = layer.primaryColorArgb.toInt(),
      secondaryArgb = layer.secondaryColorArgb.toInt(),
      alphaInt = alphaInt,
      strokeScale = s,
      serifTypeface = serifTypeface,
      sansTypeface = sansTypeface,
      context = context,
      cachedEmblem = cachedEmblem,
    )
  }

  fun drawTextLayer(
    context: Context,
    canvas: Canvas,
    layer: TextLayer,
    canvasWidth: Int,
    s: Float,
  ) {
    val displaySource = if (layer.isUppercase) layer.text.uppercase(Locale.forLanguageTag("id-ID")) else layer.text
    val rawText = displaySource.ifBlank { return }
    val alphaFactor = layer.opacity.coerceIn(0.05f, 1f)
    val baseTypeface = loadFont(context, layer.font.fontResId, Typeface.SERIF)
    val typefaceStyle =
      when {
        layer.isBold && layer.isItalic -> Typeface.BOLD_ITALIC
        layer.isBold -> Typeface.BOLD
        layer.isItalic -> Typeface.ITALIC
        else -> Typeface.NORMAL
      }
    val styleCacheKey = (layer.font.fontResId.toLong() shl 32) or (typefaceStyle.toLong() and 0xffffffffL)
    val styledTypeface =
      styledFontCache.getOrPut(styleCacheKey) {
        Typeface.create(baseTypeface, typefaceStyle)
      }
    val maxWidthPx = max(80, (canvasWidth * layer.widthFraction.coerceIn(0.3f, 0.94f)).toInt())
    val fontSizePx = max(12f, layer.fontSizeSp * s)

    val fillPaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = applyAlpha(layer.colorArgb.toInt(), alphaFactor)
        textSize = fontSizePx
        typeface = styledTypeface
        letterSpacing = layer.letterSpacingEm
        if (layer.shadowRadius > 0.5f) {
          setShadowLayer(
            layer.shadowRadius * s,
            layer.shadowOffsetX * s,
            layer.shadowOffsetY * s,
            applyAlpha(layer.shadowColorArgb.toInt(), alphaFactor),
          )
        }
      }

    val fillLayout =
      StaticLayout.Builder.obtain(rawText, 0, rawText.length, fillPaint, maxWidthPx)
        .setAlignment(layer.alignment.layoutAlign)
        .setLineSpacing(0f, layer.lineHeightMultiplier.coerceIn(0.85f, 2.0f))
        .build()

    var minLineLeft = Float.MAX_VALUE
    var maxLineRight = -Float.MAX_VALUE
    for (i in 0 until fillLayout.lineCount) {
      minLineLeft = min(minLineLeft, fillLayout.getLineLeft(i))
      maxLineRight = max(maxLineRight, fillLayout.getLineRight(i))
    }
    if (minLineLeft == Float.MAX_VALUE || maxLineRight < minLineLeft) {
      minLineLeft = 0f
      maxLineRight = maxWidthPx.toFloat()
    }
    val localLeft = minLineLeft - maxWidthPx / 2f
    val localRight = maxLineRight - maxWidthPx / 2f
    val blockH = fillLayout.height.toFloat()

    layer.backgroundColorArgb?.let { bgColor ->
      val padX = 24f * s
      val padY = 16f * s
      val bgRect =
        RectF(
          localLeft - padX,
          -blockH / 2f - padY,
          localRight + padX,
          blockH / 2f + padY,
        )
      val bgPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = applyAlpha(bgColor.toInt(), (layer.backgroundAlpha * alphaFactor).coerceIn(0.05f, 1f))
        }
      val r = layer.backgroundCornerRadiusDp.coerceIn(0f, 48f) * s
      canvas.drawRoundRect(bgRect, r, r, bgPaint)
    }

    canvas.withTranslation(-maxWidthPx / 2f, -blockH / 2f) {
      if (layer.outlineWidthPx > 0.3f) {
        val strokePaint =
          TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeWidth = layer.outlineWidthPx * s
            color = applyAlpha(layer.outlineColorArgb.toInt(), alphaFactor)
            textSize = fontSizePx
            typeface = styledTypeface
            letterSpacing = layer.letterSpacingEm
          }
        val strokeLayout =
          StaticLayout.Builder.obtain(rawText, 0, rawText.length, strokePaint, maxWidthPx)
            .setAlignment(layer.alignment.layoutAlign)
            .setLineSpacing(0f, layer.lineHeightMultiplier.coerceIn(0.85f, 2.0f))
            .build()
        strokeLayout.draw(this)
      }
      fillLayout.draw(this)
    }
  }

  fun measureTextLayerBoxLocal(
    context: Context,
    layer: TextLayer,
    canvasWidth: Int,
    s: Float,
  ): RectF {
    val displaySource = if (layer.isUppercase) layer.text.uppercase(Locale.forLanguageTag("id-ID")) else layer.text
    val rawText = displaySource.ifBlank { " " }
    val baseTypeface = loadFont(context, layer.font.fontResId, Typeface.SERIF)
    val typefaceStyle =
      when {
        layer.isBold && layer.isItalic -> Typeface.BOLD_ITALIC
        layer.isBold -> Typeface.BOLD
        layer.isItalic -> Typeface.ITALIC
        else -> Typeface.NORMAL
      }
    val styleCacheKey = (layer.font.fontResId.toLong() shl 32) or (typefaceStyle.toLong() and 0xffffffffL)
    val styledTypeface =
      styledFontCache.getOrPut(styleCacheKey) {
        Typeface.create(baseTypeface, typefaceStyle)
      }
    val maxWidthPx = max(80, (canvasWidth * layer.widthFraction.coerceIn(0.3f, 0.94f)).toInt())
    val fontSizePx = max(12f, layer.fontSizeSp * s)
    val paint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = fontSizePx
        typeface = styledTypeface
        letterSpacing = layer.letterSpacingEm
      }
    val layout =
      StaticLayout.Builder.obtain(rawText, 0, rawText.length, paint, maxWidthPx)
        .setAlignment(layer.alignment.layoutAlign)
        .setLineSpacing(0f, layer.lineHeightMultiplier.coerceIn(0.85f, 2.0f))
        .build()

    var minLineLeft = Float.MAX_VALUE
    var maxLineRight = -Float.MAX_VALUE
    for (i in 0 until layout.lineCount) {
      minLineLeft = min(minLineLeft, layout.getLineLeft(i))
      maxLineRight = max(maxLineRight, layout.getLineRight(i))
    }
    if (minLineLeft == Float.MAX_VALUE || maxLineRight < minLineLeft) {
      minLineLeft = 0f
      maxLineRight = maxWidthPx.toFloat()
    }
    val padX = if (layer.backgroundColorArgb != null) 24f * s else 14f * s
    val padY = if (layer.backgroundColorArgb != null) 16f * s else 10f * s
    val halfH = layout.height / 2f
    return RectF(
      minLineLeft - maxWidthPx / 2f - padX,
      -halfH - padY,
      maxLineRight - maxWidthPx / 2f + padX,
      halfH + padY,
    )
  }

  fun drawPakpakOrnamentCanvas(
    canvas: Canvas,
    element: PakpakOrnamentElement,
    boxW: Float,
    boxH: Float,
    primaryArgb: Int,
    secondaryArgb: Int,
    alphaInt: Int,
    strokeScale: Float,
    serifTypeface: Typeface = Typeface.SERIF,
    sansTypeface: Typeface = Typeface.SANS_SERIF,
    context: Context? = null,
    cachedEmblem: Bitmap? = null,
  ) {
    val halfW = boxW / 2f
    val halfH = boxH / 2f
    val primary = withAlphaInt(primaryArgb, alphaInt)
    val secondary = withAlphaInt(secondaryArgb, alphaInt)
    val ivory = withAlphaInt("#FAF6EE".toColorInt(), alphaInt)
    val obsidian = withAlphaInt("#1C1714".toColorInt(), alphaInt)
    val strokeBase = max(1.6f, min(boxW, boxH) * 0.032f)

    when (element) {
      PakpakOrnamentElement.LOGO_QUOTES_PAKPAK -> {
        val diameter = min(boxW, boxH) * 0.72f
        val emblemCY = -halfH * 0.14f
        if (cachedEmblem != null && !cachedEmblem.isRecycled) {
          val radius = diameter / 2f
          val clipPath = Path().apply { addCircle(0f, emblemCY, radius, Path.Direction.CW) }
          val dstRect = RectF(-radius, emblemCY - radius, radius, emblemCY + radius)
          canvas.withSave {
            clipPath(clipPath)
            drawBitmap(
              cachedEmblem,
              null,
              dstRect,
              Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = alphaInt },
            )
          }
          canvas.drawCircle(
            0f,
            emblemCY,
            radius,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
              color = primary
              style = Paint.Style.STROKE
              strokeWidth = max(1.6f, strokeBase * 1.15f)
            },
          )
        } else if (context != null) {
          PosterBitmapRenderer.drawCircularEmblem(
            context = context,
            canvas = canvas,
            resId = R.drawable.ic_pakpak_emblem,
            centerX = 0f,
            centerY = emblemCY,
            diameter = diameter,
            borderColor = primary,
            borderWidth = max(1.6f, strokeBase * 1.15f),
          )
        } else {
          canvas.drawCircle(0f, emblemCY, diameter / 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary })
          canvas.drawCircle(
            0f,
            emblemCY,
            diameter / 2f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
              color = primary
              style = Paint.Style.STROKE
              strokeWidth = max(1.6f, strokeBase * 1.1f)
            },
          )
        }
        val tPaint =
          TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            textSize = max(9f, boxH * 0.14f)
            typeface = Typeface.create(serifTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.14f
            alpha = alphaInt
          }
        canvas.drawText("QUOTES PAKPAK", 0f, emblemCY + diameter / 2f + boxH * 0.19f, tPaint)
      }

      PakpakOrnamentElement.SAPO_PAKPAK -> {
        val fillP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary }
        val accentP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary }
        val lineP =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            style = Paint.Style.STROKE
            strokeWidth = max(1.5f, strokeBase * 0.9f)
          }
        val roof =
          Path().apply {
            moveTo(0f, -halfH * 0.85f)
            lineTo(halfW * 0.72f, -halfH * 0.12f)
            lineTo(halfW * 0.56f, -halfH * 0.04f)
            lineTo(-halfW * 0.56f, -halfH * 0.04f)
            lineTo(-halfW * 0.72f, -halfH * 0.12f)
            close()
          }
        canvas.drawPath(roof, fillP)
        val innerGable =
          Path().apply {
            moveTo(0f, -halfH * 0.62f)
            lineTo(halfW * 0.36f, -halfH * 0.12f)
            lineTo(-halfW * 0.36f, -halfH * 0.12f)
            close()
          }
        canvas.drawPath(innerGable, accentP)
        canvas.drawRect(-halfW * 0.42f, -halfH * 0.04f, halfW * 0.42f, halfH * 0.42f, fillP)
        canvas.drawRect(-halfW * 0.12f, halfH * 0.08f, halfW * 0.12f, halfH * 0.42f, accentP)
        canvas.drawLine(-halfW * 0.32f, halfH * 0.42f, -halfW * 0.32f, halfH * 0.72f, lineP)
        canvas.drawLine(0f, halfH * 0.42f, 0f, halfH * 0.72f, lineP)
        canvas.drawLine(halfW * 0.32f, halfH * 0.42f, halfW * 0.32f, halfH * 0.72f, lineP)
        canvas.drawLine(-halfW * 0.52f, halfH * 0.72f, halfW * 0.52f, halfH * 0.72f, lineP)
      }

      PakpakOrnamentElement.OLES_PAKPAK_STRIP -> {
        val bandH = boxH * 0.24f
        val pRed = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary }
        val pGold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary }
        canvas.drawRect(-halfW, -bandH * 0.6f, halfW, -bandH * 0.25f, pRed)
        canvas.drawRect(-halfW, -bandH * 0.25f, halfW, bandH * 0.25f, Paint().apply { color = obsidian })
        canvas.drawRect(-halfW, bandH * 0.25f, halfW, bandH * 0.6f, pGold)
        val count = 7
        val step = (boxW * 0.88f) / count
        val startX = -boxW * 0.44f + step / 2f
        val dRadius = bandH * 0.22f
        for (i in 0 until count) {
          val cx = startX + i * step
          val diamond =
            Path().apply {
              moveTo(cx, -dRadius)
              lineTo(cx + dRadius * 1.1f, 0f)
              lineTo(cx, dRadius)
              lineTo(cx - dRadius * 1.1f, 0f)
              close()
            }
          canvas.drawPath(diamond, if (i % 2 == 0) pGold else Paint().apply { color = ivory })
        }
      }

      PakpakOrnamentElement.BINTANG_NJUAH -> {
        val pFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary }
        val pInner = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary }
        val star =
          Path().apply {
            val pts = 8
            for (i in 0 until pts * 2) {
              val r = if (i % 2 == 0) halfW * 0.82f else halfW * 0.34f
              val angle = i * PI / pts - PI / 2.0
              val px = (cos(angle) * r).toFloat()
              val py = (sin(angle) * r).toFloat()
              if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
          }
        canvas.drawPath(star, pFill)
        canvas.drawCircle(0f, 0f, halfW * 0.20f, pInner)
      }

      PakpakOrnamentElement.PUNCAK_SAPO -> {
        val pStroke =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            style = Paint.Style.STROKE
            strokeWidth = max(2f, strokeBase * 1.4f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
          }
        val crest =
          Path().apply {
            moveTo(-halfW * 0.8f, halfH * 0.25f)
            quadTo(-halfW * 0.32f, halfH * 0.35f, 0f, -halfH * 0.45f)
            quadTo(halfW * 0.32f, halfH * 0.35f, halfW * 0.8f, halfH * 0.25f)
          }
        canvas.drawPath(crest, pStroke)
        canvas.drawCircle(
          0f,
          -halfH * 0.52f,
          max(3f, strokeBase * 1.2f),
          Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary },
        )
      }

      PakpakOrnamentElement.STIKER_NJUAH -> {
        val rect = RectF(-halfW * 0.92f, -halfH * 0.32f, halfW * 0.92f, halfH * 0.32f)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary }
        val border =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondary
            style = Paint.Style.STROKE
            strokeWidth = max(2f, strokeBase)
          }
        canvas.drawRoundRect(rect, halfH * 0.32f, halfH * 0.32f, fill)
        canvas.drawRoundRect(rect, halfH * 0.32f, halfH * 0.32f, border)
        val tPaint =
          TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ivory
            textSize = max(12f, boxH * 0.21f)
            typeface = Typeface.create(sansTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.08f
          }
        val yOffset = -(tPaint.descent() + tPaint.ascent()) / 2f
        canvas.drawText("NJUAH-NJUAH!", 0f, yOffset, tPaint)
      }

      PakpakOrnamentElement.STIKER_LIAS_ATE -> {
        val rect = RectF(-halfW * 0.90f, -halfH * 0.30f, halfW * 0.90f, halfH * 0.30f)
        canvas.drawRoundRect(rect, halfH * 0.30f, halfH * 0.30f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
        canvas.drawRoundRect(
          rect,
          halfH * 0.30f,
          halfH * 0.30f,
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondary
            style = Paint.Style.STROKE
            strokeWidth = max(2f, strokeBase)
          },
        )
        val tPaint =
          TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondary
            textSize = max(12f, boxH * 0.21f)
            typeface = Typeface.create(sansTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.09f
          }
        val yOffset = -(tPaint.descent() + tPaint.ascent()) / 2f
        canvas.drawText("LIAS ATE!", 0f, yOffset, tPaint)
      }

      PakpakOrnamentElement.STIKER_SEGEL_PAKPAK -> {
        val outerR = min(halfW, halfH) * 0.85f
        val innerR = outerR * 0.72f
        val fillP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary }
        val ringP =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondary
            style = Paint.Style.STROKE
            strokeWidth = max(2f, strokeBase * 1.1f)
          }
        canvas.drawCircle(0f, 0f, outerR, fillP)
        canvas.drawCircle(0f, 0f, outerR * 0.90f, ringP)
        ringP.pathEffect = DashPathEffect(floatArrayOf(8f * strokeScale, 5f * strokeScale), 0f)
        canvas.drawCircle(0f, 0f, innerR, ringP)
        val tPaint =
          TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ivory
            textSize = max(10f, boxH * 0.16f)
            typeface = Typeface.create(serifTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.12f
          }
        val yOff = -(tPaint.descent() + tPaint.ascent()) / 2f
        canvas.drawText("PAKPAK", 0f, yOff, tPaint)
      }

      PakpakOrnamentElement.BINGKAI_EMAS_GANDA -> {
        val p =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            style = Paint.Style.STROKE
            strokeWidth = max(2f, strokeBase * 1.15f)
          }
        canvas.drawRect(-halfW * 0.96f, -halfH * 0.96f, halfW * 0.96f, halfH * 0.96f, p)
        p.strokeWidth = max(1.2f, strokeBase * 0.55f)
        p.color = secondary
        canvas.drawRect(-halfW * 0.90f, -halfH * 0.90f, halfW * 0.90f, halfH * 0.90f, p)
      }

      PakpakOrnamentElement.BINGKAI_SIKU_KLASIK -> {
        val p =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            style = Paint.Style.STROKE
            strokeWidth = max(2f, strokeBase * 1.25f)
            strokeCap = Paint.Cap.SQUARE
          }
        val arm = halfW * 0.34f
        canvas.drawLine(-halfW * 0.94f, -halfH * 0.94f, -halfW * 0.94f + arm, -halfH * 0.94f, p)
        canvas.drawLine(-halfW * 0.94f, -halfH * 0.94f, -halfW * 0.94f, -halfH * 0.94f + arm, p)
        canvas.drawLine(halfW * 0.94f, -halfH * 0.94f, halfW * 0.94f - arm, -halfH * 0.94f, p)
        canvas.drawLine(halfW * 0.94f, -halfH * 0.94f, halfW * 0.94f, -halfH * 0.94f + arm, p)
        canvas.drawLine(-halfW * 0.94f, halfH * 0.94f, -halfW * 0.94f + arm, halfH * 0.94f, p)
        canvas.drawLine(-halfW * 0.94f, halfH * 0.94f, -halfW * 0.94f, halfH * 0.94f - arm, p)
        canvas.drawLine(halfW * 0.94f, halfH * 0.94f, halfW * 0.94f - arm, halfH * 0.94f, p)
        canvas.drawLine(halfW * 0.94f, halfH * 0.94f, halfW * 0.94f, halfH * 0.94f - arm, p)
      }

      PakpakOrnamentElement.BINGKAI_GARIS_HALUS -> {
        val p =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            style = Paint.Style.STROKE
            strokeWidth = max(1.4f, strokeBase * 0.7f)
          }
        canvas.drawRoundRect(
          RectF(-halfW * 0.94f, -halfH * 0.94f, halfW * 0.94f, halfH * 0.94f),
          20f * strokeScale,
          20f * strokeScale,
          p,
        )
      }

      PakpakOrnamentElement.BINGKAI_POLAROID -> {
        val outer = RectF(-halfW * 0.90f, -halfH * 0.90f, halfW * 0.90f, halfH * 0.90f)
        val pStroke =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            style = Paint.Style.STROKE
            strokeWidth = max(4f, strokeBase * 2.2f)
          }
        canvas.drawRoundRect(outer, 12f * strokeScale, 12f * strokeScale, pStroke)
        val bottomStrip = RectF(-halfW * 0.90f, halfH * 0.56f, halfW * 0.90f, halfH * 0.90f)
        canvas.drawRect(bottomStrip, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
        canvas.drawRect(
          outer,
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondary
            style = Paint.Style.STROKE
            strokeWidth = max(1.2f, strokeBase * 0.45f)
          },
        )
      }

      PakpakOrnamentElement.BINGKAI_EDITORIAL -> {
        val rect = RectF(-halfW * 0.94f, -halfH * 0.94f, halfW * 0.94f, halfH * 0.94f)
        canvas.drawRoundRect(
          rect,
          24f * strokeScale,
          24f * strokeScale,
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            style = Paint.Style.STROKE
            strokeWidth = max(2f, strokeBase * 1.15f)
          },
        )
        canvas.drawRect(
          -halfW * 0.28f,
          -halfH * 0.95f,
          halfW * 0.28f,
          -halfH * 0.91f,
          Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary },
        )
      }

      PakpakOrnamentElement.KOTAK_ISI -> {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary }
        canvas.drawRoundRect(
          RectF(-halfW * 0.85f, -halfH * 0.55f, halfW * 0.85f, halfH * 0.55f),
          16f * strokeScale,
          16f * strokeScale,
          p,
        )
      }

      PakpakOrnamentElement.KOTAK_GARIS -> {
        val p =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            style = Paint.Style.STROKE
            strokeWidth = max(2f, strokeBase * 1.2f)
          }
        canvas.drawRoundRect(
          RectF(-halfW * 0.85f, -halfH * 0.55f, halfW * 0.85f, halfH * 0.55f),
          16f * strokeScale,
          16f * strokeScale,
          p,
        )
      }

      PakpakOrnamentElement.LINGKARAN_ISI -> {
        canvas.drawCircle(0f, 0f, min(halfW, halfH) * 0.78f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
      }

      PakpakOrnamentElement.LINGKARAN_CINCIN -> {
        val p =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            style = Paint.Style.STROKE
            strokeWidth = max(2f, strokeBase * 1.4f)
          }
        canvas.drawCircle(0f, 0f, min(halfW, halfH) * 0.78f, p)
      }

      PakpakOrnamentElement.BELAH_KETUPAT -> {
        val diamond =
          Path().apply {
            moveTo(0f, -halfH * 0.82f)
            lineTo(halfW * 0.82f, 0f)
            lineTo(0f, halfH * 0.82f)
            lineTo(-halfW * 0.82f, 0f)
            close()
          }
        canvas.drawPath(diamond, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
      }

      PakpakOrnamentElement.SEGITIGA -> {
        val tri =
          Path().apply {
            moveTo(0f, -halfH * 0.75f)
            lineTo(halfW * 0.80f, halfH * 0.65f)
            lineTo(-halfW * 0.80f, halfH * 0.65f)
            close()
          }
        canvas.drawPath(tri, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
      }

      PakpakOrnamentElement.KAPSUL_ISI -> {
        val rect = RectF(-halfW * 0.90f, -halfH * 0.34f, halfW * 0.90f, halfH * 0.34f)
        canvas.drawRoundRect(rect, halfH * 0.34f, halfH * 0.34f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
      }

      PakpakOrnamentElement.HEKSAGON -> {
        val r = min(halfW, halfH) * 0.82f
        val hex =
          Path().apply {
            for (i in 0 until 6) {
              val ang = i * PI / 3.0 - PI / 6.0
              val px = (cos(ang) * r).toFloat()
              val py = (sin(ang) * r).toFloat()
              if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
          }
        canvas.drawPath(hex, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
        canvas.drawPath(
          hex,
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondary
            style = Paint.Style.STROKE
            strokeWidth = max(1.6f, strokeBase * 0.8f)
          },
        )
      }

      PakpakOrnamentElement.STIKER_PITA_EMAS -> {
        val ribbon =
          Path().apply {
            moveTo(-halfW * 0.90f, -halfH * 0.24f)
            lineTo(halfW * 0.90f, -halfH * 0.24f)
            lineTo(halfW * 0.74f, 0f)
            lineTo(halfW * 0.90f, halfH * 0.24f)
            lineTo(-halfW * 0.90f, halfH * 0.24f)
            lineTo(-halfW * 0.74f, 0f)
            close()
          }
        canvas.drawPath(ribbon, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
        canvas.drawPath(
          ribbon,
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondary
            style = Paint.Style.STROKE
            strokeWidth = max(1.6f, strokeBase * 0.85f)
          },
        )
      }

      PakpakOrnamentElement.STIKER_BINTANG_5 -> {
        val star =
          Path().apply {
            val pts = 5
            val rOuter = min(halfW, halfH) * 0.84f
            val rInner = rOuter * 0.42f
            for (i in 0 until pts * 2) {
              val r = if (i % 2 == 0) rOuter else rInner
              val ang = i * PI / pts - PI / 2.0
              val px = (cos(ang) * r).toFloat()
              val py = (sin(ang) * r).toFloat()
              if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
          }
        canvas.drawPath(star, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
      }

      PakpakOrnamentElement.STIKER_DELENG -> {
        val hill1 =
          Path().apply {
            moveTo(-halfW * 0.90f, halfH * 0.45f)
            lineTo(-halfW * 0.20f, -halfH * 0.48f)
            lineTo(halfW * 0.45f, halfH * 0.45f)
            close()
          }
        val hill2 =
          Path().apply {
            moveTo(-halfW * 0.15f, halfH * 0.45f)
            lineTo(halfW * 0.35f, -halfH * 0.26f)
            lineTo(halfW * 0.90f, halfH * 0.45f)
            close()
          }
        canvas.drawPath(hill1, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
        canvas.drawPath(hill2, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary })
        canvas.drawCircle(halfW * 0.46f, -halfH * 0.46f, min(halfW, halfH) * 0.15f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary })
      }

      PakpakOrnamentElement.GARIS_BERLIAN -> {
        val lineP =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            strokeWidth = max(1.8f, strokeBase * 0.85f)
            strokeCap = Paint.Cap.ROUND
          }
        canvas.drawLine(-halfW * 0.92f, 0f, -halfW * 0.16f, 0f, lineP)
        canvas.drawLine(halfW * 0.16f, 0f, halfW * 0.92f, 0f, lineP)
        val r = halfH * 0.14f
        val dPath =
          Path().apply {
            moveTo(0f, -r)
            lineTo(r * 1.2f, 0f)
            lineTo(0f, r)
            lineTo(-r * 1.2f, 0f)
            close()
          }
        canvas.drawPath(dPath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary })
      }

      PakpakOrnamentElement.GARIS_TUNGGAL -> {
        val lineP =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            strokeWidth = max(2f, strokeBase * 1.1f)
            strokeCap = Paint.Cap.ROUND
          }
        canvas.drawLine(-halfW * 0.92f, 0f, halfW * 0.92f, 0f, lineP)
      }

      PakpakOrnamentElement.TANDA_KUTIP -> {
        val tPaint =
          TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            textSize = max(28f, boxH * 0.85f)
            typeface = Typeface.create(serifTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
          }
        val yOff = -(tPaint.descent() + tPaint.ascent()) / 2f + boxH * 0.12f
        canvas.drawText("“", 0f, yOff, tPaint)
      }

      PakpakOrnamentElement.LENCANA_PILL -> {
        val rect = RectF(-halfW * 0.92f, -halfH * 0.24f, halfW * 0.92f, halfH * 0.24f)
        canvas.drawRoundRect(rect, halfH * 0.24f, halfH * 0.24f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
        canvas.drawRoundRect(
          rect,
          halfH * 0.24f,
          halfH * 0.24f,
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondary
            style = Paint.Style.STROKE
            strokeWidth = max(1.5f, strokeBase * 0.7f)
            pathEffect = DashPathEffect(floatArrayOf(10f * strokeScale, 6f * strokeScale), 0f)
          },
        )
      }

      PakpakOrnamentElement.SIMBOL_KILAU -> {
        val spark =
          Path().apply {
            moveTo(0f, -halfH * 0.85f)
            quadTo(0f, 0f, halfW * 0.85f, 0f)
            quadTo(0f, 0f, 0f, halfH * 0.85f)
            quadTo(0f, 0f, -halfW * 0.85f, 0f)
            quadTo(0f, 0f, 0f, -halfH * 0.85f)
            close()
          }
        canvas.drawPath(spark, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
        canvas.drawCircle(
          halfW * 0.56f,
          -halfH * 0.52f,
          max(2f, min(halfW, halfH) * 0.11f),
          Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary },
        )
      }

      PakpakOrnamentElement.SIMBOL_HATI -> {
        val heart =
          Path().apply {
            moveTo(0f, halfH * 0.72f)
            cubicTo(-halfW * 1.05f, halfH * 0.10f, -halfW * 0.82f, -halfH * 0.82f, 0f, -halfH * 0.26f)
            cubicTo(halfW * 0.82f, -halfH * 0.82f, halfW * 1.05f, halfH * 0.10f, 0f, halfH * 0.72f)
            close()
          }
        canvas.drawPath(heart, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary })
      }

      PakpakOrnamentElement.DEKOR_SUDUT_MODERN -> {
        val p1 =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            style = Paint.Style.STROKE
            strokeWidth = max(2.2f, strokeBase * 1.4f)
            strokeCap = Paint.Cap.ROUND
          }
        val p2 =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondary
            style = Paint.Style.STROKE
            strokeWidth = max(1.6f, strokeBase * 0.8f)
            strokeCap = Paint.Cap.ROUND
          }
        canvas.drawLine(-halfW * 0.75f, -halfH * 0.75f, halfW * 0.55f, -halfH * 0.75f, p1)
        canvas.drawLine(-halfW * 0.75f, -halfH * 0.75f, -halfW * 0.75f, halfH * 0.55f, p1)
        canvas.drawLine(-halfW * 0.50f, -halfH * 0.50f, halfW * 0.28f, -halfH * 0.50f, p2)
        canvas.drawLine(-halfW * 0.50f, -halfH * 0.50f, -halfW * 0.50f, halfH * 0.28f, p2)
      }
    }
  }

  fun buildColorFilter(filter: CreatorPhotoFilter): ColorMatrixColorFilter? =
    buildPhotoColorFilter(filter = filter)

  fun buildPhotoColorFilter(
    filter: CreatorPhotoFilter = CreatorPhotoFilter.NONE,
    brightness: Float = 0f,
    contrast: Float = 1f,
    saturation: Float = 1f,
    exposure: Float = 0f,
    temperature: Float = 0f,
  ): ColorMatrixColorFilter? {
    val isIdentity =
      filter == CreatorPhotoFilter.NONE &&
        kotlin.math.abs(brightness) < 0.01f &&
        kotlin.math.abs(contrast - 1f) < 0.01f &&
        kotlin.math.abs(saturation - 1f) < 0.01f &&
        kotlin.math.abs(exposure) < 0.01f &&
        kotlin.math.abs(temperature) < 0.01f
    if (isIdentity) return null

    val cm = ColorMatrix()

    // 1. Preset Filter
    when (filter) {
      CreatorPhotoFilter.NONE -> Unit
      CreatorPhotoFilter.WARM ->
        cm.postConcat(
          ColorMatrix(
            floatArrayOf(
              1.12f, 0f, 0f, 0f, 12f,
              0f, 1.03f, 0f, 0f, 4f,
              0f, 0f, 0.86f, 0f, -8f,
              0f, 0f, 0f, 1f, 0f,
            )
          )
        )
      CreatorPhotoFilter.COOL ->
        cm.postConcat(
          ColorMatrix(
            floatArrayOf(
              0.88f, 0f, 0f, 0f, -8f,
              0f, 0.98f, 0f, 0f, 2f,
              0f, 0f, 1.15f, 0f, 14f,
              0f, 0f, 0f, 1f, 0f,
            )
          )
        )
      CreatorPhotoFilter.BW -> cm.postConcat(ColorMatrix().apply { setSaturation(0f) })
      CreatorPhotoFilter.SEPIA -> {
        val sep = ColorMatrix().apply {
          setSaturation(0.18f)
          postConcat(
            ColorMatrix(
              floatArrayOf(
                1.16f, 0.14f, 0f, 0f, 14f,
                0.06f, 1.02f, 0f, 0f, 8f,
                0f, 0.04f, 0.74f, 0f, -10f,
                0f, 0f, 0f, 1f, 0f,
              )
            )
          )
        }
        cm.postConcat(sep)
      }
      CreatorPhotoFilter.VIVID -> {
        val viv = ColorMatrix().apply {
          setSaturation(1.38f)
          postConcat(
            ColorMatrix(
              floatArrayOf(
                1.08f, 0f, 0f, 0f, -6f,
                0f, 1.08f, 0f, 0f, -6f,
                0f, 0f, 1.08f, 0f, -6f,
                0f, 0f, 0f, 1f, 0f,
              )
            )
          )
        }
        cm.postConcat(viv)
      }
    }

    // 2. Saturation
    val sat = saturation.coerceIn(0f, 2f)
    if (kotlin.math.abs(sat - 1f) >= 0.01f) {
      cm.postConcat(ColorMatrix().apply { setSaturation(sat) })
    }

    // 3. Exposure (EV gain multiplier 2^exposure)
    val expFactor = 2.0f.pow(exposure.coerceIn(-1f, 1f))
    if (kotlin.math.abs(expFactor - 1f) >= 0.01f) {
      cm.postConcat(
        ColorMatrix(
          floatArrayOf(
            expFactor, 0f, 0f, 0f, 0f,
            0f, expFactor, 0f, 0f, 0f,
            0f, 0f, expFactor, 0f, 0f,
            0f, 0f, 0f, 1f, 0f,
          )
        )
      )
    }

    // 4. Contrast & Brightness
    val c = contrast.coerceIn(0.4f, 1.9f)
    val t = 128f * (1f - c) + (brightness.coerceIn(-0.6f, 0.6f) * 255f)
    if (kotlin.math.abs(c - 1f) >= 0.01f || kotlin.math.abs(t) >= 0.5f) {
      cm.postConcat(
        ColorMatrix(
          floatArrayOf(
            c, 0f, 0f, 0f, t,
            0f, c, 0f, 0f, t,
            0f, 0f, c, 0f, t,
            0f, 0f, 0f, 1f, 0f,
          )
        )
      )
    }

    // 5. Color Temperature (-1 cool blue .. +1 warm amber)
    val temp = temperature.coerceIn(-1f, 1f)
    if (kotlin.math.abs(temp) >= 0.01f) {
      val rShift = temp * 28f
      val bShift = -temp * 28f
      cm.postConcat(
        ColorMatrix(
          floatArrayOf(
            1f, 0f, 0f, 0f, rShift,
            0f, 1f, 0f, 0f, temp * 6f,
            0f, 0f, 1f, 0f, bShift,
            0f, 0f, 0f, 1f, 0f,
          )
        )
      )
    }

    return ColorMatrixColorFilter(cm)
  }

  fun decodeSampledFile(path: String, reqWidth: Int, reqHeight: Int): Bitmap? {
    return runCatching {
      val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      BitmapFactory.decodeFile(path, opts)
      if (opts.outWidth <= 0 || opts.outHeight <= 0) return null
      var sample = 1
      val targetW = max(120, reqWidth)
      val targetH = max(120, reqHeight)
      while (opts.outWidth / (sample * 2) >= targetW && opts.outHeight / (sample * 2) >= targetH) {
        sample *= 2
      }
      BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
    }.getOrNull()
  }

  /**
   * Smooth separable box-blur passes on a compact working copy, preserving exact source dimensions
   * and leaving [source] intact & unrecycled.
   */
  internal fun applyFastBlur(source: Bitmap, amount: Float): Bitmap {
    if (source.isRecycled || source.width <= 0 || source.height <= 0) {
      return source
    }
    val amt = amount.coerceIn(0f, 1f)
    if (amt < 0.02f) {
      return runCatching {
        source.copy(source.config ?: Bitmap.Config.ARGB_8888, false)
      }.getOrNull() ?: source
    }
    val workScale = (1f - amt * 0.55f).coerceIn(0.28f, 0.85f)
    val w = (source.width * workScale).toInt().coerceIn(24, 480)
    val h = (source.height * workScale).toInt().coerceIn(24, 480)
    val radius = (amt * 14f).roundToInt().coerceIn(1, 14)

    val work = runCatching { source.scale(w, h, true) }.getOrNull() ?: return source
    try {
      val pixels = IntArray(w * h)
      val temp = IntArray(w * h)
      work.getPixels(pixels, 0, w, 0, 0, w, h)

      // 2 separable box passes yield smooth Gaussian approximation in O(W * H)
      repeat(2) {
        boxBlurHorizontal(pixels, temp, w, h, radius)
        boxBlurVertical(temp, pixels, w, h, radius)
      }

      work.setPixels(pixels, 0, w, 0, 0, w, h)
      return runCatching { work.scale(source.width, source.height, true) }.getOrNull() ?: source
    } catch (_: Throwable) {
      return source
    } finally {
      if (work !== source && !work.isRecycled) work.recycle()
    }
  }

  private fun boxBlurHorizontal(src: IntArray, dst: IntArray, w: Int, h: Int, r: Int) {
    val div = r * 2 + 1
    for (y in 0 until h) {
      val rowOff = y * w
      var sumA = 0
      var sumR = 0
      var sumG = 0
      var sumB = 0
      for (i in -r..r) {
        val px = src[rowOff + i.coerceIn(0, w - 1)]
        sumA += (px ushr 24) and 0xFF
        sumR += (px ushr 16) and 0xFF
        sumG += (px ushr 8) and 0xFF
        sumB += px and 0xFF
      }
      for (x in 0 until w) {
        dst[rowOff + x] =
          ((sumA / div) shl 24) or ((sumR / div) shl 16) or ((sumG / div) shl 8) or (sumB / div)
        val outX = (x - r).coerceIn(0, w - 1)
        val inX = (x + r + 1).coerceIn(0, w - 1)
        val pOut = src[rowOff + outX]
        val pIn = src[rowOff + inX]
        sumA += ((pIn ushr 24) and 0xFF) - ((pOut ushr 24) and 0xFF)
        sumR += ((pIn ushr 16) and 0xFF) - ((pOut ushr 16) and 0xFF)
        sumG += ((pIn ushr 8) and 0xFF) - ((pOut ushr 8) and 0xFF)
        sumB += (pIn and 0xFF) - (pOut and 0xFF)
      }
    }
  }

  private fun boxBlurVertical(src: IntArray, dst: IntArray, w: Int, h: Int, r: Int) {
    val div = r * 2 + 1
    for (x in 0 until w) {
      var sumA = 0
      var sumR = 0
      var sumG = 0
      var sumB = 0
      for (i in -r..r) {
        val px = src[i.coerceIn(0, h - 1) * w + x]
        sumA += (px ushr 24) and 0xFF
        sumR += (px ushr 16) and 0xFF
        sumG += (px ushr 8) and 0xFF
        sumB += px and 0xFF
      }
      for (y in 0 until h) {
        dst[y * w + x] =
          ((sumA / div) shl 24) or ((sumR / div) shl 16) or ((sumG / div) shl 8) or (sumB / div)
        val outY = (y - r).coerceIn(0, h - 1)
        val inY = (y + r + 1).coerceIn(0, h - 1)
        val pOut = src[outY * w + x]
        val pIn = src[inY * w + x]
        sumA += ((pIn ushr 24) and 0xFF) - ((pOut ushr 24) and 0xFF)
        sumR += ((pIn ushr 16) and 0xFF) - ((pOut ushr 16) and 0xFF)
        sumG += ((pIn ushr 8) and 0xFF) - ((pOut ushr 8) and 0xFF)
        sumB += (pIn and 0xFF) - (pOut and 0xFF)
      }
    }
  }

  internal fun applySharpen(source: Bitmap, amount: Float): Bitmap {
    val amt = amount.coerceIn(0f, 1f)
    if (amt < 0.05f || source.isRecycled || source.width < 3 || source.height < 3) return source
    val maxWorkDim = 900f
    val scale = minOf(1f, maxWorkDim / maxOf(source.width, source.height).toFloat())
    val w = (source.width * scale).roundToInt().coerceAtLeast(3)
    val h = (source.height * scale).roundToInt().coerceAtLeast(3)
    val work =
      runCatching {
        if (scale < 0.99f) source.scale(w, h, true)
        else source.copy(Bitmap.Config.ARGB_8888, true)
      }.getOrNull() ?: return source
    return try {
      val srcPx = IntArray(w * h)
      val outPx = IntArray(w * h)
      work.getPixels(srcPx, 0, w, 0, 0, w, h)
      srcPx.copyInto(outPx)
      val k = amt * 1.15f
      for (y in 1 until h - 1) {
        val row = y * w
        for (x in 1 until w - 1) {
          val idx = row + x
          val c = srcPx[idx]
          val t = srcPx[idx - w]
          val b = srcPx[idx + w]
          val l = srcPx[idx - 1]
          val r = srcPx[idx + 1]

          val a = (c ushr 24) and 0xFF
          val cr = (c ushr 16) and 0xFF
          val cg = (c ushr 8) and 0xFF
          val cb = c and 0xFF

          val avgR = (((t ushr 16) and 0xFF) + ((b ushr 16) and 0xFF) + ((l ushr 16) and 0xFF) + ((r ushr 16) and 0xFF)) * 0.25f
          val avgG = (((t ushr 8) and 0xFF) + ((b ushr 8) and 0xFF) + ((l ushr 8) and 0xFF) + ((r ushr 8) and 0xFF)) * 0.25f
          val avgB = ((t and 0xFF) + (b and 0xFF) + (l and 0xFF) + (r and 0xFF)) * 0.25f

          val nr = (cr + (cr - avgR) * k).roundToInt().coerceIn(0, 255)
          val ng = (cg + (cg - avgG) * k).roundToInt().coerceIn(0, 255)
          val nb = (cb + (cb - avgB) * k).roundToInt().coerceIn(0, 255)
          outPx[idx] = (a shl 24) or (nr shl 16) or (ng shl 8) or nb
        }
      }
      work.setPixels(outPx, 0, w, 0, 0, w, h)
      work
    } catch (_: Throwable) {
      if (work !== source && !work.isRecycled) work.recycle()
      source
    }
  }

  /**
   * Maps a [PosterRenderConfig] (15 templates + quick poster choices) into an editable multi-layer
   * [DesignProject] so users can continue customizing every ornament, text, and photo layer offline.
   */
  fun fromPosterConfig(
    config: PosterRenderConfig,
    importedBgPath: String? = null,
  ): DesignProject {
    val ratio =
      when (config.format) {
        PosterFormat.INSTAGRAM_SQUARE -> CanvasRatio.RATIO_1_1
        PosterFormat.STORY_9_16, PosterFormat.WALLPAPER_HP -> CanvasRatio.RATIO_9_16
        PosterFormat.FACEBOOK_LANDSCAPE -> CanvasRatio.RATIO_16_9
      }

    val background =
      if (!importedBgPath.isNullOrBlank()) {
        CanvasBackground(
          mode = BackgroundMode.IMAGE,
          imageLocalPath = importedBgPath,
          imageDimmerAlpha = 0.42f,
          solidColorArgb = config.template.previewBgStartInt.toLong() and 0xFFFFFFFFL,
          gradientStartArgb = config.template.previewBgStartInt.toLong() and 0xFFFFFFFFL,
          gradientEndArgb = config.template.previewBgEndInt.toLong() and 0xFFFFFFFFL,
        )
      } else {
        CanvasBackground(
          mode = BackgroundMode.GRADIENT,
          solidColorArgb = config.template.previewBgStartInt.toLong() and 0xFFFFFFFFL,
          gradientStartArgb = config.template.previewBgStartInt.toLong() and 0xFFFFFFFFL,
          gradientEndArgb = config.template.previewBgEndInt.toLong() and 0xFFFFFFFFL,
          gradientAngleDeg = 140f,
        )
      }

    val layers = mutableListOf<DesignLayer>()
    val accentHex =
      if (importedBgPath == null && config.template.isLightBackground) 0xFF9E1B1E else 0xFFE3BE4B

    when (config.ornamentStyle) {
      PosterOrnamentStyle.NONE -> Unit
      PosterOrnamentStyle.MINIMAL_LINE -> {
        layers +=
          OrnamentLayer(
            name = "Bingkai Minimalis",
            element = PakpakOrnamentElement.BINGKAI_GARIS_HALUS,
            xFraction = 0.5f,
            yFraction = 0.5f,
            sizeFraction = 0.90f,
            primaryColorArgb = accentHex,
            secondaryColorArgb = 0xFF9E1B1E,
          )
      }
      PosterOrnamentStyle.GOLD_FRAME -> {
        layers +=
          OrnamentLayer(
            name = "Bingkai Emas",
            element = PakpakOrnamentElement.BINGKAI_EMAS_GANDA,
            xFraction = 0.5f,
            yFraction = 0.5f,
            sizeFraction = 0.90f,
            primaryColorArgb = 0xFFD4AF37,
            secondaryColorArgb = 0xFF9E1B1E,
          )
      }
      PosterOrnamentStyle.GEOMETRIC_PAKPAK -> {
        layers +=
          OrnamentLayer(
            name = "Pita Budaya Pakpak",
            element = PakpakOrnamentElement.OLES_PAKPAK_STRIP,
            xFraction = 0.5f,
            yFraction = 0.14f,
            sizeFraction = 0.72f,
            primaryColorArgb = 0xFF9E1B1E,
            secondaryColorArgb = 0xFFE3BE4B,
          )
      }
    }

    if (config.layoutStyle == PosterLayoutStyle.EDITORIAL_CARD) {
      val cardColor =
        if (config.template.isLightBackground && importedBgPath == null) 0xFFFBF8F2 else 0xFF14110F
      layers +=
        OrnamentLayer(
          name = "Kartu Editorial",
          element = PakpakOrnamentElement.KOTAK_ISI,
          xFraction = 0.5f,
          yFraction = 0.5f,
          sizeFraction = 0.82f,
          opacity = 0.78f,
          primaryColorArgb = cardColor,
          secondaryColorArgb = accentHex,
        )
    }

    val mappedFont =
      when (config.fontOption) {
        PosterFontOption.PLAYFAIR -> CreatorFont.PLAYFAIR
        PosterFontOption.CINZEL -> CreatorFont.CINZEL
        PosterFontOption.LORA -> CreatorFont.LORA
        PosterFontOption.JAKARTA -> CreatorFont.JAKARTA
        PosterFontOption.MONTSERRAT -> CreatorFont.MONTSERRAT
        PosterFontOption.INTER -> CreatorFont.INTER
        PosterFontOption.CORMORANT -> CreatorFont.CORMORANT
        PosterFontOption.MERRIWEATHER -> CreatorFont.MERRIWEATHER
        PosterFontOption.ABRIL_FATFACE -> CreatorFont.ABRIL_FATFACE
        PosterFontOption.DANCING_SCRIPT -> CreatorFont.DANCING_SCRIPT
      }

    val mappedAlign =
      when (config.textAlignment) {
        PosterTextAlignment.LEFT -> CreatorTextAlign.LEFT
        PosterTextAlignment.CENTER -> CreatorTextAlign.CENTER
        PosterTextAlignment.RIGHT -> CreatorTextAlign.RIGHT
      }

    val baseY =
      when (config.verticalPosition) {
        com.example.poster.PosterVerticalPosition.TOP -> 0.34f
        com.example.poster.PosterVerticalPosition.CENTER -> 0.48f
        com.example.poster.PosterVerticalPosition.BOTTOM -> 0.64f
      }

    layers +=
      TextLayer(
        name = "Kategori",
        xFraction = 0.5f,
        yFraction = (baseY - 0.18f).coerceAtLeast(0.16f),
        text = config.categoryLabel.uppercase(Locale.forLanguageTag("id-ID")),
        font = CreatorFont.JAKARTA,
        fontSizeSp = 22f,
        colorArgb = accentHex,
        isBold = true,
        letterSpacingEm = 0.14f,
        alignment = mappedAlign,
      )

    val primaryBody =
      if (config.languageMode == PosterLanguageMode.INDONESIAN_ONLY) config.indonesianTranslation
      else config.pakpakText
    val textColorLong = config.textColor.colorInt.toLong() and 0xFFFFFFFFL

    layers +=
      TextLayer(
        name = "Kutipan Utama",
        xFraction = 0.5f,
        yFraction = baseY,
        text = "“${primaryBody.trim()}”",
        font = mappedFont,
        fontSizeSp = (44f * config.fontSizeMultiplier).coerceIn(22f, 72f),
        colorArgb = textColorLong,
        alignment = mappedAlign,
        shadowRadius = if (importedBgPath != null) 8f else 0f,
      )

    if (config.languageMode == PosterLanguageMode.PAKPAK_AND_INDONESIAN && config.indonesianTranslation.isNotBlank()) {
      layers +=
        TextLayer(
          name = "Terjemahan Indonesia",
          xFraction = 0.5f,
          yFraction = (baseY + 0.21f).coerceAtMost(0.84f),
          text = config.indonesianTranslation.trim(),
          font = CreatorFont.JAKARTA,
          fontSizeSp = 25f,
          colorArgb = textColorLong,
          opacity = 0.88f,
          alignment = mappedAlign,
        )
    }

    return DesignProject(
      title = "Poster ${config.template.label}",
      canvasRatio = ratio,
      background = background,
      showTopPakpakLogo = config.showTopLogo,
      showBottomWatermark = config.showAppLogo,
      layers = layers,
    )
  }

  fun fromTemplateAndQuote(
    template: PosterTemplate,
    quote: QuoteEntity,
  ): DesignProject {
    val cfg =
      PosterRenderConfig(
        pakpakText = quote.pakpakText,
        indonesianTranslation = quote.indonesianTranslation,
        categoryLabel = MainCategory.fromCode(quote.mainCategory).displayName,
        template = template,
        textColor = template.defaultTextColor,
        fontOption = template.defaultFont,
        ornamentStyle = template.defaultOrnament,
        layoutStyle = template.defaultLayout,
        showTopLogo = false,
        showAppLogo = false,
      )
    return fromPosterConfig(cfg)
  }

  private fun applyAlpha(colorInt: Int, factor: Float): Int {
    val newAlpha = (Color.alpha(colorInt) * factor.coerceIn(0f, 1f)).toInt().coerceIn(0, 255)
    return Color.argb(newAlpha, Color.red(colorInt), Color.green(colorInt), Color.blue(colorInt))
  }

  private fun withAlphaInt(colorInt: Int, alphaInt: Int): Int {
    val combined = ((Color.alpha(colorInt) * alphaInt.coerceIn(0, 255)) / 255).coerceIn(0, 255)
    return Color.argb(combined, Color.red(colorInt), Color.green(colorInt), Color.blue(colorInt))
  }

  fun readExifOrientation(resolver: ContentResolver, uri: Uri): Int {
    return try {
      resolver.openInputStream(uri)?.use { stream ->
        ExifInterface(stream).getAttributeInt(
          ExifInterface.TAG_ORIENTATION,
          ExifInterface.ORIENTATION_NORMAL,
        )
      } ?: ExifInterface.ORIENTATION_NORMAL
    } catch (e: Exception) {
      if (BuildConfig.DEBUG) {
        Log.w("DesignCanvasRenderer", "Failed reading EXIF orientation: ${e.message}")
      }
      ExifInterface.ORIENTATION_NORMAL
    }
  }

  fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
    if (bitmap.isRecycled || orientation == ExifInterface.ORIENTATION_NORMAL || orientation == ExifInterface.ORIENTATION_UNDEFINED) {
      return bitmap
    }
    val matrix = Matrix()
    when (orientation) {
      ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
      ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
      ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.setScale(1f, -1f)
      ExifInterface.ORIENTATION_TRANSPOSE -> {
        matrix.setRotate(90f)
        matrix.postScale(-1f, 1f)
      }
      ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
      ExifInterface.ORIENTATION_TRANSVERSE -> {
        matrix.setRotate(-90f)
        matrix.postScale(-1f, 1f)
      }
      ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(270f)
      else -> return bitmap
    }
    return try {
      val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
      if (rotated !== bitmap && !bitmap.isRecycled) {
        bitmap.recycle()
      }
      rotated
    } catch (e: OutOfMemoryError) {
      if (BuildConfig.DEBUG) {
        Log.w("DesignCanvasRenderer", "OOM rotating EXIF bitmap: ${e.message}")
      }
      bitmap
    }
  }

  fun loadFont(context: Context, resId: Int, fallback: Typeface): Typeface {
    fontCache[resId]?.let { return it }
    val loaded =
      try {
        ResourcesCompat.getFont(context, resId)
      } catch (e: Exception) {
        if (BuildConfig.DEBUG) {
          Log.w("DesignCanvasRenderer", "Font load fallback for $resId: ${e.message}")
        }
        null
      }
    if (loaded != null) {
      return fontCache.putIfAbsent(resId, loaded) ?: loaded
    }
    return fallback
  }
}
