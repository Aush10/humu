package com.companion.sheets.di

import android.content.Context
import androidx.room.Room
import com.companion.sheets.data.local.AppDatabase
import com.companion.sheets.data.local.dao.OfflineActionDao
import com.companion.sheets.data.repository.OfflineQueueRepositoryImpl
import com.companion.sheets.domain.repository.OfflineQueueRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DatabaseBindingModule {
    @Binds
    @Singleton
    abstract fun bindOfflineQueueRepository(impl: OfflineQueueRepositoryImpl): OfflineQueueRepository
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "sheets_companion.db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideOfflineActionDao(db: AppDatabase): OfflineActionDao = db.offlineActionDao()
}