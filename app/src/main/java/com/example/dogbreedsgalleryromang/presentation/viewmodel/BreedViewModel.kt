package com.example.dogbreedsgalleryromang.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogbreedsgalleryromang.domain.model.Breed
import com.example.dogbreedsgalleryromang.domain.repository.BreedRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.update

class BreedViewModel(
    private val repository: BreedRepository
) : ViewModel() {

    private val allBreeds = MutableStateFlow<List<Breed>>(emptyList())

    private val searchQuery = MutableStateFlow("")

    private val isLoading = MutableStateFlow(true)

    private val isRefreshing = MutableStateFlow(false)

    private val error = MutableStateFlow<String?>(null)

    // Состояние главного экрана
    val uiState: StateFlow<BreedUiState> =
        combine(
            allBreeds,
            searchQuery,
            isLoading,
            isRefreshing,
            error
        ) { breeds, query, loading, refreshing, message ->

            val filteredBreeds = breeds.filter {
                it.name.contains(query, ignoreCase = true)
            }

            BreedUiState(
                breeds = filteredBreeds,
                isLoading = loading,
                isRefreshing = refreshing,
                error = message,
                searchQuery = query
            )

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = BreedUiState()
        )

    // Список избранного
    val favoriteBreeds: StateFlow<List<Breed>> =
        repository.getFavoriteBreeds().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        // Получаем данные из Room
        observeBreeds()

        // Загружаем данные из API
        viewModelScope.launch {
            refreshData(initial = true)
        }
    }

    private fun observeBreeds() {
        viewModelScope.launch {
            repository.getAllBreeds().collect { breeds ->
                allBreeds.value = breeds
            }
        }
    }

    // Поиск пород
    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    // Обновление списка
    fun refreshBreeds() {
        viewModelScope.launch {
            refreshData(initial = false)
        }
    }

    private suspend fun refreshData(initial: Boolean) {

        if (initial) {
            isLoading.value = true
        } else {
            isRefreshing.value = true
        }

        error.value = null

        try {
            val result = repository.refreshBreeds()

            result.onFailure { exception ->
                if (allBreeds.value.isEmpty()) {
                    error.value = exception.message
                        ?: "Не удалось загрузить данные"
                }
            }

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (allBreeds.value.isEmpty()) {
                error.value = e.message ?: "Произошла ошибка"
            }
        } finally {
            isLoading.value = false
            isRefreshing.value = false
        }
    }

    // Добавление и удаление из избранного
    fun toggleFavorite(breed: Breed) {
        viewModelScope.launch {
            repository.updateFavorite(
                id = breed.id,
                isFavorite = !breed.isFavorite
            )
        }
    }

    private val _imagesState = MutableStateFlow(BreedImagesUiState())

    val imagesState: StateFlow<BreedImagesUiState> =
        _imagesState.asStateFlow()

    fun loadBreedImages(breedId: Int) {
        viewModelScope.launch {
            _imagesState.value = BreedImagesUiState(
                isLoading = true
            )

            val result = repository.getBreedImages(breedId)

            result.onSuccess { images ->
                _imagesState.value = BreedImagesUiState(
                    images = images
                )
            }.onFailure { exception ->
                _imagesState.value = BreedImagesUiState(
                    error = exception.message ?: "Не удалось загрузить фотографии"
                )
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            refreshData(initial = false)
        }
    }
}