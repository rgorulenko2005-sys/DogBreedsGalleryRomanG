package com.example.dogbreedsgalleryromang

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.dogbreedsgalleryromang.presentation.screens.BreedListScreen
import com.example.dogbreedsgalleryromang.presentation.viewmodel.BreedViewModel
import com.example.dogbreedsgalleryromang.ui.theme.DogBreedsGalleryRomanGTheme

class MainActivity : ComponentActivity() {

    private val viewModel: BreedViewModel by viewModels {
        AppDependencies.provideBreedViewModelFactory(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            DogBreedsGalleryRomanGTheme {
                BreedListScreen(viewModel = viewModel)
            }
        }
    }
}