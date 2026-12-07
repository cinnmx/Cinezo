package com.example.data.repository

import android.content.Context
import com.example.BuildConfig
import com.example.data.local.CinnmxDao
import com.example.data.local.ContinueWatchingEntity
import com.example.data.local.DownloadEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.WatchlistEntity
import com.example.data.remote.AniListApi
import com.example.data.remote.AniListGraphQlRequest
import com.example.data.remote.AniListMedia
import com.example.data.remote.AniZipApi
import com.example.data.remote.NetworkModule
import com.example.data.remote.OmdbApi
import com.example.data.remote.TmdbApi
import com.example.data.remote.TmdbMediaDto
import com.example.domain.model.CastMemberUi
import com.example.domain.model.EpisodeUi
import com.example.domain.model.GenreUi
import com.example.domain.model.MediaDetailsUi
import com.example.domain.model.MediaItemUi
import com.example.domain.model.MediaType
import com.example.domain.model.SeasonSummaryUi
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.ConcurrentHashMap

data class HomeFeed(
    val heroItems: List<MediaItemUi> = emptyList(),
    val trending: List<MediaItemUi> = emptyList(),
    val popularMovies: List<MediaItemUi> = emptyList(),
    val topRatedSeries: List<MediaItemUi> = emptyList(),
    val trendingAnime: List<MediaItemUi> = emptyList(),
    val upcomingMovies: List<MediaItemUi> = emptyList(),
    val hasTmdbKey: Boolean = true
)

class MediaRepository(
    private val context: Context,
    private val dao: CinnmxDao,
    private val tmdbApi: TmdbApi,
    private val aniListApi: AniListApi,
    private val aniZipApi: AniZipApi,
    private val omdbApi: OmdbApi
) {
    private val homeCache = ConcurrentHashMap<String, HomeFeed>()
    private val detailsCache = ConcurrentHashMap<String, MediaDetailsUi>()
    private val seasonCache = ConcurrentHashMap<String, List<EpisodeUi>>()

    val genres = listOf(
        GenreUi(28, "أكشن", "Action"),
        GenreUi(12, "مغامرة", "Adventure"),
        GenreUi(878, "خيال علمي", "Sci-Fi"),
        GenreUi(18, "دراما", "Drama"),
        GenreUi(35, "كوميديا", "Comedy"),
        GenreUi(53, "إثارة", "Thriller"),
        GenreUi(27, "رعب", "Horror"),
        GenreUi(16, "أنيميشن", "Animation"),
        GenreUi(9648, "غموض", "Mystery"),
        GenreUi(14, "فانتازيا", "Fantasy"),
        GenreUi(80, "جريمة", "Crime"),
        GenreUi(99, "وثائقي", "Documentary")
    )

    // Local Reactive Streams
    fun observeWatchlist(): Flow<List<WatchlistEntity>> = dao.observeWatchlist()
    fun observeIsInWatchlist(mediaKey: String): Flow<Boolean> = dao.observeIsInWatchlist(mediaKey)
    fun observeContinueWatching(): Flow<List<ContinueWatchingEntity>> = dao.observeContinueWatching()
    fun observeAllDownloads(): Flow<List<DownloadEntity>> = dao.observeAllDownloads()
    fun observeCompletedDownloads(): Flow<List<DownloadEntity>> = dao.observeCompletedDownloads()
    fun observeDownloadsForMedia(mediaKey: String): Flow<List<DownloadEntity>> = dao.observeDownloadsForMedia(mediaKey)
    fun observeSearchHistory(): Flow<List<SearchHistoryEntity>> = dao.observeSearchHistory()

    suspend fun toggleWatchlist(item: MediaItemUi, currentlySaved: Boolean) {
        if (currentlySaved) {
            dao.deleteWatchlist(item.mediaKey)
        } else {
            dao.insertWatchlist(
                WatchlistEntity(
                    mediaKey = item.mediaKey,
                    tmdbId = item.tmdbId,
                    aniListId = item.aniListId,
                    mediaType = item.mediaType.name,
                    title = item.title,
                    posterUrl = item.posterUrl,
                    backdropUrl = item.backdropUrl,
                    year = item.year,
                    rating = item.rating
                )
            )
        }
    }

    suspend fun saveContinueWatching(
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
        dao.upsertContinueWatching(
            ContinueWatchingEntity(
                mediaKey = mediaKey,
                tmdbId = tmdbId,
                aniListId = aniListId,
                mediaType = mediaType.name,
                title = title,
                posterUrl = posterUrl,
                backdropUrl = backdropUrl,
                season = season,
                episode = episode,
                episodeTitle = episodeTitle,
                positionMs = positionMs,
                durationMs = durationMs
            )
        )
    }

    suspend fun removeContinueWatching(mediaKey: String) = dao.deleteContinueWatching(mediaKey)

    suspend fun saveSearchQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isNotEmpty()) {
            dao.upsertSearchHistory(SearchHistoryEntity(trimmed))
        }
    }

    suspend fun clearSearchHistory() = dao.clearSearchHistory()

    suspend fun getHomeFeed(isArabic: Boolean, forceRefresh: Boolean = false): HomeFeed {
        val langCode = if (isArabic) "ar-SA" else "en-US"
        if (!forceRefresh) {
            homeCache[langCode]?.let { return it }
        }

        val hasTmdb = NetworkModule.hasValidTmdbKey()
        val apiKey = BuildConfig.TMDB_API_KEY

        return coroutineScope {
            val animeDeferred = async { fetchAniListList(sort = "TRENDING_DESC", page = 1) }

            if (!hasTmdb) {
                val anime = animeDeferred.await()
                val feed = HomeFeed(
                    heroItems = anime.take(5),
                    trendingAnime = anime,
                    hasTmdbKey = false
                )
                homeCache[langCode] = feed
                return@coroutineScope feed
            }

            val trendingDef = async {
                runCatching { tmdbApi.getTrendingAll(apiKey, langCode).results.mapNotNull { it.toMediaItemUi() } }.getOrDefault(emptyList())
            }
            val popularMoviesDef = async {
                runCatching { tmdbApi.getPopularMovies(apiKey, langCode).results.mapNotNull { it.toMediaItemUi(MediaType.MOVIE) } }.getOrDefault(emptyList())
            }
            val topTvDef = async {
                runCatching { tmdbApi.getTopRatedTv(apiKey, langCode).results.mapNotNull { it.toMediaItemUi(MediaType.TV) } }.getOrDefault(emptyList())
            }
            val upcomingDef = async {
                runCatching { tmdbApi.getUpcomingMovies(apiKey, langCode).results.mapNotNull { it.toMediaItemUi(MediaType.MOVIE) } }.getOrDefault(emptyList())
            }

            val trending = trendingDef.await()
            val popularMovies = popularMoviesDef.await()
            val topTv = topTvDef.await()
            val upcoming = upcomingDef.await()
            val anime = animeDeferred.await()

            val hero = (trending.filter { !it.backdropUrl.isNullOrBlank() }.take(5))
                .ifEmpty { anime.take(5) }

            val feed = HomeFeed(
                heroItems = hero,
                trending = trending,
                popularMovies = popularMovies,
                topRatedSeries = topTv,
                trendingAnime = anime,
                upcomingMovies = upcoming,
                hasTmdbKey = true
            )
            homeCache[langCode] = feed
            feed
        }
    }

    suspend fun discoverContent(
        category: MediaType?,
        genreId: Int?,
        isArabic: Boolean,
        page: Int = 1
    ): List<MediaItemUi> {
        if (category == MediaType.ANIME) {
            return fetchAniListList(sort = "POPULARITY_DESC", page = page)
        }
        if (!NetworkModule.hasValidTmdbKey()) {
            return if (category == null) fetchAniListList("POPULARITY_DESC", page) else emptyList()
        }
        val apiKey = BuildConfig.TMDB_API_KEY
        val langCode = if (isArabic) "ar-SA" else "en-US"
        val genreParam = genreId?.toString()

        return coroutineScope {
            when (category) {
                MediaType.MOVIE -> runCatching {
                    tmdbApi.discoverMovies(apiKey, langCode, genreParam, page = page).results
                        .mapNotNull { it.toMediaItemUi(MediaType.MOVIE) }
                }.getOrDefault(emptyList())

                MediaType.TV -> runCatching {
                    tmdbApi.discoverTv(apiKey, langCode, genreParam, page = page).results
                        .mapNotNull { it.toMediaItemUi(MediaType.TV) }
                }.getOrDefault(emptyList())

                null -> {
                    val mDef = async {
                        runCatching {
                            tmdbApi.discoverMovies(apiKey, langCode, genreParam, page = page).results
                                .mapNotNull { it.toMediaItemUi(MediaType.MOVIE) }
                        }.getOrDefault(emptyList())
                    }
                    val tDef = async {
                        runCatching {
                            tmdbApi.discoverTv(apiKey, langCode, genreParam, page = page).results
                                .mapNotNull { it.toMediaItemUi(MediaType.TV) }
                        }.getOrDefault(emptyList())
                    }
                    (mDef.await() + tDef.await()).sortedByDescending { it.rating }
                }

                MediaType.ANIME -> fetchAniListList(sort = "POPULARITY_DESC", page = page)
            }
        }
    }

    suspend fun searchAll(query: String, isArabic: Boolean): List<MediaItemUi> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return emptyList()
        val langCode = if (isArabic) "ar-SA" else "en-US"
        val apiKey = BuildConfig.TMDB_API_KEY

        return coroutineScope {
            val animeDef = async { searchAniList(trimmed) }
            val tmdbDef = async {
                if (!NetworkModule.hasValidTmdbKey()) emptyList()
                else runCatching {
                    tmdbApi.searchMulti(apiKey, trimmed, langCode).results.mapNotNull { it.toMediaItemUi() }
                }.getOrDefault(emptyList())
            }
            val tmdbResults = tmdbDef.await()
            val animeResults = animeDef.await()
            (tmdbResults + animeResults).distinctBy { it.mediaKey }
        }
    }

    suspend fun getMediaDetails(
        mediaKey: String,
        tmdbId: Int?,
        aniListId: Int?,
        mediaType: MediaType,
        isArabic: Boolean
    ): MediaDetailsUi? {
        val cacheKey = "${mediaKey}_${if (isArabic) "ar" else "en"}"
        detailsCache[cacheKey]?.let { return it }

        if (mediaType == MediaType.ANIME && aniListId != null) {
            return fetchAnimeDetails(mediaKey, aniListId).also {
                if (it != null) detailsCache[cacheKey] = it
            }
        }

        if (!NetworkModule.hasValidTmdbKey() || tmdbId == null) return null
        val apiKey = BuildConfig.TMDB_API_KEY
        val primaryLang = if (isArabic) "ar-SA" else "en-US"

        return coroutineScope {
            if (mediaType == MediaType.MOVIE) {
                val dto = runCatching { tmdbApi.getMovieDetails(tmdbId, apiKey, primaryLang) }.getOrNull()
                    ?: return@coroutineScope null
                val fallbackEn = if (isArabic && dto.overview.isNullOrBlank()) {
                    runCatching { tmdbApi.getMovieDetails(tmdbId, apiKey, "en-US") }.getOrNull()
                } else null

                val imdbId = dto.externalIds?.imdbId
                val omdbDef = async { fetchOmdbRatings(imdbId) }
                val omdb = omdbDef.await()

                val trailerKey = dto.videos?.results
                    ?.firstOrNull { it.site.equals("YouTube", true) && (it.type.equals("Trailer", true) || it.type.equals("Teaser", true)) }
                    ?.key

                MediaDetailsUi(
                    mediaKey = mediaKey,
                    tmdbId = dto.id,
                    title = dto.title.orEmpty().ifBlank { dto.originalTitle.orEmpty() },
                    originalTitle = dto.originalTitle.orEmpty(),
                    tagline = dto.tagline.orEmpty(),
                    overview = dto.overview.orEmpty().ifBlank { fallbackEn?.overview.orEmpty() },
                    posterUrl = dto.posterPath?.let { NetworkModule.TMDB_IMAGE_W500 + it },
                    backdropUrl = (dto.backdropPath ?: dto.posterPath)?.let { NetworkModule.TMDB_IMAGE_ORIGINAL + it },
                    year = dto.releaseDate?.take(4).orEmpty(),
                    rating = dto.voteAverage,
                    runtimeMinutes = dto.runtime,
                    status = dto.status.orEmpty(),
                    mediaType = MediaType.MOVIE,
                    genres = dto.genres.map { it.name },
                    cast = dto.credits?.cast?.take(15)?.map {
                        CastMemberUi(
                            id = it.id,
                            name = it.name,
                            character = it.character.orEmpty(),
                            profileUrl = it.profilePath?.let { p -> NetworkModule.TMDB_IMAGE_W500 + p }
                        )
                    }.orEmpty(),
                    similar = (dto.recommendations?.results ?: dto.similar?.results).orEmpty()
                        .mapNotNull { it.toMediaItemUi(MediaType.MOVIE) }
                        .take(12),
                    youtubeTrailerKey = trailerKey,
                    imdbId = imdbId,
                    omdbImdbRating = omdb?.first,
                    omdbRottenTomatoes = omdb?.second
                ).also { detailsCache[cacheKey] = it }
            } else {
                val dto = runCatching { tmdbApi.getTvDetails(tmdbId, apiKey, primaryLang) }.getOrNull()
                    ?: return@coroutineScope null
                val fallbackEn = if (isArabic && dto.overview.isNullOrBlank()) {
                    runCatching { tmdbApi.getTvDetails(tmdbId, apiKey, "en-US") }.getOrNull()
                } else null

                val imdbId = dto.externalIds?.imdbId
                val omdbDef = async { fetchOmdbRatings(imdbId) }
                val omdb = omdbDef.await()

                val trailerKey = dto.videos?.results
                    ?.firstOrNull { it.site.equals("YouTube", true) && (it.type.equals("Trailer", true) || it.type.equals("Teaser", true)) }
                    ?.key

                MediaDetailsUi(
                    mediaKey = mediaKey,
                    tmdbId = dto.id,
                    title = dto.name.orEmpty().ifBlank { dto.originalName.orEmpty() },
                    originalTitle = dto.originalName.orEmpty(),
                    tagline = dto.tagline.orEmpty(),
                    overview = dto.overview.orEmpty().ifBlank { fallbackEn?.overview.orEmpty() },
                    posterUrl = dto.posterPath?.let { NetworkModule.TMDB_IMAGE_W500 + it },
                    backdropUrl = (dto.backdropPath ?: dto.posterPath)?.let { NetworkModule.TMDB_IMAGE_ORIGINAL + it },
                    year = dto.firstAirDate?.take(4).orEmpty(),
                    rating = dto.voteAverage,
                    runtimeMinutes = dto.episodeRunTime.firstOrNull(),
                    status = dto.status.orEmpty(),
                    mediaType = MediaType.TV,
                    genres = dto.genres.map { it.name },
                    cast = dto.credits?.cast?.take(15)?.map {
                        CastMemberUi(
                            id = it.id,
                            name = it.name,
                            character = it.character.orEmpty(),
                            profileUrl = it.profilePath?.let { p -> NetworkModule.TMDB_IMAGE_W500 + p }
                        )
                    }.orEmpty(),
                    seasons = dto.seasons.filter { it.seasonNumber > 0 }.map {
                        SeasonSummaryUi(
                            id = it.id,
                            seasonNumber = it.seasonNumber,
                            name = it.name.ifBlank { "Season ${it.seasonNumber}" },
                            episodeCount = it.episodeCount,
                            posterUrl = it.posterPath?.let { p -> NetworkModule.TMDB_IMAGE_W500 + p }
                        )
                    },
                    similar = (dto.recommendations?.results ?: dto.similar?.results).orEmpty()
                        .mapNotNull { it.toMediaItemUi(MediaType.TV) }
                        .take(12),
                    youtubeTrailerKey = trailerKey,
                    imdbId = imdbId,
                    omdbImdbRating = omdb?.first,
                    omdbRottenTomatoes = omdb?.second,
                    totalEpisodes = dto.numberOfEpisodes
                ).also { detailsCache[cacheKey] = it }
            }
        }
    }

    suspend fun getSeasonEpisodes(
        tmdbId: Int,
        seasonNumber: Int,
        isArabic: Boolean
    ): List<EpisodeUi> {
        val key = "${tmdbId}_${seasonNumber}_${if (isArabic) "ar" else "en"}"
        seasonCache[key]?.let { return it }
        if (!NetworkModule.hasValidTmdbKey()) return emptyList()

        val lang = if (isArabic) "ar-SA" else "en-US"
        val dto = runCatching {
            tmdbApi.getSeasonDetails(tmdbId, seasonNumber, BuildConfig.TMDB_API_KEY, lang)
        }.getOrNull() ?: return emptyList()

        val episodes = dto.episodes.map { ep ->
            EpisodeUi(
                id = ep.id,
                seasonNumber = ep.seasonNumber,
                episodeNumber = ep.episodeNumber,
                name = ep.name.orEmpty().ifBlank { "Episode ${ep.episodeNumber}" },
                overview = ep.overview.orEmpty(),
                stillUrl = ep.stillPath?.let { NetworkModule.TMDB_IMAGE_W500 + it },
                airDate = ep.airDate,
                runtime = ep.runtime,
                voteAverage = ep.voteAverage
            )
        }
        seasonCache[key] = episodes
        return episodes
    }

    suspend fun resolveAniZipTmdbId(aniListId: Int): Int? {
        return runCatching { aniZipApi.getMappings(aniListId).mappings?.themoviedb_id }.getOrNull()
    }

    private suspend fun fetchOmdbRatings(imdbId: String?): Pair<String?, String?>? {
        if (imdbId.isNullOrBlank() || !NetworkModule.hasValidOmdbKey()) return null
        return runCatching {
            val resp = omdbApi.getByImdbId(imdbId, BuildConfig.OMDB_API_KEY)
            if (resp.Response != "True") return@runCatching null
            val imdb = resp.imdbRating?.takeIf { it != "N/A" }
            val rt = resp.Ratings.firstOrNull { it.Source.contains("Rotten Tomatoes", true) }?.Value
            imdb to rt
        }.getOrNull()
    }

    private suspend fun fetchAniListList(sort: String, page: Int): List<MediaItemUi> {
        val query = """
            query (${'$'}page: Int, ${'$'}sort: [MediaSort]) {
              Page(page: ${'$'}page, perPage: 20) {
                media(type: ANIME, sort: ${'$'}sort, isAdult: false) {
                  id
                  title { romaji english native }
                  description(asHtml: false)
                  coverImage { extraLarge large }
                  bannerImage
                  averageScore
                  seasonYear
                  episodes
                  genres
                }
              }
            }
        """.trimIndent()
        return runCatching {
            val res = aniListApi.query(
                AniListGraphQlRequest(
                    query = query,
                    variables = mapOf("page" to page, "sort" to listOf(sort))
                )
            )
            res.data?.Page?.media.orEmpty().map { it.toMediaItemUi() }
        }.getOrDefault(emptyList())
    }

    private suspend fun searchAniList(search: String): List<MediaItemUi> {
        val query = """
            query (${'$'}search: String) {
              Page(page: 1, perPage: 15) {
                media(type: ANIME, search: ${'$'}search, isAdult: false) {
                  id
                  title { romaji english native }
                  description(asHtml: false)
                  coverImage { extraLarge large }
                  bannerImage
                  averageScore
                  seasonYear
                  episodes
                  genres
                }
              }
            }
        """.trimIndent()
        return runCatching {
            val res = aniListApi.query(
                AniListGraphQlRequest(
                    query = query,
                    variables = mapOf("search" to search)
                )
            )
            res.data?.Page?.media.orEmpty().map { it.toMediaItemUi() }
        }.getOrDefault(emptyList())
    }

    private suspend fun fetchAnimeDetails(mediaKey: String, aniListId: Int): MediaDetailsUi? = coroutineScope {
        val query = """
            query (${'$'}id: Int) {
              Media(id: ${'$'}id, type: ANIME) {
                id
                title { romaji english native }
                description(asHtml: false)
                coverImage { extraLarge large }
                bannerImage
                averageScore
                seasonYear
                episodes
                duration
                status
                format
                genres
                trailer { id site }
              }
            }
        """.trimIndent()
        val mediaDef = async {
            runCatching {
                aniListApi.query(
                    AniListGraphQlRequest(query = query, variables = mapOf("id" to aniListId))
                ).data?.Media
            }.getOrNull()
        }
        val mappingDef = async {
            runCatching { aniZipApi.getMappings(aniListId) }.getOrNull()
        }

        val media = mediaDef.await() ?: return@coroutineScope null
        val mapping = mappingDef.await()
        val tmdbId = mapping?.mappings?.themoviedb_id

        val epCount = media.episodes ?: mapping?.episodes?.size ?: 12
        val seasons = if (epCount > 0) {
            listOf(
                SeasonSummaryUi(
                    id = 1,
                    seasonNumber = 1,
                    name = "Season 1",
                    episodeCount = epCount,
                    posterUrl = media.coverImage?.extraLarge ?: media.coverImage?.large
                )
            )
        } else emptyList()

        val trailerKey = media.trailer?.takeIf { it.site.equals("youtube", true) }?.id

        MediaDetailsUi(
            mediaKey = mediaKey,
            tmdbId = tmdbId,
            aniListId = media.id,
            title = media.title?.english ?: media.title?.romaji ?: media.title?.native ?: "Anime",
            originalTitle = media.title?.native ?: media.title?.romaji.orEmpty(),
            overview = media.description?.replace(Regex("<[^>]*>"), "").orEmpty(),
            posterUrl = media.coverImage?.extraLarge ?: media.coverImage?.large,
            backdropUrl = media.bannerImage ?: media.coverImage?.extraLarge,
            year = media.seasonYear?.toString().orEmpty(),
            rating = (media.averageScore ?: 0) / 10.0,
            runtimeMinutes = media.duration,
            status = media.status.orEmpty(),
            mediaType = MediaType.ANIME,
            genres = media.genres,
            seasons = seasons,
            youtubeTrailerKey = trailerKey,
            imdbId = mapping?.mappings?.imdb_id,
            totalEpisodes = epCount
        )
    }

    private fun TmdbMediaDto.toMediaItemUi(forcedType: MediaType? = null): MediaItemUi? {
        if (mediaType == "person") return null
        val resolvedType = forcedType ?: when (mediaType) {
            "tv" -> MediaType.TV
            else -> MediaType.MOVIE
        }
        val resolvedTitle = (title ?: name ?: originalTitle ?: originalName).orEmpty()
        if (resolvedTitle.isBlank()) return null

        val date = releaseDate ?: firstAirDate
        return MediaItemUi(
            mediaKey = "${resolvedType.name.lowercase()}:$id",
            tmdbId = id,
            title = resolvedTitle,
            originalTitle = (originalTitle ?: originalName).orEmpty(),
            overview = overview.orEmpty(),
            posterUrl = posterPath?.let { NetworkModule.TMDB_IMAGE_W500 + it },
            backdropUrl = (backdropPath ?: posterPath)?.let { NetworkModule.TMDB_IMAGE_ORIGINAL + it },
            year = date?.take(4).orEmpty(),
            rating = voteAverage,
            mediaType = resolvedType
        )
    }

    private fun AniListMedia.toMediaItemUi(): MediaItemUi {
        val resolvedTitle = title?.english ?: title?.romaji ?: title?.native ?: "Anime"
        return MediaItemUi(
            mediaKey = "anime:$id",
            tmdbId = null,
            aniListId = id,
            title = resolvedTitle,
            originalTitle = title?.native ?: title?.romaji.orEmpty(),
            overview = description?.replace(Regex("<[^>]*>"), "").orEmpty(),
            posterUrl = coverImage?.extraLarge ?: coverImage?.large,
            backdropUrl = bannerImage ?: coverImage?.extraLarge,
            year = seasonYear?.toString().orEmpty(),
            rating = (averageScore ?: 0) / 10.0,
            mediaType = MediaType.ANIME,
            genreNames = genres,
            episodeCount = episodes
        )
    }
}
