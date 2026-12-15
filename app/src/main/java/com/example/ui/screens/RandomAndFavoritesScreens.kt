package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.PakpakBannerAdSlot
import com.example.data.local.dao.FolderWithCount
import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.data.model.MoodType
import com.example.ui.components.AnimatedActionIconButton
import com.example.ui.components.AnimatedCopyIconButton
import com.example.ui.components.AnimatedFavoriteIconButton
import com.example.ui.components.AnimatedShareIconButton
import com.example.ui.components.PakpakAnimatedEntrance
import com.example.ui.components.PakpakDialogContent
import com.example.ui.components.PakpakExpandableVisibility
import com.example.ui.components.PakpakMotionSpec
import com.example.ui.components.PakpakOlesBorder
import com.example.ui.components.PakpakSapoCrest
import com.example.ui.components.QuoteActionHelper
import com.example.ui.components.QuoteCard
import com.example.ui.components.VerificationBadge
import com.example.ui.components.pakpakPressFeedback
import com.example.ui.components.rememberPakpakCardElevation
import com.example.ui.components.rememberReduceMotion

@Composable
fun RandomQuoteScreen(
  quote: QuoteEntity?,
  onPickNext: (MainCategory?, MoodType?) -> Unit,
  onToggleFavorite: (QuoteEntity) -> Unit,
  onOpenQuoteDetail: (String) -> Unit,
  onOpenPoster: (String) -> Unit,
  onShowMessage: (String) -> Unit,
  isCollectionReady: Boolean = true,
) {
  val context = LocalContext.current
  val reduceMotion = rememberReduceMotion()
  var filterCategory by remember { mutableStateOf<MainCategory?>(null) }
  var filterMood by remember { mutableStateOf<MoodType?>(null) }
  var diceTapCount by remember { mutableIntStateOf(0) }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 10.dp)
        .testTag("random_screen"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Column {
      Text(
        text = "Koleksi Acak Pakpak",
        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp, lineHeight = 26.sp),
        color = MaterialTheme.colorScheme.onBackground,
      )
      Spacer(Modifier.height(2.dp))

      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          val allInteraction = remember { MutableInteractionSource() }
          FilterChip(
            selected = filterCategory == null,
            onClick = {
              filterCategory = null
              onPickNext(null, filterMood)
            },
            interactionSource = allInteraction,
            label = { Text("Semua", maxLines = 1, softWrap = false) },
            modifier =
              Modifier.pakpakPressFeedback(allInteraction, reduceMotion, 0.96f)
                .testTag("random_filter_all"),
          )
        }
        item {
          val quotesInteraction = remember { MutableInteractionSource() }
          FilterChip(
            selected = filterCategory == MainCategory.QUOTES_PAKPAK,
            onClick = {
              filterCategory = MainCategory.QUOTES_PAKPAK
              onPickNext(MainCategory.QUOTES_PAKPAK, filterMood)
            },
            interactionSource = quotesInteraction,
            label = { Text("Quotes", maxLines = 1, softWrap = false) },
            modifier =
              Modifier.pakpakPressFeedback(quotesInteraction, reduceMotion, 0.96f)
                .testTag("random_filter_quotes"),
          )
        }
        item {
          val umpamaInteraction = remember { MutableInteractionSource() }
          FilterChip(
            selected = filterCategory == MainCategory.UMPAMA_PAKPAK,
            onClick = {
              filterCategory = MainCategory.UMPAMA_PAKPAK
              onPickNext(MainCategory.UMPAMA_PAKPAK, filterMood)
            },
            interactionSource = umpamaInteraction,
            label = { Text("Umpama", maxLines = 1, softWrap = false) },
            modifier =
              Modifier.pakpakPressFeedback(umpamaInteraction, reduceMotion, 0.96f)
                .testTag("random_filter_umpama"),
          )
        }
        item {
          val pantunInteraction = remember { MutableInteractionSource() }
          FilterChip(
            selected = filterCategory == MainCategory.PANTUN_PAKPAK,
            onClick = {
              filterCategory = MainCategory.PANTUN_PAKPAK
              onPickNext(MainCategory.PANTUN_PAKPAK, filterMood)
            },
            interactionSource = pantunInteraction,
            label = { Text("Pantun", maxLines = 1, softWrap = false) },
            modifier =
              Modifier.pakpakPressFeedback(pantunInteraction, reduceMotion, 0.96f)
                .testTag("random_filter_pantun"),
          )
        }
      }

      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          val allMoodInteraction = remember { MutableInteractionSource() }
          FilterChip(
            selected = filterMood == null,
            onClick = {
              filterMood = null
              onPickNext(filterCategory, null)
            },
            interactionSource = allMoodInteraction,
            label = { Text("Semua Mood", maxLines = 1, softWrap = false) },
            modifier = Modifier.pakpakPressFeedback(allMoodInteraction, reduceMotion, 0.96f),
          )
        }
        items(MoodType.entries) { mood ->
          val moodChipInteraction = remember { MutableInteractionSource() }
          FilterChip(
            selected = filterMood == mood,
            onClick = {
              filterMood = mood
              onPickNext(filterCategory, mood)
            },
            interactionSource = moodChipInteraction,
            label = { Text(mood.displayName, maxLines = 1, softWrap = false) },
            modifier = Modifier.pakpakPressFeedback(moodChipInteraction, reduceMotion, 0.96f),
          )
        }
      }
    }

    if (quote != null) {
      AnimatedContent(
        targetState = quote,
        transitionSpec = {
          if (reduceMotion) {
            fadeIn(snap()) togetherWith fadeOut(snap())
          } else {
            (fadeIn(tween(240, easing = FastOutSlowInEasing)) +
              scaleIn(initialScale = 0.96f, animationSpec = spring(dampingRatio = 0.78f)) +
              slideInVertically(tween(220, easing = FastOutSlowInEasing)) { it / 18 }) togetherWith
              fadeOut(tween(150, easing = FastOutSlowInEasing))
          }
        },
        label = "random_quote_anim",
      ) { current ->
        val mainCat = MainCategory.fromCode(current.mainCategory)
        val cardInteraction = remember { MutableInteractionSource() }
        val cardElevation =
          rememberPakpakCardElevation(
            interactionSource = cardInteraction,
            reduceMotion = reduceMotion,
            restingElevation = 2.dp,
            pressedElevation = 5.dp,
          )
        val isLongText =
          current.pakpakText.length > 130 || current.pakpakText.count { it == '\n' } >= 2

        Card(
          onClick = { onOpenQuoteDetail(current.id) },
          interactionSource = cardInteraction,
          modifier =
            Modifier.fillMaxWidth()
              .pakpakPressFeedback(cardInteraction, reduceMotion, 0.985f)
              .testTag("random_quote_card"),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
          elevation = CardDefaults.cardElevation(defaultElevation = cardElevation),
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            PakpakOlesBorder(modifier = Modifier.fillMaxWidth().height(6.dp))
            Column(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 11.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.weight(1f, fill = false),
                ) {
                  PakpakSapoCrest(modifier = Modifier.size(24.dp))
                  Spacer(Modifier.width(8.dp))
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                  ) {
                    Text(
                      text = mainCat.displayName,
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.SemiBold,
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                      maxLines = 1,
                      softWrap = false,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                }
                Spacer(Modifier.width(8.dp))
                VerificationBadge(statusCode = current.verificationStatus)
              }

              Spacer(Modifier.height(8.dp))

              Column(
                modifier =
                  Modifier.fillMaxWidth()
                    .heightIn(max = 215.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Text(
                  text = "“${current.pakpakText}”",
                  style =
                    MaterialTheme.typography.displaySmall.copy(
                      fontSize = if (isLongText) 16.sp else 18.5.sp,
                      lineHeight = if (isLongText) 22.sp else 25.sp,
                    ),
                  color = MaterialTheme.colorScheme.onSurface,
                  textAlign = TextAlign.Center,
                )

                if (current.indonesianTranslation.isNotBlank()) {
                  Spacer(Modifier.height(7.dp))
                  Text(
                    text = current.indonesianTranslation,
                    style =
                      MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                      ),
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                  )
                }

                if (current.meaningExplanation.isNotBlank()) {
                  Spacer(Modifier.height(7.dp))
                  Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                  ) {
                    Text(
                      text = current.meaningExplanation,
                      style =
                        MaterialTheme.typography.bodySmall.copy(
                          fontSize = 12.sp,
                          lineHeight = 16.sp,
                        ),
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                      textAlign = TextAlign.Center,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }

              Spacer(Modifier.height(6.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  AnimatedFavoriteIconButton(
                    isFavorite = current.isFavorite,
                    onClick = { onToggleFavorite(current) },
                    reduceMotion = reduceMotion,
                    modifier = Modifier.testTag("random_favorite_btn"),
                  )
                  AnimatedCopyIconButton(
                    onClick = {
                      QuoteActionHelper.copyQuoteToClipboard(context, current)
                      onShowMessage("Teks disalin")
                    },
                    reduceMotion = reduceMotion,
                    modifier = Modifier.testTag("random_copy_btn"),
                  )
                  AnimatedShareIconButton(
                    onClick = { QuoteActionHelper.shareQuoteText(context, current) },
                    reduceMotion = reduceMotion,
                    modifier = Modifier.testTag("random_share_btn"),
                  )
                }

                val posterInteraction = remember { MutableInteractionSource() }
                FilledTonalButton(
                  onClick = { onOpenPoster(current.id) },
                  interactionSource = posterInteraction,
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .heightIn(min = 48.dp)
                      .pakpakPressFeedback(posterInteraction, reduceMotion, 0.96f)
                      .testTag("random_poster_btn"),
                ) {
                  Icon(Icons.Filled.Image, null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(5.dp))
                  Text(
                    text = "Buat Poster",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }
    } else {
      Surface(
        modifier =
          Modifier.fillMaxWidth()
            .testTag(if (isCollectionReady) "random_empty_filter_card" else "random_loading_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 28.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (!isCollectionReady) {
            CircularProgressIndicator(modifier = Modifier.size(28.dp))
            Text(
              text = "Memuat koleksi ungkapan Pakpak...",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          } else {
            Icon(
              imageVector = Icons.Filled.SearchOff,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(34.dp),
            )
            Text(
              text = "Tidak ada ungkapan yang cocok",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "Kombinasi kategori dan mood yang dipilih belum memiliki ungkapan. Ubah filter atau tampilkan semua kembali.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
            OutlinedButton(
              onClick = {
                filterCategory = null
                filterMood = null
                onPickNext(null, null)
              },
              modifier = Modifier.heightIn(min = 48.dp).testTag("random_reset_filter_btn"),
            ) {
              Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Reset Filter")
            }
          }
        }
      }
    }

    val nextBtnInteraction = remember { MutableInteractionSource() }
    val diceRotation by
      animateFloatAsState(
        targetValue = if (reduceMotion) 0f else diceTapCount * 180f,
        animationSpec =
          if (reduceMotion) snap() else tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "dice_spin",
      )

    Button(
      onClick = {
        diceTapCount++
        onPickNext(filterCategory, filterMood)
      },
      interactionSource = nextBtnInteraction,
      colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
      modifier =
        Modifier.fillMaxWidth()
          .height(48.dp)
          .pakpakPressFeedback(nextBtnInteraction, reduceMotion, 0.975f)
          .testTag("random_next_button"),
      shape = RoundedCornerShape(14.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.Casino,
        contentDescription = null,
        modifier = Modifier.size(18.dp).graphicsLayer { rotationZ = diceRotation },
      )
      Spacer(Modifier.width(8.dp))
      Text(
        text = "Ambil Ungkapan Acak Lainnya",
        style = MaterialTheme.typography.labelLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    PakpakBannerAdSlot(
      adSlotKey = "random_bottom_banner",
      modifier = Modifier.padding(top = 2.dp, bottom = 6.dp),
    )
  }
}

@Composable
fun FavoritesScreen(
  favorites: List<QuoteEntity>,
  folders: List<FolderWithCount>,
  selectedFolderId: Long?,
  quotesInSelectedFolder: List<QuoteEntity>,
  onSelectFolder: (Long?) -> Unit,
  onCreateFolder: (String) -> Unit,
  onRenameFolder: (Long, String) -> Unit,
  onDeleteFolder: (Long) -> Unit,
  onOpenQuoteDetail: (String) -> Unit,
  onOpenPoster: (String) -> Unit,
  onToggleFavorite: (QuoteEntity) -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val reduceMotion = rememberReduceMotion()
  var showCreateDialog by remember { mutableStateOf(false) }
  var folderToRename by remember { mutableStateOf<FolderWithCount?>(null) }

  val displayedQuotes = if (selectedFolderId == null) favorites else quotesInSelectedFolder
  val activeFolder = folders.firstOrNull { it.id == selectedFolderId }

  Column(modifier = Modifier.fillMaxSize().testTag("favorites_screen")) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Favorit & Folder Koleksi",
          style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp, lineHeight = 26.sp),
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = "${favorites.size} favorit • ${folders.size} folder tersimpan luring",
          style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Spacer(Modifier.width(10.dp))
      val createFolderInteraction = remember { MutableInteractionSource() }
      FilledTonalButton(
        onClick = { showCreateDialog = true },
        interactionSource = createFolderInteraction,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .pakpakPressFeedback(createFolderInteraction, reduceMotion, 0.96f)
            .testTag("create_folder_btn"),
      ) {
        Icon(Icons.Filled.CreateNewFolder, null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text("Folder", maxLines = 1, softWrap = false)
      }
    }

    // Folder Filter Chips
    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      item {
        val allChipInteraction = remember { MutableInteractionSource() }
        FilterChip(
          selected = selectedFolderId == null,
          onClick = { onSelectFolder(null) },
          interactionSource = allChipInteraction,
          label = { Text("Semua (${favorites.size})") },
          modifier =
            Modifier.pakpakPressFeedback(allChipInteraction, reduceMotion, 0.96f)
              .testTag("folder_chip_all"),
        )
      }
      items(folders, key = { it.id }) { folder ->
        val folderChipInteraction = remember { MutableInteractionSource() }
        FilterChip(
          selected = selectedFolderId == folder.id,
          onClick = { onSelectFolder(folder.id) },
          interactionSource = folderChipInteraction,
          leadingIcon = { Icon(Icons.Filled.Folder, null, modifier = Modifier.size(16.dp)) },
          label = { Text("${folder.name} (${folder.itemCount})") },
          modifier =
            Modifier.pakpakPressFeedback(folderChipInteraction, reduceMotion, 0.96f)
              .testTag("folder_chip_${folder.id}"),
        )
      }
    }

    PakpakExpandableVisibility(visible = activeFolder != null, reduceMotion = reduceMotion) {
      activeFolder?.let { folder ->
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Folder: ${folder.name}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Row {
            AnimatedActionIconButton(
              onClick = { folderToRename = folder },
              reduceMotion = reduceMotion,
            ) {
              Icon(Icons.Filled.Edit, contentDescription = "Ubah nama folder")
            }
            AnimatedActionIconButton(
              onClick = {
                onSelectFolder(null)
                onDeleteFolder(folder.id)
              },
              reduceMotion = reduceMotion,
            ) {
              Icon(Icons.Filled.Delete, contentDescription = "Hapus folder")
            }
          }
        }
      }
    }

    AnimatedContent(
      targetState = selectedFolderId to displayedQuotes.isEmpty(),
      transitionSpec = {
        if (reduceMotion) {
          fadeIn(snap()) togetherWith fadeOut(snap())
        } else {
          val dur = PakpakMotionSpec.CATEGORY_SWITCH_MS
          fadeIn(tween(dur, easing = FastOutSlowInEasing)) togetherWith
            fadeOut(tween((dur * 0.7f).toInt(), easing = FastOutSlowInEasing))
        }
      },
      modifier = Modifier.weight(1f),
      label = "favorites_folder_transition",
    ) { (folderId, isEmpty) ->
      if (isEmpty) {
        PakpakAnimatedEntrance(reduceMotion = reduceMotion) {
          Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Icon(
              imageVector = Icons.Filled.FavoriteBorder,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
              modifier = Modifier.size(64.dp),
            )
            Spacer(Modifier.height(14.dp))
            Text(
              text = if (folderId == null) "Belum Ada Favorit" else "Folder Masih Kosong",
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(6.dp))
            Text(
              text =
                if (folderId == null) {
                  "Ketuk ikon hati pada Quotes atau Umpama mana saja untuk menyimpannya secara luring."
                } else {
                  "Buka detail quotes lalu ketuk ikon folder di kanan atas untuk menambahkannya ke folder ini."
                },
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          }
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(displayedQuotes, key = { it.id }) { quote ->
            QuoteCard(
              quote = quote,
              fontScale = 1.0f,
              showTranslation = true,
              onClick = { onOpenQuoteDetail(quote.id) },
              onToggleFavorite = { onToggleFavorite(quote) },
              onCopy = {
                QuoteActionHelper.copyQuoteToClipboard(context, quote)
                onShowMessage("Teks disalin")
              },
              onShare = { QuoteActionHelper.shareQuoteText(context, quote) },
              onCreatePoster = { onOpenPoster(quote.id) },
              modifier = Modifier.animateItem(),
            )
          }
        }
      }
    }
  }

  if (showCreateDialog) {
    var folderName by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showCreateDialog = false },
      title = { Text("Buat Folder Koleksi Baru") },
      text = {
        PakpakDialogContent(reduceMotion = reduceMotion) {
          OutlinedTextField(
            value = folderName,
            onValueChange = { folderName = it },
            label = { Text("Nama folder (mis. Rindu Kampung)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().imePadding().testTag("new_folder_name_input"),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (folderName.trim().length >= 2) {
              onCreateFolder(folderName.trim())
              showCreateDialog = false
            }
          }
        ) {
          Text("Buat")
        }
      },
      dismissButton = {
        TextButton(onClick = { showCreateDialog = false }) { Text("Batal") }
      },
    )
  }

  folderToRename?.let { folder ->
    var renamed by remember(folder.id) { mutableStateOf(folder.name) }
    AlertDialog(
      onDismissRequest = { folderToRename = null },
      title = { Text("Ubah Nama Folder") },
      text = {
        PakpakDialogContent(reduceMotion = reduceMotion) {
          OutlinedTextField(
            value = renamed,
            onValueChange = { renamed = it },
            label = { Text("Nama folder baru") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().imePadding(),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (renamed.trim().length >= 2) {
              onRenameFolder(folder.id, renamed.trim())
              folderToRename = null
            }
          }
        ) {
          Text("Simpan")
        }
      },
      dismissButton = {
        TextButton(onClick = { folderToRename = null }) { Text("Batal") }
      },
    )
  }
}
