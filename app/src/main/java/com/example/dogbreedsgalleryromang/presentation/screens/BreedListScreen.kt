package com.example.dogbreedsgalleryromang.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dogbreedsgalleryromang.domain.model.Breed
import com.example.dogbreedsgalleryromang.presentation.viewmodel.BreedViewModel
import com.example.dogbreedsgalleryromang.presentation.components.DogImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreedListScreen(
    viewModel: BreedViewModel,
    onBreedClick: (Breed) -> Unit,
    onFavoritesClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Dog Breeds Gallery",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(onClick = onFavoritesClick) {
                Text("Favorites ♥")
            }
        }

        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = viewModel::onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            label = { Text("Search breeds") },
            singleLine = true
        )

        when {
            uiState.isLoading && uiState.breeds.isEmpty() -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = "Loading breeds...",
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }

            uiState.error != null && uiState.breeds.isEmpty() -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = uiState.error ?: "Something went wrong")

                    Button(
                        onClick = { viewModel.refresh() },
                        modifier = Modifier.padding(top = 12.dp)
                    ) {
                        Text("Retry")
                    }
                }
            }

            uiState.breeds.isEmpty() -> {
                Text(
                    text = "No breeds found.",
                    modifier = Modifier.padding(16.dp)
                )
            }

            else -> {
                PullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = { viewModel.refresh() },
                    modifier = Modifier.fillMaxSize()
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = uiState.breeds,
                            key = { it.id }
                        ) { breed ->
                            BreedCard(
                                breed = breed,
                                onFavoriteClick = {
                                    viewModel.toggleFavorite(breed)
                                },
                                onClick = {
                                    onBreedClick(breed)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BreedCard(
    breed: Breed,
    onFavoriteClick: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DogImage(
                imageUrl = breed.imageUrl,
                contentDescription = breed.name,
                modifier = Modifier.size(100.dp),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(
                    text = breed.name,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = breed.temperament,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 3
                )

                Text(
                    text = "Origin: ${breed.origin ?: "Unknown"}",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            IconButton(onClick = onFavoriteClick) {
                Text(
                    text = if (breed.isFavorite) "♥" else "♡",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }
    }
}