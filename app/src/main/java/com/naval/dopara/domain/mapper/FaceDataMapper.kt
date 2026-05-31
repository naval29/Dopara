package com.naval.dopara.domain.mapper

import com.dopara.data.local.database.entities.FaceDataEntity
import com.dopara.data.model.FaceData

object FaceDataMapper {

    fun toDomain(entity: FaceDataEntity): FaceData {
        return FaceData(
            id = entity.id,
            embeddingVector = entity.embeddingVector,
            captureAngle = entity.captureAngle,
            confidenceScore = entity.confidenceScore,
            createdAt = entity.createdAt
        )
    }

    fun toEntity(domain: FaceData): FaceDataEntity {
        return FaceDataEntity(
            id = domain.id,
            embeddingVector = domain.embeddingVector,
            captureAngle = domain.captureAngle,
            confidenceScore = domain.confidenceScore,
            createdAt = domain.createdAt
        )
    }
}