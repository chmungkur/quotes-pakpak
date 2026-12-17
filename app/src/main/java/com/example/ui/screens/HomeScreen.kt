package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.util.BitmapMemoryCache
import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.data.model.MoodType
import com.example.ui.components.AnimatedShareButtonContent
import com.example.ui.components.PakpakAnimatedEntrance
import com.example.ui.components.PakpakMotionSpec
import com.example.ui.components.PakpakOlesBorder
import com.example.ui.components.PakpakSapoCrest
import com.example.ui.components.PakpakSkeletonCard
import com.example.ui.components.QuoteActionHelper
import com.example.ui.components.QuoteCard
import com.example.ui.components.pakpakPressFeedback
import com.example.ui.components.rememberPakpakCardElevation
import com.example.ui.components.rememberReduceMotion
import com.example.ui.components.rememberTimedFeedback
import com.example.ui.theme.PakpakGoldBright
import com.example.ui.theme.PakpakIvory
import com.example.ui.theme.PakpakObsidian
import com.example.ui.theme.QuotesPakpakThemeTokens
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
  dailyQuote: QuoteEntity?,
  allQuotes: List<QuoteEntity>,
  quotesCount: Int,
  umpamaCount: Int,
  pantunCount: Int = 0,
  onOpenSearch: () -> Unit,
  onOpenQuoteDetail: (String) -> Unit,
  onOpenCategory: (MainCategory) -> Unit,
  onOpenMood: (MoodType) -> Unit,
  onOpenPoster: (String) -> Unit,
  onOpenCustomCreator: () -> Unit = {},
  onOpenSettings: () -> Unit = {},
  onToggleFavorite: (QuoteEntity) -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val reduceMotion = rememberReduceMotion()
  val featuredUmpama =
    remember(allQuotes) {
      allQuotes.filter { it.mainCategory == MainCategory.UMPAMA_PAKPAK.code }.take(3)
    }
  val featuredPantun =
    remember(allQuotes) {
      allQuotes.filter { it.mainCategory == MainCategory.PANTUN_PAKPAK.code }.take(3)
    }
  val featuredQuotes =
    remember(allQuotes) {
      allQuotes.filter { it.mainCategory == MainCategory.QUOTES_PAKPAK.code }.take(3)
    }

  LazyColumn(
    modifier = Modifier.fillMaxSize().testTag("home_screen_list"),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // 1. Branded Pakpak Cultural Hero Header with QUOTES PAKPAK Logo
    item {
      PakpakAnimatedEntrance(reduceMotion = reduceMotion) {
        val heroBitmap =
          remember(context) {
            BitmapMemoryCache.getOrDecodeSampledResource(
              context = context,
              resId = R.drawable.img_pakpak_hero,
              reqWidthPx = 640,
              reqHeightPx = 360,
              preferredConfig = Bitmap.Config.RGB_565,
            )?.asImageBitmap()
          }
        val emblemBitmap =
          remember(context) {
            BitmapMemoryCache.getOrDecodeSampledResource(
              context = context,
              resId = R.drawable.ic_pakpak_emblem,
              reqWidthPx = 192,
              reqHeightPx = 192,
            )?.asImageBitmap()
          }
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          border = BorderStroke(1.dp, PakpakGoldBright.copy(alpha = 0.6f)),
        ) {
        Box(
          modifier =
            Modifier.fillMaxWidth().height(IntrinsicSize.Min).defaultMinSize(minHeight = 166.dp)
        ) {
          if (heroBitmap != null) {
            Image(
              bitmap = heroBitmap,
              contentDescription = "Latar Budaya Tanah Pakpak",
              contentScale = ContentScale.Crop,
              modifier = Modifier.matchParentSize(),
            )
          }
          Box(
            modifier =
              Modifier.matchParentSize()
                .background(
                  Brush.verticalGradient(
                    colors =
                      listOf(
                        PakpakObsidian.copy(alpha = 0.55f),
                        PakpakObsidian.copy(alpha = 0.88f),
                      )
                  )
                )
          )
          Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              if (emblemBitmap != null) {
                Image(
                  bitmap = emblemBitmap,
                  contentDescription = "Logo QUOTES PAKPAK",
                  modifier = Modifier.size(48.dp).clip(CircleShape),
                  contentScale = ContentScale.Crop,
                )
              }
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "QUOTES PAKPAK",
                  style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp, lineHeight = 25.sp),
                  color = PakpakGoldBright,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "Njuah-njuah • Warisan Bahasa Pakpak",
                  style = MaterialTheme.typography.labelSmall,
                  color = PakpakIvory.copy(alpha = 0.9f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              IconButton(
                onClick = onOpenSettings,
                colors =
                  IconButtonDefaults.iconButtonColors(
                    containerColor = Color.White.copy(alpha = 0.14f),
                    contentColor = PakpakIvory,
                  ),
                modifier = Modifier.size(48.dp).testTag("home_settings_btn"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Settings,
                  contentDescription = "Pengaturan Aplikasi",
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Surface(
                onClick = { onOpenCategory(MainCategory.QUOTES_PAKPAK) },
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.12f),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("hero_cat_quotes"),
              ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                  Text(
                    text = "$quotesCount Quotes",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = PakpakIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = "Ungkapan & Kiasan",
                    style = MaterialTheme.typography.labelSmall,
                    color = PakpakGoldBright,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
              Surface(
                onClick = { onOpenCategory(MainCategory.UMPAMA_PAKPAK) },
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.12f),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("hero_cat_umpama"),
              ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                  Text(
                    text = "$umpamaCount Umpama",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = PakpakIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = "Kearifan Tradisi",
                    style = MaterialTheme.typography.labelSmall,
                    color = PakpakGoldBright,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
              Surface(
                onClick = { onOpenCategory(MainCategory.PANTUN_PAKPAK) },
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.12f),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("hero_cat_pantun"),
              ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                  Text(
                    text = "$pantunCount Pantun",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = PakpakIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = "Rima Adat & Rantau",
                    style = MaterialTheme.typography.labelSmall,
                    color = PakpakGoldBright,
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
    }

    // 2. Quick Search Trigger Bar
    item {
      val searchInteraction = remember { MutableInteractionSource() }
      Surface(
        onClick = onOpenSearch,
        interactionSource = searchInteraction,
        modifier =
          Modifier.fillMaxWidth()
            .pakpakPressFeedback(
              interactionSource = searchInteraction,
              reduceMotion = reduceMotion,
              pressedScale = 0.985f,
            )
            .testTag("home_search_bar"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = "Cari quotes",
            tint = MaterialTheme.colorScheme.primary,
          )
          Spacer(Modifier.width(12.dp))
          Text(
            text = "Cari teks Pakpak, terjemahan, atau umpama...",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    // 3. Quotes Harian (Daily Quote) Spotlight
    if (dailyQuote != null) {
      item {
        val dailyInteraction = remember { MutableInteractionSource() }
        val dailyElevation =
          rememberPakpakCardElevation(
            interactionSource = dailyInteraction,
            reduceMotion = reduceMotion,
            restingElevation = 2.dp,
            pressedElevation = 5.dp,
          )
        var dailyCopyCount by remember { mutableIntStateOf(0) }
        var dailyCopiedFeedback by remember { mutableStateOf(false) }
        LaunchedEffect(dailyCopyCount) {
          if (dailyCopyCount > 0) {
            dailyCopiedFeedback = true
            delay(PakpakMotionSpec.COPY_FEEDBACK_HOLD_MS)
            dailyCopiedFeedback = false
          }
        }

        PakpakAnimatedEntrance(delayMillis = 70, reduceMotion = reduceMotion) {
          AnimatedContent(
            targetState = dailyQuote,
            transitionSpec = {
              if (reduceMotion) fadeIn(snap()) togetherWith fadeOut(snap())
              else
                fadeIn(tween(PakpakMotionSpec.CONTENT_ENTER_MS, easing = FastOutSlowInEasing)) togetherWith
                  fadeOut(tween(150, easing = FastOutSlowInEasing))
            },
            label = "daily_quote_swap",
          ) { currentDaily ->
            val (dailySharedFeedback, triggerDailyShare) =
              rememberTimedFeedback(
                key = currentDaily.id,
                holdDurationMs = PakpakMotionSpec.SHARE_FEEDBACK_HOLD_MS,
                reduceMotion = reduceMotion,
              )
            val isDarkSurface = MaterialTheme.colorScheme.background.luminance() < 0.5f
            val accentGold = QuotesPakpakThemeTokens.semanticColors.accentGold
            val primaryColor = MaterialTheme.colorScheme.primary
            val cardGradientColors =
              if (isDarkSurface) {
                listOf(
                  MaterialTheme.colorScheme.surfaceContainerHigh,
                  MaterialTheme.colorScheme.surface,
                  MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f),
                )
              } else {
                listOf(
                  MaterialTheme.colorScheme.surface,
                  MaterialTheme.colorScheme.surfaceContainerLow,
                  MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                )
              }
            val cardBorderBrush =
              Brush.linearGradient(
                colors =
                  listOf(
                    accentGold.copy(alpha = if (isDarkSurface) 0.72f else 0.65f),
                    primaryColor.copy(alpha = if (isDarkSurface) 0.65f else 0.50f),
                    accentGold.copy(alpha = if (isDarkSurface) 0.35f else 0.38f),
                  )
              )
            val secondaryBtnBg =
              if (isDarkSurface) MaterialTheme.colorScheme.surfaceContainerHigh
              else MaterialTheme.colorScheme.surface
            val categoryDisplayName = MainCategory.fromCode(currentDaily.mainCategory).displayName

            Card(
              onClick = { onOpenQuoteDetail(currentDaily.id) },
              interactionSource = dailyInteraction,
              modifier =
                Modifier.fillMaxWidth()
                  .pakpakPressFeedback(
                    interactionSource = dailyInteraction,
                    reduceMotion = reduceMotion,
                    pressedScale = 0.985f,
                  )
                  .testTag("daily_quote_card"),
              shape = RoundedCornerShape(20.dp),
              colors =
                CardDefaults.cardColors(
                  containerColor = MaterialTheme.colorScheme.surface,
                ),
              border = BorderStroke(1.2.dp, cardBorderBrush),
              elevation = CardDefaults.cardElevation(defaultElevation = dailyElevation),
            ) {
              Column(modifier = Modifier.fillMaxWidth()) {
                PakpakOlesBorder(modifier = Modifier.fillMaxWidth().height(7.dp))
                Box(
                  modifier =
                    Modifier.fillMaxWidth().background(Brush.linearGradient(colors = cardGradientColors))
                ) {
                  // Subtle atmospheric glow & woven Pakpak lozenge watermark
                  Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height
                    drawCircle(
                      brush =
                        Brush.radialGradient(
                          colors =
                            listOf(
                              accentGold.copy(alpha = if (isDarkSurface) 0.14f else 0.13f),
                              Color.Transparent,
                            ),
                          center = Offset(w * 0.90f, h * 0.14f),
                          radius = w * 0.55f,
                        ),
                      radius = w * 0.55f,
                      center = Offset(w * 0.90f, h * 0.14f),
                    )
                    drawCircle(
                      brush =
                        Brush.radialGradient(
                          colors =
                            listOf(
                              primaryColor.copy(alpha = if (isDarkSurface) 0.14f else 0.06f),
                              Color.Transparent,
                            ),
                          center = Offset(w * 0.10f, h * 0.88f),
                          radius = w * 0.48f,
                        ),
                      radius = w * 0.48f,
                      center = Offset(w * 0.10f, h * 0.88f),
                    )

                    val wmCx = w * 0.88f
                    val wmCy = h * 0.64f
                    val wmRx = 46.dp.toPx()
                    val wmRy = 46.dp.toPx()
                    val wmColor = accentGold.copy(alpha = if (isDarkSurface) 0.09f else 0.10f)
                    listOf(1f, 0.68f, 0.36f).forEach { scale ->
                      val rx = wmRx * scale
                      val ry = wmRy * scale
                      val diamond =
                        Path().apply {
                          moveTo(wmCx, wmCy - ry)
                          lineTo(wmCx + rx, wmCy)
                          lineTo(wmCx, wmCy + ry)
                          lineTo(wmCx - rx, wmCy)
                          close()
                        }
                      drawPath(diamond, color = wmColor, style = Stroke(width = 1.2.dp.toPx()))
                    }
                  }

                  Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.SpaceBetween,
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Surface(
                        shape = RoundedCornerShape(50),
                        color = primaryColor.copy(alpha = if (isDarkSurface) 0.24f else 0.10f),
                        border =
                          BorderStroke(
                            1.dp,
                            primaryColor.copy(alpha = if (isDarkSurface) 0.42f else 0.26f),
                          ),
                      ) {
                        Row(
                          modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                          verticalAlignment = Alignment.CenterVertically,
                        ) {
                          Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(14.dp),
                          )
                          Spacer(Modifier.width(5.dp))
                          Text(
                            text = "QUOTES HARIAN",
                            style =
                              MaterialTheme.typography.labelLarge.copy(
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                              ),
                            color = primaryColor,
                            maxLines = 1,
                            softWrap = false,
                          )
                        }
                      }

                      Spacer(Modifier.width(8.dp))

                      Row(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        Surface(
                          modifier = Modifier.weight(1f, fill = false),
                          shape = RoundedCornerShape(50),
                          color = accentGold.copy(alpha = if (isDarkSurface) 0.16f else 0.14f),
                          border = BorderStroke(0.8.dp, accentGold.copy(alpha = 0.38f)),
                        ) {
                          Text(
                            text = categoryDisplayName,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isDarkSurface) accentGold else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                          )
                        }
                        PakpakSapoCrest(
                          modifier = Modifier.size(26.dp),
                          crimsonColor = primaryColor,
                          goldColor = accentGold,
                          ivoryColor = MaterialTheme.colorScheme.surface,
                        )
                      }
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                      Box(
                        modifier =
                          Modifier.width(3.5.dp)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(50))
                            .background(Brush.verticalGradient(listOf(primaryColor, accentGold)))
                      )
                      Spacer(Modifier.width(12.dp))
                      Column(modifier = Modifier.weight(1f)) {
                        Text(
                          text = "“${currentDaily.pakpakText}”",
                          style =
                            MaterialTheme.typography.displaySmall.copy(
                              fontSize = 19.sp,
                              lineHeight = 27.sp,
                              fontWeight = FontWeight.SemiBold,
                            ),
                          color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (currentDaily.indonesianTranslation.isNotBlank()) {
                          Spacer(Modifier.height(9.dp))
                          Box(
                            modifier =
                              Modifier.width(32.dp)
                                .height(2.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                  Brush.horizontalGradient(
                                    listOf(accentGold, primaryColor.copy(alpha = 0.35f))
                                  )
                                )
                          )
                          Spacer(Modifier.height(7.dp))
                          Text(
                            text = currentDaily.indonesianTranslation,
                            style =
                              MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 13.5.sp,
                                lineHeight = 20.sp,
                              ),
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDarkSurface) 0.82f else 0.76f),
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                          )
                        }
                      }
                    }

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(
                      thickness = 0.8.dp,
                      color =
                        MaterialTheme.colorScheme.outlineVariant.copy(
                          alpha = if (isDarkSurface) 0.55f else 0.75f
                        ),
                    )
                    Spacer(Modifier.height(12.dp))

                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      val copyBtnInteraction = remember { MutableInteractionSource() }
                      FilledTonalButton(
                        onClick = {
                          dailyCopyCount++
                          QuoteActionHelper.copyQuoteToClipboard(context, currentDaily)
                          onShowMessage("Teks quotes harian disalin")
                        },
                        interactionSource = copyBtnInteraction,
                        shape = RoundedCornerShape(12.dp),
                        colors =
                          ButtonDefaults.filledTonalButtonColors(
                            containerColor = secondaryBtnBg,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                          ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                        modifier =
                          Modifier.weight(1f)
                            .heightIn(min = 48.dp)
                            .pakpakPressFeedback(copyBtnInteraction, reduceMotion, 0.96f)
                            .testTag("daily_copy_btn"),
                      ) {
                        AnimatedContent(
                          targetState = dailyCopiedFeedback,
                          transitionSpec = {
                            if (reduceMotion) fadeIn(snap()) togetherWith fadeOut(snap())
                            else
                              (fadeIn(tween(150)) + scaleIn(initialScale = 0.85f)) togetherWith
                                (fadeOut(tween(110)) + scaleOut(targetScale = 0.85f))
                          },
                          label = "daily_copy_anim",
                        ) { copied ->
                          Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                              imageVector = if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                              contentDescription = null,
                              tint =
                                if (copied) QuotesPakpakThemeTokens.semanticColors.verified
                                else MaterialTheme.colorScheme.onSurface,
                              modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                              text = if (copied) "Disalin" else "Salin",
                              maxLines = 1,
                              softWrap = false,
                              overflow = TextOverflow.Ellipsis,
                            )
                          }
                        }
                      }
                      val shareBtnInteraction = remember { MutableInteractionSource() }
                      FilledTonalButton(
                        onClick = {
                          triggerDailyShare()
                          QuoteActionHelper.shareQuoteText(context, currentDaily)
                        },
                        interactionSource = shareBtnInteraction,
                        shape = RoundedCornerShape(12.dp),
                        colors =
                          ButtonDefaults.filledTonalButtonColors(
                            containerColor = secondaryBtnBg,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                          ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                        modifier =
                          Modifier.weight(1f)
                            .heightIn(min = 48.dp)
                            .pakpakPressFeedback(shareBtnInteraction, reduceMotion, 0.96f)
                            .testTag("daily_share_btn"),
                      ) {
                        AnimatedShareButtonContent(
                          sharedRecently = dailySharedFeedback,
                          idleContentColor = MaterialTheme.colorScheme.onSurface,
                          iconSize = 16.dp,
                          reduceMotion = reduceMotion,
                        )
                      }
                      val posterBtnInteraction = remember { MutableInteractionSource() }
                      Button(
                        onClick = { onOpenPoster(currentDaily.id) },
                        interactionSource = posterBtnInteraction,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                        colors =
                          ButtonDefaults.buttonColors(
                            containerColor = primaryColor,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                          ),
                        modifier =
                          Modifier.weight(1f)
                            .heightIn(min = 48.dp)
                            .pakpakPressFeedback(posterBtnInteraction, reduceMotion, 0.96f)
                            .testTag("daily_poster_btn"),
                      ) {
                        Icon(Icons.Filled.Image, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Poster", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    } else if (allQuotes.isEmpty()) {
      item {
        PakpakSkeletonCard(reduceMotion = reduceMotion)
      }
    }

    // 3B. CIPTAKAN GAMBAR & KATA SENDIRI CTA Card
    item {
      val creatorInteraction = remember { MutableInteractionSource() }
      val creatorElevation =
        rememberPakpakCardElevation(
          interactionSource = creatorInteraction,
          reduceMotion = reduceMotion,
          restingElevation = 3.dp,
          pressedElevation = 6.dp,
        )
      PakpakAnimatedEntrance(delayMillis = 105, reduceMotion = reduceMotion) {
        Card(
          onClick = onOpenCustomCreator,
          interactionSource = creatorInteraction,
          modifier =
            Modifier.fillMaxWidth()
              .pakpakPressFeedback(
                interactionSource = creatorInteraction,
                reduceMotion = reduceMotion,
                pressedScale = 0.985f,
              )
              .testTag("home_create_own_card"),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1513)),
          border = BorderStroke(1.2.dp, PakpakGoldBright.copy(alpha = 0.72f)),
          elevation = CardDefaults.cardElevation(defaultElevation = creatorElevation),
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            PakpakOlesBorder(modifier = Modifier.fillMaxWidth().height(5.dp))
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
              val isCompactCreator = maxWidth < 360.dp
              val emblemBoxSize = if (isCompactCreator) 52.dp else 62.dp
              Row(
                modifier = Modifier.fillMaxWidth().padding(if (isCompactCreator) 13.dp else 15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isCompactCreator) 12.dp else 14.dp),
              ) {
                // Bespoke Graphic Design Illustration in QUOTES PAKPAK colors (Merah, Hitam, Putih, Emas)
                Box(
                  modifier =
                    Modifier.size(emblemBoxSize)
                      .clip(RoundedCornerShape(16.dp))
                      .background(
                        Brush.linearGradient(
                          listOf(Color(0xFF9E1B1E), Color(0xFF3E0A0C), Color(0xFF14110F))
                        )
                      ),
                  contentAlignment = Alignment.Center,
                ) {
                  Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                    val w = size.width
                    val h = size.height
                    // Back Tilted White/Ivory Artboard
                    withTransform({
                      rotate(-9f, pivot = Offset(w * 0.45f, h * 0.55f))
                    }) {
                      drawRoundRect(
                        color = Color(0xFFFAF6EE),
                        topLeft = Offset(w * 0.12f, h * 0.14f),
                        size = Size(w * 0.62f, h * 0.72f),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                      )
                      // Crimson & Gold mini graphic lines on card
                      drawLine(
                        color = Color(0xFF9E1B1E),
                        start = Offset(w * 0.22f, h * 0.42f),
                        end = Offset(w * 0.62f, h * 0.42f),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round,
                      )
                      drawLine(
                        color = Color(0xFF1C1714),
                        start = Offset(w * 0.22f, h * 0.56f),
                        end = Offset(w * 0.54f, h * 0.56f),
                        strokeWidth = 2.4.dp.toPx(),
                        cap = StrokeCap.Round,
                      )
                    }
                    // Front Gold Photo Frame Accent
                    drawRoundRect(
                      color = Color(0xFFE3BE4B),
                      topLeft = Offset(w * 0.40f, h * 0.26f),
                      size = Size(w * 0.46f, h * 0.46f),
                      cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                      style = Stroke(width = 2.2.dp.toPx()),
                    )
                    // Sapo mountain & sun emblem inside mini frame
                    val mountain =
                      Path().apply {
                        moveTo(w * 0.44f, h * 0.67f)
                        lineTo(w * 0.58f, h * 0.46f)
                        lineTo(w * 0.68f, h * 0.58f)
                        lineTo(w * 0.76f, h * 0.50f)
                        lineTo(w * 0.83f, h * 0.67f)
                        close()
                      }
                    drawPath(mountain, color = Color(0xFFE3BE4B))
                    drawCircle(
                      color = Color(0xFFFAF6EE),
                      radius = 3.5.dp.toPx(),
                      center = Offset(w * 0.74f, h * 0.37f),
                    )
                    // Creative gold sparkle star
                    drawCircle(
                      color = Color(0xFFE3BE4B),
                      radius = 4.dp.toPx(),
                      center = Offset(w * 0.20f, h * 0.20f),
                    )
                  }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text(
                    text = "CIPTAKAN GAMBAR & KATA SENDIRI",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = PakpakGoldBright,
                  )
                  Text(
                    text = "Buat karya kreatifmu sendiri dengan foto, kata-kata, dan ornamen pilihanmu.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PakpakIvory.copy(alpha = 0.90f),
                  )
                  Spacer(Modifier.height(4.dp))
                  Button(
                    onClick = onOpenCustomCreator,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    colors =
                      ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF9E1B1E),
                        contentColor = PakpakIvory,
                      ),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("home_create_own_btn"),
                  ) {
                    Icon(Icons.Filled.Brush, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                      text = "Mulai Berkreasi",
                      maxLines = 1,
                      softWrap = false,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.width(4.dp))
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
    }

    // 4. Quotes Berdasarkan Suasana Hati (Mood Quotes)
    item {
      Column {
        Text(
          text = "Quotes Sesuai Suasana Hati",
          style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp, fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(MoodType.entries, key = { it.code }, contentType = { "mood_chip" }) { mood ->
            val moodInteraction = remember { MutableInteractionSource() }
            Surface(
              onClick = { onOpenMood(mood) },
              interactionSource = moodInteraction,
              modifier =
                Modifier.heightIn(min = 48.dp)
                  .pakpakPressFeedback(moodInteraction, reduceMotion, 0.96f)
                  .testTag("home_mood_${mood.code}"),
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
            ) {
              Column(modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)) {
                Text(
                  text = mood.displayName,
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                  text = mood.subtitle,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }

    // 5. Direct Category Shortcuts (Quotes, Umpama, Pantun)
    item {
      Column {
        Text(
          text = "Jelajah Kategori",
          style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp, fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          val categoryEntries =
            listOf(
              Triple(MainCategory.QUOTES_PAKPAK, "Quotes", "$quotesCount data") to Icons.Filled.FormatQuote,
              Triple(MainCategory.UMPAMA_PAKPAK, "Umpama", "$umpamaCount data") to Icons.Filled.AccountBalance,
              Triple(MainCategory.PANTUN_PAKPAK, "Pantun", "$pantunCount data") to Icons.AutoMirrored.Filled.MenuBook,
            )
          categoryEntries.forEach { (meta, icon) ->
            val (category, title, countLabel) = meta
            val catInteraction = remember { MutableInteractionSource() }
            Surface(
              onClick = { onOpenCategory(category) },
              interactionSource = catInteraction,
              modifier =
                Modifier.weight(1f)
                  .pakpakPressFeedback(catInteraction, reduceMotion, 0.96f)
                  .testTag("quick_cat_${category.code}"),
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = icon,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text = title,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = countLabel,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  softWrap = false,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }

    // 6. Featured Umpama Pakpak
    if (featuredUmpama.isNotEmpty()) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Umpama Pakpak Pilihan",
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
          )
          Spacer(Modifier.width(8.dp))
          val lihatUmpamaInteraction = remember { MutableInteractionSource() }
          FilledTonalButton(
            onClick = { onOpenCategory(MainCategory.UMPAMA_PAKPAK) },
            interactionSource = lihatUmpamaInteraction,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.heightIn(min = 48.dp).pakpakPressFeedback(lihatUmpamaInteraction, reduceMotion, 0.96f),
          ) {
            Text("Lihat", style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false)
            Spacer(Modifier.width(4.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(16.dp))
          }
        }
      }
      items(featuredUmpama, key = { it.id }, contentType = { "quote_card" }) { item ->
        QuoteCard(
          quote = item,
          fontScale = 1.0f,
          showTranslation = true,
          onClick = { onOpenQuoteDetail(item.id) },
          onToggleFavorite = { onToggleFavorite(item) },
          onCopy = {
            QuoteActionHelper.copyQuoteToClipboard(context, item)
            onShowMessage("Umpama disalin")
          },
          onShare = { QuoteActionHelper.shareQuoteText(context, item) },
          onCreatePoster = { onOpenPoster(item.id) },
          modifier = Modifier.animateItem(),
        )
      }
    }

    // 6B. Featured Pantun Pakpak
    if (featuredPantun.isNotEmpty()) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Pantun Pakpak Pilihan",
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
          )
          Spacer(Modifier.width(8.dp))
          val lihatPantunInteraction = remember { MutableInteractionSource() }
          FilledTonalButton(
            onClick = { onOpenCategory(MainCategory.PANTUN_PAKPAK) },
            interactionSource = lihatPantunInteraction,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.heightIn(min = 48.dp).pakpakPressFeedback(lihatPantunInteraction, reduceMotion, 0.96f),
          ) {
            Text("Lihat", style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false)
            Spacer(Modifier.width(4.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(16.dp))
          }
        }
      }
      items(featuredPantun, key = { it.id }, contentType = { "quote_card" }) { item ->
        QuoteCard(
          quote = item,
          fontScale = 1.0f,
          showTranslation = true,
          onClick = { onOpenQuoteDetail(item.id) },
          onToggleFavorite = { onToggleFavorite(item) },
          onCopy = {
            QuoteActionHelper.copyQuoteToClipboard(context, item)
            onShowMessage("Pantun disalin")
          },
          onShare = { QuoteActionHelper.shareQuoteText(context, item) },
          onCreatePoster = { onOpenPoster(item.id) },
          modifier = Modifier.animateItem(),
        )
      }
    }

    // 7. Featured Quotes Pakpak
    if (featuredQuotes.isNotEmpty()) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Quotes Pakpak Terverifikasi",
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
          )
          Spacer(Modifier.width(8.dp))
          val lihatQuotesInteraction = remember { MutableInteractionSource() }
          FilledTonalButton(
            onClick = { onOpenCategory(MainCategory.QUOTES_PAKPAK) },
            interactionSource = lihatQuotesInteraction,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.heightIn(min = 48.dp).pakpakPressFeedback(lihatQuotesInteraction, reduceMotion, 0.96f),
          ) {
            Text("Lihat", style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false)
            Spacer(Modifier.width(4.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(16.dp))
          }
        }
      }
      items(featuredQuotes, key = { it.id }, contentType = { "quote_card" }) { item ->
        QuoteCard(
          quote = item,
          fontScale = 1.0f,
          showTranslation = true,
          onClick = { onOpenQuoteDetail(item.id) },
          onToggleFavorite = { onToggleFavorite(item) },
          onCopy = {
            QuoteActionHelper.copyQuoteToClipboard(context, item)
            onShowMessage("Quotes disalin")
          },
          onShare = { QuoteActionHelper.shareQuoteText(context, item) },
          onCreatePoster = { onOpenPoster(item.id) },
          modifier = Modifier.animateItem(),
        )
      }
    }
  }
}
