package com.example.model

import androidx.compose.ui.graphics.Color

data class FilmFilter(
  val id: String,
  val name: String,
  val subtitle: String,
  val description: String,
  val accentColor: Color,
  val defaultIntensity: Float = 0.75f,
  val exposureShift: Float = 0.0f,
  val contrastScale: Float = 1.0f,
  val saturationScale: Float = 1.0f,
  val warmthShift: Float = 0.0f,
  val tintShift: Float = 0.0f,
  val isMonochrome: Boolean = false,
  val grainAmount: Float = 0.1f
)

object FilmFilterRepository {
  val ALL_FILTERS = listOf(
    FilmFilter(
      id = "none",
      name = "Natural",
      subtitle = "Clean True",
      description = "Unprocessed high-fidelity sensor image",
      accentColor = Color(0xFFFFFFFF),
      defaultIntensity = 1.0f,
      contrastScale = 1.0f,
      saturationScale = 1.0f
    ),
    FilmFilter(
      id = "c_chrome",
      name = "C-Chrome",
      subtitle = "Urban Raw",
      description = "Deep blacks, rich amber tones, and subtle film punch",
      accentColor = Color(0xFFE5A93C),
      contrastScale = 1.25f,
      saturationScale = 1.15f,
      warmthShift = 0.15f,
      grainAmount = 0.20f
    ),
    FilmFilter(
      id = "cneg_2",
      name = "CNeg-2",
      subtitle = "Retro Vibe",
      description = "Nostalgic analog shadows with lifted blacks and retro patina",
      accentColor = Color(0xFF62A0D4),
      contrastScale = 0.92f,
      saturationScale = 0.88f,
      tintShift = 0.10f,
      grainAmount = 0.25f
    ),
    FilmFilter(
      id = "proneg",
      name = "ProNeg",
      subtitle = "Pure Soft",
      description = "Flattering natural skin tones and gentle shadow transitions",
      accentColor = Color(0xFFE6A696),
      contrastScale = 0.95f,
      saturationScale = 0.92f,
      warmthShift = 0.05f,
      grainAmount = 0.08f
    ),
    FilmFilter(
      id = "c200",
      name = "C200",
      subtitle = "All-Round",
      description = "Classic daylight color negative film with lively greens and skies",
      accentColor = Color(0xFF4CAF50),
      contrastScale = 1.10f,
      saturationScale = 1.18f,
      warmthShift = 0.08f,
      grainAmount = 0.15f
    ),
    FilmFilter(
      id = "s400",
      name = "S400",
      subtitle = "Moody Daily",
      description = "Moody low-key contrast with muted greens and cinematic coolness",
      accentColor = Color(0xFF7E8D9B),
      contrastScale = 1.20f,
      saturationScale = 0.85f,
      warmthShift = -0.12f,
      grainAmount = 0.30f
    ),
    FilmFilter(
      id = "160c",
      name = "160C",
      subtitle = "High Sat",
      description = "Vibrant commercial saturation with crisp edges and radiant pop",
      accentColor = Color(0xFFFF5722),
      contrastScale = 1.30f,
      saturationScale = 1.35f,
      warmthShift = 0.04f,
      grainAmount = 0.05f
    ),
    FilmFilter(
      id = "doka_x400",
      name = "Doka X400",
      subtitle = "B&W Grain",
      description = "High-contrast silver gelatin black and white with organic grain",
      accentColor = Color(0xFFBDBDBD),
      contrastScale = 1.40f,
      saturationScale = 0.0f,
      isMonochrome = true,
      grainAmount = 0.40f
    ),
    FilmFilter(
      id = "portra_400",
      name = "Portra 400",
      subtitle = "Versatile",
      description = "Legendary warm portrait film with luminous pastel tones",
      accentColor = Color(0xFFFFB74D),
      contrastScale = 1.05f,
      saturationScale = 1.08f,
      warmthShift = 0.18f,
      tintShift = 0.05f,
      grainAmount = 0.14f
    ),
    FilmFilter(
      id = "gold_200",
      name = "Gold 200",
      subtitle = "Retro Sunny",
      description = "Golden hour warmth with nostalgic amber highlights",
      accentColor = Color(0xFFFFD54F),
      contrastScale = 1.15f,
      saturationScale = 1.22f,
      warmthShift = 0.28f,
      grainAmount = 0.18f
    ),
    FilmFilter(
      id = "vista_800",
      name = "Vista 800",
      subtitle = "High Contrast",
      description = "Bold saturated primary colors with electric night vibrance",
      accentColor = Color(0xFFE91E63),
      contrastScale = 1.35f,
      saturationScale = 1.25f,
      warmthShift = 0.10f,
      grainAmount = 0.35f
    )
  )

  fun getFilterById(id: String): FilmFilter {
    return ALL_FILTERS.find { it.id == id } ?: ALL_FILTERS.first()
  }
}
