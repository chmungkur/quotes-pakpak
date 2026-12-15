package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.creator.MyCreationsGalleryViewModel
import com.example.creator.ProjectStatus
import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.poster.PosterTemplate
import com.example.ui.components.PakpakOlesBorder
import com.example.ui.components.pakpakPressFeedback
import com.example.ui.components.rememberReduceMotion
import com.example.ui.theme.PakpakGoldBright
import com.example.ui.theme.PakpakIvory
import com.example.ui.theme.PakpakObsidian
import com.example.ui.theme.QuotesPakpakThemeTokens

@Composable
fun StudioHubScreen(
  availableQuotes: List<QuoteEntity>,
  onOpenBlankCanvas: () -> Unit,
  onOpenWithPhoto: (Uri) -> Unit,
  onOpenFromTemplateAndQuote: (PosterTemplate, QuoteEntity) -> Unit,
  onOpenQuickPoster: (String) -> Unit,
  onOpenProject: (String) -> Unit,
  onOpenGallery: () -> Unit,
  onOpenSettings: () -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val reduceMotion = rememberReduceMotion()

  val galleryViewModel: MyCreationsGalleryViewModel =
    viewModel(factory = MyCreationsGalleryViewModel.factory(context.applicationContext))
  val galleryState by galleryViewModel.uiState.collectAsStateWithLifecycle()

  LaunchedEffect(Unit) {
    galleryViewModel.refresh()
  }

  var showTemplateQuoteDialog by remember { mutableStateOf(false) }

  // Zero-permission Photo Picker for Method 1: Edit Foto Galeri
  val pickPhotoLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        onOpenWithPhoto(uri)
      }
    }

  LazyColumn(
    modifier = Modifier.fillMaxSize().testTag("studio_hub_screen"),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Header Banner + Settings Shortcut
    item {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PakpakObsidian),
        border = BorderStroke(1.dp, PakpakGoldBright.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          PakpakOlesBorder(modifier = Modifier.fillMaxWidth().height(5.dp))
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.size(44.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.Brush,
                contentDescription = null,
                tint = PakpakIvory,
                modifier = Modifier.size(22.dp),
              )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Studio Karya Pakpak",
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                fontWeight = FontWeight.Bold,
                color = PakpakGoldBright,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "Editor Foto, Layer & Poster Offline",
                style = MaterialTheme.typography.labelSmall,
                color = PakpakIvory.copy(alpha = 0.88f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            IconButton(
              onClick = onOpenSettings,
              modifier = Modifier.size(48.dp).testTag("studio_settings_btn"),
            ) {
              Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = "Pengaturan Aplikasi",
                tint = PakpakIvory,
              )
            }
          }
        }
      }
    }

    // 3 Creation Methods
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Pilih Metode Berkarya",
          style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp),
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = "Semua proses pengeditan foto, lapisan objek, teks, dan ekspor HD berjalan 100% di perangkat Anda tanpa internet.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        CreationMethodCard(
          icon = Icons.Filled.AddPhotoAlternate,
          title = "1. Edit Foto dari Galeri",
          subtitle =
            "Ambil foto dari galeri lalu pangkas, putar, balik, atur cahaya, kontras, warna, blur, vignette, teks, dan stiker.",
          buttonLabel = "Pilih Foto & Edit",
          accentColor = MaterialTheme.colorScheme.primary,
          reduceMotion = reduceMotion,
          testTag = "studio_method_photo",
          onClick = {
            runCatching {
              pickPhotoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }.onFailure {
              onShowMessage("Pemilih foto tidak tersedia di perangkat ini.")
            }
          },
        )

        CreationMethodCard(
          icon = Icons.Filled.Palette,
          title = "2. Template & Kutipan Pakpak",
          subtitle =
            "Pilih salah satu dari 15 tema visual, padukan dengan kutipan Pakpak atau Umpama, lalu ubah bebas tiap lapisan di Editor Pro.",
          buttonLabel = "Pilih Template & Kutipan",
          accentColor = MaterialTheme.colorScheme.secondary,
          reduceMotion = reduceMotion,
          testTag = "studio_method_template",
          onClick = {
            if (availableQuotes.isEmpty()) {
              onShowMessage("Koleksi kutipan masih dimuat.")
            } else {
              showTemplateQuoteDialog = true
            }
          },
        )

        CreationMethodCard(
          icon = Icons.Filled.AddBox,
          title = "3. Kanvas Kosong (Mulai Baru)",
          subtitle =
            "Buka kanvas bersih dengan layer kosong sepenuhnya. Tambahkan foto, bentuk geometris, bingkai, tekstur, dekorasi Pakpak, dan tipografi sesuka hati.",
          buttonLabel = "Buka Kanvas Kosong",
          accentColor = MaterialTheme.colorScheme.tertiary,
          reduceMotion = reduceMotion,
          testTag = "studio_method_blank",
          onClick = onOpenBlankCanvas,
        )
      }
    }

    // Quick Poster Studio shortcut (15 automatic templates)
    availableQuotes.firstOrNull()?.let { firstQuote ->
      item {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.AutoAwesome,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(28.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Poster Cepat (15 Tema)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "Buat poster instan sekali ketuk dari koleksi ungkapan Pakpak.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Spacer(Modifier.width(8.dp))
            FilledTonalButton(
              onClick = { onOpenQuickPoster(firstQuote.id) },
              modifier = Modifier.heightIn(min = 48.dp).testTag("studio_quick_poster_btn"),
            ) {
              Text("Buka", maxLines = 1, softWrap = false)
            }
          }
        }
      }
    }

    // Saved Projects & Drafts Shortcut
    item {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Filled.Collections,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Spacer(Modifier.width(8.dp))
              Column {
                Text(
                  text = "Galeri Karya & Draft Saya",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = "${galleryState.completedWorks.size} karya selesai • ${galleryState.drafts.size} draft luring",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            OutlinedButton(
              onClick = onOpenGallery,
              modifier = Modifier.heightIn(min = 48.dp).testTag("studio_open_gallery_btn"),
            ) {
              Text("Lihat Semua", maxLines = 1, softWrap = false)
            }
          }

          val recentProjects = (galleryState.drafts + galleryState.completedWorks).sortedByDescending { it.updatedAtMs }.take(3)
          if (recentProjects.isNotEmpty()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Text(
              text = "Lanjutkan Terakhir",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            recentProjects.forEach { summary ->
              Surface(
                onClick = { onOpenProject(summary.id) },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f),
                modifier = Modifier.fillMaxWidth().testTag("studio_recent_${summary.id}"),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary,
                  )
                  Spacer(Modifier.width(10.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = summary.title,
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.SemiBold,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = "${summary.status.label} • ${summary.ratio.shortLabel} • ${summary.layerCount} layer",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }
            }
          }
        }
      }
    }

    // Offline privacy promise pill
    item {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = QuotesPakpakThemeTokens.semanticColors.verified.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, QuotesPakpakThemeTokens.semanticColors.verified.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.OfflinePin,
            contentDescription = null,
            tint = QuotesPakpakThemeTokens.semanticColors.verified,
          )
          Text(
            text = "100% Luring & Privat: Foto galeri, proyek, dan ekspor HD PNG/JPG diproses langsung di perangkat tanpa unggahan ke server mana pun.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }

  if (showTemplateQuoteDialog && availableQuotes.isNotEmpty()) {
    TemplateAndQuoteWizardDialog(
      availableQuotes = availableQuotes,
      onDismiss = { showTemplateQuoteDialog = false },
      onConfirm = { tpl, quote ->
        showTemplateQuoteDialog = false
        onOpenFromTemplateAndQuote(tpl, quote)
      },
    )
  }
}

@Composable
private fun CreationMethodCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  buttonLabel: String,
  accentColor: Color,
  reduceMotion: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  val interaction = remember { MutableInteractionSource() }
  Card(
    onClick = onClick,
    interactionSource = interaction,
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier =
      Modifier.fillMaxWidth()
        .pakpakPressFeedback(interaction, reduceMotion, 0.985f)
        .testTag(testTag),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = accentColor.copy(alpha = 0.14f),
          modifier = Modifier.size(42.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(imageVector = icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(21.dp))
          }
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 17.5.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
      ) {
        Text(buttonLabel, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.width(6.dp))
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
      }
    }
  }
}

@Composable
private fun TemplateAndQuoteWizardDialog(
  availableQuotes: List<QuoteEntity>,
  onDismiss: () -> Unit,
  onConfirm: (PosterTemplate, QuoteEntity) -> Unit,
) {
  var chosenTemplate by remember { mutableStateOf(PosterTemplate.BUDAYA_PAKPAK) }
  var chosenQuote by remember(availableQuotes) { mutableStateOf(availableQuotes.first()) }
  var searchQuery by remember { mutableStateOf("") }

  val filteredQuotes =
    remember(searchQuery, availableQuotes) {
      val q = searchQuery.trim()
      if (q.isEmpty()) availableQuotes.take(30)
      else
        availableQuotes
          .filter {
            it.pakpakText.contains(q, ignoreCase = true) ||
              it.indonesianTranslation.contains(q, ignoreCase = true)
          }
          .take(30)
    }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Pilih Template & Kutipan") },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text("1. Tema Visual (15 Pilihan)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(PosterTemplate.entries, key = { it.name }) { tpl ->
            val selected = chosenTemplate == tpl
            Surface(
              onClick = { chosenTemplate = tpl },
              shape = RoundedCornerShape(12.dp),
              border =
                BorderStroke(
                  if (selected) 2.5.dp else 1.dp,
                  if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                ),
              modifier = Modifier.width(116.dp).testTag("wizard_tpl_${tpl.name}"),
            ) {
              Column {
                Box(
                  modifier =
                    Modifier.fillMaxWidth()
                      .height(36.dp)
                      .background(
                        Brush.linearGradient(listOf(Color(tpl.previewBgStartInt), Color(tpl.previewBgEndInt)))
                      ),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = "Aa",
                    color = Color(tpl.defaultTextColor.colorInt),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                  )
                }
                Text(
                  text = tpl.label,
                  style = MaterialTheme.typography.labelSmall,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.padding(6.dp),
                )
              }
            }
          }
        }

        Text("2. Pilih Kutipan Pakpak", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          label = { Text("Cari kata Pakpak / arti...") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        filteredQuotes.forEach { quote ->
          val selected = chosenQuote.id == quote.id
          Surface(
            onClick = { chosenQuote = quote },
            shape = RoundedCornerShape(10.dp),
            color =
              if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
              else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border =
              BorderStroke(
                if (selected) 1.5.dp else 1.dp,
                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
              ),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Text(
                text = "“${quote.pakpakText}”",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = MainCategory.fromCode(quote.mainCategory).displayName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(chosenTemplate, chosenQuote) },
        modifier = Modifier.testTag("wizard_confirm_btn"),
      ) {
        Text("Sesuaikan di Editor")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Batal") }
    },
  )
}
