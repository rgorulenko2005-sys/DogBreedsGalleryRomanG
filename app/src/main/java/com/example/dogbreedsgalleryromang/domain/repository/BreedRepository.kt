package com.example.dogbreedsgalleryromang.domain.repository

import com.example.dogbreedsgalleryromang.domain.model.Breed
import kotlinx.coroutines.flow.Flow

interface BreedRepository {

    fun getAllBreeds(): Flow<List<Breed>>

    fun getFavoriteBreeds(): Flow<List<Breed>>

    fun getBreedById(id: Int): Flow<Breed?>

    suspend fun refreshBreeds(): Result<Unit>

    suspend fun updateFavorite(
        id: Int,
        isFavorite: Boolean
    )

    suspend fun getBreedImages(id: Int): Result<List<String>>
}