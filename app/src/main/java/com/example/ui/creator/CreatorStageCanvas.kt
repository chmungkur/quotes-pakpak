package com.example.ui.creator

import android.content.Context
import android.graphics.Bitmap
import android.graphics.RectF
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.util.BitmapMemoryCache
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.withSave
import com.example.R
import com.example.creator.DesignCanvasRenderer
import com.example.creator.DesignLayer
import com.example.creator.DesignProject
import com.example.creator.ExportFormat
import com.example.creator.ImageLayer
import com.example.creator.OrnamentCategory
import com.example.creator.OrnamentLayer
import com.example.creator.TextLayer
import com.example.ui.theme.PakpakGoldBright
import com.example.ui.theme.PakpakIvory
import com.example.ui.theme.PakpakObsidian
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Stable
class CreatorViewportState(
  initialZoom: Float = 1f,
  initialPan: Offset = Offset.Zero,
  initialPanMode: Boolean = false,
) {
  var zoom by mutableFloatStateOf(initialZoom)
  var pan by mutableStateOf(initialPan)
  var isPanMode by mutableStateOf(initialPanMode)

  fun zoomIn() {
    zoom = (zoom + 0.25f).coerceIn(0.75f, 3.0f)
  }

  fun zoomOut() {
    zoom = (zoom - 0.25f).coerceIn(0.75f, 3.0f)
    if (zoom <= 1.01f) {
      pan = Offset.Zero
    }
  }

  fun togglePanMode() {
    isPanMode = !isPanMode
  }

  fun reset() {
    zoom = 1f
    pan = Offset.Zero
    isPanMode = false
  }
}

@Composable
fun rememberCreatorViewportState(): CreatorViewportState {
  return remember { CreatorViewportState() }
}

internal enum class CanvasDragMode {
  NONE,
  MOVE,
  ROTATE,
  RESIZE,
}

@Composable
fun CreatorStageCanvas(
  project: DesignProject,
  selectedLayerId: String?,
  onSelectLayer: (String?) -> Unit,
  onDragLayerStart: (String) -> Unit,
  onDragLayerDelta: (layerId: String, dxFraction: Float, dyFraction: Float) -> Unit,
  onDoubleTapLayer: (DesignLayer) -> Unit,
  modifier: Modifier = Modifier,
  viewportState: CreatorViewportState = rememberCreatorViewportState(),
  previewOnly: Boolean = false,
  showGrid: Boolean = false,
  onPreviewSingleTap: (() -> Unit)? = null,
  onSetLayerPosition: ((layerId: String, xFraction: Float, yFraction: Float) -> Unit)? = null,
  onDragLayerTransform: ((layerId: String, scale: Float, rotationDeg: Float) -> Unit)? = null,
) {
  val context = LocalContext.current
  val density = LocalDensity.current

  LaunchedEffect(project.canvasRatio) {
    viewportState.reset()
  }

  // Bitmap cache for offline gallery images + shared cached Pakpak emblem
  val bitmapCache = remember { mutableStateMapOf<String, Bitmap>() }
  val sharpenedLayerCache = remember { mutableStateMapOf<String, Pair<String, Bitmap>>() }
  var processedBgEntry by remember { mutableStateOf<Pair<String, Bitmap>?>(null) }
  var cacheResumeEpoch by remember { mutableIntStateOf(0) }
  val emblemBitmap = remember(context, cacheResumeEpoch) {
    BitmapMemoryCache.getOrDecodeSampledResource(
      context = context,
      resId = R.drawable.ic_pakpak_emblem,
      reqWidthPx = 256,
      reqHeightPx = 256,
    )
  }

  LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
    processedBgEntry = null
    sharpenedLayerCache.clear()
    bitmapCache.clear()
  }

  LifecycleEventEffect(Lifecycle.Event.ON_START) {
    cacheResumeEpoch++
  }

  val activePathBudgets =
    remember(project.background.imageLocalPath, project.layers) {
      buildMap<String, Int> {
        project.background.imageLocalPath?.let { put(it, 880) }
        project.layers.filterIsInstance<ImageLayer>().forEach { layer ->
          val targetDim =
            if (layer.widthFraction * layer.scale <= 0.45f) 640 else 880
          val prev = get(layer.localPath) ?: 0
          if (targetDim > prev) put(layer.localPath, targetDim)
        }
      }
    }
  val activePaths = activePathBudgets.keys

  LaunchedEffect(activePathBudgets, cacheResumeEpoch) {
    val staleKeys = bitmapCache.keys.filter { it !in activePaths }
    staleKeys.forEach { key ->
      bitmapCache.remove(key)
    }
    val missing = activePathBudgets.entries.filter { !bitmapCache.containsKey(it.key) }
    if (missing.isNotEmpty()) {
      val decodedPairs =
        withContext(Dispatchers.IO) {
          missing.mapNotNull { (path, targetDim) ->
            DesignCanvasRenderer.decodeSampledFile(path, targetDim, targetDim)?.let { path to it }
          }
        }
      decodedPairs.forEach { (path, bmp) ->
        if (path in activePaths) {
          bitmapCache[path] = bmp
        }
      }
    }
  }

  val bgImagePath = project.background.imageLocalPath
  val quantizedBgSharp = (project.background.imageSharpness * 20f).roundToInt()
  val quantizedBgBlur = (project.background.imageBlurAmount * 20f).roundToInt()
  val activeBgBitmap = bgImagePath?.let { bitmapCache[it] }

  LaunchedEffect(bgImagePath, quantizedBgSharp, quantizedBgBlur, activeBgBitmap) {
    val needsProcessing =
      bgImagePath != null &&
        activeBgBitmap != null &&
        !activeBgBitmap.isRecycled &&
        (quantizedBgSharp > 1 || quantizedBgBlur > 0)
    if (needsProcessing) {
      val bgKey = "$bgImagePath|$quantizedBgSharp|$quantizedBgBlur"
      if (processedBgEntry?.first != bgKey) {
        val processed =
          withContext(Dispatchers.Default) {
            var current = activeBgBitmap
            var intermediateSharp: Bitmap? = null
            if (quantizedBgSharp > 1) {
              val sharp = DesignCanvasRenderer.applySharpen(current, quantizedBgSharp / 20f)
              if (sharp !== current) {
                intermediateSharp = sharp
                current = sharp
              }
            }
            if (quantizedBgBlur > 0) {
              val blurred = DesignCanvasRenderer.applyFastBlur(current, quantizedBgBlur / 20f)
              if (blurred !== current && intermediateSharp != null && !intermediateSharp.isRecycled) {
                intermediateSharp.recycle()
              }
              current = blurred
            }
            current
          }
        if (bitmapCache[bgImagePath] === activeBgBitmap && !processed.isRecycled) {
          processedBgEntry = bgKey to processed
        } else if (processed !== activeBgBitmap && !processed.isRecycled) {
          processed.recycle()
        }
      }
    } else {
      processedBgEntry = null
    }
  }

  val imageSharpenSpecs =
    remember(project.layers) {
      project.layers.filterIsInstance<ImageLayer>().map {
        Triple(it.id, it.localPath, (it.sharpness * 20f).roundToInt())
      }
    }
  val cacheSnapshotTick = bitmapCache.size

  LaunchedEffect(imageSharpenSpecs, cacheSnapshotTick) {
    val activeLayerIds = imageSharpenSpecs.mapTo(mutableSetOf()) { it.first }
    val staleIds = sharpenedLayerCache.keys.filter { it !in activeLayerIds }
    staleIds.forEach { id ->
      sharpenedLayerCache.remove(id)
    }
    imageSharpenSpecs.forEach { (layerId, localPath, qSharp) ->
      if (qSharp <= 1) {
        sharpenedLayerCache.remove(layerId)
      } else {
        val src = bitmapCache[localPath]
        if (src != null && !src.isRecycled) {
          val sharpKey = "$localPath|$qSharp"
          if (sharpenedLayerCache[layerId]?.first != sharpKey) {
            val sharpBmp =
              withContext(Dispatchers.Default) {
                DesignCanvasRenderer.applySharpen(src, qSharp / 20f)
              }
            if (bitmapCache[localPath] === src && !sharpBmp.isRecycled) {
              sharpenedLayerCache[layerId] = sharpKey to sharpBmp
            } else if (sharpBmp !== src && !sharpBmp.isRecycled) {
              sharpBmp.recycle()
            }
          }
        }
      }
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      processedBgEntry = null
      sharpenedLayerCache.clear()
      bitmapCache.clear()
    }
  }

  Surface(
    modifier = modifier.fillMaxWidth().clipToBounds(),
    color = if (previewOnly) Color(0xFF0C0A09) else Color(0xFF15110F),
    shape = RoundedCornerShape(if (previewOnly) 0.dp else 14.dp),
    border = if (previewOnly) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
  ) {
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize().padding(8.dp),
      contentAlignment = Alignment.Center,
    ) {
      val maxWpx = with(density) { maxWidth.toPx() }.coerceAtLeast(120f)
      val maxHpx = with(density) { maxHeight.toPx() }.coerceAtLeast(120f)
      val targetAspect = project.canvasRatio.aspectRatio
      val (stageWpx, stageHpx) =
        if (maxWpx / maxHpx > targetAspect) {
          (maxHpx * targetAspect) to maxHpx
        } else {
          maxWpx to (maxWpx / targetAspect)
        }

      val stageWdp = with(density) { stageWpx.toDp() }
      val stageHdp = with(density) { stageHpx.toDp() }
      val stageScale = stageWpx / project.canvasRatio.widthPx.toFloat()

      val latestProject by rememberUpdatedState(project)
      val latestSelectedId by rememberUpdatedState(selectedLayerId)
      val latestPreviewOnly by rememberUpdatedState(previewOnly)
      val rotStemLenPx = with(density) { 18.dp.toPx() }
      val handleHitTolerancePx = with(density) { 26.dp.toPx() }

      Box(
        modifier =
          Modifier.size(stageWdp, stageHdp)
            .graphicsLayer {
              scaleX = viewportState.zoom
              scaleY = viewportState.zoom
              translationX = viewportState.pan.x
              translationY = viewportState.pan.y
            }
            .clip(RoundedCornerShape(4.dp))
            .border(
              width = if (previewOnly) 0.5.dp else 1.dp,
              color = PakpakGoldBright.copy(alpha = if (previewOnly) 0.25f else 0.45f),
              shape = RoundedCornerShape(4.dp),
            )
            // Two-finger pinch-to-zoom & pan without blocking single-finger layer interactions
            .pointerInput(stageWpx, stageHpx) {
              awaitEachGesture {
                do {
                  val event = awaitPointerEvent()
                  val pressedCount = event.changes.count { it.pressed }
                  if (pressedCount >= 2) {
                    val zoomChange = event.calculateZoom()
                    val panChange = event.calculatePan()
                    val nextZoom = (viewportState.zoom * zoomChange).coerceIn(0.75f, 3.0f)
                    viewportState.zoom = nextZoom
                    val boundX = stageWpx * (nextZoom - 0.55f).coerceAtLeast(0.45f)
                    val boundY = stageHpx * (nextZoom - 0.55f).coerceAtLeast(0.45f)
                    viewportState.pan =
                      Offset(
                        x = (viewportState.pan.x + panChange.x).coerceIn(-boundX, boundX),
                        y = (viewportState.pan.y + panChange.y).coerceIn(-boundY, boundY),
                      )
                    event.changes.forEach { it.consume() }
                  }
                } while (event.changes.any { it.pressed })
              }
            }
            .pointerInput(stageWpx, stageHpx, previewOnly) {
              detectTapGestures(
                onTap = { tap ->
                  if (latestPreviewOnly) {
                    onPreviewSingleTap?.invoke()
                    return@detectTapGestures
                  }
                  if (viewportState.isPanMode) return@detectTapGestures
                  val hit = hitTestTopLayer(context, latestProject, tap, stageWpx, stageHpx)
                  onSelectLayer(hit?.id)
                },
                onDoubleTap = { tap ->
                  if (latestPreviewOnly) {
                    if (viewportState.zoom > 1.15f) {
                      viewportState.reset()
                    } else {
                      viewportState.zoom = 2f
                      viewportState.pan = Offset.Zero
                    }
                    return@detectTapGestures
                  }
                  if (viewportState.isPanMode) {
                    viewportState.reset()
                    return@detectTapGestures
                  }
                  val hit = hitTestTopLayer(context, latestProject, tap, stageWpx, stageHpx)
                  if (hit != null) {
                    onSelectLayer(hit.id)
                    onDoubleTapLayer(hit)
                  }
                },
              )
            }
            .pointerInput(stageWpx, stageHpx, previewOnly) {
              var activeDragLayerId: String? = null
              var dragMode = CanvasDragMode.NONE
              var rawXFrac = 0.5f
              var rawYFrac = 0.5f
              var resizeStartDistPx = 1f
              var resizeStartScale = 1f
              var pointerStagePos = Offset.Zero

              detectDragGestures(
                onDragStart = { startOffset ->
                  if (latestPreviewOnly || viewportState.isPanMode) {
                    activeDragLayerId = null
                    dragMode = CanvasDragMode.NONE
                    return@detectDragGestures
                  }
                  pointerStagePos = startOffset

                  val currentSelected =
                    latestSelectedId?.let { id ->
                      latestProject.layers.firstOrNull { it.id == id && it.isVisible && !it.isLocked }
                    }
                  if (currentSelected != null && onDragLayerTransform != null) {
                    val dynamicStageScale = stageWpx / latestProject.canvasRatio.widthPx.toFloat()
                    val handleHit =
                      hitTestLayerHandle(
                        context = context,
                        layer = currentSelected,
                        tap = startOffset,
                        stageW = stageWpx,
                        stageH = stageHpx,
                        stageScale = dynamicStageScale,
                        stemLenPx = rotStemLenPx,
                        tolerancePx = handleHitTolerancePx,
                      )
                    if (handleHit != CanvasDragMode.NONE) {
                      activeDragLayerId = currentSelected.id
                      dragMode = handleHit
                      if (handleHit == CanvasDragMode.RESIZE) {
                        val cx = currentSelected.xFraction * stageWpx
                        val cy = currentSelected.yFraction * stageHpx
                        resizeStartDistPx = hypot(startOffset.x - cx, startOffset.y - cy).coerceAtLeast(12f)
                        resizeStartScale = currentSelected.scale
                      }
                      onDragLayerStart(currentSelected.id)
                      return@detectDragGestures
                    }
                  }

                  val dynamicStageScale = stageWpx / latestProject.canvasRatio.widthPx.toFloat()
                  val hit =
                    hitTestTopLayer(context, latestProject, startOffset, stageWpx, stageHpx)
                      ?: latestSelectedId?.let { id ->
                        latestProject.layers.firstOrNull { it.id == id && it.isVisible }
                      }?.takeIf { layer -> isNearLayer(context, layer, startOffset, stageWpx, stageHpx, dynamicStageScale) }

                  if (hit != null) {
                    onSelectLayer(hit.id)
                    if (!hit.isLocked) {
                      activeDragLayerId = hit.id
                      dragMode = CanvasDragMode.MOVE
                      rawXFrac = hit.xFraction
                      rawYFrac = hit.yFraction
                      onDragLayerStart(hit.id)
                    } else {
                      activeDragLayerId = null
                      dragMode = CanvasDragMode.NONE
                    }
                  } else {
                    activeDragLayerId = null
                    dragMode = CanvasDragMode.NONE
                  }
                },
                onDragEnd = {
                  activeDragLayerId = null
                  dragMode = CanvasDragMode.NONE
                },
                onDragCancel = {
                  activeDragLayerId = null
                  dragMode = CanvasDragMode.NONE
                },
                onDrag = { change, dragAmount ->
                  if (latestPreviewOnly) {
                    if (viewportState.zoom > 1.02f) {
                      change.consume()
                      val boundX = stageWpx * (viewportState.zoom - 0.55f).coerceAtLeast(0.45f)
                      val boundY = stageHpx * (viewportState.zoom - 0.55f).coerceAtLeast(0.45f)
                      viewportState.pan =
                        Offset(
                          x = (viewportState.pan.x + dragAmount.x * viewportState.zoom).coerceIn(-boundX, boundX),
                          y = (viewportState.pan.y + dragAmount.y * viewportState.zoom).coerceIn(-boundY, boundY),
                        )
                    }
                    return@detectDragGestures
                  }
                  change.consume()
                  if (viewportState.isPanMode) {
                    val boundX = stageWpx * (viewportState.zoom - 0.6f).coerceAtLeast(0.4f)
                    val boundY = stageHpx * (viewportState.zoom - 0.6f).coerceAtLeast(0.4f)
                    viewportState.pan =
                      Offset(
                        x = (viewportState.pan.x + dragAmount.x * viewportState.zoom).coerceIn(-boundX, boundX),
                        y = (viewportState.pan.y + dragAmount.y * viewportState.zoom).coerceIn(-boundY, boundY),
                      )
                    return@detectDragGestures
                  }

                  val targetId = activeDragLayerId ?: return@detectDragGestures
                  val targetLayer = latestProject.layers.firstOrNull { it.id == targetId } ?: return@detectDragGestures
                  pointerStagePos += dragAmount

                  when (dragMode) {
                    CanvasDragMode.MOVE -> {
                      val dxFrac = dragAmount.x / stageWpx.coerceAtLeast(1f)
                      val dyFrac = dragAmount.y / stageHpx.coerceAtLeast(1f)
                      if (onSetLayerPosition != null) {
                        rawXFrac = (rawXFrac + dxFrac).coerceIn(0.04f, 0.96f)
                        rawYFrac = (rawYFrac + dyFrac).coerceIn(0.04f, 0.96f)
                        val snappedX = if (abs(rawXFrac - 0.5f) <= 0.014f) 0.5f else rawXFrac
                        val snappedY = if (abs(rawYFrac - 0.5f) <= 0.014f) 0.5f else rawYFrac
                        onSetLayerPosition.invoke(targetId, snappedX, snappedY)
                      } else {
                        onDragLayerDelta(targetId, dxFrac, dyFrac)
                      }
                    }
                    CanvasDragMode.ROTATE -> {
                      val cx = targetLayer.xFraction * stageWpx
                      val cy = targetLayer.yFraction * stageHpx
                      var deg = (atan2(pointerStagePos.y - cy, pointerStagePos.x - cx) * (180.0 / PI) + 90.0).toFloat()
                      while (deg > 180f) deg -= 360f
                      while (deg < -180f) deg += 360f
                      val snappedDeg =
                        when {
                          abs(deg) <= 3.5f -> 0f
                          abs(deg - 90f) <= 3.5f -> 90f
                          abs(deg + 90f) <= 3.5f -> -90f
                          abs(deg - 180f) <= 3.5f -> 180f
                          abs(deg + 180f) <= 3.5f -> -180f
                          else -> deg
                        }
                      onDragLayerTransform?.invoke(targetId, targetLayer.scale, snappedDeg)
                    }
                    CanvasDragMode.RESIZE -> {
                      val cx = targetLayer.xFraction * stageWpx
                      val cy = targetLayer.yFraction * stageHpx
                      val curDist = hypot(pointerStagePos.x - cx, pointerStagePos.y - cy).coerceAtLeast(8f)
                      val nextScale = (resizeStartScale * (curDist / resizeStartDistPx)).coerceIn(0.3f, 3.0f)
                      onDragLayerTransform?.invoke(targetId, nextScale, targetLayer.rotationDeg)
                    }
                    CanvasDragMode.NONE -> Unit
                  }
                },
              )
            }
            .testTag(if (previewOnly) "creator_fullscreen_stage_canvas" else "creator_stage_canvas"),
      ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width.toInt().coerceAtLeast(1)
          val h = size.height.toInt().coerceAtLeast(1)
          val s = size.width / project.canvasRatio.widthPx.toFloat()

          drawIntoCanvas { composeCanvas ->
            val native = composeCanvas.nativeCanvas
            val bgBitmap = project.background.imageLocalPath?.let { bitmapCache[it] }
            val currentBgKey =
              "${project.background.imageLocalPath}|${(project.background.imageSharpness * 20f).roundToInt()}|${(project.background.imageBlurAmount * 20f).roundToInt()}"
            val cachedProcessedBg =
              processedBgEntry?.takeIf { it.first == currentBgKey && !it.second.isRecycled }?.second
            val bgForDraw =
              if (cachedProcessedBg != null) {
                project.background.copy(imageSharpness = 0f, imageBlurAmount = 0f)
              } else {
                project.background
              }
            DesignCanvasRenderer.drawBackground(
              context = context,
              canvas = native,
              bg = bgForDraw,
              width = w,
              height = h,
              cachedBitmap = cachedProcessedBg ?: bgBitmap,
              preProcessed = cachedProcessedBg != null,
            )

            DesignCanvasRenderer.drawTextureOverlay(
              canvas = native,
              texture = project.background.texturePattern,
              alpha = project.background.textureAlpha,
              width = w,
              height = h,
              s = s,
            )

            project.layers.forEach { layer ->
              if (!layer.isVisible) return@forEach
              val cx = layer.xFraction * size.width
              val cy = layer.yFraction * size.height
              native.withSave {
                translate(cx, cy)
                rotate(layer.rotationDeg)
                scale(layer.scale, layer.scale)
                when (layer) {
                  is ImageLayer -> {
                    val qSharp = (layer.sharpness * 20f).roundToInt()
                    val sharpKey = "${layer.localPath}|$qSharp"
                    val cachedSharp =
                      if (qSharp > 1) {
                        sharpenedLayerCache[layer.id]?.takeIf { it.first == sharpKey && !it.second.isRecycled }?.second
                      } else {
                        null
                      }
                    DesignCanvasRenderer.drawImageLayer(
                      canvas = native,
                      layer = layer,
                      canvasWidth = w,
                      s = s,
                      cachedBitmap = cachedSharp ?: bitmapCache[layer.localPath],
                      preSharpened = cachedSharp != null,
                    )
                  }
                  is OrnamentLayer -> {
                    DesignCanvasRenderer.drawOrnamentLayer(
                      context = context,
                      canvas = native,
                      layer = layer,
                      canvasWidth = w,
                      canvasHeight = h,
                      s = s,
                      cachedEmblem = emblemBitmap,
                    )
                  }
                  is TextLayer -> {
                    DesignCanvasRenderer.drawTextLayer(
                      context = context,
                      canvas = native,
                      layer = layer,
                      canvasWidth = w,
                      s = s,
                    )
                  }
                }
              }
            }

            if (project.showTopPakpakLogo) {
              DesignCanvasRenderer.drawTopLogoLockup(
                context = context,
                canvas = native,
                width = w,
                height = h,
                s = s,
                cachedEmblem = emblemBitmap,
              )
            }

            if (project.showBottomWatermark) {
              DesignCanvasRenderer.drawBottomWatermarkLockup(
                context = context,
                canvas = native,
                bg = project.background,
                width = w,
                height = h,
                s = s,
              )
            }
          }

          if (!previewOnly) {
            if (showGrid) {
              drawGridOverlay(size.width, size.height)
            }
            val selected = project.layers.firstOrNull { it.id == selectedLayerId && it.isVisible }
            if (selected != null) {
              drawSnapGuidesIfCentered(selected, size.width, size.height)
              drawSelectionOverlay(context, selected, size.width, size.height, stageScale)
            }
          }
        }
      }
    }
  }
}

@Composable
fun CreatorFullscreenPreviewDialog(
  project: DesignProject,
  isExporting: Boolean,
  exportFormat: ExportFormat = ExportFormat.PNG,
  onDismiss: () -> Unit,
  onExportPng: () -> Unit,
  onShare: () -> Unit,
) {
  val previewViewport = rememberCreatorViewportState()
  var showChrome by remember { mutableStateOf(true) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(Color(0xFF0C0A09))
          .testTag("creator_fullscreen_dialog"),
    ) {
      CreatorStageCanvas(
        project = project,
        selectedLayerId = null,
        onSelectLayer = {},
        onDragLayerStart = {},
        onDragLayerDelta = { _, _, _ -> },
        onDoubleTapLayer = {},
        viewportState = previewViewport,
        previewOnly = true,
        onPreviewSingleTap = { showChrome = !showChrome },
        modifier = Modifier.fillMaxSize(),
      )

      // Top immersive control bar
      AnimatedVisibility(
        visible = showChrome,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth(),
      ) {
        Surface(
          color = PakpakObsidian.copy(alpha = 0.82f),
          modifier = Modifier.fillMaxWidth().statusBarsPadding(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("creator_fullscreen_close_btn"),
            ) {
              Icon(Icons.Filled.Close, contentDescription = "Tutup Pratinjau", tint = PakpakIvory)
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
              Text(
                text = "Pratinjau Layar Penuh",
                style = MaterialTheme.typography.titleSmall,
                color = PakpakIvory,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "${project.canvasRatio.shortLabel} • ${(previewViewport.zoom * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = PakpakGoldBright,
                maxLines = 1,
              )
            }
            IconButton(
              onClick = { previewViewport.zoomOut() },
              modifier = Modifier.testTag("creator_fullscreen_zoom_out_btn"),
            ) {
              Icon(Icons.Filled.ZoomOut, contentDescription = "Perkecil", tint = PakpakIvory)
            }
            IconButton(
              onClick = { previewViewport.reset() },
              modifier = Modifier.testTag("creator_fullscreen_zoom_reset_btn"),
            ) {
              Icon(Icons.Filled.FitScreen, contentDescription = "Pas Layar", tint = PakpakIvory)
            }
            IconButton(
              onClick = { previewViewport.zoomIn() },
              modifier = Modifier.testTag("creator_fullscreen_zoom_in_btn"),
            ) {
              Icon(Icons.Filled.ZoomIn, contentDescription = "Perbesar", tint = PakpakIvory)
            }
          }
        }
      }

      // Bottom immersive action bar
      AnimatedVisibility(
        visible = showChrome,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
      ) {
        Surface(
          color = PakpakObsidian.copy(alpha = 0.88f),
          modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "Cubit untuk zoom • Ketuk 2x perbesar/pas • Ketuk 1x sembunyikan tombol",
              style = MaterialTheme.typography.labelSmall,
              color = PakpakIvory.copy(alpha = 0.78f),
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth(),
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = onDismiss,
                contentPadding = PaddingValues(horizontal = 10.dp),
                border = BorderStroke(1.dp, PakpakGoldBright.copy(alpha = 0.55f)),
                modifier = Modifier.height(48.dp).testTag("creator_fullscreen_edit_btn"),
              ) {
                Icon(Icons.Filled.Edit, contentDescription = null, tint = PakpakIvory, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Edit", color = PakpakIvory, maxLines = 1)
              }
              FilledTonalButton(
                onClick = onExportPng,
                enabled = !isExporting,
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("creator_fullscreen_export_btn"),
              ) {
                if (isExporting) {
                  CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                  Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                }
                Spacer(Modifier.width(5.dp))
                Text("Ekspor ${exportFormat.extension.uppercase()}", maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
              Button(
                onClick = onShare,
                enabled = !isExporting,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("creator_fullscreen_share_btn"),
              ) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text("Bagikan", maxLines = 1)
              }
            }
          }
        }
      }
    }
  }
}

private fun DrawScope.drawGridOverlay(stageW: Float, stageH: Float) {
  val lineColor = Color.White.copy(alpha = 0.28f)
  val strokeW = 1.dp.toPx()
  for (i in 1..2) {
    val x = stageW * (i / 3f)
    drawLine(lineColor, Offset(x, 0f), Offset(x, stageH), strokeWidth = strokeW)
    val y = stageH * (i / 3f)
    drawLine(lineColor, Offset(0f, y), Offset(stageW, y), strokeWidth = strokeW)
  }
}

private fun DrawScope.drawSnapGuidesIfCentered(
  layer: DesignLayer,
  stageW: Float,
  stageH: Float,
) {
  val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
  val guideColor = PakpakGoldBright.copy(alpha = 0.85f)
  if (abs(layer.xFraction - 0.5f) <= 0.015f) {
    drawLine(
      color = guideColor,
      start = Offset(stageW / 2f, 0f),
      end = Offset(stageW / 2f, stageH),
      strokeWidth = 1.4.dp.toPx(),
      pathEffect = dash,
    )
  }
  if (abs(layer.yFraction - 0.5f) <= 0.015f) {
    drawLine(
      color = guideColor,
      start = Offset(0f, stageH / 2f),
      end = Offset(stageW, stageH / 2f),
      strokeWidth = 1.4.dp.toPx(),
      pathEffect = dash,
    )
  }
}

private fun DrawScope.drawSelectionOverlay(
  context: Context,
  layer: DesignLayer,
  stageW: Float,
  stageH: Float,
  s: Float,
) {
  val localRect = computeScaledLayerRect(context, layer, stageW, stageH, s)
  val cx = layer.xFraction * stageW
  val cy = layer.yFraction * stageH
  val borderColor = if (layer.isLocked) Color(0xFFE57373) else PakpakGoldBright

  withTransform({
    translate(left = cx, top = cy)
    rotate(degrees = layer.rotationDeg, pivot = Offset.Zero)
  }) {
    val topLeft = Offset(localRect.left, localRect.top)
    val rectSize = Size(localRect.width(), localRect.height())
    drawRect(
      color = borderColor,
      topLeft = topLeft,
      size = rectSize,
      style =
        Stroke(
          width = 2.dp.toPx(),
          pathEffect = if (layer.isLocked) PathEffect.dashPathEffect(floatArrayOf(12f, 8f)) else null,
        ),
    )

    if (!layer.isLocked) {
      val rotCenterX = localRect.centerX()
      val rotStemY = localRect.top - 18.dp.toPx()
      drawLine(
        color = borderColor,
        start = Offset(rotCenterX, localRect.top),
        end = Offset(rotCenterX, rotStemY),
        strokeWidth = 1.5.dp.toPx(),
      )
      drawCircle(color = PakpakObsidian, radius = 5.5.dp.toPx(), center = Offset(rotCenterX, rotStemY))
      drawCircle(color = borderColor, radius = 3.8.dp.toPx(), center = Offset(rotCenterX, rotStemY))
    }

    val handleR = 4.8.dp.toPx()
    listOf(
      Offset(localRect.left, localRect.top),
      Offset(localRect.right, localRect.top),
      Offset(localRect.left, localRect.bottom),
      Offset(localRect.right, localRect.bottom),
    ).forEach { corner ->
      drawCircle(color = PakpakObsidian, radius = handleR + 1.5.dp.toPx(), center = corner)
      drawCircle(color = borderColor, radius = handleR, center = corner)
    }
  }
}

internal fun computeScaledLayerRect(
  context: Context,
  layer: DesignLayer,
  stageW: Float,
  stageH: Float,
  s: Float,
): RectF {
  val scaleFactor = layer.scale.coerceIn(0.3f, 3.0f)
  return when (layer) {
    is ImageLayer -> {
      val cropW = (layer.cropRight - layer.cropLeft).coerceIn(0.15f, 1f)
      val cropH = (layer.cropBottom - layer.cropTop).coerceIn(0.15f, 1f)
      val safeBaseAspect = if (layer.aspectRatio.isFinite()) layer.aspectRatio.coerceIn(0.1f, 10f) else 1f
      val cropAspect = (safeBaseAspect * (cropW / cropH)).coerceIn(0.25f, 4f)
      val w = stageW * layer.widthFraction * scaleFactor
      val h = (w / cropAspect).coerceAtLeast(36f)
      RectF(-w / 2f, -h / 2f, w / 2f, h / 2f)
    }
    is OrnamentLayer -> {
      val sz = min(stageW, stageH) * layer.sizeFraction.coerceIn(0.06f, 0.96f) * scaleFactor
      RectF(-sz / 2f, -sz / 2f, sz / 2f, sz / 2f)
    }
    is TextLayer -> {
      val unscaled =
        DesignCanvasRenderer.measureTextLayerBoxLocal(
          context = context,
          layer = layer,
          canvasWidth = stageW.toInt().coerceAtLeast(1),
          s = s,
        )
      RectF(
        unscaled.left * scaleFactor,
        unscaled.top * scaleFactor,
        unscaled.right * scaleFactor,
        unscaled.bottom * scaleFactor,
      )
    }
  }
}

private fun toLayerLocalPoint(
  layer: DesignLayer,
  stagePoint: Offset,
  stageW: Float,
  stageH: Float,
): Offset {
  val cx = layer.xFraction * stageW
  val cy = layer.yFraction * stageH
  val rad = -layer.rotationDeg * (PI / 180.0)
  val relX = stagePoint.x - cx
  val relY = stagePoint.y - cy
  return Offset(
    x = (relX * cos(rad) - relY * sin(rad)).toFloat(),
    y = (relX * sin(rad) + relY * cos(rad)).toFloat(),
  )
}

internal fun hitTestLayerHandle(
  context: Context,
  layer: DesignLayer,
  tap: Offset,
  stageW: Float,
  stageH: Float,
  stageScale: Float,
  stemLenPx: Float,
  tolerancePx: Float,
): CanvasDragMode {
  val localRect = computeScaledLayerRect(context, layer, stageW, stageH, stageScale)
  val localTap = toLayerLocalPoint(layer, tap, stageW, stageH)
  val rotHandle = Offset(localRect.centerX(), localRect.top - stemLenPx)
  if (hypot(localTap.x - rotHandle.x, localTap.y - rotHandle.y) <= tolerancePx) {
    return CanvasDragMode.ROTATE
  }
  val corners =
    listOf(
      Offset(localRect.left, localRect.top),
      Offset(localRect.right, localRect.top),
      Offset(localRect.left, localRect.bottom),
      Offset(localRect.right, localRect.bottom),
    )
  if (corners.any { c -> hypot(localTap.x - c.x, localTap.y - c.y) <= tolerancePx }) {
    return CanvasDragMode.RESIZE
  }
  return CanvasDragMode.NONE
}

internal fun hitTestTopLayer(
  context: Context,
  project: DesignProject,
  tap: Offset,
  stageW: Float,
  stageH: Float,
): DesignLayer? {
  val stageScale = stageW / project.canvasRatio.widthPx.toFloat()
  for (layer in project.layers.asReversed()) {
    if (!layer.isVisible) continue
    if (layer is OrnamentLayer && layer.element.category == OrnamentCategory.FRAME) {
      if (isPointOnFrameBorder(context, layer, tap, stageW, stageH, stageScale)) return layer
    } else if (isNearLayer(context, layer, tap, stageW, stageH, stageScale)) {
      return layer
    }
  }
  return null
}

internal fun isPointOnFrameBorder(
  context: Context,
  layer: OrnamentLayer,
  tap: Offset,
  stageW: Float,
  stageH: Float,
  stageScale: Float,
): Boolean {
  val rect = computeScaledLayerRect(context, layer, stageW, stageH, stageScale)
  val local = toLayerLocalPoint(layer, tap, stageW, stageH)
  val inOuter = local.x in (rect.left - 16f)..(rect.right + 16f) && local.y in (rect.top - 16f)..(rect.bottom + 16f)
  val inInner = abs(local.x) <= rect.width() * 0.39f && abs(local.y) <= rect.height() * 0.39f
  return inOuter && !inInner
}

internal fun isNearLayer(
  context: Context,
  layer: DesignLayer,
  tap: Offset,
  stageW: Float,
  stageH: Float,
  stageScale: Float,
): Boolean {
  val rect = computeScaledLayerRect(context, layer, stageW, stageH, stageScale)
  val local = toLayerLocalPoint(layer, tap, stageW, stageH)
  val pad = 26f
  return local.x in (rect.left - pad)..(rect.right + pad) &&
    local.y in (rect.top - pad)..(rect.bottom + pad)
}
