package org.freelawproject.recap.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.freelawproject.recap.data.local.SettingsDataStore
import org.freelawproject.recap.data.local.UploadDao
import org.freelawproject.recap.data.model.UploadStatus
import org.freelawproject.recap.data.remote.CourtListenerApi
import java.io.File

@HiltWorker
class UploadWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val api: CourtListenerApi,
    private val uploadDao: UploadDao,
    private val settingsDataStore: SettingsDataStore
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        const val KEY_UPLOAD_ID = "upload_id"
    }

    override suspend fun doWork(): Result {
        val uploadId = inputData.getLong(KEY_UPLOAD_ID, -1)
        if (uploadId == -1L) return Result.failure()

        val upload = uploadDao.getById(uploadId) ?: return Result.failure()
        val token = settingsDataStore.apiToken.first()
        if (token.isBlank()) return Result.failure()

        val debugMode = settingsDataStore.debugMode.first()

        uploadDao.updateStatus(uploadId, UploadStatus.UPLOADING.name)

        return try {
            val file = File(upload.filePath)
            if (!file.exists()) {
                uploadDao.updateStatus(uploadId, UploadStatus.FAILED.name, "File not found")
                return Result.failure()
            }

            val mimeType = if (upload.filePath.endsWith(".pdf")) {
                "application/pdf"
            } else {
                "text/html"
            }

            val filePart = MultipartBody.Part.createFormData(
                "filepath_local",
                file.name,
                file.asRequestBody(mimeType.toMediaType())
            )

            val textType = "text/plain".toMediaType()

            val response = api.uploadDocument(
                authToken = "Token $token",
                uploadType = upload.uploadType.toString().toRequestBody(textType),
                court = upload.court.toRequestBody(textType),
                pacerCaseId = upload.pacerCaseId?.toRequestBody(textType),
                pacerDocId = upload.pacerDocId?.toRequestBody(textType),
                documentNumber = upload.documentNumber?.toRequestBody(textType),
                attachmentNumber = upload.attachmentNumber?.toString()?.toRequestBody(textType),
                debug = if (debugMode) "true".toRequestBody(textType) else null,
                file = filePart
            )

            if (response.isSuccessful) {
                val body = response.body()
                uploadDao.updateStatus(
                    uploadId,
                    UploadStatus.SUCCESS.name,
                    body?.errorMessage ?: "Upload successful"
                )
                // Clean up the local file after successful upload
                file.delete()
                Result.success()
            } else {
                val errorBody = response.errorBody()?.string() ?: "Upload failed (${response.code()})"
                uploadDao.updateStatus(uploadId, UploadStatus.FAILED.name, errorBody)
                if (runAttemptCount < 3) Result.retry() else Result.failure()
            }
        } catch (e: Exception) {
            uploadDao.updateStatus(uploadId, UploadStatus.FAILED.name, e.message)
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }
}
