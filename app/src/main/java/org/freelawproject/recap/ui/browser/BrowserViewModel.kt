package org.freelawproject.recap.ui.browser

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.freelawproject.recap.data.local.SettingsDataStore
import org.freelawproject.recap.data.model.UploadEntity
import org.freelawproject.recap.data.model.UploadStatus
import org.freelawproject.recap.data.model.UploadType
import org.freelawproject.recap.data.repository.UploadRepository
import org.freelawproject.recap.domain.pacer.PacerUrlParser
import java.io.File
import javax.inject.Inject

data class BrowserUiState(
    val currentUrl: String = "https://pacer.uscourts.gov",
    val isOnPacerSite: Boolean = false,
    val currentCourt: String? = null,
    val currentPacerCaseId: String? = null,
    val lastUploadMessage: String? = null
)

@HiltViewModel
class BrowserViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val uploadRepository: UploadRepository,
    private val settingsDataStore: SettingsDataStore,
    private val okHttpClient: OkHttpClient
) : ViewModel() {

    private val _uiState = MutableStateFlow(BrowserUiState())
    val uiState: StateFlow<BrowserUiState> = _uiState.asStateFlow()

    val autoUpload = settingsDataStore.autoUpload
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun onUrlChanged(url: String) {
        val metadata = PacerUrlParser.parse(url)
        _uiState.value = _uiState.value.copy(
            currentUrl = url,
            isOnPacerSite = metadata.isPacerSite,
            currentCourt = metadata.court ?: _uiState.value.currentCourt,
            currentPacerCaseId = metadata.pacerCaseId ?: _uiState.value.currentPacerCaseId
        )
    }

    fun onPdfDownloadIntercepted(
        url: String,
        cookies: String?,
        pacerDocId: String?,
        documentNumber: String?
    ) {
        viewModelScope.launch {
            if (!autoUpload.value) return@launch

            val token = settingsDataStore.apiToken.first()
            if (token.isBlank()) {
                _uiState.value = _uiState.value.copy(
                    lastUploadMessage = "Set your CourtListener API token in Settings"
                )
                return@launch
            }

            val court = _uiState.value.currentCourt
            if (court == null) {
                _uiState.value = _uiState.value.copy(
                    lastUploadMessage = "Could not determine court"
                )
                return@launch
            }

            try {
                // Download the PDF using OkHttp with PACER session cookies
                val requestBuilder = Request.Builder().url(url)
                if (!cookies.isNullOrBlank()) {
                    requestBuilder.header("Cookie", cookies)
                }
                val response = okHttpClient.newCall(requestBuilder.build()).execute()

                if (!response.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        lastUploadMessage = "Failed to download PDF from PACER"
                    )
                    return@launch
                }

                // Save to app-internal storage
                val uploadsDir = File(context.filesDir, "uploads")
                uploadsDir.mkdirs()
                val fileName = "${pacerDocId ?: System.currentTimeMillis()}.pdf"
                val file = File(uploadsDir, fileName)
                response.body?.byteStream()?.use { input ->
                    file.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                // Create upload entity and enqueue
                val upload = UploadEntity(
                    uploadType = UploadType.PDF.value,
                    court = court,
                    pacerCaseId = _uiState.value.currentPacerCaseId,
                    pacerDocId = pacerDocId,
                    documentNumber = documentNumber,
                    filePath = file.absolutePath,
                    status = UploadStatus.PENDING.name
                )
                uploadRepository.enqueueUpload(upload)

                _uiState.value = _uiState.value.copy(
                    lastUploadMessage = "PDF queued for upload to RECAP"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    lastUploadMessage = "Error: ${e.message}"
                )
            }
        }
    }

    fun onDocketPageLoaded(html: String, url: String, uploadType: UploadType) {
        viewModelScope.launch {
            if (!autoUpload.value) return@launch

            val token = settingsDataStore.apiToken.first()
            if (token.isBlank()) return@launch

            val court = _uiState.value.currentCourt ?: return@launch

            try {
                val uploadsDir = File(context.filesDir, "uploads")
                uploadsDir.mkdirs()
                val fileName = "${System.currentTimeMillis()}.html"
                val file = File(uploadsDir, fileName)
                file.writeText(html)

                val upload = UploadEntity(
                    uploadType = uploadType.value,
                    court = court,
                    pacerCaseId = _uiState.value.currentPacerCaseId,
                    filePath = file.absolutePath,
                    status = UploadStatus.PENDING.name
                )
                uploadRepository.enqueueUpload(upload)

                _uiState.value = _uiState.value.copy(
                    lastUploadMessage = "Docket page queued for upload"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    lastUploadMessage = "Error: ${e.message}"
                )
            }
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(lastUploadMessage = null)
    }
}
