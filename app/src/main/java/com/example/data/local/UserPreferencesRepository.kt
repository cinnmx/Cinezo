package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "cinnmx_prefs")

data class UserPreferences(
    val language: String = "ar",
    val preferredQuality: String = "1080p",
    val wifiOnlyDownloads: Boolean = false,
    val autoNextEpisode: Boolean = true
) {
    val isArabic: Boolean get() = language == "ar"
}

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val QUALITY = stringPreferencesKey("preferred_quality")
        val WIFI_ONLY = booleanPreferencesKey("wifi_only_downloads")
        val AUTO_NEXT = booleanPreferencesKey("auto_next_episode")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            language = prefs[Keys.LANGUAGE] ?: "ar",
            preferredQuality = prefs[Keys.QUALITY] ?: "1080p",
            wifiOnlyDownloads = prefs[Keys.WIFI_ONLY] ?: false,
            autoNextEpisode = prefs[Keys.AUTO_NEXT] ?: true
        )
    }

    suspend fun setLanguage(lang: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = lang }
    }

    suspend fun setPreferredQuality(quality: String) {
        context.dataStore.edit { it[Keys.QUALITY] = quality }
    }

    suspend fun setWifiOnlyDownloads(wifiOnly: Boolean) {
        context.dataStore.edit { it[Keys.WIFI_ONLY] = wifiOnly }
    }

    suspend fun setAutoNextEpisode(autoNext: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_NEXT] = autoNext }
    }
}
