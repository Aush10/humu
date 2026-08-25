package com.companion.sheets.domain.repository

import com.companion.sheets.data.local.entity.OfflineActionEntity
import kotlinx.coroutines.flow.Flow

interface OfflineQueueRepository {
    suspend fun enqueueValueUpdate(spreadsheetId: String, range: String, values: List<List<Any>>)
    suspend fun enqueueFormatRequests(spreadsheetId: String, requests: List<Map<String, Any>>)
    suspend fun enqueueMacroRun(spreadsheetId: String, scriptId: String, functionName: String, params: List<Any>)
    fun observePendingCount(): Flow<Int>
    fun observePendingActions(): Flow<List<OfflineActionEntity>>
    suspend fun cancelAction(actionId: String)
    fun triggerImmediateSync()
}