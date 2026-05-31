package com.naval.dopara.di

import android.content.Context
import com.dopara.ml.FaceComparator
import com.dopara.ml.FaceDetectionManager
import com.dopara.ml.FaceEmbeddingGenerator
import com.dopara.ml.LivenessDetector
import com.dopara.util.camera.CameraHelper
import com.dopara.util.notification.NotificationHelper
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ServiceModule {

    @Provides
    @Singleton
    fun provideCameraHelper(@ApplicationContext context: Context): CameraHelper {
        return CameraHelper(context)
    }

    @Provides
    @Singleton
    fun provideNotificationHelper(@ApplicationContext context: Context): NotificationHelper {
        return NotificationHelper(context)
    }

    @Provides
    @Singleton
    fun provideFaceDetectionManager(@ApplicationContext context: Context): FaceDetectionManager {
        return FaceDetectionManager(context)
    }

    @Provides
    @Singleton
    fun provideFaceEmbeddingGenerator(
        faceDetectionManager: FaceDetectionManager
    ): FaceEmbeddingGenerator {
        return FaceEmbeddingGenerator(faceDetectionManager)
    }

    @Provides
    @Singleton
    fun provideFaceComparator(): FaceComparator {
        return FaceComparator()
    }

    @Provides
    @Singleton
    fun provideLivenessDetector(
        faceDetectionManager: FaceDetectionManager
    ): LivenessDetector {
        return LivenessDetector(faceDetectionManager)
    }
}