package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.StatusVerifiedGreen
import kotlinx.coroutines.delay

/**
 * Pure Kotlin motion timing constants & Reduce Motion resolver for QUOTES PAKPAK.
 * Kept crisp, understated, and battery-friendly across low-end & high-refresh devices.
 */
object PakpakMotionSpec {
  const val PRESS_DURATION_MS = 110
  const val CONTENT_ENTER_MS = 240
  const val CATEGORY_SWITCH_MS = 210
  const val NAV_TRANSITION_MS = 220
  const val DIALOG_ENTER_MS = 180
  const val COPY_FEEDBACK_HOLD_MS = 1400L
  const val SHARE_FEEDBACK_HOLD_MS = 1150L
  const val SPLASH_HOLD_MS = 2150L
  const val SPLASH_SHOWCASE_HOLD_MS = 3000L
  const val SPLASH_DEEP_LINK_HOLD_MS = 700L
  const val SPLASH_REDUCE_MOTION_HOLD_MS = 450L
  const val SPLASH_EXIT_MS = 420

  fun isReduceMotionScale(animatorDurationScale: Float): Boolean =
    animatorDurationScale <= 0.01f

  fun resolveDuration(baseDurationMs: Int, reduceMotion: Boolean): Int =
    if (reduceMotion) 0 else baseDurationMs.coerceAtLeast(0)

  fun resolveFeedbackHoldMillis(baseHoldMs: Long, reduceMotion: Boolean): Long =
    if (reduceMotion) 650L else baseHoldMs.coerceAtLeast(0L)

  fun resolveSplashHoldMillis(reduceMotion: Boolean): Long =
    if (reduceMotion) SPLASH_REDUCE_MOTION_HOLD_MS else SPLASH_HOLD_MS

  fun resolveSplashShowcaseHoldMillis(
    reduceMotion: Boolean,
    hasDeepLink: Boolean = false,
  ): Long =
    when {
      reduceMotion -> SPLASH_REDUCE_MOTION_HOLD_MS
      hasDeepLink -> SPLASH_DEEP_LINK_HOLD_MS
      else -> SPLASH_SHOWCASE_HOLD_MS
    }
}

/**
 * Reads system Animator Duration Scale so devices with "Remove animations" / Reduce Motion
 * get instant state changes cleanly without disabling interactive logic.
 */
@Composable
fun rememberReduceMotion(): Boolean {
  if (LocalInspectionMode.current) return false
  val context = LocalContext.current
  return remember(context) {
    val scale =
      runCatching {
        Settings.Global.getFloat(
          context.contentResolver,
          Settings.Global.ANIMATOR_DURATION_SCALE,
          1f,
        )
      }.getOrDefault(1f)
    PakpakMotionSpec.isReduceMotionScale(scale)
  }
}

/**
 * GPU-only press feedback modifier (graphicsLayer scaleX/Y).
 * Never modifies layout bounds and never blocks rapid consecutive clicks.
 */
fun Modifier.pakpakPressFeedback(
  interactionSource: InteractionSource,
  reduceMotion: Boolean = false,
  pressedScale: Float = 0.975f,
): Modifier = composed {
  val isPressed by interactionSource.collectIsPressedAsState()
  val targetScale = if (isPressed && !reduceMotion) pressedScale else 1f
  val scale by
    animateFloatAsState(
      targetValue = targetScale,
      animationSpec =
        if (reduceMotion) snap()
        else tween(durationMillis = PakpakMotionSpec.PRESS_DURATION_MS, easing = FastOutSlowInEasing),
      label = "pakpak_press_scale",
    )
  this.graphicsLayer {
    scaleX = scale
    scaleY = scale
  }
}

/**
 * Animated elevation helper synchronized with press feedback for cards & interactive containers.
 */
@Composable
fun rememberPakpakCardElevation(
  interactionSource: InteractionSource,
  reduceMotion: Boolean,
  restingElevation: Dp = 1.dp,
  pressedElevation: Dp = 4.dp,
): Dp {
  val isPressed by interactionSource.collectIsPressedAsState()
  val target = if (isPressed) pressedElevation else restingElevation
  val animated by
    animateDpAsState(
      targetValue = target,
      animationSpec =
        if (reduceMotion) snap()
        else tween(durationMillis = PakpakMotionSpec.PRESS_DURATION_MS, easing = FastOutSlowInEasing),
      label = "pakpak_card_elevation",
    )
  return animated
}

/**
 * Gentle first-appearance entrance (fade + subtle 10dp rise) that skips animation cleanly
 * when Reduce Motion is active.
 */
@Composable
fun PakpakAnimatedEntrance(
  modifier: Modifier = Modifier,
  delayMillis: Int = 0,
  reduceMotion: Boolean = rememberReduceMotion(),
  content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
  var visible by remember { mutableStateOf(reduceMotion) }
  LaunchedEffect(reduceMotion) {
    if (!visible) {
      if (delayMillis > 0 && !reduceMotion) delay(delayMillis.toLong())
      visible = true
    }
  }
  AnimatedVisibility(
    visible = visible,
    modifier = modifier,
    enter =
      if (reduceMotion) fadeIn(snap())
      else {
        fadeIn(tween(durationMillis = PakpakMotionSpec.CONTENT_ENTER_MS, easing = FastOutSlowInEasing)) +
          slideInVertically(
            animationSpec = tween(durationMillis = PakpakMotionSpec.CONTENT_ENTER_MS, easing = FastOutSlowInEasing),
            initialOffsetY = { fullHeight -> (fullHeight / 10).coerceAtMost(28) },
          )
      },
    exit = fadeOut(snap()),
    content = content,
  )
}

/**
 * Smooth collapsible visibility container for banners, duplicate warnings, and manual toolbars.
 */
@Composable
fun PakpakExpandableVisibility(
  visible: Boolean,
  modifier: Modifier = Modifier,
  reduceMotion: Boolean = rememberReduceMotion(),
  content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
  AnimatedVisibility(
    visible = visible,
    modifier = modifier,
    enter =
      if (reduceMotion) fadeIn(snap())
      else
        fadeIn(tween(200, easing = FastOutSlowInEasing)) +
          expandVertically(tween(220, easing = FastOutSlowInEasing)),
    exit =
      if (reduceMotion) fadeOut(snap())
      else
        fadeOut(tween(150, easing = FastOutSlowInEasing)) +
          shrinkVertically(tween(180, easing = FastOutSlowInEasing)),
    content = content,
  )
}

/**
 * Animated favorite heart button with crisp spring bounce and color transition.
 * Never blocks rapid consecutive taps.
 */
@Composable
fun AnimatedFavoriteIconButton(
  isFavorite: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  reduceMotion: Boolean = rememberReduceMotion(),
) {
  val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
  var bounceTrigger by remember { mutableIntStateOf(0) }
  var pulseActive by remember { mutableStateOf(false) }

  LaunchedEffect(bounceTrigger) {
    if (bounceTrigger > 0 && !reduceMotion) {
      pulseActive = true
      delay(130L)
      pulseActive = false
    }
  }

  val iconTint by
    animateColorAsState(
      targetValue =
        if (isFavorite) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant,
      animationSpec = if (reduceMotion) snap() else tween(180),
      label = "fav_tint",
    )

  val bounceScale by
    animateFloatAsState(
      targetValue = if (pulseActive && !reduceMotion) 1.24f else 1f,
      animationSpec =
        if (reduceMotion) snap()
        else spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
      label = "fav_bounce",
    )

  IconButton(
    onClick = {
      if (!isFavorite) bounceTrigger++
      onClick()
    },
    interactionSource = interactionSource,
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .pakpakPressFeedback(interactionSource = interactionSource, reduceMotion = reduceMotion, pressedScale = 0.88f),
  ) {
    AnimatedContent(
      targetState = isFavorite,
      transitionSpec = {
        if (reduceMotion) {
          fadeIn(snap()) togetherWith fadeOut(snap())
        } else {
          (fadeIn(tween(150)) + scaleIn(initialScale = 0.78f, animationSpec = tween(170))) togetherWith
            (fadeOut(tween(110)) + scaleOut(targetScale = 0.78f, animationSpec = tween(110)))
        }
      },
      label = "fav_icon_swap",
    ) { favorited ->
      Icon(
        imageVector = if (favorited) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
        contentDescription = if (favorited) "Hapus dari favorit" else "Simpan ke favorit",
        tint = iconTint,
        modifier = Modifier.graphicsLayer {
          scaleX = bounceScale
          scaleY = bounceScale
        },
      )
    }
  }
}

/**
 * Animated copy icon button that shows brief Check confirmation feedback while immediately
 * executing clipboard copy without blocking repeat clicks.
 */
@Composable
fun AnimatedCopyIconButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  reduceMotion: Boolean = rememberReduceMotion(),
) {
  val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
  var copyCount by remember { mutableIntStateOf(0) }
  var showCheck by remember { mutableStateOf(false) }

  LaunchedEffect(copyCount) {
    if (copyCount > 0) {
      showCheck = true
      delay(PakpakMotionSpec.COPY_FEEDBACK_HOLD_MS)
      showCheck = false
    }
  }

  val iconTint by
    animateColorAsState(
      targetValue = if (showCheck) StatusVerifiedGreen else MaterialTheme.colorScheme.onSurfaceVariant,
      animationSpec = if (reduceMotion) snap() else tween(180),
      label = "copy_tint",
    )

  IconButton(
    onClick = {
      copyCount++
      onClick()
    },
    interactionSource = interactionSource,
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .pakpakPressFeedback(interactionSource = interactionSource, reduceMotion = reduceMotion, pressedScale = 0.88f),
  ) {
    AnimatedContent(
      targetState = showCheck,
      transitionSpec = {
        if (reduceMotion) {
          fadeIn(snap()) togetherWith fadeOut(snap())
        } else {
          (fadeIn(tween(160)) + scaleIn(initialScale = 0.8f, animationSpec = tween(160))) togetherWith
            (fadeOut(tween(110)) + scaleOut(targetScale = 0.8f, animationSpec = tween(110)))
        }
      },
      label = "copy_icon_swap",
    ) { copied ->
      Icon(
        imageVector = if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy,
        contentDescription = if (copied) "Teks disalin" else "Salin teks",
        tint = iconTint,
      )
    }
  }
}

/**
 * Tactile IconButton for Poster and Toolbar actions with smooth press scale.
 */
@Composable
fun AnimatedActionIconButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  reduceMotion: Boolean = rememberReduceMotion(),
  enabled: Boolean = true,
  content: @Composable () -> Unit,
) {
  val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
  IconButton(
    onClick = onClick,
    enabled = enabled,
    interactionSource = interactionSource,
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .pakpakPressFeedback(interactionSource = interactionSource, reduceMotion = reduceMotion, pressedScale = 0.88f),
    content = content,
  )
}

/**
 * Timed non-blocking visual confirmation state helper for Copy / Share actions.
 */
@Composable
fun rememberTimedFeedback(
  key: Any? = Unit,
  holdDurationMs: Long = PakpakMotionSpec.SHARE_FEEDBACK_HOLD_MS,
  reduceMotion: Boolean = rememberReduceMotion(),
): Pair<Boolean, () -> Unit> {
  var triggerCount by remember(key) { mutableIntStateOf(0) }
  var active by remember(key) { mutableStateOf(false) }

  LaunchedEffect(triggerCount) {
    if (triggerCount > 0) {
      active = true
      delay(PakpakMotionSpec.resolveFeedbackHoldMillis(holdDurationMs, reduceMotion))
      active = false
    }
  }

  return active to { triggerCount++ }
}

/**
 * Animated Share IconButton with tactile press scale and gold confirmation swap that
 * immediately triggers the system share sheet without blocking consecutive taps.
 */
@Composable
fun AnimatedShareIconButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  reduceMotion: Boolean = rememberReduceMotion(),
) {
  val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
  val (sharedRecently, triggerShared) =
    rememberTimedFeedback(
      holdDurationMs = PakpakMotionSpec.SHARE_FEEDBACK_HOLD_MS,
      reduceMotion = reduceMotion,
    )

  val iconTint by
    animateColorAsState(
      targetValue =
        if (sharedRecently) MaterialTheme.colorScheme.secondary
        else MaterialTheme.colorScheme.onSurfaceVariant,
      animationSpec = if (reduceMotion) snap() else tween(180),
      label = "share_tint",
    )

  IconButton(
    onClick = {
      triggerShared()
      onClick()
    },
    interactionSource = interactionSource,
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .pakpakPressFeedback(interactionSource = interactionSource, reduceMotion = reduceMotion, pressedScale = 0.88f),
  ) {
    AnimatedContent(
      targetState = sharedRecently,
      transitionSpec = {
        if (reduceMotion) {
          fadeIn(snap()) togetherWith fadeOut(snap())
        } else {
          (fadeIn(tween(150)) + scaleIn(initialScale = 0.8f, animationSpec = tween(150))) togetherWith
            (fadeOut(tween(110)) + scaleOut(targetScale = 0.8f, animationSpec = tween(110)))
        }
      },
      label = "share_icon_swap",
    ) { shared ->
      Icon(
        imageVector = if (shared) Icons.Filled.Check else Icons.Filled.Share,
        contentDescription = if (shared) "Membuka menu berbagi" else "Bagikan quotes",
        tint = iconTint,
      )
    }
  }
}

/**
 * Reusable inner content for FilledTonalButton Share buttons across Daily Quote,
 * Random Quote, and Detail Quote screens.
 */
@Composable
fun AnimatedShareButtonContent(
  sharedRecently: Boolean,
  idleContentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
  iconSize: Dp = 18.dp,
  idleLabel: String = "Bagikan",
  reduceMotion: Boolean = rememberReduceMotion(),
) {
  AnimatedContent(
    targetState = sharedRecently,
    transitionSpec = {
      if (reduceMotion) {
        fadeIn(snap()) togetherWith fadeOut(snap())
      } else {
        (fadeIn(tween(150)) + scaleIn(initialScale = 0.85f)) togetherWith
          (fadeOut(tween(110)) + scaleOut(targetScale = 0.85f))
      }
    },
    label = "share_button_content",
  ) { shared ->
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        imageVector = if (shared) Icons.Filled.Check else Icons.Filled.Share,
        contentDescription = null,
        tint = if (shared) MaterialTheme.colorScheme.secondary else idleContentColor,
        modifier = Modifier.size(iconSize),
      )
      Spacer(Modifier.width(4.dp))
      Text(
        text = if (shared) "Dibagikan" else idleLabel,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

/**
 * Crisp fade + gentle scale entrance for AlertDialog inner bodies while preserving
 * Material 3 dialog window focus and TalkBack traversal.
 */
@Composable
fun PakpakDialogContent(
  modifier: Modifier = Modifier,
  reduceMotion: Boolean = rememberReduceMotion(),
  content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
  var visible by remember { mutableStateOf(reduceMotion) }
  LaunchedEffect(reduceMotion) {
    if (!visible) visible = true
  }
  AnimatedVisibility(
    visible = visible,
    modifier = modifier,
    enter =
      if (reduceMotion) fadeIn(snap())
      else {
        fadeIn(tween(PakpakMotionSpec.DIALOG_ENTER_MS, easing = FastOutSlowInEasing)) +
          scaleIn(
            initialScale = 0.96f,
            transformOrigin = TransformOrigin.Center,
            animationSpec = tween(PakpakMotionSpec.DIALOG_ENTER_MS, easing = FastOutSlowInEasing),
          )
      },
    exit = fadeOut(snap()),
    content = content,
  )
}

/**
 * Lightweight skeleton placeholder card for initial loading states without jank or high GPU cost.
 */
@Composable
fun PakpakSkeletonCard(
  modifier: Modifier = Modifier,
  reduceMotion: Boolean = rememberReduceMotion(),
) {
  val pulseAlpha =
    if (reduceMotion) {
      0.45f
    } else {
      val transition = rememberInfiniteTransition(label = "skeleton_pulse")
      val alpha by
        transition.animateFloat(
          initialValue = 0.35f,
          targetValue = 0.72f,
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
              repeatMode = RepeatMode.Reverse,
            ),
          label = "skeleton_alpha",
        )
      alpha
    }

  val placeholderColor: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = pulseAlpha)

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Box(
          modifier =
            Modifier.width(108.dp)
              .height(22.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(placeholderColor)
        )
        Box(
          modifier =
            Modifier.width(88.dp)
              .height(22.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(placeholderColor)
        )
      }
      Box(
        modifier =
          Modifier.fillMaxWidth(0.92f)
            .height(20.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(placeholderColor)
      )
      Box(
        modifier =
          Modifier.fillMaxWidth(0.76f)
            .height(20.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(placeholderColor)
      )
      Spacer(Modifier.height(4.dp))
      Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
        repeat(3) { idx ->
          Box(
            modifier =
              Modifier.size(28.dp).clip(RoundedCornerShape(14.dp)).background(placeholderColor)
          )
          if (idx < 2) Spacer(Modifier.width(12.dp))
        }
      }
    }
  }
}
