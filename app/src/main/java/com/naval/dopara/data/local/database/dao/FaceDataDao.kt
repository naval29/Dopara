package com.naval.dopara.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dopara.data.local.database.entities.FaceDataEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FaceDataDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFaceData(faceData: FaceDataEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllFaceData(faceDataList: List<FaceDataEntity>)

    @Query("SELECT * FROM face_data")
    fun getAllFaceData(): Flow<List<FaceDataEntity>>

    @Query("SELECT * FROM face_data")
    suspend fun getAllFaceDataOnce(): List<FaceDataEntity>

    @Query("SELECT * FROM face_data WHERE capture_angle = :angle LIMIT 1")
    suspend fun getFaceDataByAngle(angle: String): FaceDataEntity?

    @Query("DELETE FROM face_data")
    suspend fun deleteAllFaceData()

    @Query("SELECT COUNT(*) FROM face_data")
    suspend fun getFaceDataCount(): Int
}