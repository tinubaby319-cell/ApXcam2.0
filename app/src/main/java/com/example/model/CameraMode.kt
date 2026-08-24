package com.example.model

enum class CameraMode(val title: String, val badge: String) {
  PHOTO("PHOTO", "RAW+HDR"),
  VIDEO("VIDEO", "4K 60FPS"),
  DISPOSABLE("ANALOG ROLL", "24 EXP"),
  DOUBLE_EXPOSURE("DOUBLE EXP", "MULTI"),
  CINEMA_SCOPE("CINEMA", "2.39:1"),
  DOC_SCAN("DOC SCAN", "AUTO OCR"),
  PORTRAIT("PORTRAIT", "DEPTH AI"),
  NIGHT("NIGHT", "LONG EXP"),
  PRO("PRO", "MANUAL"),
  AI_COMPOSE("AI COMPOSE", "GUIDED")
}

enum class AspectRatio(val displayName: String, val ratioFloat: Float) {
  RATIO_3_4("3:4", 3f / 4f),
  RATIO_16_9("16:9", 9f / 16f),
  RATIO_1_1("1:1", 1f),
  RATIO_CINEMA_239("2.39:1", 1f / 2.39f),
  RATIO_FULL("FULL", 9f / 19.5f)
}

enum class DateStampStyle(val displayName: String, val patternExample: String) {
  OFF("Off", "No Stamp"),
  ORANGE_90S("90s Orange", "'26 08 24"),
  RED_ANALOG("Vintage Red", "AUG 24 '26"),
  GREEN_DIGITAL("Digital Green", "2026.08.24"),
  NEON_CYAN("Cyber Cyan", "26/08/24 14:30")
}

enum class FilmFrameBorder(val displayName: String, val description: String) {
  NONE("None", "Edge-to-edge"),
  POLAROID_WHITE("Polaroid Frame", "Classic instant film border"),
  FILM_35MM_SPROCKET("35mm Sprockets", "Kodak film strip with sprocket holes"),
  VINTAGE_SLIDE("Slide Mount", "Classic cardboard 35mm slide frame"),
  CINEMA_BARS("Cinema Matte", "Black widescreen anamorphic letterbox")
}

enum class CameraLens(val label: String, val zoomFactor: Float, val isOptical: Boolean) {
  ULTRA_WIDE("0.5x", 0.5f, true),
  WIDE("1x", 1.0f, true),
  TELE_2X("2x", 2.0f, false),
  TELE_3X("3x", 3.0f, true)
}

enum class FlashMode(val label: String) {
  OFF("Off"),
  AUTO("Auto"),
  ON("On"),
  TORCH("Torch")
}

enum class GridType(val label: String) {
  OFF("Off"),
  RULE_OF_THIRDS("3x3"),
  SQUARE_4X4("4x4"),
  GOLDEN_RATIO("Phi")
}
