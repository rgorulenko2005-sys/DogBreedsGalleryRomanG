package com.example.dogbreedsgalleryromang.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface DogApiService {

    // Получение всех пород собак
    @GET("breeds")
    suspend fun getBreeds(): List<BreedDto>

    // Получение фотографий конкретной породы
    @GET("images/search")
    suspend fun getBreedImages(
        @Query("breed_ids") breedId: Int,
        @Query("limit") limit: Int = 20
    ): List<DogImageDto>
}