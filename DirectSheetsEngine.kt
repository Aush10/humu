package com.companion.sheets.domain.engine

import com.companion.sheets.core.util.AppResult
import com.companion.sheets.data.remote.api.GoogleSheetsApi
import com.companion.sheets.data.remote.dto.sheets.BatchUpdateSpreadsheetRequestDto
import com.companion.sheets.data.remote.dto.sheets.ValueRangeDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DirectSheetsEngine @Inject constructor(
    private val sheetsApi: GoogleSheetsApi
) : ExecutionEngine {

    override val engineType: EngineType = EngineType.DIRECT_SHEETS_V4

    override suspend fun execute(request: ExecutionRequest): AppResult<ExecutionResult> =
        withContext(Dispatchers.IO) {
            when (request) {
                is ExecutionRequest.DirectBatchUpdate -> {
                    try {
                        val body = ValueRangeDto(
                            range = request.range,
                            values = request.values
                        )
                        val response = sheetsApi.updateValues(
                            spreadsheetId = request.spreadsheetId,
                            range = request.range,
                            body = body
                        )

                        if (response.isSuccessful && response.body() != null) {
                            val res = response.body()!!
                            AppResult.Success(
                                ExecutionResult.DirectSuccess(
                                    updatedCells = res.updatedCells,
                                    range = res.updatedRange
                                )
                            )
                        } else {
                            AppResult.Error(
                                RuntimeException("Sheets API error: ${response.code()} ${response.message()}")
                            )
                        }
                    } catch (e: Exception) {
                        AppResult.Error(e)
                    }
                }

                is ExecutionRequest.DirectFormatRequest -> {
                    try {
                        val body = BatchUpdateSpreadsheetRequestDto(requests = request.rawRequests)
                        val response = sheetsApi.batchUpdateSpreadsheet(
                            spreadsheetId = request.spreadsheetId,
                            body = body
                        )

                        if (response.isSuccessful) {
                            AppResult.Success(
                                ExecutionResult.DirectSuccess(
                                    updatedCells = request.rawRequests.size,
                                    range = "FORMAT_APPLIED"
                                )
                            )
                        } else {
                            AppResult.Error(
                                RuntimeException("Format update failed: ${response.code()} ${response.message()}")
                            )
                        }
                    } catch (e: Exception) {
                        AppResult.Error(e)
                    }
                }

                is ExecutionRequest.MacroExecution -> {
                    AppResult.Error(IllegalArgumentException("DirectSheetsEngine does not support MacroExecution"))
                }
            }
        }
}