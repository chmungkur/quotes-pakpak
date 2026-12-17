package com.example.ui.screens

import android.graphics.Bitmap
import android.util.LruCache
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.creator.DesignCanvasRenderer
import com.example.util.BitmapMemoryCache
import com.example.creator.MyCreationsGalleryViewModel
import com.example.creator.ProjectStatus
import com.example.creator.SavedDesignSummary
import com.example.creator.TextLayer
import com.example.poster.PosterBitmapRenderer
import com.example.ui.components.AnimatedActionIconButton
import com.example.ui.components.PakpakOlesBorder
import com.example.ui.components.rememberReduceMotion
import com.example.ui.theme.PakpakCrimson
import com.example.ui.theme.PakpakGoldBright
import com.example.ui.theme.PakpakIvory
import com.example.ui.theme.PakpakObsidian
import com.example.ui.theme.StatusPendingAmberDark
import com.example.ui.theme.StatusVerifiedGreenDark
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyCreationsGalleryScreen(
  onOpenNewCreator: () -> Unit,
  onEditProject: (String) -> Unit,
  onBack: () -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val reduceMotion = rememberReduceMotion()

  val galleryViewModel: MyCreationsGalleryViewModel =
    viewModel(factory = MyCreationsGalleryViewModel.factory(context.applicationContext))
  val uiState by galleryViewModel.uiState.collectAsStateWithLifecycle()
  val feedback by galleryViewModel.feedbackMessage.collectAsStateWithLifecycle()

  LaunchedEffect(Unit) {
    galleryViewModel.refresh()
  }

  LaunchedEffect(feedback) {
    val msg = feedback ?: return@LaunchedEffect
    onShowMessage(msg)
    galleryViewModel.clearFeedback()
  }

  var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Karya Saya, 1 = Draft Saya
  var pendingDeleteTarget by remember { mutableStateOf<SavedDesignSummary?>(null) }
  var previewSummary by remember { mutableStateOf<SavedDesignSummary?>(null) }
  var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
  var pendingBitmapForSaf by remember { mutableStateOf<Bitmap?>(null) }
  var isBusyExport by remember { mutableStateOf(false) }
  val thumbnailCache = BitmapMemoryCache.thumbnailCache

  LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
    previewBitmap = null
  }

  DisposableEffect(Unit) {
    onDispose {
      pendingBitmapForSaf?.let { bmp ->
        if (!bmp.isRecycled) bmp.recycle()
      }
      pendingBitmapForSaf = null
      previewBitmap = null
    }
  }

  fun closePreview() {
    previewBitmap = null
    previewSummary = null
  }

  fun openPreviewFor(summary: SavedDesignSummary) {
    previewSummary = summary
    previewBitmap = null
    scope.launch {
      val fullProj = galleryViewModel.loadFullProject(summary.id)
      if (fullProj != null) {
        val rendered =
          withContext(Dispatchers.IO) {
            DesignCanvasRenderer.renderProjectBitmap(context, fullProj, requestedScale = 0.75f)
          }
        if (previewSummary?.id == summary.id) {
          previewBitmap = rendered
        } else if (!rendered.isRecycled) {
          rendered.recycle()
        }
      }
    }
  }

  fun shareWork(summary: SavedDesignSummary) {
    if (isBusyExport) return
    isBusyExport = true
    scope.launch {
      try {
        val fullProj = galleryViewModel.loadFullProject(summary.id)
        if (fullProj == null) {
          onShowMessage("Data karya tidak ditemukan.")
          return@launch
        }
        val shareRes =
          withContext(Dispatchers.IO) {
            val bmp = DesignCanvasRenderer.renderProjectBitmap(context, fullProj, requestedScale = 1.0f)
            try {
              val caption =
                fullProj.layers.filterIsInstance<TextLayer>().firstOrNull()?.text?.take(140)
                  ?: summary.title
              PosterBitmapRenderer.sharePosterBitmap(context, bmp, "$caption — QUOTES PAKPAK")
            } finally {
              if (!bmp.isRecycled) bmp.recycle()
            }
          }
        shareRes.onFailure {
          onShowMessage("Tidak ada aplikasi berbagi yang tersedia.")
        }
      } catch (e: Exception) {
        onShowMessage("Gagal merender karya: ${e.message ?: "memori tidak cukup"}")
      } finally {
        isBusyExport = false
      }
    }
  }

  val safCreateDocLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
      val bmp = pendingBitmapForSaf
      pendingBitmapForSaf = null
      if (uri != null && bmp != null) {
        scope.launch {
          val writeResult =
            withContext(Dispatchers.IO) {
              runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                  bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
                } ?: throw IllegalStateException("Tidak dapat membuka lokasi berkas.")
              }.also {
                if (!bmp.isRecycled) bmp.recycle()
              }
            }
          writeResult
            .onSuccess { onShowMessage("Karya berhasil disimpan!") }
            .onFailure { onShowMessage("Gagal menyimpan karya: ${it.message}") }
        }
      } else {
        bmp?.let { if (!it.isRecycled) it.recycle() }
      }
    }

  fun saveWorkToPhoneGallery(summary: SavedDesignSummary) {
    if (isBusyExport) return
    isBusyExport = true
    scope.launch {
      try {
        val fullProj = galleryViewModel.loadFullProject(summary.id)
        if (fullProj == null) {
          onShowMessage("Data karya tidak ditemukan.")
          return@launch
        }
        val (saveRes, bmp) =
          withContext(Dispatchers.IO) {
            val rendered = DesignCanvasRenderer.renderProjectBitmap(context, fullProj, requestedScale = 1.0f)
            val saved = PosterBitmapRenderer.savePosterToGalleryQPlus(context, rendered)
            saved to rendered
          }
        saveRes
          .onSuccess { filename ->
            if (filename != null) {
              if (!bmp.isRecycled) bmp.recycle()
              onShowMessage("Karya disimpan ke Galeri HP (Pictures/Quotes Pakpak)")
            } else {
              pendingBitmapForSaf?.let { prev -> if (!prev.isRecycled) prev.recycle() }
              pendingBitmapForSaf = bmp
              runCatching {
                safCreateDocLauncher.launch("QuotesPakpak_${System.currentTimeMillis()}.png")
              }.onFailure {
                pendingBitmapForSaf = null
                if (!bmp.isRecycled) bmp.recycle()
                onShowMessage("Tidak ada pengelola berkas untuk menyimpan karya.")
              }
            }
          }
          .onFailure { err ->
            if (!bmp.isRecycled) bmp.recycle()
            onShowMessage("Gagal menyimpan ke galeri: ${err.message}")
          }
      } catch (e: Exception) {
        onShowMessage("Gagal merender karya: ${e.message ?: "memori tidak cukup"}")
      } finally {
        isBusyExport = false
      }
    }
  }

  Scaffold(
    topBar = {
      Column {
        TopAppBar(
          title = {
            Column {
              Text("Galeri Karya Saya", maxLines = 1, overflow = TextOverflow.Ellipsis)
              Text(
                text = "Koleksi pribadi luring di perangkat ini",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
              )
            }
          },
          navigationIcon = {
            AnimatedActionIconButton(
              onClick = onBack,
              reduceMotion = reduceMotion,
              modifier = Modifier.testTag("gallery_back_btn"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
            }
          },
          actions = {
            FilledTonalButton(
              onClick = onOpenNewCreator,
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              modifier = Modifier.padding(end = 8.dp).heightIn(min = 48.dp).testTag("gallery_create_new_btn"),
            ) {
              Icon(Icons.Filled.Add, null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Buat Karya", maxLines = 1)
            }
          },
        )
        PakpakOlesBorder(modifier = Modifier.fillMaxWidth().height(5.dp))
      }
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier.fillMaxSize().padding(innerPadding).testTag("my_creations_gallery_screen"),
    ) {
      // TabRow: KARYA SAYA vs DRAFT SAYA
      PrimaryTabRow(selectedTabIndex = selectedTab) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = {
            Text(
              text = "KARYA SAYA (${uiState.completedWorks.size})",
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
            )
          },
          modifier = Modifier.testTag("gallery_tab_karya"),
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = {
            Text(
              text = "DRAFT SAYA (${uiState.drafts.size})",
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
            )
          },
          modifier = Modifier.testTag("gallery_tab_draft"),
        )
      }

      // Search input
      OutlinedTextField(
        value = uiState.searchQuery,
        onValueChange = { galleryViewModel.setSearchQuery(it) },
        placeholder = {
          Text(
            if (selectedTab == 0) "Cari judul karya Anda..." else "Cari judul draft Anda..."
          )
        },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
          if (uiState.searchQuery.isNotEmpty()) {
            IconButton(onClick = { galleryViewModel.setSearchQuery("") }) {
              Icon(Icons.Filled.Clear, contentDescription = "Bersihkan pencarian")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier =
          Modifier.fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("gallery_search_input"),
      )

      val activeItems =
        if (selectedTab == 0) uiState.filteredCompleted else uiState.filteredDrafts
      val isCompletedTab = selectedTab == 0

      if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
      } else if (activeItems.isEmpty()) {
        GalleryEmptyState(
          isCompletedTab = isCompletedTab,
          hasSearchFilter = uiState.searchQuery.isNotBlank(),
          onCreateNew = onOpenNewCreator,
          onClearSearch = { galleryViewModel.setSearchQuery("") },
        )
      } else {
        LazyVerticalGrid(
          columns = GridCells.Adaptive(164.dp),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.fillMaxSize(),
        ) {
          items(activeItems, key = { it.id }) { summary ->
            CreationGridCard(
              summary = summary,
              thumbnailCache = thumbnailCache,
              onPrimaryClick = {
                if (isCompletedTab) openPreviewFor(summary) else onEditProject(summary.id)
              },
              onView = { openPreviewFor(summary) },
              onEdit = { onEditProject(summary.id) },
              onDuplicate = { galleryViewModel.duplicateItem(summary.id) },
              onShare = { shareWork(summary) },
              onDelete = { pendingDeleteTarget = summary },
            )
          }
        }
      }
    }
  }

  // View Full Artwork Dialog (for Karya Saya)
  previewSummary?.let { summary ->
    Dialog(onDismissRequest = { closePreview() }) {
      Surface(
        modifier = Modifier.fillMaxWidth().widthIn(min = 290.dp, max = 560.dp),
        shape = RoundedCornerShape(24.dp),
        color = AlertDialogDefaults.containerColor,
        tonalElevation = AlertDialogDefaults.TonalElevation,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = summary.title,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 180.dp, max = 300.dp)
                .background(PakpakObsidian, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
          ) {
            val bmp = previewBitmap
            if (bmp == null || bmp.isRecycled) {
              CircularProgressIndicator(color = PakpakGoldBright)
            } else {
              Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = summary.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(6.dp),
              )
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = { saveWorkToPhoneGallery(summary) },
              enabled = !isBusyExport,
              modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) {
              Icon(Icons.Filled.Download, null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Galeri HP", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
            Button(
              onClick = { shareWork(summary) },
              enabled = !isBusyExport,
              modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) {
              Icon(Icons.Filled.Share, null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Bagikan", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            FilledTonalButton(
              onClick = {
                val id = summary.id
                closePreview()
                onEditProject(id)
              },
              modifier = Modifier.heightIn(min = 48.dp),
            ) {
              Icon(Icons.Filled.Edit, null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Edit Kembali", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
            TextButton(onClick = { closePreview() }) { Text("Tutup", maxLines = 1, softWrap = false) }
          }
        }
      }
    }
  }

  // Mandatory Exact Confirmation Dialogs for Deleting Karya vs Draft
  pendingDeleteTarget?.let { target ->
    val isWork = target.status == ProjectStatus.COMPLETED
    AlertDialog(
      onDismissRequest = { pendingDeleteTarget = null },
      title = { Text(if (isWork) "Hapus Karya?" else "Hapus Draft?") },
      text = {
        Text(
          if (isWork) {
            "Apakah Anda yakin ingin menghapus karya ini? Semua data karya yang dihapus tidak dapat dikembalikan."
          } else {
            "Apakah Anda yakin ingin menghapus draft ini? Semua data pengeditan yang tersimpan akan dihapus secara permanen."
          }
        )
      },
      confirmButton = {
        Button(
          onClick = {
            galleryViewModel.deleteItem(target)
            pendingDeleteTarget = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
          modifier = Modifier.testTag("gallery_delete_confirm_btn"),
        ) {
          Text("Hapus")
        }
      },
      dismissButton = {
        TextButton(
          onClick = { pendingDeleteTarget = null },
          modifier = Modifier.testTag("gallery_delete_cancel_btn"),
        ) {
          Text("Batal")
        }
      },
    )
  }
}

@Composable
private fun CreationGridCard(
  summary: SavedDesignSummary,
  thumbnailCache: LruCache<String, Bitmap>,
  onPrimaryClick: () -> Unit,
  onView: () -> Unit,
  onEdit: () -> Unit,
  onDuplicate: () -> Unit,
  onShare: () -> Unit,
  onDelete: () -> Unit,
) {
  val isCompleted = summary.status == ProjectStatus.COMPLETED
  val dateFormatter = remember { DateFormat.getDateInstance(DateFormat.MEDIUM) }
  val cacheKey = remember(summary.thumbnailPath, summary.updatedAtMs) {
    summary.thumbnailPath?.let { "$it|${summary.updatedAtMs}" }
  }
  var thumbBitmap by remember(cacheKey) {
    mutableStateOf(cacheKey?.let { thumbnailCache.get(it)?.takeIf { bmp -> !bmp.isRecycled } })
  }
  var menuExpanded by remember { mutableStateOf(false) }

  LaunchedEffect(cacheKey) {
    if (cacheKey == null) {
      thumbBitmap = null
      return@LaunchedEffect
    }
    val cached = thumbnailCache.get(cacheKey)?.takeIf { !it.isRecycled }
    if (cached != null) {
      thumbBitmap = cached
      return@LaunchedEffect
    }
    val path = summary.thumbnailPath ?: return@LaunchedEffect
    val loaded =
      withContext(Dispatchers.IO) {
        DesignCanvasRenderer.decodeSampledFile(path, 360, 360)
      }
    if (loaded != null) {
      thumbnailCache.put(cacheKey, loaded)
    }
    thumbBitmap = loaded
  }

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onPrimaryClick)
        .testTag("gallery_card_${summary.id}"),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(144.dp)
            .background(PakpakObsidian),
        contentAlignment = Alignment.Center,
      ) {
        val bmp = thumbBitmap
        if (bmp != null && !bmp.isRecycled) {
          Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = summary.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        } else {
          Icon(
            imageVector = Icons.Filled.Collections,
            contentDescription = null,
            tint = PakpakGoldBright.copy(alpha = 0.7f),
            modifier = Modifier.size(36.dp),
          )
        }

        // Status badge
        val statusColor = if (isCompleted) StatusVerifiedGreenDark else StatusPendingAmberDark
        Surface(
          shape = RoundedCornerShape(50),
          color = PakpakObsidian.copy(alpha = 0.85f),
          border = BorderStroke(1.dp, statusColor.copy(alpha = 0.8f)),
          modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
        ) {
          Text(
            text = summary.status.label,
            style = MaterialTheme.typography.labelSmall,
            color = PakpakIvory,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }

        // Ratio badge
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = PakpakObsidian.copy(alpha = 0.78f),
          modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp),
        ) {
          Text(
            text = summary.ratio.shortLabel,
            style = MaterialTheme.typography.labelSmall,
            color = PakpakGoldBright,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
          )
        }
      }

      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = summary.title,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = dateFormatter.format(Date(summary.createdAtMs)),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
            )
          }
          Box {
            IconButton(
              onClick = { menuExpanded = true },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("gallery_card_menu_${summary.id}"),
            ) {
              Icon(Icons.Filled.MoreVert, contentDescription = "Menu Aksi Karya", modifier = Modifier.size(18.dp))
            }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
              if (isCompleted) {
                DropdownMenuItem(
                  text = { Text("Lihat") },
                  leadingIcon = { Icon(Icons.Filled.Visibility, null) },
                  onClick = {
                    menuExpanded = false
                    onView()
                  },
                )
              }
              DropdownMenuItem(
                text = { Text(if (isCompleted) "Edit kembali" else "Lanjutkan pengeditan") },
                leadingIcon = { Icon(Icons.Filled.Edit, null) },
                onClick = {
                  menuExpanded = false
                  onEdit()
                },
              )
              DropdownMenuItem(
                text = { Text("Duplikasi") },
                leadingIcon = { Icon(Icons.Filled.ContentCopy, null) },
                onClick = {
                  menuExpanded = false
                  onDuplicate()
                },
              )
              if (isCompleted) {
                DropdownMenuItem(
                  text = { Text("Bagikan") },
                  leadingIcon = { Icon(Icons.Filled.Share, null) },
                  onClick = {
                    menuExpanded = false
                    onShare()
                  },
                )
              }
              DropdownMenuItem(
                text = { Text("Hapus", color = MaterialTheme.colorScheme.error) },
                leadingIcon = { Icon(Icons.Filled.Delete, null, tint = MaterialTheme.colorScheme.error) },
                onClick = {
                  menuExpanded = false
                  onDelete()
                },
              )
            }
          }
        }

        // Primary quick action CTA button
        FilledTonalButton(
          onClick = onEdit,
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
          Icon(Icons.Filled.Brush, null, modifier = Modifier.size(14.dp))
          Spacer(Modifier.width(4.dp))
          Text(
            text = if (isCompleted) "Edit Kembali" else "Lanjutkan",
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun GalleryEmptyState(
  isCompletedTab: Boolean,
  hasSearchFilter: Boolean,
  onCreateNew: () -> Unit,
  onClearSearch: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(28.dp),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Bespoke Pakpak-themed illustrated empty-state artwork
    Canvas(modifier = Modifier.size(116.dp)) {
      val w = size.width
      val h = size.height
      drawRoundRect(
        color = PakpakObsidian,
        topLeft = Offset(w * 0.14f, h * 0.16f),
        size = Size(w * 0.72f, h * 0.72f),
        cornerRadius = CornerRadius(18f, 18f),
      )
      drawRoundRect(
        color = PakpakGoldBright,
        topLeft = Offset(w * 0.14f, h * 0.16f),
        size = Size(w * 0.72f, h * 0.72f),
        cornerRadius = CornerRadius(18f, 18f),
        style = Stroke(width = 4f),
      )
      val roof =
        Path().apply {
          moveTo(w * 0.50f, h * 0.30f)
          lineTo(w * 0.70f, h * 0.50f)
          lineTo(w * 0.30f, h * 0.50f)
          close()
        }
      drawPath(roof, color = PakpakCrimson)
      drawRect(
        color = PakpakGoldBright,
        topLeft = Offset(w * 0.36f, h * 0.52f),
        size = Size(w * 0.28f, h * 0.18f),
      )
      drawCircle(
        color = PakpakGoldBright.copy(alpha = 0.35f),
        radius = w * 0.08f,
        center = Offset(w * 0.80f, h * 0.22f),
      )
    }

    Spacer(Modifier.height(16.dp))
    Text(
      text =
        when {
          hasSearchFilter -> "Karya tidak ditemukan"
          isCompletedTab -> "Belum Ada Karya Selesai"
          else -> "Belum Ada Draft Tersimpan"
        },
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(6.dp))
    Text(
      text =
        when {
          hasSearchFilter -> "Coba gunakan kata kunci judul lain atau bersihkan pencarian."
          isCompletedTab -> "Semua karya poster atau kartu kata buatanmu yang disimpan akan tersimpan rapi & pribadi di sini."
          else -> "Draft desain yang sedang kamu kerjakan otomatis tersimpan sementara dan dapat dilanjutkan kapan saja tanpa takut hilang."
        },
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(18.dp))
    if (hasSearchFilter) {
      OutlinedButton(onClick = onClearSearch) {
        Text("Tampilkan Semua")
      }
    } else {
      Button(
        onClick = onCreateNew,
        modifier = Modifier.testTag("gallery_empty_create_btn"),
      ) {
        Icon(Icons.Filled.Brush, null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Buat Karya Baru")
      }
    }
  }
}
