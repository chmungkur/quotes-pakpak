package com.example.ui.creator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.creator.CanvasBackground
import com.example.creator.CreatorBlendMode
import com.example.creator.CreatorPhotoFilter
import com.example.creator.CreatorTexture
import com.example.creator.CropAspectPreset
import com.example.creator.DesignProject
import com.example.creator.DesignProjectOps
import com.example.creator.ImageLayer
import java.util.Locale
import kotlin.math.roundToInt

@Composable
internal fun InspectorSlider(
  label: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  valueText: String,
  onBegin: () -> Unit,
  onChange: (Float) -> Unit,
) {
  var isDragging by remember { mutableStateOf(false) }
  Column {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(label, style = MaterialTheme.typography.labelMedium)
      Text(valueText, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
    }
    Slider(
      value = value.coerceIn(range.start, range.endInclusive),
      onValueChange = { next ->
        if (!isDragging) {
          isDragging = true
          onBegin()
        }
        onChange(next)
      },
      onValueChangeFinished = { isDragging = false },
      valueRange = range,
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PhotoLayerInspectorSection(
  layer: ImageLayer,
  onBeginContinuousEdit: () -> Unit,
  onCommitProject: (Boolean, (DesignProject) -> DesignProject) -> Unit,
  onPickReplaceImage: () -> Unit,
  onApplyCropPreset: (CropAspectPreset) -> Unit,
  onRotate90: () -> Unit,
  onFlipH: () -> Unit,
  onFlipV: () -> Unit,
) {
  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    FilledTonalButton(
      onClick = onPickReplaceImage,
      contentPadding = PaddingValues(horizontal = 10.dp),
      modifier = Modifier.weight(1f).testTag("creator_replace_photo_btn"),
    ) {
      Icon(Icons.Filled.AddPhotoAlternate, null, modifier = Modifier.size(16.dp))
      Spacer(Modifier.width(4.dp))
      Text("Ganti Foto", maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    OutlinedButton(
      onClick = onRotate90,
      contentPadding = PaddingValues(horizontal = 10.dp),
      modifier = Modifier.weight(1f).testTag("creator_rotate90_btn"),
    ) {
      Icon(Icons.AutoMirrored.Filled.RotateRight, null, modifier = Modifier.size(16.dp))
      Spacer(Modifier.width(4.dp))
      Text("Putar 90°", maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
  }

  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    OutlinedButton(
      onClick = onFlipH,
      contentPadding = PaddingValues(horizontal = 8.dp),
      modifier = Modifier.weight(1f).testTag("creator_flip_h_btn"),
    ) {
      Icon(Icons.Filled.Flip, null, modifier = Modifier.size(15.dp))
      Spacer(Modifier.width(4.dp))
      Text(if (layer.flipHorizontal) "Balik H ✓" else "Balik H", maxLines = 1)
    }
    OutlinedButton(
      onClick = onFlipV,
      contentPadding = PaddingValues(horizontal = 8.dp),
      modifier = Modifier.weight(1f).testTag("creator_flip_v_btn"),
    ) {
      Icon(Icons.Filled.Flip, null, modifier = Modifier.size(15.dp))
      Spacer(Modifier.width(4.dp))
      Text(if (layer.flipVertical) "Balik V ✓" else "Balik V", maxLines = 1)
    }
    OutlinedButton(
      onClick = { onApplyCropPreset(CropAspectPreset.FREE) },
      contentPadding = PaddingValues(horizontal = 8.dp),
      modifier = Modifier.weight(1f).testTag("creator_reset_crop_btn"),
    ) {
      Icon(Icons.Filled.Crop, null, modifier = Modifier.size(15.dp))
      Spacer(Modifier.width(4.dp))
      Text("Reset Crop", maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
  }

  Text("Rasio Potong (Crop)", style = MaterialTheme.typography.labelLarge)
  LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
    items(CropAspectPreset.entries) { preset ->
      FilterChip(
        selected = layer.cropPreset == preset,
        onClick = { onApplyCropPreset(preset) },
        label = { Text(preset.label, maxLines = 1) },
        modifier = Modifier.testTag("creator_crop_preset_${preset.name.lowercase()}"),
      )
    }
  }

  InspectorSlider(
    label = "Lebar Foto",
    value = layer.widthFraction,
    range = 0.14f..0.98f,
    valueText = "${(layer.widthFraction * 100).roundToInt()}%",
    onBegin = onBeginContinuousEdit,
    onChange = { v ->
      onCommitProject(false) { proj ->
        DesignProjectOps.updateLayer(proj, layer.id) { l -> if (l is ImageLayer) l.copy(widthFraction = v) else l }
      }
    },
  )
  InspectorSlider(
    label = "Sudut Membulat",
    value = layer.cornerRadiusFraction,
    range = 0f..0.5f,
    valueText = "${(layer.cornerRadiusFraction * 200).roundToInt()}%",
    onBegin = onBeginContinuousEdit,
    onChange = { v ->
      onCommitProject(false) { proj ->
        DesignProjectOps.updateLayer(proj, layer.id) { l -> if (l is ImageLayer) l.copy(cornerRadiusFraction = v) else l }
      }
    },
  )

  Text("Pangkas Halus (4 Sisi)", style = MaterialTheme.typography.labelLarge)
  InspectorSlider(
    label = "Pangkas Kiri",
    value = layer.cropLeft,
    range = 0f..0.42f,
    valueText = "${(layer.cropLeft * 100).roundToInt()}%",
    onBegin = onBeginContinuousEdit,
    onChange = { v ->
      onCommitProject(false) { proj ->
        DesignProjectOps.updateLayer(proj, layer.id) { l ->
          if (l is ImageLayer) l.copy(cropPreset = CropAspectPreset.FREE, cropLeft = v.coerceAtMost(l.cropRight - 0.16f)) else l
        }
      }
    },
  )
  InspectorSlider(
    label = "Pangkas Kanan",
    value = 1f - layer.cropRight,
    range = 0f..0.42f,
    valueText = "${((1f - layer.cropRight) * 100).roundToInt()}%",
    onBegin = onBeginContinuousEdit,
    onChange = { v ->
      onCommitProject(false) { proj ->
        DesignProjectOps.updateLayer(proj, layer.id) { l ->
          if (l is ImageLayer) l.copy(cropPreset = CropAspectPreset.FREE, cropRight = (1f - v).coerceAtLeast(l.cropLeft + 0.16f)) else l
        }
      }
    },
  )
  InspectorSlider(
    label = "Pangkas Atas",
    value = layer.cropTop,
    range = 0f..0.42f,
    valueText = "${(layer.cropTop * 100).roundToInt()}%",
    onBegin = onBeginContinuousEdit,
    onChange = { v ->
      onCommitProject(false) { proj ->
        DesignProjectOps.updateLayer(proj, layer.id) { l ->
          if (l is ImageLayer) l.copy(cropPreset = CropAspectPreset.FREE, cropTop = v.coerceAtMost(l.cropBottom - 0.16f)) else l
        }
      }
    },
  )
  InspectorSlider(
    label = "Pangkas Bawah",
    value = 1f - layer.cropBottom,
    range = 0f..0.42f,
    valueText = "${((1f - layer.cropBottom) * 100).roundToInt()}%",
    onBegin = onBeginContinuousEdit,
    onChange = { v ->
      onCommitProject(false) { proj ->
        DesignProjectOps.updateLayer(proj, layer.id) { l ->
          if (l is ImageLayer) l.copy(cropPreset = CropAspectPreset.FREE, cropBottom = (1f - v).coerceAtLeast(l.cropTop + 0.16f)) else l
        }
      }
    },
  )

  HorizontalDivider()

  Text("Filter & Pencampuran (Blend)", style = MaterialTheme.typography.labelLarge)
  LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
    items(CreatorPhotoFilter.entries) { filter ->
      FilterChip(
        selected = layer.filter == filter,
        onClick = {
          onCommitProject(true) { proj ->
            DesignProjectOps.updateLayer(proj, layer.id) { l -> if (l is ImageLayer) l.copy(filter = filter) else l }
          }
        },
        label = { Text(filter.label) },
      )
    }
  }
  FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
    CreatorBlendMode.entries.forEach { blend ->
      FilterChip(
        selected = layer.blendMode == blend,
        onClick = {
          onCommitProject(true) { proj ->
            DesignProjectOps.updateLayer(proj, layer.id) { l -> if (l is ImageLayer) l.copy(blendMode = blend) else l }
          }
        },
        label = { Text(blend.label) },
        modifier = Modifier.testTag("creator_blend_${blend.name.lowercase()}"),
      )
    }
  }

  HorizontalDivider()

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text("Penyesuaian Warna Pro", style = MaterialTheme.typography.labelLarge)
    TextButton(
      onClick = {
        onCommitProject(true) { proj ->
          DesignProjectOps.updateLayer(proj, layer.id) { l ->
            if (l is ImageLayer) {
              l.copy(
                filter = CreatorPhotoFilter.NONE,
                brightness = 0f,
                contrast = 1f,
                saturation = 1f,
                exposure = 0f,
                temperature = 0f,
                sharpness = 0f,
                vignetteAmount = 0f,
              )
            } else l
          }
        }
      },
      contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
    ) {
      Icon(Icons.Filled.RestartAlt, null, modifier = Modifier.size(15.dp))
      Spacer(Modifier.width(4.dp))
      Text("Reset Warna", style = MaterialTheme.typography.labelSmall)
    }
  }

  InspectorSlider(
    label = "Kecerahan",
    value = layer.brightness,
    range = -0.5f..0.5f,
    valueText = "${(layer.brightness * 100).roundToInt()}",
    onBegin = onBeginContinuousEdit,
    onChange = { v ->
      onCommitProject(false) { proj ->
        DesignProjectOps.updateLayer(proj, layer.id) { l -> if (l is ImageLayer) l.copy(brightness = v) else l }
      }
    },
  )
  InspectorSlider(
    label = "Kontras",
    value = layer.contrast,
    range = 0.4f..1.8f,
    valueText = String.format(Locale.US, "%.2fx", layer.contrast),
    onBegin = onBeginContinuousEdit,
    onChange = { v ->
      onCommitProject(false) { proj ->
        DesignProjectOps.updateLayer(proj, layer.id) { l -> if (l is ImageLayer) l.copy(contrast = v) else l }
      }
    },
  )
  InspectorSlider(
    label = "Saturasi",
    value = layer.saturation,
    range = 0f..2.0f,
    valueText = "${(layer.saturation * 100).roundToInt()}%",
    onBegin = onBeginContinuousEdit,
    onChange = { v ->
      onCommitProject(false) { proj ->
        DesignProjectOps.updateLayer(proj, layer.id) { l -> if (l is ImageLayer) l.copy(saturation = v) else l }
      }
    },
  )
  InspectorSlider(
    label = "Eksposur",
    value = layer.exposure,
    range = -0.6f..0.6f,
    valueText = String.format(Locale.US, "%+.2f", layer.exposure),
    onBegin = onBeginContinuousEdit,
    onChange = { v ->
      onCommitProject(false) { proj ->
        DesignProjectOps.updateLayer(proj, layer.id) { l -> if (l is ImageLayer) l.copy(exposure = v) else l }
      }
    },
  )
  InspectorSlider(
    label = "Suhu Warna",
    value = layer.temperature,
    range = -0.5f..0.5f,
    valueText = "${(layer.temperature * 100).roundToInt()}",
    onBegin = onBeginContinuousEdit,
    onChange = { v ->
      onCommitProject(false) { proj ->
        DesignProjectOps.updateLayer(proj, layer.id) { l -> if (l is ImageLayer) l.copy(temperature = v) else l }
      }
    },
  )
  InspectorSlider(
    label = "Ketajaman (Sharpen)",
    value = layer.sharpness,
    range = 0f..1f,
    valueText = "${(layer.sharpness * 100).roundToInt()}%",
    onBegin = onBeginContinuousEdit,
    onChange = { v ->
      onCommitProject(false) { proj ->
        DesignProjectOps.updateLayer(proj, layer.id) { l -> if (l is ImageLayer) l.copy(sharpness = v) else l }
      }
    },
  )
  InspectorSlider(
    label = "Vignette",
    value = layer.vignetteAmount,
    range = 0f..1f,
    valueText = "${(layer.vignetteAmount * 100).roundToInt()}%",
    onBegin = onBeginContinuousEdit,
    onChange = { v ->
      onCommitProject(false) { proj ->
        DesignProjectOps.updateLayer(proj, layer.id) { l -> if (l is ImageLayer) l.copy(vignetteAmount = v) else l }
      }
    },
  )
}

@Composable
internal fun BackgroundPhotoInspectorSection(
  bg: CanvasBackground,
  onBeginContinuousEdit: () -> Unit,
  onCommitProject: (Boolean, (DesignProject) -> DesignProject) -> Unit,
) {
  InspectorSlider(
    label = "Zoom Latar",
    value = bg.imageScale,
    range = 1f..2.6f,
    valueText = "${(bg.imageScale * 100).roundToInt()}%",
    onBegin = onBeginContinuousEdit,
    onChange = { v -> onCommitProject(false) { it.copy(background = it.background.copy(imageScale = v)) } },
  )
  InspectorSlider(
    label = "Geser Horizontal",
    value = bg.imageOffsetXFraction,
    range = -0.35f..0.35f,
    valueText = "${(bg.imageOffsetXFraction * 100).roundToInt()}%",
    onBegin = onBeginContinuousEdit,
    onChange = { v -> onCommitProject(false) { it.copy(background = it.background.copy(imageOffsetXFraction = v)) } },
  )
  InspectorSlider(
    label = "Geser Vertikal",
    value = bg.imageOffsetYFraction,
    range = -0.35f..0.35f,
    valueText = "${(bg.imageOffsetYFraction * 100).roundToInt()}%",
    onBegin = onBeginContinuousEdit,
    onChange = { v -> onCommitProject(false) { it.copy(background = it.background.copy(imageOffsetYFraction = v)) } },
  )
  InspectorSlider(
    label = "Rotasi Latar",
    value = bg.imageRotationDeg,
    range = -180f..180f,
    valueText = "${bg.imageRotationDeg.roundToInt()}°",
    onBegin = onBeginContinuousEdit,
    onChange = { v -> onCommitProject(false) { it.copy(background = it.background.copy(imageRotationDeg = v)) } },
  )
  InspectorSlider(
    label = "Gelap Overlay",
    value = bg.imageDimmerAlpha,
    range = 0f..0.85f,
    valueText = "${(bg.imageDimmerAlpha * 100).roundToInt()}%",
    onBegin = onBeginContinuousEdit,
    onChange = { v -> onCommitProject(false) { it.copy(background = it.background.copy(imageDimmerAlpha = v)) } },
  )
  InspectorSlider(
    label = "Blur Latar",
    value = bg.imageBlurAmount,
    range = 0f..1f,
    valueText = "${(bg.imageBlurAmount * 100).roundToInt()}%",
    onBegin = onBeginContinuousEdit,
    onChange = { v -> onCommitProject(false) { it.copy(background = it.background.copy(imageBlurAmount = v)) } },
  )
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text("Penyesuaian Foto Latar", style = MaterialTheme.typography.labelLarge)
    TextButton(
      onClick = {
        onCommitProject(true) {
          it.copy(
            background =
              it.background.copy(
                imageFilter = CreatorPhotoFilter.NONE,
                imageBrightness = 0f,
                imageContrast = 1f,
                imageSaturation = 1f,
                imageExposure = 0f,
                imageTemperature = 0f,
                imageSharpness = 0f,
                imageBlurAmount = 0f,
                imageVignette = 0f,
              )
          )
        }
      },
      contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
    ) {
      Icon(Icons.Filled.RestartAlt, null, modifier = Modifier.size(15.dp))
      Spacer(Modifier.width(4.dp))
      Text("Reset Latar", style = MaterialTheme.typography.labelSmall)
    }
  }
  InspectorSlider(
    label = "Cahaya Latar",
    value = bg.imageBrightness,
    range = -0.5f..0.5f,
    valueText = "${(bg.imageBrightness * 100).roundToInt()}",
    onBegin = onBeginContinuousEdit,
    onChange = { v -> onCommitProject(false) { it.copy(background = it.background.copy(imageBrightness = v)) } },
  )
  InspectorSlider(
    label = "Kontras Latar",
    value = bg.imageContrast,
    range = 0.4f..1.8f,
    valueText = String.format(Locale.US, "%.2fx", bg.imageContrast),
    onBegin = onBeginContinuousEdit,
    onChange = { v -> onCommitProject(false) { it.copy(background = it.background.copy(imageContrast = v)) } },
  )
  InspectorSlider(
    label = "Saturasi Latar",
    value = bg.imageSaturation,
    range = 0f..2f,
    valueText = "${(bg.imageSaturation * 100).roundToInt()}%",
    onBegin = onBeginContinuousEdit,
    onChange = { v -> onCommitProject(false) { it.copy(background = it.background.copy(imageSaturation = v)) } },
  )
  InspectorSlider(
    label = "Eksposur Latar",
    value = bg.imageExposure,
    range = -0.6f..0.6f,
    valueText = String.format(Locale.US, "%+.2f", bg.imageExposure),
    onBegin = onBeginContinuousEdit,
    onChange = { v -> onCommitProject(false) { it.copy(background = it.background.copy(imageExposure = v)) } },
  )
  InspectorSlider(
    label = "Suhu Warna Latar",
    value = bg.imageTemperature,
    range = -0.5f..0.5f,
    valueText = "${(bg.imageTemperature * 100).roundToInt()}",
    onBegin = onBeginContinuousEdit,
    onChange = { v -> onCommitProject(false) { it.copy(background = it.background.copy(imageTemperature = v)) } },
  )
  InspectorSlider(
    label = "Ketajaman Latar",
    value = bg.imageSharpness,
    range = 0f..1f,
    valueText = "${(bg.imageSharpness * 100).roundToInt()}%",
    onBegin = onBeginContinuousEdit,
    onChange = { v -> onCommitProject(false) { it.copy(background = it.background.copy(imageSharpness = v)) } },
  )
  InspectorSlider(
    label = "Vignette Latar",
    value = bg.imageVignette,
    range = 0f..1f,
    valueText = "${(bg.imageVignette * 100).roundToInt()}%",
    onBegin = onBeginContinuousEdit,
    onChange = { v -> onCommitProject(false) { it.copy(background = it.background.copy(imageVignette = v)) } },
  )
  Text("Filter Foto Latar", style = MaterialTheme.typography.labelMedium)
  LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
    items(CreatorPhotoFilter.entries) { filter ->
      FilterChip(
        selected = bg.imageFilter == filter,
        onClick = { onCommitProject(true) { it.copy(background = it.background.copy(imageFilter = filter)) } },
        label = { Text(filter.label) },
      )
    }
  }
}

@Composable
internal fun TextureOverlayPickerSection(
  bg: CanvasBackground,
  onBeginContinuousEdit: () -> Unit,
  onCommitProject: (Boolean, (DesignProject) -> DesignProject) -> Unit,
) {
  HorizontalDivider()
  Text("Tekstur Kanvas (100% Luring)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    items(CreatorTexture.entries) { texture ->
      FilterChip(
        selected = bg.texturePattern == texture,
        onClick = { onCommitProject(true) { it.copy(background = it.background.copy(texturePattern = texture)) } },
        label = { Text(texture.label, maxLines = 1) },
        modifier = Modifier.testTag("creator_texture_${texture.name.lowercase()}"),
      )
    }
  }
  if (bg.texturePattern != CreatorTexture.NONE) {
    InspectorSlider(
      label = "Kekuatan Tekstur",
      value = bg.textureAlpha,
      range = 0.05f..0.70f,
      valueText = "${(bg.textureAlpha * 100).roundToInt()}%",
      onBegin = onBeginContinuousEdit,
      onChange = { v -> onCommitProject(false) { it.copy(background = it.background.copy(textureAlpha = v)) } },
    )
  }
}
