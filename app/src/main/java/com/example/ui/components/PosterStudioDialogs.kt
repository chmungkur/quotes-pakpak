package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.poster.PosterFormat
import com.example.poster.PosterOrnamentStyle
import com.example.poster.PosterTemplate
import com.example.ui.creator.CreatorUiFontCache
import com.example.ui.theme.PakpakGoldBright
import com.example.ui.theme.PakpakIvory
import com.example.ui.theme.PakpakObsidian

private enum class TemplateGalleryFilter(val label: String) {
  ALL("Semua"),
  DARK("Gelap Elegan"),
  LIGHT("Terang Klasik"),
  PAKPAK("Budaya & Emas"),
}

@Composable
fun PosterTemplateGalleryDialog(
  selectedTemplate: PosterTemplate,
  hasCustomPhoto: Boolean,
  previewQuoteText: String,
  onSelectTemplate: (PosterTemplate) -> Unit,
  onDismiss: () -> Unit,
) {
  var activeFilter by remember { mutableStateOf(TemplateGalleryFilter.ALL) }

  val filteredTemplates =
    remember(activeFilter) {
      when (activeFilter) {
        TemplateGalleryFilter.ALL -> PosterTemplate.entries
        TemplateGalleryFilter.DARK -> PosterTemplate.entries.filter { !it.isLightBackground }
        TemplateGalleryFilter.LIGHT -> PosterTemplate.entries.filter { it.isLightBackground }
        TemplateGalleryFilter.PAKPAK ->
          PosterTemplate.entries.filter {
            it.defaultOrnament == PosterOrnamentStyle.GEOMETRIC_PAKPAK ||
              it.defaultOrnament == PosterOrnamentStyle.GOLD_FRAME
          }
      }
    }

  val snippet =
    remember(previewQuoteText) {
      val clean = previewQuoteText.trim().ifBlank { "Njuah-njuah mo kita karina" }
      if (clean.length > 46) "“${clean.take(43)}…”" else "“$clean”"
    }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 20.dp)
          .widthIn(max = 620.dp)
          .heightIn(max = 680.dp),
      shape = RoundedCornerShape(24.dp),
      color = AlertDialogDefaults.containerColor,
      tonalElevation = AlertDialogDefaults.TonalElevation,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        PakpakOlesBorder(modifier = Modifier.fillMaxWidth().height(6.dp))

        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Pilih Template Poster (15 Gaya)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "Pratinjau warna, tipografi, dan ornamen dengan kutipan Anda.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("template_gallery_close_icon"),
            ) {
              Icon(Icons.Filled.Close, contentDescription = "Tutup galeri template")
            }
          }

          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(TemplateGalleryFilter.entries) { filter ->
              FilterChip(
                selected = activeFilter == filter,
                onClick = { activeFilter = filter },
                label = { Text(filter.label, maxLines = 1, softWrap = false) },
                modifier = Modifier.testTag("template_filter_${filter.name.lowercase()}"),
              )
            }
          }

          BoxWithConstraints(modifier = Modifier.fillMaxWidth().weight(1f, fill = false)) {
            val cols = if (maxWidth >= 460.dp) 3 else 2
            LazyVerticalGrid(
              columns = GridCells.Fixed(cols),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp, max = 440.dp),
            ) {
              items(filteredTemplates, key = { it.name }) { tpl ->
                val isSelected = selectedTemplate == tpl && !hasCustomPhoto
                val accentColor =
                  if (tpl.isLightBackground) Color(0xFF9E1B1E) else Color(0xFFE3BE4B)

                Surface(
                  onClick = {
                    onSelectTemplate(tpl)
                    onDismiss()
                  },
                  shape = RoundedCornerShape(16.dp),
                  border =
                    BorderStroke(
                      width = if (isSelected) 2.5.dp else 1.dp,
                      color =
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant,
                    ),
                  tonalElevation = if (isSelected) 4.dp else 1.dp,
                  modifier = Modifier.fillMaxWidth().testTag("template_gallery_item_${tpl.name}"),
                ) {
                  Column {
                    Box(
                      modifier =
                        Modifier.fillMaxWidth()
                          .height(92.dp)
                          .background(
                            Brush.linearGradient(
                              listOf(Color(tpl.previewBgStartInt), Color(tpl.previewBgEndInt))
                            )
                          )
                          .padding(10.dp),
                    ) {
                      // Subtle inner border accent reflecting ornament style
                      if (tpl.defaultOrnament != PosterOrnamentStyle.NONE) {
                        Box(
                          modifier =
                            Modifier.fillMaxSize()
                              .clip(RoundedCornerShape(8.dp))
                              .background(Color.Transparent)
                              .padding(2.dp),
                        )
                      }
                      Column(
                        modifier = Modifier.align(Alignment.Center).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                      ) {
                        Box(
                          modifier =
                            Modifier.width(28.dp)
                              .height(2.dp)
                              .background(accentColor, RoundedCornerShape(2.dp))
                        )
                        Text(
                          text = snippet,
                          fontFamily = CreatorUiFontCache.family(tpl.defaultFont.fontResId),
                          color = Color(tpl.defaultTextColor.colorInt),
                          style = MaterialTheme.typography.bodySmall,
                          fontWeight = FontWeight.Medium,
                          textAlign = TextAlign.Center,
                          maxLines = 2,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                      if (isSelected) {
                        Surface(
                          shape = CircleShape,
                          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                          modifier = Modifier.align(Alignment.TopEnd),
                        ) {
                          Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Terpilih",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(2.dp).size(16.dp),
                          )
                        }
                      }
                    }

                    Column(
                      modifier =
                        Modifier.fillMaxWidth()
                          .background(
                            if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.surface
                          )
                          .padding(horizontal = 10.dp, vertical = 8.dp),
                      verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                      Text(
                        text = tpl.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Text(
                        text = "${tpl.defaultFont.label} • ${tpl.defaultOrnament.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Text(
                        text = tpl.tagline,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                }
              }
            }
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("template_gallery_close_btn"),
            ) {
              Text("Tutup", maxLines = 1, softWrap = false)
            }
          }
        }
      }
    }
  }
}

@Composable
fun PosterFullscreenPreviewDialog(
  imageBitmap: ImageBitmap,
  format: PosterFormat,
  isExporting: Boolean,
  onSave: () -> Unit,
  onShare: () -> Unit,
  onDismiss: () -> Unit,
) {
  var scale by remember { mutableFloatStateOf(1f) }
  var offset by remember { mutableStateOf(Offset.Zero) }

  val transformableState =
    rememberTransformableState { _, zoomChange, panChange, _ ->
      val nextScale = (scale * zoomChange).coerceIn(1f, 3.2f)
      scale = nextScale
      offset =
        if (nextScale <= 1.02f) {
          Offset.Zero
        } else {
          Offset(
            x = (offset.x + panChange.x).coerceIn(-480f, 480f),
            y = (offset.y + panChange.y).coerceIn(-680f, 680f),
          )
        }
    }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxSize(),
      color = PakpakObsidian,
    ) {
      Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "Pratinjau Studio (${format.label})",
              style = MaterialTheme.typography.titleMedium,
              color = PakpakIvory,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "${format.widthPx} × ${format.heightPx} px • Cubit atau ketuk 2x untuk zoom",
              style = MaterialTheme.typography.labelSmall,
              color = PakpakGoldBright,
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            if (scale > 1.05f) {
              TextButton(
                onClick = {
                  scale = 1f
                  offset = Offset.Zero
                }
              ) {
                Icon(Icons.Filled.ZoomIn, null, tint = PakpakGoldBright, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("100%", color = PakpakGoldBright)
              }
            }
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("poster_fullscreen_close_btn"),
            ) {
              Icon(Icons.Filled.Close, contentDescription = "Tutup pratinjau penuh", tint = PakpakIvory)
            }
          }
        }

        Box(
          modifier =
            Modifier.fillMaxWidth()
              .weight(1f)
              .padding(vertical = 12.dp)
              .clip(RoundedCornerShape(16.dp))
              .pointerInput(Unit) {
                detectTapGestures(
                  onDoubleTap = {
                    if (scale > 1.2f) {
                      scale = 1f
                      offset = Offset.Zero
                    } else {
                      scale = 2f
                    }
                  }
                )
              }
              .transformable(state = transformableState),
          contentAlignment = Alignment.Center,
        ) {
          Image(
            bitmap = imageBitmap,
            contentDescription = "Pratinjau Layar Penuh Poster QUOTES PAKPAK",
            contentScale = ContentScale.Fit,
            modifier =
              Modifier.fillMaxWidth()
                .aspectRatio(format.aspectRatio)
                .graphicsLayer(
                  scaleX = scale,
                  scaleY = scale,
                  translationX = offset.x,
                  translationY = offset.y,
                ),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = onSave,
            enabled = !isExporting,
            border = BorderStroke(1.dp, PakpakGoldBright.copy(alpha = 0.7f)),
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
          ) {
            Icon(Icons.Filled.Download, null, tint = PakpakIvory)
            Spacer(Modifier.width(6.dp))
            Text("Simpan", color = PakpakIvory, maxLines = 1, softWrap = false)
          }
          Button(
            onClick = onShare,
            enabled = !isExporting,
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
          ) {
            Icon(Icons.Filled.Share, null)
            Spacer(Modifier.width(6.dp))
            Text("Bagikan", maxLines = 1, softWrap = false)
          }
        }
      }
    }
  }
}

@Composable
fun PosterEditTextDialog(
  initialLabel: String,
  initialPakpak: String,
  initialIndo: String,
  activeQuote: QuoteEntity,
  onApply: (label: String, pakpak: String, indo: String) -> Unit,
  onReset: () -> Unit,
  onDismiss: () -> Unit,
) {
  var draftPakpak by remember(initialPakpak) { mutableStateOf(initialPakpak) }
  var draftIndo by remember(initialIndo) { mutableStateOf(initialIndo) }
  var draftLabel by remember(initialLabel) { mutableStateOf(initialLabel) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Sunting Teks Poster") },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Perubahan ini hanya berlaku untuk desain poster saat ini dan tidak mengubah database koleksi utama.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = draftLabel,
          onValueChange = { draftLabel = it },
          label = { Text("Label Atas / Kategori") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = draftPakpak,
          onValueChange = { draftPakpak = it },
          label = { Text("Teks Utama (Pakpak)") },
          minLines = 2,
          maxLines = 4,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = draftIndo,
          onValueChange = { draftIndo = it },
          label = { Text("Terjemahan / Keterangan") },
          minLines = 2,
          maxLines = 4,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onApply(
            draftLabel.trim().ifBlank { initialLabel },
            draftPakpak.trim().ifBlank { activeQuote.pakpakText },
            draftIndo.trim(),
          )
        },
        modifier = Modifier.testTag("poster_save_local_text_btn"),
      ) {
        Text("Terapkan")
      }
    },
    dismissButton = {
      Row {
        TextButton(onClick = onReset) { Text("Reset Teks") }
        TextButton(onClick = onDismiss) { Text("Batal") }
      }
    },
  )
}

@Composable
fun PosterQuotePickerDialog(
  availableQuotes: List<QuoteEntity>,
  activeQuoteId: String?,
  reduceMotion: Boolean,
  onSelectQuote: (String) -> Unit,
  onOpenCustomCreator: () -> Unit,
  onDismiss: () -> Unit,
) {
  var selectedPickerFilter by remember { mutableStateOf<MainCategory?>(null) }
  val pickerQuotes =
    remember(availableQuotes, selectedPickerFilter) {
      if (selectedPickerFilter == null) availableQuotes
      else availableQuotes.filter { it.mainCategory == selectedPickerFilter?.code }
    }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 20.dp)
          .widthIn(max = 560.dp)
          .heightIn(max = 640.dp)
          .clip(RoundedCornerShape(24.dp)),
      shape = RoundedCornerShape(24.dp),
      color = AlertDialogDefaults.containerColor,
      tonalElevation = AlertDialogDefaults.TonalElevation,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        PakpakOlesBorder(modifier = Modifier.fillMaxWidth().height(7.dp))

        Column(
          modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 10.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "Pilih Kutipan Poster",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = AlertDialogDefaults.titleContentColor,
            )
            Text(
              text = "Ketuk salah satu Quotes, Umpama, atau Pantun Pakpak",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
              FilterChip(
                selected = selectedPickerFilter == null,
                onClick = { selectedPickerFilter = null },
                label = { Text("Semua") },
              )
            }
            items(MainCategory.entries) { cat ->
              val chipLabel =
                when (cat) {
                  MainCategory.QUOTES_PAKPAK -> "Quotes"
                  MainCategory.UMPAMA_PAKPAK -> "Umpama"
                  MainCategory.PANTUN_PAKPAK -> "Pantun"
                }
              FilterChip(
                selected = selectedPickerFilter == cat,
                onClick = { selectedPickerFilter = cat },
                label = { Text(chipLabel) },
              )
            }
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

        Box(modifier = Modifier.fillMaxWidth().weight(1f, fill = false)) {
          PakpakDialogContent(reduceMotion = reduceMotion) {
            LazyColumn(
              modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp, max = 360.dp),
              contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              items(pickerQuotes, key = { it.id }) { item ->
                val isSelected = item.id == activeQuoteId
                val itemCategory = MainCategory.fromCode(item.mainCategory)
                val badgeBg =
                  when (itemCategory) {
                    MainCategory.UMPAMA_PAKPAK -> MaterialTheme.colorScheme.secondaryContainer
                    MainCategory.PANTUN_PAKPAK -> MaterialTheme.colorScheme.tertiaryContainer
                    MainCategory.QUOTES_PAKPAK -> MaterialTheme.colorScheme.primaryContainer
                  }
                val badgeFg =
                  when (itemCategory) {
                    MainCategory.UMPAMA_PAKPAK -> MaterialTheme.colorScheme.onSecondaryContainer
                    MainCategory.PANTUN_PAKPAK -> MaterialTheme.colorScheme.onTertiaryContainer
                    MainCategory.QUOTES_PAKPAK -> MaterialTheme.colorScheme.onPrimaryContainer
                  }

                Surface(
                  onClick = {
                    onSelectQuote(item.id)
                    onDismiss()
                  },
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(14.dp),
                  color =
                    if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                  border =
                    BorderStroke(
                      width = if (isSelected) 1.5.dp else 1.dp,
                      color =
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                    ),
                ) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Surface(shape = RoundedCornerShape(6.dp), color = badgeBg) {
                        Text(
                          text = itemCategory.displayName,
                          style = MaterialTheme.typography.labelSmall,
                          fontWeight = FontWeight.SemiBold,
                          color = badgeFg,
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                      }
                      if (isSelected) {
                        Icon(
                          imageVector = Icons.Filled.CheckCircle,
                          contentDescription = "Terpilih",
                          tint = MaterialTheme.colorScheme.primary,
                          modifier = Modifier.size(18.dp),
                        )
                      }
                    }

                    Text(
                      text = "“${item.pakpakText}”",
                      style = MaterialTheme.typography.bodyMedium,
                      fontWeight = FontWeight.Medium,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )

                    if (item.indonesianTranslation.isNotBlank()) {
                      Text(
                        text = item.indonesianTranslation,
                        style = MaterialTheme.typography.labelSmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                }
              }
            }
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TextButton(
            onClick = {
              onDismiss()
              onOpenCustomCreator()
            },
            modifier = Modifier.testTag("picker_create_own_btn"),
          ) {
            Text("Buat Kata Sendiri", maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
          TextButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("picker_close_btn"),
          ) {
            Text("Tutup", maxLines = 1)
          }
        }
      }
    }
  }
}
