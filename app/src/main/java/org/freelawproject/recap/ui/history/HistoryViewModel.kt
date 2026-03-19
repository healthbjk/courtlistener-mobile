package org.freelawproject.recap.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.freelawproject.recap.data.model.UploadEntity
import org.freelawproject.recap.data.repository.UploadRepository
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val uploadRepository: UploadRepository
) : ViewModel() {

    val uploads = uploadRepository.allUploads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun retryUpload(upload: UploadEntity) {
        viewModelScope.launch {
            uploadRepository.retryUpload(upload.id)
        }
    }

    fun deleteUpload(upload: UploadEntity) {
        viewModelScope.launch {
            uploadRepository.deleteUpload(upload.id)
        }
    }
}
