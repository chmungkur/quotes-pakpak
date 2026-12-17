package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.PakpakCrimson
import com.example.ui.theme.PakpakGoldBright
import com.example.ui.theme.PakpakIvory
import com.example.ui.theme.PakpakObsidian

/**
 * Geometric border inspired by traditional Pakpak weaving (Oles Pakpak / Pelleng motifs):
 * alternating stepped diamond lozenges and triangular sawtooth trims in Crimson, Gold, Obsidian, and Ivory.
 */
@Composable
fun PakpakOlesBorder(
  modifier: Modifier = Modifier,
  primaryColor: Color = PakpakCrimson,
  goldColor: Color = PakpakGoldBright,
  darkColor: Color = PakpakObsidian,
  lightColor: Color = PakpakIvory,
) {
  Canvas(
    modifier = if (modifier === Modifier) Modifier.fillMaxWidth().height(12.dp) else modifier
  ) {
    val w = size.width
    val h = size.height
    drawRect(color = darkColor)

    // Thin gold top and bottom selvedge lines
    drawLine(
      color = goldColor,
      start = Offset(0f, 1.5f),
      end = Offset(w, 1.5f),
      strokeWidth = 1.5f,
    )
    drawLine(
      color = goldColor,
      start = Offset(0f, h - 1.5f),
      end = Offset(w, h - 1.5f),
      strokeWidth = 1.5f,
    )

    val step = h * 1.4f
    var x = 0f
    var index = 0
    while (x < w + step) {
      val cx = x + step / 2f
      val cy = h / 2f
      val halfW = step * 0.36f
      val halfH = h * 0.34f

      val diamond =
        Path().apply {
          moveTo(cx, cy - halfH)
          lineTo(cx + halfW, cy)
          lineTo(cx, cy + halfH)
          lineTo(cx - halfW, cy)
          close()
        }
      drawPath(
        path = diamond,
        color = if (index % 2 == 0) primaryColor else goldColor,
      )
      drawPath(
        path = diamond,
        color = lightColor.copy(alpha = 0.65f),
        style = Stroke(width = 1.1f),
      )

      // Inner center dot
      drawCircle(
        color = if (index % 2 == 0) goldColor else lightColor,
        radius = h * 0.1f,
        center = Offset(cx, cy),
      )

      x += step
      index++
    }
  }
}

/**
 * Minimalist geometric crest inspired by Sapo Jojong (traditional Pakpak gabled architecture)
 * paired with diamond weaving accents.
 */
@Composable
fun PakpakSapoCrest(
  modifier: Modifier = Modifier,
  crimsonColor: Color = PakpakCrimson,
  goldColor: Color = PakpakGoldBright,
  ivoryColor: Color = PakpakIvory,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w / 2f

    // Outer stepped diamond frame
    val outerDiamond =
      Path().apply {
        moveTo(cx, h * 0.05f)
        lineTo(w * 0.95f, h * 0.5f)
        lineTo(cx, h * 0.95f)
        lineTo(w * 0.05f, h * 0.5f)
        close()
      }
    drawPath(outerDiamond, color = goldColor, style = Stroke(width = w * 0.04f))

    // Gable roof silhouette (Sapo Jojong)
    val roof =
      Path().apply {
        moveTo(cx, h * 0.16f)
        lineTo(w * 0.80f, h * 0.56f)
        lineTo(w * 0.66f, h * 0.56f)
        lineTo(cx, h * 0.30f)
        lineTo(w * 0.34f, h * 0.56f)
        lineTo(w * 0.20f, h * 0.56f)
        close()
      }
    drawPath(roof, color = crimsonColor)

    // Inner heart diamond
    val core =
      Path().apply {
        moveTo(cx, h * 0.44f)
        lineTo(w * 0.62f, h * 0.62f)
        lineTo(cx, h * 0.80f)
        lineTo(w * 0.38f, h * 0.62f)
        close()
      }
    drawPath(core, color = ivoryColor)
    drawPath(core, color = goldColor, style = Stroke(width = w * 0.03f))
  }
}
