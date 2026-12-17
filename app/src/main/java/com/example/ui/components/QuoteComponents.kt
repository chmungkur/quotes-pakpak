package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.QuoteEntity
import com.example.util.findActivity
import com.example.data.model.MainCategory
import com.example.data.model.VerificationStatus
import com.example.ui.theme.QuotesPakpakThemeTokens

object QuoteActionHelper {
  fun buildShareableText(quote: QuoteEntity): String {
    val categoryLabel = MainCategory.fromCode(quote.mainCategory).displayName
    return buildString {
      append("“${quote.pakpakText}”\n")
      if (quote.indonesianTranslation.isNotBlank()) {
        append("\nArtinya: ${quote.indonesianTranslation}\n")
      }
      if (quote.meaningExplanation.isNotBlank()) {
        append("Makna: ${quote.meaningExplanation}\n")
      }
      append("\n— $categoryLabel • QUOTES PAKPAK")
    }
  }

  fun resolveCardAttributionLabel(@Suppress("UNUSED_PARAMETER") quote: QuoteEntity): String {
    return "Kita Pakpak"
  }

  fun copyQuoteToClipboard(context: Context, quote: QuoteEntity) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    val clip = ClipData.newPlainText("Quotes Pakpak", buildShareableText(quote))
    clipboard.setPrimaryClip(clip)
  }

  fun shareQuoteText(context: Context, quote: QuoteEntity) {
    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, quote.title)
        putExtra(Intent.EXTRA_TEXT, buildShareableText(quote))
      }
    val chooser = Intent.createChooser(intent, "Bagikan Ungkapan Pakpak").apply {
      if (context.findActivity() == null) {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    }
    runCatching { context.startActivity(chooser) }
  }
}

@Composable
fun VerificationBadge(statusCode: String, modifier: Modifier = Modifier) {
  val status = VerificationStatus.fromCode(statusCode)
  val semantic = QuotesPakpakThemeTokens.semanticColors
  val (bgColor, fgColor, icon) =
    when (status) {
      VerificationStatus.TERVERIFIKASI ->
        Triple(
          semantic.verified.copy(alpha = 0.15f),
          semantic.verified,
          Icons.Filled.Verified,
        )
      VerificationStatus.BELUM_TERVERIFIKASI ->
        Triple(
          semantic.pending.copy(alpha = 0.15f),
          semantic.pending,
          Icons.Outlined.HourglassTop,
        )
    }

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(8.dp),
    color = bgColor,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = status.label,
        tint = fgColor,
        modifier = Modifier.size(12.dp),
      )
      Spacer(Modifier.width(4.dp))
      Text(
        text = status.label,
        style = MaterialTheme.typography.labelSmall,
        color = fgColor,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun QuoteCard(
  quote: QuoteEntity,
  fontScale: Float,
  showTranslation: Boolean,
  onClick: () -> Unit,
  onToggleFavorite: () -> Unit,
  onCopy: () -> Unit,
  onShare: () -> Unit,
  onCreatePoster: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val mainCat = MainCategory.fromCode(quote.mainCategory)
  val isUmpama = mainCat == MainCategory.UMPAMA_PAKPAK
  val isPantun = mainCat == MainCategory.PANTUN_PAKPAK
  val reduceMotion = rememberReduceMotion()
  val cardInteractionSource = remember { MutableInteractionSource() }
  val cardElevation =
    rememberPakpakCardElevation(
      interactionSource = cardInteractionSource,
      reduceMotion = reduceMotion,
      restingElevation = 1.dp,
      pressedElevation = 4.dp,
    )

  Card(
    onClick = onClick,
    interactionSource = cardInteractionSource,
    modifier =
      modifier
        .fillMaxWidth()
        .pakpakPressFeedback(
          interactionSource = cardInteractionSource,
          reduceMotion = reduceMotion,
          pressedScale = 0.985f,
        )
        .testTag("quote_card_${quote.id}"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border =
      BorderStroke(
        width = 1.dp,
        color =
          when {
            isUmpama -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
            isPantun -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
            else -> MaterialTheme.colorScheme.outlineVariant
          },
      ),
    elevation = CardDefaults.cardElevation(defaultElevation = cardElevation),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      PakpakOlesBorder(modifier = Modifier.fillMaxWidth().height(5.dp))

      Column(modifier = Modifier.padding(horizontal = 15.dp, vertical = 12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            modifier = Modifier.weight(1f, fill = false),
            shape = RoundedCornerShape(8.dp),
            color =
              when {
                isUmpama -> MaterialTheme.colorScheme.secondaryContainer
                isPantun -> MaterialTheme.colorScheme.tertiaryContainer
                else -> MaterialTheme.colorScheme.primaryContainer
              },
          ) {
            Text(
              text = mainCat.displayName,
              style = MaterialTheme.typography.labelSmall,
              color =
                when {
                  isUmpama -> MaterialTheme.colorScheme.onSecondaryContainer
                  isPantun -> MaterialTheme.colorScheme.onTertiaryContainer
                  else -> MaterialTheme.colorScheme.onPrimaryContainer
                },
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
          Spacer(Modifier.width(8.dp))
          VerificationBadge(statusCode = quote.verificationStatus)
        }

        Spacer(Modifier.height(8.dp))

        Text(
          text = quote.title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )

        Spacer(Modifier.height(4.dp))

        Text(
          text = "“${quote.pakpakText}”",
          style =
            MaterialTheme.typography.headlineSmall.copy(
              fontSize = (17f * fontScale).sp,
              lineHeight = (23.5f * fontScale).sp,
            ),
          color = MaterialTheme.colorScheme.onSurface,
        )

        if (showTranslation && quote.indonesianTranslation.isNotBlank()) {
          Spacer(Modifier.height(6.dp))
          Text(
            text = quote.indonesianTranslation,
            style =
              MaterialTheme.typography.bodyMedium.copy(
                fontSize = (13f * fontScale).sp,
                lineHeight = (18.5f * fontScale).sp,
              ),
            fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Spacer(Modifier.height(6.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = QuoteActionHelper.resolveCardAttributionLabel(quote),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).testTag("card_attribution_${quote.id}"),
          )

          Row(verticalAlignment = Alignment.CenterVertically) {
            AnimatedFavoriteIconButton(
              isFavorite = quote.isFavorite,
              onClick = onToggleFavorite,
              reduceMotion = reduceMotion,
              modifier = Modifier.testTag("favorite_btn_${quote.id}"),
            )
            AnimatedCopyIconButton(
              onClick = onCopy,
              reduceMotion = reduceMotion,
              modifier = Modifier.testTag("copy_btn_${quote.id}"),
            )
            AnimatedShareIconButton(
              onClick = onShare,
              reduceMotion = reduceMotion,
              modifier = Modifier.testTag("share_btn_${quote.id}"),
            )
            AnimatedActionIconButton(
              onClick = onCreatePoster,
              reduceMotion = reduceMotion,
              modifier = Modifier.testTag("poster_btn_${quote.id}"),
            ) {
              Icon(
                imageVector = Icons.Filled.Image,
                contentDescription = "Buat poster quotes",
                tint = MaterialTheme.colorScheme.secondary,
              )
            }
          }
        }
      }
    }
  }
}
