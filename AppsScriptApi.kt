package com.companion.sheets.data.remote.dto.script

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ExecutionRequestDto(
    @Json(name = "function") val function: String,
    @Json(name = "parameters") val parameters: List<Any> = emptyList(),
    @Json(name = "sessionState") val sessionState: String? = null,
    @Json(name = "devMode") val devMode: Boolean = false
)

@JsonClass(generateAdapter = true)
data class OperationDto(
    @Json(name = "done") val done: Boolean,
    @Json(name = "response") val response: Map<String, Any>?,
    @Json(name = "error") val error: ScriptStatusErrorDto?
)

@JsonClass(generateAdapter = true)
data class ScriptStatusErrorDto(
    @Json(name = "code") val code: Int,
    @Json(name = "message") val message: String,
    @Json(name = "details") val details: List<Map<String, Any>>?
)

@JsonClass(generateAdapter = true)
data class ProjectContentDto(
    @Json(name = "scriptId") val scriptId: String?,
    @Json(name = "files") val files: List<ScriptFileDto>
)

@JsonClass(generateAdapter = true)
data class ScriptFileDto(
    @Json(name = "name") val name: String,
    @Json(name = "type") val type: String, // "SERVER_JS" or "JSON"
    @Json(name = "source") val source: String,
    @Json(name = "lastModifyUser") val lastModifyUser: Map<String, Any>? = null,
    @Json(name = "createTime") val createTime: String? = null,
    @Json(name = "updateTime") val updateTime: String? = null
)