package com.companion.sheets.data.remote.api

import com.companion.sheets.data.remote.dto.script.*
import retrofit2.Response
import retrofit2.http.*

interface AppsScriptApi {

    /**
     * Executes a function in an Apps Script project.
     * Note: Target script must be deployed as an API Executable.
     */
    @POST("v1/scripts/{scriptId}:run")
    suspend fun runScript(
        @Path("scriptId") scriptId: String,
        @Body request: ExecutionRequestDto
    ): Response<OperationDto>

    @GET("v1/projects/{scriptId}/content")
    suspend fun getProjectContent(
        @Path("scriptId") scriptId: String,
        @Query("versionNumber") versionNumber: Int? = null
    ): Response<ProjectContentDto>

    @PUT("v1/projects/{scriptId}/content")
    suspend fun updateProjectContent(
        @Path("scriptId") scriptId: String,
        @Body content: ProjectContentDto
    ): Response<ProjectContentDto>
}