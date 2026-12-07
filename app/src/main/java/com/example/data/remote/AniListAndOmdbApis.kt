package com.example.data.remote

import com.squareup.moshi.JsonClass
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class AniListGraphQlRequest(
    val query: String,
    val variables: Map<String, Any> = emptyMap()
)

@JsonClass(generateAdapter = true)
data class AniListResponse(
    val data: AniListData? = null
)

@JsonClass(generateAdapter = true)
data class AniListData(
    val Page: AniListPage? = null,
    val Media: AniListMedia? = null
)

@JsonClass(generateAdapter = true)
data class AniListPage(
    val media: List<AniListMedia> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AniListMedia(
    val id: Int,
    val title: AniListTitle? = null,
    val description: String? = null,
    val coverImage: AniListCoverImage? = null,
    val bannerImage: String? = null,
    val averageScore: Int? = null,
    val seasonYear: Int? = null,
    val episodes: Int? = null,
    val duration: Int? = null,
    val status: String? = null,
    val format: String? = null,
    val genres: List<String> = emptyList(),
    val trailer: AniListTrailer? = null
)

@JsonClass(generateAdapter = true)
data class AniListTitle(
    val romaji: String? = null,
    val english: String? = null,
    val native: String? = null
)

@JsonClass(generateAdapter = true)
data class AniListCoverImage(
    val extraLarge: String? = null,
    val large: String? = null
)

@JsonClass(generateAdapter = true)
data class AniListTrailer(
    val id: String? = null,
    val site: String? = null
)

interface AniListApi {
    @POST(".")
    suspend fun query(@Body body: AniListGraphQlRequest): AniListResponse
}

@JsonClass(generateAdapter = true)
data class AniZipMappingResponse(
    val mappings: AniZipMappings? = null,
    val episodes: Map<String, AniZipEpisodeDto>? = null
)

@JsonClass(generateAdapter = true)
data class AniZipMappings(
    val themoviedb_id: Int? = null,
    val imdb_id: String? = null,
    val thetvdb_id: Int? = null,
    val type: String? = null
)

@JsonClass(generateAdapter = true)
data class AniZipEpisodeDto(
    val episodeNumber: Int? = null,
    val seasonNumber: Int? = null,
    val title: Map<String, String>? = null,
    val overview: String? = null,
    val image: String? = null,
    val airDate: String? = null,
    val runtime: Int? = null
)

interface AniZipApi {
    @GET("mappings")
    suspend fun getMappings(@Query("anilist_id") aniListId: Int): AniZipMappingResponse
}

@JsonClass(generateAdapter = true)
data class OmdbRatingDto(
    val Source: String = "",
    val Value: String = ""
)

@JsonClass(generateAdapter = true)
data class OmdbResponse(
    val Response: String = "False",
    val imdbRating: String? = null,
    val Ratings: List<OmdbRatingDto> = emptyList()
)

interface OmdbApi {
    @GET(".")
    suspend fun getByImdbId(
        @Query("i") imdbId: String,
        @Query("apikey") apiKey: String
    ): OmdbResponse
}
