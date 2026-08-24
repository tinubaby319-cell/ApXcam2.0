package com.example.service

import android.content.Context
import android.net.Uri
import androidx.core.net.toUri
import com.example.data.local.AnalogRollEntity
import com.example.data.local.AppDatabase
import com.example.data.local.MediaEntity
import com.example.data.local.RecipeEntity
import com.example.model.AnalogFilmRoll
import com.example.model.CameraLens
import com.example.model.CameraRecipe
import com.example.model.DateStampStyle
import com.example.model.DefaultRecipes
import com.example.model.EditInstruction
import com.example.model.FilmFrameBorder
import com.example.model.MediaItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class MediaRepository(private val context: Context) {

  private val database = AppDatabase.getDatabase(context)
  private val mediaDao = database.mediaDao()
  private val recipeDao = database.recipeDao()
  private val analogRollDao = database.analogRollDao()
  private val coroutineScope = CoroutineScope(Dispatchers.IO)

  private val _mediaItems = MutableStateFlow<List<MediaItem>>(emptyList())
  val mediaItems: StateFlow<List<MediaItem>> = _mediaItems.asStateFlow()

  private val _recipes = MutableStateFlow<List<CameraRecipe>>(DefaultRecipes.PRESETS)
  val recipes: StateFlow<List<CameraRecipe>> = _recipes.asStateFlow()

  private val _analogRolls = MutableStateFlow<List<AnalogFilmRoll>>(emptyList())
  val analogRolls: StateFlow<List<AnalogFilmRoll>> = _analogRolls.asStateFlow()

  init {
    coroutineScope.launch {
      mediaDao.getAllMedia().collect { entities ->
        if (entities.isEmpty()) {
          seedInitialMedia()
        } else {
          _mediaItems.value = entities.map { it.toDomainModel() }
        }
      }
    }

    coroutineScope.launch {
      recipeDao.getAllRecipes().collect { recipeEntities ->
        if (recipeEntities.isEmpty()) {
          seedInitialRecipes()
        } else {
          _recipes.value = recipeEntities.map { it.toDomainModel() }
        }
      }
    }

    coroutineScope.launch {
      analogRollDao.getAllRolls().collect { rollEntities ->
        if (rollEntities.isEmpty()) {
          seedInitialRoll()
        } else {
          _analogRolls.value = rollEntities.map { it.toDomainModel() }
        }
      }
    }
  }

  private suspend fun seedInitialMedia() {
    val samples = listOf(
      MediaItem(
        id = "sample_1",
        fileName = "IMG_20260824_102401.JPG",
        timestamp = System.currentTimeMillis() - 1000 * 60 * 12,
        isVideo = false,
        width = 4032,
        height = 3024,
        isFavorite = true,
        filterId = "c_chrome",
        filterIntensity = 0.85f,
        recipeName = "Cinematic Portrait",
        aiScene = "Portrait",
        compositionScore = 95,
        isBestShot = true,
        iso = 100,
        shutterSpeed = "1/500s",
        ev = -0.3f,
        focalLength = "50mm eq.",
        albumName = "Favorites",
        dateStampStyle = DateStampStyle.ORANGE_90S,
        frameBorder = FilmFrameBorder.POLAROID_WHITE
      ),
      MediaItem(
        id = "sample_2",
        fileName = "IMG_20260824_091522.JPG",
        timestamp = System.currentTimeMillis() - 1000 * 60 * 85,
        isVideo = false,
        width = 4032,
        height = 3024,
        isFavorite = false,
        filterId = "gold_200",
        filterIntensity = 0.80f,
        recipeName = "Golden Riviera",
        aiScene = "Golden Sunset",
        compositionScore = 92,
        isBestShot = true,
        iso = 64,
        shutterSpeed = "1/1000s",
        ev = 0.0f,
        focalLength = "24mm eq.",
        albumName = "Camera",
        dateStampStyle = DateStampStyle.ORANGE_90S,
        frameBorder = FilmFrameBorder.FILM_35MM_SPROCKET
      ),
      MediaItem(
        id = "sample_3",
        fileName = "VID_20260824_084010.MP4",
        timestamp = System.currentTimeMillis() - 1000 * 60 * 140,
        isVideo = true,
        durationSeconds = 18,
        width = 3840,
        height = 2160,
        isFavorite = true,
        filterId = "vista_800",
        filterIntensity = 0.75f,
        recipeName = "Tokyo Neon",
        aiScene = "Night City",
        compositionScore = 88,
        isBestShot = false,
        iso = 400,
        shutterSpeed = "1/120s",
        ev = -0.7f,
        focalLength = "24mm eq.",
        albumName = "Videos"
      ),
      MediaItem(
        id = "sample_4",
        fileName = "IMG_20260824_072044.JPG",
        timestamp = System.currentTimeMillis() - 1000 * 60 * 220,
        isVideo = false,
        width = 4032,
        height = 3024,
        isFavorite = false,
        filterId = "doka_x400",
        filterIntensity = 1.0f,
        recipeName = "Silver Grain Noir",
        aiScene = "Street Life",
        compositionScore = 90,
        isBestShot = true,
        iso = 200,
        shutterSpeed = "1/250s",
        ev = -0.3f,
        focalLength = "35mm eq.",
        albumName = "Camera"
      )
    )

    for (item in samples) {
      mediaDao.insertMedia(item.toEntity())
    }
  }

  private suspend fun seedInitialRecipes() {
    for (recipe in DefaultRecipes.PRESETS) {
      recipeDao.insertRecipe(recipe.toEntity())
    }
  }

  private suspend fun seedInitialRoll() {
    val initialRoll = AnalogFilmRoll(
      id = "roll_kodak_1",
      name = "Kodak UltraMax 400",
      totalFrames = 24,
      remainingFrames = 21,
      isWound = true,
      isDeveloped = false,
      filterId = "gold_200",
      iso = 400
    )
    analogRollDao.insertRoll(initialRoll.toEntity())
  }

  fun addCapturedMedia(
    isVideo: Boolean,
    uri: Uri?,
    fileName: String,
    filterId: String,
    filterIntensity: Float,
    recipeName: String?,
    aiScene: String,
    score: Int,
    durationSeconds: Int = 0,
    iso: Int = 100,
    shutterSpeed: String = "1/500s",
    ev: Float = 0.0f,
    dateStamp: DateStampStyle = DateStampStyle.OFF,
    border: FilmFrameBorder = FilmFrameBorder.NONE,
    burstCount: Int = 1,
    isAnalogRoll: Boolean = false,
    rollName: String? = null
  ): MediaItem {
    val id = UUID.randomUUID().toString()
    val newItem = MediaItem(
      id = id,
      uri = uri,
      filePath = uri?.path,
      fileName = fileName,
      timestamp = System.currentTimeMillis(),
      isVideo = isVideo,
      durationSeconds = durationSeconds,
      filterId = filterId,
      filterIntensity = filterIntensity,
      recipeName = recipeName,
      aiScene = aiScene,
      compositionScore = score,
      isBestShot = score >= 85,
      iso = iso,
      shutterSpeed = shutterSpeed,
      ev = ev,
      focalLength = "26mm eq.",
      dateStampStyle = dateStamp,
      frameBorder = border,
      burstGroupCount = burstCount,
      isAnalogRollShot = isAnalogRoll,
      rollName = rollName
    )

    coroutineScope.launch {
      mediaDao.insertMedia(newItem.toEntity())
    }

    _mediaItems.value = listOf(newItem) + _mediaItems.value
    return newItem
  }

  fun updateCritique(itemId: String, critique: String) {
    coroutineScope.launch {
      mediaDao.updateCritique(itemId, critique)
    }
    _mediaItems.value = _mediaItems.value.map {
      if (it.id == itemId) it.copy(geminiCritique = critique) else it
    }
  }

  fun updateRoll(roll: AnalogFilmRoll) {
    coroutineScope.launch {
      analogRollDao.updateRoll(roll.toEntity())
    }
    _analogRolls.value = _analogRolls.value.map {
      if (it.id == roll.id) roll else it
    }
  }

  fun toggleFavorite(itemId: String) {
    coroutineScope.launch {
      mediaDao.toggleFavorite(itemId)
    }
    _mediaItems.value = _mediaItems.value.map {
      if (it.id == itemId) it.copy(isFavorite = !it.isFavorite) else it
    }
  }

  fun deleteMedia(itemId: String) {
    coroutineScope.launch {
      mediaDao.deleteById(itemId)
    }
    _mediaItems.value = _mediaItems.value.filter { it.id != itemId }
  }

  fun updateEditInstructions(itemId: String, instructions: EditInstruction) {
    _mediaItems.value = _mediaItems.value.map {
      if (it.id == itemId) it.copy(editInstructions = instructions) else it
    }
  }

  fun saveRecipe(recipe: CameraRecipe) {
    coroutineScope.launch {
      recipeDao.insertRecipe(recipe.toEntity())
    }
    val list = _recipes.value.toMutableList()
    val idx = list.indexOfFirst { it.id == recipe.id }
    if (idx >= 0) {
      list[idx] = recipe
    } else {
      list.add(0, recipe)
    }
    _recipes.value = list
  }

  fun deleteRecipe(recipeId: String) {
    coroutineScope.launch {
      recipeDao.deleteById(recipeId)
    }
    _recipes.value = _recipes.value.filter { it.id != recipeId }
  }

  private fun MediaItem.toEntity() = MediaEntity(
    id = id,
    uriString = uri?.toString(),
    filePath = filePath,
    fileName = fileName,
    timestamp = timestamp,
    isVideo = isVideo,
    durationSeconds = durationSeconds,
    width = width,
    height = height,
    isFavorite = isFavorite,
    filterId = filterId,
    filterIntensity = filterIntensity,
    recipeName = recipeName,
    aiScene = aiScene,
    compositionScore = compositionScore,
    isBestShot = isBestShot,
    isMotionPhoto = isMotionPhoto,
    iso = iso,
    shutterSpeed = shutterSpeed,
    ev = ev,
    focalLength = focalLength,
    albumName = albumName,
    dateStampStyle = dateStampStyle.name,
    frameBorder = frameBorder.name,
    geminiCritique = geminiCritique,
    burstGroupCount = burstGroupCount,
    isAnalogRollShot = isAnalogRollShot,
    rollName = rollName
  )

  private fun MediaEntity.toDomainModel() = MediaItem(
    id = id,
    uri = uriString?.toUri(),
    filePath = filePath,
    fileName = fileName,
    timestamp = timestamp,
    isVideo = isVideo,
    durationSeconds = durationSeconds,
    width = width,
    height = height,
    isFavorite = isFavorite,
    filterId = filterId,
    filterIntensity = filterIntensity,
    recipeName = recipeName,
    aiScene = aiScene,
    compositionScore = compositionScore,
    isBestShot = isBestShot,
    isMotionPhoto = isMotionPhoto,
    iso = iso,
    shutterSpeed = shutterSpeed,
    ev = ev,
    focalLength = focalLength,
    albumName = albumName,
    dateStampStyle = try { DateStampStyle.valueOf(dateStampStyle) } catch (e: Exception) { DateStampStyle.OFF },
    frameBorder = try { FilmFrameBorder.valueOf(frameBorder) } catch (e: Exception) { FilmFrameBorder.NONE },
    geminiCritique = geminiCritique,
    burstGroupCount = burstGroupCount,
    isAnalogRollShot = isAnalogRollShot,
    rollName = rollName
  )

  private fun CameraRecipe.toEntity() = RecipeEntity(
    id = id,
    name = name,
    category = category,
    lensName = lens.name,
    ev = ev,
    wbKelvin = wbKelvin,
    filterId = filterId,
    filterIntensity = filterIntensity,
    contrast = contrast,
    highlights = highlights,
    shadows = shadows,
    grainPercent = grainPercent,
    isPreset = isPreset,
    description = description
  )

  private fun RecipeEntity.toDomainModel() = CameraRecipe(
    id = id,
    name = name,
    category = category,
    lens = try { CameraLens.valueOf(lensName) } catch (e: Exception) { CameraLens.WIDE },
    ev = ev,
    wbKelvin = wbKelvin,
    filterId = filterId,
    filterIntensity = filterIntensity,
    contrast = contrast,
    highlights = highlights,
    shadows = shadows,
    grainPercent = grainPercent,
    isPreset = isPreset,
    description = description
  )

  private fun AnalogFilmRoll.toEntity() = AnalogRollEntity(
    id = id,
    name = name,
    totalFrames = totalFrames,
    remainingFrames = remainingFrames,
    isWound = isWound,
    isDeveloped = isDeveloped,
    filterId = filterId,
    iso = iso,
    createdAt = createdAt
  )

  private fun AnalogRollEntity.toDomainModel() = AnalogFilmRoll(
    id = id,
    name = name,
    totalFrames = totalFrames,
    remainingFrames = remainingFrames,
    isWound = isWound,
    isDeveloped = isDeveloped,
    filterId = filterId,
    iso = iso,
    createdAt = createdAt
  )
}
