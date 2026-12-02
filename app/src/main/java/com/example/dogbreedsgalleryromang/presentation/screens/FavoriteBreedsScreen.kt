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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.dogbreedsgalleryromang.presentation.viewmodel.BreedViewModel

@Composable
fun FavoriteBreedsScreen(viewModel: BreedViewModel,
    onBreedClick: (com.example.dogbreedsgalleryromang.domain.model.Breed) -> Unit,
    onBackClick: () -> Unit
) {
    val favorites by viewModel.favoriteBreeds.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = onBackClick) {
                Text("Back")
            }

            Spacer(modifier = Modifier.weight(1f))

            Text("Favorites ♥")
        }

        if (favorites.isEmpty()) {
            Text("You have no favorite breeds yet.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = favorites,
                    key = { it.id }
                ) { breed ->
                    Card(
                        onClick = { onBreedClick(breed) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = breed.imageUrl,
                                contentDescription = breed.name,
                                modifier = Modifier.size(90.dp),
                                contentScale = ContentScale.Crop
                            )

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 12.dp)
                            ) {
                                Text(breed.name)
                                Text(breed.temperament)
                            }

                            Button(
                                onClick = {
                                    viewModel.toggleFavorite(breed)
                                }
                            ) {
                                Text("♥")
                            }
                        }
                    }
                }
            }
        }
    }
}