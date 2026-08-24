package com.example.model

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect

enum class SceneType(val displayName: String, val iconName: String, val suggestedFilterId: String, val idealLens: CameraLens) {
  PORTRAIT("Portrait", "face", "proneg", CameraLens.TELE_2X),
  LANDSCAPE("Landscape", "landscape", "c200", CameraLens.ULTRA_WIDE),
  SUNSET("Golden Sunset", "wb_sunny", "gold_200", CameraLens.WIDE),
  NIGHT_CITY("Night City", "nightlight", "vista_800", CameraLens.WIDE),
  STREET("Street Life", "directions_walk", "c_chrome", CameraLens.WIDE),
  ARCHITECTURE("Architecture", "apartment", "s400", CameraLens.ULTRA_WIDE),
  FOOD("Gourmet Food", "restaurant", "160c", CameraLens.TELE_2X),
  DOCUMENT("Document", "description", "doka_x400", CameraLens.WIDE),
  LOW_LIGHT("Low Light", "brightness_low", "doka_x400", CameraLens.WIDE)
}

data class AiAnalysisResult(
  val sceneType: SceneType = SceneType.PORTRAIT,
  val sceneConfidence: Float = 0.94f,
  val compositionScore: Int = 88,
  val compositionFeedback: String = "Balanced Rule-of-Thirds. Good negative space.",
  val framingTip: String = "Try 2x for portrait compression",
  val targetRect: Rect? = null,
  val targetOffset: Offset = Offset(0.5f, 0.45f),
  val horizonAngle: Float = 0.4f, // degrees
  val isHorizonLevel: Boolean = true,
  val suggestedLens: CameraLens = CameraLens.TELE_2X,
  val suggestedFilter: FilmFilter = FilmFilterRepository.getFilterById("proneg"),
  val bestShotDetected: Boolean = true,
  val faceCount: Int = 1,
  val lightingCondition: String = "Diffused Daylight",
  val dynamicRangeScore: Int = 85
)
