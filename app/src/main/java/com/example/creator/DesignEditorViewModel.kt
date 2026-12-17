package com.example.creator

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class AutoSaveStatus {
  IDLE,
  SAVING,
  SAVED,
  ERROR,
}

data class DesignEditorUiState(
  val project: DesignProject = DesignProject(),
  val selectedLayerId: String? = project.layers.lastOrNull()?.id,
  val canUndo: Boolean = false,
  val canRedo: Boolean = false,
  val savedProjects: List<SavedDesignSummary> = emptyList(),
  val exportResolution: ExportResolution = ExportResolution.STANDARD,
  val exportFormat: ExportFormat = ExportFormat.PNG,
  val jpgQuality: Int = 95,
  val showGrid: Boolean = false,
  val isImportingImage: Boolean = false,
  val isSavingProject: Boolean = false,
  val autoSaveStatus: AutoSaveStatus = AutoSaveStatus.IDLE,
  val isDraftRecovered: Boolean = false,
) {
  val selectedLayer: DesignLayer?
    get() = selectedLayerId?.let { id -> project.layers.firstOrNull { it.id == id } }
}

class DesignEditorViewModel(
  private val repository: DesignProjectsRepository,
) : ViewModel() {

  private val history = DesignHistoryManager(DesignProject())

  private val _uiState = MutableStateFlow(DesignEditorUiState(project = history.current))
  val uiState: StateFlow<DesignEditorUiState> = _uiState.asStateFlow()

  private val _feedbackMessage = MutableStateFlow<String?>(null)
  val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

  private var sessionInitialized = false
  private var lastConsumedLaunchKey: String? = null
  @Volatile private var hasUserEditedSinceInit = false
  @Volatile private var hasPendingThumbnailUpdate = false
  private var sessionGeneration = 0L
  private var activeAsyncTaskJob: Job? = null
  private var autoSaveJob: Job? = null
  private val ioFlushScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val flushMutex = Mutex()

  init {
    refreshSavedProjects()
  }

  fun clearFeedback() {
    _feedbackMessage.value = null
  }

  fun dismissDraftRecoveredBanner() {
    _uiState.update { it.copy(isDraftRecovered = false) }
  }

  fun refreshSavedProjects() {
    viewModelScope.launch {
      val list = repository.listSavedProjects()
      _uiState.update { it.copy(savedProjects = list) }
    }
  }

  private fun cancelActiveAsyncWorkAndAdvanceSession(): Long {
    activeAsyncTaskJob?.cancel()
    activeAsyncTaskJob = null
    autoSaveJob?.cancel()
    autoSaveJob = null
    _uiState.update { it.copy(isImportingImage = false) }
    return ++sessionGeneration
  }

  fun loadInitialSession(
    projectId: String?,
    launchKey: String? = null,
  ) {
    if (!launchKey.isNullOrBlank() && launchKey == lastConsumedLaunchKey && sessionInitialized) {
      return
    }
    if (sessionInitialized && projectId == null && launchKey == null) {
      return
    }
    if (sessionInitialized && projectId != null && projectId == history.current.id && launchKey == null) {
      return
    }
    sessionInitialized = true
    if (!launchKey.isNullOrBlank()) {
      lastConsumedLaunchKey = launchKey
    }
    val gen = cancelActiveAsyncWorkAndAdvanceSession()
    hasUserEditedSinceInit = false
    hasPendingThumbnailUpdate = false

    val launchRequest = CreatorLaunchBridge.consume(launchKey)

    activeAsyncTaskJob =
      viewModelScope.launch {
        when (launchRequest) {
          is CreatorLaunchRequest.NewBlankCanvas -> {
            val clean = history.resetAll(DesignProject())
            publish(
              nextProject = clean,
              selectedId = null,
              autoSaveStatus = AutoSaveStatus.IDLE,
              isDraftRecovered = false,
            )
            repository.clearActiveDraftPointer()
          }

          is CreatorLaunchRequest.EditGalleryPhoto -> {
            _uiState.update { it.copy(isImportingImage = true) }
            try {
              val uri = launchRequest.uriString.toUri()
              repository
                .importPickedPhoto(uri)
                .onSuccess { imported ->
                  if (gen != sessionGeneration) return@onSuccess
                  val ratio =
                    when {
                      imported.aspectRatio >= 1.35f -> CanvasRatio.RATIO_16_9
                      imported.aspectRatio <= 0.72f -> CanvasRatio.RATIO_9_16
                      imported.aspectRatio < 0.92f -> CanvasRatio.RATIO_4_5
                      else -> CanvasRatio.RATIO_1_1
                    }
                  val photoLayer =
                    ImageLayer(
                      name = "Foto Utama",
                      localPath = imported.localPath,
                      aspectRatio = imported.aspectRatio,
                      widthFraction = 0.88f,
                      cornerRadiusFraction = 0f,
                    )
                  val proj =
                    DesignProject(
                      title = "Edit Foto Pakpak",
                      canvasRatio = ratio,
                      background = CanvasBackground(mode = BackgroundMode.SOLID, solidColorArgb = 0xFF14110F),
                      showTopPakpakLogo = false,
                      showBottomWatermark = false,
                      layers = listOf(photoLayer),
                    )
                  val clean = history.resetAll(proj)
                  hasUserEditedSinceInit = true
                  hasPendingThumbnailUpdate = true
                  publish(
                    nextProject = clean,
                    selectedId = photoLayer.id,
                    autoSaveStatus = AutoSaveStatus.IDLE,
                    isDraftRecovered = false,
                  )
                  scheduleAutoSave()
                }
                .onFailure { err ->
                  if (gen != sessionGeneration) return@onFailure
                  val clean = history.resetAll(DesignProject())
                  publish(nextProject = clean, selectedId = null, autoSaveStatus = AutoSaveStatus.IDLE, isDraftRecovered = false)
                  _feedbackMessage.value = err.message ?: "Gagal membuka foto galeri"
                }
            } finally {
              if (gen == sessionGeneration) {
                _uiState.update { it.copy(isImportingImage = false) }
              }
            }
          }

          is CreatorLaunchRequest.FromTemplateAndQuote -> {
            val built = DesignCanvasRenderer.fromTemplateAndQuote(launchRequest.template, launchRequest.quote)
            val clean = history.resetAll(built)
            val mainTextId = clean.layers.filterIsInstance<TextLayer>().firstOrNull { it.name == "Kutipan Utama" }?.id
            hasUserEditedSinceInit = true
            hasPendingThumbnailUpdate = true
            publish(
              nextProject = clean,
              selectedId = mainTextId ?: clean.layers.lastOrNull()?.id,
              autoSaveStatus = AutoSaveStatus.IDLE,
              isDraftRecovered = false,
            )
            scheduleAutoSave()
          }

          is CreatorLaunchRequest.FromPosterConfig -> {
            _uiState.update { it.copy(isImportingImage = true) }
            try {
              val customUri = launchRequest.config.customPhotoUri
              val importedPath =
                if (customUri != null) {
                  repository.importPickedPhoto(customUri).getOrNull()?.localPath
                } else {
                  null
                }
              if (gen != sessionGeneration) return@launch
              val built = DesignCanvasRenderer.fromPosterConfig(launchRequest.config, importedPath)
              val clean = history.resetAll(built)
              val mainTextId = clean.layers.filterIsInstance<TextLayer>().firstOrNull { it.name == "Kutipan Utama" }?.id
              hasUserEditedSinceInit = true
              hasPendingThumbnailUpdate = true
              publish(
                nextProject = clean,
                selectedId = mainTextId ?: clean.layers.lastOrNull()?.id,
                autoSaveStatus = AutoSaveStatus.IDLE,
                isDraftRecovered = false,
              )
              scheduleAutoSave()
            } finally {
              if (gen == sessionGeneration) {
                _uiState.update { it.copy(isImportingImage = false) }
              }
            }
          }

          null -> {
            when {
              !projectId.isNullOrBlank() -> {
                val loaded = repository.loadProject(projectId)
                if (gen != sessionGeneration) return@launch
                if (loaded != null) {
                  val clean = history.resetAll(loaded)
                  publish(
                    nextProject = clean,
                    selectedId = clean.layers.lastOrNull()?.id,
                    autoSaveStatus = AutoSaveStatus.SAVED,
                    isDraftRecovered = false,
                  )
                } else {
                  val clean = history.resetAll(DesignProject())
                  publish(
                    nextProject = clean,
                    selectedId = null,
                    autoSaveStatus = AutoSaveStatus.IDLE,
                    isDraftRecovered = false,
                  )
                  _feedbackMessage.value = "Karya yang dipilih tidak ditemukan"
                }
              }

              else -> {
                val recoverable = repository.loadRecoverableDraft()
                if (gen != sessionGeneration) return@launch
                if (recoverable != null && recoverable.layers.isNotEmpty()) {
                  val clean = history.resetAll(recoverable)
                  publish(
                    nextProject = clean,
                    selectedId = clean.layers.lastOrNull()?.id,
                    autoSaveStatus = AutoSaveStatus.SAVED,
                    isDraftRecovered = true,
                  )
                } else {
                  val clean = history.resetAll(DesignProject())
                  publish(
                    nextProject = clean,
                    selectedId = null,
                    autoSaveStatus = AutoSaveStatus.IDLE,
                    isDraftRecovered = false,
                  )
                }
              }
            }
          }
        }
        if (gen == sessionGeneration) {
          refreshSavedProjects()
        }
      }
  }

  fun selectLayer(layerId: String?) {
    _uiState.update { it.copy(selectedLayerId = layerId) }
  }

  fun setExportResolution(resolution: ExportResolution) {
    _uiState.update { it.copy(exportResolution = resolution) }
  }

  fun setExportFormat(format: ExportFormat) {
    _uiState.update { it.copy(exportFormat = format) }
  }

  fun setJpgQuality(quality: Int) {
    _uiState.update { it.copy(jpgQuality = quality.coerceIn(75, 100)) }
  }

  fun toggleGrid() {
    _uiState.update { it.copy(showGrid = !it.showGrid) }
  }

  private fun publish(
    nextProject: DesignProject,
    selectedId: String? = _uiState.value.selectedLayerId,
    autoSaveStatus: AutoSaveStatus = _uiState.value.autoSaveStatus,
    isDraftRecovered: Boolean = _uiState.value.isDraftRecovered,
  ) {
    _uiState.update { state ->
      val clampedSelected =
        selectedId?.takeIf { id -> nextProject.layers.any { it.id == id } }
      state.copy(
        project = nextProject,
        selectedLayerId = clampedSelected,
        canUndo = history.canUndo,
        canRedo = history.canRedo,
        autoSaveStatus = autoSaveStatus,
        isDraftRecovered = isDraftRecovered,
      )
    }
  }

  fun beginContinuousEdit() {
    history.pushUndoSnapshot()
    _uiState.update {
      it.copy(
        canUndo = history.canUndo,
        canRedo = history.canRedo,
      )
    }
  }

  fun commitProjectChange(
    recordUndo: Boolean = true,
    nextSelectedId: String? = _uiState.value.selectedLayerId,
    transform: (DesignProject) -> DesignProject,
  ) {
    hasUserEditedSinceInit = true
    hasPendingThumbnailUpdate = true
    val updated = history.commit(transform(history.current), recordUndo = recordUndo)
    publish(updated, nextSelectedId)
    scheduleAutoSave()
  }

  private fun scheduleAutoSave() {
    if (!hasUserEditedSinceInit) return
    val targetGen = sessionGeneration
    autoSaveJob?.cancel()
    _uiState.update { it.copy(autoSaveStatus = AutoSaveStatus.SAVING) }
    autoSaveJob =
      viewModelScope.launch {
        delay(650)
        if (targetGen == sessionGeneration) {
          performAutoSaveSnapshot(history.current, targetGen)
        }
      }
  }

  private suspend fun performAutoSaveSnapshot(snapshot: DesignProject, expectedGen: Long) {
    val shouldGenerateThumb = snapshot.thumbnailPath == null || hasPendingThumbnailUpdate
    val result =
      repository.saveProject(
        project = snapshot,
        generateThumbnail = shouldGenerateThumb,
        updateActiveDraftPointer = snapshot.status == ProjectStatus.DRAFT,
      )
    if (expectedGen != sessionGeneration) return
    result
      .onSuccess { saved ->
        hasPendingThumbnailUpdate = false
        if (history.current.id == saved.id) {
          val synced =
            history.current.copy(
              updatedAtMs = saved.updatedAtMs,
              thumbnailPath = saved.thumbnailPath,
            )
          history.replaceWithoutHistory(synced)
          _uiState.update {
            it.copy(
              project = synced,
              autoSaveStatus = AutoSaveStatus.SAVED,
            )
          }
        } else {
          _uiState.update { it.copy(autoSaveStatus = AutoSaveStatus.SAVED) }
        }
        refreshSavedProjects()
      }
      .onFailure { err ->
        if (BuildConfig.DEBUG) {
          Log.w("DesignEditorVM", "Auto-save failed", err)
        }
        _uiState.update { it.copy(autoSaveStatus = AutoSaveStatus.ERROR) }
      }
  }

  fun flushAutoSave(cleanupOrphansAfterFlush: Boolean = false) {
    val pending =
      hasUserEditedSinceInit &&
        (autoSaveJob?.isActive == true ||
          _uiState.value.autoSaveStatus == AutoSaveStatus.SAVING ||
          hasPendingThumbnailUpdate)
    autoSaveJob?.cancel()
    if (!pending && !cleanupOrphansAfterFlush) return
    val snapshot = history.current
    ioFlushScope.launch {
      flushMutex.withLock {
        if (pending) {
          repository
            .saveProject(
              project = snapshot,
              generateThumbnail = true,
              updateActiveDraftPointer = snapshot.status == ProjectStatus.DRAFT,
            )
            .onSuccess { hasPendingThumbnailUpdate = false }
            .onFailure { err ->
              if (BuildConfig.DEBUG) {
                Log.w("DesignEditorVM", "Flush auto-save failed", err)
              }
            }
        }
        if (cleanupOrphansAfterFlush) {
          repository.cleanupOrphanedAssetsIfIdle(minAgeMs = 0L)
        }
      }
    }
  }

  override fun onCleared() {
    flushAutoSave(cleanupOrphansAfterFlush = true)
    super.onCleared()
  }

  fun undo() {
    val prev = history.undo() ?: return
    hasUserEditedSinceInit = true
    hasPendingThumbnailUpdate = true
    publish(prev)
    scheduleAutoSave()
  }

  fun redo() {
    val next = history.redo() ?: return
    hasUserEditedSinceInit = true
    hasPendingThumbnailUpdate = true
    publish(next)
    scheduleAutoSave()
  }

  fun resetDesign() {
    cancelActiveAsyncWorkAndAdvanceSession()
    val current = history.current
    val fresh =
      history.resetAll(
        DesignProject(
          id = current.id,
          title = current.title,
          status = current.status,
          createdAtMs = current.createdAtMs,
          canvasRatio = current.canvasRatio,
        )
      )
    hasUserEditedSinceInit = true
    hasPendingThumbnailUpdate = true
    publish(fresh, selectedId = null, isDraftRecovered = false)
    scheduleAutoSave()
    _feedbackMessage.value = "Kanvas dikembalikan bersih"
  }

  fun startNewBlankDesign() {
    val gen = cancelActiveAsyncWorkAndAdvanceSession()
    hasUserEditedSinceInit = false
    hasPendingThumbnailUpdate = false
    val fresh = history.resetAll(DesignProject(canvasRatio = history.current.canvasRatio))
    publish(
      nextProject = fresh,
      selectedId = null,
      autoSaveStatus = AutoSaveStatus.IDLE,
      isDraftRecovered = false,
    )
    viewModelScope.launch {
      repository.clearActiveDraftPointer()
      if (gen == sessionGeneration) {
        refreshSavedProjects()
      }
    }
    _feedbackMessage.value = "Kanvas baru kosong siap dikreasikan"
  }

  fun applyColorCombination(combo: ColorComboPreset) {
    commitProjectChange(recordUndo = true) { proj ->
      var textIdx = 0
      val updatedLayers =
        proj.layers.map { layer ->
          when (layer) {
            is TextLayer -> {
              val useAccent = textIdx > 0
              textIdx++
              layer.copy(colorArgb = if (useAccent) combo.accentColorArgb else combo.textColorArgb)
            }
            is OrnamentLayer ->
              if (layer.element == PakpakOrnamentElement.LOGO_QUOTES_PAKPAK) {
                layer
              } else {
                layer.copy(
                  primaryColorArgb = combo.accentColorArgb,
                  secondaryColorArgb = combo.textColorArgb,
                )
              }
            else -> layer
          }
        }
      proj.copy(
        background =
          proj.background.copy(
            mode = BackgroundMode.GRADIENT,
            solidColorArgb = combo.bgStartArgb,
            gradientStartArgb = combo.bgStartArgb,
            gradientEndArgb = combo.bgEndArgb,
          ),
        layers = updatedLayers,
      )
    }
  }

  fun addTextLayer(initialText: String = "Teks Baru Anda") {
    val bg = history.current.background
    val isDarkBg =
      bg.mode == BackgroundMode.IMAGE ||
        (bg.mode == BackgroundMode.GRADIENT && android.graphics.Color.luminance(bg.gradientStartArgb.toInt()) < 0.45f) ||
        (bg.mode == BackgroundMode.SOLID && android.graphics.Color.luminance(bg.solidColorArgb.toInt()) < 0.45f)
    val defaultTextColor = if (isDarkBg) 0xFFFAF6EE else 0xFF1C1714

    val newLayer =
      TextLayer(
        name = "Teks ${history.current.layers.count { it is TextLayer } + 1}",
        text = initialText,
        xFraction = 0.5f,
        yFraction = 0.45f,
        fontSizeSp = 40f,
        colorArgb = defaultTextColor,
      )
    commitProjectChange(recordUndo = true, nextSelectedId = newLayer.id) { proj ->
      DesignProjectOps.addLayer(proj, newLayer)
    }
  }

  fun addOrnamentLayer(element: PakpakOrnamentElement) {
    val newLayer =
      OrnamentLayer(
        name = element.label,
        element = element,
        xFraction = 0.5f,
        yFraction = if (element.category == OrnamentCategory.FRAME) 0.5f else 0.36f,
        sizeFraction = if (element.category == OrnamentCategory.FRAME) 0.90f else 0.24f,
        primaryColorArgb = element.defaultPrimaryColor,
        secondaryColorArgb = element.defaultSecondaryColor,
      )
    commitProjectChange(recordUndo = true, nextSelectedId = newLayer.id) { proj ->
      DesignProjectOps.addLayer(proj, newLayer)
    }
  }

  fun importPhotoAsLayer(uri: Uri) {
    val gen = sessionGeneration
    activeAsyncTaskJob?.cancel()
    activeAsyncTaskJob =
      viewModelScope.launch {
        _uiState.update { it.copy(isImportingImage = true) }
        try {
          repository
            .importPickedPhoto(uri)
            .onSuccess { imported ->
              if (gen != sessionGeneration) return@onSuccess
              val newLayer =
                ImageLayer(
                  name = "Foto ${history.current.layers.count { it is ImageLayer } + 1}",
                  localPath = imported.localPath,
                  aspectRatio = imported.aspectRatio,
                )
              commitProjectChange(recordUndo = true, nextSelectedId = newLayer.id) { proj ->
                DesignProjectOps.addLayer(proj, newLayer)
              }
              _feedbackMessage.value = "Foto berhasil ditambahkan ke kanvas"
            }
            .onFailure { err ->
              if (gen != sessionGeneration) return@onFailure
              _feedbackMessage.value = err.message ?: "Gagal menambahkan foto dari galeri"
            }
        } finally {
          if (gen == sessionGeneration) {
            _uiState.update { it.copy(isImportingImage = false) }
          }
        }
      }
  }

  fun replaceSelectedImage(uri: Uri) {
    val targetId = _uiState.value.selectedLayerId ?: return
    val gen = sessionGeneration
    activeAsyncTaskJob?.cancel()
    activeAsyncTaskJob =
      viewModelScope.launch {
        _uiState.update { it.copy(isImportingImage = true) }
        try {
          repository
            .importPickedPhoto(uri)
            .onSuccess { imported ->
              if (gen != sessionGeneration) return@onSuccess
              commitProjectChange(recordUndo = true, nextSelectedId = targetId) { proj ->
                DesignProjectOps.updateLayer(proj, targetId) { existing ->
                  if (existing is ImageLayer) {
                    existing.copy(
                      localPath = imported.localPath,
                      aspectRatio = imported.aspectRatio,
                      cropLeft = 0f,
                      cropTop = 0f,
                      cropRight = 1f,
                      cropBottom = 1f,
                      cropPreset = CropAspectPreset.FREE,
                    )
                  } else {
                    existing
                  }
                }
              }
              _feedbackMessage.value = "Foto objek diperbarui"
            }
            .onFailure { err ->
              if (gen != sessionGeneration) return@onFailure
              _feedbackMessage.value = err.message ?: "Gagal mengganti foto"
            }
        } finally {
          if (gen == sessionGeneration) {
            _uiState.update { it.copy(isImportingImage = false) }
          }
        }
      }
  }

  fun setGalleryImageAsBackground(uri: Uri) {
    val gen = sessionGeneration
    activeAsyncTaskJob?.cancel()
    activeAsyncTaskJob =
      viewModelScope.launch {
        _uiState.update { it.copy(isImportingImage = true) }
        try {
          repository
            .importPickedPhoto(uri)
            .onSuccess { imported ->
              if (gen != sessionGeneration) return@onSuccess
              commitProjectChange(recordUndo = true) { proj ->
                proj.copy(
                  background =
                    proj.background.copy(
                      mode = BackgroundMode.IMAGE,
                      imageLocalPath = imported.localPath,
                      imageDimmerAlpha = proj.background.imageDimmerAlpha.coerceAtLeast(0.22f),
                    )
                )
              }
              _feedbackMessage.value = "Foto latar berhasil dipasang"
            }
            .onFailure { err ->
              if (gen != sessionGeneration) return@onFailure
              _feedbackMessage.value = err.message ?: "Gagal memuat foto latar"
            }
        } finally {
          if (gen == sessionGeneration) {
            _uiState.update { it.copy(isImportingImage = false) }
          }
        }
      }
  }

  fun renameLayer(layerId: String, newName: String) {
    commitProjectChange(recordUndo = true, nextSelectedId = layerId) {
      DesignProjectOps.renameLayer(it, layerId, newName)
    }
  }

  fun alignSelectedLayer(
    horizontal: LayerHorizontalAlign? = null,
    vertical: LayerVerticalAlign? = null,
  ) {
    val id = _uiState.value.selectedLayerId ?: return
    commitProjectChange(recordUndo = true, nextSelectedId = id) {
      DesignProjectOps.alignLayer(it, id, horizontal, vertical)
    }
  }

  fun applyCropPresetToSelected(preset: CropAspectPreset) {
    val id = _uiState.value.selectedLayerId ?: return
    commitProjectChange(recordUndo = true, nextSelectedId = id) { proj ->
      DesignProjectOps.updateLayer(proj, id) { layer ->
        if (layer is ImageLayer) DesignProjectOps.applyCropPreset(layer, preset) else layer
      }
    }
  }

  fun rotateSelected90Deg() {
    val id = _uiState.value.selectedLayerId ?: return
    commitProjectChange(recordUndo = true, nextSelectedId = id) { proj ->
      DesignProjectOps.updateLayer(proj, id) { layer ->
        var nextDeg = (layer.rotationDeg + 90f) % 360f
        if (nextDeg > 180f) nextDeg -= 360f
        layer.copyTransform(rotationDeg = nextDeg)
      }
    }
  }

  fun flipSelectedHorizontal() {
    val id = _uiState.value.selectedLayerId ?: return
    commitProjectChange(recordUndo = true, nextSelectedId = id) { proj ->
      DesignProjectOps.updateLayer(proj, id) { layer ->
        if (layer is ImageLayer) layer.copy(flipHorizontal = !layer.flipHorizontal) else layer
      }
    }
  }

  fun flipSelectedVertical() {
    val id = _uiState.value.selectedLayerId ?: return
    commitProjectChange(recordUndo = true, nextSelectedId = id) { proj ->
      DesignProjectOps.updateLayer(proj, id) { layer ->
        if (layer is ImageLayer) layer.copy(flipVertical = !layer.flipVertical) else layer
      }
    }
  }

  fun bringSelectedForward() {
    val id = _uiState.value.selectedLayerId ?: return
    commitProjectChange(recordUndo = true, nextSelectedId = id) { DesignProjectOps.bringForward(it, id) }
  }

  fun sendSelectedBackward() {
    val id = _uiState.value.selectedLayerId ?: return
    commitProjectChange(recordUndo = true, nextSelectedId = id) { DesignProjectOps.sendBackward(it, id) }
  }

  fun duplicateSelectedLayer() {
    val id = _uiState.value.selectedLayerId ?: return
    val (updated, dupId) = DesignProjectOps.duplicateLayer(history.current, id)
    if (dupId != null) {
      hasUserEditedSinceInit = true
      hasPendingThumbnailUpdate = true
      val committed = history.commit(updated, recordUndo = true)
      publish(committed, dupId)
      scheduleAutoSave()
    }
  }

  fun deleteSelectedLayer() {
    val id = _uiState.value.selectedLayerId ?: return
    commitProjectChange(recordUndo = true, nextSelectedId = null) { DesignProjectOps.deleteLayer(it, id) }
  }

  fun toggleLayerLock(layerId: String) {
    commitProjectChange(recordUndo = true) { DesignProjectOps.toggleLock(it, layerId) }
  }

  fun toggleLayerVisibility(layerId: String) {
    commitProjectChange(recordUndo = true) { DesignProjectOps.toggleVisibility(it, layerId) }
  }

  fun saveCurrentProject(title: String, targetStatus: ProjectStatus = ProjectStatus.COMPLETED) {
    val trimmedTitle = title.trim().ifBlank { "Karya Pakpak" }
    val gen = sessionGeneration
    autoSaveJob?.cancel()
    viewModelScope.launch {
      _uiState.update {
        it.copy(
          isSavingProject = true,
          autoSaveStatus = AutoSaveStatus.SAVING,
        )
      }
      try {
        val projectToSave =
          history.current.copy(
            title = trimmedTitle,
            status = targetStatus,
            updatedAtMs = System.currentTimeMillis(),
          )
        repository
          .saveProject(
            project = projectToSave,
            generateThumbnail = true,
            updateActiveDraftPointer = targetStatus == ProjectStatus.DRAFT,
          )
          .onSuccess { saved ->
            if (gen != sessionGeneration) return@onSuccess
            history.replaceWithoutHistory(saved)
            hasUserEditedSinceInit = false
            hasPendingThumbnailUpdate = false
            publish(
              nextProject = saved,
              autoSaveStatus = AutoSaveStatus.SAVED,
              isDraftRecovered = false,
            )
            refreshSavedProjects()
            _feedbackMessage.value =
              if (targetStatus == ProjectStatus.COMPLETED) {
                "Karya \"$trimmedTitle\" disimpan ke Galeri Karya Saya"
              } else {
                "Draft \"$trimmedTitle\" disimpan luring"
              }
          }
          .onFailure { err ->
            if (gen != sessionGeneration) return@onFailure
            _uiState.update { it.copy(autoSaveStatus = AutoSaveStatus.ERROR) }
            _feedbackMessage.value = "Gagal menyimpan: ${err.message}"
          }
      } finally {
        _uiState.update { it.copy(isSavingProject = false) }
      }
    }
  }

  fun openSavedProject(projectId: String) {
    val gen = cancelActiveAsyncWorkAndAdvanceSession()
    hasUserEditedSinceInit = false
    hasPendingThumbnailUpdate = false
    activeAsyncTaskJob =
      viewModelScope.launch {
        val loaded = repository.loadProject(projectId)
        if (gen != sessionGeneration) return@launch
        if (loaded != null) {
          val clean = history.resetAll(loaded)
          publish(
            nextProject = clean,
            selectedId = clean.layers.lastOrNull()?.id,
            autoSaveStatus = AutoSaveStatus.SAVED,
            isDraftRecovered = false,
          )
          _feedbackMessage.value = "Karya \"${clean.title}\" dibuka"
        } else {
          _feedbackMessage.value = "Karya tidak ditemukan"
        }
      }
  }

  fun duplicateSavedProject(projectId: String) {
    viewModelScope.launch {
      repository
        .duplicateProject(projectId)
        .onSuccess { copy ->
          refreshSavedProjects()
          _feedbackMessage.value = "Salinan \"${copy.title}\" dibuat"
        }
        .onFailure { err ->
          _feedbackMessage.value = "Gagal menduplikasi: ${err.message}"
        }
    }
  }

  fun deleteSavedProject(projectId: String) {
    viewModelScope.launch {
      repository
        .deleteProject(projectId)
        .onSuccess {
          refreshSavedProjects()
          _feedbackMessage.value = "Karya tersimpan dihapus"
        }
        .onFailure { err ->
          _feedbackMessage.value = "Gagal menghapus: ${err.message}"
        }
    }
  }

  companion object {
    fun factory(appContext: Context): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return DesignEditorViewModel(
            DesignProjectsRepository.getInstance(appContext.applicationContext)
          ) as T
        }
      }
  }
}
