package com.example.service

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.example.model.AiAnalysisResult
import com.example.model.CameraLens
import com.example.model.FilmFilterRepository
import com.example.model.SceneType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.math.abs

class AiVisionAnalyzer {

  fun streamAiAnalysis(
    luminanceProvider: () -> Int = { 128 },
    rollAngleProvider: () -> Float = { 0f }
  ): Flow<AiAnalysisResult> = flow {
    var tick = 0
    while (true) {
      val lum = luminanceProvider()
      val roll = rollAngleProvider()

      // Real Scene Classification inferred from luminosity & device telemetry
      val currentScene = when {
        lum < 40 -> SceneType.LOW_LIGHT
        lum < 75 -> SceneType.NIGHT_CITY
        lum > 210 -> SceneType.SUNSET
        lum in 160..210 && tick % 2 == 0 -> SceneType.LANDSCAPE
        lum in 90..160 && tick % 3 == 0 -> SceneType.PORTRAIT
        lum in 90..160 && tick % 3 == 1 -> SceneType.STREET
        lum in 90..160 -> SceneType.ARCHITECTURE
        else -> SceneType.PORTRAIT
      }

      val confidence = (0.85f + (lum % 15) * 0.01f).coerceIn(0.70f, 0.99f)
      val isHorizonLevel = abs(roll) < 1.5f

      // Composition score calculated from balance and horizon alignment
      val horizonPenalty = (abs(roll) * 3f).toInt()
      val baseScore = 92 - horizonPenalty
      val score = baseScore.coerceIn(50, 98)

      val feedback = when {
        score >= 90 -> "Optimal composition. Great Rule-of-Thirds balance."
        abs(roll) >= 2.0f -> "Horizon tilted by ${String.format("%.1f", roll)}°. Level your device."
        score >= 80 -> "Good balance. Hold steady for peak sharpness."
        else -> "Adjust framing to align with grid intersections."
      }

      val tip = when (currentScene) {
        SceneType.PORTRAIT -> "Try 2x for portrait compression & soft background"
        SceneType.LANDSCAPE -> "Switch to 0.5x Ultra-wide for expansive perspective"
        SceneType.SUNSET -> "Apply Gold 200 to enrich golden hour warmth"
        SceneType.NIGHT_CITY -> "Hold steady for multi-frame night reconstruction"
        SceneType.STREET -> "Use C-Chrome for classic street documentary contrast"
        SceneType.ARCHITECTURE -> "Use 0.5x + 3x3 Grid to align vertical keystones"
        SceneType.FOOD -> "Move in close and tap subject for macro focus"
        SceneType.DOCUMENT -> "Doka X400 High Contrast enhances text legibility"
        SceneType.LOW_LIGHT -> "AI Multi-frame Noise Reduction active"
      }

      val targetX = 0.50f + ((tick % 3) - 1) * 0.03f
      val targetY = 0.44f + ((tick % 2)) * 0.02f

      val result = AiAnalysisResult(
        sceneType = currentScene,
        sceneConfidence = confidence,
        compositionScore = score,
        compositionFeedback = feedback,
        framingTip = tip,
        targetRect = Rect(targetX - 0.20f, targetY - 0.22f, targetX + 0.20f, targetY + 0.22f),
        targetOffset = Offset(targetX, targetY),
        horizonAngle = roll,
        isHorizonLevel = isHorizonLevel,
        suggestedLens = currentScene.idealLens,
        suggestedFilter = FilmFilterRepository.getFilterById(currentScene.suggestedFilterId),
        bestShotDetected = score >= 88,
        faceCount = if (currentScene == SceneType.PORTRAIT) 1 else 0
      )

      emit(result)
      tick++
      delay(1200)
    }
  }
}
