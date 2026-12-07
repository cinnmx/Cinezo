package com.example

import android.app.Application
import com.example.data.download.OfflineDownloadManager
import com.example.data.local.CinnmxDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.remote.NetworkModule
import com.example.data.repository.MediaRepository

class AppContainer(application: Application) {
    val database: CinnmxDatabase by lazy { CinnmxDatabase.getInstance(application) }
    val preferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(application) }

    private val tmdbApi by lazy { NetworkModule.tmdbApi(application) }
    private val aniListApi by lazy { NetworkModule.aniListApi(application) }
    private val aniZipApi by lazy { NetworkModule.aniZipApi(application) }
    private val omdbApi by lazy { NetworkModule.omdbApi(application) }

    val mediaRepository: MediaRepository by lazy {
        MediaRepository(
            context = application,
            dao = database.cinnmxDao(),
            tmdbApi = tmdbApi,
            aniListApi = aniListApi,
            aniZipApi = aniZipApi,
            omdbApi = omdbApi
        )
    }

    val downloadManager: OfflineDownloadManager by lazy {
        OfflineDownloadManager(
            context = application,
            dao = database.cinnmxDao(),
            prefsRepo = preferencesRepository,
            aniZipApi = aniZipApi
        )
    }
}

class CinnmxApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
