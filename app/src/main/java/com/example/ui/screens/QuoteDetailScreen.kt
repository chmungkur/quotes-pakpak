package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.dao.FolderWithCount
import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.ui.components.AnimatedActionIconButton
import com.example.ui.components.AnimatedFavoriteIconButton
import com.example.ui.components.AnimatedShareButtonContent
import com.example.ui.components.PakpakAnimatedEntrance
import com.example.ui.components.PakpakDialogContent
import com.example.ui.components.PakpakMotionSpec
import com.example.ui.components.PakpakOlesBorder
import com.example.ui.components.PakpakSapoCrest
import com.example.ui.components.QuoteActionHelper
import com.example.ui.components.QuoteCard
import com.example.ui.components.VerificationBadge
import com.example.ui.components.pakpakPressFeedback
import com.example.ui.components.rememberReduceMotion
import com.example.ui.components.rememberTimedFeedback
import com.example.ui.theme.QuotesPakpakThemeTokens
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuoteDetailScreen(
  quote: QuoteEntity?,
  similarQuotes: List<QuoteEntity>,
  folders: List<FolderWithCount>,
  assignedFolderIds: List<Long>,
  isInitialLoading: Boolean = false,
  onBack: () -> Unit,
  onToggleFavorite: (QuoteEntity) -> Unit,
  onOpenPoster: (String) -> Unit,
  onOpenQuoteDetail: (String) -> Unit,
  onCreateFolder: (String) -> Unit,
  onSetFolderMembership: (Long, String, Boolean) -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val reduceMotion = rememberReduceMotion()
  var showFolderDialog by remember { mutableStateOf(false) }

  Scaffold(
    topBar = {
      Column {
        TopAppBar(
          title = {
            Text(
              text = "Detail Ungkapan Pakpak",
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          navigationIcon = {
            AnimatedActionIconButton(
              onClick = onBack,
              reduceMotion = reduceMotion,
              modifier = Modifier.testTag("detail_back_btn"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
            }
          },
          actions = {
            if (quote != null) {
              AnimatedActionIconButton(
                onClick = { showFolderDialog = true },
                reduceMotion = reduceMotion,
                modifier = Modifier.testTag("detail_folder_btn"),
              ) {
                Icon(
                  imageVector = Icons.Filled.CreateNewFolder,
                  contentDescription = "Simpan ke Folder",
                )
              }
              AnimatedFavoriteIconButton(
                isFavorite = quote.isFavorite,
                onClick = { onToggleFavorite(quote) },
                reduceMotion = reduceMotion,
                modifier = Modifier.testTag("detail_favorite_btn"),
              )
            }
          },
        )
        PakpakOlesBorder(modifier = Modifier.fillMaxWidth().height(6.dp))
      }
    }
  ) { innerPadding ->
    if (quote == null) {
      Column(
        modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        if (isInitialLoading) {
          CircularProgressIndicator(modifier = Modifier.size(32.dp))
          Spacer(Modifier.height(12.dp))
          Text("Memuat ungkapan Pakpak...", style = MaterialTheme.typography.bodyMedium)
        } else {
          Text("Data ungkapan tidak ditemukan.", style = MaterialTheme.typography.titleMedium)
        }
      }
    } else {
      val mainCat = MainCategory.fromCode(quote.mainCategory)

      Column(
        modifier =
          Modifier.fillMaxSize()
            .padding(innerPadding)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("quote_detail_content"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        PakpakAnimatedEntrance(reduceMotion = reduceMotion) {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
          ) {
            Column(modifier = Modifier.fillMaxWidth()) {
              PakpakOlesBorder(modifier = Modifier.fillMaxWidth().height(6.dp))
              Column(modifier = Modifier.padding(16.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                  ) {
                    Text(
                      text = mainCat.displayName,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                  PakpakSapoCrest(modifier = Modifier.size(26.dp))
                }

                Spacer(Modifier.height(8.dp))
                VerificationBadge(statusCode = quote.verificationStatus)
                Spacer(Modifier.height(12.dp))

                Text(
                  text = quote.title,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))

                Text(
                  text = "“${quote.pakpakText}”",
                  style =
                    MaterialTheme.typography.displaySmall.copy(
                      fontSize = 20.sp,
                      lineHeight = 28.sp,
                    ),
                  color = MaterialTheme.colorScheme.onSurface,
                )

                if (quote.indonesianTranslation.isNotBlank() || quote.meaningExplanation.isNotBlank()) {
                  Spacer(Modifier.height(12.dp))
                  HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                if (quote.indonesianTranslation.isNotBlank()) {
                  Spacer(Modifier.height(12.dp))
                  Text(
                    text = "Terjemahan Bahasa Indonesia",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Spacer(Modifier.height(4.dp))
                  Text(
                    text = quote.indonesianTranslation,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 22.sp),
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }

                if (quote.meaningExplanation.isNotBlank()) {
                  Spacer(Modifier.height(12.dp))
                  Text(
                    text = "Penjelasan Makna & Filosofi",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                  )
                  Spacer(Modifier.height(4.dp))
                  Text(
                    text = quote.meaningExplanation,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp, lineHeight = 20.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }

        // Actions Row
        var detailCopyCount by remember(quote.id) { mutableIntStateOf(0) }
        var detailCopied by remember(quote.id) { mutableStateOf(false) }
        LaunchedEffect(detailCopyCount) {
          if (detailCopyCount > 0) {
            detailCopied = true
            delay(PakpakMotionSpec.COPY_FEEDBACK_HOLD_MS)
            detailCopied = false
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          val copyInteraction = remember { MutableInteractionSource() }
          FilledTonalButton(
            onClick = {
              detailCopyCount++
              QuoteActionHelper.copyQuoteToClipboard(context, quote)
              onShowMessage("Teks quotes berhasil disalin")
            },
            interactionSource = copyInteraction,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            modifier =
              Modifier.weight(1f)
                .heightIn(min = 48.dp)
                .pakpakPressFeedback(copyInteraction, reduceMotion, 0.96f)
                .testTag("detail_copy_btn"),
          ) {
            AnimatedContent(
              targetState = detailCopied,
              transitionSpec = {
                if (reduceMotion) fadeIn(snap()) togetherWith fadeOut(snap())
                else
                  (fadeIn(tween(150)) + scaleIn(initialScale = 0.85f)) togetherWith
                    (fadeOut(tween(110)) + scaleOut(targetScale = 0.85f))
              },
              label = "detail_copy_anim",
            ) { copied ->
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                  contentDescription = null,
                  tint = if (copied) QuotesPakpakThemeTokens.semanticColors.verified else MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = if (copied) "Tersalin" else "Salin Teks",
                  maxLines = 1,
                  softWrap = false,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
          val (detailShared, triggerDetailShare) =
            rememberTimedFeedback(
              key = quote.id,
              holdDurationMs = PakpakMotionSpec.SHARE_FEEDBACK_HOLD_MS,
              reduceMotion = reduceMotion,
            )
          val shareInteraction = remember { MutableInteractionSource() }
          FilledTonalButton(
            onClick = {
              triggerDetailShare()
              QuoteActionHelper.shareQuoteText(context, quote)
            },
            interactionSource = shareInteraction,
            modifier =
              Modifier.weight(1f)
                .height(48.dp)
                .pakpakPressFeedback(shareInteraction, reduceMotion, 0.96f)
                .testTag("detail_share_btn"),
          ) {
            AnimatedShareButtonContent(
              sharedRecently = detailShared,
              iconSize = 18.dp,
              reduceMotion = reduceMotion,
            )
          }
        }

        val posterInteraction = remember { MutableInteractionSource() }
        Button(
          onClick = { onOpenPoster(quote.id) },
          interactionSource = posterInteraction,
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          modifier =
            Modifier.fillMaxWidth()
              .heightIn(min = 50.dp)
              .pakpakPressFeedback(posterInteraction, reduceMotion, 0.97f)
              .testTag("detail_poster_btn"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Icon(Icons.Filled.Image, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text(
            text = "Buat Poster & Edit Lanjut",
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
          )
        }

        // Rekomendasi Konten Serupa
        if (similarQuotes.isNotEmpty()) {
          Text(
            text = "Rekomendasi Konten Serupa",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          similarQuotes.forEach { similar ->
            QuoteCard(
              quote = similar,
              fontScale = 1.0f,
              showTranslation = true,
              onClick = { onOpenQuoteDetail(similar.id) },
              onToggleFavorite = { onToggleFavorite(similar) },
              onCopy = {
                QuoteActionHelper.copyQuoteToClipboard(context, similar)
                onShowMessage("Teks disalin")
              },
              onShare = { QuoteActionHelper.shareQuoteText(context, similar) },
              onCreatePoster = { onOpenPoster(similar.id) },
            )
          }
        }
      }
    }
  }

  // Assign Quote to Favorite Folders Dialog
  if (showFolderDialog && quote != null) {
    var newFolderName by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showFolderDialog = false },
      title = { Text("Simpan ke Folder Koleksi") },
      text = {
        PakpakDialogContent(reduceMotion = reduceMotion) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(max = 360.dp)
                .verticalScroll(rememberScrollState())
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            if (folders.isEmpty()) {
              Text(
                text = "Belum ada folder. Buat folder baru di bawah ini.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            } else {
              folders.forEach { folder ->
                val checked = folder.id in assignedFolderIds
                Row(
                  modifier =
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable {
                      onSetFolderMembership(folder.id, quote.id, !checked)
                    },
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Checkbox(
                    checked = checked,
                    onCheckedChange = { onSetFolderMembership(folder.id, quote.id, it) },
                  )
                  Spacer(Modifier.width(6.dp))
                  Text("${folder.name} (${folder.itemCount})", style = MaterialTheme.typography.bodyLarge)
                }
              }
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedTextField(
                value = newFolderName,
                onValueChange = { newFolderName = it },
                label = { Text("Nama folder baru") },
                singleLine = true,
                modifier = Modifier.weight(1f),
              )
              TextButton(
                onClick = {
                  if (newFolderName.trim().length >= 2) {
                    onCreateFolder(newFolderName.trim())
                    newFolderName = ""
                  }
                }
              ) {
                Text("Buat")
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showFolderDialog = false }) { Text("Selesai") }
      },
    )
  }
}
