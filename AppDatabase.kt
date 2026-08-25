package com.companion.sheets.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.companion.sheets.data.local.dao.OfflineActionDao
import com.companion.sheets.data.local.entity.ActionStatus
import com.companion.sheets.data.local.entity.ActionType
import com.companion.sheets.data.local.entity.OfflineActionEntity

class AppTypeConverters {
    @TypeConverter
    fun fromActionStatus(status: ActionStatus): String = status.name

    @TypeConverter
    fun toActionStatus(value: String): ActionStatus = ActionStatus.valueOf(value)

    @TypeConverter
    fun fromActionType(type: ActionType): String = type.name

    @TypeConverter
    fun toActionType(value: String): ActionType = ActionType.valueOf(value)
}

@Database(
    entities = [OfflineActionEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(AppTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun offlineActionDao(): OfflineActionDao
}