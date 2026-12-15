package com.example.ui

import android.net.Uri
import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ads.AdConfig
import com.example.ads.findActivity
import com.example.creator.CreatorLaunchBridge
import com.example.creator.CreatorLaunchRequest
import com.example.data.local.AppDatabase
import com.example.data.local.QuoteRepository
import com.example.data.model.MainCategory
import com.example.data.model.MoodType
import com.example.data.preferences.UserPreferencesRepository
import com.example.ui.components.PakpakMotionSpec
import com.example.ui.components.PakpakSplashOverlay
import com.example.ui.components.rememberReduceMotion
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CustomCreatorScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoodQuotesScreen
import com.example.ui.screens.MyCreationsGalleryScreen
import com.example.ui.screens.PosterStudioScreen
import com.example.ui.screens.QuoteDetailScreen
import com.example.ui.screens.RandomQuoteScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudioHubScreen
import com.example.ui.theme.QuotesPakpakTheme
import com.example.ui.viewmodel.MainQuotesViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

object AppRoutes {
  const val ROUTE_HOME = "beranda"
  const val ROUTE_CATEGORIES = "kategori"
  const val ROUTE_RANDOM = "acak"
  const val ROUTE_FAVORITES = "favorit"
  const val ROUTE_STUDIO = "karya"
  const val ROUTE_SETTINGS = "pengaturan"
  const val ROUTE_SEARCH = "pencarian"
  const val ROUTE_MOOD = "mood/{moodCode}"
  const val ROUTE_DETAIL = "detail/{quoteId}"
  const val ROUTE_POSTER = "poster/{quoteId}"
  const val ROUTE_CUSTOM_CREATOR = "kreator?projectId={projectId}&launchKey={launchKey}"
  const val ROUTE_MY_CREATIONS = "galeri_karya"

  fun moodRoute(mood: MoodType) = "mood/${Uri.encode(mood.code)}"

  fun detailRoute(quoteId: String) = "detail/${Uri.encode(quoteId)}"

  fun posterRoute(quoteId: String) = "poster/${Uri.encode(quoteId)}"

  fun customCreatorRoute(projectId: String? = null, launchKey: String? = null): String {
    val params =
      buildList {
        if (!projectId.isNullOrBlank()) add("projectId=${Uri.encode(projectId)}")
        if (!launchKey.isNullOrBlank()) add("launchKey=${Uri.encode(launchKey)}")
      }
    return if (params.isEmpty()) "kreator" else "kreator?${params.joinToString("&")}"
  }
}

private data class BottomTab(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

private val bottomTabs =
  listOf(
    BottomTab(AppRoutes.ROUTE_HOME, "Beranda", Icons.Filled.Home, Icons.Outlined.Home),
    BottomTab(
      AppRoutes.ROUTE_CATEGORIES,
      "Kategori",
      Icons.Filled.Category,
      Icons.Outlined.Category,
    ),
    BottomTab(AppRoutes.ROUTE_RANDOM, "Acak", Icons.Filled.Casino, Icons.Outlined.Casino),
    BottomTab(
      AppRoutes.ROUTE_FAVORITES,
      "Favorit",
      Icons.Filled.Favorite,
      Icons.Outlined.FavoriteBorder,
    ),
    BottomTab(AppRoutes.ROUTE_STUDIO, "Karya", Icons.Filled.Brush, Icons.Outlined.Brush),
  )

data class NavLabelCandidate(val fontSizeSp: Float, val letterSpacingSp: Float)

object NavLabelFitPolicy {
  val CANDIDATES =
    listOf(
      NavLabelCandidate(11f, 0.35f),
      NavLabelCandidate(10.5f, 0.2f),
      NavLabelCandidate(10f, 0.05f),
      NavLabelCandidate(9.5f, 0f),
      NavLabelCandidate(9f, 0f),
      NavLabelCandidate(8.5f, 0f),
      NavLabelCandidate(8f, 0f),
    )

  fun selectFittingCandidateIndex(
    maxAllowedWidthPx: Float,
    measuredLabelWidthsByCandidatePx: List<List<Float>>,
  ): Int {
    if (maxAllowedWidthPx <= 0f || measuredLabelWidthsByCandidatePx.isEmpty()) return 0
    for (candidateIdx in measuredLabelWidthsByCandidatePx.indices) {
      val maxLabelWidth = measuredLabelWidthsByCandidatePx[candidateIdx].maxOrNull() ?: 0f
      if (maxLabelWidth <= maxAllowedWidthPx) {
        return candidateIdx
      }
    }
    return measuredLabelWidthsByCandidatePx.lastIndex
  }

  fun computeFallbackFontSizeSp(
    baseFontSizeSp: Float,
    maxAllowedWidthPx: Float,
    widestLabelWidthPx: Float,
    minFontSizeSp: Float = 6.5f,
  ): Float {
    if (maxAllowedWidthPx <= 0f || widestLabelWidthPx <= maxAllowedWidthPx) {
      return baseFontSizeSp
    }
    val ratio = maxAllowedWidthPx / widestLabelWidthPx
    return (baseFontSizeSp * ratio * 0.96f).coerceIn(minFontSizeSp, baseFontSizeSp)
  }
}

@Composable
private fun rememberResponsiveNavLabelStyle(
  labels: List<String>,
  slotWidthPx: Float,
  baseStyle: TextStyle,
): TextStyle {
  val textMeasurer = rememberTextMeasurer()
  val density = LocalDensity.current
  val fontScale = density.fontScale

  return remember(labels, slotWidthPx, baseStyle, density.density, fontScale) {
    val candidates = NavLabelFitPolicy.CANDIDATES
    val measuredWidths =
      candidates.map { candidate ->
        val style =
          baseStyle.copy(
            fontSize = candidate.fontSizeSp.sp,
            letterSpacing = candidate.letterSpacingSp.sp,
          )
        labels.map { text ->
          textMeasurer
            .measure(
              text = text,
              style = style,
              maxLines = 1,
              softWrap = false,
            )
            .size
            .width
            .toFloat()
        }
      }
    val chosenIdx = NavLabelFitPolicy.selectFittingCandidateIndex(slotWidthPx, measuredWidths)
    val chosen = candidates[chosenIdx]
    val widestChosen = measuredWidths[chosenIdx].maxOrNull() ?: 0f
    val resolvedFontSizeSp =
      if (widestChosen > slotWidthPx && chosenIdx == candidates.lastIndex) {
        NavLabelFitPolicy.computeFallbackFontSizeSp(
          baseFontSizeSp = chosen.fontSizeSp,
          maxAllowedWidthPx = slotWidthPx,
          widestLabelWidthPx = widestChosen,
        )
      } else {
        chosen.fontSizeSp
      }
    baseStyle.copy(
      fontSize = resolvedFontSizeSp.sp,
      lineHeight = (resolvedFontSizeSp + 2f).sp,
      letterSpacing = chosen.letterSpacingSp.sp,
    )
  }
}

@Composable
fun QuotesPakpakApp(
  initialQuoteId: String? = null,
  onConsumePendingQuoteId: () -> Unit = {},
) {
  val mainViewModel: MainQuotesViewModel =
    viewModel(
      factory =
        viewModelFactory {
          initializer {
            val app =
              checkNotNull(
                this[androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
              )
            val dao = AppDatabase.getInstance(app).quoteDao()
            val prefsRepo = UserPreferencesRepository(app)
            MainQuotesViewModel(
              appContext = app.applicationContext,
              quoteRepository = QuoteRepository(dao, prefsRepo),
              prefsRepository = prefsRepo,
            )
          }
        }
    )

  val context = LocalContext.current
  val isPrivacyOptionsRequired by AdConfig.isPrivacyOptionsRequired.collectAsStateWithLifecycle()

  val preferences by mainViewModel.preferences.collectAsStateWithLifecycle()
  val allQuotes by mainViewModel.allQuotes.collectAsStateWithLifecycle()
  val dailyQuote by mainViewModel.dailyQuote.collectAsStateWithLifecycle()
  val randomQuote by mainViewModel.randomQuote.collectAsStateWithLifecycle()
  val favoriteQuotes by mainViewModel.favoriteQuotes.collectAsStateWithLifecycle()
  val foldersWithCounts by mainViewModel.foldersWithCounts.collectAsStateWithLifecycle()
  val quotesPakpakList by mainViewModel.quotesPakpakList.collectAsStateWithLifecycle()
  val umpamaPakpakList by mainViewModel.umpamaPakpakList.collectAsStateWithLifecycle()
  val pantunPakpakList by mainViewModel.pantunPakpakList.collectAsStateWithLifecycle()
  val quotesPakpakCount by mainViewModel.quotesPakpakCount.collectAsStateWithLifecycle()
  val umpamaPakpakCount by mainViewModel.umpamaPakpakCount.collectAsStateWithLifecycle()
  val pantunPakpakCount by mainViewModel.pantunPakpakCount.collectAsStateWithLifecycle()
  var selectedCategoryTab by rememberSaveable { mutableStateOf(MainCategory.QUOTES_PAKPAK) }
  val searchQuery by mainViewModel.searchQuery.collectAsStateWithLifecycle()
  val searchMainFilter by mainViewModel.selectedSearchMainFilter.collectAsStateWithLifecycle()
  val searchResults by mainViewModel.searchResults.collectAsStateWithLifecycle()
  val dedupReport by mainViewModel.dedupReport.collectAsStateWithLifecycle()
  val uiFeedbackMessage by mainViewModel.uiFeedbackMessage.collectAsStateWithLifecycle()

  val isStartupReady by mainViewModel.isStartupReady.collectAsStateWithLifecycle()
  val reduceMotion = rememberReduceMotion()
  var showSplash by rememberSaveable { mutableStateOf(true) }
  var isSplashFirstFrameDrawn by remember { mutableStateOf(!showSplash) }
  var isDashboardMounted by remember { mutableStateOf(!showSplash) }

  LaunchedEffect(showSplash, isSplashFirstFrameDrawn, reduceMotion, initialQuoteId) {
    if (!showSplash || !isSplashFirstFrameDrawn) return@LaunchedEffect

    val totalHoldMs =
      PakpakMotionSpec.resolveSplashShowcaseHoldMillis(
        reduceMotion = reduceMotion,
        hasDeepLink = !initialQuoteId.isNullOrBlank(),
      )
    val mountLeadDelayMs =
      if (reduceMotion || !initialQuoteId.isNullOrBlank()) 60L else 240L

    delay(mountLeadDelayMs)
    isDashboardMounted = true

    val remainingHoldMs = (totalHoldMs - mountLeadDelayMs).coerceAtLeast(0L)
    if (remainingHoldMs > 0L) {
      delay(remainingHoldMs)
    }

    withTimeoutOrNull(1_200L) {
      snapshotFlow { isStartupReady }.first { it }
    }
    showSplash = false
  }
  LaunchedEffect(showSplash) {
    if (!showSplash) {
      AdConfig.gatherConsentAndInitialize(context.findActivity(), context)
    }
  }

  QuotesPakpakTheme(themeMode = preferences.themeMode) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val topTabRoutes =
      setOf(
        AppRoutes.ROUTE_HOME,
        AppRoutes.ROUTE_CATEGORIES,
        AppRoutes.ROUTE_RANDOM,
        AppRoutes.ROUTE_FAVORITES,
        AppRoutes.ROUTE_STUDIO,
      )
    val showMainNav = currentRoute in topTabRoutes

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val showMessage: (String) -> Unit = { msg ->
      scope.launch {
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarHostState.showSnackbar(msg)
      }
    }

    LaunchedEffect(uiFeedbackMessage) {
      val msg = uiFeedbackMessage ?: return@LaunchedEffect
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(msg)
      mainViewModel.clearFeedbackMessage()
    }

    fun navigateTopTab(route: String) {
      navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
      }
    }

    LaunchedEffect(initialQuoteId, isDashboardMounted, showSplash) {
      if (!initialQuoteId.isNullOrBlank() && isDashboardMounted && !showSplash) {
        val currentDetailId = backStackEntry?.arguments?.getString("quoteId")?.let(Uri::decode)
        if (currentRoute != AppRoutes.ROUTE_DETAIL || currentDetailId != initialQuoteId) {
          navController.navigate(AppRoutes.detailRoute(initialQuoteId)) {
            launchSingleTop = true
          }
        }
        onConsumePendingQuoteId()
      }
    }

    Box(modifier = Modifier.fillMaxSize()) {
      if (isDashboardMounted) {
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        val density = LocalDensity.current
        val navTabLabels = remember { bottomTabs.map { it.label } }
        val bottomBarSlotWidthPx =
          with(density) {
            ((maxWidth / bottomTabs.size) - 10.dp).coerceAtLeast(36.dp).toPx()
          }
        val bottomNavLabelStyle =
          rememberResponsiveNavLabelStyle(
            labels = navTabLabels,
            slotWidthPx = bottomBarSlotWidthPx,
            baseStyle = MaterialTheme.typography.labelSmall,
          )
        val railSlotWidthPx = with(density) { 68.dp.toPx() }
        val railNavLabelStyle =
          rememberResponsiveNavLabelStyle(
            labels = navTabLabels,
            slotWidthPx = railSlotWidthPx,
            baseStyle = MaterialTheme.typography.labelSmall,
          )

        Scaffold(
          snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
          contentWindowInsets = WindowInsets(0, 0, 0, 0),
          bottomBar = {
            if (showMainNav && !useNavigationRail) {
              Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                HorizontalDivider(
                  thickness = 0.8.dp,
                  color = MaterialTheme.colorScheme.outlineVariant,
                )
                NavigationBar(
                  modifier =
                    Modifier.windowInsetsPadding(
                      WindowInsets.navigationBars.union(
                        WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)
                      )
                    ),
                  containerColor = MaterialTheme.colorScheme.surface,
                ) {
                  bottomTabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    NavigationBarItem(
                      selected = selected,
                      onClick = { navigateTopTab(tab.route) },
                      alwaysShowLabel = true,
                      icon = {
                        AnimatedNavTabIcon(
                          selected = selected,
                          selectedIcon = tab.selectedIcon,
                          unselectedIcon = tab.unselectedIcon,
                          reduceMotion = reduceMotion,
                        )
                      },
                      label = {
                        Text(
                          text = tab.label,
                          style = bottomNavLabelStyle,
                          maxLines = 1,
                          softWrap = false,
                          overflow = TextOverflow.Ellipsis,
                        )
                      },
                      modifier = Modifier.testTag("nav_tab_${tab.route}"),
                    )
                  }
                }
              }
            }
          },
        ) { innerPadding ->
          Row(
            modifier =
              Modifier.fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
          ) {
            if (showMainNav && useNavigationRail) {
              NavigationRail(
                modifier =
                  Modifier.fillMaxHeight()
                    .windowInsetsPadding(
                      WindowInsets.statusBars
                        .union(WindowInsets.navigationBars)
                        .union(WindowInsets.displayCutout)
                        .only(WindowInsetsSides.Vertical + WindowInsetsSides.Start)
                    ),
                containerColor = MaterialTheme.colorScheme.surface,
              ) {
                Column(
                  modifier =
                    Modifier.fillMaxHeight()
                      .verticalScroll(rememberScrollState())
                      .padding(vertical = 12.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                ) {
                  bottomTabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    NavigationRailItem(
                      selected = selected,
                      onClick = { navigateTopTab(tab.route) },
                      alwaysShowLabel = true,
                      icon = {
                        AnimatedNavTabIcon(
                          selected = selected,
                          selectedIcon = tab.selectedIcon,
                          unselectedIcon = tab.unselectedIcon,
                          reduceMotion = reduceMotion,
                        )
                      },
                      label = {
                        Text(
                          text = tab.label,
                          style = railNavLabelStyle,
                          maxLines = 1,
                          softWrap = false,
                          overflow = TextOverflow.Ellipsis,
                        )
                      },
                      modifier = Modifier.testTag("rail_tab_${tab.route}"),
                    )
                  }
                }
              }
            }

            Box(
              modifier = Modifier.fillMaxSize(),
              contentAlignment = Alignment.TopCenter,
            ) {
              val navDuration = PakpakMotionSpec.resolveDuration(PakpakMotionSpec.NAV_TRANSITION_MS, reduceMotion)
              val contentWidthModifier =
                when (currentRoute) {
                  AppRoutes.ROUTE_CUSTOM_CREATOR -> Modifier.fillMaxSize()
                  AppRoutes.ROUTE_MY_CREATIONS -> Modifier.fillMaxSize().widthIn(max = 1080.dp)
                  else -> Modifier.fillMaxSize().widthIn(max = 720.dp)
                }
              NavHost(
                navController = navController,
                startDestination = AppRoutes.ROUTE_HOME,
                enterTransition = {
                  if (reduceMotion) {
                    EnterTransition.None
                  } else if (
                    initialState.destination.route in topTabRoutes &&
                      targetState.destination.route in topTabRoutes
                  ) {
                    fadeIn(tween(durationMillis = navDuration, easing = FastOutSlowInEasing))
                  } else {
                    fadeIn(tween(durationMillis = navDuration, easing = FastOutSlowInEasing)) +
                      slideInHorizontally(
                        animationSpec = tween(durationMillis = navDuration, easing = FastOutSlowInEasing),
                        initialOffsetX = { fullWidth -> fullWidth / 10 },
                      )
                  }
                },
                exitTransition = {
                  if (reduceMotion) {
                    ExitTransition.None
                  } else if (
                    initialState.destination.route in topTabRoutes &&
                      targetState.destination.route in topTabRoutes
                  ) {
                    fadeOut(tween(durationMillis = (navDuration * 0.75f).toInt(), easing = FastOutSlowInEasing))
                  } else {
                    fadeOut(tween(durationMillis = (navDuration * 0.8f).toInt(), easing = FastOutSlowInEasing)) +
                      slideOutHorizontally(
                        animationSpec = tween(durationMillis = navDuration, easing = FastOutSlowInEasing),
                        targetOffsetX = { fullWidth -> -fullWidth / 14 },
                      )
                  }
                },
                popEnterTransition = {
                  if (reduceMotion) {
                    EnterTransition.None
                  } else {
                    fadeIn(tween(durationMillis = navDuration, easing = FastOutSlowInEasing)) +
                      slideInHorizontally(
                        animationSpec = tween(durationMillis = navDuration, easing = FastOutSlowInEasing),
                        initialOffsetX = { fullWidth -> -fullWidth / 12 },
                      )
                  }
                },
                popExitTransition = {
                  if (reduceMotion) {
                    ExitTransition.None
                  } else {
                    fadeOut(tween(durationMillis = (navDuration * 0.8f).toInt(), easing = FastOutSlowInEasing)) +
                      slideOutHorizontally(
                        animationSpec = tween(durationMillis = navDuration, easing = FastOutSlowInEasing),
                        targetOffsetX = { fullWidth -> fullWidth / 10 },
                      )
                  }
                },
                modifier =
                  contentWidthModifier
                    .then(
                      if (showMainNav) {
                        val topAndSideInsets =
                          WindowInsets.statusBars
                            .union(WindowInsets.displayCutout)
                            .only(
                              if (useNavigationRail) WindowInsetsSides.Top + WindowInsetsSides.End
                              else WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                            )
                        val tabletBottomInsets =
                          if (useNavigationRail) {
                            Modifier.windowInsetsPadding(
                              WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)
                            )
                          } else {
                            Modifier
                          }
                        Modifier.windowInsetsPadding(topAndSideInsets)
                          .then(tabletBottomInsets)
                          .padding(top = 4.dp)
                      } else {
                        Modifier
                      }
                    ),
              ) {
                composable(AppRoutes.ROUTE_HOME) {
                  HomeScreen(
                    dailyQuote = dailyQuote,
                    allQuotes = allQuotes,
                    quotesCount = quotesPakpakCount,
                    umpamaCount = umpamaPakpakCount,
                    pantunCount = pantunPakpakCount,
                    onOpenSearch = { navController.navigate(AppRoutes.ROUTE_SEARCH) },
                    onOpenQuoteDetail = { id -> navController.navigate(AppRoutes.detailRoute(id)) },
                    onOpenCategory = { mainCategory ->
                      selectedCategoryTab = mainCategory
                      navigateTopTab(AppRoutes.ROUTE_CATEGORIES)
                    },
                    onOpenMood = { mood ->
                      navController.navigate(AppRoutes.moodRoute(mood))
                    },
                    onOpenPoster = { id -> navController.navigate(AppRoutes.posterRoute(id)) },
                    onOpenCustomCreator = {
                      val key = CreatorLaunchBridge.put(CreatorLaunchRequest.NewBlankCanvas)
                      navController.navigate(AppRoutes.customCreatorRoute(launchKey = key))
                    },
                    onOpenSettings = { navController.navigate(AppRoutes.ROUTE_SETTINGS) },
                    onToggleFavorite = { mainViewModel.toggleFavorite(it) },
                    onShowMessage = showMessage,
                  )
                }

                composable(AppRoutes.ROUTE_CATEGORIES) {
                  CategoriesScreen(
                    selectedMain = selectedCategoryTab,
                    onSelectMain = { selectedCategoryTab = it },
                    quotesList = quotesPakpakList,
                    umpamaList = umpamaPakpakList,
                    pantunList = pantunPakpakList,
                    onOpenQuoteDetail = { id -> navController.navigate(AppRoutes.detailRoute(id)) },
                    onOpenPoster = { id -> navController.navigate(AppRoutes.posterRoute(id)) },
                    onOpenCreator = { navigateTopTab(AppRoutes.ROUTE_STUDIO) },
                    onToggleFavorite = { mainViewModel.toggleFavorite(it) },
                    onShowMessage = showMessage,
                  )
                }

                composable(AppRoutes.ROUTE_RANDOM) {
                  RandomQuoteScreen(
                    quote = randomQuote,
                    isCollectionReady = allQuotes.isNotEmpty(),
                    onPickNext = { mainCat, mood ->
                      mainViewModel.pickNextRandomQuote(mainCat, mood)
                    },
                    onToggleFavorite = { mainViewModel.toggleFavorite(it) },
                    onOpenQuoteDetail = { id -> navController.navigate(AppRoutes.detailRoute(id)) },
                    onOpenPoster = { id -> navController.navigate(AppRoutes.posterRoute(id)) },
                    onShowMessage = showMessage,
                  )
                }

                composable(AppRoutes.ROUTE_FAVORITES) {
                  var selectedFolderId by rememberSaveable { mutableStateOf<Long?>(null) }
                  val activeFolderId = selectedFolderId
                  val quotesInSelectedFolder by
                    remember(activeFolderId) {
                        if (activeFolderId == null) kotlinx.coroutines.flow.flowOf(emptyList())
                        else mainViewModel.observeQuotesInFolder(activeFolderId)
                      }
                      .collectAsStateWithLifecycle(initialValue = emptyList())

                  FavoritesScreen(
                    favorites = favoriteQuotes,
                    folders = foldersWithCounts,
                    selectedFolderId = selectedFolderId,
                    quotesInSelectedFolder = quotesInSelectedFolder,
                    onSelectFolder = { selectedFolderId = it },
                    onCreateFolder = { mainViewModel.createFavoriteFolder(it) },
                    onRenameFolder = { id, newName -> mainViewModel.renameFavoriteFolder(id, newName) },
                    onDeleteFolder = { mainViewModel.deleteFavoriteFolder(it) },
                    onOpenQuoteDetail = { id -> navController.navigate(AppRoutes.detailRoute(id)) },
                    onOpenPoster = { id -> navController.navigate(AppRoutes.posterRoute(id)) },
                    onToggleFavorite = { mainViewModel.toggleFavorite(it) },
                    onShowMessage = showMessage,
                  )
                }

                composable(AppRoutes.ROUTE_STUDIO) {
                  StudioHubScreen(
                    availableQuotes = allQuotes,
                    onOpenBlankCanvas = {
                      val key = CreatorLaunchBridge.put(CreatorLaunchRequest.NewBlankCanvas)
                      navController.navigate(AppRoutes.customCreatorRoute(launchKey = key))
                    },
                    onOpenWithPhoto = { uri ->
                      val key =
                        CreatorLaunchBridge.put(CreatorLaunchRequest.EditGalleryPhoto(uri.toString()))
                      navController.navigate(AppRoutes.customCreatorRoute(launchKey = key))
                    },
                    onOpenFromTemplateAndQuote = { template, quote ->
                      val key =
                        CreatorLaunchBridge.put(
                          CreatorLaunchRequest.FromTemplateAndQuote(template, quote)
                        )
                      navController.navigate(AppRoutes.customCreatorRoute(launchKey = key))
                    },
                    onOpenQuickPoster = { quoteId ->
                      navController.navigate(AppRoutes.posterRoute(quoteId))
                    },
                    onOpenProject = { projectId ->
                      navController.navigate(AppRoutes.customCreatorRoute(projectId = projectId))
                    },
                    onOpenGallery = { navController.navigate(AppRoutes.ROUTE_MY_CREATIONS) },
                    onOpenSettings = { navController.navigate(AppRoutes.ROUTE_SETTINGS) },
                    onShowMessage = showMessage,
                  )
                }

                composable(AppRoutes.ROUTE_SETTINGS) {
                  SettingsScreen(
                    preferences = preferences,
                    totalQuotesCount = allQuotes.size,
                    quotesPakpakCount = quotesPakpakCount,
                    umpamaPakpakCount = umpamaPakpakCount,
                    pantunPakpakCount = pantunPakpakCount,
                    dedupReport = dedupReport,
                    isAdPrivacyOptionsRequired = isPrivacyOptionsRequired,
                    onOpenAdPrivacyOptions = {
                      AdConfig.showPrivacyOptionsForm(context.findActivity()) { err ->
                        if (!err.isNullOrBlank()) {
                          showMessage(err)
                        }
                      }
                    },
                    onSetDailyNotificationEnabled = {
                      mainViewModel.setDailyNotificationEnabled(it)
                    },
                    onSetDailyNotificationTime = { h, m ->
                      mainViewModel.setDailyNotificationTime(h, m)
                    },
                    onSetThemeMode = { mode ->
                      mainViewModel.setThemeMode(mode)
                    },
                    onBack = { navController.popBackStack() },
                    onShowMessage = showMessage,
                  )
                }

                composable(AppRoutes.ROUTE_SEARCH) {
                  SearchScreen(
                    query = searchQuery,
                    selectedMainFilter = searchMainFilter,
                    results = searchResults,
                    onQueryChange = { mainViewModel.setSearchQuery(it) },
                    onFilterChange = { mainViewModel.setSearchMainFilter(it) },
                    onBack = { navController.popBackStack() },
                    onOpenQuoteDetail = { id -> navController.navigate(AppRoutes.detailRoute(id)) },
                    onOpenPoster = { id -> navController.navigate(AppRoutes.posterRoute(id)) },
                    onToggleFavorite = { mainViewModel.toggleFavorite(it) },
                    onShowMessage = showMessage,
                  )
                }

                composable(
                  route = AppRoutes.ROUTE_MOOD,
                  arguments = listOf(navArgument("moodCode") { type = NavType.StringType }),
                ) { entry ->
                  val initialMoodCode = entry.arguments?.getString("moodCode")?.let(Uri::decode).orEmpty()
                  var activeMood by remember(initialMoodCode) {
                    mutableStateOf(MoodType.fromCode(initialMoodCode))
                  }
                  val moodQuotes by
                    mainViewModel
                      .observeByMood(activeMood)
                      .collectAsStateWithLifecycle(initialValue = emptyList())

                  MoodQuotesScreen(
                    selectedMood = activeMood,
                    quotes = moodQuotes,
                    onSelectMood = { activeMood = it },
                    onBack = { navController.popBackStack() },
                    onOpenQuoteDetail = { id -> navController.navigate(AppRoutes.detailRoute(id)) },
                    onOpenPoster = { id -> navController.navigate(AppRoutes.posterRoute(id)) },
                    onToggleFavorite = { mainViewModel.toggleFavorite(it) },
                    onShowMessage = showMessage,
                  )
                }

                composable(
                  route = AppRoutes.ROUTE_DETAIL,
                  arguments = listOf(navArgument("quoteId") { type = NavType.StringType }),
                ) { entry ->
                  val quoteId = entry.arguments?.getString("quoteId")?.let(Uri::decode).orEmpty()
                  val quote by
                    mainViewModel
                      .observeQuoteById(quoteId)
                      .collectAsStateWithLifecycle(initialValue = null)
                  val similarQuotes by
                    mainViewModel
                      .observeSimilarQuotes(quoteId)
                      .collectAsStateWithLifecycle(initialValue = emptyList())
                  val assignedFolderIds by
                    mainViewModel
                      .observeFolderIdsForQuote(quoteId)
                      .collectAsStateWithLifecycle(initialValue = emptyList())

                  QuoteDetailScreen(
                    quote = quote,
                    similarQuotes = similarQuotes,
                    folders = foldersWithCounts,
                    assignedFolderIds = assignedFolderIds,
                    isInitialLoading = allQuotes.isEmpty(),
                    onBack = { navController.popBackStack() },
                    onToggleFavorite = { mainViewModel.toggleFavorite(it) },
                    onOpenPoster = { id -> navController.navigate(AppRoutes.posterRoute(id)) },
                    onOpenQuoteDetail = { id ->
                      if (id.isNotBlank() && id != quoteId) {
                        navController.navigate(AppRoutes.detailRoute(id)) {
                          popUpTo(AppRoutes.ROUTE_DETAIL) { inclusive = true }
                          launchSingleTop = true
                        }
                      }
                    },
                    onCreateFolder = { mainViewModel.createFavoriteFolder(it) },
                    onSetFolderMembership = { folderId, qId, include ->
                      mainViewModel.setQuoteFolderMembership(folderId, qId, include)
                    },
                    onShowMessage = showMessage,
                  )
                }

                composable(
                  route = AppRoutes.ROUTE_POSTER,
                  arguments = listOf(navArgument("quoteId") { type = NavType.StringType }),
                ) { entry ->
                  val initialPosterQuoteId = entry.arguments?.getString("quoteId")?.let(Uri::decode).orEmpty()
                  var activePosterQuoteId by rememberSaveable(initialPosterQuoteId) {
                    mutableStateOf(initialPosterQuoteId)
                  }
                  val quote by
                    mainViewModel
                      .observeQuoteById(activePosterQuoteId)
                      .collectAsStateWithLifecycle(initialValue = null)

                  PosterStudioScreen(
                    quote = quote,
                    availableQuotes = allQuotes,
                    initialShowTopLogo = preferences.posterShowTopLogo,
                    onSetShowTopLogo = { mainViewModel.setPosterShowTopLogo(it) },
                    onSelectQuote = { selectedId ->
                      if (selectedId.isNotBlank()) {
                        activePosterQuoteId = selectedId
                      }
                    },
                    onOpenCustomCreator = {
                      val key = CreatorLaunchBridge.put(CreatorLaunchRequest.NewBlankCanvas)
                      navController.navigate(AppRoutes.customCreatorRoute(launchKey = key))
                    },
                    onOpenProLayerEditor = { config ->
                      val key = CreatorLaunchBridge.put(CreatorLaunchRequest.FromPosterConfig(config))
                      navController.navigate(AppRoutes.customCreatorRoute(launchKey = key))
                    },
                    onBack = { navController.popBackStack() },
                    onShowMessage = showMessage,
                  )
                }

                composable(
                  route = AppRoutes.ROUTE_CUSTOM_CREATOR,
                  arguments =
                    listOf(
                      navArgument("projectId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                      },
                      navArgument("launchKey") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                      },
                    ),
                ) { entry ->
                  val projectId = entry.arguments?.getString("projectId")?.let(Uri::decode)
                  val launchKey = entry.arguments?.getString("launchKey")?.let(Uri::decode)
                  CustomCreatorScreen(
                    availableQuotes = allQuotes,
                    initialProjectId = projectId,
                    initialLaunchKey = launchKey,
                    onOpenGallery = { navController.navigate(AppRoutes.ROUTE_MY_CREATIONS) },
                    onBack = { navController.popBackStack() },
                    onShowMessage = showMessage,
                  )
                }

                composable(AppRoutes.ROUTE_MY_CREATIONS) {
                  MyCreationsGalleryScreen(
                    onOpenNewCreator = {
                      val key = CreatorLaunchBridge.put(CreatorLaunchRequest.NewBlankCanvas)
                      navController.navigate(AppRoutes.customCreatorRoute(launchKey = key)) {
                        launchSingleTop = true
                      }
                    },
                    onEditProject = { projectId ->
                      navController.navigate(AppRoutes.customCreatorRoute(projectId = projectId))
                    },
                    onBack = { navController.popBackStack() },
                    onShowMessage = showMessage,
                  )
                }
              }
            }
          }
        }
      }
      }

      // Branded Pakpak Splash Overlay
      PakpakSplashOverlay(
        visible = showSplash,
        reduceMotion = reduceMotion,
        isDataReady = isStartupReady,
        onFirstFrameDrawn = { isSplashFirstFrameDrawn = true },
      )
    }
  }
}

@Composable
private fun AnimatedNavTabIcon(
  selected: Boolean,
  selectedIcon: ImageVector,
  unselectedIcon: ImageVector,
  reduceMotion: Boolean,
) {
  val iconScale by
    animateFloatAsState(
      targetValue = if (selected && !reduceMotion) 1.10f else 1f,
      animationSpec = if (reduceMotion) snap() else tween(durationMillis = 170, easing = FastOutSlowInEasing),
      label = "nav_tab_scale",
    )
  Crossfade(
    targetState = selected,
    animationSpec = if (reduceMotion) snap() else tween(durationMillis = 150),
    modifier = Modifier.graphicsLayer {
      scaleX = iconScale
      scaleY = iconScale
    },
    label = "nav_tab_crossfade",
  ) { isSelected ->
    Icon(
      imageVector = if (isSelected) selectedIcon else unselectedIcon,
      contentDescription = null,
    )
  }
}
