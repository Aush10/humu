package com.companion.sheets.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class ActionStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED,
    FAILED,
    CANCELLED
}

enum class ActionType {
    DIRECT_VALUE_UPDATE,
    DIRECT_FORMAT_BATCH,
    MACRO_EXECUTION
}

@Entity(
    tableName = "offline_actions",
    indices = [
        Index(value = ["status", "createdAt"]),
        Index(value = ["spreadsheetId"])
    ]
)
data class OfflineActionEntity(
    @PrimaryKey
    val actionId: String = java.util.UUID.randomUUID().toString(),
    val spreadsheetId: String,
    val scriptId: String? = null,
    val actionType: ActionType,
    /** Serialized JSON payload matching the action execution parameters */
    val payloadJson: String,
    val retryCount: Int = 0,
    val maxRetries: Int = 5,
    val status: ActionStatus = ActionStatus.PENDING,
    val lastErrorMessage: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)