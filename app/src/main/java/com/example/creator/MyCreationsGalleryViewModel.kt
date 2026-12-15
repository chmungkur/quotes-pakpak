package com.example.creator

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MyCreationsUiState(
  val completedWorks: List<SavedDesignSummary> = emptyList(),
  val drafts: List<SavedDesignSummary> = emptyList(),
  val searchQuery: String = "",
  val isLoading: Boolean = true,
) {
  val filteredCompleted: List<SavedDesignSummary>
    get() =
      if (searchQuery.isBlank()) completedWorks
      else completedWorks.filter { it.title.contains(searchQuery.trim(), ignoreCase = true) }

  val filteredDrafts: List<SavedDesignSummary>
    get() =
      if (searchQuery.isBlank()) drafts
      else drafts.filter { it.title.contains(searchQuery.trim(), ignoreCase = true) }
}

class MyCreationsGalleryViewModel(
  private val repository: DesignProjectsRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow(MyCreationsUiState())
  val uiState: StateFlow<MyCreationsUiState> = _uiState.asStateFlow()

  private val _feedbackMessage = MutableStateFlow<String?>(null)
  val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

  init {
    refresh()
  }

  fun clearFeedback() {
    _feedbackMessage.value = null
  }

  fun setSearchQuery(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun refresh() {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true) }
      repository.cleanupOrphanedAssetsIfIdle(minAgeMs = 10 * 60_000L)
      val all = repository.listSavedProjects()
      _uiState.update {
        it.copy(
          completedWorks = all.filter { item -> item.status == ProjectStatus.COMPLETED },
          drafts = all.filter { item -> item.status == ProjectStatus.DRAFT },
          isLoading = false,
        )
      }
    }
  }

  suspend fun loadFullProject(projectId: String): DesignProject? = repository.loadProject(projectId)

  fun duplicateItem(projectId: String) {
    viewModelScope.launch {
      repository
        .duplicateProject(projectId)
        .onSuccess { copy ->
          refresh()
          _feedbackMessage.value = "Salinan \"${copy.title}\" berhasil dibuat"
        }
        .onFailure { err ->
          _feedbackMessage.value = "Gagal menduplikasi: ${err.message}"
        }
    }
  }

  fun deleteItem(summary: SavedDesignSummary) {
    viewModelScope.launch {
      repository
        .deleteProject(summary.id)
        .onSuccess {
          refresh()
          _feedbackMessage.value =
            if (summary.status == ProjectStatus.COMPLETED) {
              "Karya \"${summary.title}\" dihapus"
            } else {
              "Draft \"${summary.title}\" dihapus"
            }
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
          return MyCreationsGalleryViewModel(
            DesignProjectsRepository.getInstance(appContext.applicationContext)
          ) as T
        }
      }
  }
}
