package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.ContinueWatchingEntity
import com.example.data.local.WatchlistEntity
import com.example.domain.model.MediaItemUi
import com.example.domain.model.MediaType
import com.example.ui.components.AppleSegmentedPillRow
import com.example.ui.components.EmptyGlassState
import com.example.ui.components.MediaPosterCard
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.AppleCardDark
import com.example.ui.theme.AppleElevatedDark
import com.example.ui.theme.AppleGlassStroke
import com.example.ui.theme.ApplePureBlack
import com.example.ui.theme.AppleTextPrimary
import com.example.ui.theme.AppleTextSecondary

@Composable
fun WatchlistScreen(
    watchlist: List<WatchlistEntity>,
    continueWatching: List<ContinueWatchingEntity>,
    isArabic: Boolean,
    onOpenDetail: (MediaItemUi) -> Unit,
    onRemoveWatchlist: (String) -> Unit,
    onPlayContinue: (ContinueWatchingEntity) -> Unit,
    onRemoveContinue: (String) -> Unit,
    onExploreClick: () -> Unit,
    bottomContentPadding: Dp
) {
    var tabIndex by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ApplePureBlack)
            .statusBarsPadding()
    ) {
        Text(
            text = if (isArabic) "قائمتي" else "My Library",
            style = MaterialTheme.typography.headlineLarge,
            color = AppleTextPrimary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
        )

        AppleSegmentedPillRow(
            options = if (isArabic) listOf("المحفوظة", "المشاهدة مؤخراً") else listOf("Watchlist", "History"),
            selectedIndex = tabIndex,
            onSelect = { tabIndex = it },
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (tabIndex == 0) {
            if (watchlist.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = bottomContentPadding),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyGlassState(
                        icon = Icons.Rounded.BookmarkBorder,
                        title = if (isArabic) "قائمتك فارغة" else "Your Watchlist is Empty",
                        subtitle = if (isArabic) {
                            "احفظ أفلامك ومسلسلاتك المفضلة للوصول إليها بسرعة في أي وقت."
                        } else {
                            "Save movies, series, and anime here for quick access."
                        },
                        actionLabel = if (isArabic) "استكشاف الأعمال" else "Browse Catalog",
                        onAction = onExploreClick
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 114.dp),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 4.dp,
                        bottom = bottomContentPadding + 24.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(watchlist, key = { it.mediaKey }) { item ->
                        val uiItem = MediaItemUi(
                            mediaKey = item.mediaKey,
                            tmdbId = item.tmdbId,
                            aniListId = item.aniListId,
                            title = item.title,
                            posterUrl = item.posterUrl,
                            backdropUrl = item.backdropUrl,
                            year = item.year,
                            rating = item.rating,
                            mediaType = runCatching { MediaType.valueOf(item.mediaType) }
                                .getOrDefault(MediaType.MOVIE)
                        )
                        Box {
                            MediaPosterCard(
                                item = uiItem,
                                isArabic = isArabic,
                                onClick = { onOpenDetail(uiItem) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.68f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(30.dp)
                                    .clickable { onRemoveWatchlist(item.mediaKey) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = if (isArabic) "إزالة" else "Remove",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            if (continueWatching.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = bottomContentPadding),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyGlassState(
                        icon = Icons.Rounded.PlayArrow,
                        title = if (isArabic) "لا يوجد سجل مشاهدة" else "No Watch History",
                        subtitle = if (isArabic) "الأعمال التي تشاهدها ستظهر هنا لمتابعتها بسهولة."
                        else "Items you watch will appear here so you can pick right back up."
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 260.dp),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        bottom = bottomContentPadding + 24.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(continueWatching, key = { it.mediaKey }) { cw ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = AppleElevatedDark,
                            border = BorderStroke(0.6.dp, AppleGlassStroke),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPlayContinue(cw) }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AsyncImage(
                                    model = cw.posterUrl ?: cw.backdropUrl,
                                    contentDescription = cw.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(width = 64.dp, height = 90.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(AppleCardDark)
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = cw.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = AppleTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (cw.season != null && cw.episode != null) {
                                        Text(
                                            text = if (isArabic) "الموسم ${cw.season} • الحلقة ${cw.episode}"
                                            else "S${cw.season} • E${cw.episode}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = AppleTextSecondary
                                        )
                                    }
                                    val progress = if (cw.durationMs > 0L) {
                                        (cw.positionMs.toFloat() / cw.durationMs.toFloat()).coerceIn(0.05f, 1f)
                                    } else 0.25f
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        color = AppleBlue,
                                        trackColor = Color.White.copy(alpha = 0.16f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(CircleShape)
                                    )
                                }
                                IconButton(
                                    onClick = { onRemoveContinue(cw.mediaKey) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = if (isArabic) "حذف" else "Remove",
                                        tint = AppleTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
