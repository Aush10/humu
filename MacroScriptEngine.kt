package com.companion.sheets.domain.engine

import com.companion.sheets.core.util.AppResult
import com.companion.sheets.data.remote.api.AppsScriptApi
import com.companion.sheets.data.remote.dto.script.ExecutionRequestDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MacroScriptEngine @Inject constructor(
    private val scriptApi: AppsScriptApi
) : ExecutionEngine {

    override val engineType: EngineType = EngineType.APPS_SCRIPT_MACRO

    override suspend fun execute(request: ExecutionRequest): AppResult<ExecutionResult> =
        withContext(Dispatchers.IO) {
            when (request) {
                is ExecutionRequest.MacroExecution -> {
                    val startTime = System.currentTimeMillis()
                    try {
                        val body = ExecutionRequestDto(
                            function = request.functionName,
                            parameters = request.parameters,
                            devMode = request.devMode
                        )
                        val response = scriptApi.runScript(
                            scriptId = request.scriptId,
                            request = body
                        )

                        val duration = System.currentTimeMillis() - startTime

                        if (response.isSuccessful && response.body() != null) {
                            val op = response.body()!!
                            if (op.error != null) {
                                AppResult.Error(
                                    RuntimeException("Apps Script Error: ${op.error.message} (Code: ${op.error.code})")
                                )
                            } else {
                                val resultVal = op.response?.get("result")
                                AppResult.Success(
                                    ExecutionResult.MacroSuccess(
                                        returnValue = resultVal,
                                        executionDurationMs = duration
                                    )
                                )
                            }
                        } else {
                            AppResult.Error(
                                RuntimeException("Apps Script HTTP Error: ${response.code()} ${response.message()}")
                            )
                        }
                    } catch (e: Exception) {
                        AppResult.Error(e)
                    }
                }

                else -> {
                    AppResult.Error(IllegalArgumentException("MacroScriptEngine only supports MacroExecution"))
                }
            }
        }
}