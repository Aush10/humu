package com.companion.sheets.data.remote.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class DriveFileListDto(
    @Json(name = "files") val files: List<DriveFileDto> = emptyList(),
    @Json(name = "nextPageToken") val nextPageToken: String? = null
)

@JsonClass(generateAdapter = true)
data class DriveFileDto(
    @Json(name = "id") val id: String,
    @Json(name = "name") val name: String,
    @Json(name = "mimeType") val mimeType: String,
    @Json(name = "parents") val parents: List<String>? = null
)

interface GoogleDriveApi {

    /**
     * Search for Apps Script projects associated with the parent container or matching mimeType
     */
    @GET("drive/v3/files")
    suspend fun searchFiles(
        @Query("q") query: String,
        @Query("fields") fields: String = "nextPageToken, files(id, name, mimeType, parents)",
        @Query("pageSize") pageSize: Int = 20
    ): Response<DriveFileListDto>
}