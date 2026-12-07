package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.local.ContinueWatchingEntity
import com.example.data.local.DownloadEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.UserPreferences
import com.example.data.local.WatchlistEntity
import com.example.data.repository.HomeFeed
import com.example.domain.model.EpisodeUi
import com.example.domain.model.MediaDetailsUi
import com.example.domain.model.MediaItemUi
import com.example.domain.model.MediaType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class ExploreUiState(
    val query: String = "",
    val selectedCategory: MediaType? = null,
    val selectedGenreId: Int? = null,
    val items: List<MediaItemUi> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val currentPage: Int = 1,
    val canLoadMore: Boolean = true
)

@OptIn(FlowPreview::class)
class MainViewModel(
    private val appContext: Context,
    private val container: AppContainer
) : ViewModel() {

    private val repo = container.mediaRepository
    private val prefsRepo = container.preferencesRepository
    val downloadManager = container.downloadManager

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserPreferences()
    )

    val watchlist: StateFlow<List<WatchlistEntity>> = repo.observeWatchlist().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val continueWatching: StateFlow<List<ContinueWatchingEntity>> = repo.observeContinueWatching().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val downloads: StateFlow<List<DownloadEntity>> = repo.observeAllDownloads().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val searchHistory: StateFlow<List<SearchHistoryEntity>> = repo.observeSearchHistory().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _homeState = MutableStateFlow<UiState<HomeFeed>>(UiState.Loading)
    val homeState: StateFlow<UiState<HomeFeed>> = _homeState.asStateFlow()

    private val _exploreState = MutableStateFlow(ExploreUiState(isLoading = true))
    val exploreState: StateFlow<ExploreUiState> = _exploreState.asStateFlow()

    private val _storageUsedBytes = MutableStateFlow(0L)
    val storageUsedBytes: StateFlow<Long> = _storageUsedBytes.asStateFlow()

    private val searchQueryFlow = MutableStateFlow("")

    val genres = repo.genres

    init {
        loadHome(forceRefresh = false)
        loadExplore(reset = true)
        refreshStorageSize()

        viewModelScope.launch {
            searchQueryFlow
                .debounce(350L)
                .distinctUntilChanged()
                .collect { query ->
                    if (query.isBlank()) {
                        loadExplore(reset = true)
                    } else {
                        performSearch(query)
                    }
                }
        }

        viewModelScope.launch {
            downloads.collect {
                refreshStorageSize()
            }
        }
    }

    fun loadHome(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            if (forceRefresh || _homeState.value !is UiState.Success) {
                _homeState.value = UiState.Loading
            }
            val isArabic = preferences.value.isArabic
            runCatching {
                repo.getHomeFeed(isArabic = isArabic, forceRefresh = forceRefresh)
            }.onSuccess { feed ->
                _homeState.value = UiState.Success(feed)
            }.onFailure {
                _homeState.value = UiState.Error(
                    if (isArabic) "تعذر تحميل المحتوى، تحقق من الاتصال"
                    else "Unable to load catalog, check connection"
                )
            }
        }
    }

    fun updateSearchQuery(newQuery: String) {
        _exploreState.value = _exploreState.value.copy(query = newQuery)
        searchQueryFlow.value = newQuery
    }

    fun submitSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        _exploreState.value = _exploreState.value.copy(query = trimmed)
        viewModelScope.launch {
            repo.saveSearchQuery(trimmed)
            performSearch(trimmed)
        }
    }

    private suspend fun performSearch(query: String) {
        _exploreState.value = _exploreState.value.copy(isLoading = true, canLoadMore = false)
        val isArabic = preferences.value.isArabic
        val results = repo.searchAll(query, isArabic)
        _exploreState.value = _exploreState.value.copy(
            items = results,
            isLoading = false,
            canLoadMore = false
        )
    }

    fun selectCategory(category: MediaType?) {
        _exploreState.value = _exploreState.value.copy(
            selectedCategory = category,
            selectedGenreId = if (category == MediaType.ANIME) null else _exploreState.value.selectedGenreId
        )
        if (_exploreState.value.query.isBlank()) {
            loadExplore(reset = true)
        }
    }

    fun selectGenre(genreId: Int?) {
        _exploreState.value = _exploreState.value.copy(selectedGenreId = genreId)
        if (_exploreState.value.query.isBlank()) {
            loadExplore(reset = true)
        }
    }

    fun loadExplore(reset: Boolean = false) {
        val state = _exploreState.value
        if (state.query.isNotBlank()) return
        if (!reset && (state.isLoadingMore || !state.canLoadMore)) return

        val nextPage = if (reset) 1 else state.currentPage + 1
        viewModelScope.launch {
            _exploreState.value = state.copy(
                isLoading = reset,
                isLoadingMore = !reset
            )
            val isArabic = preferences.value.isArabic
            val fetched = repo.discoverContent(
                category = state.selectedCategory,
                genreId = state.selectedGenreId,
                isArabic = isArabic,
                page = nextPage
            )
            val combined = if (reset) fetched else (state.items + fetched).distinctBy { it.mediaKey }
            _exploreState.value = _exploreState.value.copy(
                items = combined,
                isLoading = false,
                isLoadingMore = false,
                currentPage = nextPage,
                canLoadMore = fetched.isNotEmpty()
            )
        }
    }

    fun clearSearchHistory() {
        viewModelScope.launch { repo.clearSearchHistory() }
    }

    fun removeFromWatchlist(mediaKey: String) {
        viewModelScope.launch {
            repo.toggleWatchlist(
                MediaItemUi(mediaKey = mediaKey, tmdbId = null, title = ""),
                currentlySaved = true
            )
        }
    }

    fun removeContinueWatching(mediaKey: String) {
        viewModelScope.launch { repo.removeContinueWatching(mediaKey) }
    }

    fun savePlaybackProgress(
        mediaKey: String,
        tmdbId: Int?,
        aniListId: Int?,
        mediaType: MediaType,
        title: String,
        posterUrl: String?,
        backdropUrl: String?,
        season: Int?,
        episode: Int?,
        episodeTitle: String?,
        positionMs: Long,
        durationMs: Long
    ) {
        viewModelScope.launch {
            repo.saveContinueWatching(
                mediaKey = mediaKey,
                tmdbId = tmdbId,
                aniListId = aniListId,
                mediaType = mediaType,
                title = title,
                posterUrl = posterUrl,
                backdropUrl = backdropUrl,
                season = season,
                episode = episode,
                episodeTitle = episodeTitle,
                positionMs = positionMs,
                durationMs = durationMs
            )
        }
    }

    fun enqueueDownload(
        mediaKey: String,
        tmdbId: Int?,
        aniListId: Int?,
        mediaType: MediaType,
        title: String,
        subtitle: String,
        posterUrl: String?,
        backdropUrl: String?,
        season: Int? = null,
        episode: Int? = null
    ) {
        downloadManager.enqueueDownload(
            mediaKey = mediaKey,
            tmdbId = tmdbId,
            aniListId = aniListId,
            mediaType = mediaType,
            title = title,
            subtitle = subtitle,
            posterUrl = posterUrl,
            backdropUrl = backdropUrl,
            season = season,
            episode = episode
        )
    }

    fun pauseDownload(downloadId: String) = downloadManager.pauseDownload(downloadId)
    fun resumeOrRetryDownload(download: DownloadEntity) = downloadManager.resumeOrRetry(download)
    fun deleteDownload(downloadId: String) = downloadManager.deleteDownload(downloadId)
    fun clearAllDownloads() = downloadManager.clearAllDownloads()

    fun setLanguage(lang: String) {
        viewModelScope.launch {
            prefsRepo.setLanguage(lang)
            loadHome(forceRefresh = true)
            loadExplore(reset = true)
        }
    }

    fun setPreferredQuality(quality: String) {
        viewModelScope.launch { prefsRepo.setPreferredQuality(quality) }
    }

    fun setWifiOnlyDownloads(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setWifiOnlyDownloads(enabled) }
    }

    fun setAutoNextEpisode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAutoNextEpisode(enabled) }
    }

    fun clearAppCache() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                appContext.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
            }
            loadHome(forceRefresh = true)
        }
    }

    fun refreshStorageSize() {
        viewModelScope.launch(Dispatchers.IO) {
            _storageUsedBytes.value = downloadManager.getTotalStorageUsedBytes()
        }
    }

    suspend fun resolveTmdbIdForAnime(aniListId: Int): Int? {
        return repo.resolveAniZipTmdbId(aniListId)
    }

    class Factory(
        private val context: Context,
        private val container: AppContainer
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(context.applicationContext, container) as T
        }
    }
}

class DetailViewModel(
    private val container: AppContainer,
    private val mediaKey: String,
    private val tmdbId: Int?,
    private val aniListId: Int?,
    private val mediaType: MediaType
) : ViewModel() {

    private val repo = container.mediaRepository
    private val downloadManager = container.downloadManager

    private val _detailsState = MutableStateFlow<UiState<MediaDetailsUi>>(UiState.Loading)
    val detailsState: StateFlow<UiState<MediaDetailsUi>> = _detailsState.asStateFlow()

    private val _selectedSeason = MutableStateFlow(1)
    val selectedSeason: StateFlow<Int> = _selectedSeason.asStateFlow()

    private val _episodes = MutableStateFlow<List<EpisodeUi>>(emptyList())
    val episodes: StateFlow<List<EpisodeUi>> = _episodes.asStateFlow()

    private val _episodesLoading = MutableStateFlow(false)
    val episodesLoading: StateFlow<Boolean> = _episodesLoading.asStateFlow()

    val isInWatchlist: StateFlow<Boolean> = repo.observeIsInWatchlist(mediaKey).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val mediaDownloads: StateFlow<List<DownloadEntity>> = repo.observeDownloadsForMedia(mediaKey).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        loadDetails()
    }

    fun loadDetails() {
        viewModelScope.launch {
            _detailsState.value = UiState.Loading
            val isArabic = container.preferencesRepository.preferences.first().isArabic
            val details = repo.getMediaDetails(mediaKey, tmdbId, aniListId, mediaType, isArabic)
            if (details == null) {
                _detailsState.value = UiState.Error(
                    if (isArabic) "تعذر تحميل التفاصيل" else "Unable to load details"
                )
            } else {
                _detailsState.value = UiState.Success(details)
                if (details.seasons.isNotEmpty()) {
                    val firstSeason = details.seasons.first().seasonNumber
                    selectSeason(firstSeason, details)
                }
            }
        }
    }

    fun selectSeason(seasonNumber: Int, detailsOverride: MediaDetailsUi? = null) {
        _selectedSeason.value = seasonNumber
        val details = detailsOverride ?: (_detailsState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _episodesLoading.value = true
            val isArabic = container.preferencesRepository.preferences.first().isArabic
            if (details.mediaType == MediaType.ANIME) {
                val epTotal = details.seasons.firstOrNull { it.seasonNumber == seasonNumber }?.episodeCount
                    ?: details.totalEpisodes ?: 12
                _episodes.value = (1..epTotal.coerceAtMost(150)).map { ep ->
                    EpisodeUi(
                        id = ep,
                        seasonNumber = seasonNumber,
                        episodeNumber = ep,
                        name = if (isArabic) "الحلقة $ep" else "Episode $ep",
                        overview = "",
                        stillUrl = details.backdropUrl,
                        airDate = null,
                        runtime = details.runtimeMinutes,
                        voteAverage = details.rating
                    )
                }
            } else if (details.tmdbId != null) {
                _episodes.value = repo.getSeasonEpisodes(details.tmdbId, seasonNumber, isArabic)
            }
            _episodesLoading.value = false
        }
    }

    fun toggleWatchlist() {
        val details = (_detailsState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repo.toggleWatchlist(
                item = MediaItemUi(
                    mediaKey = details.mediaKey,
                    tmdbId = details.tmdbId,
                    aniListId = details.aniListId,
                    title = details.title,
                    originalTitle = details.originalTitle,
                    overview = details.overview,
                    posterUrl = details.posterUrl,
                    backdropUrl = details.backdropUrl,
                    year = details.year,
                    rating = details.rating,
                    mediaType = details.mediaType
                ),
                currentlySaved = isInWatchlist.value
            )
        }
    }

    fun downloadMovie(isArabic: Boolean) {
        val details = (_detailsState.value as? UiState.Success)?.data ?: return
        downloadManager.enqueueDownload(
            mediaKey = details.mediaKey,
            tmdbId = details.tmdbId,
            aniListId = details.aniListId,
            mediaType = details.mediaType,
            title = details.title,
            subtitle = if (isArabic) "فيلم كامل • ${details.year}" else "Full Movie • ${details.year}",
            posterUrl = details.posterUrl,
            backdropUrl = details.backdropUrl
        )
    }

    fun downloadEpisode(episode: EpisodeUi, isArabic: Boolean) {
        val details = (_detailsState.value as? UiState.Success)?.data ?: return
        val subtitle = if (isArabic) {
            "الموسم ${episode.seasonNumber} • الحلقة ${episode.episodeNumber}"
        } else {
            "S${episode.seasonNumber} • E${episode.episodeNumber} • ${episode.name}"
        }
        downloadManager.enqueueDownload(
            mediaKey = details.mediaKey,
            tmdbId = details.tmdbId,
            aniListId = details.aniListId,
            mediaType = details.mediaType,
            title = details.title,
            subtitle = subtitle,
            posterUrl = details.posterUrl,
            backdropUrl = episode.stillUrl ?: details.backdropUrl,
            season = episode.seasonNumber,
            episode = episode.episodeNumber
        )
    }

    fun downloadCurrentSeason(isArabic: Boolean) {
        _episodes.value.forEach { ep ->
            downloadEpisode(ep, isArabic)
        }
    }

    class Factory(
        private val container: AppContainer,
        private val mediaKey: String,
        private val tmdbId: Int?,
        private val aniListId: Int?,
        private val mediaType: MediaType
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DetailViewModel(container, mediaKey, tmdbId, aniListId, mediaType) as T
        }
    }
}
