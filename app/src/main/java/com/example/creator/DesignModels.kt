package com.example.creator

import android.text.Layout
import com.example.R
import java.util.UUID

enum class CanvasRatio(
  val label: String,
  val shortLabel: String,
  val widthPx: Int,
  val heightPx: Int,
) {
  RATIO_1_1("Persegi 1:1", "1:1", 1080, 1080),
  RATIO_4_5("Potret 4:5", "4:5", 1080, 1350),
  RATIO_9_16("Story 9:16", "9:16", 1080, 1920),
  RATIO_16_9("Lanskap 16:9", "16:9", 1920, 1080);

  val aspectRatio: Float
    get() = widthPx.toFloat() / heightPx.toFloat()
}

enum class ExportResolution(
  val label: String,
  val scaleMultiplier: Float,
) {
  STANDARD("Standar", 1.0f),
  HIGH("Tinggi", 1.5f),
  ULTRA("Ultra", 2.0f),
}

enum class ExportFormat(
  val label: String,
  val extension: String,
  val mimeType: String,
) {
  PNG("PNG (HD Tajam)", "png", "image/png"),
  JPG("JPG (Hemat Ruang)", "jpg", "image/jpeg"),
}

enum class ProjectStatus(val label: String) {
  DRAFT("Draft"),
  COMPLETED("Karya Selesai"),
}

enum class FontStyleGroup(val label: String) {
  MODERN("Modern"),
  MINIMALIS("Minimalis"),
  ELEGAN("Elegan"),
  KLASIK("Klasik"),
  FORMAL("Formal"),
  ROMANTIS("Romantis"),
  DEKORATIF("Dekoratif"),
  KALIGRAFI("Kaligrafi"),
}

enum class CreatorFont(
  val label: String,
  val fontResId: Int,
  val styleGroup: FontStyleGroup,
) {
  JAKARTA("Plus Jakarta", R.font.plus_jakarta_sans, FontStyleGroup.MODERN),
  MONTSERRAT("Montserrat", R.font.montserrat, FontStyleGroup.MODERN),
  INTER("Inter", R.font.inter, FontStyleGroup.MINIMALIS),
  PLAYFAIR("Playfair", R.font.playfair_display, FontStyleGroup.ELEGAN),
  CORMORANT("Cormorant", R.font.cormorant_garamond, FontStyleGroup.ELEGAN),
  LORA("Lora", R.font.lora, FontStyleGroup.KLASIK),
  MERRIWEATHER("Merriweather", R.font.merriweather, FontStyleGroup.KLASIK),
  CINZEL("Cinzel", R.font.cinzel, FontStyleGroup.FORMAL),
  EB_GARAMOND("EB Garamond", R.font.eb_garamond, FontStyleGroup.FORMAL),
  GREAT_VIBES("Great Vibes", R.font.great_vibes, FontStyleGroup.ROMANTIS),
  ABRIL_FATFACE("Abril Fatface", R.font.abril_fatface, FontStyleGroup.DEKORATIF),
  DANCING_SCRIPT("Dancing Script", R.font.dancing_script, FontStyleGroup.KALIGRAFI),
}

enum class CreatorTextAlign(val label: String, val layoutAlign: Layout.Alignment) {
  LEFT("Kiri", Layout.Alignment.ALIGN_NORMAL),
  CENTER("Tengah", Layout.Alignment.ALIGN_CENTER),
  RIGHT("Kanan", Layout.Alignment.ALIGN_OPPOSITE),
}

enum class CreatorPhotoFilter(val label: String) {
  NONE("Asli"),
  WARM("Hangat"),
  COOL("Sejuk"),
  BW("B&W"),
  SEPIA("Sepia"),
  VIVID("Tajam"),
}

enum class CreatorBlendMode(val label: String) {
  NORMAL("Normal"),
  MULTIPLY("Multiply"),
  SCREEN("Screen"),
  OVERLAY("Overlay"),
  DARKEN("Darken"),
  LIGHTEN("Lighten"),
}

enum class CropAspectPreset(val label: String, val targetAspectRatio: Float?) {
  FREE("Bebas", null),
  SQUARE("1:1", 1f),
  PORTRAIT("4:5", 0.8f),
  CLASSIC("4:3", 4f / 3f),
  WIDE("16:9", 16f / 9f),
}

enum class CreatorTexture(val label: String) {
  NONE("Tanpa Tekstur"),
  PAPER("Kertas Serat"),
  CANVAS("Kanvas Lukis"),
  GRAIN("Film Halus"),
  OLES_WEAVE("Tenun Pakpak"),
}

enum class BackgroundMode(val label: String) {
  SOLID("Warna Polos"),
  GRADIENT("Gradasi"),
  IMAGE("Foto Galeri"),
}

enum class OrnamentCategory(val label: String) {
  PAKPAK("Budaya & Logo Pakpak"),
  FRAME("Bingkai"),
  GEOMETRIC("Bentuk Geometris"),
  STICKERS("Stiker"),
  DECOR("Garis & Dekorasi"),
}

enum class PakpakOrnamentElement(
  val label: String,
  val category: OrnamentCategory,
  val defaultPrimaryColor: Long,
  val defaultSecondaryColor: Long,
) {
  // Elemen identitas budaya Pakpak (Merah, Hitam, Putih, Emas, emblem resmi & siluet arsitektur Sapo)
  LOGO_QUOTES_PAKPAK("Logo QUOTES PAKPAK", OrnamentCategory.PAKPAK, 0xFFE3BE4B, 0xFF9E1B1E),
  SAPO_PAKPAK("Siluet Sapo Pakpak", OrnamentCategory.PAKPAK, 0xFFE3BE4B, 0xFF9E1B1E),
  OLES_PAKPAK_STRIP("Pita 4 Warna Pakpak", OrnamentCategory.PAKPAK, 0xFF9E1B1E, 0xFFE3BE4B),
  BINTANG_NJUAH("Bintang Penjuru Njuah", OrnamentCategory.PAKPAK, 0xFFE3BE4B, 0xFFFAF6EE),
  PUNCAK_SAPO("Mahkota Atap Sapo", OrnamentCategory.PAKPAK, 0xFFE3BE4B, 0xFF9E1B1E),
  STIKER_NJUAH("Stiker Njuah-njuah!", OrnamentCategory.PAKPAK, 0xFF9E1B1E, 0xFFE3BE4B),
  STIKER_LIAS_ATE("Stiker Lias Ate!", OrnamentCategory.PAKPAK, 0xFF1C1714, 0xFFE3BE4B),
  STIKER_SEGEL_PAKPAK("Segel Asli Pakpak", OrnamentCategory.PAKPAK, 0xFF9E1B1E, 0xFFE3BE4B),

  // Bingkai dekoratif & foto
  BINGKAI_EMAS_GANDA("Bingkai Emas Ganda", OrnamentCategory.FRAME, 0xFFD4AF37, 0xFF9E1B1E),
  BINGKAI_SIKU_KLASIK("Bingkai Siku Klasik", OrnamentCategory.FRAME, 0xFFE3BE4B, 0xFFFAF6EE),
  BINGKAI_GARIS_HALUS("Bingkai Garis Halus", OrnamentCategory.FRAME, 0xFFFAF6EE, 0xFFE3BE4B),
  BINGKAI_POLAROID("Bingkai Polaroid", OrnamentCategory.FRAME, 0xFFFAF6EE, 0xFF1C1714),
  BINGKAI_EDITORIAL("Bingkai Editorial", OrnamentCategory.FRAME, 0xFFE3BE4B, 0xFF9E1B1E),

  // Bentuk geometris
  KOTAK_ISI("Kotak Penuh", OrnamentCategory.GEOMETRIC, 0xFF9E1B1E, 0xFFE3BE4B),
  KOTAK_GARIS("Kotak Bingkai", OrnamentCategory.GEOMETRIC, 0xFFE3BE4B, 0xFFFFFFFF),
  LINGKARAN_ISI("Lingkaran Penuh", OrnamentCategory.GEOMETRIC, 0xFF9E1B1E, 0xFFE3BE4B),
  LINGKARAN_CINCIN("Cincin Lingkaran", OrnamentCategory.GEOMETRIC, 0xFFE3BE4B, 0xFFFAF6EE),
  BELAH_KETUPAT("Belah Ketupat", OrnamentCategory.GEOMETRIC, 0xFFE3BE4B, 0xFF9E1B1E),
  SEGITIGA("Segitiga", OrnamentCategory.GEOMETRIC, 0xFFE3BE4B, 0xFF1C1714),
  KAPSUL_ISI("Kapsul Penuh", OrnamentCategory.GEOMETRIC, 0xFF9E1B1E, 0xFFE3BE4B),
  HEKSAGON("Heksagon", OrnamentCategory.GEOMETRIC, 0xFFE3BE4B, 0xFF1C1714),

  // Stiker kreatif
  STIKER_PITA_EMAS("Pita Emas", OrnamentCategory.STICKERS, 0xFFE3BE4B, 0xFF9E1B1E),
  STIKER_BINTANG_5("Bintang Lima", OrnamentCategory.STICKERS, 0xFFE3BE4B, 0xFFFAF6EE),
  STIKER_DELENG("Siluet Bukit Deleng", OrnamentCategory.STICKERS, 0xFF1B3B2B, 0xFFE3BE4B),

  // Garis dan elemen dekorasi modern
  GARIS_BERLIAN("Garis Berlian", OrnamentCategory.DECOR, 0xFFE3BE4B, 0xFF9E1B1E),
  GARIS_TUNGGAL("Garis Lurus", OrnamentCategory.DECOR, 0xFFFAF6EE, 0xFFE3BE4B),
  TANDA_KUTIP("Tanda Kutip", OrnamentCategory.DECOR, 0xFFE3BE4B, 0xFF9E1B1E),
  LENCANA_PILL("Pita Lencana", OrnamentCategory.DECOR, 0xFF1C1714, 0xFFE3BE4B),
  SIMBOL_KILAU("Simbol Kilau", OrnamentCategory.DECOR, 0xFFE3BE4B, 0xFFFAF6EE),
  SIMBOL_HATI("Simbol Hati", OrnamentCategory.DECOR, 0xFF9E1B1E, 0xFFE3BE4B),
  DEKOR_SUDUT_MODERN("Dekor Sudut Modern", OrnamentCategory.DECOR, 0xFFE3BE4B, 0xFF9E1B1E),
}

enum class ColorPaletteGroup(val label: String) {
  MERAH("Merah"),
  HITAM("Hitam"),
  PUTIH("Putih"),
  EMAS("Emas"),
  PASTEL("Pastel"),
  ELEGAN("Elegan"),
  MODERN("Modern"),
}

data class ColorComboPreset(
  val name: String,
  val bgStartArgb: Long,
  val bgEndArgb: Long,
  val textColorArgb: Long,
  val accentColorArgb: Long,
)

object CreatorPalette {
  val pakpakColors: List<Pair<String, Long>> =
    listOf(
      "Merah Pakpak" to 0xFF9E1B1E,
      "Hitam Obsidian" to 0xFF1C1714,
      "Putih Gading" to 0xFFFAF6EE,
      "Putih Murni" to 0xFFFFFFFF,
      "Emas Pakpak" to 0xFFE3BE4B,
      "Terakota" to 0xFF8C3B2B,
      "Hutan Deleng" to 0xFF1B3B2B,
      "Biru Senja" to 0xFF1E3554,
      "Mawar Gelap" to 0xFF5D1D2C,
      "Perak" to 0xFFD9DEE5,
    )

  val groupedColors: Map<ColorPaletteGroup, List<Pair<String, Long>>> =
    mapOf(
      ColorPaletteGroup.MERAH to
        listOf(
          "Merah Pakpak" to 0xFF9E1B1E,
          "Merah Marun" to 0xFF6B1014,
          "Merah Karmin" to 0xFFC62828,
          "Terakota" to 0xFF8C3B2B,
        ),
      ColorPaletteGroup.HITAM to
        listOf(
          "Hitam Obsidian" to 0xFF14110F,
          "Hitam Arang" to 0xFF1E1916,
          "Abu Gelap" to 0xFF2D2724,
          "Grafit" to 0xFF3A3A40,
        ),
      ColorPaletteGroup.PUTIH to
        listOf(
          "Putih Murni" to 0xFFFFFFFF,
          "Putih Gading" to 0xFFFAF6EE,
          "Krem Hangat" to 0xFFF3EBDD,
          "Abu Terang" to 0xFFE8EAED,
        ),
      ColorPaletteGroup.EMAS to
        listOf(
          "Emas Pakpak" to 0xFFE3BE4B,
          "Emas Klasik" to 0xFFD4AF37,
          "Kuning Madu" to 0xFFF2C94C,
          "Perunggu Hangat" to 0xFFB88E1A,
        ),
      ColorPaletteGroup.PASTEL to
        listOf(
          "Pastel Mawar" to 0xFFF8D7DA,
          "Pastel Persik" to 0xFFFFE5CC,
          "Pastel Sage" to 0xFFD8E8D8,
          "Pastel Langit" to 0xFFD6E6F2,
          "Pastel Lavender" to 0xFFE4DDF4,
        ),
      ColorPaletteGroup.ELEGAN to
        listOf(
          "Zamrud Gelap" to 0xFF1B3B2B,
          "Biru Tengah Malam" to 0xFF16243D,
          "Burgundy" to 0xFF5D1D2C,
          "Sampanye" to 0xFFE8D8B9,
        ),
      ColorPaletteGroup.MODERN to
        listOf(
          "Biru Elektrik" to 0xFF2563EB,
          "Teal Modern" to 0xFF0D9488,
          "Koral Cerah" to 0xFFE11D48,
          "Perak Dingin" to 0xFFD9DEE5,
        ),
    )

  val colorCombinations: List<ColorComboPreset> =
    listOf(
      ColorComboPreset("Adat Pakpak", 0xFF281715, 0xFF100C0B, 0xFFFAF6EE, 0xFFE3BE4B),
      ColorComboPreset("Merah Berani", 0xFFA61D21, 0xFF470B0D, 0xFFFFFFFF, 0xFFE3BE4B),
      ColorComboPreset("Gading Klasik", 0xFFFAF5EA, 0xFFE9DFCE, 0xFF1C1714, 0xFF9E1B1E),
      ColorComboPreset("Emas Malam", 0xFF33270B, 0xFF130E05, 0xFFFFF4D6, 0xFFE3BE4B),
      ColorComboPreset("Hutan Deleng", 0xFF1B3B2B, 0xFF0C1A13, 0xFFFAF6EE, 0xFFE3BE4B),
      ColorComboPreset("Senja Romantis", 0xFF6B2235, 0xFF280B13, 0xFFFAF6EE, 0xFFF8D7DA),
      ColorComboPreset("Pastel Lembut", 0xFFFDF1EC, 0xFFF5DFD6, 0xFF3E2723, 0xFF9E1B1E),
      ColorComboPreset("Minimal Bersih", 0xFFFFFFFF, 0xFFF2EFE9, 0xFF1C1714, 0xFFB88E1A),
    )

  val gradientPresets: List<Triple<String, Long, Long>> =
    listOf(
      Triple("Obsidian Adat", 0xFF281715, 0xFF100C0B),
      Triple("Merah Pakpak", 0xFFA61D21, 0xFF470B0D),
      Triple("Emas Malam", 0xFF33270B, 0xFF130E05),
      Triple("Kertas Gading", 0xFFFAF5EA, 0xFFE9DFCE),
      Triple("Hutan Deleng", 0xFF1B3B2B, 0xFF0C1A13),
      Triple("Senja Danau", 0xFF1E3554, 0xFF0E1826),
      Triple("Mawar Hangat", 0xFF6B2235, 0xFF280B13),
      Triple("Putih Minimal", 0xFFFFFFFF, 0xFFF2EFE9),
      Triple("Pastel Mawar", 0xFFFBE7EB, 0xFFF3C6CF),
      Triple("Pastel Sage", 0xFFE4F0E6, 0xFFC7DEC9),
      Triple("Modern Slate", 0xFF1E293B, 0xFF0F172A),
      Triple("Terakota Senja", 0xFF9C4221, 0xFF3B1509),
    )
}

data class CanvasBackground(
  val mode: BackgroundMode = BackgroundMode.SOLID,
  val solidColorArgb: Long = 0xFFFFFFFF,
  val gradientStartArgb: Long = 0xFF281715,
  val gradientEndArgb: Long = 0xFF100C0B,
  val gradientAngleDeg: Float = 135f,
  val imageLocalPath: String? = null,
  val imageDimmerAlpha: Float = 0.28f,
  val imageBlurAmount: Float = 0f,
  val imageScale: Float = 1f,
  val imageOffsetXFraction: Float = 0f,
  val imageOffsetYFraction: Float = 0f,
  val imageRotationDeg: Float = 0f,
  val imageFilter: CreatorPhotoFilter = CreatorPhotoFilter.NONE,
  val imageBrightness: Float = 0f,
  val imageContrast: Float = 1f,
  val imageSaturation: Float = 1f,
  val imageExposure: Float = 0f,
  val imageTemperature: Float = 0f,
  val imageSharpness: Float = 0f,
  val imageVignette: Float = 0f,
  val texturePattern: CreatorTexture = CreatorTexture.NONE,
  val textureAlpha: Float = 0.22f,
)

sealed class DesignLayer {
  abstract val id: String
  abstract val name: String
  abstract val xFraction: Float
  abstract val yFraction: Float
  abstract val scale: Float
  abstract val rotationDeg: Float
  abstract val opacity: Float
  abstract val isLocked: Boolean
  abstract val isVisible: Boolean

  fun copyTransform(
    name: String = this.name,
    xFraction: Float = this.xFraction,
    yFraction: Float = this.yFraction,
    scale: Float = this.scale,
    rotationDeg: Float = this.rotationDeg,
    opacity: Float = this.opacity,
    isLocked: Boolean = this.isLocked,
    isVisible: Boolean = this.isVisible,
  ): DesignLayer =
    when (this) {
      is TextLayer ->
        copy(
          name = name,
          xFraction = xFraction,
          yFraction = yFraction,
          scale = scale,
          rotationDeg = rotationDeg,
          opacity = opacity,
          isLocked = isLocked,
          isVisible = isVisible,
        )
      is ImageLayer ->
        copy(
          name = name,
          xFraction = xFraction,
          yFraction = yFraction,
          scale = scale,
          rotationDeg = rotationDeg,
          opacity = opacity,
          isLocked = isLocked,
          isVisible = isVisible,
        )
      is OrnamentLayer ->
        copy(
          name = name,
          xFraction = xFraction,
          yFraction = yFraction,
          scale = scale,
          rotationDeg = rotationDeg,
          opacity = opacity,
          isLocked = isLocked,
          isVisible = isVisible,
        )
    }

  fun duplicateWithNewId(): DesignLayer {
    val newId = UUID.randomUUID().toString()
    val shiftedX = (xFraction + 0.04f).coerceIn(0.08f, 0.92f)
    val shiftedY = (yFraction + 0.04f).coerceIn(0.08f, 0.92f)
    return when (this) {
      is TextLayer ->
        copy(id = newId, name = "$name (Salinan)", xFraction = shiftedX, yFraction = shiftedY, isLocked = false)
      is ImageLayer ->
        copy(id = newId, name = "$name (Salinan)", xFraction = shiftedX, yFraction = shiftedY, isLocked = false)
      is OrnamentLayer ->
        copy(id = newId, name = "$name (Salinan)", xFraction = shiftedX, yFraction = shiftedY, isLocked = false)
    }
  }
}

data class TextLayer(
  override val id: String = UUID.randomUUID().toString(),
  override val name: String = "Teks",
  override val xFraction: Float = 0.5f,
  override val yFraction: Float = 0.48f,
  override val scale: Float = 1.0f,
  override val rotationDeg: Float = 0f,
  override val opacity: Float = 1.0f,
  override val isLocked: Boolean = false,
  override val isVisible: Boolean = true,
  val text: String = "Njuah-njuah mo kita karina",
  val font: CreatorFont = CreatorFont.PLAYFAIR,
  val fontSizeSp: Float = 44f,
  val colorArgb: Long = 0xFF1C1714,
  val isBold: Boolean = false,
  val isItalic: Boolean = false,
  val isUppercase: Boolean = false,
  val alignment: CreatorTextAlign = CreatorTextAlign.CENTER,
  val lineHeightMultiplier: Float = 1.2f,
  val letterSpacingEm: Float = 0f,
  val outlineWidthPx: Float = 0f,
  val outlineColorArgb: Long = 0xFF1C1714,
  val shadowRadius: Float = 0f,
  val shadowOffsetX: Float = 0f,
  val shadowOffsetY: Float = 2f,
  val shadowColorArgb: Long = 0x99000000,
  val backgroundColorArgb: Long? = null,
  val backgroundAlpha: Float = 0.72f,
  val backgroundCornerRadiusDp: Float = 16f,
  val widthFraction: Float = 0.80f,
) : DesignLayer()

data class ImageLayer(
  override val id: String = UUID.randomUUID().toString(),
  override val name: String = "Foto",
  override val xFraction: Float = 0.5f,
  override val yFraction: Float = 0.5f,
  override val scale: Float = 1.0f,
  override val rotationDeg: Float = 0f,
  override val opacity: Float = 1.0f,
  override val isLocked: Boolean = false,
  override val isVisible: Boolean = true,
  val localPath: String,
  val widthFraction: Float = 0.56f,
  val aspectRatio: Float = 1.0f,
  val cropLeft: Float = 0f,
  val cropTop: Float = 0f,
  val cropRight: Float = 1f,
  val cropBottom: Float = 1f,
  val cropPreset: CropAspectPreset = CropAspectPreset.FREE,
  val flipHorizontal: Boolean = false,
  val flipVertical: Boolean = false,
  val cornerRadiusFraction: Float = 0.04f,
  val filter: CreatorPhotoFilter = CreatorPhotoFilter.NONE,
  val brightness: Float = 0f,
  val contrast: Float = 1f,
  val saturation: Float = 1f,
  val exposure: Float = 0f,
  val temperature: Float = 0f,
  val sharpness: Float = 0f,
  val vignetteAmount: Float = 0f,
  val blendMode: CreatorBlendMode = CreatorBlendMode.NORMAL,
) : DesignLayer()

data class OrnamentLayer(
  override val id: String = UUID.randomUUID().toString(),
  override val name: String = "Ornamen",
  override val xFraction: Float = 0.5f,
  override val yFraction: Float = 0.5f,
  override val scale: Float = 1.0f,
  override val rotationDeg: Float = 0f,
  override val opacity: Float = 1.0f,
  override val isLocked: Boolean = false,
  override val isVisible: Boolean = true,
  val element: PakpakOrnamentElement = PakpakOrnamentElement.SAPO_PAKPAK,
  val primaryColorArgb: Long = element.defaultPrimaryColor,
  val secondaryColorArgb: Long = element.defaultSecondaryColor,
  val sizeFraction: Float = 0.24f,
) : DesignLayer()

data class DesignProject(
  val id: String = UUID.randomUUID().toString(),
  val title: String = "Karya Pakpak",
  val status: ProjectStatus = ProjectStatus.DRAFT,
  val createdAtMs: Long = System.currentTimeMillis(),
  val updatedAtMs: Long = System.currentTimeMillis(),
  val canvasRatio: CanvasRatio = CanvasRatio.RATIO_1_1,
  val background: CanvasBackground = CanvasBackground(),
  val showTopPakpakLogo: Boolean = false,
  val showBottomWatermark: Boolean = false,
  val thumbnailPath: String? = null,
  val layers: List<DesignLayer> = emptyList(),
) {
  companion object {
    fun blank(canvasRatio: CanvasRatio = CanvasRatio.RATIO_1_1): DesignProject =
      DesignProject(canvasRatio = canvasRatio)

    fun defaultStarterLayers(): List<DesignLayer> =
      listOf(
        OrnamentLayer(
          id = "starter_frame",
          name = "Bingkai Emas",
          xFraction = 0.5f,
          yFraction = 0.5f,
          sizeFraction = 0.90f,
          element = PakpakOrnamentElement.BINGKAI_EMAS_GANDA,
          primaryColorArgb = 0xFFD4AF37,
          secondaryColorArgb = 0xFF9E1B1E,
        ),
        OrnamentLayer(
          id = "starter_sapo",
          name = "Siluet Sapo Pakpak",
          xFraction = 0.5f,
          yFraction = 0.24f,
          sizeFraction = 0.20f,
          element = PakpakOrnamentElement.SAPO_PAKPAK,
          primaryColorArgb = 0xFFE3BE4B,
          secondaryColorArgb = 0xFF9E1B1E,
        ),
        TextLayer(
          id = "starter_quote",
          name = "Teks Utama",
          xFraction = 0.5f,
          yFraction = 0.52f,
          text = "Njuah-njuah mo kita karina,\ntetaplah rendah hati di mana pun melangkah.",
          font = CreatorFont.PLAYFAIR,
          fontSizeSp = 44f,
          colorArgb = 0xFFFAF6EE,
        ),
        TextLayer(
          id = "starter_caption",
          name = "Subteks / Penulis",
          xFraction = 0.5f,
          yFraction = 0.77f,
          text = "— Karya Anak Pakpak —",
          font = CreatorFont.JAKARTA,
          fontSizeSp = 24f,
          colorArgb = 0xFFE3BE4B,
          letterSpacingEm = 0.08f,
        ),
      )
  }
}

data class SavedDesignSummary(
  val id: String,
  val title: String,
  val status: ProjectStatus,
  val createdAtMs: Long,
  val updatedAtMs: Long,
  val ratio: CanvasRatio,
  val layerCount: Int,
  val thumbnailPath: String? = null,
)
