package com.moviehub.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import com.moviehub.ui.theme.LocalReduceMotion
import kotlinx.coroutines.delay
import com.moviehub.ui.theme.rememberWindowDimensions
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.CompositionLocalProvider
import dev.chrisbanes.haze.rememberHazeState
import dev.chrisbanes.haze.hazeSource
import com.moviehub.ui.longpress.LocalLongPressHazeState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moviehub.core.model.CatalogRow
import com.moviehub.core.model.MediaItem
import com.moviehub.core.registry.PluginRegistry
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Extension
import com.moviehub.ui.components.EmptyState
import com.moviehub.ui.components.SnapWheelSelector
import com.moviehub.ui.components.CompactErrorState
import com.moviehub.ui.components.ContentRow
import com.moviehub.ui.components.ContinueWatchingRow
import com.moviehub.ui.components.ErrorState
import com.moviehub.ui.components.HeroCarousel
import com.moviehub.ui.details.sheets.MediaDetailsActionSheet
import com.moviehub.ui.details.sheets.SheetScreen
import com.moviehub.ui.components.rememberHeroStretchState
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.moviehub.ui.components.LocalSnackbarController
import com.moviehub.ui.components.OfflineBanner
import com.moviehub.ui.library.components.AddToPlaylistSheet
import com.moviehub.ui.longpress.LongPressHost
import com.moviehub.ui.longpress.SheetActions
import com.moviehub.ui.longpress.UserReaction
import com.moviehub.ui.longpress.toSheetItem
import com.moviehub.ui.components.TopHeaderBar
import com.moviehub.ui.components.TopTenRow

import com.moviehub.ui.components.DonationReminderDialog
import com.moviehub.data.common.DonationConfig
import com.moviehub.data.preferences.PreferencesRepository
import com.moviehub.data.update.AppUpdateManager
import com.moviehub.data.update.UpdateCheckResult
import com.moviehub.ui.components.UpdateDialog

import kotlinx.coroutines.flow.first
import com.moviehub.ui.navigation.ObserveScrollForNavbar
import com.moviehub.ui.theme.adaptiveHorizontalSafePadding
import com.moviehub.ui.theme.LocalAmoledMode
import com.moviehub.ui.theme.LocalNavigationLayout
import com.moviehub.ui.theme.Dimens
import com.moviehub.ui.theme.EuthopiarColors
import com.moviehub.ui.theme.Motion
import com.moviehub.ui.theme.gpuStaggeredEntrance
import com.moviehub.ui.theme.headerMotionGraphics
import com.moviehub.ui.theme.LiquidBackdropController
import com.moviehub.ui.theme.QuietRecedeMotionTokens
import com.moviehub.ui.theme.liquidBackdropSource
import androidx.compose.ui.draw.drawWithContent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onMediaClick: (MediaItem) -> Unit,
    onContinueWatchingClick: ((com.moviehub.data.local.PlaybackHistoryEntity) -> Unit)? = null,
    onPlayHero: ((MediaItem, com.moviehub.data.local.PlaybackHistoryEntity?) -> Unit)? = null,
    onNavigateToPluginManager: (() -> Unit)? = null,
    onOpenGiftBox: (() -> Unit)? = null,
    viewModel: HomeViewModel = viewModel(),
    registry: PluginRegistry = PluginRegistry.Default,
    liquidBackdropController: LiquidBackdropController? = null,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val continueWatching by viewModel.continueWatching.collectAsState()
    val continueWatchingRemovalStates by viewModel.continueWatchingRemovalStates.collectAsState()
    val isContinueWatchingClearing by viewModel.isContinueWatchingClearing.collectAsState()
    val isContinueWatchingShelfCollapsed by viewModel.isContinueWatchingShelfCollapsed.collectAsState()
    val keepContinueWatchingShelfAlive by viewModel.keepContinueWatchingShelfAlive.collectAsState()
    val universalTopTen by viewModel.universalTopTen.collectAsState()
    val playbackHistoryMap by viewModel.playbackHistoryMap.collectAsState()
    val bookmarkedIds by viewModel.bookmarkedIds.collectAsState()
    val watchlistItems by viewModel.watchlistItems.collectAsState()
    val watchlistStatusMap by viewModel.watchlistStatusMap.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val top10Style by viewModel.top10Style.collectAsState()
    val sectionLabelStyle by viewModel.sectionLabelStyle.collectAsState()
    val longPressStyle by viewModel.longPressStyle.collectAsState()
    val mediaReactions by viewModel.mediaReactions.collectAsState()
    val snackbarController = LocalSnackbarController.current
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val isProgressiveLoading by viewModel.isProgressiveLoading.collectAsState()
    val isAnimeLoading by viewModel.isAnimeLoading.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    var quickActionItem by remember { mutableStateOf<MediaItem?>(null) }
    var addToPlaylistMedia by remember { mutableStateOf<MediaItem?>(null) }
    var watchlistSheetMedia by remember { mutableStateOf<MediaItem?>(null) }

    val preferencesRepository = remember(context) { PreferencesRepository.getInstance(context) }
    val appUpdateManager = remember(context) { AppUpdateManager.getInstance(context) }
    val updateCheckResult by appUpdateManager.updateState.collectAsState()
    val apkDownloadState by appUpdateManager.downloadState.collectAsState()
    val updateDismissedThisSession by appUpdateManager.dialogDismissedThisSession.collectAsState()

    LaunchedEffect(Unit) {
        if (updateCheckResult is UpdateCheckResult.Idle) {
            appUpdateManager.checkForUpdates(forceManual = false)
        }
    }
    var showDonationDialog by remember { mutableStateOf(false) }
    var showClearContinueWatchingDialog by remember { mutableStateOf(false) }
    var isHeaderVisible by remember { mutableStateOf(true) }

    // Notify AppLaunchCoordinator when Home catalog data is ready for dynamic early release
    LaunchedEffect(uiState) {
        if (uiState is HomeUiState.Success) {
            com.moviehub.ui.splash.AppLaunchCoordinator.notifyHomeDataReady()
        } else if (uiState is HomeUiState.Error) {
            com.moviehub.ui.splash.AppLaunchCoordinator.notifyHomeDataReady()
        }
    }



    // Home Donation Reminder Evaluation (New Install first content load, Post-App Update, 24-Hour Cooldown)
    var donationEvaluatedThisSession by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        if (donationEvaluatedThisSession) return@LaunchedEffect
        // Must wait until home page gets loaded with content for the first time
        if (uiState !is HomeUiState.Success) return@LaunchedEffect

        // Smooth settling delay after home rails and hero render
        delay(1800L)

        val currentVersion = runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
        }.getOrDefault("1.0.0")
        val lastSavedVersion = preferencesRepository.lastAppVersion.first()
        val lastPrompt = preferencesRepository.lastDonationPromptTimestamp.first()
        val now = System.currentTimeMillis()

        val isSheetActive = quickActionItem != null ||
            addToPlaylistMedia != null ||
            watchlistSheetMedia != null

        if (isSheetActive) {
            return@LaunchedEffect
        }

        // Trigger conditions:
        // 1. New installers after onboarding and content loaded for the first time (lastPrompt == 0L)
        // 2. After application update (lastSavedVersion is set and differs from currentVersion)
        // 3. 24-hour recurring cooldown expired
        // 4. System clock skew recovery
        val isNewInstallFirstContent = (lastPrompt == 0L)
        val isPostAppUpdate = (lastSavedVersion.isNotBlank() && lastSavedVersion != currentVersion)
        val isCooldownExpired = (lastPrompt > 0L && (now - lastPrompt >= DonationConfig.COOLDOWN_MS))
        val isClockSkew = (lastPrompt > now)

        if (isNewInstallFirstContent || isPostAppUpdate || isCooldownExpired || isClockSkew) {
            preferencesRepository.setLastDonationPromptTimestamp(now)
            preferencesRepository.setLastAppVersion(currentVersion)
            showDonationDialog = false
            donationEvaluatedThisSession = true
        } else {
            // Keep app version up-to-date even when donation popup is not triggered
            if (lastSavedVersion != currentVersion) {
                preferencesRepository.setLastAppVersion(currentVersion)
            }
            donationEvaluatedThisSession = true
        }
    }
    val lazyListState = rememberLazyListState()
    var prevHeaderScrollIndex by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    var prevHeaderScrollOffset by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    LaunchedEffect(lazyListState) {
        androidx.compose.runtime.snapshotFlow {
            lazyListState.firstVisibleItemIndex to lazyListState.firstVisibleItemScrollOffset
        }.collect { (index, offset) ->
            if (index == 0 && offset < 60) {
                isHeaderVisible = true
            } else if (index > prevHeaderScrollIndex) {
                isHeaderVisible = false
            } else if (index < prevHeaderScrollIndex) {
                isHeaderVisible = true
            } else {
                val delta = offset - prevHeaderScrollOffset
                if (delta > 24) isHeaderVisible = false
                else if (delta < -24) isHeaderVisible = true
            }
            prevHeaderScrollIndex = index
            prevHeaderScrollOffset = offset
        }
    }
    val navbarVisible = com.moviehub.ui.navigation.LocalNavbarVisible.current
    val shouldHideHomeNavbar =
        showDonationDialog ||
        quickActionItem != null ||
        addToPlaylistMedia != null ||
        watchlistSheetMedia != null

    androidx.compose.runtime.DisposableEffect(shouldHideHomeNavbar) {
        navbarVisible.value = !shouldHideHomeNavbar
        onDispose {
            navbarVisible.value = true
        }
    }

    if (!shouldHideHomeNavbar) {
        ObserveScrollForNavbar(lazyListState)
    }
    val windowDimensions = rememberWindowDimensions()
    val heroPlayFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }

    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisible = lazyListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total = lazyListState.layoutInfo.totalItemsCount
            total > 0 && lastVisible >= total - 3
        }
    }
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) {
            viewModel.loadMoreRails()
        }
    }

    LaunchedEffect(windowDimensions.isTV, uiState) {
        if (windowDimensions.isTV && uiState is HomeUiState.Success) {
            kotlinx.coroutines.delay(120)
            try {
                heroPlayFocusRequester.requestFocus()
            } catch (_: Exception) {}
        }
    }

    val tabReselectionEvents = com.moviehub.ui.navigation.LocalTabReselection.current
    LaunchedEffect(tabReselectionEvents) {
        tabReselectionEvents.collect { tab ->
            if (tab == com.moviehub.ui.navigation.NavTab.HOME) {
                if (lazyListState.firstVisibleItemIndex > 0 || lazyListState.firstVisibleItemScrollOffset > 0) {
                    lazyListState.animateScrollToItem(0)
                }
            }
        }
    }

    val isHeroOffScreen by remember {
        derivedStateOf {
            lazyListState.firstVisibleItemIndex > 0
        }
    }
    val density = androidx.compose.ui.platform.LocalDensity.current
    val heroScrollOffsetPx by remember {
        derivedStateOf {
            if (lazyListState.firstVisibleItemIndex == 0) {
                lazyListState.firstVisibleItemScrollOffset.toFloat()
            } else {
                1000f
            }
        }
    }
    val headerScrollFraction by remember {
        derivedStateOf {
            com.moviehub.ui.theme.EuthopiarHeaderTokens.scrollRevealFraction(
                scrollOffsetPx = heroScrollOffsetPx,
                distancePx = with(density) {
                    com.moviehub.ui.theme.EuthopiarHeaderTokens.ScrollTransitionDistance.toPx()
                }
            )
        }
    }

    val homeHazeState = rememberHazeState()

    val isAmoled = LocalAmoledMode.current
    val isReducedMotion = LocalReduceMotion.current
    val screenBg = if (isAmoled) EuthopiarColors.AmoledBackground else EuthopiarColors.Background
    val navLayout = LocalNavigationLayout.current
    val isIgnitionActive by com.moviehub.ui.splash.AppLaunchCoordinator.isIgnitionActive.collectAsState()
    val revealedRowKeys = remember { mutableSetOf<Any>() }

    CompositionLocalProvider(LocalLongPressHazeState provides homeHazeState) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(screenBg)
        ) {
            // Screen content behind the sheet & sticky header (single shared Haze + GPU backdrop source).
            // Place background INSIDE hazeSource/liquidBackdropSource so captured layers stay opaque (alpha = 1).
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (isIgnitionActive && !isReducedMotion) {
                            Modifier
                                .graphicsLayer {
                                    val p = com.moviehub.ui.splash.AppLaunchCoordinator.homeRevealFraction.floatValue
                                    if (p >= 0.999f) {
                                        scaleX = 1f
                                        scaleY = 1f
                                        alpha = 1f
                                        return@graphicsLayer
                                    }
                                    val eased = 1f - (1f - p) * (1f - p) * (1f - p)
                                    val s = com.moviehub.ui.splash.AppIgnitionTokens.HomeRevealInitialScale +
                                        (1f - com.moviehub.ui.splash.AppIgnitionTokens.HomeRevealInitialScale) * eased
                                    scaleX = s
                                    scaleY = s
                                    alpha = (p * 1.45f).coerceIn(0f, 1f)
                                }
                                .drawWithContent {
                                    drawContent()
                                    val p = com.moviehub.ui.splash.AppLaunchCoordinator.homeRevealFraction.floatValue
                                    if (p < 0.999f) {
                                        drawRect(Color.Black, alpha = (1f - p) * (1f - p) * 0.55f)
                                    }
                                }
                        } else {
                            Modifier
                        }
                    )
                    .hazeSource(state = homeHazeState)
                    .liquidBackdropSource(
                        controller = liquidBackdropController,
                        active = liquidBackdropController != null
                    )
                    .background(screenBg)
            ) {
        Crossfade(
            targetState = uiState,
            animationSpec = if (isReducedMotion || isIgnitionActive) {
                snap()
            } else {
                tween(durationMillis = Motion.DurationEnter, easing = Motion.EaseOutQuint)
            },
            label = "HomeScreenTransition"
        ) { state ->
            when (state) {
                is HomeUiState.Loading -> {
                    // Keep canvas quiet obsidian; show subtle spinner once splash ignition completes
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(screenBg),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!isIgnitionActive) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                color = EuthopiarColors.TextWhite72,
                                strokeWidth = Dimens.spacing2
                            )
                        }
                    }
                }

                is HomeUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .adaptiveHorizontalSafePadding()
                            .padding(bottom = navLayout.recommendedBottomContentPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        if (state.error is com.moviehub.ui.util.UserError.NoSources) {
                            EmptyState(
                                icon = Icons.Outlined.Extension,
                                title = "No sources yet",
                                message = "Add a source to start watching.",
                                actionLabel = if (onNavigateToPluginManager != null) "Browse Sources" else null,
                                onActionClick = onNavigateToPluginManager
                            )
                        } else {
                            ErrorState(
                                error = state.error,
                                onRetry = { viewModel.loadCatalog() }
                            )
                        }
                    }
                }

                is HomeUiState.Success -> {
                    if (state.filteredRows.isEmpty() && state.heroItems.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .adaptiveHorizontalSafePadding()
                                .padding(bottom = navLayout.recommendedBottomContentPadding),
                            contentAlignment = Alignment.Center
                        ) {
                            EmptyState(
                                icon = Icons.Outlined.Extension,
                                title = "No sources yet",
                                message = "Add a source to start watching.",
                                actionLabel = if (onNavigateToPluginManager != null) "Browse Sources" else null,
                                onActionClick = onNavigateToPluginManager
                            )
                        }
                    } else {
                        val heroItemCount = state.heroItems.size
                        val pagerState = rememberPagerState(
                            initialPage = remember(heroItemCount) {
                                if (heroItemCount > 1) (1000 / 2) * heroItemCount else 0
                            },
                            pageCount = { if (heroItemCount > 1) heroItemCount * 1000 else heroItemCount.coerceAtLeast(1) }
                        )
                    val rankedTop10Row = remember(state.filteredRows) {
                        state.filteredRows.firstOrNull { row ->
                            val t = row.title.trim().lowercase()
                            (t == "top 10" || t.startsWith("top 10") || t.startsWith("top ten") || t == "top 10 today") &&
                            row.items.size >= 5
                        }
                    }
                    val topTenDisplayItems = remember(universalTopTen, rankedTop10Row) {
                        if (universalTopTen.isNotEmpty()) universalTopTen.take(10) else rankedTop10Row?.items?.take(10) ?: emptyList()
                    }
                    val displayContentRows = remember(state.filteredRows, rankedTop10Row, topTenDisplayItems) {
                        val base = if (rankedTop10Row != null) {
                            state.filteredRows.filter { it.title != rankedTop10Row.title }
                        } else {
                            state.filteredRows
                        }
                        deduplicateProminentRows(
                            topTenItems = topTenDisplayItems,
                            rows = base,
                            maxRowsToFilter = 3
                        )
                    }

                    val heroStretchState = rememberHeroStretchState(
                        listState = lazyListState,
                        onRefresh = null
                    )
                    val isFeedScrolling by remember {
                        derivedStateOf {
                            lazyListState.isScrollInProgress || heroStretchState.stretchPx > 0f
                        }
                    }
                    val heroStretchModifier = if (state.heroItems.isNotEmpty()) {
                        Modifier.nestedScroll(heroStretchState.nestedScrollConnection)
                    } else {
                        Modifier
                    }

                    val currentTabIndex = state.availableTabs.indexOf(selectedTab).coerceAtLeast(0)
                    val rowsForTab = state.rowsByTab[selectedTab] ?: displayContentRows
                    val rankedTop10 = remember(rowsForTab) {
                        rowsForTab.firstOrNull { row ->
                            val t = row.title.trim().lowercase()
                            (t == "top 10" || t.startsWith("top 10") || t.startsWith("top ten") || t == "top 10 today") &&
                            row.items.size >= 5
                        }
                    }
                    val topTenForTab = remember(selectedTab, universalTopTen, rankedTop10) {
                        if (universalTopTen.isNotEmpty()) {
                            universalTopTen.take(10)
                        } else {
                            rankedTop10?.items?.take(10) ?: emptyList()
                        }
                    }
                    val contentRowsForTab = remember(rowsForTab, rankedTop10, topTenForTab) {
                        val base = if (rankedTop10 != null) {
                            rowsForTab.filter { it.title != rankedTop10.title }
                        } else {
                            rowsForTab
                        }
                        val distinctRows = base.distinctBy { "${it.title}_${it.subtitle.orEmpty()}_${it.eyebrow.orEmpty()}" }
                        deduplicateProminentRows(
                            topTenItems = topTenForTab,
                            rows = distinctRows,
                            maxRowsToFilter = 3
                        )
                    }

                    Box(
                        modifier = Modifier.fillMaxSize()
                    ) {

                        val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                        val lazyTopPadding = if (state.heroItems.isEmpty()) {
                            statusBarTop + Dimens.spacing56 + Dimens.spacing16
                        } else {
                            0.dp
                        }

                        @OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
                        androidx.compose.runtime.CompositionLocalProvider(
                            androidx.compose.foundation.LocalOverscrollConfiguration provides null
                        ) {
                            LazyColumn(
                                state = lazyListState,
                                contentPadding = PaddingValues(top = lazyTopPadding),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(heroStretchModifier)
                            ) {
                            // 1. Apple TV Style Hero Carousel
                            if (state.heroItems.isNotEmpty()) {
                                item(key = "hero_carousel", contentType = "hero") {
                                    HeroCarousel(
                                        items = state.heroItems,
                                        pagerState = pagerState,
                                        bookmarkedIds = bookmarkedIds,
                                        playbackMap = playbackHistoryMap,
                                        onPlayClick = { item, history ->
                                            if (onPlayHero != null) {
                                                onPlayHero(item, history)
                                            } else if (history != null && onContinueWatchingClick != null) {
                                                onContinueWatchingClick(history)
                                            } else {
                                                onMediaClick(item)
                                            }
                                        },
                                        onDetailsClick = { onMediaClick(it) },
                                        onBookmarkClick = { watchlistSheetMedia = it },
                                        isOffScreen = isHeroOffScreen || isIgnitionActive,
                                        isFeedScrolling = { isFeedScrolling },
                                        playFocusRequester = heroPlayFocusRequester,
                                        stretchPx = { heroStretchState.stretchPx },
                                        scrollOffsetPx = { heroScrollOffsetPx }
                                    )
                                }
                            }

                            // 2. Category Snap Wheel Selector
                            if (state.availableTabs.size > 1) {
                                item(key = "category_tabs", contentType = "snap_wheel") {
                                    SnapWheelSelector(
                                        options = state.availableTabs.map { it.label },
                                        selectedIndex = currentTabIndex,
                                        onSelected = { index ->
                                            if (index in state.availableTabs.indices) {
                                                viewModel.selectTab(state.availableTabs[index])
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = Dimens.spacing8)
                                    )
                                }
                            }

                            // 3. Continue Watching Row
                            if (continueWatching.isNotEmpty() || keepContinueWatchingShelfAlive) {
                                item(key = "continue_watching", contentType = "continue_watching") {
                                    AnimatedVisibility(
                                        visible = !isContinueWatchingShelfCollapsed && continueWatching.isNotEmpty(),
                                        enter = expandVertically(
                                            animationSpec = if (isReducedMotion) {
                                                QuietRecedeMotionTokens.ReduceMotionShelfSpec
                                            } else {
                                                QuietRecedeMotionTokens.ShelfExpandSpring
                                            }
                                        ) + fadeIn(
                                            animationSpec = tween(durationMillis = if (isReducedMotion) 120 else 220)
                                        ),
                                        exit = shrinkVertically(
                                            animationSpec = if (isReducedMotion) {
                                                QuietRecedeMotionTokens.ReduceMotionShelfSpec
                                            } else {
                                                QuietRecedeMotionTokens.ShelfCollapseSpring
                                            }
                                        ) + fadeOut(
                                            animationSpec = tween(durationMillis = if (isReducedMotion) 120 else 180)
                                        )
                                    ) {
                                        ContinueWatchingRow(
                                            items = continueWatching,
                                            sectionLabelStyle = sectionLabelStyle,
                                            removalStates = continueWatchingRemovalStates,
                                            isClearingAll = isContinueWatchingClearing,
                                            onItemClick = { item ->
                                                if (onContinueWatchingClick != null) {
                                                    onContinueWatchingClick(item)
                                                } else {
                                                    val type = if (item.seasonNumber != null) {
                                                        com.moviehub.core.model.MediaType.TV_SERIES
                                                    } else {
                                                        com.moviehub.core.model.MediaType.MOVIE
                                                    }
                                                    onMediaClick(
                                                        MediaItem(
                                                            id = item.mediaId,
                                                            title = item.title,
                                                            url = "",
                                                            posterUrl = item.posterUrl,
                                                            backdropUrl = item.backdropUrl,
                                                            type = type
                                                        )
                                                    )
                                                }
                                            },
                                            onDeleteItem = { item ->
                                                viewModel.requestRemoveFromContinueWatchingWithUndo(
                                                    id = item.id,
                                                    reduceMotion = isReducedMotion
                                                ) { undo ->
                                                    snackbarController.show(
                                                        message = "Removed from Continue Watching",
                                                        actionLabel = "Undo",
                                                        durationMillis = 5000L
                                                    ) { undo() }
                                                }
                                            },
                                            onClearAllWithVisibleIds = { _ ->
                                                showClearContinueWatchingDialog = true
                                            },
                                            modifier = Modifier.gpuStaggeredEntrance(
                                                key = "persistent_continue_watching",
                                                index = 0,
                                                revealedKeys = revealedRowKeys
                                            )
                                        )
                                    }
                                }
                            }

                            // 3.5 My List / Watchlist Row
                            if (watchlistItems.isNotEmpty()) {
                                item(key = "watchlist_row", contentType = "watchlist") {
                                    ContentRow(
                                        row = com.moviehub.core.model.CatalogRow(
                                            title = "My List",
                                            items = watchlistItems,
                                            subtitle = "Your saved movies & shows",
                                            eyebrow = "Watchlist"
                                        ),
                                        sectionLabelStyle = sectionLabelStyle,
                                        onItemClick = { onMediaClick(it) },
                                        onItemLongClick = { quickActionItem = it },
                                        modifier = Modifier
                                            .animateItem(
                                                fadeInSpec = null,
                                                fadeOutSpec = null,
                                                placementSpec = if (isReducedMotion) {
                                                    QuietRecedeMotionTokens.ReduceMotionPlacementSpec
                                                } else {
                                                    spring(dampingRatio = 1.0f, stiffness = 280f)
                                                }
                                            )
                                            .gpuStaggeredEntrance(
                                                key = "persistent_watchlist",
                                                index = 1,
                                                revealedKeys = revealedRowKeys
                                            )
                                    )
                                }
                            }

                            // 4. Universal TMDB Top 10 today Row
                            if (topTenForTab.isNotEmpty()) {
                                item(key = "universal_top_10", contentType = "top_10") {
                                    TopTenRow(
                                        title = if (selectedTab == HomeFilterTab.ANIME) "Top 10 Anime today" else "Top 10 today",
                                        items = topTenForTab,
                                        style = top10Style,
                                        sectionLabelStyle = sectionLabelStyle,
                                        subtitle = "Updated daily",
                                        eyebrow = "This week",
                                        onItemClick = { onMediaClick(it) },
                                        onItemLongClick = { quickActionItem = it },
                                        modifier = Modifier
                                            .animateItem(
                                                fadeInSpec = null,
                                                fadeOutSpec = null,
                                                placementSpec = if (isReducedMotion) {
                                                    QuietRecedeMotionTokens.ReduceMotionPlacementSpec
                                                } else {
                                                    spring(dampingRatio = 1.0f, stiffness = 280f)
                                                }
                                            )
                                            .gpuStaggeredEntrance(
                                                key = "top_10_$selectedTab",
                                                index = 2,
                                                revealedKeys = revealedRowKeys
                                            )
                                    )
                                }
                            }

                            if (selectedTab == HomeFilterTab.ANIME && contentRowsForTab.isEmpty() && isAnimeLoading) {
                                item(key = "anime_tab_loader", contentType = "loader") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(120.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(28.dp),
                                            strokeWidth = 2.dp
                                        )
                                    }
                                }
                            }

                            // 5. Multi-Category Content Rows (Progressively Loaded & Virtualized)
                            itemsIndexed(
                                items = contentRowsForTab,
                                key = { _, row -> "stremio_${row.title}_${row.subtitle.orEmpty()}_${row.eyebrow.orEmpty()}" },
                                contentType = { _, _ -> "catalog_row" }
                            ) { index, row ->
                                val rowKey = "${selectedTab}_${row.title}_${row.subtitle.orEmpty()}"
                                val stagger = index + 3
                                if (row.items.isEmpty()) {
                                    CompactErrorState(
                                        message = "Could not load ${row.title}",
                                        onRetry = { viewModel.refreshCatalog() },
                                        modifier = Modifier.gpuStaggeredEntrance(
                                            key = rowKey,
                                            index = stagger,
                                            revealedKeys = revealedRowKeys
                                        )
                                    )
                                } else {
                                    ContentRow(
                                        row = row,
                                        sectionLabelStyle = sectionLabelStyle,
                                        onItemClick = { onMediaClick(it) },
                                        onItemLongClick = { quickActionItem = it },
                                        modifier = Modifier.gpuStaggeredEntrance(
                                            key = rowKey,
                                            index = stagger,
                                            revealedKeys = revealedRowKeys
                                        )
                                    )
                                }
                            }

                            // Progressive rail loading indicator if more rails are fetching
                            if (isProgressiveLoading) {
                                item(key = "progressive_rail_loader", contentType = "loader") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(80.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            color = EuthopiarColors.TextWhite72,
                                            strokeWidth = Dimens.spacing2,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                            }

                            // Bottom Spacer for Navigation Bar clearance (from LocalNavigationLayout)
                            item(key = "home_bottom_spacer", contentType = "spacer") {
                                Spacer(modifier = Modifier.height(navLayout.recommendedBottomContentPadding))
                            }
                        }
                    }
                }
            }
        }
    }
    }
    } // Close Box(hazeSource)

        val isPreviewActive = quickActionItem != null
        val activeGlassStyle = com.moviehub.ui.theme.LocalGlassStyle.current
        val headerVisibilityProgress = com.moviehub.ui.theme.animateHeaderVisibilityProgress(
            visible = !isPreviewActive,
            glassStyle = activeGlassStyle,
            reduceMotion = isReducedMotion
        )

        // Pinned Top Header Bar, Offline Banner & Update Banner (outside hazeSource, samples homeHazeState)
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .headerMotionGraphics(
                    progress = headerVisibilityProgress,
                    isAppearing = !isPreviewActive,
                    glassStyle = activeGlassStyle,
                    reduceMotion = isReducedMotion
                )
        ) {
            TopHeaderBar(
                registry = registry,
                visible = isHeaderVisible,
                scrollFraction = { headerScrollFraction },
                hazeState = if (isPreviewActive) null else homeHazeState,
                liquidBackdropController = if (isPreviewActive) null else liquidBackdropController
            )
            Box(modifier = Modifier.adaptiveHorizontalSafePadding()) {
                OfflineBanner()
            }
            if (onOpenGiftBox != null) {
                Box(modifier = Modifier.adaptiveHorizontalSafePadding()) {
                    com.moviehub.ui.gifts.HomeGiftBanner(
                        onOpenGiftBox = onOpenGiftBox,
                        hazeState = if (isPreviewActive) null else homeHazeState
                    )
                }
            }
        }

    // Long-Press Quick Actions Host (sits on top of blurred hazeSource content)
    quickActionItem?.let { item ->
        val isBookmarked = item.id in bookmarkedIds
        val reactionStr = mediaReactions[item.id]
        val reaction = UserReaction.fromId(reactionStr)
        val history = playbackHistoryMap[item.id]
        val sheetItem = item.toSheetItem(
            history = history,
            inWatchlist = isBookmarked,
            reaction = reaction
        )

        val actions = SheetActions(
            onPlay = {
                quickActionItem = null
                if (onPlayHero != null) {
                    onPlayHero(item, history)
                } else if (history != null && onContinueWatchingClick != null) {
                    onContinueWatchingClick(history)
                } else {
                    onMediaClick(item)
                }
            },
            onResume = {
                quickActionItem = null
                if (onPlayHero != null) {
                    onPlayHero(item, history)
                } else if (history != null && onContinueWatchingClick != null) {
                    onContinueWatchingClick(history)
                } else {
                    onMediaClick(item)
                }
            },
            onToggleWatchlist = {
                viewModel.toggleBookmark(item)
                snackbarController.show(
                    message = if (isBookmarked) "Removed from watchlist" else "Added to watchlist",
                    actionLabel = "Undo",
                    durationMillis = 4000L
                ) {
                    viewModel.toggleBookmark(item)
                }
            },
            onReact = { nextReaction ->
                viewModel.setMediaReaction(item.id, nextReaction)
            },
            onShare = {
                quickActionItem = null
                val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(android.content.Intent.EXTRA_SUBJECT, item.title)
                    putExtra(android.content.Intent.EXTRA_TEXT, "Watch ${item.title} on Movie Hub")
                }
                context.startActivity(android.content.Intent.createChooser(shareIntent, "Share ${item.title}"))
            },
            onDownload = {
                quickActionItem = null
                onMediaClick(item)
            },
            onOpenDetails = {
                quickActionItem = null
                onMediaClick(item)
            },
            onNotInterested = {
                quickActionItem = null
                snackbarController.show("We'll show fewer recommendations like this")
            },
            onAddToPlaylist = {
                val target = item
                quickActionItem = null
                addToPlaylistMedia = target
            }
        )

        LongPressHost(
            item = sheetItem,
            style = longPressStyle,
            actions = actions,
            onDismiss = { quickActionItem = null }
        )
    }

    addToPlaylistMedia?.let { media ->
        AddToPlaylistSheet(
            mediaId = media.id,
            title = media.title,
            posterUrl = media.posterUrl ?: media.backdropUrl,
            backdropUrl = media.backdropUrl ?: media.posterUrl,
            isTvSeries = media.type == com.moviehub.core.model.MediaType.TV_SERIES,
            year = media.year,
            provider = media.provider,
            hazeState = homeHazeState,
            onDismiss = { addToPlaylistMedia = null },
            onPlaylistAction = { msg -> snackbarController.show(msg) }
        )
    }

    watchlistSheetMedia?.let { media ->
        val currentStatus = watchlistStatusMap[media.id]
        MediaDetailsActionSheet(
            mediaId = media.id,
            title = media.title,
            posterUrl = media.posterUrl ?: media.backdropUrl,
            backdropUrl = media.backdropUrl ?: media.posterUrl,
            isTvSeries = media.type == com.moviehub.core.model.MediaType.TV_SERIES || media.type == com.moviehub.core.model.MediaType.ANIME,
            year = media.year,
            provider = media.provider,
            initialScreen = SheetScreen.WATCHLIST_CATEGORY,
            watchlistStatus = currentStatus,
            hazeState = homeHazeState,
            onSelectWatchlistCategory = { statusKey, label ->
                val isMove = !currentStatus.isNullOrBlank() && currentStatus != statusKey
                val toastMsg = if (isMove) "Moved to $label" else "Added to $label"
                viewModel.setWatchlistStatus(media, statusKey)
                snackbarController.show(toastMsg)
            },
            onRemoveFromWatchlist = {
                val previousStatus = currentStatus ?: "TO_BE_WATCHED"
                viewModel.removeFromWatchlist(media.id)
                snackbarController.show(
                    message = "Removed from watchlist",
                    actionLabel = "Undo",
                    durationMillis = 4000L
                ) {
                    viewModel.setWatchlistStatus(media, previousStatus)
                }
            },
            onPlaylistAction = { msg -> snackbarController.show(msg) },
            onDismiss = { watchlistSheetMedia = null }
        )
    }

    val homeOverlayHost = com.moviehub.ui.components.rememberWindowSafeGlassOverlayHost()

    if (homeOverlayHost != null) {
        com.moviehub.ui.components.RegisterInWindowGlassOverlay(
            host = homeOverlayHost,
            key = "home_donation_reminder_dialog",
            visible = showDonationDialog
        ) { hostHaze ->
            DonationReminderDialog(
                hazeState = hostHaze ?: homeHazeState,
                onDismiss = { showDonationDialog = false }
            )
        }
    } else {
        // Home Donation Reminder Popup
        if (showDonationDialog) {
            DonationReminderDialog(
                hazeState = homeHazeState,
                onDismiss = { showDonationDialog = false }
            )
        }
    }

    if (showClearContinueWatchingDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showClearContinueWatchingDialog = false },
            containerColor = Color(0xFF121216),
            titleContentColor = Color.White,
            textContentColor = Color.White.copy(alpha = 0.78f),
            title = {
                androidx.compose.material3.Text("Clear Continue Watching?")
            },
            text = {
                androidx.compose.material3.Text(
                    "Remove all items from Continue Watching? Your watch history and library will remain intact."
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        showClearContinueWatchingDialog = false
                        viewModel.clearAllContinueWatchingConfirmed()
                    }
                ) {
                    androidx.compose.material3.Text("Clear", color = Color(0xFFE50914))
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    onClick = { showClearContinueWatchingDialog = false }
                ) {
                    androidx.compose.material3.Text("Cancel", color = Color.White.copy(alpha = 0.75f))
                }
            }
        )
    }

    val availableUpdate = updateCheckResult as? UpdateCheckResult.UpdateAvailable
    if (availableUpdate != null && (!updateDismissedThisSession || availableUpdate.isMandatory)) {
        UpdateDialog(
            manifest = availableUpdate.manifest,
            currentVersion = availableUpdate.currentVersion,
            isMandatory = availableUpdate.isMandatory,
            downloadState = apkDownloadState,
            onUpdateNow = { appUpdateManager.startDownloadAndInstall(availableUpdate.manifest) },
            onInstallReady = { path -> appUpdateManager.triggerInstall(path) },
            onDismiss = { appUpdateManager.dismissForSession() }
        )
    }
} // Close outer Box
} // Close CompositionLocalProvider
} // Close fun HomeScreen

/**
 * Removes duplicate content from the Top 10 row and first catalog rows.
 * Uses media type + normalized ID to identify duplicate content.
 */
private fun deduplicateProminentRows(
    topTenItems: List<MediaItem>,
    rows: List<CatalogRow>,
    maxRowsToFilter: Int = 3
): List<CatalogRow> {
    if (rows.isEmpty() || maxRowsToFilter <= 0) return rows

    val seenContentKeys = HashSet<String>()

    fun normalizeId(id: String): String {
        return id.trim()
            .removePrefix("movie_")
            .removePrefix("tv_")
            .lowercase()
    }

    fun contentKey(item: MediaItem): String {
        val id = normalizeId(item.id)
        return if (id.isBlank()) "" else "${item.type.name}:$id"
    }

    topTenItems.forEach { item ->
        val key = contentKey(item)
        if (key.isNotBlank()) seenContentKeys.add(key)
    }

    return rows.mapIndexed { index, row ->
        if (index >= maxRowsToFilter) {
            row
        } else {
            val uniqueItems = row.items.filter { item ->
                val key = contentKey(item)
                if (key.isBlank()) true else seenContentKeys.add(key)
            }
            row.copy(items = uniqueItems)
        }
    }
}
