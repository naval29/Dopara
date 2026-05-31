package com.naval.dopara.di

import com.dopara.data.repository.AppBlockingRepository
import com.dopara.data.repository.FaceRecognitionRepository
import com.dopara.data.repository.TimerRepository
import com.dopara.domain.usecase.apps.FilterSystemAppsUseCase
import com.dopara.domain.usecase.apps.GetInstalledAppsUseCase
import com.dopara.domain.usecase.apps.SaveSelectedAppsUseCase
import com.dopara.domain.usecase.blocking.BlockAppsUseCase
import com.dopara.domain.usecase.blocking.GetBlockedAppsUseCase
import com.dopara.domain.usecase.blocking.IsAppBlockedUseCase
import com.dopara.domain.usecase.blocking.UnblockAppsUseCase
import com.dopara.domain.usecase.face.DetectLivenessUseCase
import com.dopara.domain.usecase.face.RegisterFaceUseCase
import com.dopara.domain.usecase.face.UpdateFaceDataUseCase
import com.dopara.domain.usecase.face.VerifyFaceUseCase
import com.dopara.domain.usecase.timer.GetTimerStateUseCase
import com.dopara.domain.usecase.timer.PauseTimerUseCase
import com.dopara.domain.usecase.timer.ResetTimerUseCase
import com.dopara.domain.usecase.timer.ResumeTimerUseCase
import com.dopara.domain.usecase.timer.StartTimerUseCase
import com.dopara.ml.FaceDetectionManager
import com.dopara.ml.LivenessDetector
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    // ================================================================
    // Face Use Cases
    // ================================================================
    @Provides
    @Singleton
    fun provideRegisterFaceUseCase(
        repository: FaceRecognitionRepository,
        faceDetectionManager: FaceDetectionManager
    ): RegisterFaceUseCase {
        return RegisterFaceUseCase(repository, faceDetectionManager)
    }

    @Provides
    @Singleton
    fun provideVerifyFaceUseCase(
        repository: FaceRecognitionRepository
    ): VerifyFaceUseCase {
        return VerifyFaceUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideDetectLivenessUseCase(
        livenessDetector: LivenessDetector
    ): DetectLivenessUseCase {
        return DetectLivenessUseCase(livenessDetector)
    }

    @Provides
    @Singleton
    fun provideUpdateFaceDataUseCase(
        repository: FaceRecognitionRepository
    ): UpdateFaceDataUseCase {
        return UpdateFaceDataUseCase(repository)
    }

    // ================================================================
    // Timer Use Cases
    // ================================================================
    @Provides
    @Singleton
    fun provideStartTimerUseCase(
        repository: TimerRepository
    ): StartTimerUseCase {
        return StartTimerUseCase(repository)
    }

    @Provides
    @Singleton
    fun providePauseTimerUseCase(
        repository: TimerRepository
    ): PauseTimerUseCase {
        return PauseTimerUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideResumeTimerUseCase(
        repository: TimerRepository
    ): ResumeTimerUseCase {
        return ResumeTimerUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideResetTimerUseCase(
        timerRepository: TimerRepository,
        appBlockingRepository: AppBlockingRepository
    ): ResetTimerUseCase {
        return ResetTimerUseCase(timerRepository, appBlockingRepository)
    }

    @Provides
    @Singleton
    fun provideGetTimerStateUseCase(
        repository: TimerRepository
    ): GetTimerStateUseCase {
        return GetTimerStateUseCase(repository)
    }

    // ================================================================
    // Blocking Use Cases
    // ================================================================
    @Provides
    @Singleton
    fun provideBlockAppsUseCase(
        repository: AppBlockingRepository
    ): BlockAppsUseCase {
        return BlockAppsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideUnblockAppsUseCase(
        repository: AppBlockingRepository
    ): UnblockAppsUseCase {
        return UnblockAppsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideIsAppBlockedUseCase(
        repository: AppBlockingRepository
    ): IsAppBlockedUseCase {
        return IsAppBlockedUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetBlockedAppsUseCase(
        repository: AppBlockingRepository
    ): GetBlockedAppsUseCase {
        return GetBlockedAppsUseCase(repository)
    }

    // ================================================================
    // App Selection Use Cases
    // ================================================================
    @Provides
    @Singleton
    fun provideGetInstalledAppsUseCase(
        repository: AppBlockingRepository,
        filterSystemAppsUseCase: FilterSystemAppsUseCase
    ): GetInstalledAppsUseCase {
        return GetInstalledAppsUseCase(repository, filterSystemAppsUseCase)
    }

    @Provides
    @Singleton
    fun provideSaveSelectedAppsUseCase(
        repository: AppBlockingRepository
    ): SaveSelectedAppsUseCase {
        return SaveSelectedAppsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideFilterSystemAppsUseCase(): FilterSystemAppsUseCase {
        return FilterSystemAppsUseCase()
    }
}