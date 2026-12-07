package com.example.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class MediaType {
    MOVIE,
    TV,
    ANIME
}

data class MediaItemUi(
    val mediaKey: String,
    val tmdbId: Int?,
    val aniListId: Int? = null,
    val title: String,
    val originalTitle: String = "",
    val overview: String = "",
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    val year: String = "",
    val rating: Double = 0.0,
    val mediaType: MediaType = MediaType.MOVIE,
    val genreNames: List<String> = emptyList(),
    val episodeCount: Int? = null
)

data class MediaDetailsUi(
    val mediaKey: String,
    val tmdbId: Int?,
    val aniListId: Int? = null,
    val title: String,
    val originalTitle: String = "",
    val tagline: String = "",
    val overview: String = "",
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    val year: String = "",
    val rating: Double = 0.0,
    val runtimeMinutes: Int? = null,
    val status: String = "",
    val mediaType: MediaType,
    val genres: List<String> = emptyList(),
    val cast: List<CastMemberUi> = emptyList(),
    val seasons: List<SeasonSummaryUi> = emptyList(),
    val similar: List<MediaItemUi> = emptyList(),
    val youtubeTrailerKey: String? = null,
    val imdbId: String? = null,
    val omdbImdbRating: String? = null,
    val omdbRottenTomatoes: String? = null,
    val totalEpisodes: Int? = null
)

data class CastMemberUi(
    val id: Int,
    val name: String,
    val character: String,
    val profileUrl: String?
)

data class SeasonSummaryUi(
    val id: Int,
    val seasonNumber: Int,
    val name: String,
    val episodeCount: Int,
    val posterUrl: String?
)

data class EpisodeUi(
    val id: Int,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val name: String,
    val overview: String,
    val stillUrl: String?,
    val airDate: String?,
    val runtime: Int?,
    val voteAverage: Double
)

data class GenreUi(
    val id: Int,
    val nameAr: String,
    val nameEn: String
) {
    fun localized(isArabic: Boolean): String = if (isArabic) nameAr else nameEn
}
