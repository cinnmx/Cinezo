package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TmdbPagedResponse<T>(
    val page: Int = 1,
    val results: List<T> = emptyList(),
    @Json(name = "total_pages") val totalPages: Int = 1
)

@JsonClass(generateAdapter = true)
data class TmdbMediaDto(
    val id: Int,
    val title: String? = null,
    val name: String? = null,
    @Json(name = "original_title") val originalTitle: String? = null,
    @Json(name = "original_name") val originalName: String? = null,
    val overview: String? = null,
    @Json(name = "poster_path") val posterPath: String? = null,
    @Json(name = "backdrop_path") val backdropPath: String? = null,
    @Json(name = "release_date") val releaseDate: String? = null,
    @Json(name = "first_air_date") val firstAirDate: String? = null,
    @Json(name = "vote_average") val voteAverage: Double = 0.0,
    @Json(name = "media_type") val mediaType: String? = null,
    @Json(name = "genre_ids") val genreIds: List<Int> = emptyList()
)

@JsonClass(generateAdapter = true)
data class TmdbGenreDto(
    val id: Int,
    val name: String
)

@JsonClass(generateAdapter = true)
data class TmdbVideoDto(
    val key: String,
    val site: String = "",
    val type: String = "",
    val official: Boolean = false
)

@JsonClass(generateAdapter = true)
data class TmdbVideoListDto(
    val results: List<TmdbVideoDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class TmdbCastDto(
    val id: Int,
    val name: String,
    val character: String? = null,
    @Json(name = "profile_path") val profilePath: String? = null
)

@JsonClass(generateAdapter = true)
data class TmdbCreditsDto(
    val cast: List<TmdbCastDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class TmdbExternalIdsDto(
    @Json(name = "imdb_id") val imdbId: String? = null
)

@JsonClass(generateAdapter = true)
data class TmdbSeasonSummaryDto(
    val id: Int,
    @Json(name = "season_number") val seasonNumber: Int,
    val name: String = "",
    @Json(name = "episode_count") val episodeCount: Int = 0,
    @Json(name = "poster_path") val posterPath: String? = null
)

@JsonClass(generateAdapter = true)
data class TmdbMovieDetailDto(
    val id: Int,
    val title: String? = null,
    @Json(name = "original_title") val originalTitle: String? = null,
    val tagline: String? = null,
    val overview: String? = null,
    @Json(name = "poster_path") val posterPath: String? = null,
    @Json(name = "backdrop_path") val backdropPath: String? = null,
    @Json(name = "release_date") val releaseDate: String? = null,
    @Json(name = "vote_average") val voteAverage: Double = 0.0,
    val runtime: Int? = null,
    val status: String? = null,
    val genres: List<TmdbGenreDto> = emptyList(),
    val videos: TmdbVideoListDto? = null,
    val credits: TmdbCreditsDto? = null,
    val similar: TmdbPagedResponse<TmdbMediaDto>? = null,
    val recommendations: TmdbPagedResponse<TmdbMediaDto>? = null,
    @Json(name = "external_ids") val externalIds: TmdbExternalIdsDto? = null
)

@JsonClass(generateAdapter = true)
data class TmdbTvDetailDto(
    val id: Int,
    val name: String? = null,
    @Json(name = "original_name") val originalName: String? = null,
    val tagline: String? = null,
    val overview: String? = null,
    @Json(name = "poster_path") val posterPath: String? = null,
    @Json(name = "backdrop_path") val backdropPath: String? = null,
    @Json(name = "first_air_date") val firstAirDate: String? = null,
    @Json(name = "vote_average") val voteAverage: Double = 0.0,
    @Json(name = "episode_run_time") val episodeRunTime: List<Int> = emptyList(),
    val status: String? = null,
    @Json(name = "number_of_episodes") val numberOfEpisodes: Int? = null,
    val genres: List<TmdbGenreDto> = emptyList(),
    val seasons: List<TmdbSeasonSummaryDto> = emptyList(),
    val videos: TmdbVideoListDto? = null,
    val credits: TmdbCreditsDto? = null,
    val similar: TmdbPagedResponse<TmdbMediaDto>? = null,
    val recommendations: TmdbPagedResponse<TmdbMediaDto>? = null,
    @Json(name = "external_ids") val externalIds: TmdbExternalIdsDto? = null
)

@JsonClass(generateAdapter = true)
data class TmdbEpisodeDto(
    val id: Int,
    @Json(name = "episode_number") val episodeNumber: Int,
    @Json(name = "season_number") val seasonNumber: Int,
    val name: String? = null,
    val overview: String? = null,
    @Json(name = "still_path") val stillPath: String? = null,
    @Json(name = "air_date") val airDate: String? = null,
    val runtime: Int? = null,
    @Json(name = "vote_average") val voteAverage: Double = 0.0
)

@JsonClass(generateAdapter = true)
data class TmdbSeasonDetailDto(
    val id: Int,
    @Json(name = "season_number") val seasonNumber: Int,
    val name: String? = null,
    val episodes: List<TmdbEpisodeDto> = emptyList()
)
