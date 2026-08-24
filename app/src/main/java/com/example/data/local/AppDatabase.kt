package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import android.content.Context
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaDao {
  @Query("SELECT * FROM media_items ORDER BY timestamp DESC")
  fun getAllMedia(): Flow<List<MediaEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertMedia(item: MediaEntity)

  @Update
  suspend fun updateMedia(item: MediaEntity)

  @Query("UPDATE media_items SET isFavorite = NOT isFavorite WHERE id = :id")
  suspend fun toggleFavorite(id: String)

  @Query("UPDATE media_items SET geminiCritique = :critique WHERE id = :id")
  suspend fun updateCritique(id: String, critique: String)

  @Query("DELETE FROM media_items WHERE id = :id")
  suspend fun deleteById(id: String)
}

@Dao
interface RecipeDao {
  @Query("SELECT * FROM recipes")
  fun getAllRecipes(): Flow<List<RecipeEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertRecipe(recipe: RecipeEntity)

  @Query("DELETE FROM recipes WHERE id = :id")
  suspend fun deleteById(id: String)
}

@Dao
interface AnalogRollDao {
  @Query("SELECT * FROM analog_rolls ORDER BY createdAt DESC")
  fun getAllRolls(): Flow<List<AnalogRollEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertRoll(roll: AnalogRollEntity)

  @Update
  suspend fun updateRoll(roll: AnalogRollEntity)

  @Query("DELETE FROM analog_rolls WHERE id = :id")
  suspend fun deleteById(id: String)
}

@Database(
  entities = [MediaEntity::class, RecipeEntity::class, AnalogRollEntity::class],
  version = 2,
  exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun mediaDao(): MediaDao
  abstract fun recipeDao(): RecipeDao
  abstract fun analogRollDao(): AnalogRollDao

  companion object {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          "spectra_camera_db"
        ).fallbackToDestructiveMigration().build()
        INSTANCE = instance
        instance
      }
    }
  }
}
