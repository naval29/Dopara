package com.naval.dopara.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.dopara.data.local.converter.DatabaseConverters
import com.dopara.data.local.database.dao.BlockedAppDao
import com.dopara.data.local.database.dao.FaceDataDao
import com.dopara.data.local.database.dao.FaceScanLogDao
import com.dopara.data.local.database.dao.TimerConfigDao
import com.dopara.data.local.database.dao.UsageSessionDao
import com.dopara.data.local.database.entities.BlockedAppEntity
import com.dopara.data.local.database.entities.FaceDataEntity
import com.dopara.data.local.database.entities.FaceScanLogEntity
import com.dopara.data.local.database.entities.TimerConfigEntity
import com.dopara.data.local.database.entities.UsageSessionEntity

@Database(
    entities = [
        FaceDataEntity::class,
        BlockedAppEntity::class,
        TimerConfigEntity::class,
        UsageSessionEntity::class,
        FaceScanLogEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(DatabaseConverters::class)
abstract class DoparaDatabase : RoomDatabase() {

    abstract fun faceDataDao(): FaceDataDao
    abstract fun blockedAppDao(): BlockedAppDao
    abstract fun timerConfigDao(): TimerConfigDao
    abstract fun usageSessionDao(): UsageSessionDao
    abstract fun faceScanLogDao(): FaceScanLogDao
}