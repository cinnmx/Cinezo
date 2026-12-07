package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.ContinueWatchingEntity
import com.example.data.local.DownloadEntity
import com.example.data.local.DownloadStatus
import com.example.data.repository.HomeFeed
import com.example.domain.model.MediaItemUi
import com.example.domain.model.MediaType
import com.example.ui.components.EmptyGlassState
import com.example.ui.components.MediaCarouselRow
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.AppleCardDark
import com.example.ui.theme.AppleElevatedDark
import com.example.ui.theme.AppleGlassStroke
import com.example.ui.theme.AppleGlassWhite
import com.example.ui.theme.AppleGold
import com.example.ui.theme.AppleGreen
import com.example.ui.theme.ApplePureBlack
import com.example.ui.theme.AppleTextPrimary
import com.example.ui.theme.AppleTextSecondary
import com.example.ui.viewmodel.UiState
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun HomeScreen(
    homeState: UiState<HomeFeed>,
    continueWatching: List<ContinueWatchingEntity>,
    downloads: List<DownloadEntity>,
    isArabic: Boolean,
    onRetry: () -> Unit,
    onOpenDetail: (MediaItemUi) -> Unit,
    onPlayContinue: (ContinueWatchingEntity) -> Unit,
    onPlayOfflineDownload: (DownloadEntity) -> Unit,
    onSeeAllExplore: (MediaType?) -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp
) {
    val completedOffline = downloads.filter { it.status == DownloadStatus.COMPLETED && !it.localFilePath.isNullOrBlank() }

    when (homeState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ApplePureBlack),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(color = AppleBlue)
                    Text(
                        text = if (isArabic) "جاري تحضير السينما..." else "Loading Cinnmx...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppleTextSecondary
                    )
                }
            }
        }

        is UiState.Error -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ApplePureBlack)
                    .statusBarsPadding(),
                contentPadding = PaddingValues(bottom = bottomContentPadding + 24.dp)
            ) {
                if (completedOffline.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        OfflineReadyStrip(
                            downloads = completedOffline,
                            isArabic = isArabic,
                            onPlay = onPlayOfflineDownload
                        )
                    }
                }
                item {
                    EmptyGlassState(
                        icon = Icons.Rounded.CloudOff,
                        title = if (isArabic) "لا يوجد اتصال بالإنترنت" else "Offline Mode",
                        subtitle = if (isArabic) {
                            "يمكنك مشاهدة أفلامك ومسلسلاتك المحملة بدون إنترنت من تبويب التحميلات."
                        } else {
                            "You can still watch all downloaded titles offline in Downloads."
                        },
                        actionLabel = if (isArabic) "إعادة المحاولة" else "Retry",
                        onAction = onRetry
                    )
                }
            }
        }

        is UiState.Success -> {
            val feed = homeState.data
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ApplePureBlack)
                    .testTag("home_feed_list"),
                contentPadding = PaddingValues(bottom = bottomContentPadding + 28.dp),
                verticalArrangement = Arrangement.spacedBy(26.dp)
            ) {
                if (feed.heroItems.isNotEmpty()) {
                    item {
                        HeroShowcaseCarousel(
                            items = feed.heroItems,
                            isArabic = isArabic,
                            onItemClick = onOpenDetail
                        )
                    }
                } else {
                    item { Spacer(modifier = Modifier.statusBarsPadding()) }
                }

                if (!feed.hasTmdbKey) {
                    item {
                        TmdbSetupHintBanner(isArabic = isArabic)
                    }
                }

                if (continueWatching.isNotEmpty()) {
                    item {
                        ContinueWatchingRow(
                            items = continueWatching,
                            isArabic = isArabic,
                            onClick = onPlayContinue
                        )
                    }
                }

                if (completedOffline.isNotEmpty()) {
                    item {
                        OfflineReadyStrip(
                            downloads = completedOffline,
                            isArabic = isArabic,
                            onPlay = onPlayOfflineDownload
                        )
                    }
                }

                if (feed.trending.isNotEmpty()) {
                    item {
                        MediaCarouselRow(
                            title = if (isArabic) "الرائج اليوم" else "Trending Today",
                            items = feed.trending,
                            isArabic = isArabic,
                            onItemClick = onOpenDetail,
                            onSeeAllClick = { onSeeAllExplore(null) }
                        )
                    }
                }

                if (feed.popularMovies.isNotEmpty()) {
                    item {
                        MediaCarouselRow(
                            title = if (isArabic) "أفلام مميزة" else "Popular Movies",
                            items = feed.popularMovies,
                            isArabic = isArabic,
                            onItemClick = onOpenDetail,
                            onSeeAllClick = { onSeeAllExplore(MediaType.MOVIE) }
                        )
                    }
                }

                if (feed.topRatedSeries.isNotEmpty()) {
                    item {
                        MediaCarouselRow(
                            title = if (isArabic) "أعلى المسلسلات تقييماً" else "Top Rated Series",
                            items = feed.topRatedSeries,
                            isArabic = isArabic,
                            onItemClick = onOpenDetail,
                            onSeeAllClick = { onSeeAllExplore(MediaType.TV) }
                        )
                    }
                }

                if (feed.trendingAnime.isNotEmpty()) {
                    item {
                        MediaCarouselRow(
                            title = if (isArabic) "أنمي شائع" else "Trending Anime",
                            items = feed.trendingAnime,
                            isArabic = isArabic,
                            onItemClick = onOpenDetail,
                            onSeeAllClick = { onSeeAllExplore(MediaType.ANIME) }
                        )
                    }
                }

                if (feed.upcomingMovies.isNotEmpty()) {
                    item {
                        MediaCarouselRow(
                            title = if (isArabic) "قريباً في السينما" else "Upcoming Releases",
                            items = feed.upcomingMovies,
                            isArabic = isArabic,
                            onItemClick = onOpenDetail
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroShowcaseCarousel(
    items: List<MediaItemUi>,
    isArabic: Boolean,
    onItemClick: (MediaItemUi) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { items.size })

    LaunchedEffect(items.size) {
        if (items.size > 1) {
            while (true) {
                delay(5500L)
                val next = (pagerState.currentPage + 1) % items.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(470.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val item = items[page]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onItemClick(item) }
            ) {
                AsyncImage(
                    model = item.backdropUrl ?: item.posterUrl,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Top status bar scrim + Bottom Apple TV+ seamless black fade
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Black.copy(alpha = 0.55f),
                                0.35f to Color.Transparent,
                                0.65f to Color.Black.copy(alpha = 0.5f),
                                1.0f to ApplePureBlack
                            )
                        )
                )

                // Floating Apple brand wordmark at top
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(AppleBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "C+",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Text(
                            text = "Cinnmx",
                            style = MaterialTheme.typography.titleLarge,
                            color = AppleTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Ad-free subtle badge
                    Surface(
                        shape = CircleShape,
                        color = AppleGlassWhite,
                        border = BorderStroke(0.6.dp, AppleGlassStroke)
                    ) {
                        Text(
                            text = if (isArabic) "بدون إعلانات" else "Ad-Free",
                            style = MaterialTheme.typography.labelSmall,
                            color = AppleTextPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Hero Content at Bottom
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val badge = when (item.mediaType) {
                            MediaType.MOVIE -> if (isArabic) "فيلم" else "MOVIE"
                            MediaType.TV -> if (isArabic) "مسلسل" else "SERIES"
                            MediaType.ANIME -> if (isArabic) "أنمي" else "ANIME"
                        }
                        Surface(
                            shape = CircleShape,
                            color = AppleBlue.copy(alpha = 0.85f)
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (item.year.isNotBlank()) {
                            Text(
                                text = item.year,
                                style = MaterialTheme.typography.labelMedium,
                                color = AppleTextSecondary
                            )
                        }
                        if (item.rating > 0.0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = AppleGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = String.format(Locale.US, "%.1f", item.rating),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AppleTextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = AppleTextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (item.overview.isNotBlank()) {
                        Text(
                            text = item.overview,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AppleTextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onItemClick(item) },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black
                            ),
                            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("hero_watch_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isArabic) "شاهد الآن" else "Watch Now",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = AppleGlassWhite,
                            border = BorderStroke(0.75.dp, AppleGlassStroke),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { onItemClick(item) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = AppleTextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isArabic) "التفاصيل" else "Details",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AppleTextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Apple-style subtle dot indicator
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(items.size) { idx ->
                val active = idx == pagerState.currentPage
                Box(
                    modifier = Modifier
                        .height(5.dp)
                        .width(if (active) 18.dp else 5.dp)
                        .clip(CircleShape)
                        .background(if (active) AppleBlue else Color.White.copy(alpha = 0.35f))
                )
            }
        }
    }
}

@Composable
private fun ContinueWatchingRow(
    items: List<ContinueWatchingEntity>,
    isArabic: Boolean,
    onClick: (ContinueWatchingEntity) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(
            title = if (isArabic) "متابعة المشاهدة" else "Continue Watching"
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(items, key = { it.mediaKey }) { item ->
                val progress = if (item.durationMs > 0L) {
                    (item.positionMs.toFloat() / item.durationMs.toFloat()).coerceIn(0.05f, 1f)
                } else 0.3f

                Column(
                    modifier = Modifier
                        .width(216.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onClick(item) }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(122.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(AppleCardDark)
                            .border(0.6.dp, AppleGlassStroke, RoundedCornerShape(16.dp))
                    ) {
                        AsyncImage(
                            model = item.backdropUrl ?: item.posterUrl,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.25f))
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.65f))
                                .border(0.8.dp, Color.White.copy(alpha = 0.4f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        LinearProgressIndicator(
                            progress = { progress },
                            color = AppleBlue,
                            trackColor = Color.White.copy(alpha = 0.25f),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppleTextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.season != null && item.episode != null) {
                        Text(
                            text = if (isArabic) "الموسم ${item.season} • الحلقة ${item.episode}"
                            else "S${item.season} • E${item.episode}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AppleTextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OfflineReadyStrip(
    downloads: List<DownloadEntity>,
    isArabic: Boolean,
    onPlay: (DownloadEntity) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(
            title = if (isArabic) "جاهز للمشاهدة بدون نت" else "Ready Offline",
            subtitle = if (isArabic) "${downloads.size} عناصر محملة" else "${downloads.size} downloaded"
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(downloads, key = { it.downloadId }) { dl ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AppleElevatedDark,
                    border = BorderStroke(0.6.dp, AppleGreen.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .width(210.dp)
                        .clickable { onPlay(dl) }
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AsyncImage(
                            model = dl.posterUrl ?: dl.backdropUrl,
                            contentDescription = dl.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = 48.dp, height = 68.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(AppleCardDark)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.OfflinePin,
                                    contentDescription = null,
                                    tint = AppleGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isArabic) "بدون نت" else "Offline",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AppleGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = dl.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AppleTextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = dl.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = AppleTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TmdbSetupHintBanner(isArabic: Boolean) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(18.dp),
        color = AppleElevatedDark,
        border = BorderStroke(0.75.dp, AppleBlue.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = AppleBlue,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = if (isArabic) {
                    "أضف مفتاح TMDB_API_KEY في لوحة Secrets لتفعيل قوائم الأفلام والمسلسلات الكاملة — قسم الأنمي يعمل الآن مباشرة."
                } else {
                    "Configure TMDB_API_KEY in AI Studio Secrets to unlock Movies & TV catalogs — Anime is live now."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = AppleTextSecondary
            )
        }
    }
}
