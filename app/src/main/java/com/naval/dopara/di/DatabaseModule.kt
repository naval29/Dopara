package com.naval.dopara.di

import android.content.Context
import androidx.room.Room
import com.dopara.data.local.database.DoparaDatabase
import com.dopara.data.local.database.dao.BlockedAppDao
import com.dopara.data.local.database.dao.FaceDataDao
import com.dopara.data.local.database.dao.FaceScanLogDao
import com.dopara.data.local.database.dao.TimerConfigDao
import com.dopara.data.local.database.dao.UsageSessionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): DoparaDatabase {
        return Room.databaseBuilder(
            context,
            DoparaDatabase::class.java,
            "dopara_database"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideFaceDataDao(database: DoparaDatabase): FaceDataDao {
        return database.faceDataDao()
    }

    @Provides
    fun provideBlockedAppDao(database: DoparaDatabase): BlockedAppDao {
        return database.blockedAppDao()
    }

    @Provides
    fun provideTimerConfigDao(database: DoparaDatabase): TimerConfigDao {
        return database.timerConfigDao()
    }

    @Provides
    fun provideUsageSessionDao(database: DoparaDatabase): UsageSessionDao {
        return database.usageSessionDao()
    }

    @Provides
    fun provideFaceScanLogDao(database: DoparaDatabase): FaceScanLogDao {
        return database.faceScanLogDao()
    }
}