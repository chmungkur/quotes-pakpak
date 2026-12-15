package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.AdConfig
import com.example.ads.AdPlacementPlanner
import com.example.ads.PakpakNativeAdCard
import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.ui.components.PakpakAnimatedEntrance
import com.example.ui.components.PakpakMotionSpec
import com.example.ui.components.QuoteActionHelper
import com.example.ui.components.QuoteCard
import com.example.ui.components.pakpakPressFeedback
import com.example.ui.components.rememberReduceMotion
import kotlin.random.Random

@Composable
fun CategoriesScreen(
  selectedMain: MainCategory,
  onSelectMain: (MainCategory) -> Unit,
  quotesList: List<QuoteEntity>,
  umpamaList: List<QuoteEntity>,
  pantunList: List<QuoteEntity>,
  onOpenQuoteDetail: (String) -> Unit,
  onOpenPoster: (String) -> Unit,
  onOpenCreator: () -> Unit = {},
  onToggleFavorite: (QuoteEntity) -> Unit,
  onShowMessage: (String) -> Unit,
) {
  var categoryVisitEpoch by rememberSaveable { mutableIntStateOf(Random.nextInt(1, 10_000)) }
  val context = LocalContext.current
  val reduceMotion = rememberReduceMotion()

  LaunchedEffect(Unit) {
    AdConfig.ensureNativePoolWarmed(context)
  }

  Column(modifier = Modifier.fillMaxSize().testTag("categories_screen")) {
    Column(modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 6.dp)) {
      Text(
        text = "Kategori Koleksi",
        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp, lineHeight = 26.sp),
        color = MaterialTheme.colorScheme.onBackground,
      )
      Spacer(Modifier.height(3.dp))
      Text(
        text =
          "Pilih Quotes, Umpama, atau Pantun untuk menjelajahi seluruh koleksi asli bahasa Pakpak.",
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 17.5.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(Modifier.height(10.dp))

      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        MainCategory.entries.forEachIndexed { index, category ->
          val shortTabLabel =
            when (category) {
              MainCategory.QUOTES_PAKPAK -> "Quotes"
              MainCategory.UMPAMA_PAKPAK -> "Umpama"
              MainCategory.PANTUN_PAKPAK -> "Pantun"
            }
          val tabIcon =
            when (category) {
              MainCategory.QUOTES_PAKPAK -> Icons.Filled.FormatQuote
              MainCategory.UMPAMA_PAKPAK -> Icons.Filled.AccountBalance
              MainCategory.PANTUN_PAKPAK -> Icons.AutoMirrored.Filled.MenuBook
            }
          SegmentedButton(
            selected = selectedMain == category,
            onClick = {
              if (selectedMain != category) {
                onSelectMain(category)
                categoryVisitEpoch++
                AdConfig.nativeAdPool.advanceCursor()
              }
            },
            shape = SegmentedButtonDefaults.itemShape(index = index, count = MainCategory.entries.size),
            modifier = Modifier.testTag("tab_${category.code}"),
            icon = {
              Icon(
                imageVector = tabIcon,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
              )
            },
          ) {
            Text(
              text = shortTabLabel,
              style = MaterialTheme.typography.labelMedium,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }

    AnimatedContent(
      targetState = selectedMain,
      transitionSpec = {
        if (reduceMotion) {
          fadeIn(snap()) togetherWith fadeOut(snap())
        } else {
          val forward = targetState.ordinal >= initialState.ordinal
          val duration = PakpakMotionSpec.CATEGORY_SWITCH_MS
          (fadeIn(tween(duration, easing = FastOutSlowInEasing)) +
            slideInHorizontally(tween(duration, easing = FastOutSlowInEasing)) { width ->
              if (forward) width / 8 else -width / 8
            }) togetherWith
            (fadeOut(tween((duration * 0.75f).toInt(), easing = FastOutSlowInEasing)) +
              slideOutHorizontally(tween(duration, easing = FastOutSlowInEasing)) { width ->
                if (forward) -width / 10 else width / 10
              })
        }
      },
      modifier = Modifier.weight(1f),
      label = "category_tab_transition",
    ) { activeMain ->
      val activeItems =
        when (activeMain) {
          MainCategory.QUOTES_PAKPAK -> quotesList
          MainCategory.UMPAMA_PAKPAK -> umpamaList
          MainCategory.PANTUN_PAKPAK -> pantunList
        }
      val categoryAdSlots =
        remember(activeMain, activeItems.size, categoryVisitEpoch) {
          AdPlacementPlanner.computeNativeSlots(
            itemCount = activeItems.size,
            seed = activeMain.code.hashCode().toLong() * 31L + categoryVisitEpoch,
          )
        }

      if (activeItems.isEmpty()) {
        PakpakAnimatedEntrance(reduceMotion = reduceMotion) {
          Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = "Belum Ada Data ${activeMain.displayName}",
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(8.dp))
            Text(
              text =
                "Koleksi ${activeMain.displayName} tersedia luring di perangkat Anda. Anda juga dapat langsung membuat desain di Studio Karya.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            val emptyStudioInteraction = remember { MutableInteractionSource() }
            Button(
              onClick = onOpenCreator,
              interactionSource = emptyStudioInteraction,
              modifier =
                Modifier.pakpakPressFeedback(emptyStudioInteraction, reduceMotion, 0.96f)
                  .testTag("empty_cat_creator"),
            ) {
              Icon(Icons.Filled.Brush, null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text("Buka Studio Karya", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize().testTag("category_list_${activeMain.code}"),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item(key = "header_${activeMain.code}") {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = activeMain.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                  )
                  Spacer(Modifier.width(8.dp))
                  Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                  ) {
                    Text(
                      text = "${activeItems.size} tersedia",
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.SemiBold,
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                      maxLines = 1,
                      softWrap = false,
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                  }
                }
                Text(
                  text = activeMain.description,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }

          itemsIndexed(activeItems, key = { _, q -> q.id }) { index, quote ->
            Column(modifier = Modifier.fillMaxWidth().animateItem()) {
              QuoteCard(
                quote = quote,
                fontScale = 1.0f,
                showTranslation = true,
                onClick = { onOpenQuoteDetail(quote.id) },
                onToggleFavorite = { onToggleFavorite(quote) },
                onCopy = {
                  QuoteActionHelper.copyQuoteToClipboard(context, quote)
                  onShowMessage("Teks disalin ke papan klip")
                },
                onShare = { QuoteActionHelper.shareQuoteText(context, quote) },
                onCreatePoster = { onOpenPoster(quote.id) },
              )
              val slotOrdinal = categoryAdSlots[index]
              if (slotOrdinal != null) {
                Spacer(Modifier.height(12.dp))
                PakpakNativeAdCard(
                  slotKey = "cat_${activeMain.code}",
                  slotOrdinal = slotOrdinal,
                  visitEpoch = categoryVisitEpoch,
                )
              }
            }
          }

          item(key = "footer_studio_${activeMain.code}") {
            Surface(
              modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Text(
                  text = "Pelestarian Sastra Lisan Pakpak",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                  text =
                    "Jadikan ungkapan ${activeMain.displayName} ini sebagai poster visual artistik atau desain bebas tanpa internet di Studio Karya.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                val catStudioInteraction = remember { MutableInteractionSource() }
                Button(
                  onClick = onOpenCreator,
                  interactionSource = catStudioInteraction,
                  modifier =
                    Modifier.pakpakPressFeedback(catStudioInteraction, reduceMotion, 0.96f)
                      .testTag("cat_studio_btn"),
                ) {
                  Icon(Icons.Filled.Brush, null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("Berkreasi di Studio Karya", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
              }
            }
          }
        }
      }
    }
  }
}
