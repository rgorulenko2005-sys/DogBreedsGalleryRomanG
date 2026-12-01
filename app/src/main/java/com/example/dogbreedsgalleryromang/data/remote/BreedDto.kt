package com.example.dogbreedsgalleryromang.data.remote

import com.squareup.moshi.Json

data class BreedDto(
    val id: Int,
    val name: String,
    val temperament: String? = null,
    val origin: String? = null,

    @Json(name = "life_span")
    val lifeSpan: String? = null,

    val description: String? = null,
    val image: BreedImageDto? = null
)

data class BreedImageDto(
    val id: String? = null,
    val url: String? = null
)

data class DogImageDto(
    val id: String? = null,
    val url: String? = null,
    @Json(name = "breed_id")
    val breedId: Int? = null
)