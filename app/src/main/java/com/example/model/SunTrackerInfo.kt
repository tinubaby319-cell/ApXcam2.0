package com.example.model

data class SunTrackerInfo(
  val goldenHourMorning: String = "06:15 AM - 07:10 AM",
  val goldenHourEvening: String = "06:20 PM - 07:15 PM",
  val blueHourMorning: String = "05:45 AM - 06:15 AM",
  val blueHourEvening: String = "07:15 PM - 07:45 PM",
  val solarNoon: String = "12:45 PM",
  val currentPhase: SunPhase = SunPhase.DAYLIGHT,
  val nextEventCountdown: String = "Evening Golden Hour in 2h 45m",
  val sunAltitudeDegrees: Float = 38.5f,
  val recommendedFilter: String = "gold_200",
  val recommendedTip: String = "Rich warm sidelight coming up. Great for portraits and cityscapes."
)

enum class SunPhase(val title: String, val badgeColorHex: Long) {
  BLUE_HOUR("Blue Hour 🌌", 0xFF3B82F6),
  GOLDEN_HOUR("Golden Hour ☀️", 0xFFF59E0B),
  DAYLIGHT("Direct Daylight 🌤️", 0xFFEAB308),
  SOLAR_NOON("Harsh Overhead ⚡", 0xFFEF4444),
  NIGHT("Night Time 🌙", 0xFF6366F1)
}
