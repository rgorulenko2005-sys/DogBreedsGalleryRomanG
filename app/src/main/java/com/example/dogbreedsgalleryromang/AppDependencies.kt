package com.example.dogbreedsgalleryromang

import android.content.Context
import androidx.room.Room
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.dogbreedsgalleryromang.data.local.BreedDatabase
import com.example.dogbreedsgalleryromang.data.remote.RetrofitClient
import com.example.dogbreedsgalleryromang.data.repository.BreedRepositoryImpl
import com.example.dogbreedsgalleryromang.domain.repository.BreedRepository
import com.example.dogbreedsgalleryromang.presentation.viewmodel.BreedViewModel

object AppDependencies {

    @Volatile
    private var database: BreedDatabase? = null

    private fun provideDatabase(context: Context): BreedDatabase {
        return database ?: synchronized(this) {
            database ?: Room.databaseBuilder(
                context.applicationContext,
                BreedDatabase::class.java,
                "dog_breeds_database"
            ).build().also {
                database = it
            }
        }
    }

    fun provideRepository(context: Context): BreedRepository {
        return BreedRepositoryImpl(
            dao = provideDatabase(context).breedDao(),
            api = RetrofitClient.api
        )
    }

    fun provideBreedViewModelFactory(
        context: Context
    ): ViewModelProvider.Factory {
        val repository = provideRepository(context)

        return object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T {
                if (modelClass.isAssignableFrom(BreedViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return BreedViewModel(repository) as T
                }
                throw IllegalArgumentException(
                    "Unknown ViewModel class: ${modelClass.name}"
                )
            }
        }
    }
}