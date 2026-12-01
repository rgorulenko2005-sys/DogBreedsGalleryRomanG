package com.example.dogbreedsgalleryromang.data.mapper

import com.example.dogbreedsgalleryromang.data.local.BreedEntity
import com.example.dogbreedsgalleryromang.data.remote.BreedDto
import com.example.dogbreedsgalleryromang.domain.model.Breed
//чтобы не смешивать модели сервера, базы данных и интерфейса.
fun BreedDto.toEntity(
    isFavorite: Boolean = false
): BreedEntity {
    return BreedEntity(
        id = id,
        name = name,
        temperament = temperament ?: "Unknown",
        origin = origin,
        lifeSpan = lifeSpan ?: "Unknown",
        description = description,
        imageUrl = image?.url ?: "",
        isFavorite = isFavorite
    )
}

fun BreedEntity.toDomain(): Breed {
    return Breed(
        id = id,
        name = name,
        temperament = temperament,
        origin = origin,
        lifeSpan = lifeSpan,
        description = description,
        imageUrl = imageUrl,
        isFavorite = isFavorite
    )
}