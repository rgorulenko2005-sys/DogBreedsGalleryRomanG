package com.example.dogbreedsgalleryromang.presentation.viewmodel

import com.example.dogbreedsgalleryromang.domain.model.Breed

data class BreedUiState(
    val breeds: List<Breed> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val searchQuery: String = ""
)