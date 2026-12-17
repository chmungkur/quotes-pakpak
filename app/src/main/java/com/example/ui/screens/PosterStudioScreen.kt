package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ViewQuilt
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.poster.PosterBitmapRenderer
import com.example.poster.PosterFontOption
import com.example.poster.PosterFormat
import com.example.poster.PosterLanguageMode
import com.example.poster.PosterLayoutStyle
import com.example.poster.PosterMode
import com.example.poster.PosterOrnamentStyle
import com.example.poster.PosterRenderConfig
import com.example.poster.PosterTemplate
import com.example.poster.PosterTextAlignment
import com.example.poster.PosterTextColor
import com.example.poster.PosterVerticalPosition
import com.example.ui.components.AnimatedActionIconButton
import com.example.ui.components.PakpakExpandableVisibility
import com.example.ui.components.PakpakOlesBorder
import com.example.ui.components.PosterEditTextDialog
import com.example.ui.components.PosterFullscreenPreviewDialog
import com.example.ui.components.PosterQuotePickerDialog
import com.example.ui.components.PosterTemplateGalleryDialog
import com.example.ui.components.pakpakPressFeedback
import com.example.ui.components.rememberReduceMotion
import com.example.ui.creator.CreatorUiFontCache
import com.example.ui.theme.PakpakGoldBright
import com.example.ui.theme.PakpakIvory
import com.example.ui.theme.PakpakObsidian
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class ManualEditorPanel(val label: String) {
  BACKGROUND("Latar & Foto"),
  TYPOGRAPHY("Tipografi"),
  COMPOSITION("Bingkai & Posisi"),
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PosterStudioScreen(
  quote: QuoteEntity?,
  availableQuotes: List<QuoteEntity>,
  initialShowTopLogo: Boolean = true,
  onSetShowTopLogo: (Boolean) -> Unit = {},
  onSelectQuote: (String) -> Unit,
  onOpenCustomCreator: () -> Unit = {},
  onOpenProLayerEditor: (PosterRenderConfig) -> Unit = {},
  onBack: () -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val reduceMotion = rememberReduceMotion()
  val activeQuote = quote ?: availableQuotes.firstOrNull()

  var mode by rememberSaveable { mutableStateOf(PosterMode.AUTOMATIC) }
  var selectedTemplate by rememberSaveable { mutableStateOf(PosterTemplate.BUDAYA_PAKPAK) }
  var selectedFormat by rememberSaveable { mutableStateOf(PosterFormat.INSTAGRAM_SQUARE) }
  var languageMode by rememberSaveable { mutableStateOf(PosterLanguageMode.PAKPAK_AND_INDONESIAN) }
  var textColor by rememberSaveable { mutableStateOf(selectedTemplate.defaultTextColor) }
  var fontOption by rememberSaveable { mutableStateOf(selectedTemplate.defaultFont) }
  var fontSizeMultiplier by rememberSaveable { mutableFloatStateOf(1.0f) }
  var textAlignment by rememberSaveable { mutableStateOf(PosterTextAlignment.CENTER) }
  var verticalPosition by rememberSaveable { mutableStateOf(PosterVerticalPosition.CENTER) }
  var ornamentStyle by rememberSaveable { mutableStateOf(selectedTemplate.defaultOrnament) }
  var layoutStyle by rememberSaveable { mutableStateOf(selectedTemplate.defaultLayout) }
  var manualPanel by rememberSaveable { mutableStateOf(ManualEditorPanel.TYPOGRAPHY) }

  var showTopLogo by rememberSaveable { mutableStateOf(initialShowTopLogo) }
  var lastSyncedInitialTopLogo by remember { mutableStateOf(initialShowTopLogo) }
  LaunchedEffect(initialShowTopLogo) {
    if (initialShowTopLogo != lastSyncedInitialTopLogo) {
      lastSyncedInitialTopLogo = initialShowTopLogo
      showTopLogo = initialShowTopLogo
    }
  }

  var showBottomWatermark by rememberSaveable { mutableStateOf(false) }
  var customPhotoUri by rememberSaveable { mutableStateOf<Uri?>(null) }

  // Local non-destructive poster text overrides (never alters Room database)
  var localPakpakText by rememberSaveable(activeQuote?.id) { mutableStateOf(activeQuote?.pakpakText.orEmpty()) }
  var localIndoText by rememberSaveable(activeQuote?.id) { mutableStateOf(activeQuote?.indonesianTranslation.orEmpty()) }
  var localLabelText by rememberSaveable(activeQuote?.id) {
    mutableStateOf(activeQuote?.let { MainCategory.fromCode(it.mainCategory).displayName }.orEmpty())
  }

  var showQuotePickerDialog by remember { mutableStateOf(false) }
  var showTemplateGalleryDialog by remember { mutableStateOf(false) }
  var showEditPosterTextDialog by remember { mutableStateOf(false) }
  var showFullscreenPreview by remember { mutableStateOf(false) }
  var pendingBitmapForSaf by remember { mutableStateOf<Bitmap?>(null) }
  var isExporting by remember { mutableStateOf(false) }

  // Safe ImageBitmap state: never manually call .recycle() on bitmaps drawn by Compose / RenderThread
  var previewImageBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
  var isRenderingPreview by remember { mutableStateOf(false) }
  var resumeRenderTick by remember { mutableIntStateOf(0) }

  LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
    previewImageBitmap = null
  }

  LifecycleEventEffect(Lifecycle.Event.ON_START) {
    if (previewImageBitmap == null) {
      resumeRenderTick++
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      pendingBitmapForSaf?.let { bmp ->
        if (!bmp.isRecycled) bmp.recycle()
      }
      pendingBitmapForSaf = null
      previewImageBitmap = null
    }
  }

  fun applyTemplate(tpl: PosterTemplate) {
    selectedTemplate = tpl
    customPhotoUri = null
    textColor = tpl.defaultTextColor
    fontOption = tpl.defaultFont
    ornamentStyle = tpl.defaultOrnament
    layoutStyle = tpl.defaultLayout
  }

  fun resetStyleToDefaults() {
    applyTemplate(selectedTemplate)
    fontSizeMultiplier = 1.0f
    textAlignment = PosterTextAlignment.CENTER
    verticalPosition = PosterVerticalPosition.CENTER
    onShowMessage("Gaya dikembalikan ke preset ${selectedTemplate.label}")
  }

  // Zero-permission Android Photo Picker for manual background photo
  val photoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        customPhotoUri = uri
        textColor = PosterTextColor.WHITE
      }
    }

  // Zero-permission SAF fallback for Android 7-9 (API 24-28)
  val safCreateDocLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
      val bmp = pendingBitmapForSaf
      pendingBitmapForSaf = null
      if (uri != null && bmp != null) {
        scope.launch {
          val writeResult =
            withContext(Dispatchers.IO) {
              runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                  bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
                } ?: throw IllegalStateException("Tidak dapat membuka lokasi berkas.")
              }.also {
                if (!bmp.isRecycled) bmp.recycle()
              }
            }
          writeResult
            .onSuccess { onShowMessage("Poster berhasil disimpan!") }
            .onFailure { onShowMessage("Gagal menyimpan poster: ${it.message}") }
        }
      } else {
        bmp?.let { if (!it.isRecycled) it.recycle() }
      }
    }

  fun exportSaveToGallery(config: PosterRenderConfig) {
    if (isExporting) return
    isExporting = true
    scope.launch {
      try {
        val exportOutcome =
          withContext(Dispatchers.IO) {
            val bmp = PosterBitmapRenderer.renderPosterBitmap(context, config, scaleFactor = 1f)
            val saveRes = PosterBitmapRenderer.savePosterToGalleryQPlus(context, bmp)
            saveRes to bmp
          }
        val (saveRes, bmp) = exportOutcome
        saveRes
          .onSuccess { savedName ->
            if (savedName != null) {
              if (!bmp.isRecycled) bmp.recycle()
              onShowMessage("Poster tersimpan di Galeri (Pictures/Quotes Pakpak)")
            } else {
              pendingBitmapForSaf?.let { prev -> if (!prev.isRecycled) prev.recycle() }
              pendingBitmapForSaf = bmp
              runCatching {
                safCreateDocLauncher.launch("QuotesPakpak_${System.currentTimeMillis()}.png")
              }.onFailure {
                pendingBitmapForSaf = null
                if (!bmp.isRecycled) bmp.recycle()
                onShowMessage("Tidak ada pengelola berkas untuk menyimpan poster.")
              }
            }
          }
          .onFailure {
            if (!bmp.isRecycled) bmp.recycle()
            onShowMessage("Gagal menyimpan: ${it.message}")
          }
      } catch (e: Exception) {
        onShowMessage("Gagal memproses poster: ${e.message ?: "memori tidak cukup"}")
      } finally {
        isExporting = false
      }
    }
  }

  fun exportSharePoster(config: PosterRenderConfig) {
    if (isExporting) return
    isExporting = true
    scope.launch {
      try {
        val shareResult =
          withContext(Dispatchers.IO) {
            val bmp = PosterBitmapRenderer.renderPosterBitmap(context, config, scaleFactor = 1f)
            try {
              PosterBitmapRenderer.sharePosterBitmap(
                context = context,
                bitmap = bmp,
                quoteCaption = "${config.pakpakText} — QUOTES PAKPAK",
              )
            } finally {
              if (!bmp.isRecycled) bmp.recycle()
            }
          }
        shareResult.onFailure {
          onShowMessage("Tidak ada aplikasi berbagi yang tersedia.")
        }
      } catch (e: Exception) {
        onShowMessage("Gagal menyiapkan poster untuk dibagikan: ${e.message ?: "memori tidak cukup"}")
      } finally {
        isExporting = false
      }
    }
  }

  Scaffold(
    topBar = {
      Column {
        TopAppBar(
          title = {
            Column {
              Text(
                text = "Poster Studio",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "${selectedTemplate.label} • ${selectedFormat.label}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          },
          navigationIcon = {
            AnimatedActionIconButton(
              onClick = onBack,
              reduceMotion = reduceMotion,
              modifier = Modifier.testTag("poster_back_btn"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
            }
          },
          actions = {
            if (availableQuotes.isNotEmpty()) {
              val swapInteraction = remember { MutableInteractionSource() }
              TextButton(
                onClick = { showQuotePickerDialog = true },
                interactionSource = swapInteraction,
                modifier =
                  Modifier.pakpakPressFeedback(swapInteraction, reduceMotion, 0.96f)
                    .testTag("poster_swap_text_btn"),
              ) {
                Icon(Icons.Filled.SwapHoriz, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Ganti Teks", maxLines = 1, softWrap = false)
              }
            }
          },
        )
        PakpakOlesBorder(modifier = Modifier.fillMaxWidth().height(6.dp))
      }
    }
  ) { innerPadding ->
    if (activeQuote == null) {
      Column(
        modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text("Belum ada Quotes atau Umpama yang tersedia.")
      }
    } else {
      val renderConfig =
        PosterRenderConfig(
          pakpakText = localPakpakText.ifBlank { activeQuote.pakpakText },
          indonesianTranslation = localIndoText,
          categoryLabel = localLabelText.ifBlank { MainCategory.fromCode(activeQuote.mainCategory).displayName },
          template = selectedTemplate,
          format = selectedFormat,
          languageMode = languageMode,
          textColor = textColor,
          fontOption = fontOption,
          fontSizeMultiplier = fontSizeMultiplier,
          textAlignment = textAlignment,
          verticalPosition = verticalPosition,
          ornamentStyle = ornamentStyle,
          layoutStyle = layoutStyle,
          showTopLogo = showTopLogo,
          showAppLogo = showBottomWatermark,
          customPhotoUri = customPhotoUri,
        )

      LaunchedEffect(renderConfig, resumeRenderTick) {
        if (previewImageBitmap != null) {
          delay(45L)
        }
        isRenderingPreview = true
        try {
          val renderedImage =
            withContext(Dispatchers.Default) {
              runCatching {
                PosterBitmapRenderer.renderPosterBitmap(
                  context = context,
                  config = renderConfig,
                  scaleFactor = 0.5f,
                ).asImageBitmap()
              }.getOrNull()
            }
          if (renderedImage != null) {
            previewImageBitmap = renderedImage
          }
        } finally {
          isRenderingPreview = false
        }
      }

      Column(
        modifier =
          Modifier.fillMaxSize()
            .padding(innerPadding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("poster_studio_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // 1. Studio Mode Selector (Mode Otomatis vs Mode Manual)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          PosterMode.entries.forEachIndexed { idx, m ->
            SegmentedButton(
              selected = mode == m,
              onClick = {
                mode = m
                if (m == PosterMode.AUTOMATIC) {
                  applyTemplate(selectedTemplate)
                  fontSizeMultiplier = 1.0f
                  textAlignment = PosterTextAlignment.CENTER
                  verticalPosition = PosterVerticalPosition.CENTER
                }
              },
              shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2),
              icon = {
                Icon(
                  imageVector =
                    if (m == PosterMode.AUTOMATIC) Icons.Filled.AutoFixHigh else Icons.Filled.Tune,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
              },
            ) {
              Text(
                text = m.label,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        // 2. Pro Studio Stage Frame with Live Canvas & Fullscreen Zoom Trigger
        val targetWidthFraction =
          when (selectedFormat) {
            PosterFormat.WALLPAPER_HP -> 0.58f
            PosterFormat.STORY_9_16 -> 0.68f
            else -> 1f
          }
        val animatedWidthFraction by
          animateFloatAsState(
            targetValue = targetWidthFraction,
            animationSpec =
              if (reduceMotion) snap() else tween(durationMillis = 220, easing = FastOutSlowInEasing),
            label = "poster_width_anim",
          )
        val animatedAspectRatio by
          animateFloatAsState(
            targetValue = selectedFormat.aspectRatio,
            animationSpec =
              if (reduceMotion) snap() else tween(durationMillis = 220, easing = FastOutSlowInEasing),
            label = "poster_aspect_anim",
          )

        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceContainerHigh,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            // Studio Canvas Header HUD
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = PakpakObsidian.copy(alpha = 0.85f),
              ) {
                Text(
                  text = "${selectedFormat.widthPx}×${selectedFormat.heightPx} px",
                  style = MaterialTheme.typography.labelSmall,
                  color = PakpakGoldBright,
                  fontWeight = FontWeight.SemiBold,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }

              Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                if (previewImageBitmap != null) {
                  TextButton(
                    onClick = { showFullscreenPreview = true },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("poster_fullscreen_btn"),
                  ) {
                    Icon(Icons.Filled.Fullscreen, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Perbesar", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                  }
                }
              }
            }

            // Centered Artwork Frame
            Box(
              modifier = Modifier.fillMaxWidth(),
              contentAlignment = Alignment.Center,
            ) {
              Surface(
                modifier =
                  Modifier.fillMaxWidth(animatedWidthFraction)
                    .aspectRatio(animatedAspectRatio)
                    .clickable(enabled = previewImageBitmap != null) { showFullscreenPreview = true }
                    .testTag("poster_preview_box"),
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              ) {
                val currentPreview = previewImageBitmap
                Box(modifier = Modifier.fillMaxSize()) {
                  if (currentPreview == null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                      CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    }
                  } else {
                    Crossfade(
                      targetState = currentPreview,
                      animationSpec =
                        if (reduceMotion) snap() else tween(durationMillis = 190, easing = FastOutSlowInEasing),
                      label = "poster_bitmap_crossfade",
                    ) { imgBmp ->
                      Image(
                        bitmap = imgBmp,
                        contentDescription = "Pratinjau Poster QUOTES PAKPAK",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                      )
                    }
                  }

                  androidx.compose.animation.AnimatedVisibility(
                    visible = isRenderingPreview && currentPreview != null,
                    enter = if (reduceMotion) fadeIn(snap()) else fadeIn(tween(120)),
                    exit = if (reduceMotion) fadeOut(snap()) else fadeOut(tween(150)),
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                  ) {
                    Surface(
                      shape = RoundedCornerShape(10.dp),
                      color = PakpakObsidian.copy(alpha = 0.85f),
                      shadowElevation = 2.dp,
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        CircularProgressIndicator(
                          modifier = Modifier.size(12.dp),
                          strokeWidth = 1.8.dp,
                          color = PakpakGoldBright,
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                          text = "Memperbarui",
                          style = MaterialTheme.typography.labelSmall,
                          color = PakpakIvory,
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }

        // Quick Studio Action Bar (Sunting Teks, 15 Template, Reset Gaya)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = { showEditPosterTextDialog = true },
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("poster_edit_text_local_btn"),
          ) {
            Icon(Icons.Filled.Edit, null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text("Sunting Teks", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
          }
          OutlinedButton(
            onClick = { showTemplateGalleryDialog = true },
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("poster_all_templates_btn"),
          ) {
            Icon(Icons.Filled.GridView, null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text("15 Template", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
          }
          IconButton(
            onClick = { resetStyleToDefaults() },
            modifier = Modifier.size(48.dp).testTag("poster_reset_style_btn"),
          ) {
            Icon(Icons.Filled.RestartAlt, contentDescription = "Reset gaya ke bawaan tema")
          }
        }

        // Open current Poster design directly inside the Pro Multi-Layer Editor
        Button(
          onClick = { onOpenProLayerEditor(renderConfig) },
          colors = ButtonDefaults.filledTonalButtonColors(),
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("poster_open_pro_editor_btn"),
        ) {
          Icon(Icons.Filled.Brush, null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text(
            text = "Edit Lanjut (Pro Layer, Stiker & Ekspor JPG/PNG)",
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
          )
        }

        // 3. Format Poster
        Text("Format & Rasio Kanvas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(PosterFormat.entries) { fmt ->
            FilterChip(
              selected = selectedFormat == fmt,
              onClick = { selectedFormat = fmt },
              label = { Text(fmt.label, maxLines = 1, softWrap = false) },
              modifier = Modifier.testTag("poster_fmt_${fmt.name}"),
            )
          }
        }

        // 4. Visual Template Strip (15 Tema) + Pratinjau Semua
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Template Poster (${PosterTemplate.entries.size} Tema)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
          )
          Spacer(Modifier.width(8.dp))
          TextButton(
            onClick = { showTemplateGalleryDialog = true },
            modifier = Modifier.heightIn(min = 48.dp).testTag("poster_preview_all_templates_btn"),
          ) {
            Text("Pratinjau Semua", maxLines = 1, softWrap = false)
          }
        }
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.testTag("poster_template_row"),
        ) {
          items(PosterTemplate.entries, key = { it.name }) { tpl ->
            val selected = selectedTemplate == tpl && customPhotoUri == null
            PosterTemplatePreviewChip(
              template = tpl,
              selected = selected,
              onClick = { applyTemplate(tpl) },
              modifier = Modifier.testTag("poster_tpl_${tpl.name}"),
            )
          }
        }

        // 5. Language & Branding Controls
        Text("Bahasa & Identitas Poster", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(PosterLanguageMode.entries) { lang ->
            FilterChip(
              selected = languageMode == lang,
              onClick = { languageMode = lang },
              label = { Text(lang.label, maxLines = 1, softWrap = false) },
              modifier = Modifier.testTag("poster_lang_${lang.name}"),
            )
          }
        }

        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .heightIn(min = 56.dp)
                  .clickable {
                    val next = !showTopLogo
                    showTopLogo = next
                    onSetShowTopLogo(next)
                  }
                  .padding(horizontal = 14.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text("Tampilkan Logo QUOTES PAKPAK", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Text(
                  text = "Menampilkan emblem & judul merek di bagian atas poster",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = showTopLogo,
                onCheckedChange = { enabled ->
                  showTopLogo = enabled
                  onSetShowTopLogo(enabled)
                },
                modifier = Modifier.testTag("poster_logo_switch"),
              )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .heightIn(min = 56.dp)
                  .clickable { showBottomWatermark = !showBottomWatermark }
                  .padding(horizontal = 14.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text("Tampilkan Watermark Bawah", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Text(
                  text = "Menyematkan tanda tangan QUOTES PAKPAK di bagian kaki",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = showBottomWatermark,
                onCheckedChange = { showBottomWatermark = it },
                modifier = Modifier.testTag("poster_watermark_switch"),
              )
            }
          }
        }

        // 6. Pro Inspector Manual Mode Controls
        PakpakExpandableVisibility(
          visible = mode == PosterMode.MANUAL,
          reduceMotion = reduceMotion,
        ) {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("Inspektor Mode Manual", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                  text = selectedTemplate.label,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
              }

              // Pro Sub-Tabs inside Manual Mode
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ManualEditorPanel.entries) { panel ->
                  val icon =
                    when (panel) {
                      ManualEditorPanel.BACKGROUND -> Icons.Filled.Palette
                      ManualEditorPanel.TYPOGRAPHY -> Icons.Filled.TextFields
                      ManualEditorPanel.COMPOSITION -> Icons.AutoMirrored.Filled.ViewQuilt
                    }
                  FilterChip(
                    selected = manualPanel == panel,
                    onClick = { manualPanel = panel },
                    leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(panel.label, maxLines = 1, softWrap = false) },
                    modifier = Modifier.testTag("poster_manual_tab_${panel.name.lowercase()}"),
                  )
                }
              }

              when (manualPanel) {
                ManualEditorPanel.BACKGROUND -> {
                  Text("Latar Foto Kustom", style = MaterialTheme.typography.labelLarge)
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    val photoBtnInteraction = remember { MutableInteractionSource() }
                    OutlinedButton(
                      onClick = {
                        runCatching {
                          photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                          )
                        }.onFailure {
                          onShowMessage("Pemilih foto tidak tersedia di perangkat ini.")
                        }
                      },
                      interactionSource = photoBtnInteraction,
                      modifier =
                        Modifier.weight(1f)
                          .heightIn(min = 48.dp)
                          .pakpakPressFeedback(photoBtnInteraction, reduceMotion, 0.96f),
                    ) {
                      Icon(Icons.Filled.AddPhotoAlternate, null, modifier = Modifier.size(18.dp))
                      Spacer(Modifier.width(6.dp))
                      Text(if (customPhotoUri == null) "Pilih Foto Galeri" else "Ganti Foto Latar", maxLines = 1)
                    }
                    if (customPhotoUri != null) {
                      val resetInteraction = remember { MutableInteractionSource() }
                      OutlinedButton(
                        onClick = { customPhotoUri = null },
                        interactionSource = resetInteraction,
                        modifier =
                          Modifier.heightIn(min = 48.dp)
                            .pakpakPressFeedback(resetInteraction, reduceMotion, 0.96f),
                      ) {
                        Icon(Icons.Filled.Clear, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reset")
                      }
                    }
                  }
                  Text(
                    text =
                      if (customPhotoUri != null) {
                        "Foto pribadi aktif dengan lapisan gelap otomatis agar tulisan tetap kontras."
                      } else {
                        "Memakai latar tema ${selectedTemplate.label}. Pilih foto galeri untuk latar kustom."
                      },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }

                ManualEditorPanel.TYPOGRAPHY -> {
                  // Contrast Helper when text & background luminance clash
                  val isDarkBg = customPhotoUri != null || !selectedTemplate.isLightBackground
                  val textLum = Color(textColor.colorInt).luminance()
                  val lowContrast = (isDarkBg && textLum < 0.2f) || (!isDarkBg && textLum > 0.72f)
                  if (lowContrast) {
                    Surface(
                      shape = RoundedCornerShape(12.dp),
                      color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        Row(
                          modifier = Modifier.weight(1f),
                          verticalAlignment = Alignment.CenterVertically,
                        ) {
                          Icon(
                            Icons.Filled.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(18.dp),
                          )
                          Spacer(Modifier.width(8.dp))
                          Text(
                            text = "Kontras warna tulisan rendah terhadap latar.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                          )
                        }
                        TextButton(
                          onClick = {
                            textColor = if (isDarkBg) PosterTextColor.IVORY else PosterTextColor.OBSIDIAN
                          }
                        ) {
                          Text("Perbaiki", maxLines = 1)
                        }
                      }
                    }
                  }

                  Text("Jenis Huruf", style = MaterialTheme.typography.labelLarge)
                  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PosterFontOption.entries) { font ->
                      FilterChip(
                        selected = fontOption == font,
                        onClick = { fontOption = font },
                        label = {
                          Text(
                            text = font.label,
                            fontFamily = CreatorUiFontCache.family(font.fontResId),
                            maxLines = 1,
                            softWrap = false,
                          )
                        },
                      )
                    }
                  }

                  // Precision Font Scale Stepper + Slider
                  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        text = "Skala Tulisan",
                        style = MaterialTheme.typography.labelLarge,
                      )
                      Text(
                        text = "${(fontSizeMultiplier * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                      )
                    }
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      IconButton(
                        onClick = { fontSizeMultiplier = (fontSizeMultiplier - 0.05f).coerceAtLeast(0.75f) },
                        modifier = Modifier.size(48.dp),
                      ) {
                        Icon(Icons.Filled.Remove, contentDescription = "Perkecil tulisan")
                      }
                      Slider(
                        value = fontSizeMultiplier,
                        onValueChange = { fontSizeMultiplier = it },
                        valueRange = 0.75f..1.30f,
                        modifier = Modifier.weight(1f),
                      )
                      IconButton(
                        onClick = { fontSizeMultiplier = (fontSizeMultiplier + 0.05f).coerceAtMost(1.30f) },
                        modifier = Modifier.size(48.dp),
                      ) {
                        Icon(Icons.Filled.Add, contentDescription = "Perbesar tulisan")
                      }
                    }
                  }

                  Text("Warna Tulisan", style = MaterialTheme.typography.labelLarge)
                  FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    PosterTextColor.entries.forEach { option ->
                      val selected = textColor == option
                      val swatchInteraction = remember { MutableInteractionSource() }
                      val swatchColor = Color(option.colorInt)
                      Surface(
                        onClick = { textColor = option },
                        interactionSource = swatchInteraction,
                        modifier =
                          Modifier.size(48.dp)
                            .clip(CircleShape)
                            .pakpakPressFeedback(swatchInteraction, reduceMotion, 0.90f),
                        shape = CircleShape,
                        color = swatchColor,
                        border =
                          BorderStroke(
                            width = if (selected) 3.dp else 1.2.dp,
                            color =
                              if (selected) MaterialTheme.colorScheme.primary
                              else MaterialTheme.colorScheme.outline,
                          ),
                      ) {
                        if (selected) {
                          Box(contentAlignment = Alignment.Center) {
                            Icon(
                              imageVector = Icons.Filled.Check,
                              contentDescription = option.label,
                              tint = if (swatchColor.luminance() > 0.5f) PakpakObsidian else Color.White,
                              modifier = Modifier.size(20.dp),
                            )
                          }
                        }
                      }
                    }
                  }
                }

                ManualEditorPanel.COMPOSITION -> {
                  Text("Perataan Teks", style = MaterialTheme.typography.labelLarge)
                  FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    PosterTextAlignment.entries.forEach { align ->
                      FilterChip(
                        selected = textAlignment == align,
                        onClick = { textAlignment = align },
                        label = { Text(align.label) },
                      )
                    }
                  }

                  Text("Posisi Vertikal", style = MaterialTheme.typography.labelLarge)
                  FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    PosterVerticalPosition.entries.forEach { pos ->
                      FilterChip(
                        selected = verticalPosition == pos,
                        onClick = { verticalPosition = pos },
                        label = { Text(pos.label) },
                      )
                    }
                  }

                  Text("Ornamen & Bingkai", style = MaterialTheme.typography.labelLarge)
                  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PosterOrnamentStyle.entries) { orn ->
                      FilterChip(
                        selected = ornamentStyle == orn,
                        onClick = { ornamentStyle = orn },
                        label = { Text(orn.label, maxLines = 1, softWrap = false) },
                      )
                    }
                  }
                  Text(
                    text =
                      "Ornamen geometris memakai harmoni warna merah, hitam, putih, dan emas khas Pakpak.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )

                  Text("Tata Letak", style = MaterialTheme.typography.labelLarge)
                  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PosterLayoutStyle.entries) { layout ->
                      FilterChip(
                        selected = layoutStyle == layout,
                        onClick = { layoutStyle = layout },
                        label = { Text(layout.label, maxLines = 1, softWrap = false) },
                      )
                    }
                  }
                }
              }
            }
          }
        }

        // 7. HD Save & Share Actions
        Row(
          modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          val saveInteraction = remember { MutableInteractionSource() }
          OutlinedButton(
            enabled = !isExporting,
            onClick = { exportSaveToGallery(renderConfig) },
            interactionSource = saveInteraction,
            modifier =
              Modifier.weight(1f)
                .heightIn(min = 52.dp)
                .pakpakPressFeedback(saveInteraction, reduceMotion, 0.96f)
                .testTag("poster_save_btn"),
          ) {
            if (isExporting) {
              CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
            } else {
              Icon(Icons.Filled.Download, null)
            }
            Spacer(Modifier.width(6.dp))
            Text(
              text = if (isExporting) "Memproses..." else "Simpan",
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
            )
          }

          val shareInteraction = remember { MutableInteractionSource() }
          Button(
            enabled = !isExporting,
            onClick = { exportSharePoster(renderConfig) },
            interactionSource = shareInteraction,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier =
              Modifier.weight(1f)
                .heightIn(min = 52.dp)
                .pakpakPressFeedback(shareInteraction, reduceMotion, 0.96f)
                .testTag("poster_share_btn"),
          ) {
            Icon(Icons.Filled.Share, null)
            Spacer(Modifier.width(6.dp))
            Text(
              text = if (isExporting) "Menyiapkan..." else "Bagikan",
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      // Fullscreen Pinch-to-Zoom Studio Preview Dialog
      val fullscreenBmp = previewImageBitmap
      if (showFullscreenPreview && fullscreenBmp != null) {
        PosterFullscreenPreviewDialog(
          imageBitmap = fullscreenBmp,
          format = selectedFormat,
          isExporting = isExporting,
          onSave = { exportSaveToGallery(renderConfig) },
          onShare = { exportSharePoster(renderConfig) },
          onDismiss = { showFullscreenPreview = false },
        )
      }
    }
  }

  // Local non-destructive text customization dialog for Poster Studio
  if (showEditPosterTextDialog && activeQuote != null) {
    PosterEditTextDialog(
      initialLabel = localLabelText,
      initialPakpak = localPakpakText,
      initialIndo = localIndoText,
      activeQuote = activeQuote,
      onApply = { label, pakpak, indo ->
        localLabelText = label
        localPakpakText = pakpak
        localIndoText = indo
        showEditPosterTextDialog = false
      },
      onReset = {
        localPakpakText = activeQuote.pakpakText
        localIndoText = activeQuote.indonesianTranslation
        localLabelText = MainCategory.fromCode(activeQuote.mainCategory).displayName
        showEditPosterTextDialog = false
      },
      onDismiss = { showEditPosterTextDialog = false },
    )
  }

  // Visual 15-Template Preview Gallery Dialog
  if (showTemplateGalleryDialog) {
    PosterTemplateGalleryDialog(
      selectedTemplate = selectedTemplate,
      hasCustomPhoto = customPhotoUri != null,
      previewQuoteText = localPakpakText.ifBlank { activeQuote?.pakpakText.orEmpty() },
      onSelectTemplate = { tpl -> applyTemplate(tpl) },
      onDismiss = { showTemplateGalleryDialog = false },
    )
  }

  if (showQuotePickerDialog) {
    PosterQuotePickerDialog(
      availableQuotes = availableQuotes,
      activeQuoteId = activeQuote?.id,
      reduceMotion = reduceMotion,
      onSelectQuote = onSelectQuote,
      onOpenCustomCreator = onOpenCustomCreator,
      onDismiss = { showQuotePickerDialog = false },
    )
  }
}

@Composable
private fun PosterTemplatePreviewChip(
  template: PosterTemplate,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    border =
      BorderStroke(
        width = if (selected) 2.5.dp else 1.dp,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
      ),
    modifier = modifier.width(126.dp),
  ) {
    Column {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(50.dp)
            .background(
              Brush.linearGradient(
                listOf(Color(template.previewBgStartInt), Color(template.previewBgEndInt))
              )
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "Aa • Pakpak",
          fontFamily = CreatorUiFontCache.family(template.defaultFont.fontResId),
          color = Color(template.defaultTextColor.colorInt),
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .background(
              if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
              else MaterialTheme.colorScheme.surface
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
      ) {
        Text(
          text = template.label,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
