package com.example.dogbreedsgalleryromang.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.dogbreedsgalleryromang.domain.model.Breed
import com.example.dogbreedsgalleryromang.presentation.viewmodel.BreedViewModel

@Composable
fun BreedListScreen(viewModel: BreedViewModel, onBreedClick: (Breed) -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = "Dog Breeds Gallery")

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = viewModel::onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search breeds") },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = viewModel::refreshBreeds,
            enabled = !state.isRefreshing,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (state.isRefreshing) "Refreshing..." else "Refresh")
        }

        Spacer(modifier = Modifier.height(8.dp))

        when {
            state.isLoading && state.breeds.isEmpty() -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            state.error != null && state.breeds.isEmpty() -> {
                Text(text = "Error: ${state.error}")
                Button(onClick = viewModel::refreshBreeds) {
                    Text("Try again")
                }
            }

            state.breeds.isEmpty() -> {
                Text("No breeds found")
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = state.breeds,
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

@Composable
private fun BreedCard(breed: Breed, onFavoriteClick: () -> Unit, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = breed.imageUrl,
                contentDescription = breed.name,
                modifier = Modifier.size(100.dp),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(text = breed.name)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = breed.temperament,
                    maxLines = 3
                )
            }

            IconButton(onClick = onFavoriteClick) {
                Text(if (breed.isFavorite) "♥" else "♡")
            }
        }
    }
}