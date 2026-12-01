package com.example.dogbreedsgalleryromang.data.repository

import com.example.dogbreedsgalleryromang.data.local.BreedDao
import com.example.dogbreedsgalleryromang.data.mapper.toDomain
import com.example.dogbreedsgalleryromang.data.mapper.toEntity
import com.example.dogbreedsgalleryromang.data.remote.DogApiService
import com.example.dogbreedsgalleryromang.domain.model.Breed
import com.example.dogbreedsgalleryromang.domain.repository.BreedRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BreedRepositoryImpl(
    private val dao: BreedDao,
    private val api: DogApiService
) : BreedRepository {

    override fun getAllBreeds(): Flow<List<Breed>> {
        return dao.getAllBreeds().map { breeds ->
            breeds.map { it.toDomain() }
        }
    }

    override fun getFavoriteBreeds(): Flow<List<Breed>> {
        return dao.getFavoriteBreeds().map { breeds ->
            breeds.map { it.toDomain() }
        }
    }

    override fun getBreedById(id: Int): Flow<Breed?> {
        return dao.getBreedById(id).map { breed ->
            breed?.toDomain()
        }
    }

    override suspend fun refreshBreeds(): Result<Unit> {
        return try {
            val remoteBreeds = api.getBreeds()

            // Сохраняем текущее состояние избранного
            val localBreeds = dao.getAllBreedsOnce()
            val favorites = localBreeds.associate {
                it.id to it.isFavorite
            }

            // Преобразуем данные API в Entity
            val entities = remoteBreeds.map { dto ->
                dto.toEntity(
                    isFavorite = favorites[dto.id] ?: false
                )
            }

            // Сохраняем данные в Room
            dao.insertBreeds(entities)

            Result.success(Unit)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateFavorite(
        id: Int,
        isFavorite: Boolean
    ) {
        dao.updateFavorite(id, isFavorite)
    }

    override suspend fun getBreedImages(id: Int): Result<List<String>> {
        return try {
            val images = api.getBreedImages(
                breedId = id,
                limit = 20
            )

            Result.success(
                images.mapNotNull { it.url }
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}