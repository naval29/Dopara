package com.naval.dopara.data.repository

import android.graphics.Bitmap
import com.dopara.data.local.database.dao.FaceDataDao
import com.dopara.data.local.database.entities.FaceDataEntity
import com.dopara.data.model.FaceData
import com.dopara.data.model.FaceScanResult
import com.dopara.ml.FaceComparator
import com.dopara.ml.FaceDetectionManager
import com.dopara.ml.FaceEmbeddingGenerator
import com.dopara.util.common.AppLogger
import com.dopara.util.common.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Repository for face recognition operations.
 * Centralizes face registration, verification, and data management.
 */
class FaceRecognitionRepository @Inject constructor(
    private val faceDataDao: FaceDataDao,
    private val faceDetectionManager: FaceDetectionManager,
    private val faceEmbeddingGenerator: FaceEmbeddingGenerator,
    private val faceComparator: FaceComparator
) {

    /**
     * Registers a user's face by generating and storing embeddings from captured images.
     *
     * @param imageBitmaps List of 5 bitmaps representing different face angles.
     * @return Result.success if registration completes, Result.failure otherwise.
     */
    suspend fun registerFace(imageBitmaps: List<Bitmap>): Result<Unit> {
        return try {
            if (imageBitmaps.size < Constants.FACE_CAPTURE_ANGLE_COUNT) {
                return Result.failure(IllegalArgumentException(
                    "Need ${Constants.FACE_CAPTURE_ANGLE_COUNT} images, got ${imageBitmaps.size}"
                ))
            }

            val faceDataList = mutableListOf<FaceDataEntity>()

            for ((index, bitmap) in imageBitmaps.withIndex()) {
                val angle = Constants.CAPTURE_ANGLES[index]
                val embedding = faceEmbeddingGenerator.generateEmbedding(bitmap)

                faceDataList.add(
                    FaceDataEntity(
                        embeddingVector = embedding,
                        captureAngle = angle,
                        confidenceScore = 0.95f
                    )
                )
            }

            // Replace all existing face data
            faceDataDao.deleteAllFaceData()
            faceDataDao.insertAllFaceData(faceDataList)

            AppLogger.d("Face registered successfully with ${faceDataList.size} angles")
            Result.success(Unit)
        } catch (e: Exception) {
            AppLogger.e("Face registration failed", e)
            Result.failure(e)
        }
    }

    /**
     * Verifies a face against stored embeddings.
     *
     * @param bitmap Captured face image.
     * @return FaceScanResult indicating verification status.
     */
    suspend fun verifyFace(bitmap: Bitmap): FaceScanResult {
        return try {
            // First, detect if there's a face in the image
            val face = faceDetectionManager.detectFace(bitmap)
            if (face == null) {
                return FaceScanResult.FaceNotDetected
            }

            // Check if any face data is stored
            val storedCount = faceDataDao.getFaceDataCount()
            if (storedCount == 0) {
                return FaceScanResult.NoDataStored
            }

            // Generate embedding from current image
            val currentEmbedding = faceEmbeddingGenerator.generateEmbedding(bitmap)
            val storedFaceData = faceDataDao.getAllFaceDataOnce()

            if (storedFaceData.isEmpty()) {
                return FaceScanResult.NoDataStored
            }

            // Compare against all stored angles
            val similarities = storedFaceData.map { faceData ->
                faceComparator.calculateSimilarity(
                    currentEmbedding,
                    faceData.embeddingVector
                )
            }

            val maxSimilarity = similarities.maxOrNull() ?: 0f

            AppLogger.d("Face verification: max similarity = $maxSimilarity")

            return if (maxSimilarity >= Constants.SIMILARITY_THRESHOLD) {
                FaceScanResult.Verified(confidenceScore = maxSimilarity)
            } else {
                FaceScanResult.NotVerified(confidenceScore = maxSimilarity)
            }
        } catch (e: Exception) {
            AppLogger.e("Face verification error", e)
            FaceScanResult.FaceNotDetected
        }
    }

    /**
     * Returns all stored face data as a Flow.
     */
    fun getAllFaceData(): Flow<List<FaceDataEntity>> {
        return faceDataDao.getAllFaceData()
    }

    /**
     * Deletes all stored face data.
     */
    suspend fun deleteFaceData() {
        faceDataDao.deleteAllFaceData()
    }

    /**
     * Returns the count of registered face angles.
     */
    suspend fun getFaceCount(): Int {
        return faceDataDao.getFaceDataCount()
    }

    /**
     * Returns true if face data has been registered.
     */
    suspend fun hasFaceData(): Boolean {
        return faceDataDao.getFaceDataCount() > 0
    }
}