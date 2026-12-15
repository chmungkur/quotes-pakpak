package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.creator.AutoSaveStatus
import com.example.creator.DesignCanvasRenderer
import com.example.creator.DesignEditorViewModel
import com.example.creator.DesignProjectOps
import com.example.creator.ExportFormat
import com.example.creator.ImageLayer
import com.example.creator.ProjectStatus
import com.example.creator.TextLayer
import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.poster.PosterBitmapRenderer
import com.example.ui.components.AnimatedActionIconButton
import com.example.ui.components.PakpakOlesBorder
import com.example.ui.components.rememberReduceMotion
import com.example.ui.creator.CreatorFullscreenPreviewDialog
import com.example.ui.creator.CreatorInspectorPanel
import com.example.ui.creator.CreatorInspectorTab
import com.example.ui.creator.CreatorStageCanvas
import com.example.ui.creator.rememberCreatorViewportState
import com.example.ui.theme.PakpakGoldBright
import com.example.ui.theme.QuotesPakpakThemeTokens
import java.text.DateFormat
import java.util.Date
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomCreatorScreen(
  availableQuotes: List<QuoteEntity>,
  initialProjectId: String? = null,
  initialLaunchKey: String? = null,
  onOpenGallery: () -> Unit = {},
  onBack: () -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val reduceMotion = rememberReduceMotion()

  val editorViewModel: DesignEditorViewModel =
    viewModel(factory = DesignEditorViewModel.factory(context.applicationContext))
  val uiState by editorViewModel.uiState.collectAsStateWithLifecycle()
  val feedback by editorViewModel.feedbackMessage.collectAsStateWithLifecycle()

  LaunchedEffect(initialProjectId, initialLaunchKey) {
    editorViewModel.loadInitialSession(
      projectId = initialProjectId,
      launchKey = initialLaunchKey,
    )
  }

  LaunchedEffect(feedback) {
    val msg = feedback ?: return@LaunchedEffect
    onShowMessage(msg)
    editorViewModel.clearFeedback()
  }

  var activeTab by remember { mutableStateOf(CreatorInspectorTab.ADD) }
  var showQuickTip by remember { mutableStateOf(true) }
  var isCanvasExpanded by remember { mutableStateOf(false) }
  var showFullscreenPreview by remember { mutableStateOf(false) }
  val viewportState = rememberCreatorViewportState()
  var editingTextLayer by remember { mutableStateOf<TextLayer?>(null) }
  var showSaveProjectDialog by remember { mutableStateOf(false) }
  var showOpenProjectDialog by remember { mutableStateOf(false) }
  var showQuotePickerDialog by remember { mutableStateOf(false) }
  var showResetConfirmDialog by remember { mutableStateOf(false) }
  var isExporting by remember { mutableStateOf(false) }
  var isExportDialogActionBusy by remember { mutableStateOf(false) }
  var exportedPreviewBitmap by remember { mutableStateOf<Bitmap?>(null) }
  var exportedPixelDimensions by remember { mutableStateOf("") }
  var pendingBitmapForSaf by remember { mutableStateOf<Bitmap?>(null) }

  BackHandler(
    enabled =
      !showFullscreenPreview &&
        editingTextLayer == null &&
        !showSaveProjectDialog &&
        !showOpenProjectDialog &&
        !showQuotePickerDialog &&
        !showResetConfirmDialog &&
        exportedPreviewBitmap == null
  ) {
    editorViewModel.flushAutoSave()
    onBack()
  }

  DisposableEffect(Unit) {
    onDispose {
      editorViewModel.flushAutoSave()
      pendingBitmapForSaf?.let { if (!it.isRecycled) it.recycle() }
      pendingBitmapForSaf = null
      exportedPreviewBitmap = null
    }
  }

  // Zero-permission Photo Picker launchers
  val addPhotoLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        editorViewModel.importPhotoAsLayer(uri)
        activeTab = CreatorInspectorTab.OBJECT
      }
    }

  val replacePhotoLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        editorViewModel.replaceSelectedImage(uri)
      }
    }

  val bgPhotoLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        editorViewModel.setGalleryImageAsBackground(uri)
        activeTab = CreatorInspectorTab.BACKGROUND
      }
    }

  fun handleSafResult(uri: android.net.Uri?, format: ExportFormat, quality: Int) {
    val bmp = pendingBitmapForSaf
    pendingBitmapForSaf = null
    if (uri != null && bmp != null) {
      scope.launch {
        val result =
          withContext(Dispatchers.IO) {
            runCatching {
              context.contentResolver.openOutputStream(uri)?.use { out ->
                val compressFmt =
                  if (format == ExportFormat.JPG) Bitmap.CompressFormat.JPEG else Bitmap.CompressFormat.PNG
                val compressQual = if (format == ExportFormat.JPG) quality.coerceIn(75, 100) else 100
                bmp.compress(compressFmt, compressQual, out)
              } ?: throw IllegalStateException("Gagal menulis berkas ${format.extension.uppercase()}.")
            }.also {
              if (!bmp.isRecycled) bmp.recycle()
            }
          }
        result
          .onSuccess { onShowMessage("Desain berhasil disimpan sebagai ${format.extension.uppercase()}!") }
          .onFailure { onShowMessage("Gagal menyimpan desain: ${it.message}") }
      }
    } else {
      bmp?.let { if (!it.isRecycled) it.recycle() }
    }
  }

  // Pre-Android 10 SAF fallback launchers
  val safSavePngLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
      handleSafResult(uri, ExportFormat.PNG, 100)
    }

  val safSaveJpgLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/jpeg")) { uri ->
      handleSafResult(uri, ExportFormat.JPG, uiState.jpgQuality)
    }

  fun dismissExportPreview() {
    exportedPreviewBitmap = null
  }

  fun renderForExportPreview() {
    if (isExporting) return
    isExporting = true
    val projectSnapshot = uiState.project
    val res = uiState.exportResolution
    val fmt = uiState.exportFormat
    scope.launch {
      try {
        val rendered =
          withContext(Dispatchers.IO) {
            DesignCanvasRenderer.renderProjectBitmap(context, projectSnapshot, res.scaleMultiplier)
          }
        exportedPreviewBitmap = rendered
        exportedPixelDimensions =
          "${rendered.width}×${rendered.height} px • ${res.label} • ${fmt.extension.uppercase()}"
      } catch (e: Exception) {
        onShowMessage("Gagal merender ${fmt.extension.uppercase()}: ${e.message}")
      } finally {
        isExporting = false
      }
    }
  }

  fun saveRenderedBitmapToGallery(bmp: Bitmap) {
    if (bmp.isRecycled || isExportDialogActionBusy) return
    isExportDialogActionBusy = true
    val fmt = uiState.exportFormat
    val jpgQual = uiState.jpgQuality
    scope.launch {
      try {
        val saveRes =
          withContext(Dispatchers.IO) {
            PosterBitmapRenderer.savePosterToGalleryQPlus(
              context = context,
              bitmap = bmp,
              format = fmt,
              jpgQuality = jpgQual,
            )
          }
        saveRes
          .onSuccess { name ->
            if (name != null) {
              onShowMessage("Desain ${fmt.extension.uppercase()} tersimpan di Galeri (Pictures/Quotes Pakpak)")
            } else {
              val copyForSaf =
                bmp.copy(Bitmap.Config.ARGB_8888, false)
                  ?: run {
                    onShowMessage("Memori tidak cukup untuk menyiapkan berkas.")
                    return@onSuccess
                  }
              pendingBitmapForSaf?.let { if (!it.isRecycled) it.recycle() }
              pendingBitmapForSaf = copyForSaf
              val filename = "KaryaPakpak_${System.currentTimeMillis()}.${fmt.extension}"
              runCatching {
                if (fmt == ExportFormat.JPG) {
                  safSaveJpgLauncher.launch(filename)
                } else {
                  safSavePngLauncher.launch(filename)
                }
              }.onFailure {
                pendingBitmapForSaf = null
                if (!copyForSaf.isRecycled) copyForSaf.recycle()
                onShowMessage("Pengelola berkas tidak tersedia.")
              }
            }
          }
          .onFailure { err ->
            onShowMessage("Gagal menyimpan ke galeri: ${err.message}")
          }
      } finally {
        isExportDialogActionBusy = false
      }
    }
  }

  fun shareRenderedBitmap(bmp: Bitmap) {
    if (bmp.isRecycled || isExportDialogActionBusy) return
    isExportDialogActionBusy = true
    val fmt = uiState.exportFormat
    val jpgQual = uiState.jpgQuality
    val captionText =
      uiState.project.layers.filterIsInstance<TextLayer>().firstOrNull()?.text?.take(140)
        ?: "Karya Kreatif QUOTES PAKPAK"
    scope.launch {
      try {
        val shareResult =
          withContext(Dispatchers.IO) {
            PosterBitmapRenderer.sharePosterBitmap(
              context = context,
              bitmap = bmp,
              quoteCaption = "$captionText — QUOTES PAKPAK",
              format = fmt,
              jpgQuality = jpgQual,
            )
          }
        shareResult.onFailure {
          onShowMessage("Tidak ada aplikasi berbagi yang tersedia.")
        }
      } finally {
        isExportDialogActionBusy = false
      }
    }
  }

  fun exportAndShareDirect() {
    if (isExporting) return
    isExporting = true
    val projectSnapshot = uiState.project
    val resScale = uiState.exportResolution.scaleMultiplier
    val fmt = uiState.exportFormat
    val jpgQual = uiState.jpgQuality
    val captionText =
      projectSnapshot.layers.filterIsInstance<TextLayer>().firstOrNull()?.text?.take(140)
        ?: "Karya Kreatif QUOTES PAKPAK"
    scope.launch {
      try {
        val shareResult =
          withContext(Dispatchers.IO) {
            val bmp = DesignCanvasRenderer.renderProjectBitmap(context, projectSnapshot, resScale)
            try {
              PosterBitmapRenderer.sharePosterBitmap(
                context = context,
                bitmap = bmp,
                quoteCaption = "$captionText — QUOTES PAKPAK",
                format = fmt,
                jpgQuality = jpgQual,
              )
            } finally {
              if (!bmp.isRecycled) bmp.recycle()
            }
          }
        shareResult.onFailure {
          onShowMessage("Tidak ada aplikasi berbagi yang tersedia.")
        }
      } catch (e: Exception) {
        onShowMessage("Gagal menyiapkan desain untuk dibagikan: ${e.message ?: "memori tidak cukup"}")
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
            Text(
              text = "Buat Kata",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          navigationIcon = {
            AnimatedActionIconButton(
              onClick = {
                editorViewModel.flushAutoSave()
                onBack()
              },
              reduceMotion = reduceMotion,
              modifier = Modifier.testTag("creator_back_btn"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
            }
          },
          actions = {
            IconButton(
              onClick = { editorViewModel.undo() },
              enabled = uiState.canUndo,
              modifier = Modifier.testTag("creator_undo_btn"),
            ) {
              Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
            }
            IconButton(
              onClick = { editorViewModel.redo() },
              enabled = uiState.canRedo,
              modifier = Modifier.testTag("creator_redo_btn"),
            ) {
              Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo")
            }
            IconButton(
              onClick = { showFullscreenPreview = true },
              modifier = Modifier.testTag("creator_topbar_fullscreen_btn"),
            ) {
              Icon(
                Icons.Filled.Fullscreen,
                contentDescription = "Pratinjau Layar Penuh",
                tint = PakpakGoldBright,
              )
            }
            IconButton(
              onClick = { showSaveProjectDialog = true },
              modifier = Modifier.testTag("creator_save_project_btn"),
            ) {
              Icon(Icons.Filled.Save, contentDescription = "Simpan Karya atau Draft")
            }
          },
        )
        // Compact Studio Status & Utility Bar (auto-save status + Galeri + Buka + Baru + Reset)
        Surface(color = MaterialTheme.colorScheme.surface) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            AutoSaveStatusPill(status = uiState.autoSaveStatus)
            Row(
              modifier = Modifier.horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(2.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              TextButton(
                onClick = {
                  editorViewModel.flushAutoSave()
                  onOpenGallery()
                },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.heightIn(min = 48.dp).testTag("creator_open_gallery_btn"),
              ) {
                Icon(Icons.Filled.Collections, null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(3.dp))
                Text("Galeri", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
              }
              TextButton(
                onClick = {
                  editorViewModel.refreshSavedProjects()
                  showOpenProjectDialog = true
                },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.heightIn(min = 48.dp).testTag("creator_open_project_btn"),
              ) {
                Icon(Icons.Filled.FolderOpen, null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(3.dp))
                Text("Buka", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
              }
              TextButton(
                onClick = { editorViewModel.startNewBlankDesign() },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.heightIn(min = 48.dp).testTag("creator_new_canvas_btn"),
              ) {
                Icon(Icons.AutoMirrored.Filled.NoteAdd, null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(3.dp))
                Text("Baru", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
              }
              TextButton(
                onClick = { showResetConfirmDialog = true },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.heightIn(min = 48.dp).testTag("creator_reset_btn"),
              ) {
                Icon(Icons.Filled.RestartAlt, null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(3.dp))
                Text("Reset", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
              }
            }
          }
        }
        PakpakOlesBorder(modifier = Modifier.fillMaxWidth().height(4.dp))
      }
    },
    bottomBar = {
      Surface(
        tonalElevation = 3.dp,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = { renderForExportPreview() },
            enabled = !isExporting && !uiState.isImportingImage,
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("creator_export_save_btn"),
          ) {
            if (isExporting) {
              CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
              Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(6.dp))
            Text(
              text = if (isExporting) "Memproses..." else "Ekspor ${uiState.exportFormat.extension.uppercase()}",
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Button(
            onClick = { exportAndShareDirect() },
            enabled = !isExporting && !uiState.isImportingImage,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("creator_export_share_btn"),
          ) {
            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Bagikan", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
          }
        }
      }
    },
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      AnimatedVisibility(visible = uiState.isDraftRecovered) {
        Surface(
          color = QuotesPakpakThemeTokens.semanticColors.pending.copy(alpha = 0.14f),
          modifier = Modifier.fillMaxWidth().testTag("creator_draft_recovered_banner"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Draft terakhir dipulihkan otomatis.",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
            TextButton(
              onClick = { editorViewModel.startNewBlankDesign() },
              contentPadding = PaddingValues(horizontal = 8.dp),
            ) {
              Text("Mulai Baru", style = MaterialTheme.typography.labelSmall)
            }
            IconButton(
              onClick = { editorViewModel.dismissDraftRecoveredBanner() },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.Filled.Close, contentDescription = "Tutup info pemulihan draft", modifier = Modifier.size(16.dp))
            }
          }
        }
      }

      BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
        val isWide = maxWidth >= 700.dp
        val stageWeight by
          animateFloatAsState(
            targetValue = if (isCanvasExpanded) 0.65f else 0.48f,
            label = "creator_stage_weight",
          )

        val stageBlock: @Composable (Modifier) -> Unit = { stageModifier ->
          Column(
            modifier = stageModifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            // 100% Unobstructed Interactive Canvas
            CreatorStageCanvas(
              project = uiState.project,
              selectedLayerId = uiState.selectedLayerId,
              viewportState = viewportState,
              showGrid = uiState.showGrid,
              onSelectLayer = { id ->
                editorViewModel.selectLayer(id)
                if (id != null && activeTab == CreatorInspectorTab.ADD) {
                  activeTab = CreatorInspectorTab.OBJECT
                }
              },
              onDragLayerStart = { editorViewModel.beginContinuousEdit() },
              onDragLayerDelta = { layerId, dxFrac, dyFrac ->
                editorViewModel.commitProjectChange(recordUndo = false, nextSelectedId = layerId) { proj ->
                  DesignProjectOps.updateLayer(proj, layerId) { layer ->
                    layer.copyTransform(
                      xFraction = (layer.xFraction + dxFrac).coerceIn(0.04f, 0.96f),
                      yFraction = (layer.yFraction + dyFrac).coerceIn(0.04f, 0.96f),
                    )
                  }
                }
              },
              onSetLayerPosition = { layerId, xFrac, yFrac ->
                editorViewModel.commitProjectChange(recordUndo = false, nextSelectedId = layerId) { proj ->
                  DesignProjectOps.updateLayer(proj, layerId) { layer ->
                    layer.copyTransform(
                      xFraction = xFrac.coerceIn(0.04f, 0.96f),
                      yFraction = yFrac.coerceIn(0.04f, 0.96f),
                    )
                  }
                }
              },
              onDragLayerTransform = { layerId, scale, rotationDeg ->
                editorViewModel.commitProjectChange(recordUndo = false, nextSelectedId = layerId) { proj ->
                  DesignProjectOps.updateLayer(proj, layerId) { layer ->
                    layer.copyTransform(
                      scale = scale.coerceIn(0.3f, 3.0f),
                      rotationDeg = rotationDeg.coerceIn(-180f, 180f),
                    )
                  }
                }
              },
              onDoubleTapLayer = { layer ->
                if (layer is TextLayer) {
                  editingTextLayer = layer
                } else {
                  activeTab = CreatorInspectorTab.OBJECT
                }
              },
              modifier = Modifier.weight(1f),
            )

            // External Canvas Control Bar (zero overlap with the artwork!)
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                val selectedLayer = uiState.selectedLayer
                val statusLabel =
                  if (selectedLayer != null) {
                    if (selectedLayer.isLocked) "🔒 ${selectedLayer.name}" else selectedLayer.name
                  } else {
                    "${uiState.project.canvasRatio.shortLabel} • ${(viewportState.zoom * 100).roundToInt()}%"
                  }
                Text(
                  text = statusLabel,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.SemiBold,
                  color =
                    if (selectedLayer != null) {
                      MaterialTheme.colorScheme.primary
                    } else {
                      MaterialTheme.colorScheme.onSurfaceVariant
                    },
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier =
                    Modifier.weight(1f)
                      .widthIn(min = 72.dp)
                      .clickable(enabled = selectedLayer != null) {
                        activeTab = CreatorInspectorTab.OBJECT
                      },
                )
                Row(
                  modifier = Modifier.horizontalScroll(rememberScrollState()),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  IconButton(
                    onClick = { editorViewModel.toggleGrid() },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("creator_grid_toggle_btn"),
                    colors =
                      IconButtonDefaults.iconButtonColors(
                        contentColor =
                          if (uiState.showGrid) {
                            MaterialTheme.colorScheme.primary
                          } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                          }
                      ),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.GridOn,
                      contentDescription = if (uiState.showGrid) "Sembunyikan Garis Bantu" else "Tampilkan Garis Bantu",
                      modifier = Modifier.size(18.dp),
                    )
                  }
                  IconButton(
                    onClick = { viewportState.togglePanMode() },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("creator_pan_toggle_btn"),
                    colors =
                      IconButtonDefaults.iconButtonColors(
                        contentColor =
                          if (viewportState.isPanMode) {
                            MaterialTheme.colorScheme.primary
                          } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                          }
                      ),
                  ) {
                    Icon(
                      imageVector = if (viewportState.isPanMode) Icons.Filled.PanTool else Icons.Filled.TouchApp,
                      contentDescription = if (viewportState.isPanMode) "Mode Geser Kanvas" else "Mode Pilih Objek",
                      modifier = Modifier.size(18.dp),
                    )
                  }
                  IconButton(
                    onClick = { viewportState.zoomOut() },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("creator_zoom_out_btn"),
                  ) {
                    Icon(Icons.Filled.ZoomOut, contentDescription = "Perkecil Kanvas", modifier = Modifier.size(18.dp))
                  }
                  IconButton(
                    onClick = { viewportState.reset() },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("creator_zoom_reset_btn"),
                  ) {
                    Icon(Icons.Filled.FitScreen, contentDescription = "Reset Zoom Kanvas", modifier = Modifier.size(18.dp))
                  }
                  IconButton(
                    onClick = { viewportState.zoomIn() },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("creator_zoom_in_btn"),
                  ) {
                    Icon(Icons.Filled.ZoomIn, contentDescription = "Perbesar Kanvas", modifier = Modifier.size(18.dp))
                  }
                  if (!isWide) {
                    IconButton(
                      onClick = { isCanvasExpanded = !isCanvasExpanded },
                      modifier = Modifier.minimumInteractiveComponentSize().testTag("creator_toggle_expand_stage_btn"),
                    ) {
                      Icon(
                        imageVector = if (isCanvasExpanded) Icons.Filled.UnfoldLess else Icons.Filled.UnfoldMore,
                        contentDescription = if (isCanvasExpanded) "Kecilkan Area Kanvas" else "Luaskan Area Kanvas",
                        modifier = Modifier.size(18.dp),
                      )
                    }
                  }
                }
              }
            }

            // Compact 1-line Quick Tip (outside canvas so it never covers artwork)
            AnimatedVisibility(visible = showQuickTip) {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = PakpakGoldBright.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, PakpakGoldBright.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "Tip: Ketuk objek pilih, seret geser, ketuk 2x teks sunting cepat.",
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                  )
                  IconButton(
                    onClick = { showQuickTip = false },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("creator_dismiss_tip_btn"),
                  ) {
                    Icon(Icons.Filled.Close, contentDescription = "Tutup petunjuk", modifier = Modifier.size(14.dp))
                  }
                }
              }
            }

            // Contextual Quick Action Strip (prioritizes Fullscreen Preview & active layer actions)
            LazyRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              item {
                FilledTonalButton(
                  onClick = { showFullscreenPreview = true },
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                  modifier = Modifier.heightIn(min = 48.dp).testTag("creator_fullscreen_preview_btn"),
                ) {
                  Icon(Icons.Filled.Fullscreen, null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Layar Penuh", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                }
              }
              val selected = uiState.selectedLayer
              if (selected is TextLayer) {
                item {
                  FilledTonalButton(
                    onClick = { editingTextLayer = selected },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("creator_quick_edit_text_btn"),
                  ) {
                    Icon(Icons.Filled.Edit, null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Sunting", style = MaterialTheme.typography.labelSmall)
                  }
                }
              } else if (selected is ImageLayer) {
                item {
                  FilledTonalButton(
                    onClick = {
                      replacePhotoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("creator_quick_replace_photo_btn"),
                  ) {
                    Icon(Icons.Filled.AddPhotoAlternate, null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Ganti Foto", style = MaterialTheme.typography.labelSmall)
                  }
                }
              }
              if (selected != null) {
                item {
                  OutlinedButton(
                    onClick = { editorViewModel.duplicateSelectedLayer() },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("quick_dup_btn"),
                  ) {
                    Icon(Icons.Filled.ContentCopy, null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Duplikat", style = MaterialTheme.typography.labelSmall)
                  }
                }
                item {
                  OutlinedButton(
                    onClick = { editorViewModel.deleteSelectedLayer() },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("quick_del_btn"),
                  ) {
                    Icon(Icons.Filled.Delete, null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Hapus", style = MaterialTheme.typography.labelSmall)
                  }
                }
              }
              item {
                OutlinedButton(
                  onClick = {
                    editorViewModel.addTextLayer()
                    activeTab = CreatorInspectorTab.OBJECT
                  },
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                  modifier = Modifier.heightIn(min = 48.dp).testTag("quick_add_text_btn"),
                ) {
                  Icon(Icons.Filled.TextFields, null, modifier = Modifier.size(14.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("+ Teks", style = MaterialTheme.typography.labelSmall)
                }
              }
              item {
                OutlinedButton(
                  onClick = {
                    addPhotoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                  },
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                  modifier = Modifier.heightIn(min = 48.dp).testTag("quick_add_photo_btn"),
                ) {
                  Icon(Icons.Filled.AddPhotoAlternate, null, modifier = Modifier.size(14.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("+ Foto", style = MaterialTheme.typography.labelSmall)
                }
              }
              if (availableQuotes.isNotEmpty()) {
                item {
                  OutlinedButton(
                    onClick = { showQuotePickerDialog = true },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("quick_quotes_btn"),
                  ) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Quotes", style = MaterialTheme.typography.labelSmall)
                  }
                }
              }
              if (selected == null) {
                item {
                  OutlinedButton(
                    onClick = { editorViewModel.duplicateSelectedLayer() },
                    enabled = false,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("quick_dup_btn"),
                  ) {
                    Icon(Icons.Filled.ContentCopy, null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Duplikat", style = MaterialTheme.typography.labelSmall)
                  }
                }
                item {
                  OutlinedButton(
                    onClick = { editorViewModel.deleteSelectedLayer() },
                    enabled = false,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("quick_del_btn"),
                  ) {
                    Icon(Icons.Filled.Delete, null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Hapus", style = MaterialTheme.typography.labelSmall)
                  }
                }
              }
            }
          }
        }

        val inspectorBlock: @Composable (Modifier) -> Unit = { panelModifier ->
          Surface(
            modifier = panelModifier,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
          ) {
            CreatorInspectorPanel(
              uiState = uiState,
              activeTab = activeTab,
              onTabChange = { activeTab = it },
              onBeginContinuousEdit = { editorViewModel.beginContinuousEdit() },
              onCommitProject = { recordUndo, transform ->
                editorViewModel.commitProjectChange(recordUndo = recordUndo, transform = transform)
              },
              onApplyColorCombo = { combo -> editorViewModel.applyColorCombination(combo) },
              onSelectLayer = { editorViewModel.selectLayer(it) },
              onAddText = {
                editorViewModel.addTextLayer()
                activeTab = CreatorInspectorTab.OBJECT
              },
              onOpenTextEditDialog = { editingTextLayer = it },
              onPickAddImage = {
                addPhotoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
              },
              onPickReplaceImage = {
                replacePhotoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
              },
              onPickBackgroundImage = {
                bgPhotoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
              },
              onOpenQuoteLibrary = { showQuotePickerDialog = true },
              onAddOrnament = { element ->
                editorViewModel.addOrnamentLayer(element)
                activeTab = CreatorInspectorTab.OBJECT
              },
              onBringForward = { editorViewModel.bringSelectedForward() },
              onSendBackward = { editorViewModel.sendSelectedBackward() },
              onDuplicateSelected = { editorViewModel.duplicateSelectedLayer() },
              onDeleteSelected = { editorViewModel.deleteSelectedLayer() },
              onToggleLock = { editorViewModel.toggleLayerLock(it) },
              onToggleVisibility = { editorViewModel.toggleLayerVisibility(it) },
              onSetExportResolution = { editorViewModel.setExportResolution(it) },
              onOpenSaveDialog = { showSaveProjectDialog = true },
              onOpenFullscreenPreview = { showFullscreenPreview = true },
              onRenameLayer = { id, newName -> editorViewModel.renameLayer(id, newName) },
              onAlignLayer = { h, v -> editorViewModel.alignSelectedLayer(h, v) },
              onApplyCropPreset = { preset -> editorViewModel.applyCropPresetToSelected(preset) },
              onRotate90 = { editorViewModel.rotateSelected90Deg() },
              onFlipH = { editorViewModel.flipSelectedHorizontal() },
              onFlipV = { editorViewModel.flipSelectedVertical() },
              onSetExportFormat = { editorViewModel.setExportFormat(it) },
              onSetJpgQuality = { editorViewModel.setJpgQuality(it) },
            )
          }
        }

        if (isWide) {
          Row(modifier = Modifier.fillMaxSize()) {
            stageBlock(Modifier.weight(1f).fillMaxHeight())
            inspectorBlock(Modifier.width(390.dp).fillMaxHeight())
          }
        } else {
          Column(modifier = Modifier.fillMaxSize()) {
            stageBlock(Modifier.weight(stageWeight).fillMaxWidth())
            inspectorBlock(Modifier.weight(1f - stageWeight).fillMaxWidth())
          }
        }
      }
    }
  }

  // 0. Fullscreen Clean Artwork Preview Modal
  if (showFullscreenPreview) {
    CreatorFullscreenPreviewDialog(
      project = uiState.project,
      isExporting = isExporting,
      exportFormat = uiState.exportFormat,
      onDismiss = { showFullscreenPreview = false },
      onExportPng = {
        showFullscreenPreview = false
        renderForExportPreview()
      },
      onShare = { exportAndShareDirect() },
    )
  }

  // 1. Full Multi-line Text Editor Dialog
  editingTextLayer?.let { target ->
    var draftText by remember(target.id) { mutableStateOf(target.text) }
    AlertDialog(
      onDismissRequest = { editingTextLayer = null },
      title = { Text("Sunting Teks Karya") },
      text = {
        OutlinedTextField(
          value = draftText,
          onValueChange = { draftText = it },
          label = { Text("Tulis kata-kata Indonesia / Pakpak") },
          minLines = 3,
          maxLines = 6,
          modifier = Modifier.fillMaxWidth().imePadding().testTag("creator_dialog_text_field"),
        )
      },
      confirmButton = {
        Button(
          onClick = {
            editorViewModel.commitProjectChange(recordUndo = true, nextSelectedId = target.id) { proj ->
              DesignProjectOps.updateLayer(proj, target.id) { l ->
                if (l is TextLayer) l.copy(text = draftText) else l
              }
            }
            editingTextLayer = null
          },
          modifier = Modifier.testTag("creator_dialog_text_save_btn"),
        ) {
          Text("Simpan Teks")
        }
      },
      dismissButton = {
        TextButton(onClick = { editingTextLayer = null }) { Text("Batal") }
      },
    )
  }

  // 2. Save Project Offline Dialog (Completed Work vs Draft)
  if (showSaveProjectDialog) {
    var titleDraft by remember(uiState.project.title) { mutableStateOf(uiState.project.title) }
    AlertDialog(
      onDismissRequest = { showSaveProjectDialog = false },
      title = { Text("Simpan Desain Secara Pribadi") },
      text = {
        Column(
          modifier = Modifier.fillMaxWidth().imePadding(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            "Karya dan draft disimpan secara pribadi (luring) hanya di perangkat Anda, tidak dipublikasikan ke umum.",
            style = MaterialTheme.typography.bodySmall,
          )
          OutlinedTextField(
            value = titleDraft,
            onValueChange = { titleDraft = it },
            label = { Text("Judul Karya") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("creator_save_project_title_input"),
          )
        }
      },
      confirmButton = {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilledTonalButton(
            onClick = {
              editorViewModel.saveCurrentProject(titleDraft, ProjectStatus.DRAFT)
              showSaveProjectDialog = false
            },
            modifier = Modifier.testTag("creator_save_draft_confirm_btn"),
          ) {
            Text("Simpan Draft")
          }
          Button(
            onClick = {
              editorViewModel.saveCurrentProject(titleDraft, ProjectStatus.COMPLETED)
              showSaveProjectDialog = false
            },
            modifier = Modifier.testTag("creator_save_project_confirm_btn"),
          ) {
            Text("Simpan Karya")
          }
        }
      },
      dismissButton = {
        TextButton(onClick = { showSaveProjectDialog = false }) { Text("Batal") }
      },
    )
  }

  // 3. Open Saved Projects / Drafts Quick Picker Dialog
  if (showOpenProjectDialog) {
    val formatter = remember { DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT) }
    AlertDialog(
      onDismissRequest = { showOpenProjectDialog = false },
      title = { Text("Buka Proyek Sebelumnya") },
      text = {
        if (uiState.savedProjects.isEmpty()) {
          Text("Belum ada karya atau draft yang tersimpan di perangkat ini.")
        } else {
          Column(
            modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            uiState.savedProjects.forEach { summary ->
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier =
                  Modifier.fillMaxWidth()
                    .clickable {
                      editorViewModel.openSavedProject(summary.id)
                      showOpenProjectDialog = false
                    }
                    .testTag("creator_saved_project_${summary.id}"),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(summary.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text(
                      "${summary.status.label} • ${summary.ratio.shortLabel} • ${formatter.format(Date(summary.updatedAtMs))}",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  IconButton(onClick = { editorViewModel.deleteSavedProject(summary.id) }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Hapus Proyek", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                  }
                }
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            showOpenProjectDialog = false
            onOpenGallery()
          }
        ) {
          Text("Buka Galeri Karya")
        }
      },
      dismissButton = {
        TextButton(onClick = { showOpenProjectDialog = false }) { Text("Tutup") }
      },
    )
  }

  // 4. Insert Existing Quote / Umpama / Pantun from Full Offline Collection
  if (showQuotePickerDialog) {
    var pickerQuery by remember { mutableStateOf("") }
    var pickerCategory by remember { mutableStateOf<MainCategory?>(null) }
    val filteredQuotes =
      remember(availableQuotes, pickerQuery, pickerCategory) {
        val qTrim = pickerQuery.trim().lowercase()
        availableQuotes.filter { item ->
          val catOk = pickerCategory == null || item.mainCategory == pickerCategory?.code
          val textOk =
            qTrim.isEmpty() ||
              item.pakpakText.lowercase().contains(qTrim) ||
              item.indonesianTranslation.lowercase().contains(qTrim)
          catOk && textOk
        }
      }
    AlertDialog(
      onDismissRequest = { showQuotePickerDialog = false },
      title = { Text("Pilih dari Koleksi Quotes") },
      text = {
        if (availableQuotes.isEmpty()) {
          Text("Koleksi Quotes masih kosong.")
        } else {
          Column(
            modifier = Modifier.fillMaxWidth().imePadding(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedTextField(
              value = pickerQuery,
              onValueChange = { pickerQuery = it },
              placeholder = { Text("Cari kata Pakpak atau arti...") },
              leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
              trailingIcon = {
                if (pickerQuery.isNotEmpty()) {
                  IconButton(onClick = { pickerQuery = "" }) {
                    Icon(Icons.Filled.Clear, contentDescription = "Bersihkan", modifier = Modifier.size(16.dp))
                  }
                }
              },
              singleLine = true,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth().testTag("creator_quote_picker_search"),
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              item {
                FilterChip(
                  selected = pickerCategory == null,
                  onClick = { pickerCategory = null },
                  label = { Text("Semua") },
                )
              }
              items(MainCategory.entries) { cat ->
                FilterChip(
                  selected = pickerCategory == cat,
                  onClick = { pickerCategory = cat },
                  label = {
                    val shortLabel =
                      when (cat) {
                        MainCategory.QUOTES_PAKPAK -> "Quotes"
                        MainCategory.UMPAMA_PAKPAK -> "Umpama"
                        MainCategory.PANTUN_PAKPAK -> "Pantun"
                      }
                    Text(shortLabel)
                  },
                )
              }
            }
            if (filteredQuotes.isEmpty()) {
              Text(
                text = "Tidak ada koleksi yang cocok dengan pencarian.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 12.dp),
              )
            } else {
              LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                items(filteredQuotes, key = { it.id }) { q ->
                  Surface(
                    onClick = {
                      val selectedText = uiState.selectedLayer as? TextLayer
                      if (selectedText != null) {
                        editorViewModel.commitProjectChange(recordUndo = true, nextSelectedId = selectedText.id) { proj ->
                          DesignProjectOps.updateLayer(proj, selectedText.id) { l ->
                            if (l is TextLayer) l.copy(text = q.pakpakText) else l
                          }
                        }
                      } else {
                        editorViewModel.addTextLayer(q.pakpakText)
                      }
                      showQuotePickerDialog = false
                      activeTab = CreatorInspectorTab.OBJECT
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                      Text(q.pakpakText, style = MaterialTheme.typography.bodySmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
                      Text(
                        MainCategory.fromCode(q.mainCategory).displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showQuotePickerDialog = false }) { Text("Tutup") }
      },
    )
  }

  // 5. Mandatory Reset Confirmation Dialog (exact Indonesian copy)
  if (showResetConfirmDialog) {
    AlertDialog(
      onDismissRequest = { showResetConfirmDialog = false },
      title = { Text("Reset Desain?") },
      text = {
        Text(
          "Semua perubahan pada desain ini akan dikembalikan ke kondisi awal. Apakah Anda yakin ingin melanjutkan?"
        )
      },
      confirmButton = {
        Button(
          onClick = {
            editorViewModel.resetDesign()
            showResetConfirmDialog = false
          },
          modifier = Modifier.testTag("creator_reset_confirm_btn"),
        ) {
          Text("Reset")
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetConfirmDialog = false }) { Text("Batal") }
      },
    )
  }

  // 6. Export Result Preview & Save/Share Dialog (keeps active project intact)
  exportedPreviewBitmap?.let { renderedBmp ->
    Dialog(onDismissRequest = { if (!isExportDialogActionBusy) dismissExportPreview() }) {
      Surface(
        modifier = Modifier.fillMaxWidth().widthIn(min = 290.dp, max = 540.dp),
        shape = RoundedCornerShape(24.dp),
        color = AlertDialogDefaults.containerColor,
        tonalElevation = AlertDialogDefaults.TonalElevation,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text("Hasil Ekspor ${uiState.exportFormat.extension.uppercase()} Siap", style = MaterialTheme.typography.titleLarge)
          Text(
            text = "Resolusi: $exportedPixelDimensions (Proyek editor Anda tetap terjaga)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Box(
            modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp, max = 300.dp),
            contentAlignment = Alignment.Center,
          ) {
            if (!renderedBmp.isRecycled) {
              Image(
                bitmap = renderedBmp.asImageBitmap(),
                contentDescription = "Pratinjau Hasil Ekspor",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(4.dp),
              )
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = { saveRenderedBitmapToGallery(renderedBmp) },
              enabled = !isExportDialogActionBusy,
              modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("creator_result_save_gallery_btn"),
            ) {
              Icon(Icons.Filled.Download, null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Simpan ke Galeri HP", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
            Button(
              onClick = { shareRenderedBitmap(renderedBmp) },
              enabled = !isExportDialogActionBusy,
              modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("creator_result_share_btn"),
            ) {
              Icon(Icons.Filled.Share, null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Bagikan", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
          }
          TextButton(
            onClick = { dismissExportPreview() },
            enabled = !isExportDialogActionBusy,
            modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp).testTag("creator_result_back_btn"),
          ) {
            Text("Kembali ke Editor", maxLines = 1, softWrap = false)
          }
        }
      }
    }
  }
}

@Composable
private fun AutoSaveStatusPill(status: AutoSaveStatus) {
  val semantic = QuotesPakpakThemeTokens.semanticColors
  val (label, tint, icon) =
    when (status) {
      AutoSaveStatus.IDLE -> Triple("Siap", MaterialTheme.colorScheme.onSurfaceVariant, Icons.Filled.CheckCircle)
      AutoSaveStatus.SAVING -> Triple("Menyimpan...", semantic.pending, Icons.Filled.Save)
      AutoSaveStatus.SAVED -> Triple("Tersimpan", semantic.verified, Icons.Filled.CheckCircle)
      AutoSaveStatus.ERROR -> Triple("Gagal menyimpan", semantic.rejected, Icons.Filled.ErrorOutline)
    }
  Surface(
    shape = RoundedCornerShape(50),
    color = tint.copy(alpha = 0.12f),
    modifier = Modifier.testTag("creator_autosave_status"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(13.dp))
      Spacer(Modifier.width(4.dp))
      Text(label, style = MaterialTheme.typography.labelSmall, color = tint, fontWeight = FontWeight.SemiBold)
    }
  }
}
