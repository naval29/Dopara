package com.naval.dopara.data.local.converter

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Room TypeConverters for complex types stored in the database.
 */
class DatabaseConverters {

    private val gson = Gson()

    // ================================================================
    // FloatArray <-> String (JSON)
    // ================================================================
    @TypeConverter
    fun fromFloatArray(array: FloatArray?): String? {
        return array?.joinToString(",") { it.toString() }
    }

    @TypeConverter
    fun toFloatArray(value: String?): FloatArray? {
        return value?.split(",")?.map { it.toFloatOrNull() ?: 0f }?.toFloatArray()
    }

    // ================================================================
    // ByteArray <-> ByteArray (passthrough — Room handles BLOBs natively)
    // ================================================================
    @TypeConverter
    fun fromByteArray(array: ByteArray?): ByteArray? {
        return array
    }

    @TypeConverter
    fun toByteArray(array: ByteArray?): ByteArray? {
        return array
    }

    // ================================================================
    // List<String> <-> String (JSON)
    // ================================================================
    @TypeConverter
    fun fromStringList(list: List<String>?): String? {
        return list?.let { gson.toJson(it) }
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        return value?.let {
            val type = object : TypeToken<List<String>>() {}.type
            gson.fromJson(it, type)
        }
    }
}