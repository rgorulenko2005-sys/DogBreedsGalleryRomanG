package com.example.dogbreedsgalleryromang.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.example.dogbreedsgalleryromang.domain.model.Breed
import com.example.dogbreedsgalleryromang.presentation.screens.BreedDetailScreen
import com.example.dogbreedsgalleryromang.presentation.screens.BreedListScreen
import com.example.dogbreedsgalleryromang.presentation.screens.FavoriteBreedsScreen
import com.example.dogbreedsgalleryromang.presentation.viewmodel.BreedViewModel

private data object BreedListRoute
private data object FavoritesRoute

private data class BreedDetailRoute(
    val breed: Breed
)

@Composable
fun DogBreedsNavigation(viewModel: BreedViewModel) {

    val backStack = remember {
        mutableStateListOf<Any>(BreedListRoute)
    }

    NavDisplay(
        backStack = backStack,
        onBack = {
            if (backStack.size > 1) {
                backStack.removeAt(backStack.lastIndex)
            }
        },
        entryProvider = { key ->
            when (key) {
                is BreedListRoute -> NavEntry(key) {
                    BreedListScreen(
                        viewModel = viewModel,
                        onBreedClick = { breed ->
                            backStack.add(BreedDetailRoute(breed))
                        },
                        onFavoritesClick = {
                            backStack.add(FavoritesRoute)
                        }
                    )
                }

                is FavoritesRoute -> NavEntry(key) {
                    FavoriteBreedsScreen(
                        viewModel = viewModel,
                        onBreedClick = { breed ->
                            backStack.add(BreedDetailRoute(breed))
                        },
                        onBackClick = {
                            backStack.removeAt(backStack.lastIndex)
                        }
                    )
                }

                is BreedDetailRoute -> NavEntry(key) {
                    BreedDetailScreen(
                        breed = key.breed,
                        viewModel = viewModel,
                        onBackClick = {
                            backStack.removeAt(backStack.lastIndex)
                        }
                    )
                }

                else -> NavEntry(key) {
                    androidx.compose.material3.Text("Unknown screen")
                }
            }
        }
    )
}