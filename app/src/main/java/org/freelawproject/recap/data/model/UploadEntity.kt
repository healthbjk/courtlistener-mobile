package org.freelawproject.recap.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "uploads")
data class UploadEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "upload_type")
    val uploadType: Int,

    val court: String,

    @ColumnInfo(name = "pacer_case_id")
    val pacerCaseId: String? = null,

    @ColumnInfo(name = "pacer_doc_id")
    val pacerDocId: String? = null,

    @ColumnInfo(name = "document_number")
    val documentNumber: String? = null,

    @ColumnInfo(name = "attachment_number")
    val attachmentNumber: Int? = null,

    @ColumnInfo(name = "file_path")
    val filePath: String,

    val status: String = UploadStatus.PENDING.name,

    @ColumnInfo(name = "error_message")
    val errorMessage: String? = null,

    @ColumnInfo(name = "courtlistener_id")
    val courtListenerId: Long? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
