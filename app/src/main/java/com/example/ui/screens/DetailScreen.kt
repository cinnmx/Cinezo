package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.data.local.DownloadEntity
import com.example.data.local.DownloadStatus
import com.example.domain.model.EpisodeUi
import com.example.domain.model.MediaDetailsUi
import com.example.domain.model.MediaItemUi
import com.example.domain.model.MediaType
import com.example.ui.components.EmptyGlassState
import com.example.ui.components.MediaCarouselRow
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
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(
    detailsState: UiState<MediaDetailsUi>,
    selectedSeason: Int,
    episodes: List<EpisodeUi>,
    episodesLoading: Boolean,
    isInWatchlist: Boolean,
    mediaDownloads: List<DownloadEntity>,
    isArabic: Boolean,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onSelectSeason: (Int) -> Unit,
    onWatchNow: (MediaDetailsUi, EpisodeUi?, DownloadEntity?) -> Unit,
    onWatchTrailer: (String, String) -> Unit,
    onDownloadMovie: () -> Unit,
    onDownloadEpisode: (EpisodeUi) -> Unit,
    onDownloadSeason: () -> Unit,
    onOpenSimilar: (MediaItemUi) -> Unit
) {
    when (detailsState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ApplePureBlack),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AppleBlue)
            }
        }

        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ApplePureBlack)
                    .statusBarsPadding()
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .padding(16.dp)
                        .size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = if (isArabic) "رجوع" else "Back",
                        tint = AppleTextPrimary
                    )
                }
                Box(modifier = Modifier.align(Alignment.Center)) {
                    EmptyGlassState(
                        icon = Icons.Rounded.Refresh,
                        title = detailsState.message,
                        subtitle = if (isArabic) "اضغط للمحاولة مرة أخرى" else "Tap to try again",
                        actionLabel = if (isArabic) "إعادة المحاولة" else "Retry",
                        onAction = onRetry
                    )
                }
            }
        }

        is UiState.Success -> {
            val details = detailsState.data
            var synopsisExpanded by remember { mutableStateOf(false) }

            val movieDownload = if (details.mediaType == MediaType.MOVIE) {
                mediaDownloads.firstOrNull { it.season == null && it.episode == null }
            } else null

            val firstEpisode = episodes.firstOrNull()
            val firstEpisodeDownload = if (firstEpisode != null) {
                mediaDownloads.firstOrNull {
                    it.season == firstEpisode.seasonNumber && it.episode == firstEpisode.episodeNumber
                }
            } else null

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ApplePureBlack)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(bottom = 40.dp)
            ) {
                // Hero Backdrop Header
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(420.dp)
                    ) {
                        AsyncImage(
                            model = details.backdropUrl ?: details.posterUrl,
                            contentDescription = details.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color.Black.copy(alpha = 0.5f),
                                        0.4f to Color.Transparent,
                                        0.75f to ApplePureBlack.copy(alpha = 0.85f),
                                        1.0f to ApplePureBlack
                                    )
                                )
                        )

                        // Floating Glass Top Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.55f),
                                border = BorderStroke(0.6.dp, AppleGlassStroke),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("detail_back_button")
                                    .clickable(onClick = onBack)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = if (isArabic) "رجوع" else "Back",
                                        tint = Color.White
                                    )
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.55f),
                                border = BorderStroke(0.6.dp, AppleGlassStroke),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("detail_watchlist_button")
                                    .clickable(onClick = onToggleWatchlist)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isInWatchlist) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = if (isArabic) "حفظ في قائمتي" else "Save to Watchlist",
                                        tint = if (isInWatchlist) AppleBlue else Color.White
                                    )
                                }
                            }
                        }

                        // Title + Meta at Bottom of Backdrop
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = details.title,
                                style = MaterialTheme.typography.headlineLarge,
                                color = AppleTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            if (details.tagline.isNotBlank()) {
                                Text(
                                    text = details.tagline,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AppleTextSecondary
                                )
                            }

                            // Ratings + Year + Runtime Row
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (details.rating > 0.0) {
                                    RatingPill(
                                        label = String.format(Locale.US, "%.1f", details.rating),
                                        accent = AppleGold
                                    )
                                }
                                if (!details.omdbImdbRating.isNullOrBlank()) {
                                    RatingPill(label = "IMDb ${details.omdbImdbRating}", accent = AppleGold)
                                }
                                if (!details.omdbRottenTomatoes.isNullOrBlank()) {
                                    RatingPill(label = "RT ${details.omdbRottenTomatoes}", accent = Color(0xFFFF453A))
                                }
                                if (details.year.isNotBlank()) {
                                    InfoChip(details.year)
                                }
                                details.runtimeMinutes?.takeIf { it > 0 }?.let { mins ->
                                    InfoChip(if (isArabic) "$mins د" else "${mins}m")
                                }
                            }
                        }
                    }
                }

                // Action Buttons
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val primaryCompletedDownload = if (details.mediaType == MediaType.MOVIE) {
                            movieDownload?.takeIf { it.status == DownloadStatus.COMPLETED }
                        } else {
                            firstEpisodeDownload?.takeIf { it.status == DownloadStatus.COMPLETED }
                        }

                        Button(
                            onClick = {
                                onWatchNow(
                                    details,
                                    if (details.mediaType == MediaType.MOVIE) null else firstEpisode,
                                    primaryCompletedDownload
                                )
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (primaryCompletedDownload != null) AppleGreen else AppleBlue,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("detail_watch_button")
                        ) {
                            Icon(
                                imageVector = if (primaryCompletedDownload != null) Icons.Rounded.OfflinePin else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    primaryCompletedDownload != null && isArabic -> "تشغيل بدون نت"
                                    primaryCompletedDownload != null -> "Play Offline"
                                    details.mediaType == MediaType.MOVIE && isArabic -> "مشاهدة الفيلم"
                                    details.mediaType == MediaType.MOVIE -> "Watch Movie"
                                    isArabic -> "تشغيل الحلقة الأولى"
                                    else -> "Watch Episode 1"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Movie Download Button (or Season Download for Series/Anime)
                            if (details.mediaType == MediaType.MOVIE) {
                                val dlStatus = movieDownload?.status
                                Surface(
                                    shape = CircleShape,
                                    color = AppleElevatedDark,
                                    border = BorderStroke(0.75.dp, AppleGlassStroke),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("detail_download_movie_button")
                                        .clickable(
                                            enabled = dlStatus != DownloadStatus.COMPLETED &&
                                                dlStatus != DownloadStatus.DOWNLOADING &&
                                                dlStatus != DownloadStatus.RESOLVING
                                        ) { onDownloadMovie() }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        when (dlStatus) {
                                            DownloadStatus.RESOLVING, DownloadStatus.QUEUED, DownloadStatus.DOWNLOADING -> {
                                                CircularProgressIndicator(
                                                    progress = { (movieDownload.progressPercent / 100f).coerceIn(0.05f, 1f) },
                                                    color = AppleBlue,
                                                    strokeWidth = 2.5.dp,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = if (dlStatus == DownloadStatus.RESOLVING) {
                                                        if (isArabic) "تجهيز..." else "Preparing..."
                                                    } else "${movieDownload.progressPercent}%",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = AppleBlue
                                                )
                                            }
                                            DownloadStatus.COMPLETED -> {
                                                Icon(
                                                    imageVector = Icons.Rounded.DownloadDone,
                                                    contentDescription = null,
                                                    tint = AppleGreen,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (isArabic) "محمّل" else "Downloaded",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = AppleGreen
                                                )
                                            }
                                            else -> {
                                                Icon(
                                                    imageVector = Icons.Rounded.Download,
                                                    contentDescription = null,
                                                    tint = AppleTextPrimary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (isArabic) "تحميل بدون نت" else "Download",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = AppleTextPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (!details.youtubeTrailerKey.isNullOrBlank()) {
                                Surface(
                                    shape = CircleShape,
                                    color = AppleElevatedDark,
                                    border = BorderStroke(0.75.dp, AppleGlassStroke),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("detail_trailer_button")
                                        .clickable {
                                            onWatchTrailer(details.youtubeTrailerKey, details.title)
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayCircleOutline,
                                            contentDescription = null,
                                            tint = AppleTextPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isArabic) "الإعلان" else "Trailer",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = AppleTextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Genres & Synopsis
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (details.genres.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                details.genres.forEach { InfoChip(it) }
                            }
                        }

                        if (details.overview.isNotBlank()) {
                            Text(
                                text = details.overview,
                                style = MaterialTheme.typography.bodyLarge,
                                color = AppleTextSecondary,
                                maxLines = if (synopsisExpanded) 20 else 4,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.clickable { synopsisExpanded = !synopsisExpanded }
                            )
                        }
                    }
                }

                // Seasons & Episodes (for TV Series & Anime)
                if (details.seasons.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(22.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabic) "الحلقات" else "Episodes",
                                style = MaterialTheme.typography.titleLarge,
                                color = AppleTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            if (episodes.isNotEmpty()) {
                                Surface(
                                    shape = CircleShape,
                                    color = AppleBlue.copy(alpha = 0.16f),
                                    border = BorderStroke(0.6.dp, AppleBlue.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .height(36.dp)
                                        .clickable(onClick = onDownloadSeason)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Download,
                                            contentDescription = null,
                                            tint = AppleBlue,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (isArabic) "تحميل الموسم" else "Download Season",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = AppleBlue,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }

                        if (details.seasons.size > 1) {
                            Spacer(modifier = Modifier.height(12.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(details.seasons, key = { it.seasonNumber }) { season ->
                                    val isSelected = season.seasonNumber == selectedSeason
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isSelected) AppleBlue else AppleElevatedDark,
                                        border = BorderStroke(
                                            0.6.dp,
                                            if (isSelected) AppleBlue else AppleGlassStroke
                                        ),
                                        modifier = Modifier
                                            .height(38.dp)
                                            .clickable { onSelectSeason(season.seasonNumber) }
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (isArabic) "الموسم ${season.seasonNumber}" else season.name,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (isSelected) Color.White else AppleTextSecondary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    if (episodesLoading) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = AppleBlue, modifier = Modifier.size(28.dp))
                            }
                        }
                    } else {
                        items(episodes, key = { "${it.seasonNumber}_${it.episodeNumber}" }) { ep ->
                            val epDl = mediaDownloads.firstOrNull {
                                it.season == ep.seasonNumber && it.episode == ep.episodeNumber
                            }
                            EpisodeCard(
                                episode = ep,
                                download = epDl,
                                isArabic = isArabic,
                                onPlay = { onWatchNow(details, ep, epDl?.takeIf { it.status == DownloadStatus.COMPLETED }) },
                                onDownload = { onDownloadEpisode(ep) },
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Cast Section
                if (details.cast.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(22.dp))
                        Text(
                            text = if (isArabic) "طاقم العمل" else "Cast",
                            style = MaterialTheme.typography.titleLarge,
                            color = AppleTextPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(details.cast, key = { it.id }) { member ->
                                Column(
                                    modifier = Modifier.width(84.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(CircleShape)
                                            .background(AppleCardDark)
                                            .border(0.6.dp, AppleGlassStroke, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (!member.profileUrl.isNullOrBlank()) {
                                            AsyncImage(
                                                model = member.profileUrl,
                                                contentDescription = member.name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.Person,
                                                contentDescription = null,
                                                tint = AppleTextSecondary
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = member.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AppleTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (member.character.isNotBlank()) {
                                        Text(
                                            text = member.character,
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

                // Similar Titles
                if (details.similar.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(26.dp))
                        MediaCarouselRow(
                            title = if (isArabic) "أعمال مشابهة" else "More Like This",
                            items = details.similar,
                            isArabic = isArabic,
                            onItemClick = onOpenSimilar
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EpisodeCard(
    episode: EpisodeUi,
    download: DownloadEntity?,
    isArabic: Boolean,
    onPlay: () -> Unit,
    onDownload: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onPlay),
        shape = RoundedCornerShape(18.dp),
        color = AppleElevatedDark,
        border = BorderStroke(0.6.dp, AppleGlassStroke)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 118.dp, height = 72.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AppleCardDark)
            ) {
                if (!episode.stillUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = episode.stillUrl,
                        contentDescription = episode.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.28f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (isArabic) "${episode.episodeNumber}. ${episode.name}"
                    else "${episode.episodeNumber}. ${episode.name}",
                    style = MaterialTheme.typography.titleMedium,
                    color = AppleTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (episode.overview.isNotBlank()) {
                    Text(
                        text = episode.overview,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppleTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                episode.runtime?.let {
                    Text(
                        text = if (isArabic) "$it دقيقة" else "$it min",
                        style = MaterialTheme.typography.labelSmall,
                        color = AppleTextSecondary
                    )
                }
            }

            // Download Action
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(
                        enabled = download == null || download.status == DownloadStatus.FAILED || download.status == DownloadStatus.PAUSED,
                        onClick = onDownload
                    ),
                contentAlignment = Alignment.Center
            ) {
                when (download?.status) {
                    DownloadStatus.COMPLETED -> Icon(
                        imageVector = Icons.Rounded.DownloadDone,
                        contentDescription = if (isArabic) "محمّل" else "Downloaded",
                        tint = AppleGreen
                    )
                    DownloadStatus.DOWNLOADING, DownloadStatus.RESOLVING, DownloadStatus.QUEUED -> CircularProgressIndicator(
                        progress = { (download.progressPercent / 100f).coerceIn(0.08f, 1f) },
                        color = AppleBlue,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp)
                    )
                    else -> Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = if (isArabic) "تحميل الحلقة" else "Download episode",
                        tint = AppleTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun RatingPill(label: String, accent: Color) {
    Surface(
        shape = CircleShape,
        color = AppleElevatedDark,
        border = BorderStroke(0.6.dp, accent.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = AppleTextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun InfoChip(text: String) {
    Surface(
        shape = CircleShape,
        color = AppleGlassWhite,
        border = BorderStroke(0.5.dp, AppleGlassStroke)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = AppleTextSecondary,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
        )
    }
}
