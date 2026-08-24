package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "media_items")
data class MediaEntity(
  @PrimaryKey val id: String,
  val uriString: String?,
  val filePath: String?,
  val fileName: String,
  val timestamp: Long,
  val isVideo: Boolean,
  val durationSeconds: Int,
  val width: Int,
  val height: Int,
  val isFavorite: Boolean,
  val filterId: String,
  val filterIntensity: Float,
  val recipeName: String?,
  val aiScene: String,
  val compositionScore: Int,
  val isBestShot: Boolean,
  val isMotionPhoto: Boolean,
  val iso: Int,
  val shutterSpeed: String,
  val ev: Float,
  val focalLength: String,
  val albumName: String,
  val dateStampStyle: String = "OFF",
  val frameBorder: String = "NONE",
  val geminiCritique: String? = null,
  val burstGroupCount: Int = 1,
  val isAnalogRollShot: Boolean = false,
  val rollName: String? = null
)

@Entity(tableName = "recipes")
data class RecipeEntity(
  @PrimaryKey val id: String,
  val name: String,
  val category: String,
  val lensName: String,
  val ev: Float,
  val wbKelvin: Int,
  val filterId: String,
  val filterIntensity: Float,
  val contrast: Float,
  val highlights: Float,
  val shadows: Float,
  val grainPercent: Int,
  val isPreset: Boolean,
  val description: String
)

@Entity(tableName = "analog_rolls")
data class AnalogRollEntity(
  @PrimaryKey val id: String,
  val name: String,
  val totalFrames: Int,
  val remainingFrames: Int,
  val isWound: Boolean,
  val isDeveloped: Boolean,
  val filterId: String,
  val iso: Int,
  val createdAt: Long
)
