package com.companion.sheets.data.local.dao

import androidx.room.*
import com.companion.sheets.data.local.entity.ActionStatus
import com.companion.sheets.data.local.entity.OfflineActionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OfflineActionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueueAction(action: OfflineActionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueueActions(actions: List<OfflineActionEntity>)

    /** Retrieves queued items ordered strictly FIFO */
    @Query("SELECT * FROM offline_actions WHERE status = :status ORDER BY createdAt ASC")
    suspend fun getActionsByStatus(status: ActionStatus = ActionStatus.PENDING): List<OfflineActionEntity>

    @Query("SELECT * FROM offline_actions WHERE status IN ('PENDING', 'IN_PROGRESS') ORDER BY createdAt ASC")
    fun observePendingActions(): Flow<List<OfflineActionEntity>>

    @Query("SELECT COUNT(*) FROM offline_actions WHERE status = 'PENDING'")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT * FROM offline_actions WHERE actionId = :id")
    suspend fun getActionById(id: String): OfflineActionEntity?

    @Query("UPDATE offline_actions SET status = :status, updatedAt = :timestamp WHERE actionId = :id")
    suspend fun updateStatus(id: String, status: ActionStatus, timestamp: Long = System.currentTimeMillis())

    @Query("""
        UPDATE offline_actions 
        SET status = :status, 
            retryCount = retryCount + 1, 
            lastErrorMessage = :error, 
            updatedAt = :timestamp 
        WHERE actionId = :id
    """)
    suspend fun recordFailure(
        id: String,
        error: String,
        status: ActionStatus = ActionStatus.PENDING,
        timestamp: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM offline_actions WHERE status = 'COMPLETED'")
    suspend fun purgeCompleted()

    @Query("DELETE FROM offline_actions WHERE actionId = :id")
    suspend fun deleteById(id: String)
}