package org.freelawproject.recap.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "recap_settings")

class SettingsDataStore(private val context: Context) {

    companion object {
        val API_TOKEN = stringPreferencesKey("api_token")
        val AUTO_UPLOAD = booleanPreferencesKey("auto_upload")
        val DEBUG_MODE = booleanPreferencesKey("debug_mode")
    }

    val apiToken: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[API_TOKEN] ?: ""
    }

    val autoUpload: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[AUTO_UPLOAD] ?: true
    }

    val debugMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[DEBUG_MODE] ?: false
    }

    suspend fun setApiToken(token: String) {
        context.dataStore.edit { prefs ->
            prefs[API_TOKEN] = token
        }
    }

    suspend fun setAutoUpload(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[AUTO_UPLOAD] = enabled
        }
    }

    suspend fun setDebugMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[DEBUG_MODE] = enabled
        }
    }
}
