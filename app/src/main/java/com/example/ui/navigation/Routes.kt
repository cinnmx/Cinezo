package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
object ExploreRoute

@Serializable
object WatchlistRoute

@Serializable
object DownloadsRoute

@Serializable
object SettingsRoute

@Serializable
data class DetailRoute(
    val mediaKey: String,
    val tmdbId: Int? = null,
    val aniListId: Int? = null,
    val mediaType: String
)

@Serializable
data class PlayerRoute(
    val mediaKey: String,
    val title: String,
    val subtitle: String = "",
    val tmdbId: Int? = null,
    val aniListId: Int? = null,
    val mediaType: String,
    val season: Int? = null,
    val episode: Int? = null,
    val localFilePath: String? = null,
    val isHls: Boolean = false,
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    val resumePositionMs: Long = 0L
)

@Serializable
data class TrailerRoute(
    val youtubeKey: String,
    val title: String
)
