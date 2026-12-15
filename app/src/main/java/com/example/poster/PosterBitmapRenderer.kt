package com.example.poster

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import com.example.BuildConfig
import com.example.creator.DesignCanvasRenderer
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.toColorInt
import androidx.core.graphics.withTranslation
import com.example.R
import com.example.util.findActivity
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.max
import kotlin.math.min

enum class PosterMode(val label: String) {
  AUTOMATIC("Mode Otomatis"),
  MANUAL("Mode Manual"),
}

enum class PosterTemplate(
  val label: String,
  val tagline: String,
  val isLightBackground: Boolean,
  val previewBgStartInt: Int,
  val previewBgEndInt: Int,
  val defaultTextColor: PosterTextColor,
  val defaultFont: PosterFontOption,
  val defaultOrnament: PosterOrnamentStyle,
  val defaultLayout: PosterLayoutStyle,
) {
  BUDAYA_PAKPAK(
    label = "Budaya Pakpak",
    tagline = "Merah, hitam, putih & emas khas Pakpak",
    isLightBackground = false,
    previewBgStartInt = 0xFF281715.toInt(),
    previewBgEndInt = 0xFF100C0B.toInt(),
    defaultTextColor = PosterTextColor.IVORY,
    defaultFont = PosterFontOption.CINZEL,
    defaultOrnament = PosterOrnamentStyle.GEOMETRIC_PAKPAK,
    defaultLayout = PosterLayoutStyle.CLASSIC,
  ),
  CINTA_ROMANTIS(
    label = "Cinta & Romantis",
    tagline = "Nuansa hangat & puitis penuh kasih",
    isLightBackground = false,
    previewBgStartInt = 0xFF5D1D2C.toInt(),
    previewBgEndInt = 0xFF240910.toInt(),
    defaultTextColor = PosterTextColor.IVORY,
    defaultFont = PosterFontOption.CORMORANT,
    defaultOrnament = PosterOrnamentStyle.MINIMAL_LINE,
    defaultLayout = PosterLayoutStyle.EDITORIAL_CARD,
  ),
  MOTIVASI(
    label = "Motivasi",
    tagline = "Tegas, modern, membangkitkan semangat",
    isLightBackground = false,
    previewBgStartInt = 0xFF1E3554.toInt(),
    previewBgEndInt = 0xFF0E1826.toInt(),
    defaultTextColor = PosterTextColor.WHITE,
    defaultFont = PosterFontOption.MONTSERRAT,
    defaultOrnament = PosterOrnamentStyle.NONE,
    defaultLayout = PosterLayoutStyle.CLASSIC,
  ),
  KATA_BIJAK(
    label = "Kata-Kata Bijak",
    tagline = "Klasik berwibawa untuk renungan harian",
    isLightBackground = true,
    previewBgStartInt = 0xFFFAF5EA.toInt(),
    previewBgEndInt = 0xFFE9DFCE.toInt(),
    defaultTextColor = PosterTextColor.OBSIDIAN,
    defaultFont = PosterFontOption.LORA,
    defaultOrnament = PosterOrnamentStyle.MINIMAL_LINE,
    defaultLayout = PosterLayoutStyle.EDITORIAL_CARD,
  ),
  NASIHAT(
    label = "Nasihat",
    tagline = "Pesan tetua dengan bingkai emas berkelas",
    isLightBackground = false,
    previewBgStartInt = 0xFF332316.toInt(),
    previewBgEndInt = 0xFF160E09.toInt(),
    defaultTextColor = PosterTextColor.IVORY,
    defaultFont = PosterFontOption.MERRIWEATHER,
    defaultOrnament = PosterOrnamentStyle.GOLD_FRAME,
    defaultLayout = PosterLayoutStyle.CLASSIC,
  ),
  KEHIDUPAN(
    label = "Kehidupan",
    tagline = "Nuansa alam & perenungan perjalanan hidup",
    isLightBackground = false,
    previewBgStartInt = 0xFF1B3B2B.toInt(),
    previewBgEndInt = 0xFF0C1A13.toInt(),
    defaultTextColor = PosterTextColor.WHITE,
    defaultFont = PosterFontOption.LORA,
    defaultOrnament = PosterOrnamentStyle.MINIMAL_LINE,
    defaultLayout = PosterLayoutStyle.EDITORIAL_CARD,
  ),
  PERSAHABATAN(
    label = "Persahabatan",
    tagline = "Hangat dan akrab untuk kawan sejati",
    isLightBackground = false,
    previewBgStartInt = 0xFF8C3B2B.toInt(),
    previewBgEndInt = 0xFF3B150D.toInt(),
    defaultTextColor = PosterTextColor.IVORY,
    defaultFont = PosterFontOption.JAKARTA,
    defaultOrnament = PosterOrnamentStyle.MINIMAL_LINE,
    defaultLayout = PosterLayoutStyle.CLASSIC,
  ),
  KELUARGA(
    label = "Keluarga",
    tagline = "Gading keemasan penuh kehangatan rumah",
    isLightBackground = true,
    previewBgStartInt = 0xFFF7EFE0.toInt(),
    previewBgEndInt = 0xFFEADBC0.toInt(),
    defaultTextColor = PosterTextColor.OBSIDIAN,
    defaultFont = PosterFontOption.PLAYFAIR,
    defaultOrnament = PosterOrnamentStyle.GOLD_FRAME,
    defaultLayout = PosterLayoutStyle.EDITORIAL_CARD,
  ),
  LUCU_HUMOR(
    label = "Lucu & Humor",
    tagline = "Ceria dengan warna merah-emas mencolok",
    isLightBackground = false,
    previewBgStartInt = 0xFFC62828.toInt(),
    previewBgEndInt = 0xFF5D1012.toInt(),
    defaultTextColor = PosterTextColor.WHITE,
    defaultFont = PosterFontOption.ABRIL_FATFACE,
    defaultOrnament = PosterOrnamentStyle.NONE,
    defaultLayout = PosterLayoutStyle.CLASSIC,
  ),
  SEDIH_MENYENTUH(
    label = "Sedih & Menyentuh Hati",
    tagline = "Sunyi, dalam, dan menyentuh perasaan",
    isLightBackground = false,
    previewBgStartInt = 0xFF232934.toInt(),
    previewBgEndInt = 0xFF0F1218.toInt(),
    defaultTextColor = PosterTextColor.IVORY,
    defaultFont = PosterFontOption.CORMORANT,
    defaultOrnament = PosterOrnamentStyle.MINIMAL_LINE,
    defaultLayout = PosterLayoutStyle.MINIMAL,
  ),
  RINDU_KAMPUNG(
    label = "Kerinduan Kampung Halaman",
    tagline = "Lembayung senja tanah kelahiran Pakpak",
    isLightBackground = false,
    previewBgStartInt = 0xFF213C30.toInt(),
    previewBgEndInt = 0xFF191410.toInt(),
    defaultTextColor = PosterTextColor.IVORY,
    defaultFont = PosterFontOption.LORA,
    defaultOrnament = PosterOrnamentStyle.GEOMETRIC_PAKPAK,
    defaultLayout = PosterLayoutStyle.EDITORIAL_CARD,
  ),
  SEMANGAT_PERJUANGAN(
    label = "Semangat & Perjuangan",
    tagline = "Merah berani dan emas untuk tekad kuat",
    isLightBackground = false,
    previewBgStartInt = 0xFFA61D21.toInt(),
    previewBgEndInt = 0xFF470B0D.toInt(),
    defaultTextColor = PosterTextColor.WHITE,
    defaultFont = PosterFontOption.CINZEL,
    defaultOrnament = PosterOrnamentStyle.GOLD_FRAME,
    defaultLayout = PosterLayoutStyle.CLASSIC,
  ),
  UCAPAN_PERAYAAN(
    label = "Ucapan & Perayaan",
    tagline = "Mewah berkaligrafi untuk momen spesial",
    isLightBackground = false,
    previewBgStartInt = 0xFF33270B.toInt(),
    previewBgEndInt = 0xFF141008.toInt(),
    defaultTextColor = PosterTextColor.GOLD,
    defaultFont = PosterFontOption.DANCING_SCRIPT,
    defaultOrnament = PosterOrnamentStyle.GOLD_FRAME,
    defaultLayout = PosterLayoutStyle.CLASSIC,
  ),
  MINIMALIS(
    label = "Minimalis",
    tagline = "Bersih, lapang, dan fokus pada kata",
    isLightBackground = true,
    previewBgStartInt = 0xFFFFFFFF.toInt(),
    previewBgEndInt = 0xFFF4F1EA.toInt(),
    defaultTextColor = PosterTextColor.OBSIDIAN,
    defaultFont = PosterFontOption.INTER,
    defaultOrnament = PosterOrnamentStyle.MINIMAL_LINE,
    defaultLayout = PosterLayoutStyle.MINIMAL,
  ),
  MODERN_ELEGAN(
    label = "Modern & Elegan",
    tagline = "Obsidian hitam & aksen emas berkelas",
    isLightBackground = false,
    previewBgStartInt = 0xFF1D1814.toInt(),
    previewBgEndInt = 0xFF0B0908.toInt(),
    defaultTextColor = PosterTextColor.GOLD,
    defaultFont = PosterFontOption.PLAYFAIR,
    defaultOrnament = PosterOrnamentStyle.GOLD_FRAME,
    defaultLayout = PosterLayoutStyle.EDITORIAL_CARD,
  ),
}

enum class PosterFormat(
  val label: String,
  val widthPx: Int,
  val heightPx: Int,
) {
  INSTAGRAM_SQUARE("Instagram 1:1", 1080, 1080),
  STORY_9_16("Story / WA 9:16", 1080, 1920),
  WALLPAPER_HP("Wallpaper HP", 1080, 2280),
  FACEBOOK_LANDSCAPE("Facebook Landscape", 1200, 630);

  val aspectRatio: Float
    get() = widthPx.toFloat() / heightPx.toFloat()
}

enum class PosterLanguageMode(val label: String) {
  PAKPAK_ONLY("Pakpak Saja"),
  PAKPAK_AND_INDONESIAN("Pakpak + Indonesia"),
  INDONESIAN_ONLY("Indonesia Saja"),
}

enum class PosterTextColor(val label: String, val colorInt: Int) {
  IVORY("Putih Gading", 0xFFFAF6EE.toInt()),
  WHITE("Putih Murni", 0xFFFFFFFF.toInt()),
  GOLD("Emas", 0xFFE3BE4B.toInt()),
  OBSIDIAN("Hitam Tinta", 0xFF1C1714.toInt()),
  CRIMSON("Merah Pakpak", 0xFF9E1B1E.toInt()),
}

enum class PosterFontOption(val label: String, val fontResId: Int) {
  PLAYFAIR("Playfair", R.font.playfair_display),
  CINZEL("Cinzel", R.font.cinzel),
  LORA("Lora", R.font.lora),
  JAKARTA("Plus Jakarta", R.font.plus_jakarta_sans),
  MONTSERRAT("Montserrat", R.font.montserrat),
  INTER("Inter", R.font.inter),
  CORMORANT("Cormorant", R.font.cormorant_garamond),
  MERRIWEATHER("Merriweather", R.font.merriweather),
  ABRIL_FATFACE("Abril Fatface", R.font.abril_fatface),
  DANCING_SCRIPT("Dancing Script", R.font.dancing_script),
}

enum class PosterTextAlignment(val label: String, val layoutAlign: Layout.Alignment) {
  LEFT("Kiri", Layout.Alignment.ALIGN_NORMAL),
  CENTER("Tengah", Layout.Alignment.ALIGN_CENTER),
  RIGHT("Kanan", Layout.Alignment.ALIGN_OPPOSITE),
}

enum class PosterVerticalPosition(val label: String) {
  TOP("Atas"),
  CENTER("Tengah"),
  BOTTOM("Bawah"),
}

enum class PosterOrnamentStyle(val label: String) {
  NONE("Tanpa Ornamen"),
  MINIMAL_LINE("Garis Minimalis"),
  GOLD_FRAME("Bingkai Emas"),
  GEOMETRIC_PAKPAK("Geometris Nuansa Pakpak"),
}

enum class PosterLayoutStyle(val label: String) {
  CLASSIC("Klasik Terpusat"),
  EDITORIAL_CARD("Kartu Editorial"),
  MINIMAL("Minimalis Lapang"),
}

data class PosterRenderConfig(
  val pakpakText: String,
  val indonesianTranslation: String,
  val categoryLabel: String,
  val template: PosterTemplate = PosterTemplate.BUDAYA_PAKPAK,
  val format: PosterFormat = PosterFormat.INSTAGRAM_SQUARE,
  val languageMode: PosterLanguageMode = PosterLanguageMode.PAKPAK_AND_INDONESIAN,
  val textColor: PosterTextColor = PosterTextColor.IVORY,
  val fontOption: PosterFontOption = PosterFontOption.CINZEL,
  val fontSizeMultiplier: Float = 1.0f,
  val textAlignment: PosterTextAlignment = PosterTextAlignment.CENTER,
  val verticalPosition: PosterVerticalPosition = PosterVerticalPosition.CENTER,
  val ornamentStyle: PosterOrnamentStyle = PosterOrnamentStyle.GEOMETRIC_PAKPAK,
  val layoutStyle: PosterLayoutStyle = PosterLayoutStyle.CLASSIC,
  val showTopLogo: Boolean = true,
  val showAppLogo: Boolean = true,
  val customPhotoUri: Uri? = null,
)

object PosterBitmapRenderer {
  private val fontCache = ConcurrentHashMap<Int, Typeface>()

  fun renderPosterBitmap(
    context: Context,
    config: PosterRenderConfig,
    scaleFactor: Float = 1f,
  ): Bitmap {
    val width = max(240, (config.format.widthPx * scaleFactor).toInt())
    val height = max(240, (config.format.heightPx * scaleFactor).toInt())
    val s = width.toFloat() / config.format.widthPx.toFloat()

    val bitmap = createBitmap(width, height)
    val canvas = Canvas(bitmap)

    // 1. Background (Custom photo or selected template)
    if (config.customPhotoUri != null) {
      val customBmp = decodeSampledUriBitmap(context, config.customPhotoUri, width, height)
      if (customBmp != null) {
        drawBitmapCenterCrop(canvas, customBmp, width, height)
        customBmp.recycle()
        val scrim = Paint().apply { color = Color.argb(128, 16, 12, 10) }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), scrim)
      } else {
        drawTemplateBackground(context, canvas, config.template, width, height)
      }
    } else {
      drawTemplateBackground(context, canvas, config.template, width, height)
    }

    // 2. Ornaments & Frames (modern designs inspired by Pakpak colors/character)
    drawOrnament(canvas, config.ornamentStyle, width, height, s, config.template)

    // 3. Layout Card Backdrop if Editorial Card selected
    val marginX = (width * 0.10f).coerceAtLeast(48f * s)
    val topOrnamentBottom =
      when (config.ornamentStyle) {
        PosterOrnamentStyle.GEOMETRIC_PAKPAK -> 108f * s
        PosterOrnamentStyle.GOLD_FRAME -> 76f * s
        PosterOrnamentStyle.MINIMAL_LINE -> 56f * s
        PosterOrnamentStyle.NONE -> 40f * s
      }
    val isLandscape = config.format == PosterFormat.FACEBOOK_LANDSCAPE
    val topLogoDiameter = if (config.showTopLogo) (if (isLandscape) 52f else 68f) * s else 0f
    val topBrandTextH = if (config.showTopLogo) (if (isLandscape) 22f else 26f) * s else 0f
    val bottomReserved = (if (config.showAppLogo) 128f else 72f) * s

    if (config.layoutStyle == PosterLayoutStyle.EDITORIAL_CARD) {
      val cardPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color =
            if (config.template.isLightBackground && config.customPhotoUri == null) {
              Color.argb(228, 255, 252, 246)
            } else {
              Color.argb(162, 18, 14, 12)
            }
        }
      val cardRect =
        RectF(
          marginX * 0.65f,
          (topOrnamentBottom * 0.85f).coerceAtLeast(24f * s),
          width - marginX * 0.65f,
          height - bottomReserved * 0.72f,
        )
      canvas.drawRoundRect(cardRect, 28f * s, 28f * s, cardPaint)
    }

    val typeface = loadFont(context, config.fontOption.fontResId, Typeface.SERIF)
    val sansTypeface = loadFont(context, R.font.plus_jakarta_sans, Typeface.SANS_SERIF)
    val cinzelTypeface = loadFont(context, R.font.cinzel, Typeface.SERIF)

    val accentColor = resolveAccentColor(config.template, config.textColor, config.customPhotoUri != null)

    // 4. Optional Top QUOTES PAKPAK Logo Lockup + Category Badge
    if (config.showTopLogo) {
      val badgeCenterX = width / 2f
      val badgeCenterY = topOrnamentBottom + topLogoDiameter / 2f + 6f * s
      drawCircularEmblem(
        context = context,
        canvas = canvas,
        resId = R.drawable.ic_pakpak_emblem,
        centerX = badgeCenterX,
        centerY = badgeCenterY,
        diameter = topLogoDiameter,
        borderColor = accentColor,
        borderWidth = max(1.5f, 3f * s),
      )
      val topBrandPaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
          color = accentColor
          textSize = ((if (isLandscape) 18f else 22f) * s).coerceAtLeast(10f)
          this.typeface = cinzelTypeface
          letterSpacing = 0.20f
          textAlign = Paint.Align.CENTER
        }
      val brandBaselineY = badgeCenterY + topLogoDiameter / 2f + (if (isLandscape) 20f else 24f) * s
      canvas.drawText("QUOTES PAKPAK", width / 2f, brandBaselineY, topBrandPaint)
    }

    val catPaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = accentColor
        textSize = ((if (isLandscape) 20f else 23f) * s).coerceAtLeast(11f)
        this.typeface = sansTypeface
        letterSpacing = 0.14f
        textAlign = Paint.Align.CENTER
      }
    val categoryY =
      if (config.showTopLogo) topOrnamentBottom + topLogoDiameter + topBrandTextH + 34f * s
      else topOrnamentBottom + 32f * s
    canvas.drawText(config.categoryLabel.uppercase(), width / 2f, categoryY, catPaint)

    // 5. Auto-fit Text Measurement so text NEVER overflows or overlaps header/footer
    val contentTop = categoryY + 30f * s
    val contentBottom = height - bottomReserved - 24f * s
    val availableHeight = max(80f, contentBottom - contentTop)
    val maxTextWidth = max(120, (width - marginX * 2f).toInt())

    val primaryText: String
    val secondaryText: String?
    when (config.languageMode) {
      PosterLanguageMode.PAKPAK_ONLY -> {
        primaryText = "“${config.pakpakText.trim()}”"
        secondaryText = null
      }
      PosterLanguageMode.INDONESIAN_ONLY -> {
        val indo = config.indonesianTranslation.trim()
        primaryText =
          if (indo.isNotEmpty()) "“$indo”" else "“${config.pakpakText.trim()}”"
        secondaryText = null
      }
      PosterLanguageMode.PAKPAK_AND_INDONESIAN -> {
        primaryText = "“${config.pakpakText.trim()}”"
        secondaryText = config.indonesianTranslation.trim().takeIf { it.isNotEmpty() }
      }
    }

    var candidatePrimaryPx = (if (isLandscape) 44f else 60f) * s * config.fontSizeMultiplier
    val minPrimaryPx = 13f * s

    lateinit var primaryLayout: StaticLayout
    var secondaryLayout: StaticLayout? = null
    lateinit var finalPrimaryPaint: TextPaint
    var finalSecondaryPaint: TextPaint? = null

    while (true) {
      val pPaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
          color = config.textColor.colorInt
          textSize = candidatePrimaryPx
          this.typeface = typeface
        }
      finalPrimaryPaint = pPaint
      primaryLayout =
        StaticLayout.Builder.obtain(primaryText, 0, primaryText.length, pPaint, maxTextWidth)
          .setAlignment(config.textAlignment.layoutAlign)
          .setLineSpacing(4f * s, 1.16f)
          .build()

      secondaryLayout =
        if (secondaryText != null) {
          val secPx = (candidatePrimaryPx * 0.58f).coerceIn(11f * s, 36f * s)
          val sPaint =
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
              color =
                Color.argb(
                  220,
                  Color.red(config.textColor.colorInt),
                  Color.green(config.textColor.colorInt),
                  Color.blue(config.textColor.colorInt),
                )
              textSize = secPx
              this.typeface = sansTypeface
            }
          finalSecondaryPaint = sPaint
          StaticLayout.Builder.obtain(secondaryText, 0, secondaryText.length, sPaint, maxTextWidth)
            .setAlignment(config.textAlignment.layoutAlign)
            .setLineSpacing(3f * s, 1.15f)
            .build()
        } else {
          finalSecondaryPaint = null
          null
        }

      val dividerGap = if (secondaryLayout != null) 40f * s else 0f
      val totalBlockH = primaryLayout.height + dividerGap + (secondaryLayout?.height ?: 0)
      if (totalBlockH <= availableHeight || candidatePrimaryPx <= minPrimaryPx) break
      candidatePrimaryPx = (candidatePrimaryPx - 2.5f * s).coerceAtLeast(minPrimaryPx)
    }

    val gap = if (secondaryLayout != null) 40f * s else 0f
    if (primaryLayout.height + gap + (secondaryLayout?.height ?: 0) > availableHeight) {
      val maxPrimaryBudget = if (secondaryLayout != null) availableHeight * 0.58f else availableHeight
      val primaryLineH = (primaryLayout.height.toFloat() / primaryLayout.lineCount.coerceAtLeast(1)).coerceAtLeast(1f)
      val maxPrimaryLines = (maxPrimaryBudget / primaryLineH).toInt().coerceAtLeast(1)
      primaryLayout =
        StaticLayout.Builder.obtain(primaryText, 0, primaryText.length, finalPrimaryPaint, maxTextWidth)
          .setAlignment(config.textAlignment.layoutAlign)
          .setLineSpacing(4f * s, 1.16f)
          .setMaxLines(maxPrimaryLines)
          .setEllipsize(TextUtils.TruncateAt.END)
          .build()

      val secPaint = finalSecondaryPaint
      val currentSecLayout = secondaryLayout
      if (secondaryText != null && secPaint != null && currentSecLayout != null) {
        val remBudget = (availableHeight - primaryLayout.height - gap).coerceAtLeast(20f * s)
        val secLineH =
          (currentSecLayout.height.toFloat() / currentSecLayout.lineCount.coerceAtLeast(1)).coerceAtLeast(1f)
        val maxSecLines = (remBudget / secLineH).toInt().coerceAtLeast(1)
        secondaryLayout =
          StaticLayout.Builder.obtain(secondaryText, 0, secondaryText.length, secPaint, maxTextWidth)
            .setAlignment(config.textAlignment.layoutAlign)
            .setLineSpacing(3f * s, 1.15f)
            .setMaxLines(maxSecLines)
            .setEllipsize(TextUtils.TruncateAt.END)
            .build()
      }
    }

    val dividerGap = if (secondaryLayout != null) 40f * s else 0f
    val totalBlockHeight = primaryLayout.height + dividerGap + (secondaryLayout?.height ?: 0)
    val startY =
      when (config.verticalPosition) {
        PosterVerticalPosition.TOP -> contentTop + 12f * s
        PosterVerticalPosition.CENTER ->
          contentTop + ((availableHeight - totalBlockHeight) / 2f).coerceAtLeast(0f)
        PosterVerticalPosition.BOTTOM ->
          (contentBottom - totalBlockHeight - 12f * s).coerceAtLeast(contentTop)
      }

    canvas.withTranslation(marginX, startY) {
      primaryLayout.draw(this)
    }

    if (secondaryLayout != null) {
      val divY = startY + primaryLayout.height + 18f * s
      val divPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = accentColor
          strokeWidth = max(1.5f, 3f * s)
        }
      val divStartX =
        when (config.textAlignment) {
          PosterTextAlignment.LEFT -> marginX
          PosterTextAlignment.CENTER -> width / 2f - 70f * s
          PosterTextAlignment.RIGHT -> width - marginX - 140f * s
        }
      canvas.drawLine(divStartX, divY, divStartX + 140f * s, divY, divPaint)

      canvas.withTranslation(marginX, divY + 20f * s) {
        secondaryLayout.draw(this)
      }
    }

    // 6. Optional App Logo & Title Footer
    if (config.showAppLogo) {
      val footerPaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
          color = accentColor
          textSize = (28f * s).coerceAtLeast(13f)
          this.typeface = cinzelTypeface
          letterSpacing = 0.22f
          textAlign = Paint.Align.CENTER
        }
      val footerY = height - (if (config.ornamentStyle == PosterOrnamentStyle.GEOMETRIC_PAKPAK) 88f else 56f) * s
      canvas.drawText("QUOTES PAKPAK", width / 2f, footerY, footerPaint)
    }

    return bitmap
  }

  private fun drawTemplateBackground(
    context: Context,
    canvas: Canvas,
    template: PosterTemplate,
    width: Int,
    height: Int,
  ) {
    when (template) {
      PosterTemplate.BUDAYA_PAKPAK -> {
        drawScaledDrawable(context, canvas, R.drawable.img_poster_oles_dark, width, height)
        canvas.drawRect(
          0f,
          0f,
          width.toFloat(),
          height.toFloat(),
          Paint().apply { color = Color.argb(95, 16, 12, 10) },
        )
      }
      PosterTemplate.KELUARGA -> {
        drawScaledDrawable(context, canvas, R.drawable.img_poster_ivory_gold, width, height)
      }
      PosterTemplate.KEHIDUPAN -> {
        drawScaledDrawable(context, canvas, R.drawable.img_poster_nature, width, height)
        canvas.drawRect(
          0f,
          0f,
          width.toFloat(),
          height.toFloat(),
          Paint().apply { color = Color.argb(122, 14, 18, 16) },
        )
      }
      else -> {
        val paint =
          Paint().apply {
            shader =
              LinearGradient(
                0f,
                0f,
                width.toFloat() * 0.45f,
                height.toFloat(),
                template.previewBgStartInt,
                template.previewBgEndInt,
                Shader.TileMode.CLAMP,
              )
          }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
      }
    }

    // Subtle thematic visual accents for specific templates that elevate composition without cluttering
    if (template == PosterTemplate.CINTA_ROMANTIS) {
      val glow =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.argb(40, 248, 215, 218)
          style = Paint.Style.STROKE
          strokeWidth = max(2f, width * 0.004f)
        }
      canvas.drawCircle(width * 0.88f, height * 0.14f, width * 0.16f, glow)
      canvas.drawCircle(width * 0.12f, height * 0.86f, width * 0.14f, glow)
    } else if (template == PosterTemplate.MOTIVASI || template == PosterTemplate.SEMANGAT_PERJUANGAN) {
      val stripe =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.argb(26, 227, 190, 75)
          strokeWidth = max(3f, width * 0.012f)
        }
      canvas.drawLine(0f, height * 0.06f, width.toFloat(), height * 0.06f, stripe)
      canvas.drawLine(0f, height * 0.94f, width.toFloat(), height * 0.94f, stripe)
    } else if (template == PosterTemplate.RINDU_KAMPUNG) {
      val horizon =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.argb(46, 227, 190, 75)
        }
      val hill =
        Path().apply {
          moveTo(0f, height.toFloat())
          lineTo(0f, height * 0.82f)
          quadTo(width * 0.35f, height * 0.72f, width * 0.65f, height * 0.80f)
          quadTo(width * 0.85f, height * 0.84f, width.toFloat(), height * 0.76f)
          lineTo(width.toFloat(), height.toFloat())
          close()
        }
      canvas.drawPath(hill, horizon)
    } else if (template == PosterTemplate.LUCU_HUMOR) {
      val dotPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.argb(38, 227, 190, 75)
        }
      canvas.drawCircle(width * 0.12f, height * 0.12f, width * 0.045f, dotPaint)
      canvas.drawCircle(width * 0.89f, height * 0.88f, width * 0.06f, dotPaint)
    }
  }

  private fun drawOrnament(
    canvas: Canvas,
    ornamentStyle: PosterOrnamentStyle,
    width: Int,
    height: Int,
    s: Float,
    template: PosterTemplate,
  ) {
    val accent =
      if (template.isLightBackground) {
        "#9E1B1E".toColorInt()
      } else {
        "#D4AF37".toColorInt()
      }
    when (ornamentStyle) {
      PosterOrnamentStyle.NONE -> Unit
      PosterOrnamentStyle.MINIMAL_LINE -> {
        val p =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            style = Paint.Style.STROKE
            strokeWidth = max(1.5f, 3f * s)
          }
        val pad = 34f * s
        canvas.drawRect(pad, pad, width - pad, height - pad, p)
      }
      PosterOrnamentStyle.GOLD_FRAME -> {
        val p =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = "#D4AF37".toColorInt()
            style = Paint.Style.STROKE
            strokeWidth = max(2f, 7f * s)
          }
        val outer = 36f * s
        canvas.drawRect(outer, outer, width - outer, height - outer, p)
        p.strokeWidth = max(1.2f, 2.5f * s)
        val inner = 54f * s
        canvas.drawRect(inner, inner, width - inner, height - inner, p)
      }
      PosterOrnamentStyle.GEOMETRIC_PAKPAK -> {
        drawGeometricStrip(canvas, width, 46f * s, s)
        drawGeometricStrip(canvas, width, height - 62f * s, s)
      }
    }
  }

  private fun drawGeometricStrip(canvas: Canvas, width: Int, topY: Float, s: Float) {
    val crimson = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = "#9E1B1E".toColorInt() }
    val gold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = "#D4AF37".toColorInt() }
    val ivory = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = "#FAF6EE".toColorInt() }
    val step = 52f * s
    var x = 60f * s
    var idx = 0
    while (x < width - 60f * s) {
      val cx = x + step / 2f
      val cy = topY + 12f * s
      val halfW = 16f * s
      val halfH = 10f * s
      val path =
        Path().apply {
          moveTo(cx, cy - halfH)
          lineTo(cx + halfW, cy)
          lineTo(cx, cy + halfH)
          lineTo(cx - halfW, cy)
          close()
        }
      canvas.drawPath(path, if (idx % 2 == 0) crimson else gold)
      canvas.drawCircle(cx, cy, max(1.5f, 3f * s), ivory)
      x += step
      idx++
    }
  }

  private fun resolveAccentColor(
    template: PosterTemplate,
    textColor: PosterTextColor,
    hasCustomPhoto: Boolean,
  ): Int {
    return if (!hasCustomPhoto && (template.isLightBackground || textColor == PosterTextColor.OBSIDIAN)) {
      "#9E1B1E".toColorInt()
    } else {
      "#E3BE4B".toColorInt()
    }
  }

  private fun loadFont(context: Context, fontResId: Int, fallback: Typeface): Typeface {
    fontCache[fontResId]?.let { return it }
    val loaded =
      try {
        ResourcesCompat.getFont(context, fontResId)
      } catch (e: Exception) {
        if (BuildConfig.DEBUG) {
          Log.w("PosterBitmapRenderer", "Font load fallback for $fontResId: ${e.message}")
        }
        null
      }
    if (loaded != null) {
      return fontCache.putIfAbsent(fontResId, loaded) ?: loaded
    }
    return fallback
  }

  private fun drawScaledDrawable(
    context: Context,
    canvas: Canvas,
    resId: Int,
    width: Int,
    height: Int,
  ) {
    try {
      val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      BitmapFactory.decodeResource(context.resources, resId, boundsOpts)
      var sample = 1
      if (boundsOpts.outWidth > 0 && boundsOpts.outHeight > 0) {
        while (boundsOpts.outWidth / (sample * 2) >= width && boundsOpts.outHeight / (sample * 2) >= height) {
          sample *= 2
        }
      }
      val decodeOpts =
        BitmapFactory.Options().apply {
          inSampleSize = sample
          inPreferredConfig = Bitmap.Config.RGB_565
        }
      val bmp = BitmapFactory.decodeResource(context.resources, resId, decodeOpts) ?: return
      try {
        drawBitmapCenterCrop(canvas, bmp, width, height)
      } finally {
        if (!bmp.isRecycled) bmp.recycle()
      }
    } catch (t: Throwable) {
      if (BuildConfig.DEBUG) {
        Log.w("PosterBitmapRenderer", "drawScaledDrawable fallback: ${t.message}")
      }
    }
  }

  private fun drawBitmapCenterCrop(canvas: Canvas, bmp: Bitmap, width: Int, height: Int) {
    if (bmp.isRecycled || bmp.width <= 0 || bmp.height <= 0 || width <= 0 || height <= 0) return
    val scale = max(width.toFloat() / bmp.width.toFloat(), height.toFloat() / bmp.height.toFloat())
    val cropW = (width / scale).toInt().coerceIn(1, bmp.width)
    val cropH = (height / scale).toInt().coerceIn(1, bmp.height)
    val left = ((bmp.width - cropW) / 2).coerceAtLeast(0)
    val top = ((bmp.height - cropH) / 2).coerceAtLeast(0)
    val srcRect = Rect(left, top, min(bmp.width, left + cropW), min(bmp.height, top + cropH))
    val dstRect = Rect(0, 0, width, height)
    canvas.drawBitmap(bmp, srcRect, dstRect, null)
  }

  fun drawCircularEmblem(
    context: Context,
    canvas: Canvas,
    resId: Int,
    centerX: Float,
    centerY: Float,
    diameter: Float,
    borderColor: Int,
    borderWidth: Float,
  ) {
    try {
      val reqPx = diameter.toInt().coerceAtLeast(24)
      val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      BitmapFactory.decodeResource(context.resources, resId, boundsOpts)
      var sample = 1
      if (boundsOpts.outWidth > 0 && boundsOpts.outHeight > 0) {
        while (boundsOpts.outWidth / (sample * 2) >= reqPx && boundsOpts.outHeight / (sample * 2) >= reqPx) {
          sample *= 2
        }
      }
      val bmp =
        BitmapFactory.decodeResource(
          context.resources,
          resId,
          BitmapFactory.Options().apply { inSampleSize = sample },
        ) ?: return
      try {
        val radius = diameter / 2f
        val clipPath = Path().apply { addCircle(centerX, centerY, radius, Path.Direction.CW) }
        val dstRect = RectF(centerX - radius, centerY - radius, centerX + radius, centerY + radius)
        val saveCount = canvas.save()
        canvas.clipPath(clipPath)
        val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(bmp, null, dstRect, bitmapPaint)
        canvas.restoreToCount(saveCount)

        val ringPaint =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderColor
            style = Paint.Style.STROKE
            strokeWidth = borderWidth
          }
        canvas.drawCircle(centerX, centerY, radius, ringPaint)
      } finally {
        if (!bmp.isRecycled) bmp.recycle()
      }
    } catch (t: Throwable) {
      if (BuildConfig.DEBUG) {
        Log.w("PosterBitmapRenderer", "drawCircularEmblem fallback: ${t.message}")
      }
    }
  }

  private fun decodeSampledUriBitmap(
    context: Context,
    uri: Uri,
    reqWidth: Int,
    reqHeight: Int,
  ): Bitmap? {
    return try {
      val resolver = context.contentResolver
      val exifOrientation = DesignCanvasRenderer.readExifOrientation(resolver, uri)
      val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
      if (opts.outWidth <= 0 || opts.outHeight <= 0) return null
      var sample = 1
      while (opts.outWidth / (sample * 2) >= reqWidth && opts.outHeight / (sample * 2) >= reqHeight) {
        sample *= 2
      }
      val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
      val decoded =
        resolver.openInputStream(uri)?.use {
          BitmapFactory.decodeStream(it, null, decodeOpts)
        } ?: return null
      DesignCanvasRenderer.applyExifOrientation(decoded, exifOrientation)
    } catch (t: Throwable) {
      if (BuildConfig.DEBUG) {
        Log.w("PosterBitmapRenderer", "decodeSampledUriBitmap failed: ${t.message}")
      }
      null
    }
  }

  fun savePosterToCacheForSharing(
    context: Context,
    bitmap: Bitmap,
    format: com.example.creator.ExportFormat = com.example.creator.ExportFormat.PNG,
    jpgQuality: Int = 95,
  ): Uri {
    val dir = File(context.cacheDir, "posters").apply { mkdirs() }
    val existing = dir.listFiles()?.sortedByDescending { it.lastModified() }.orEmpty()
    existing.drop(6).forEach { runCatching { it.delete() } }

    val file = File(dir, "quotes_pakpak_${System.currentTimeMillis()}.${format.extension}")
    val compressFmt =
      if (format == com.example.creator.ExportFormat.JPG) Bitmap.CompressFormat.JPEG else Bitmap.CompressFormat.PNG
    val quality = if (format == com.example.creator.ExportFormat.JPG) jpgQuality.coerceIn(75, 100) else 100
    FileOutputStream(file).use { out -> bitmap.compress(compressFmt, quality, out) }
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
  }

  fun sharePosterBitmap(
    context: Context,
    bitmap: Bitmap,
    quoteCaption: String,
    format: com.example.creator.ExportFormat = com.example.creator.ExportFormat.PNG,
    jpgQuality: Int = 95,
  ): Result<Unit> {
    return runCatching {
      val uri = savePosterToCacheForSharing(context, bitmap, format, jpgQuality)
      val intent =
        Intent(Intent.ACTION_SEND).apply {
          type = format.mimeType
          putExtra(Intent.EXTRA_STREAM, uri)
          putExtra(Intent.EXTRA_TEXT, quoteCaption)
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
      val chooser = Intent.createChooser(intent, "Bagikan Karya Quotes Pakpak").apply {
        if (context.findActivity() == null) {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      }
      context.startActivity(chooser)
    }
  }

  fun savePosterToGalleryQPlus(
    context: Context,
    bitmap: Bitmap,
    format: com.example.creator.ExportFormat = com.example.creator.ExportFormat.PNG,
    jpgQuality: Int = 95,
  ): Result<String?> {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
      return Result.success(null)
    }
    return try {
      val filename = "QuotesPakpak_${System.currentTimeMillis()}.${format.extension}"
      val values =
        ContentValues().apply {
          put(MediaStore.Images.Media.DISPLAY_NAME, filename)
          put(MediaStore.Images.Media.MIME_TYPE, format.mimeType)
          put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Quotes Pakpak")
          put(MediaStore.Images.Media.IS_PENDING, 1)
        }
      val resolver = context.contentResolver
      val uri =
        resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
          ?: return Result.failure(IllegalStateException("Gagal membuat berkas gambar di galeri."))
      val compressFmt =
        if (format == com.example.creator.ExportFormat.JPG) Bitmap.CompressFormat.JPEG else Bitmap.CompressFormat.PNG
      val quality = if (format == com.example.creator.ExportFormat.JPG) jpgQuality.coerceIn(75, 100) else 100
      try {
        resolver.openOutputStream(uri)?.use { out ->
          bitmap.compress(compressFmt, quality, out)
        } ?: throw IllegalStateException("Gagal menulis berkas gambar ke galeri.")
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        Result.success(filename)
      } catch (writeErr: Exception) {
        runCatching { resolver.delete(uri, null, null) }
        Result.failure(writeErr)
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }
}
