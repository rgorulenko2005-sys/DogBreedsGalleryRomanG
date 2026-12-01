package com.example.dogbreedsgalleryromang.presentation.viewmodel

data class BreedImagesUiState(
    val images: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)