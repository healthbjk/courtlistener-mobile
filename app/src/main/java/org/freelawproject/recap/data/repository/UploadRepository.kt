package org.freelawproject.recap.data.repository

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import org.freelawproject.recap.data.local.SettingsDataStore
import org.freelawproject.recap.data.local.UploadDao
import org.freelawproject.recap.data.model.UploadEntity
import org.freelawproject.recap.data.model.UploadStatus
import org.freelawproject.recap.worker.UploadWorker
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UploadRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val uploadDao: UploadDao,
    private val settingsDataStore: SettingsDataStore
) {

    val allUploads: Flow<List<UploadEntity>> = uploadDao.getAllUploads()

    suspend fun enqueueUpload(upload: UploadEntity): Long {
        val id = uploadDao.insert(upload)
        scheduleUploadWork(id)
        return id
    }

    suspend fun retryUpload(id: Long) {
        uploadDao.updateStatus(id, UploadStatus.PENDING.name)
        scheduleUploadWork(id)
    }

    suspend fun deleteUpload(id: Long) {
        uploadDao.delete(id)
    }

    suspend fun getUpload(id: Long): UploadEntity? {
        return uploadDao.getById(id)
    }

    fun pendingCount(): Flow<Int> {
        return uploadDao.countByStatus(UploadStatus.PENDING.name)
    }

    private fun scheduleUploadWork(uploadId: Long) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val workRequest = OneTimeWorkRequestBuilder<UploadWorker>()
            .setConstraints(constraints)
            .setInputData(workDataOf(UploadWorker.KEY_UPLOAD_ID to uploadId))
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                "upload_$uploadId",
                ExistingWorkPolicy.KEEP,
                workRequest
            )
    }
}
