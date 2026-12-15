package com.example.creator

enum class LayerHorizontalAlign {
  LEFT,
  CENTER,
  RIGHT,
}

enum class LayerVerticalAlign {
  TOP,
  CENTER,
  BOTTOM,
}

/**
 * Immutable undo/redo history + layer Z-order, alignment, crop & transform operations for [DesignProject].
 */
class DesignHistoryManager(
  initialProject: DesignProject = DesignProject(),
  private val maxHistory: Int = 40,
) {
  private val undoStack = ArrayDeque<DesignProject>()
  private val redoStack = ArrayDeque<DesignProject>()

  var current: DesignProject = initialProject
    private set

  val canUndo: Boolean
    get() = undoStack.isNotEmpty()

  val canRedo: Boolean
    get() = redoStack.isNotEmpty()

  fun commit(nextProject: DesignProject, recordUndo: Boolean = true): DesignProject {
    if (nextProject == current) return current
    if (recordUndo) {
      undoStack.addLast(current)
      while (undoStack.size > maxHistory) {
        undoStack.removeFirst()
      }
      redoStack.clear()
    }
    current = nextProject.copy(updatedAtMs = System.currentTimeMillis())
    return current
  }

  fun pushUndoSnapshot() {
    undoStack.addLast(current)
    while (undoStack.size > maxHistory) {
      undoStack.removeFirst()
    }
    redoStack.clear()
  }

  fun replaceWithoutHistory(project: DesignProject): DesignProject {
    current = project
    return current
  }

  fun resetAll(freshProject: DesignProject = DesignProject()): DesignProject {
    undoStack.clear()
    redoStack.clear()
    current = freshProject
    return current
  }

  fun undo(): DesignProject? {
    if (undoStack.isEmpty()) return null
    redoStack.addLast(current)
    current = undoStack.removeLast()
    return current
  }

  fun redo(): DesignProject? {
    if (redoStack.isEmpty()) return null
    undoStack.addLast(current)
    current = redoStack.removeLast()
    return current
  }
}

object DesignProjectOps {

  fun addLayer(project: DesignProject, layer: DesignLayer): DesignProject =
    project.copy(layers = project.layers + layer)

  fun updateLayer(project: DesignProject, layerId: String, transform: (DesignLayer) -> DesignLayer): DesignProject {
    var changed = false
    val updated =
      project.layers.map { existing ->
        if (existing.id == layerId) {
          changed = true
          transform(existing)
        } else {
          existing
        }
      }
    return if (changed) project.copy(layers = updated) else project
  }

  fun renameLayer(project: DesignProject, layerId: String, newName: String): DesignProject {
    val trimmed = newName.trim().take(48)
    if (trimmed.isEmpty()) return project
    return updateLayer(project, layerId) { it.copyTransform(name = trimmed) }
  }

  fun alignLayer(
    project: DesignProject,
    layerId: String,
    horizontal: LayerHorizontalAlign? = null,
    vertical: LayerVerticalAlign? = null,
  ): DesignProject =
    updateLayer(project, layerId) { layer ->
      val nextX =
        when (horizontal) {
          LayerHorizontalAlign.LEFT -> 0.22f
          LayerHorizontalAlign.CENTER -> 0.5f
          LayerHorizontalAlign.RIGHT -> 0.78f
          null -> layer.xFraction
        }
      val nextY =
        when (vertical) {
          LayerVerticalAlign.TOP -> 0.20f
          LayerVerticalAlign.CENTER -> 0.5f
          LayerVerticalAlign.BOTTOM -> 0.80f
          null -> layer.yFraction
        }
      layer.copyTransform(xFraction = nextX, yFraction = nextY)
    }

  fun applyCropPreset(layer: ImageLayer, preset: CropAspectPreset): ImageLayer {
    val targetRatio = preset.targetAspectRatio
    if (targetRatio == null) {
      return layer.copy(
        cropPreset = CropAspectPreset.FREE,
        cropLeft = 0f,
        cropTop = 0f,
        cropRight = 1f,
        cropBottom = 1f,
      )
    }
    val nativeAspect = layer.aspectRatio.coerceIn(0.25f, 4f)
    return if (nativeAspect > targetRatio) {
      val keptWidthFrac = (targetRatio / nativeAspect).coerceIn(0.2f, 1f)
      val trimEachSide = ((1f - keptWidthFrac) / 2f).coerceIn(0f, 0.40f)
      layer.copy(
        cropPreset = preset,
        cropLeft = trimEachSide,
        cropRight = 1f - trimEachSide,
        cropTop = 0f,
        cropBottom = 1f,
      )
    } else {
      val keptHeightFrac = (nativeAspect / targetRatio).coerceIn(0.2f, 1f)
      val trimEachSide = ((1f - keptHeightFrac) / 2f).coerceIn(0f, 0.40f)
      layer.copy(
        cropPreset = preset,
        cropLeft = 0f,
        cropRight = 1f,
        cropTop = trimEachSide,
        cropBottom = 1f - trimEachSide,
      )
    }
  }

  fun bringForward(project: DesignProject, layerId: String): DesignProject {
    val idx = project.layers.indexOfFirst { it.id == layerId }
    if (idx < 0 || idx >= project.layers.lastIndex) return project
    val mutable = project.layers.toMutableList()
    val item = mutable.removeAt(idx)
    mutable.add(idx + 1, item)
    return project.copy(layers = mutable)
  }

  fun sendBackward(project: DesignProject, layerId: String): DesignProject {
    val idx = project.layers.indexOfFirst { it.id == layerId }
    if (idx <= 0) return project
    val mutable = project.layers.toMutableList()
    val item = mutable.removeAt(idx)
    mutable.add(idx - 1, item)
    return project.copy(layers = mutable)
  }

  fun duplicateLayer(project: DesignProject, layerId: String): Pair<DesignProject, String?> {
    val idx = project.layers.indexOfFirst { it.id == layerId }
    if (idx < 0) return project to null
    val copy = project.layers[idx].duplicateWithNewId()
    val mutable = project.layers.toMutableList()
    mutable.add(idx + 1, copy)
    return project.copy(layers = mutable) to copy.id
  }

  fun deleteLayer(project: DesignProject, layerId: String): DesignProject {
    val filtered = project.layers.filterNot { it.id == layerId }
    return if (filtered.size == project.layers.size) project else project.copy(layers = filtered)
  }

  fun toggleLock(project: DesignProject, layerId: String): DesignProject =
    updateLayer(project, layerId) { it.copyTransform(isLocked = !it.isLocked) }

  fun toggleVisibility(project: DesignProject, layerId: String): DesignProject =
    updateLayer(project, layerId) { it.copyTransform(isVisible = !it.isVisible) }
}
