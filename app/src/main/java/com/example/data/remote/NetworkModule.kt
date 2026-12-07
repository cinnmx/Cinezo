package com.example.data.remote

import android.content.Context
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Cache
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit

object NetworkModule {

    private const val TMDB_BASE_URL = "https://api.themoviedb.org/3/"
    private const val ANILIST_BASE_URL = "https://graphql.anilist.co/"
    private const val ANIZIP_BASE_URL = "https://api.ani.zip/"
    private const val OMDB_BASE_URL = "https://www.omdbapi.com/"

    const val TMDB_IMAGE_W500 = "https://image.tmdb.org/t/p/w500"
    const val TMDB_IMAGE_ORIGINAL = "https://image.tmdb.org/t/p/original"

    @Volatile
    private var okHttpClient: OkHttpClient? = null

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    fun getOkHttpClient(context: Context): OkHttpClient {
        return okHttpClient ?: synchronized(this) {
            okHttpClient ?: run {
                val cacheDir = File(context.cacheDir, "http_cache")
                val cache = Cache(cacheDir, 16L * 1024L * 1024L)
                OkHttpClient.Builder()
                    .cache(cache)
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .followRedirects(true)
                    .followSslRedirects(true)
                    .build()
                    .also { okHttpClient = it }
            }
        }
    }

    fun tmdbApi(context: Context): TmdbApi =
        Retrofit.Builder()
            .baseUrl(TMDB_BASE_URL)
            .client(getOkHttpClient(context))
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(TmdbApi::class.java)

    fun aniListApi(context: Context): AniListApi =
        Retrofit.Builder()
            .baseUrl(ANILIST_BASE_URL)
            .client(getOkHttpClient(context))
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AniListApi::class.java)

    fun aniZipApi(context: Context): AniZipApi =
        Retrofit.Builder()
            .baseUrl(ANIZIP_BASE_URL)
            .client(getOkHttpClient(context))
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AniZipApi::class.java)

    fun omdbApi(context: Context): OmdbApi =
        Retrofit.Builder()
            .baseUrl(OMDB_BASE_URL)
            .client(getOkHttpClient(context))
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OmdbApi::class.java)

    fun hasValidTmdbKey(): Boolean {
        val key = BuildConfig.TMDB_API_KEY
        return key.isNotBlank() && key != "MY_TMDB_API_KEY"
    }

    fun hasValidOmdbKey(): Boolean {
        val key = BuildConfig.OMDB_API_KEY
        return key.isNotBlank() && key != "MY_OMDB_API_KEY"
    }
}
