package com.example.service

import com.example.model.SunPhase
import com.example.model.SunTrackerInfo
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class SunTrackerService {

  fun streamSunTracker(): Flow<SunTrackerInfo> = flow {
    while (true) {
      val now = Calendar.getInstance()
      val hour = now.get(Calendar.HOUR_OF_DAY)
      val minute = now.get(Calendar.MINUTE)
      val currentMinutes = hour * 60 + minute

      // Typical summer / standard lighting schedule (in minutes from midnight)
      val blueMorningStart = 5 * 60 + 45   // 05:45
      val goldMorningStart = 6 * 60 + 15   // 06:15
      val dayStart = 7 * 60 + 15          // 07:15
      val solarNoonMin = 12 * 60 + 30     // 12:30
      val goldEveStart = 18 * 60 + 15      // 18:15 (06:15 PM)
      val blueEveStart = 19 * 60 + 15      // 19:15 (07:15 PM)
      val nightStart = 19 * 60 + 50        // 19:50 (07:50 PM)

      val (phase, tip, filter) = when {
        currentMinutes in blueMorningStart until goldMorningStart -> {
          Triple(
            SunPhase.BLUE_HOUR,
            "Morning Blue Hour: Cold ambient shadows with warm sky gradient. Perfect for long exposures.",
            "vista_800"
          )
        }
        currentMinutes in goldMorningStart until dayStart -> {
          Triple(
            SunPhase.GOLDEN_HOUR,
            "Morning Golden Hour: Low sun angle gives long dramatic shadows and warm golden glow.",
            "gold_200"
          )
        }
        currentMinutes in dayStart until goldEveStart -> {
          if (currentMinutes in (solarNoonMin - 45)..(solarNoonMin + 45)) {
            Triple(
              SunPhase.SOLAR_NOON,
              "High Noon Sun: High contrast overhead light. Use -0.3 EV compensation or B&W Doka X400.",
              "doka_x400"
            )
          } else {
            Triple(
              SunPhase.DAYLIGHT,
              "Crisp Daylight: Clean natural illumination. C-Chrome will render vivid true-to-life tones.",
              "c_chrome"
            )
          }
        }
        currentMinutes in goldEveStart until blueEveStart -> {
          Triple(
            SunPhase.GOLDEN_HOUR,
            "Evening Golden Hour: Peak warm cinematic lighting! Soft skin tones and glowing highlights.",
            "gold_200"
          )
        }
        currentMinutes in blueEveStart until nightStart -> {
          Triple(
            SunPhase.BLUE_HOUR,
            "Evening Blue Hour: Deep royal blue sky balanced with glowing city streetlamps.",
            "vista_800"
          )
        }
        else -> {
          Triple(
            SunPhase.NIGHT,
            "Night Sky: City neon & ambient illumination. Try Night Mode with Cinema Scope 2.39:1.",
            "cinestill_800"
          )
        }
      }

      val countdown = calculateNextEvent(currentMinutes, goldMorningStart, goldEveStart, blueEveStart)

      val info = SunTrackerInfo(
        goldenHourMorning = "06:15 AM - 07:15 AM",
        goldenHourEvening = "06:15 PM - 07:15 PM",
        blueHourMorning = "05:45 AM - 06:15 AM",
        blueHourEvening = "07:15 PM - 07:50 PM",
        solarNoon = "12:30 PM",
        currentPhase = phase,
        nextEventCountdown = countdown,
        sunAltitudeDegrees = calculateSunAltitude(currentMinutes),
        recommendedFilter = filter,
        recommendedTip = tip
      )

      emit(info)
      delay(30_000) // Update every 30 seconds
    }
  }

  private fun calculateNextEvent(
    currentMin: Int,
    goldMorning: Int,
    goldEve: Int,
    blueEve: Int
  ): String {
    return when {
      currentMin < goldMorning -> {
        val diff = goldMorning - currentMin
        "Morning Golden Hour in ${diff / 60}h ${diff % 60}m"
      }
      currentMin in goldMorning..(goldMorning + 60) -> {
        val rem = (goldMorning + 60) - currentMin
        "Morning Golden Hour active (${rem}m left)"
      }
      currentMin < goldEve -> {
        val diff = goldEve - currentMin
        "Evening Golden Hour in ${diff / 60}h ${diff % 60}m"
      }
      currentMin in goldEve..(goldEve + 60) -> {
        val rem = (goldEve + 60) - currentMin
        "Evening Golden Hour active (${rem}m left)"
      }
      currentMin < blueEve -> {
        val diff = blueEve - currentMin
        "Blue Hour in ${diff}m"
      }
      else -> {
        "Next Sunrise in ~8 hours"
      }
    }
  }

  private fun calculateSunAltitude(currentMin: Int): Float {
    // 0 min (midnight) -> -60°, 750 min (12:30PM) -> 65°
    val midday = 750.0
    val diff = kotlin.math.abs(currentMin - midday)
    val factor = 1.0 - (diff / 750.0)
    return (factor * 125.0 - 60.0).toFloat().coerceIn(-60f, 68f)
  }
}
