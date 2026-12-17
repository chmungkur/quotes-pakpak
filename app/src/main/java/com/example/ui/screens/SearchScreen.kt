package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.ui.components.AnimatedActionIconButton
import com.example.ui.components.PakpakAnimatedEntrance
import com.example.ui.components.PakpakMotionSpec
import com.example.ui.components.PakpakOlesBorder
import com.example.ui.components.QuoteActionHelper
import com.example.ui.components.QuoteCard
import com.example.ui.components.pakpakPressFeedback
import com.example.ui.components.rememberReduceMotion

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
  query: String,
  selectedMainFilter: MainCategory?,
  results: List<QuoteEntity>,
  onQueryChange: (String) -> Unit,
  onFilterChange: (MainCategory?) -> Unit,
  onBack: () -> Unit,
  onOpenQuoteDetail: (String) -> Unit,
  onOpenPoster: (String) -> Unit,
  onToggleFavorite: (QuoteEntity) -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val reduceMotion = rememberReduceMotion()

  Scaffold(
    topBar = {
      Column {
        TopAppBar(
          title = {
            Text(
              text = "Pencarian Koleksi Pakpak",
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          navigationIcon = {
            AnimatedActionIconButton(
              onClick = onBack,
              reduceMotion = reduceMotion,
              modifier = Modifier.testTag("search_back_btn"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
            }
          },
        )
        PakpakOlesBorder(modifier = Modifier.fillMaxWidth().height(6.dp))
      }
    }
  ) { innerPadding ->
    Column(
      modifier = Modifier.fillMaxSize().padding(innerPadding).imePadding().padding(horizontal = 16.dp)
    ) {
      Spacer(Modifier.height(12.dp))
      OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth().testTag("search_input_field"),
        placeholder = { Text("Ketik kata Pakpak, arti Indonesia, judul, atau kategori...") },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
          AnimatedVisibility(
            visible = query.isNotEmpty(),
            enter = if (reduceMotion) fadeIn(snap()) else (fadeIn(tween(140)) + scaleIn(initialScale = 0.8f)),
            exit = if (reduceMotion) fadeOut(snap()) else (fadeOut(tween(110)) + scaleOut(targetScale = 0.8f)),
          ) {
            AnimatedActionIconButton(onClick = { onQueryChange("") }, reduceMotion = reduceMotion) {
              Icon(Icons.Filled.Clear, contentDescription = "Hapus pencarian")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
      )

      Spacer(Modifier.height(10.dp))
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        val allInteraction = remember { MutableInteractionSource() }
        FilterChip(
          selected = selectedMainFilter == null,
          onClick = { onFilterChange(null) },
          interactionSource = allInteraction,
          label = { Text("Semua", maxLines = 1, softWrap = false) },
          modifier =
            Modifier.pakpakPressFeedback(allInteraction, reduceMotion, 0.96f)
              .testTag("search_filter_all"),
        )
        val quotesInteraction = remember { MutableInteractionSource() }
        FilterChip(
          selected = selectedMainFilter == MainCategory.QUOTES_PAKPAK,
          onClick = { onFilterChange(MainCategory.QUOTES_PAKPAK) },
          interactionSource = quotesInteraction,
          label = { Text("Quotes Pakpak", maxLines = 1, softWrap = false) },
          modifier =
            Modifier.pakpakPressFeedback(quotesInteraction, reduceMotion, 0.96f)
              .testTag("search_filter_quotes"),
        )
        val umpamaInteraction = remember { MutableInteractionSource() }
        FilterChip(
          selected = selectedMainFilter == MainCategory.UMPAMA_PAKPAK,
          onClick = { onFilterChange(MainCategory.UMPAMA_PAKPAK) },
          interactionSource = umpamaInteraction,
          label = { Text("Umpama Pakpak", maxLines = 1, softWrap = false) },
          modifier =
            Modifier.pakpakPressFeedback(umpamaInteraction, reduceMotion, 0.96f)
              .testTag("search_filter_umpama"),
        )
        val pantunInteraction = remember { MutableInteractionSource() }
        FilterChip(
          selected = selectedMainFilter == MainCategory.PANTUN_PAKPAK,
          onClick = { onFilterChange(MainCategory.PANTUN_PAKPAK) },
          interactionSource = pantunInteraction,
          label = { Text("Pantun Pakpak", maxLines = 1, softWrap = false) },
          modifier =
            Modifier.pakpakPressFeedback(pantunInteraction, reduceMotion, 0.96f)
              .testTag("search_filter_pantun"),
        )
      }

      Spacer(Modifier.height(6.dp))
      Text(
        text = "Ditemukan ${results.size} ungkapan",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      AnimatedContent(
        targetState = selectedMainFilter to results.isEmpty(),
        transitionSpec = {
          if (reduceMotion) {
            fadeIn(snap()) togetherWith fadeOut(snap())
          } else {
            val dur = PakpakMotionSpec.CATEGORY_SWITCH_MS
            fadeIn(tween(dur, easing = FastOutSlowInEasing)) togetherWith
              fadeOut(tween((dur * 0.7f).toInt(), easing = FastOutSlowInEasing))
          }
        },
        modifier = Modifier.weight(1f),
        label = "search_results_anim",
      ) { (_, isEmpty) ->
        if (isEmpty) {
          PakpakAnimatedEntrance(reduceMotion = reduceMotion) {
            Column(
              modifier = Modifier.fillMaxSize().padding(24.dp),
              verticalArrangement = Arrangement.Center,
            ) {
              Text(
                text = "Tidak ada ungkapan yang cocok.",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(Modifier.height(6.dp))
              Text(
                text = "Coba kata kunci lain seperti njuah-njuah, tendi, kuta, atau panas.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        } else {
          LazyColumn(
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(results, key = { it.id }, contentType = { "quote_card" }) { item ->
              QuoteCard(
                quote = item,
                fontScale = 1.0f,
                showTranslation = true,
                onClick = { onOpenQuoteDetail(item.id) },
                onToggleFavorite = { onToggleFavorite(item) },
                onCopy = {
                  QuoteActionHelper.copyQuoteToClipboard(context, item)
                  onShowMessage("Teks disalin")
                },
                onShare = { QuoteActionHelper.shareQuoteText(context, item) },
                onCreatePoster = { onOpenPoster(item.id) },
                modifier = Modifier.animateItem(),
              )
            }
          }
        }
      }
    }
  }
}
