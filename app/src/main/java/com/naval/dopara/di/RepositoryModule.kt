package com.naval.dopara.di

import com.dopara.data.local.database.dao.BlockedAppDao
import com.dopara.data.local.database.dao.FaceDataDao
import com.dopara.data.local.database.dao.FaceScanLogDao
import com.dopara.data.local.database.dao.TimerConfigDao
import com.dopara.data.local.database.dao.UsageSessionDao
import com.dopara.data.local.preferences.PreferencesManager
import com.dopara.data.repository.AppBlockingRepository
import com.dopara.data.repository.FaceRecognitionRepository
import com.dopara.data.repository.SettingsRepository
import com.dopara.data.repository.TimerRepository
import com.dopara.data.repository.UsageStatsRepository
import com.dopara.ml.FaceComparator
import com.dopara.ml.FaceDetectionManager
import com.dopara.ml.FaceEmbeddingGenerator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideFaceRecognitionRepository(
        faceDataDao: FaceDataDao,
        faceDetectionManager: FaceDetectionManager,
        faceEmbeddingGenerator: FaceEmbeddingGenerator,
        faceComparator: FaceComparator
    ): FaceRecognitionRepository {
        return FaceRecognitionRepository(
            faceDataDao,
            faceDetectionManager,
            faceEmbeddingGenerator,
            faceComparator
        )
    }

    @Provides
    @Singleton
    fun provideAppBlockingRepository(
        blockedAppDao: BlockedAppDao,
        timerRepository: TimerRepository
    ): AppBlockingRepository {
        return AppBlockingRepository(blockedAppDao, timerRepository)
    }

    @Provides
    @Singleton
    fun provideTimerRepository(
        timerConfigDao: TimerConfigDao,
        usageSessionDao: UsageSessionDao,
        preferencesManager: PreferencesManager
    ): TimerRepository {
        return TimerRepository(timerConfigDao, usageSessionDao, preferencesManager)
    }

    @Provides
    @Singleton
    fun provideUsageStatsRepository(
        usageSessionDao: UsageSessionDao,
        faceScanLogDao: FaceScanLogDao
    ): UsageStatsRepository {
        return UsageStatsRepository(usageSessionDao, faceScanLogDao)
    }

    @Provides
    @Singleton
    fun provideSettingsRepository(
        timerConfigDao: TimerConfigDao,
        blockedAppDao: BlockedAppDao,
        preferencesManager: PreferencesManager
    ): SettingsRepository {
        return SettingsRepository(timerConfigDao, blockedAppDao, preferencesManager)
    }
}