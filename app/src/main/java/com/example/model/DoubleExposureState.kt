package com.example.model

enum class DoubleExposureBlendMode(val displayName: String) {
  SCREEN("Screen (Add Glow)"),
  LIGHTEN("Lighten Highlights"),
  MULTIPLY("Multiply (Dark Silhouette)"),
  OVERLAY("Cinematic Overlay")
}

data class DoubleExposureState(
  val isStepOneDone: Boolean = false,
  val firstShotMediaId: String? = null,
  val firstShotBitmapUri: String? = null,
  val blendMode: DoubleExposureBlendMode = DoubleExposureBlendMode.SCREEN,
  val baseLayerOpacity: Float = 0.5f
)
