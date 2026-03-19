package org.freelawproject.recap.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UploadResponse(
    val id: Long,
    val court: String,
    val docket: String? = null,
    @SerialName("docket_entry")
    val docketEntry: String? = null,
    @SerialName("recap_document")
    val recapDocument: String? = null,
    @SerialName("date_created")
    val dateCreated: String,
    @SerialName("date_modified")
    val dateModified: String,
    @SerialName("pacer_case_id")
    val pacerCaseId: String? = null,
    @SerialName("pacer_doc_id")
    val pacerDocId: String? = null,
    @SerialName("document_number")
    val documentNumber: Int? = null,
    @SerialName("attachment_number")
    val attachmentNumber: Int? = null,
    val status: Int,
    @SerialName("upload_type")
    val uploadType: Int,
    @SerialName("error_message")
    val errorMessage: String? = null,
    val debug: Boolean = false
)
