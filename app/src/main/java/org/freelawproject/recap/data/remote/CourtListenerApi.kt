package org.freelawproject.recap.data.remote

import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.freelawproject.recap.data.model.UploadResponse
import retrofit2.Response
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.GET
import retrofit2.http.Url

interface CourtListenerApi {

    @Multipart
    @POST("api/rest/v4/recap/")
    suspend fun uploadDocument(
        @Header("Authorization") authToken: String,
        @Part("upload_type") uploadType: RequestBody,
        @Part("court") court: RequestBody,
        @Part("pacer_case_id") pacerCaseId: RequestBody?,
        @Part("pacer_doc_id") pacerDocId: RequestBody?,
        @Part("document_number") documentNumber: RequestBody?,
        @Part("attachment_number") attachmentNumber: RequestBody?,
        @Part("debug") debug: RequestBody?,
        @Part file: MultipartBody.Part
    ): Response<UploadResponse>

    @GET("api/rest/v4/recap/{id}/")
    suspend fun getUploadStatus(
        @Header("Authorization") authToken: String,
        @retrofit2.http.Path("id") id: Long
    ): Response<UploadResponse>
}
