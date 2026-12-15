package com.example.ui.creator

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.withTranslation
import com.example.R
import com.example.creator.BackgroundMode
import com.example.creator.CanvasRatio
import com.example.creator.ColorComboPreset
import com.example.creator.CreatorPalette
import com.example.creator.CreatorTextAlign
import com.example.creator.CropAspectPreset
import com.example.creator.DesignCanvasRenderer
import com.example.creator.DesignEditorUiState
import com.example.creator.DesignLayer
import com.example.creator.DesignProject
import com.example.creator.DesignProjectOps
import com.example.creator.ExportFormat
import com.example.creator.ExportResolution
import com.example.creator.ImageLayer
import com.example.creator.LayerHorizontalAlign
import com.example.creator.LayerVerticalAlign
import com.example.creator.OrnamentCategory
import com.example.creator.OrnamentLayer
import com.example.creator.PakpakOrnamentElement
import java.util.Locale
import com.example.creator.TextLayer
import kotlin.math.roundToInt

enum class CreatorInspectorTab(val label: String) {
  ADD("Tambah"),
  BACKGROUND("Latar"),
  OBJECT("Objek"),
  LAYERS("Layer"),
  EXPORT("Ekspor"),
}

@Composable
fun CreatorInspectorPanel(
  uiState: DesignEditorUiState,
  activeTab: CreatorInspectorTab,
  onTabChange: (CreatorInspectorTab) -> Unit,
  onBeginContinuousEdit: () -> Unit,
  onCommitProject: (recordUndo: Boolean, (DesignProject) -> DesignProject) -> Unit,
  onApplyColorCombo: (ColorComboPreset) -> Unit,
  onSelectLayer: (String?) -> Unit,
  onAddText: () -> Unit,
  onOpenTextEditDialog: (TextLayer) -> Unit,
  onPickAddImage: () -> Unit,
  onPickReplaceImage: () -> Unit,
  onPickBackgroundImage: () -> Unit,
  onOpenQuoteLibrary: () -> Unit,
  onAddOrnament: (PakpakOrnamentElement) -> Unit,
  onBringForward: () -> Unit,
  onSendBackward: () -> Unit,
  onDuplicateSelected: () -> Unit,
  onDeleteSelected: () -> Unit,
  onToggleLock: (String) -> Unit,
  onToggleVisibility: (String) -> Unit,
  onSetExportResolution: (ExportResolution) -> Unit,
  onOpenSaveDialog: () -> Unit,
  onOpenFullscreenPreview: () -> Unit = {},
  onRenameLayer: (String, String) -> Unit = { _, _ -> },
  onAlignLayer: (LayerHorizontalAlign?, LayerVerticalAlign?) -> Unit = { _, _ -> },
  onApplyCropPreset: (CropAspectPreset) -> Unit = {},
  onRotate90: () -> Unit = {},
  onFlipH: () -> Unit = {},
  onFlipV: () -> Unit = {},
  onSetExportFormat: (ExportFormat) -> Unit = {},
  onSetJpgQuality: (Int) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  var renameTargetLayer by remember { mutableStateOf<DesignLayer?>(null) }

  Column(modifier = modifier.fillMaxWidth()) {
    ScrollableTabRow(
      selectedTabIndex = CreatorInspectorTab.entries.indexOf(activeTab),
      edgePadding = 8.dp,
      containerColor = MaterialTheme.colorScheme.surface,
    ) {
      CreatorInspectorTab.entries.forEach { tab ->
        Tab(
          selected = tab == activeTab,
          onClick = { onTabChange(tab) },
          text = { Text(tab.label, maxLines = 1) },
          modifier = Modifier.testTag("creator_tab_${tab.name.lowercase()}"),
        )
      }
    }

    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 14.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      when (activeTab) {
        CreatorInspectorTab.ADD ->
          AddTabContent(
            onAddText = onAddText,
            onPickAddImage = onPickAddImage,
            onOpenQuoteLibrary = onOpenQuoteLibrary,
            onAddOrnament = onAddOrnament,
          )
        CreatorInspectorTab.BACKGROUND ->
          BackgroundTabContent(
            project = uiState.project,
            onBeginContinuousEdit = onBeginContinuousEdit,
            onCommitProject = onCommitProject,
            onApplyColorCombo = onApplyColorCombo,
            onPickBackgroundImage = onPickBackgroundImage,
          )
        CreatorInspectorTab.OBJECT ->
          ObjectPropertiesTabContent(
            selected = uiState.selectedLayer,
            onBeginContinuousEdit = onBeginContinuousEdit,
            onCommitProject = onCommitProject,
            onOpenTextEditDialog = onOpenTextEditDialog,
            onPickReplaceImage = onPickReplaceImage,
            onToggleLock = onToggleLock,
            onDuplicateSelected = onDuplicateSelected,
            onDeleteSelected = onDeleteSelected,
            onRequestRename = { renameTargetLayer = it },
            onAlignLayer = onAlignLayer,
            onApplyCropPreset = onApplyCropPreset,
            onRotate90 = onRotate90,
            onFlipH = onFlipH,
            onFlipV = onFlipV,
          )
        CreatorInspectorTab.LAYERS ->
          LayersTabContent(
            layers = uiState.project.layers,
            selectedLayerId = uiState.selectedLayerId,
            onSelectLayer = onSelectLayer,
            onBringForward = onBringForward,
            onSendBackward = onSendBackward,
            onDuplicateSelected = onDuplicateSelected,
            onDeleteSelected = onDeleteSelected,
            onToggleLock = onToggleLock,
            onToggleVisibility = onToggleVisibility,
            onRequestRename = { renameTargetLayer = it },
          )
        CreatorInspectorTab.EXPORT ->
          ExportSettingsTabContent(
            project = uiState.project,
            exportResolution = uiState.exportResolution,
            exportFormat = uiState.exportFormat,
            jpgQuality = uiState.jpgQuality,
            onCommitProject = onCommitProject,
            onSetExportResolution = onSetExportResolution,
            onSetExportFormat = onSetExportFormat,
            onSetJpgQuality = onSetJpgQuality,
            onOpenSaveDialog = onOpenSaveDialog,
            onOpenFullscreenPreview = onOpenFullscreenPreview,
          )
      }
      Spacer(Modifier.height(14.dp))
    }
  }

  renameTargetLayer?.let { target ->
    var nameDraft by remember(target.id) { mutableStateOf(target.name) }
    AlertDialog(
      onDismissRequest = { renameTargetLayer = null },
      title = { Text("Ubah Nama Layer") },
      text = {
        OutlinedTextField(
          value = nameDraft,
          onValueChange = { nameDraft = it },
          label = { Text("Nama Layer") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().imePadding().testTag("creator_rename_layer_input"),
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onRenameLayer(target.id, nameDraft)
            renameTargetLayer = null
          },
          modifier = Modifier.testTag("creator_rename_layer_confirm_btn"),
        ) {
          Text("Simpan")
        }
      },
      dismissButton = {
        TextButton(onClick = { renameTargetLayer = null }) { Text("Batal") }
      },
    )
  }
}

@Composable
private fun AddTabContent(
  onAddText: () -> Unit,
  onPickAddImage: () -> Unit,
  onOpenQuoteLibrary: () -> Unit,
  onAddOrnament: (PakpakOrnamentElement) -> Unit,
) {
  val context = LocalContext.current
  val emblemBitmap: Bitmap? = remember {
    runCatching {
      BitmapFactory.decodeResource(
        context.resources,
        R.drawable.ic_pakpak_emblem,
        BitmapFactory.Options().apply { inSampleSize = 4 },
      )
    }.getOrNull()
  }

  Text("Tambah Elemen ke Kanvas", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    Button(
      onClick = onAddText,
      contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
      modifier = Modifier.weight(1f).testTag("creator_add_text_btn"),
    ) {
      Icon(Icons.Filled.TextFields, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(4.dp))
      Text("+ Teks", maxLines = 1)
    }
    FilledTonalButton(
      onClick = onPickAddImage,
      contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
      modifier = Modifier.weight(1f).testTag("creator_add_photo_btn"),
    ) {
      Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(4.dp))
      Text("+ Foto", maxLines = 1)
    }
    OutlinedButton(
      onClick = onOpenQuoteLibrary,
      contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
      modifier = Modifier.weight(1f).testTag("creator_pick_quote_btn"),
    ) {
      Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(4.dp))
      Text("Quotes", maxLines = 1)
    }
  }

  HorizontalDivider()

  var selectedCat by remember { mutableStateOf(OrnamentCategory.PAKPAK) }
  Text("Ornamen, Logo & Stiker", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    items(OrnamentCategory.entries) { cat ->
      FilterChip(
        selected = selectedCat == cat,
        onClick = { selectedCat = cat },
        label = { Text(cat.label) },
      )
    }
  }

  val itemsInCat = remember(selectedCat) { PakpakOrnamentElement.entries.filter { it.category == selectedCat } }
  LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
    items(itemsInCat, key = { it.name }) { element ->
      Surface(
        onClick = { onAddOrnament(element) },
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = Modifier.width(108.dp).testTag("creator_ornament_${element.name.lowercase()}"),
      ) {
        Column(
          modifier = Modifier.padding(10.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Canvas(modifier = Modifier.size(48.dp)) {
            drawIntoCanvas { canvas ->
              val native = canvas.nativeCanvas
              native.withTranslation(size.width / 2f, size.height / 2f) {
                DesignCanvasRenderer.drawPakpakOrnamentCanvas(
                  canvas = native,
                  element = element,
                  boxW = size.width * 0.88f,
                  boxH = size.height * 0.88f,
                  primaryArgb = element.defaultPrimaryColor.toInt(),
                  secondaryArgb = element.defaultSecondaryColor.toInt(),
                  alphaInt = 255,
                  strokeScale = size.width / 260f,
                  serifTypeface = Typeface.SERIF,
                  sansTypeface = Typeface.SANS_SERIF,
                  cachedEmblem = if (element == PakpakOrnamentElement.LOGO_QUOTES_PAKPAK) emblemBitmap else null,
                )
              }
            }
          }
          Text(
            text = element.label,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }

  if (selectedCat == OrnamentCategory.PAKPAK) {
    Text(
      text = "Identitas Pakpak: Logo resmi QUOTES PAKPAK, Siluet Sapo Pakpak, dan harmoni warna Merah, Hitam, Putih, Emas.",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BackgroundTabContent(
  project: DesignProject,
  onBeginContinuousEdit: () -> Unit,
  onCommitProject: (Boolean, (DesignProject) -> DesignProject) -> Unit,
  onApplyColorCombo: (ColorComboPreset) -> Unit,
  onPickBackgroundImage: () -> Unit,
) {
  Text("Ukuran & Rasio Kanvas", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
  FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
    CanvasRatio.entries.forEach { ratio ->
      FilterChip(
        selected = project.canvasRatio == ratio,
        onClick = { onCommitProject(true) { it.copy(canvasRatio = ratio) } },
        label = { Text(ratio.label) },
        modifier = Modifier.testTag("creator_ratio_${ratio.shortLabel}"),
      )
    }
  }

  Text("Kombinasi Warna Serasi", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    items(CreatorPalette.colorCombinations, key = { it.name }) { combo ->
      Surface(
        onClick = { onApplyColorCombo(combo) },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.width(106.dp).testTag("creator_combo_${combo.name.lowercase().replace(" ", "_")}"),
      ) {
        Column {
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(38.dp)
                .background(Brush.horizontalGradient(listOf(Color(combo.bgStartArgb), Color(combo.bgEndArgb))))
                .padding(6.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "Aa • ★",
              color = Color(combo.textColorArgb),
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
            )
          }
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 6.dp, vertical = 4.dp),
          ) {
            Text(
              text = combo.name,
              style = MaterialTheme.typography.labelSmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }

  Text("Jenis Latar Belakang", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
  FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
    BackgroundMode.entries.forEach { mode ->
      FilterChip(
        selected = project.background.mode == mode,
        onClick = {
          if (mode == BackgroundMode.IMAGE && project.background.imageLocalPath == null) {
            onPickBackgroundImage()
          } else {
            onCommitProject(true) { it.copy(background = it.background.copy(mode = mode)) }
          }
        },
        label = { Text(mode.label) },
        modifier = Modifier.testTag("creator_bg_mode_${mode.name.lowercase()}"),
      )
    }
  }

  when (project.background.mode) {
    BackgroundMode.SOLID -> {
      Text("Warna Solid", style = MaterialTheme.typography.labelLarge)
      CategorizedColorPickerPanel(
        selectedArgb = project.background.solidColorArgb,
        onSelect = { color ->
          onCommitProject(true) { it.copy(background = it.background.copy(mode = BackgroundMode.SOLID, solidColorArgb = color)) }
        },
      )
    }
    BackgroundMode.GRADIENT -> {
      Text("Preset Gradasi", style = MaterialTheme.typography.labelLarge)
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(CreatorPalette.gradientPresets) { (label, start, end) ->
          val active = project.background.gradientStartArgb == start && project.background.gradientEndArgb == end
          Surface(
            onClick = {
              onCommitProject(true) {
                it.copy(background = it.background.copy(mode = BackgroundMode.GRADIENT, gradientStartArgb = start, gradientEndArgb = end))
              }
            },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(if (active) 2.5.dp else 1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
            modifier = Modifier.size(width = 96.dp, height = 52.dp),
          ) {
            Box(
              modifier = Modifier.background(Brush.verticalGradient(listOf(Color(start), Color(end)))).padding(6.dp),
              contentAlignment = Alignment.BottomStart,
            ) {
              Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
          }
        }
      }
      InspectorSlider(
        label = "Sudut Gradasi",
        value = project.background.gradientAngleDeg,
        range = 0f..360f,
        valueText = "${project.background.gradientAngleDeg.roundToInt()}°",
        onBegin = onBeginContinuousEdit,
        onChange = { angle ->
          onCommitProject(false) { it.copy(background = it.background.copy(gradientAngleDeg = angle)) }
        },
      )
      Text("Warna Awal Gradasi", style = MaterialTheme.typography.labelMedium)
      CategorizedColorPickerPanel(
        selectedArgb = project.background.gradientStartArgb,
        onSelect = { c ->
          onCommitProject(true) { it.copy(background = it.background.copy(mode = BackgroundMode.GRADIENT, gradientStartArgb = c)) }
        },
      )
      Text("Warna Akhir Gradasi", style = MaterialTheme.typography.labelMedium)
      CategorizedColorPickerPanel(
        selectedArgb = project.background.gradientEndArgb,
        onSelect = { c ->
          onCommitProject(true) { it.copy(background = it.background.copy(mode = BackgroundMode.GRADIENT, gradientEndArgb = c)) }
        },
      )
    }
    BackgroundMode.IMAGE -> {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilledTonalButton(onClick = onPickBackgroundImage, modifier = Modifier.testTag("creator_pick_bg_photo_btn")) {
          Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text(if (project.background.imageLocalPath == null) "Pilih Foto Galeri" else "Ganti Foto Latar")
        }
      }
      if (project.background.imageLocalPath != null) {
        BackgroundPhotoInspectorSection(
          bg = project.background,
          onBeginContinuousEdit = onBeginContinuousEdit,
          onCommitProject = onCommitProject,
        )
      }
    }
  }

  TextureOverlayPickerSection(
    bg = project.background,
    onBeginContinuousEdit = onBeginContinuousEdit,
    onCommitProject = onCommitProject,
  )
}

@Composable
private fun ObjectPropertiesTabContent(
  selected: DesignLayer?,
  onBeginContinuousEdit: () -> Unit,
  onCommitProject: (Boolean, (DesignProject) -> DesignProject) -> Unit,
  onOpenTextEditDialog: (TextLayer) -> Unit,
  onPickReplaceImage: () -> Unit,
  onToggleLock: (String) -> Unit,
  onDuplicateSelected: () -> Unit,
  onDeleteSelected: () -> Unit,
  onRequestRename: (DesignLayer) -> Unit,
  onAlignLayer: (LayerHorizontalAlign?, LayerVerticalAlign?) -> Unit,
  onApplyCropPreset: (CropAspectPreset) -> Unit,
  onRotate90: () -> Unit,
  onFlipH: () -> Unit,
  onFlipV: () -> Unit,
) {
  if (selected == null) {
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Belum ada objek yang dipilih", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text(
          "Ketuk teks, foto, atau ornamen di kanvas atau tab Layer untuk mengubah tampilannya.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    return
  }

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = selected.name,
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f),
    )
    IconButton(onClick = { onRequestRename(selected) }, modifier = Modifier.testTag("creator_prop_rename_btn")) {
      Icon(Icons.Filled.Edit, contentDescription = "Ubah Nama Layer")
    }
    IconButton(onClick = { onToggleLock(selected.id) }, modifier = Modifier.testTag("creator_prop_lock_btn")) {
      Icon(
        imageVector = if (selected.isLocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
        contentDescription = if (selected.isLocked) "Buka Kunci" else "Kunci Objek",
        tint = if (selected.isLocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
      )
    }
    IconButton(onClick = onDuplicateSelected, modifier = Modifier.testTag("creator_prop_dup_btn")) {
      Icon(Icons.Filled.ContentCopy, contentDescription = "Duplikat")
    }
    IconButton(onClick = onDeleteSelected, modifier = Modifier.testTag("creator_prop_del_btn")) {
      Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
    }
  }

  if (selected.isLocked) {
    Text(
      text = "Objek ini terkunci. Buka kunci untuk menggeser atau mengubah properti.",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.error,
    )
  }

  when (selected) {
    is TextLayer -> {
      var isEditingInlineText by remember(selected.id) { mutableStateOf(false) }
      OutlinedTextField(
        value = selected.text,
        onValueChange = { newText ->
          if (!isEditingInlineText) {
            isEditingInlineText = true
            onBeginContinuousEdit()
          }
          onCommitProject(false) { proj ->
            DesignProjectOps.updateLayer(proj, selected.id) { l -> if (l is TextLayer) l.copy(text = newText) else l }
          }
        },
        label = { Text("Isi Teks (Indonesia / Pakpak)") },
        maxLines = 3,
        modifier =
          Modifier.fillMaxWidth()
            .onFocusChanged { focusState ->
              if (!focusState.isFocused) {
                isEditingInlineText = false
              }
            }
            .testTag("creator_text_input"),
      )
      OutlinedButton(onClick = { onOpenTextEditDialog(selected) }, modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text("Buka Editor Teks Penuh")
      }

      GroupedFontPickerPanel(
        selectedFont = selected.font,
        onSelectFont = { font ->
          onCommitProject(true) { proj ->
            DesignProjectOps.updateLayer(proj, selected.id) { l -> if (l is TextLayer) l.copy(font = font) else l }
          }
        },
      )

      Text("Gaya & Perataan", style = MaterialTheme.typography.labelLarge)
      @OptIn(ExperimentalLayoutApi::class)
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        FilterChip(
          selected = selected.isBold,
          onClick = {
            onCommitProject(true) { proj ->
              DesignProjectOps.updateLayer(proj, selected.id) { l -> if (l is TextLayer) l.copy(isBold = !l.isBold) else l }
            }
          },
          label = { Text("Tebal") },
          leadingIcon = { Icon(Icons.Filled.FormatBold, null, modifier = Modifier.size(16.dp)) },
        )
        FilterChip(
          selected = selected.isItalic,
          onClick = {
            onCommitProject(true) { proj ->
              DesignProjectOps.updateLayer(proj, selected.id) { l -> if (l is TextLayer) l.copy(isItalic = !l.isItalic) else l }
            }
          },
          label = { Text("Miring") },
          leadingIcon = { Icon(Icons.Filled.FormatItalic, null, modifier = Modifier.size(16.dp)) },
        )
        FilterChip(
          selected = selected.isUppercase,
          onClick = {
            onCommitProject(true) { proj ->
              DesignProjectOps.updateLayer(proj, selected.id) { l -> if (l is TextLayer) l.copy(isUppercase = !l.isUppercase) else l }
            }
          },
          label = { Text("KAPITAL") },
          modifier = Modifier.testTag("creator_text_uppercase_chip"),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          CreatorTextAlign.entries.forEach { align ->
            val icon =
              when (align) {
                CreatorTextAlign.LEFT -> Icons.AutoMirrored.Filled.FormatAlignLeft
                CreatorTextAlign.CENTER -> Icons.Filled.FormatAlignCenter
                CreatorTextAlign.RIGHT -> Icons.AutoMirrored.Filled.FormatAlignRight
              }
            IconButton(
              onClick = {
                onCommitProject(true) { proj ->
                  DesignProjectOps.updateLayer(proj, selected.id) { l -> if (l is TextLayer) l.copy(alignment = align) else l }
                }
              },
            ) {
              Icon(
                imageVector = icon,
                contentDescription = align.label,
                tint = if (selected.alignment == align) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      Text("Warna Teks", style = MaterialTheme.typography.labelLarge)
      CategorizedColorPickerPanel(
        selectedArgb = selected.colorArgb,
        onSelect = { color ->
          onCommitProject(true) { proj ->
            DesignProjectOps.updateLayer(proj, selected.id) { l -> if (l is TextLayer) l.copy(colorArgb = color) else l }
          }
        },
      )

      InspectorSlider(
        label = "Ukuran Teks",
        value = selected.fontSizeSp,
        range = 16f..86f,
        valueText = "${selected.fontSizeSp.roundToInt()} sp",
        onBegin = onBeginContinuousEdit,
        onChange = { v ->
          onCommitProject(false) { proj ->
            DesignProjectOps.updateLayer(proj, selected.id) { l -> if (l is TextLayer) l.copy(fontSizeSp = v) else l }
          }
        },
      )
      InspectorSlider(
        label = "Jarak Antarbaris",
        value = selected.lineHeightMultiplier,
        range = 0.9f..1.8f,
        valueText = String.format(Locale.US, "%.2fx", selected.lineHeightMultiplier),
        onBegin = onBeginContinuousEdit,
        onChange = { v ->
          onCommitProject(false) { proj ->
            DesignProjectOps.updateLayer(proj, selected.id) { l -> if (l is TextLayer) l.copy(lineHeightMultiplier = v) else l }
          }
        },
      )
      InspectorSlider(
        label = "Jarak Antarhuruf",
        value = selected.letterSpacingEm,
        range = -0.04f..0.40f,
        valueText = String.format(Locale.US, "%.2fem", selected.letterSpacingEm),
        onBegin = onBeginContinuousEdit,
        onChange = { v ->
          onCommitProject(false) { proj ->
            DesignProjectOps.updateLayer(proj, selected.id) { l -> if (l is TextLayer) l.copy(letterSpacingEm = v) else l }
          }
        },
      )
      InspectorSlider(
        label = "Garis Tepi (Outline)",
        value = selected.outlineWidthPx,
        range = 0f..14f,
        valueText = "${selected.outlineWidthPx.roundToInt()} px",
        onBegin = onBeginContinuousEdit,
        onChange = { v ->
          onCommitProject(false) { proj ->
            DesignProjectOps.updateLayer(proj, selected.id) { l -> if (l is TextLayer) l.copy(outlineWidthPx = v) else l }
          }
        },
      )
      if (selected.outlineWidthPx > 0.4f) {
        Text("Warna Outline", style = MaterialTheme.typography.labelMedium)
        CategorizedColorPickerPanel(
          selectedArgb = selected.outlineColorArgb,
          onSelect = { color ->
            onCommitProject(true) { proj ->
              DesignProjectOps.updateLayer(proj, selected.id) { l -> if (l is TextLayer) l.copy(outlineColorArgb = color) else l }
            }
          },
        )
      }
      InspectorSlider(
        label = "Bayangan (Shadow)",
        value = selected.shadowRadius,
        range = 0f..22f,
        valueText = "${selected.shadowRadius.roundToInt()}",
        onBegin = onBeginContinuousEdit,
        onChange = { v ->
          onCommitProject(false) { proj ->
            DesignProjectOps.updateLayer(proj, selected.id) { l -> if (l is TextLayer) l.copy(shadowRadius = v) else l }
          }
        },
      )
      if (selected.shadowRadius > 0.5f) {
        InspectorSlider(
          label = "Geser Bayangan X",
          value = selected.shadowOffsetX,
          range = -14f..14f,
          valueText = "${selected.shadowOffsetX.roundToInt()} px",
          onBegin = onBeginContinuousEdit,
          onChange = { v ->
            onCommitProject(false) { proj ->
              DesignProjectOps.updateLayer(proj, selected.id) { l -> if (l is TextLayer) l.copy(shadowOffsetX = v) else l }
            }
          },
        )
        InspectorSlider(
          label = "Geser Bayangan Y",
          value = selected.shadowOffsetY,
          range = -14f..14f,
          valueText = "${selected.shadowOffsetY.roundToInt()} px",
          onBegin = onBeginContinuousEdit,
          onChange = { v ->
            onCommitProject(false) { proj ->
              DesignProjectOps.updateLayer(proj, selected.id) { l -> if (l is TextLayer) l.copy(shadowOffsetY = v) else l }
            }
          },
        )
      }

      Text("Latar Belakang Teks", style = MaterialTheme.typography.labelLarge)
      CategorizedColorPickerPanel(
        selectedArgb = selected.backgroundColorArgb,
        onClear = {
          onCommitProject(true) { proj ->
            DesignProjectOps.updateLayer(proj, selected.id) { l -> if (l is TextLayer) l.copy(backgroundColorArgb = null) else l }
          }
        },
        onSelect = { color ->
          onCommitProject(true) { proj ->
            DesignProjectOps.updateLayer(proj, selected.id) { l -> if (l is TextLayer) l.copy(backgroundColorArgb = color) else l }
          }
        },
      )
      if (selected.backgroundColorArgb != null) {
        InspectorSlider(
          label = "Sudut Latar Teks",
          value = selected.backgroundCornerRadiusDp,
          range = 0f..48f,
          valueText = "${selected.backgroundCornerRadiusDp.roundToInt()} dp",
          onBegin = onBeginContinuousEdit,
          onChange = { v ->
            onCommitProject(false) { proj ->
              DesignProjectOps.updateLayer(proj, selected.id) { l -> if (l is TextLayer) l.copy(backgroundCornerRadiusDp = v) else l }
            }
          },
        )
      }
    }

    is ImageLayer -> {
      PhotoLayerInspectorSection(
        layer = selected,
        onBeginContinuousEdit = onBeginContinuousEdit,
        onCommitProject = onCommitProject,
        onPickReplaceImage = onPickReplaceImage,
        onApplyCropPreset = onApplyCropPreset,
        onRotate90 = onRotate90,
        onFlipH = onFlipH,
        onFlipV = onFlipV,
      )
    }

    is OrnamentLayer -> {
      Text("Warna Utama Ornamen", style = MaterialTheme.typography.labelLarge)
      CategorizedColorPickerPanel(
        selectedArgb = selected.primaryColorArgb,
        onSelect = { color ->
          onCommitProject(true) { proj ->
            DesignProjectOps.updateLayer(proj, selected.id) { l -> if (l is OrnamentLayer) l.copy(primaryColorArgb = color) else l }
          }
        },
      )
      Text("Warna Aksen Sekunder", style = MaterialTheme.typography.labelLarge)
      CategorizedColorPickerPanel(
        selectedArgb = selected.secondaryColorArgb,
        onSelect = { color ->
          onCommitProject(true) { proj ->
            DesignProjectOps.updateLayer(proj, selected.id) { l -> if (l is OrnamentLayer) l.copy(secondaryColorArgb = color) else l }
          }
        },
      )
      InspectorSlider(
        label = "Ukuran Ornamen",
        value = selected.sizeFraction,
        range = 0.08f..0.95f,
        valueText = "${(selected.sizeFraction * 100).roundToInt()}%",
        onBegin = onBeginContinuousEdit,
        onChange = { v ->
          onCommitProject(false) { proj ->
            DesignProjectOps.updateLayer(proj, selected.id) { l -> if (l is OrnamentLayer) l.copy(sizeFraction = v) else l }
          }
        },
      )
    }
  }

  HorizontalDivider()
  Text("Perataan & Transformasi", style = MaterialTheme.typography.labelLarge)
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
    OutlinedButton(
      onClick = { onAlignLayer(LayerHorizontalAlign.LEFT, null) },
      contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
      modifier = Modifier.weight(1f).heightIn(min = 48.dp),
    ) { Text("Kiri", style = MaterialTheme.typography.labelSmall, maxLines = 1) }
    OutlinedButton(
      onClick = { onAlignLayer(LayerHorizontalAlign.CENTER, null) },
      contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
      modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("creator_center_x_btn"),
    ) { Text("Tengah H", style = MaterialTheme.typography.labelSmall, maxLines = 1) }
    OutlinedButton(
      onClick = { onAlignLayer(LayerHorizontalAlign.RIGHT, null) },
      contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
      modifier = Modifier.weight(1f).heightIn(min = 48.dp),
    ) { Text("Kanan", style = MaterialTheme.typography.labelSmall, maxLines = 1) }
  }
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
    OutlinedButton(
      onClick = { onAlignLayer(null, LayerVerticalAlign.TOP) },
      contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
      modifier = Modifier.weight(1f).heightIn(min = 48.dp),
    ) { Text("Atas", style = MaterialTheme.typography.labelSmall, maxLines = 1) }
    OutlinedButton(
      onClick = { onAlignLayer(LayerHorizontalAlign.CENTER, LayerVerticalAlign.CENTER) },
      contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
      modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("creator_center_both_btn"),
    ) {
      Icon(Icons.Filled.CenterFocusStrong, contentDescription = null, modifier = Modifier.size(14.dp))
      Spacer(Modifier.width(3.dp))
      Text("Tengah", style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
    OutlinedButton(
      onClick = { onAlignLayer(null, LayerVerticalAlign.BOTTOM) },
      contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
      modifier = Modifier.weight(1f).heightIn(min = 48.dp),
    ) { Text("Bawah", style = MaterialTheme.typography.labelSmall, maxLines = 1) }
  }

  InspectorSlider(
    label = "Skala",
    value = selected.scale,
    range = 0.35f..2.4f,
    valueText = "${(selected.scale * 100).roundToInt()}%",
    onBegin = onBeginContinuousEdit,
    onChange = { v ->
      onCommitProject(false) { proj ->
        DesignProjectOps.updateLayer(proj, selected.id) { it.copyTransform(scale = v) }
      }
    },
  )
  InspectorSlider(
    label = "Rotasi",
    value = selected.rotationDeg,
    range = -180f..180f,
    valueText = "${selected.rotationDeg.roundToInt()}°",
    onBegin = onBeginContinuousEdit,
    onChange = { v ->
      onCommitProject(false) { proj ->
        DesignProjectOps.updateLayer(proj, selected.id) { it.copyTransform(rotationDeg = v) }
      }
    },
  )
  InspectorSlider(
    label = "Transparansi",
    value = selected.opacity,
    range = 0.1f..1f,
    valueText = "${(selected.opacity * 100).roundToInt()}%",
    onBegin = onBeginContinuousEdit,
    onChange = { v ->
      onCommitProject(false) { proj ->
        DesignProjectOps.updateLayer(proj, selected.id) { it.copyTransform(opacity = v) }
      }
    },
  )
}

@Composable
private fun LayersTabContent(
  layers: List<DesignLayer>,
  selectedLayerId: String?,
  onSelectLayer: (String?) -> Unit,
  onBringForward: () -> Unit,
  onSendBackward: () -> Unit,
  onDuplicateSelected: () -> Unit,
  onDeleteSelected: () -> Unit,
  onToggleLock: (String) -> Unit,
  onToggleVisibility: (String) -> Unit,
  onRequestRename: (DesignLayer) -> Unit,
) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
    Text("Daftar Layer (${layers.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
      IconButton(onClick = onBringForward, enabled = selectedLayerId != null, modifier = Modifier.testTag("creator_layer_up_btn")) {
        Icon(Icons.Filled.ArrowUpward, contentDescription = "Majukan Layer")
      }
      IconButton(onClick = onSendBackward, enabled = selectedLayerId != null, modifier = Modifier.testTag("creator_layer_down_btn")) {
        Icon(Icons.Filled.ArrowDownward, contentDescription = "Mundurkan Layer")
      }
      IconButton(onClick = onDuplicateSelected, enabled = selectedLayerId != null, modifier = Modifier.testTag("creator_layer_dup_btn")) {
        Icon(Icons.Filled.ContentCopy, contentDescription = "Duplikat Layer")
      }
      IconButton(onClick = onDeleteSelected, enabled = selectedLayerId != null, modifier = Modifier.testTag("creator_layer_del_btn")) {
        Icon(Icons.Filled.Delete, contentDescription = "Hapus Layer", tint = MaterialTheme.colorScheme.error)
      }
    }
  }

  if (layers.isEmpty()) {
    Text("Kanvas masih kosong. Tambahkan teks, foto, stiker, atau ornamen pada tab Tambah.", style = MaterialTheme.typography.bodySmall)
    return
  }

  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    layers.asReversed().forEach { layer ->
      val isSelected = layer.id == selectedLayerId
      val typeIcon =
        when (layer) {
          is TextLayer -> Icons.Filled.TextFields
          is ImageLayer -> Icons.Filled.Image
          is OrnamentLayer -> Icons.Filled.AutoAwesome
        }
      Surface(
        onClick = { onSelectLayer(layer.id) },
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth().testTag("creator_layer_item_${layer.id}"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(typeIcon, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(layer.name, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val subtitle =
              when (layer) {
                is TextLayer -> layer.text.replace("\n", " ")
                is ImageLayer -> "Foto • ${layer.filter.label} • ${layer.blendMode.label}"
                is OrnamentLayer -> layer.element.label
              }
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
          IconButton(onClick = { onRequestRename(layer) }) {
            Icon(Icons.Filled.Edit, contentDescription = "Ubah Nama Layer", modifier = Modifier.size(17.dp))
          }
          IconButton(onClick = { onToggleVisibility(layer.id) }) {
            Icon(
              imageVector = if (layer.isVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
              contentDescription = if (layer.isVisible) "Sembunyikan Layer" else "Tampilkan Layer",
              modifier = Modifier.size(18.dp),
            )
          }
          IconButton(onClick = { onToggleLock(layer.id) }) {
            Icon(
              imageVector = if (layer.isLocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
              contentDescription = if (layer.isLocked) "Buka Kunci" else "Kunci Layer",
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExportSettingsTabContent(
  project: DesignProject,
  exportResolution: ExportResolution,
  exportFormat: ExportFormat,
  jpgQuality: Int,
  onCommitProject: (Boolean, (DesignProject) -> DesignProject) -> Unit,
  onSetExportResolution: (ExportResolution) -> Unit,
  onSetExportFormat: (ExportFormat) -> Unit,
  onSetJpgQuality: (Int) -> Unit,
  onOpenSaveDialog: () -> Unit,
  onOpenFullscreenPreview: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Tampilkan Logo QUOTES PAKPAK", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
          Text(
            "Emblem & tulisan QUOTES PAKPAK di bagian atas kanvas",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Switch(
          checked = project.showTopPakpakLogo,
          onCheckedChange = { checked -> onCommitProject(true) { it.copy(showTopPakpakLogo = checked) } },
          modifier = Modifier.testTag("creator_logo_switch"),
        )
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Tampilkan Watermark Bawah", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
          Text(
            "Menyematkan tanda tangan QUOTES PAKPAK di kaki kanvas",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Switch(
          checked = project.showBottomWatermark,
          onCheckedChange = { checked -> onCommitProject(true) { it.copy(showBottomWatermark = checked) } },
          modifier = Modifier.testTag("creator_watermark_switch"),
        )
      }
    }
  }

  Text("Format Berkas Ekspor", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
  FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
    ExportFormat.entries.forEach { fmt ->
      FilterChip(
        selected = exportFormat == fmt,
        onClick = { onSetExportFormat(fmt) },
        label = { Text(fmt.label) },
        modifier = Modifier.testTag("creator_fmt_${fmt.name.lowercase()}"),
      )
    }
  }

  if (exportFormat == ExportFormat.JPG) {
    InspectorSlider(
      label = "Kualitas Kompresi JPG",
      value = jpgQuality.toFloat(),
      range = 75f..100f,
      valueText = "$jpgQuality%",
      onBegin = {},
      onChange = { v -> onSetJpgQuality(v.roundToInt()) },
    )
  }

  Text("Resolusi Output (${exportFormat.extension.uppercase()})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
  FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
    ExportResolution.entries.forEach { res ->
      val safeScale = DesignCanvasRenderer.computeSafeExportScale(project.canvasRatio, res.scaleMultiplier)
      val outW = (project.canvasRatio.widthPx * safeScale).roundToInt()
      val outH = (project.canvasRatio.heightPx * safeScale).roundToInt()
      FilterChip(
        selected = exportResolution == res,
        onClick = { onSetExportResolution(res) },
        label = { Text("${res.label} (${outW}×${outH})") },
        modifier = Modifier.testTag("creator_res_${res.name.lowercase()}"),
      )
    }
  }

  OutlinedButton(
    onClick = onOpenFullscreenPreview,
    modifier = Modifier.fillMaxWidth().testTag("creator_export_tab_fullscreen_btn"),
  ) {
    Icon(Icons.Filled.Fullscreen, contentDescription = null, modifier = Modifier.size(18.dp))
    Spacer(Modifier.width(6.dp))
    Text("Lihat Pratinjau Layar Penuh")
  }

  FilledTonalButton(
    onClick = onOpenSaveDialog,
    modifier = Modifier.fillMaxWidth().testTag("creator_export_tab_save_project_btn"),
  ) {
    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
    Spacer(Modifier.width(6.dp))
    Text("Simpan ke Karya Saya / Draft Saya")
  }

  Text(
    text = "Semua desain & proyek disimpan secara pribadi dan diekspor menjadi PNG atau JPG beresolusi tinggi secara 100% luring.",
    style = MaterialTheme.typography.labelSmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
  )
}
