package com.companion.sheets.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.companion.sheets.core.util.AppResult
import com.companion.sheets.data.local.dao.OfflineActionDao
import com.companion.sheets.data.local.entity.ActionStatus
import com.companion.sheets.data.local.entity.ActionType
import com.companion.sheets.data.local.entity.OfflineActionEntity
import com.companion.sheets.domain.engine.DirectSheetsEngine
import com.companion.sheets.domain.engine.ExecutionRequest
import com.companion.sheets.domain.engine.MacroScriptEngine
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

@HiltWorker
class OfflineSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val actionDao: OfflineActionDao,
    private val directEngine: DirectSheetsEngine,
    private val macroEngine: MacroScriptEngine,
    private val moshi: Moshi
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val pendingActions = actionDao.getActionsByStatus(ActionStatus.PENDING)
        if (pendingActions.isEmpty()) return@withContext Result.success()

        var hasFatalErrors = false

        for (action in pendingActions) {
            actionDao.updateStatus(action.actionId, ActionStatus.IN_PROGRESS)

            val executionResult = executeAction(action)

            when (executionResult) {
                is AppResult.Success -> {
                    actionDao.updateStatus(action.actionId, ActionStatus.COMPLETED)
                }
                is AppResult.Error -> {
                    val nextRetry = action.retryCount + 1
                    val errorMsg = executionResult.exception.message ?: "Unknown execution error"

                    if (nextRetry >= action.maxRetries) {
                        actionDao.recordFailure(action.actionId, error = errorMsg, status = ActionStatus.FAILED)
                        hasFatalErrors = true
                    } else {
                        actionDao.recordFailure(action.actionId, error = errorMsg, status = ActionStatus.PENDING)
                        return@withContext Result.retry()
                    }
                }
            }
        }

        actionDao.purgeCompleted()

        if (hasFatalErrors) Result.failure() else Result.success()
    }

    private suspend fun executeAction(entity: OfflineActionEntity): AppResult<*> {
        return try {
            when (entity.actionType) {
                ActionType.DIRECT_VALUE_UPDATE -> {
                    val type = Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
                    val adapter = moshi.adapter<Map<String, Any>>(type)
                    val payload = adapter.fromJson(entity.payloadJson) ?: throw IllegalArgumentException("Malformed payload")

                    val range = payload["range"] as String
                    @Suppress("UNCHECKED_CAST")
                    val values = payload["values"] as List<List<Any>>

                    directEngine.execute(
                        ExecutionRequest.DirectBatchUpdate(
                            spreadsheetId = entity.spreadsheetId,
                            range = range,
                            values = values
                        )
                    )
                }

                ActionType.DIRECT_FORMAT_BATCH -> {
                    val listType = Types.newParameterizedType(
                        List::class.java,
                        Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
                    )
                    val adapter = moshi.adapter<List<Map<String, Any>>>(listType)
                    val requests = adapter.fromJson(entity.payloadJson) ?: throw IllegalArgumentException("Malformed payload")

                    directEngine.execute(
                        ExecutionRequest.DirectFormatRequest(
                            spreadsheetId = entity.spreadsheetId,
                            rawRequests = requests
                        )
                    )
                }

                ActionType.MACRO_EXECUTION -> {
                    val scriptId = entity.scriptId ?: throw IllegalStateException("ScriptId missing for macro execution")
                    val type = Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
                    val adapter = moshi.adapter<Map<String, Any>>(type)
                    val payload = adapter.fromJson(entity.payloadJson) ?: throw IllegalArgumentException("Malformed payload")

                    val functionName = payload["functionName"] as String
                    @Suppress("UNCHECKED_CAST")
                    val params = (payload["parameters"] as? List<Any>) ?: emptyList()

                    macroEngine.execute(
                        ExecutionRequest.MacroExecution(
                            scriptId = scriptId,
                            functionName = functionName,
                            parameters = params
                        )
                    )
                }
            }
        } catch (e: Exception) {
            AppResult.Error(e)
        }
    }

    companion object {
        const val UNIQUE_WORK_NAME = "offline_sheets_mutation_sync"

        fun scheduleSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val syncRequest = OneTimeWorkRequestBuilder<OfflineSyncWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    WorkRequest.MIN_BACKOFF_MILLIS,
                    TimeUnit.MILLISECONDS
                )
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                UNIQUE_WORK_NAME,
                ExistingWorkPolicy.KEEP,
                syncRequest
            )
        }
    }
}