package com.example.model

data class CameraRecipe(
  val id: String,
  val name: String,
  val category: String,
  val lens: CameraLens = CameraLens.WIDE,
  val ev: Float = 0.0f,
  val wbKelvin: Int = 5400,
  val filterId: String = "c_chrome",
  val filterIntensity: Float = 0.8f,
  val contrast: Float = 10f,
  val highlights: Float = -15f,
  val shadows: Float = 10f,
  val grainPercent: Int = 15,
  val isPreset: Boolean = true,
  val description: String = "Balanced cinematic tone"
)

object DefaultRecipes {
  val PRESETS = listOf(
    CameraRecipe(
      id = "cinematic_portrait",
      name = "Cinematic Portrait",
      category = "Portrait",
      lens = CameraLens.TELE_2X,
      ev = -0.3f,
      wbKelvin = 5200,
      filterId = "proneg",
      filterIntensity = 0.85f,
      contrast = 8f,
      highlights = -12f,
      shadows = 15f,
      grainPercent = 10,
      description = "Creamy skin tones with gentle contrast roll-off"
    ),
    CameraRecipe(
      id = "tokyo_night",
      name = "Tokyo Neon",
      category = "Night / Street",
      lens = CameraLens.WIDE,
      ev = -0.7f,
      wbKelvin = 4200,
      filterId = "vista_800",
      filterIntensity = 0.90f,
      contrast = 20f,
      highlights = -20f,
      shadows = 5f,
      grainPercent = 25,
      description = "Electric neon shadows and deep urban contrast"
    ),
    CameraRecipe(
      id = "golden_hour",
      name = "Golden Riviera",
      category = "Travel",
      lens = CameraLens.WIDE,
      ev = 0.2f,
      wbKelvin = 6200,
      filterId = "gold_200",
      filterIntensity = 0.80f,
      contrast = 12f,
      highlights = -10f,
      shadows = 8f,
      grainPercent = 14,
      description = "Luminous sunset amber with Mediterranean flair"
    ),
    CameraRecipe(
      id = "monochrome_street",
      name = "Silver Grain Noir",
      category = "Black & White",
      lens = CameraLens.WIDE,
      ev = -0.3f,
      wbKelvin = 5500,
      filterId = "doka_x400",
      filterIntensity = 1.0f,
      contrast = 35f,
      highlights = -5f,
      shadows = -10f,
      grainPercent = 35,
      description = "Classic 35mm street reportage silver halide"
    ),
    CameraRecipe(
      id = "moody_editorial",
      name = "Nordic Editorial",
      category = "Editorial",
      lens = CameraLens.TELE_2X,
      ev = -0.2f,
      wbKelvin = 4800,
      filterId = "s400",
      filterIntensity = 0.75f,
      contrast = 15f,
      highlights = -18f,
      shadows = 12f,
      grainPercent = 20,
      description = "Clean desaturated greens with crisp highlight texture"
    )
  )
}
