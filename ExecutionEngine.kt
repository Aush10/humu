package com.companion.sheets.domain.engine

import com.companion.sheets.core.util.AppResult

sealed interface ExecutionRequest {
    data class DirectBatchUpdate(
        val spreadsheetId: String,
        val range: String,
        val values: List<List<Any>>
    ) : ExecutionRequest

    data class DirectFormatRequest(
        val spreadsheetId: String,
        val rawRequests: List<Map<String, Any>>
    ) : ExecutionRequest

    data class MacroExecution(
        val scriptId: String,
        val functionName: String,
        val parameters: List<Any> = emptyList(),
        val devMode: Boolean = false
    ) : ExecutionRequest
}

sealed interface ExecutionResult {
    data class DirectSuccess(
        val updatedCells: Int,
        val range: String
    ) : ExecutionResult

    data class MacroSuccess(
        val returnValue: Any?,
        val executionDurationMs: Long
    ) : ExecutionResult

    data class Failure(
        val message: String,
        val cause: Throwable? = null
    ) : ExecutionResult
}

interface ExecutionEngine {
    val engineType: EngineType
    suspend fun execute(request: ExecutionRequest): AppResult<ExecutionResult>
}

enum class EngineType {
    DIRECT_SHEETS_V4,
    APPS_SCRIPT_MACRO
}