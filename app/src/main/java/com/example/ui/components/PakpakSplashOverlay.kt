package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.util.BitmapMemoryCache
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.PakpakCharcoal
import com.example.ui.theme.PakpakCrimsonBright
import com.example.ui.theme.PakpakGold
import com.example.ui.theme.PakpakGoldBright
import com.example.ui.theme.PakpakIvory
import com.example.ui.theme.PakpakObsidian
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Clean, eye-pleasing animated splash overlay displayed before entering Beranda:
 * glowing heritage emblem with smooth orbital ring, app title, and concise tagline.
 */
@Composable
fun PakpakSplashOverlay(
  visible: Boolean,
  reduceMotion: Boolean,
  modifier: Modifier = Modifier,
  isDataReady: Boolean = true,
  onFirstFrameDrawn: () -> Unit = {},
) {
  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(snap()),
    exit =
      if (reduceMotion) {
        fadeOut(snap())
      } else {
        fadeOut(
          animationSpec = tween(durationMillis = PakpakMotionSpec.SPLASH_EXIT_MS, easing = FastOutSlowInEasing)
        ) +
          scaleOut(
            targetScale = 1.04f,
            transformOrigin = TransformOrigin.Center,
            animationSpec = tween(durationMillis = PakpakMotionSpec.SPLASH_EXIT_MS, easing = FastOutSlowInEasing),
          )
      },
    modifier = modifier,
  ) {
    SplashBody(
      reduceMotion = reduceMotion,
      isDataReady = isDataReady,
      onFirstFrameDrawn = onFirstFrameDrawn,
    )
  }
}

@Composable
private fun SplashBody(
  reduceMotion: Boolean,
  isDataReady: Boolean,
  onFirstFrameDrawn: () -> Unit,
) {
  val density = LocalDensity.current
  val titleRisePx = with(density) { 18.dp.toPx() }
  val taglineRisePx = with(density) { 14.dp.toPx() }

  val auraProgress = remember(reduceMotion) { Animatable(if (reduceMotion) 1f else 0f) }
  val ringSweep = remember(reduceMotion) { Animatable(if (reduceMotion) 1f else 0f) }
  val emblemScale = remember(reduceMotion) { Animatable(if (reduceMotion) 1f else 0.65f) }
  val emblemAlpha = remember(reduceMotion) { Animatable(if (reduceMotion) 1f else 0f) }
  val titleProgress = remember(reduceMotion) { Animatable(if (reduceMotion) 1f else 0f) }
  val dividerProgress = remember(reduceMotion) { Animatable(if (reduceMotion) 1f else 0f) }
  val taglineProgress = remember(reduceMotion) { Animatable(if (reduceMotion) 1f else 0f) }
  val loadProgress = remember(reduceMotion) { Animatable(if (reduceMotion) 1f else 0f) }

  val latestIsDataReady by rememberUpdatedState(isDataReady)

  LaunchedEffect(reduceMotion) {
    withFrameNanos { }
    onFirstFrameDrawn()
    if (reduceMotion) return@LaunchedEffect

    coroutineScope {
      launch {
        auraProgress.animateTo(
          targetValue = 1f,
          animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing),
        )
      }
      launch {
        delay(50L)
        ringSweep.animateTo(
          targetValue = 1f,
          animationSpec = tween(durationMillis = 760, easing = FastOutSlowInEasing),
        )
      }
      launch {
        delay(60L)
        emblemAlpha.animateTo(
          targetValue = 1f,
          animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        )
      }
      launch {
        delay(60L)
        emblemScale.animateTo(
          targetValue = 1f,
          animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
          ),
        )
      }
      launch {
        delay(170L)
        titleProgress.animateTo(
          targetValue = 1f,
          animationSpec = tween(durationMillis = 440, easing = FastOutSlowInEasing),
        )
      }
      launch {
        delay(270L)
        dividerProgress.animateTo(
          targetValue = 1f,
          animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        )
      }
      launch {
        delay(330L)
        taglineProgress.animateTo(
          targetValue = 1f,
          animationSpec = tween(durationMillis = 460, easing = FastOutSlowInEasing),
        )
      }
      launch {
        delay(180L)
        loadProgress.animateTo(
          targetValue = 0.88f,
          animationSpec = tween(durationMillis = 2150, easing = FastOutSlowInEasing),
        )
        snapshotFlow { latestIsDataReady }.first { it }
        loadProgress.animateTo(
          targetValue = 1f,
          animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        )
      }
    }
  }

  val infiniteTransition = rememberInfiniteTransition(label = "splash_ambient")
  val orbitAngle by
    if (reduceMotion) {
      remember { mutableFloatStateOf(0f) }
    } else {
      infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
          animation = tween(durationMillis = 3800, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
        label = "splash_orbit_angle",
      )
    }

  val pulseFactor by
    if (reduceMotion) {
      remember { mutableFloatStateOf(1f) }
    } else {
      infiniteTransition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
          animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
        label = "splash_emblem_pulse",
      )
    }

  val shimmerProgress by
    if (reduceMotion) {
      remember { mutableFloatStateOf(0.5f) }
    } else {
      infiniteTransition.animateFloat(
        initialValue = -0.25f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
          animation = tween(durationMillis = 1150, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Restart,
        ),
        label = "splash_shimmer_progress",
      )
    }

  val backdropBrush = remember {
    Brush.verticalGradient(
      colors = listOf(PakpakObsidian, PakpakCharcoal, PakpakObsidian)
    )
  }

  BoxWithConstraints(
    modifier =
      Modifier.fillMaxSize()
        .background(backdropBrush)
        .testTag("pakpak_splash_overlay"),
    contentAlignment = Alignment.Center,
  ) {
    val isCompactHeight = maxHeight < 580.dp
    val ringSize = if (isCompactHeight) 144.dp else 172.dp
    val iconSize = if (isCompactHeight) 108.dp else 132.dp

    // Soft ambient radial crimson-gold glow behind the centered icon
    Canvas(modifier = Modifier.fillMaxSize()) {
      val center = Offset(size.width / 2f, size.height * 0.44f)
      val minDim = size.minDimension
      val auraRadius = minDim * (0.30f + 0.22f * auraProgress.value) * pulseFactor
      val auraAlpha = auraProgress.value

      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                PakpakCrimsonBright.copy(alpha = 0.30f * auraAlpha),
                PakpakGoldBright.copy(alpha = 0.14f * auraAlpha),
                Color.Transparent,
              ),
            center = center,
            radius = auraRadius.coerceAtLeast(1f),
          ),
        radius = auraRadius,
        center = center,
      )
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 440.dp)
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(horizontal = 28.dp, vertical = 20.dp),
    ) {
      // Icon with clean golden orbital ring + soft breathing scale
      Box(
        modifier = Modifier.size(ringSize),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val sweep = ringSweep.value
          if (sweep <= 0.01f) return@Canvas

          val ringPad = 6.dp.toPx()
          val arcSize = Size(size.width - ringPad * 2, size.height - ringPad * 2)

          drawArc(
            color = PakpakGold.copy(alpha = 0.24f * sweep),
            startAngle = -90f,
            sweepAngle = 360f * sweep,
            useCenter = false,
            topLeft = Offset(ringPad, ringPad),
            size = arcSize,
            style = Stroke(width = 1.5.dp.toPx()),
          )

          drawArc(
            brush =
              Brush.sweepGradient(
                colors =
                  listOf(
                    Color.Transparent,
                    PakpakGoldBright.copy(alpha = 0.95f * sweep),
                    PakpakCrimsonBright.copy(alpha = 0.80f * sweep),
                    Color.Transparent,
                  )
              ),
            startAngle = orbitAngle - 90f,
            sweepAngle = 150f * sweep,
            useCenter = false,
            topLeft = Offset(ringPad, ringPad),
            size = arcSize,
            style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round),
          )
        }

        val context = LocalContext.current
        val splashEmblem =
          remember(context) {
            BitmapMemoryCache.getOrDecodeSampledResource(
              context = context,
              resId = R.drawable.ic_pakpak_emblem,
              reqWidthPx = 384,
              reqHeightPx = 384,
            )?.asImageBitmap()
          }
        val combinedScale = emblemScale.value * (if (emblemScale.value >= 0.96f) pulseFactor else 1f)
        Surface(
          shape = CircleShape,
          color = PakpakCharcoal,
          border = BorderStroke(1.8.dp, PakpakGoldBright.copy(alpha = 0.72f)),
          shadowElevation = 14.dp,
          modifier =
            Modifier.size(iconSize).graphicsLayer {
              scaleX = combinedScale
              scaleY = combinedScale
              alpha = emblemAlpha.value
            },
        ) {
          if (splashEmblem != null) {
            Image(
              bitmap = splashEmblem,
              contentDescription = stringResource(R.string.splash_brand_title),
              modifier = Modifier.fillMaxSize().clip(CircleShape),
              contentScale = ContentScale.Crop,
            )
          }
        }
      }

      Spacer(Modifier.height(if (isCompactHeight) 18.dp else 26.dp))

      // Clean App Title below Icon
      Text(
        text = stringResource(R.string.splash_brand_title),
        style =
          MaterialTheme.typography.displaySmall.copy(
            fontFamily = CinzelFontFamily,
            fontSize = if (isCompactHeight) 22.sp else 26.sp,
            letterSpacing = 2.sp,
          ),
        color = PakpakIvory,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier =
          Modifier.graphicsLayer {
            alpha = titleProgress.value
            translationY = (1f - titleProgress.value) * titleRisePx
          },
      )

      Spacer(Modifier.height(10.dp))

      // Subtle expanding golden accent line
      Box(
        modifier =
          Modifier.width(96.dp)
            .height(1.5.dp)
            .graphicsLayer {
              scaleX = dividerProgress.value.coerceAtLeast(0.05f)
              alpha = dividerProgress.value
              transformOrigin = TransformOrigin.Center
            }
            .background(
              Brush.horizontalGradient(
                colors = listOf(Color.Transparent, PakpakGoldBright, Color.Transparent)
              )
            )
      )

      Spacer(Modifier.height(12.dp))

      // Concise Tagline below Title
      Text(
        text = stringResource(R.string.splash_brand_tagline),
        style =
          MaterialTheme.typography.bodyMedium.copy(
            fontSize = if (isCompactHeight) 13.sp else 14.5.sp,
            letterSpacing = 0.3.sp,
          ),
        color = PakpakIvory.copy(alpha = 0.88f),
        textAlign = TextAlign.Center,
        modifier =
          Modifier.testTag("splash_tagline_text").graphicsLayer {
            alpha = taglineProgress.value
            translationY = (1f - taglineProgress.value) * taglineRisePx
          },
      )

      Spacer(Modifier.height(if (isCompactHeight) 20.dp else 28.dp))

      // Minimal sleek golden progress shimmer line
      Canvas(
        modifier =
          Modifier.width(124.dp)
            .height(3.dp)
            .clip(RoundedCornerShape(999.dp))
            .graphicsLayer { alpha = taglineProgress.value }
      ) {
        drawRect(color = PakpakGold.copy(alpha = 0.22f))
        val fillWidth = size.width * loadProgress.value.coerceIn(0.08f, 1f)
        drawRect(
          brush =
            Brush.horizontalGradient(
              colors = listOf(PakpakCrimsonBright, PakpakGoldBright)
            ),
          size = Size(fillWidth, size.height),
        )
        val glintWidth = size.width * 0.34f
        val startX = (size.width + glintWidth) * shimmerProgress - glintWidth
        drawRect(
          brush =
            Brush.horizontalGradient(
              colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.65f), Color.Transparent),
              startX = startX,
              endX = startX + glintWidth,
            ),
          topLeft = Offset(startX.coerceAtLeast(0f), 0f),
          size = Size(glintWidth.coerceAtMost(fillWidth), size.height),
        )
      }
    }
  }
}
