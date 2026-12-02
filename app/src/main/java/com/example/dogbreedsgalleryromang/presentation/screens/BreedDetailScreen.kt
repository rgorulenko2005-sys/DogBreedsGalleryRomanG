package com.example.dogbreedsgalleryromang.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dogbreedsgalleryromang.domain.model.Breed
import com.example.dogbreedsgalleryromang.presentation.components.DogImage
import com.example.dogbreedsgalleryromang.presentation.viewmodel.BreedViewModel

@Composable
fun BreedDetailScreen(breed: Breed, viewModel: BreedViewModel, onBackClick: () -> Unit) {
    val imagesState by viewModel.imagesState.collectAsStateWithLifecycle()

    val favoriteBreeds by viewModel.favoriteBreeds.collectAsStateWithLifecycle()

    val currentBreed = favoriteBreeds.find {
        it.id == breed.id
    } ?: breed

    LaunchedEffect(breed.id) {
        viewModel.loadBreedImages(breed.id)
    }

    val images = imagesState.images.ifEmpty {
        listOf(breed.imageUrl)
    }

    val pagerState = rememberPagerState(
        pageCount = { images.size }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Button(onClick = onBackClick) {
            Text("Back")
        }

        Spacer(modifier = Modifier.height(12.dp))

        when {
            imagesState.isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            imagesState.error != null && imagesState.images.isEmpty() -> {
                Text("Could not load gallery: ${imagesState.error}")
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
        ) { page ->
            DogImage(
                imageUrl = images[page],
                contentDescription = breed.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Photo ${pagerState.currentPage + 1} of ${images.size}",
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = breed.name,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Origin: ${breed.origin ?: "Unknown"}")

        Spacer(modifier = Modifier.height(8.dp))

        Text("Temperament: ${breed.temperament}")

        Spacer(modifier = Modifier.height(8.dp))

        Text("Life span: ${breed.lifeSpan}")

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Description",
            style = MaterialTheme.typography.titleMedium
        )

        Text(breed.description ?: "No description available")

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { viewModel.toggleFavorite(currentBreed) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (currentBreed.isFavorite) {
                    "Remove from favorites ♥"
                } else {
                    "Add to favorites ♡"
                }
            )
        }
    }
}