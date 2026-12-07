package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DownloadForOffline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.local.DownloadStatus
import com.example.domain.model.MediaType
import com.example.ui.navigation.DetailRoute
import com.example.ui.navigation.DownloadsRoute
import com.example.ui.navigation.ExploreRoute
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.PlayerRoute
import com.example.ui.navigation.SettingsRoute
import com.example.ui.navigation.TrailerRoute
import com.example.ui.navigation.WatchlistRoute
import com.example.ui.screens.DetailScreen
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TrailerScreen
import com.example.ui.screens.WatchlistScreen
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.AppleElevatedDark
import com.example.ui.theme.AppleGlassStroke
import com.example.ui.theme.AppleObsidian
import com.example.ui.theme.ApplePureBlack
import com.example.ui.theme.AppleTextPrimary
import com.example.ui.theme.AppleTextSecondary
import com.example.ui.theme.CinnmxTheme
import com.example.ui.viewmodel.DetailViewModel
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        val app = application as CinnmxApplication
        setContent {
            CinnmxApp(container = app.container)
        }
    }
}

private data class TopLevelTab(
    val route: Any,
    val labelAr: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun CinnmxApp(container: AppContainer) {
    val context = LocalContext.current
    val mainViewModel: MainViewModel = viewModel(
        factory = MainViewModel.Factory(context, container)
    )

    val preferences by mainViewModel.preferences.collectAsStateWithLifecycle()
    val homeState by mainViewModel.homeState.collectAsStateWithLifecycle()
    val exploreState by mainViewModel.exploreState.collectAsStateWithLifecycle()
    val watchlist by mainViewModel.watchlist.collectAsStateWithLifecycle()
    val continueWatching by mainViewModel.continueWatching.collectAsStateWithLifecycle()
    val downloads by mainViewModel.downloads.collectAsStateWithLifecycle()
    val searchHistory by mainViewModel.searchHistory.collectAsStateWithLifecycle()
    val storageUsedBytes by mainViewModel.storageUsedBytes.collectAsStateWithLifecycle()

    val isArabic = preferences.isArabic
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val tabs = remember {
        listOf(
            TopLevelTab(HomeRoute, "الرئيسية", "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
            TopLevelTab(ExploreRoute, "تصفح", "Explore", Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_explore"),
            TopLevelTab(WatchlistRoute, "قائمتي", "Library", Icons.Rounded.Bookmark, Icons.Outlined.BookmarkBorder, "nav_watchlist"),
            TopLevelTab(DownloadsRoute, "التحميلات", "Offline", Icons.Rounded.DownloadForOffline, Icons.Outlined.DownloadForOffline, "nav_downloads"),
            TopLevelTab(SettingsRoute, "الإعدادات", "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
        )
    }

    val isTopLevel = currentDestination?.let { dest ->
        dest.hasRoute(HomeRoute::class) ||
            dest.hasRoute(ExploreRoute::class) ||
            dest.hasRoute(WatchlistRoute::class) ||
            dest.hasRoute(DownloadsRoute::class) ||
            dest.hasRoute(SettingsRoute::class)
    } ?: true

    fun navigateTab(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun showToast(msg: String) {
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    CinnmxTheme(darkTheme = true) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ApplePureBlack)
            ) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    containerColor = ApplePureBlack,
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { _ ->
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useRail && isTopLevel) {
                            NavigationRail(
                                containerColor = AppleObsidian,
                                contentColor = AppleTextPrimary,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                tabs.forEach { tab ->
                                    val selected = when (tab.route) {
                                        is HomeRoute -> currentDestination?.hasRoute(HomeRoute::class) == true
                                        is ExploreRoute -> currentDestination?.hasRoute(ExploreRoute::class) == true
                                        is WatchlistRoute -> currentDestination?.hasRoute(WatchlistRoute::class) == true
                                        is DownloadsRoute -> currentDestination?.hasRoute(DownloadsRoute::class) == true
                                        is SettingsRoute -> currentDestination?.hasRoute(SettingsRoute::class) == true
                                        else -> false
                                    }
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTab(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = if (isArabic) tab.labelAr else tab.labelEn
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = if (isArabic) tab.labelAr else tab.labelEn,
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = AppleBlue,
                                            selectedTextColor = AppleBlue,
                                            indicatorColor = AppleBlue.copy(alpha = 0.16f),
                                            unselectedIconColor = AppleTextSecondary,
                                            unselectedTextColor = AppleTextSecondary
                                        ),
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            val bottomInsetPadding = if (isTopLevel && !useRail) 88.dp else 0.dp

                            NavHost(
                                navController = navController,
                                startDestination = HomeRoute,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                composable<HomeRoute> {
                                    HomeScreen(
                                        homeState = homeState,
                                        continueWatching = continueWatching,
                                        downloads = downloads,
                                        isArabic = isArabic,
                                        onRetry = { mainViewModel.loadHome(forceRefresh = true) },
                                        onOpenDetail = { item ->
                                            navController.navigate(
                                                DetailRoute(
                                                    mediaKey = item.mediaKey,
                                                    tmdbId = item.tmdbId,
                                                    aniListId = item.aniListId,
                                                    mediaType = item.mediaType.name
                                                )
                                            )
                                        },
                                        onPlayContinue = { cw ->
                                            val dl = downloads.firstOrNull {
                                                it.mediaKey == cw.mediaKey &&
                                                    it.season == cw.season &&
                                                    it.episode == cw.episode &&
                                                    it.status == DownloadStatus.COMPLETED
                                            }
                                            navController.navigate(
                                                PlayerRoute(
                                                    mediaKey = cw.mediaKey,
                                                    title = cw.title,
                                                    subtitle = cw.episodeTitle.orEmpty(),
                                                    tmdbId = cw.tmdbId,
                                                    aniListId = cw.aniListId,
                                                    mediaType = cw.mediaType,
                                                    season = cw.season,
                                                    episode = cw.episode,
                                                    localFilePath = dl?.localFilePath,
                                                    isHls = dl?.isHls ?: false,
                                                    posterUrl = cw.posterUrl,
                                                    backdropUrl = cw.backdropUrl,
                                                    resumePositionMs = cw.positionMs
                                                )
                                            )
                                        },
                                        onPlayOfflineDownload = { dl ->
                                            navController.navigate(
                                                PlayerRoute(
                                                    mediaKey = dl.mediaKey,
                                                    title = dl.title,
                                                    subtitle = dl.subtitle,
                                                    tmdbId = dl.tmdbId,
                                                    aniListId = dl.aniListId,
                                                    mediaType = dl.mediaType,
                                                    season = dl.season,
                                                    episode = dl.episode,
                                                    localFilePath = dl.localFilePath,
                                                    isHls = dl.isHls,
                                                    posterUrl = dl.posterUrl,
                                                    backdropUrl = dl.backdropUrl
                                                )
                                            )
                                        },
                                        onSeeAllExplore = { cat ->
                                            mainViewModel.selectCategory(cat)
                                            navigateTab(ExploreRoute)
                                        },
                                        bottomContentPadding = bottomInsetPadding
                                    )
                                }

                                composable<ExploreRoute> {
                                    ExploreScreen(
                                        state = exploreState,
                                        genres = mainViewModel.genres,
                                        searchHistory = searchHistory,
                                        isArabic = isArabic,
                                        onQueryChange = mainViewModel::updateSearchQuery,
                                        onSubmitSearch = mainViewModel::submitSearch,
                                        onClearHistory = mainViewModel::clearSearchHistory,
                                        onSelectCategory = mainViewModel::selectCategory,
                                        onSelectGenre = mainViewModel::selectGenre,
                                        onLoadMore = { mainViewModel.loadExplore(reset = false) },
                                        onOpenDetail = { item ->
                                            navController.navigate(
                                                DetailRoute(
                                                    mediaKey = item.mediaKey,
                                                    tmdbId = item.tmdbId,
                                                    aniListId = item.aniListId,
                                                    mediaType = item.mediaType.name
                                                )
                                            )
                                        },
                                        bottomContentPadding = bottomInsetPadding
                                    )
                                }

                                composable<WatchlistRoute> {
                                    WatchlistScreen(
                                        watchlist = watchlist,
                                        continueWatching = continueWatching,
                                        isArabic = isArabic,
                                        onOpenDetail = { item ->
                                            navController.navigate(
                                                DetailRoute(
                                                    mediaKey = item.mediaKey,
                                                    tmdbId = item.tmdbId,
                                                    aniListId = item.aniListId,
                                                    mediaType = item.mediaType.name
                                                )
                                            )
                                        },
                                        onRemoveWatchlist = mainViewModel::removeFromWatchlist,
                                        onPlayContinue = { cw ->
                                            navController.navigate(
                                                PlayerRoute(
                                                    mediaKey = cw.mediaKey,
                                                    title = cw.title,
                                                    subtitle = cw.episodeTitle.orEmpty(),
                                                    tmdbId = cw.tmdbId,
                                                    aniListId = cw.aniListId,
                                                    mediaType = cw.mediaType,
                                                    season = cw.season,
                                                    episode = cw.episode,
                                                    posterUrl = cw.posterUrl,
                                                    backdropUrl = cw.backdropUrl,
                                                    resumePositionMs = cw.positionMs
                                                )
                                            )
                                        },
                                        onRemoveContinue = mainViewModel::removeContinueWatching,
                                        onExploreClick = { navigateTab(ExploreRoute) },
                                        bottomContentPadding = bottomInsetPadding
                                    )
                                }

                                composable<DownloadsRoute> {
                                    DownloadsScreen(
                                        downloads = downloads,
                                        storageUsedBytes = storageUsedBytes,
                                        isArabic = isArabic,
                                        onPlayOffline = { dl ->
                                            navController.navigate(
                                                PlayerRoute(
                                                    mediaKey = dl.mediaKey,
                                                    title = dl.title,
                                                    subtitle = dl.subtitle,
                                                    tmdbId = dl.tmdbId,
                                                    aniListId = dl.aniListId,
                                                    mediaType = dl.mediaType,
                                                    season = dl.season,
                                                    episode = dl.episode,
                                                    localFilePath = dl.localFilePath,
                                                    isHls = dl.isHls,
                                                    posterUrl = dl.posterUrl,
                                                    backdropUrl = dl.backdropUrl
                                                )
                                            )
                                        },
                                        onPause = mainViewModel::pauseDownload,
                                        onResumeOrRetry = mainViewModel::resumeOrRetryDownload,
                                        onDelete = mainViewModel::deleteDownload,
                                        onBrowseClick = { navigateTab(ExploreRoute) },
                                        bottomContentPadding = bottomInsetPadding
                                    )
                                }

                                composable<SettingsRoute> {
                                    SettingsScreen(
                                        preferences = preferences,
                                        onLanguageChange = mainViewModel::setLanguage,
                                        onQualityChange = mainViewModel::setPreferredQuality,
                                        onWifiOnlyChange = mainViewModel::setWifiOnlyDownloads,
                                        onAutoNextChange = mainViewModel::setAutoNextEpisode,
                                        onClearCache = {
                                            mainViewModel.clearAppCache()
                                            showToast(if (isArabic) "تم مسح الذاكرة المؤقتة" else "Cache cleared")
                                        },
                                        onClearDownloads = {
                                            mainViewModel.clearAllDownloads()
                                            showToast(if (isArabic) "تم حذف التحميلات" else "All downloads deleted")
                                        },
                                        bottomContentPadding = bottomInsetPadding
                                    )
                                }

                                composable<DetailRoute> { entry ->
                                    val route = entry.toRoute<DetailRoute>()
                                    val mType = runCatching { MediaType.valueOf(route.mediaType) }
                                        .getOrDefault(MediaType.MOVIE)
                                    val detailVm: DetailViewModel = viewModel(
                                        key = route.mediaKey,
                                        factory = DetailViewModel.Factory(
                                            container = container,
                                            mediaKey = route.mediaKey,
                                            tmdbId = route.tmdbId,
                                            aniListId = route.aniListId,
                                            mediaType = mType
                                        )
                                    )
                                    val detailsState by detailVm.detailsState.collectAsStateWithLifecycle()
                                    val selectedSeason by detailVm.selectedSeason.collectAsStateWithLifecycle()
                                    val episodes by detailVm.episodes.collectAsStateWithLifecycle()
                                    val episodesLoading by detailVm.episodesLoading.collectAsStateWithLifecycle()
                                    val isInWatchlist by detailVm.isInWatchlist.collectAsStateWithLifecycle()
                                    val mediaDownloads by detailVm.mediaDownloads.collectAsStateWithLifecycle()

                                    DetailScreen(
                                        detailsState = detailsState,
                                        selectedSeason = selectedSeason,
                                        episodes = episodes,
                                        episodesLoading = episodesLoading,
                                        isInWatchlist = isInWatchlist,
                                        mediaDownloads = mediaDownloads,
                                        isArabic = isArabic,
                                        onBack = { navController.popBackStack() },
                                        onRetry = { detailVm.loadDetails() },
                                        onToggleWatchlist = { detailVm.toggleWatchlist() },
                                        onSelectSeason = { detailVm.selectSeason(it) },
                                        onWatchNow = { details, ep, offlineDl ->
                                            val epTitle = if (ep != null) {
                                                if (isArabic) "الموسم ${ep.seasonNumber} • الحلقة ${ep.episodeNumber}"
                                                else "S${ep.seasonNumber} • E${ep.episodeNumber}"
                                            } else ""
                                            navController.navigate(
                                                PlayerRoute(
                                                    mediaKey = details.mediaKey,
                                                    title = details.title,
                                                    subtitle = epTitle,
                                                    tmdbId = details.tmdbId,
                                                    aniListId = details.aniListId,
                                                    mediaType = details.mediaType.name,
                                                    season = ep?.seasonNumber,
                                                    episode = ep?.episodeNumber,
                                                    localFilePath = offlineDl?.localFilePath,
                                                    isHls = offlineDl?.isHls ?: false,
                                                    posterUrl = details.posterUrl,
                                                    backdropUrl = details.backdropUrl
                                                )
                                            )
                                        },
                                        onWatchTrailer = { key, title ->
                                            navController.navigate(TrailerRoute(youtubeKey = key, title = title))
                                        },
                                        onDownloadMovie = {
                                            detailVm.downloadMovie(isArabic)
                                            showToast(if (isArabic) "تم بدء التحميل للمشاهدة بدون نت" else "Download started")
                                        },
                                        onDownloadEpisode = { ep ->
                                            detailVm.downloadEpisode(ep, isArabic)
                                            showToast(
                                                if (isArabic) "جاري تحميل الحلقة ${ep.episodeNumber}"
                                                else "Downloading Episode ${ep.episodeNumber}"
                                            )
                                        },
                                        onDownloadSeason = {
                                            detailVm.downloadCurrentSeason(isArabic)
                                            showToast(if (isArabic) "تمت إضافة حلقات الموسم للتحميل" else "Season queued for download")
                                        },
                                        onOpenSimilar = { sim ->
                                            navController.navigate(
                                                DetailRoute(
                                                    mediaKey = sim.mediaKey,
                                                    tmdbId = sim.tmdbId,
                                                    aniListId = sim.aniListId,
                                                    mediaType = sim.mediaType.name
                                                )
                                            )
                                        }
                                    )
                                }

                                composable<PlayerRoute> { entry ->
                                    val route = entry.toRoute<PlayerRoute>()
                                    val mType = runCatching { MediaType.valueOf(route.mediaType) }
                                        .getOrDefault(MediaType.MOVIE)

                                    val nextEpisodeAction: (() -> Unit)? = if (route.season != null && route.episode != null) {
                                        {
                                            val nextEp = route.episode + 1
                                            val nextDl = downloads.firstOrNull {
                                                it.mediaKey == route.mediaKey &&
                                                    it.season == route.season &&
                                                    it.episode == nextEp &&
                                                    it.status == DownloadStatus.COMPLETED
                                            }
                                            navController.navigate(
                                                PlayerRoute(
                                                    mediaKey = route.mediaKey,
                                                    title = route.title,
                                                    subtitle = if (isArabic) "الموسم ${route.season} • الحلقة $nextEp"
                                                    else "S${route.season} • E$nextEp",
                                                    tmdbId = route.tmdbId,
                                                    aniListId = route.aniListId,
                                                    mediaType = route.mediaType,
                                                    season = route.season,
                                                    episode = nextEp,
                                                    localFilePath = nextDl?.localFilePath,
                                                    isHls = nextDl?.isHls ?: false,
                                                    posterUrl = route.posterUrl,
                                                    backdropUrl = route.backdropUrl
                                                )
                                            ) {
                                                popUpTo(entry.destination.id) { inclusive = true }
                                            }
                                        }
                                    } else null

                                    PlayerScreen(
                                        mediaKey = route.mediaKey,
                                        title = route.title,
                                        subtitle = route.subtitle,
                                        tmdbId = route.tmdbId,
                                        aniListId = route.aniListId,
                                        mediaType = mType,
                                        season = route.season,
                                        episode = route.episode,
                                        localFilePath = route.localFilePath,
                                        isHls = route.isHls,
                                        posterUrl = route.posterUrl,
                                        backdropUrl = route.backdropUrl,
                                        resumePositionMs = route.resumePositionMs,
                                        isArabic = isArabic,
                                        onResolveAnimeTmdbId = mainViewModel::resolveTmdbIdForAnime,
                                        onSaveProgress = { pos, dur ->
                                            mainViewModel.savePlaybackProgress(
                                                mediaKey = route.mediaKey,
                                                tmdbId = route.tmdbId,
                                                aniListId = route.aniListId,
                                                mediaType = mType,
                                                title = route.title,
                                                posterUrl = route.posterUrl,
                                                backdropUrl = route.backdropUrl,
                                                season = route.season,
                                                episode = route.episode,
                                                episodeTitle = route.subtitle,
                                                positionMs = pos,
                                                durationMs = dur
                                            )
                                        },
                                        onDownloadCurrent = {
                                            mainViewModel.enqueueDownload(
                                                mediaKey = route.mediaKey,
                                                tmdbId = route.tmdbId,
                                                aniListId = route.aniListId,
                                                mediaType = mType,
                                                title = route.title,
                                                subtitle = route.subtitle.ifBlank {
                                                    if (isArabic) "فيلم كامل" else "Full Movie"
                                                },
                                                posterUrl = route.posterUrl,
                                                backdropUrl = route.backdropUrl,
                                                season = route.season,
                                                episode = route.episode
                                            )
                                            showToast(if (isArabic) "تم بدء التحميل بدون نت" else "Download started")
                                        },
                                        onNextEpisode = nextEpisodeAction,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<TrailerRoute> { entry ->
                                    val route = entry.toRoute<TrailerRoute>()
                                    TrailerScreen(
                                        youtubeKey = route.youtubeKey,
                                        title = route.title,
                                        isArabic = isArabic,
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                            }

                            // Floating Apple Liquid Glass Pill Bottom Bar on Compact Screens
                            if (!useRail && isTopLevel) {
                                AppleFloatingBottomBar(
                                    tabs = tabs,
                                    isArabic = isArabic,
                                    isSelected = { tab ->
                                        when (tab.route) {
                                            is HomeRoute -> currentDestination?.hasRoute(HomeRoute::class) == true
                                            is ExploreRoute -> currentDestination?.hasRoute(ExploreRoute::class) == true
                                            is WatchlistRoute -> currentDestination?.hasRoute(WatchlistRoute::class) == true
                                            is DownloadsRoute -> currentDestination?.hasRoute(DownloadsRoute::class) == true
                                            is SettingsRoute -> currentDestination?.hasRoute(SettingsRoute::class) == true
                                            else -> false
                                        }
                                    },
                                    onSelect = { navigateTab(it.route) },
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .navigationBarsPadding()
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppleFloatingBottomBar(
    tabs: List<TopLevelTab>,
    isArabic: Boolean,
    isSelected: (TopLevelTab) -> Boolean,
    onSelect: (TopLevelTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(66.dp),
        shape = CircleShape,
        color = AppleElevatedDark.copy(alpha = 0.92f),
        border = BorderStroke(0.75.dp, AppleGlassStroke),
        shadowElevation = 14.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val selected = isSelected(tab)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(CircleShape)
                        .background(if (selected) AppleBlue.copy(alpha = 0.16f) else Color.Transparent)
                        .testTag(tab.testTag)
                        .clickable { onSelect(tab) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = if (isArabic) tab.labelAr else tab.labelEn,
                        tint = if (selected) AppleBlue else AppleTextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = if (isArabic) tab.labelAr else tab.labelEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) AppleBlue else AppleTextSecondary,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
