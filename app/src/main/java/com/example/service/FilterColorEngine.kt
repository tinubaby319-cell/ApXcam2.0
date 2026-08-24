package com.example.service

import androidx.compose.ui.graphics.ColorMatrix
import com.example.model.EditInstruction
import com.example.model.FilmFilter

object FilterColorEngine {

  fun buildColorMatrix(filter: FilmFilter, intensity: Float = filter.defaultIntensity): ColorMatrix {
    val matrix = ColorMatrix()
    
    val contrast = 1f + (filter.contrastScale - 1f) * intensity
    val saturation = 1f + (filter.saturationScale - 1f) * intensity
    val warmth = filter.warmthShift * intensity
    val tint = filter.tintShift * intensity

    if (filter.isMonochrome) {
      val monoArray = floatArrayOf(
        0.299f * contrast, 0.587f * contrast, 0.114f * contrast, 0f, 0f,
        0.299f * contrast, 0.587f * contrast, 0.114f * contrast, 0f, 0f,
        0.299f * contrast, 0.587f * contrast, 0.114f * contrast, 0f, 0f,
        0f, 0f, 0f, 1f, 0f
      )
      return ColorMatrix(monoArray)
    }

    val rScale = (1f + warmth * 0.4f) * contrast
    val gScale = (1f + tint * 0.2f) * contrast
    val bScale = (1f - warmth * 0.4f) * contrast

    val array = floatArrayOf(
      rScale * saturation + (1 - saturation) * 0.3f, (1 - saturation) * 0.59f, (1 - saturation) * 0.11f, 0f, (warmth * 15f * intensity),
      (1 - saturation) * 0.3f, gScale * saturation + (1 - saturation) * 0.59f, (1 - saturation) * 0.11f, 0f, (tint * 10f * intensity),
      (1 - saturation) * 0.3f, (1 - saturation) * 0.59f, bScale * saturation + (1 - saturation) * 0.11f, 0f, (-warmth * 15f * intensity),
      0f, 0f, 0f, 1f, 0f
    )
    return ColorMatrix(array)
  }

  fun buildEditColorMatrix(edits: EditInstruction, baseFilter: FilmFilter): ColorMatrix {
    val filterMat = buildColorMatrix(baseFilter, edits.filterIntensity)
    
    val expShift = edits.exposure * 1.5f
    val contrastVal = 1f + (edits.contrast / 100f) * 0.8f
    val satVal = 1f + (edits.saturation / 100f) * 0.8f
    val warmthVal = (edits.warmth / 100f) * 0.4f
    val tintVal = (edits.tint / 100f) * 0.3f

    val combined = floatArrayOf(
      (1f + warmthVal) * contrastVal * satVal, 0f, 0f, 0f, expShift + (warmthVal * 20f),
      0f, (1f + tintVal) * contrastVal * satVal, 0f, 0f, expShift + (tintVal * 15f),
      0f, 0f, (1f - warmthVal) * contrastVal * satVal, 0f, expShift - (warmthVal * 20f),
      0f, 0f, 0f, 1f, 0f
    )
    return ColorMatrix(combined)
  }
}
