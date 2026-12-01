package com.example.dogbreedsgalleryromang.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BreedDao {

    // Получение всех пород
    @Query("SELECT * FROM breeds ORDER BY name ASC")
    fun getAllBreeds(): Flow<List<BreedEntity>>

    // Получение избранных пород
    @Query("SELECT * FROM breeds WHERE isFavorite = 1 ORDER BY name ASC")
    fun getFavoriteBreeds(): Flow<List<BreedEntity>>

    // Получение одной породы по ID
    @Query("SELECT * FROM breeds WHERE id = :breedId")
    fun getBreedById(breedId: Int): Flow<BreedEntity?>

    // Добавление или обновление списка пород
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBreeds(breeds: List<BreedEntity>)

    // Добавление или обновление одной породы
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBreed(breed: BreedEntity)

    // Изменение состояния избранного
    @Query("UPDATE breeds SET isFavorite = :favorite WHERE id = :breedId")
    suspend fun updateFavorite(breedId: Int, favorite: Boolean)

    // Удаление всех пород
    @Query("DELETE FROM breeds")
    suspend fun deleteAllBreeds()

    // Cохранение избранного после обновления данных из интернета
    @Query("SELECT * FROM breeds")
    suspend fun getAllBreedsOnce(): List<BreedEntity>
}