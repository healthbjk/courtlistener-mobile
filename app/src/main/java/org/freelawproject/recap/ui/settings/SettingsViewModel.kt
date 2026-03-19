package org.freelawproject.recap.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.freelawproject.recap.data.local.SettingsDataStore
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsDataStore: SettingsDataStore,
    private val okHttpClient: OkHttpClient
) : ViewModel() {

    val apiToken = settingsDataStore.apiToken
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val autoUpload = settingsDataStore.autoUpload
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val debugMode = settingsDataStore.debugMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _connectionTestResult = MutableStateFlow<String?>(null)
    val connectionTestResult: StateFlow<String?> = _connectionTestResult.asStateFlow()

    fun setApiToken(token: String) {
        viewModelScope.launch {
            settingsDataStore.setApiToken(token)
        }
    }

    fun setAutoUpload(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setAutoUpload(enabled)
        }
    }

    fun setDebugMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setDebugMode(enabled)
        }
    }

    fun testConnection() {
        viewModelScope.launch {
            _connectionTestResult.value = "Testing..."
            try {
                val token = apiToken.value
                if (token.isBlank()) {
                    _connectionTestResult.value = "Enter an API token first"
                    return@launch
                }

                val request = Request.Builder()
                    .url("https://www.courtlistener.com/api/rest/v4/recap/?format=json")
                    .header("Authorization", "Token $token")
                    .build()

                val response = okHttpClient.newCall(request).execute()
                _connectionTestResult.value = if (response.isSuccessful) {
                    "Connected successfully"
                } else if (response.code == 401) {
                    "Invalid API token"
                } else {
                    "Error: HTTP ${response.code}"
                }
            } catch (e: Exception) {
                _connectionTestResult.value = "Connection failed: ${e.message}"
            }
        }
    }
}
