package com.example.model

data class AnalogFilmRoll(
  val id: String = "roll_default",
  val name: String = "Kodak UltraMax 400",
  val totalFrames: Int = 24,
  val remainingFrames: Int = 24,
  val isWound: Boolean = true, // Whether mechanical lever is wound to arm shutter
  val isDeveloped: Boolean = false,
  val shotMediaIds: List<String> = emptyList(),
  val filterId: String = "c200",
  val iso: Int = 400,
  val createdAt: Long = System.currentTimeMillis()
)
