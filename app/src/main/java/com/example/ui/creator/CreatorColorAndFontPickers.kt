package com.example.ui.creator

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import com.example.creator.ColorPaletteGroup
import com.example.creator.CreatorFont
import com.example.creator.CreatorPalette
import com.example.creator.FontStyleGroup
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

object CreatorUiFontCache {
  private val families = ConcurrentHashMap<Int, FontFamily>()

  fun family(resId: Int): FontFamily {
    return families.getOrPut(resId) {
      runCatching { FontFamily(Font(resId)) }.getOrDefault(FontFamily.Default)
    }
  }
}

@Composable
fun GroupedFontPickerPanel(
  selectedFont: CreatorFont,
  onSelectFont: (CreatorFont) -> Unit,
) {
  var selectedGroup by remember { mutableStateOf<FontStyleGroup?>(null) }

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text("Jenis & Gaya Font (${CreatorFont.entries.size} Pilihan)", style = MaterialTheme.typography.labelLarge)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      item {
        FilterChip(
          selected = selectedGroup == null,
          onClick = { selectedGroup = null },
          label = { Text("Semua") },
        )
      }
      items(FontStyleGroup.entries) { group ->
        FilterChip(
          selected = selectedGroup == group,
          onClick = { selectedGroup = group },
          label = { Text(group.label) },
          modifier = Modifier.testTag("creator_font_group_${group.name.lowercase()}"),
        )
      }
    }

    val visibleFonts =
      remember(selectedGroup) {
        if (selectedGroup == null) CreatorFont.entries
        else CreatorFont.entries.filter { it.styleGroup == selectedGroup }
      }

    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(visibleFonts, key = { it.name }) { font ->
        val selected = selectedFont == font
        Surface(
          onClick = { onSelectFont(font) },
          shape = RoundedCornerShape(12.dp),
          color =
            if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          border =
            BorderStroke(
              width = if (selected) 2.dp else 1.dp,
              color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
            ),
          modifier = Modifier.width(120.dp).testTag("creator_font_${font.name.lowercase()}"),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = "Njuah",
              fontFamily = CreatorUiFontCache.family(font.fontResId),
              style = MaterialTheme.typography.titleMedium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = font.label,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = font.styleGroup.label,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategorizedColorPickerPanel(
  selectedArgb: Long?,
  onClear: (() -> Unit)? = null,
  onSelect: (Long) -> Unit,
) {
  var activeGroup by remember { mutableStateOf<ColorPaletteGroup?>(null) }
  var showCustomColorDialog by remember { mutableStateOf(false) }

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      item {
        FilterChip(
          selected = activeGroup == null,
          onClick = { activeGroup = null },
          label = { Text("Utama") },
        )
      }
      items(ColorPaletteGroup.entries) { group ->
        FilterChip(
          selected = activeGroup == group,
          onClick = { activeGroup = group },
          label = { Text(group.label) },
        )
      }
    }

    val swatches =
      remember(activeGroup) {
        if (activeGroup == null) CreatorPalette.pakpakColors
        else CreatorPalette.groupedColors[activeGroup].orEmpty()
      }

    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      if (onClear != null) {
        val isNone = selectedArgb == null
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.size(48.dp)
              .clip(CircleShape)
              .clickable(onClick = onClear)
              .testTag("swatch_clear"),
        ) {
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            border =
              BorderStroke(
                if (isNone) 2.5.dp else 1.dp,
                if (isNone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
              ),
            modifier = Modifier.size(38.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text("∅", style = MaterialTheme.typography.labelMedium)
            }
          }
        }
      }

      swatches.forEach { (name, argb) ->
        val selected = selectedArgb == argb
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.size(48.dp)
              .clip(CircleShape)
              .clickable { onSelect(argb) }
              .testTag("swatch_${name.lowercase().replace(" ", "_")}"),
        ) {
          Surface(
            shape = CircleShape,
            color = Color(argb),
            border =
              BorderStroke(
                if (selected) 3.dp else 1.dp,
                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
              ),
            modifier = Modifier.size(38.dp),
          ) {}
        }
      }

      // Custom Color Picker Trigger
      Surface(
        onClick = { showCustomColorDialog = true },
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.heightIn(min = 48.dp).testTag("swatch_custom_picker_btn"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Filled.ColorLens, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Bebas", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }

  if (showCustomColorDialog) {
    FreeColorPickerDialog(
      initialArgb = selectedArgb ?: 0xFFE3BE4B,
      onDismiss = { showCustomColorDialog = false },
      onConfirm = { picked ->
        onSelect(picked)
        showCustomColorDialog = false
      },
    )
  }
}

@Composable
fun FreeColorPickerDialog(
  initialArgb: Long,
  onDismiss: () -> Unit,
  onConfirm: (Long) -> Unit,
) {
  val initialHsv =
    remember(initialArgb) {
      FloatArray(3).also { AndroidColor.colorToHSV(initialArgb.toInt(), it) }
    }
  var hue by remember { mutableFloatStateOf(initialHsv[0]) }
  var saturation by remember { mutableFloatStateOf(initialHsv[1]) }
  var brightness by remember { mutableFloatStateOf(initialHsv[2]) }
  val currentColorInt = AndroidColor.HSVToColor(255, floatArrayOf(hue, saturation, brightness))
  val currentColorLong = currentColorInt.toLong() and 0xFFFFFFFFL
  val hexDisplay = remember(currentColorInt) { String.format(Locale.US, "#%06X", 0xFFFFFF and currentColorInt) }
  var hexInput by remember(hexDisplay) { mutableStateOf(hexDisplay) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Pemilih Warna Bebas") },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        val composeColor = Color(currentColorInt)
        val previewTextColor = if (composeColor.luminance() > 0.5f) Color.Black else Color.White
        Surface(
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth().height(56.dp),
          color = composeColor,
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(hexDisplay, color = previewTextColor, fontWeight = FontWeight.Bold)
          }
        }

        // Hue Rainbow Track Hint
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(10.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(
                Brush.horizontalGradient(
                  listOf(
                    Color.Red,
                    Color.Yellow,
                    Color.Green,
                    Color.Cyan,
                    Color.Blue,
                    Color.Magenta,
                    Color.Red,
                  )
                )
              )
        )
        Text("Spektrum Warna (Hue): ${hue.roundToInt()}°", style = MaterialTheme.typography.labelMedium)
        Slider(value = hue, onValueChange = { hue = it }, valueRange = 0f..360f)

        Text("Kepekatan (Saturasi): ${(saturation * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
        Slider(value = saturation, onValueChange = { saturation = it }, valueRange = 0f..1f)

        Text("Kecerahan: ${(brightness * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
        Slider(value = brightness, onValueChange = { brightness = it }, valueRange = 0f..1f)

        OutlinedTextField(
          value = hexInput,
          onValueChange = { typed ->
            hexInput = typed.take(7)
            val cleaned = typed.trim().removePrefix("#")
            if (cleaned.length == 6) {
              runCatching {
                val parsed = "#$cleaned".toColorInt()
                val hsv = FloatArray(3)
                AndroidColor.colorToHSV(parsed, hsv)
                hue = hsv[0]
                saturation = hsv[1]
                brightness = hsv[2]
              }
            }
          },
          label = { Text("Kode Hex (#RRGGBB)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("custom_color_hex_input"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(currentColorLong) },
        modifier = Modifier.testTag("custom_color_confirm_btn"),
      ) {
        Text("Pilih Warna")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Batal") }
    },
  )
}
