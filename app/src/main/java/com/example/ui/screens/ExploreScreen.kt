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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.SearchHistoryEntity
import com.example.domain.model.GenreUi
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
import com.example.ui.viewmodel.ExploreUiState

@Composable
fun ExploreScreen(
    state: ExploreUiState,
    genres: List<GenreUi>,
    searchHistory: List<SearchHistoryEntity>,
    isArabic: Boolean,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onClearHistory: () -> Unit,
    onSelectCategory: (MediaType?) -> Unit,
    onSelectGenre: (Int?) -> Unit,
    onLoadMore: () -> Unit,
    onOpenDetail: (MediaItemUi) -> Unit,
    bottomContentPadding: Dp
) {
    val keyboard = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ApplePureBlack)
            .statusBarsPadding()
    ) {
        // Header
        Text(
            text = if (isArabic) "تصفح واكتشف" else "Explore",
            style = MaterialTheme.typography.headlineLarge,
            color = AppleTextPrimary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
        )

        // Apple Pill Search Field
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(48.dp),
            shape = CircleShape,
            color = AppleElevatedDark,
            border = BorderStroke(0.7.dp, AppleGlassStroke)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = if (isArabic) "بحث" else "Search",
                    tint = AppleTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (state.query.isEmpty()) {
                        Text(
                            text = if (isArabic) "ابحث عن فيلم، مسلسل، أو أنمي..." else "Search movies, series, anime...",
                            style = MaterialTheme.typography.bodyLarge,
                            color = AppleTextSecondary
                        )
                    }
                    BasicTextField(
                        value = state.query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = AppleTextPrimary),
                        cursorBrush = SolidColor(AppleBlue),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                onSubmitSearch(state.query)
                                keyboard?.hide()
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("explore_search_input")
                    )
                }
                if (state.query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = if (isArabic) "مسح" else "Clear",
                            tint = AppleTextSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Recent Search Chips when query is empty
        if (state.query.isBlank() && searchHistory.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(searchHistory, key = { it.query }) { entry ->
                    Surface(
                        shape = CircleShape,
                        color = AppleCardDark,
                        border = BorderStroke(0.5.dp, AppleGlassStroke),
                        modifier = Modifier.clickable {
                            onSubmitSearch(entry.query)
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = AppleTextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = entry.query,
                                style = MaterialTheme.typography.labelMedium,
                                color = AppleTextPrimary
                            )
                        }
                    }
                }
                item {
                    Text(
                        text = if (isArabic) "مسح" else "Clear",
                        style = MaterialTheme.typography.labelMedium,
                        color = AppleBlue,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onClearHistory)
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Category Segmented Control
        if (state.query.isBlank()) {
            val categories = listOf(null, MediaType.MOVIE, MediaType.TV, MediaType.ANIME)
            val labels = if (isArabic) listOf("الكل", "أفلام", "مسلسلات", "أنمي")
            else listOf("All", "Movies", "Series", "Anime")
            val selectedIndex = categories.indexOf(state.selectedCategory).coerceAtLeast(0)

            AppleSegmentedPillRow(
                options = labels,
                selectedIndex = selectedIndex,
                onSelect = { idx -> onSelectCategory(categories[idx]) },
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            // Genre Filter Chips (for Movies / Series / All)
            if (state.selectedCategory != MediaType.ANIME) {
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        val selected = state.selectedGenreId == null
                        GenreChip(
                            label = if (isArabic) "جميع التصنيفات" else "All Genres",
                            selected = selected,
                            onClick = { onSelectGenre(null) }
                        )
                    }
                    items(genres, key = { it.id }) { genre ->
                        GenreChip(
                            label = genre.localized(isArabic),
                            selected = state.selectedGenreId == genre.id,
                            onClick = { onSelectGenre(genre.id) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Results Grid
        if (state.isLoading && state.items.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AppleBlue)
            }
        } else if (state.items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = bottomContentPadding),
                contentAlignment = Alignment.Center
            ) {
                EmptyGlassState(
                    icon = Icons.Rounded.Search,
                    title = if (isArabic) "لا توجد نتائج" else "No Results Found",
                    subtitle = if (isArabic) "جرّب كلمة بحث أخرى أو غيّر التصنيف"
                    else "Try another search term or switch category"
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
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("explore_grid")
            ) {
                itemsIndexed(state.items, key = { _, item -> item.mediaKey }) { index, item ->
                    if (index >= state.items.size - 4 && state.canLoadMore && !state.isLoadingMore) {
                        onLoadMore()
                    }
                    MediaPosterCard(
                        item = item,
                        isArabic = isArabic,
                        onClick = { onOpenDetail(item) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (state.isLoadingMore) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = AppleBlue,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GenreChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = if (selected) AppleBlue.copy(alpha = 0.22f) else AppleElevatedDark,
        border = BorderStroke(
            0.7.dp,
            if (selected) AppleBlue else AppleGlassStroke
        ),
        modifier = Modifier
            .height(36.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) AppleBlue else AppleTextSecondary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}
