package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.example.data.model.MoodType
import com.example.ui.components.AnimatedActionIconButton
import com.example.ui.components.PakpakAnimatedEntrance
import com.example.ui.components.PakpakMotionSpec
import com.example.ui.components.PakpakOlesBorder
import com.example.ui.components.QuoteActionHelper
import com.example.ui.components.QuoteCard
import com.example.ui.components.pakpakPressFeedback
import com.example.ui.components.rememberReduceMotion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoodQuotesScreen(
  selectedMood: MoodType,
  quotes: List<QuoteEntity>,
  onSelectMood: (MoodType) -> Unit,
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
              text = "Mood Quotes Pakpak",
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          navigationIcon = {
            AnimatedActionIconButton(
              onClick = onBack,
              reduceMotion = reduceMotion,
              modifier = Modifier.testTag("mood_back_btn"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
            }
          },
        )
        PakpakOlesBorder(modifier = Modifier.fillMaxWidth().height(6.dp))
      }
    }
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding).testTag("mood_quotes_screen")) {
      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(MoodType.entries) { mood ->
          val chipInteraction = remember { MutableInteractionSource() }
          FilterChip(
            selected = mood == selectedMood,
            onClick = { onSelectMood(mood) },
            interactionSource = chipInteraction,
            label = { Text(mood.displayName, maxLines = 1, softWrap = false) },
            modifier =
              Modifier.pakpakPressFeedback(chipInteraction, reduceMotion, 0.96f)
                .testTag("mood_chip_${mood.code}"),
          )
        }
      }

      AnimatedContent(
        targetState = selectedMood,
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
        label = "mood_quotes_transition",
      ) { activeMood ->
        Column(modifier = Modifier.fillMaxSize()) {
          Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            shape = MaterialTheme.shapes.medium,
          ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
              Text(activeMood.displayName, style = MaterialTheme.typography.titleMedium)
              Spacer(Modifier.height(2.dp))
              Text(
                text = "${activeMood.subtitle} (${quotes.size} tersedia)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          if (quotes.isEmpty()) {
            PakpakAnimatedEntrance(reduceMotion = reduceMotion) {
              Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
              ) {
                Text(
                  text = "Belum ada quotes terverifikasi yang cocok dengan suasana hati ini.",
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          } else {
            LazyColumn(
              contentPadding = PaddingValues(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              items(quotes, key = { it.id }) { quote ->
                QuoteCard(
                  quote = quote,
                  fontScale = 1.0f,
                  showTranslation = true,
                  onClick = { onOpenQuoteDetail(quote.id) },
                  onToggleFavorite = { onToggleFavorite(quote) },
                  onCopy = {
                    QuoteActionHelper.copyQuoteToClipboard(context, quote)
                    onShowMessage("Teks disalin")
                  },
                  onShare = { QuoteActionHelper.shareQuoteText(context, quote) },
                  onCreatePoster = { onOpenPoster(quote.id) },
                  modifier = Modifier.animateItem(),
                )
              }
            }
          }
        }
      }
    }
  }
}
