package com.example.model

enum class PoseGuide(val id: String, val title: String, val category: String, val description: String) {
  NONE("none", "Off", "None", "No pose silhouette overlay"),
  PORTRAIT_SOLO("portrait_solo", "Classic Portrait", "Solo", "Centered bust portrait framing with eyeline guide"),
  FASHION_FULL("fashion_full", "Full Body Fashion", "Solo", "Full body standing pose with headroom rule"),
  COUPLE_ROMANCE("couple_romance", "Couple Silhouette", "Couple", "Two heads leaning together with golden ratio"),
  STREET_WALK("street_walk", "Street Candid", "Street", "Dynamic walking stride angle across third grid"),
  COFFEE_TABLE("coffee_table", "Flatlay & Coffee", "Object", "45-degree angle table object arrangement"),
  PET_PORTRAIT("pet_portrait", "Pet Eye-Level", "Animals", "Low angle horizon alignment for pets")
}

data class FilmStockProfile(
  val id: String,
  val name: String,
  val brand: String,
  val baseIso: Int,
  val grainStrength: Float, // 0.0 to 1.0
  val halationColor: Long,
  val halationStrength: Float,
  val warmthShift: Float,
  val contrastBoost: Float,
  val description: String
)

object FilmStockPresets {
  val ALL_STOCKS = listOf(
    FilmStockProfile(
      id = "portra_400",
      name = "Kodak Portra 400",
      brand = "Kodak",
      baseIso = 400,
      grainStrength = 0.35f,
      halationColor = 0xFFEF4444,
      halationStrength = 0.3f,
      warmthShift = 12f,
      contrastBoost = 8f,
      description = "Warm skin tones, pastel highlights, fine organic grain"
    ),
    FilmStockProfile(
      id = "cinestill_800t",
      name = "CineStill 800T",
      brand = "CineStill",
      baseIso = 800,
      grainStrength = 0.55f,
      halationColor = 0xFFFF2222,
      halationStrength = 0.85f,
      warmthShift = -15f,
      contrastBoost = 15f,
      description = "Tungsten balanced, iconic red halation bloom on practical lights"
    ),
    FilmStockProfile(
      id = "fuji_superia",
      name = "Fujifilm Superia X-TRA",
      brand = "Fujifilm",
      baseIso = 400,
      grainStrength = 0.45f,
      halationColor = 0xFFF97316,
      halationStrength = 0.2f,
      warmthShift = -8f,
      contrastBoost = 14f,
      description = "Vibrant emerald greens, punchy contrast, crisp street tone"
    ),
    FilmStockProfile(
      id = "ilford_hp5",
      name = "Ilford HP5 Plus 400",
      brand = "Ilford",
      baseIso = 400,
      grainStrength = 0.65f,
      halationColor = 0x00000000,
      halationStrength = 0.0f,
      warmthShift = 0f,
      contrastBoost = 22f,
      description = "Classic medium contrast monochrome with rich silver shadow tones"
    ),
    FilmStockProfile(
      id = "kodachrome_64",
      name = "Kodachrome 64 Slide",
      brand = "Kodak",
      baseIso = 64,
      grainStrength = 0.15f,
      halationColor = 0xFFDC2626,
      halationStrength = 0.25f,
      warmthShift = 20f,
      contrastBoost = 28f,
      description = "Ultra-rich saturated primaries, deep black shadows, National Geographic legacy"
    )
  )
}
