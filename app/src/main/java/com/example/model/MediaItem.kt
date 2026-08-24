package com.example.model

import android.net.Uri

data class MediaItem(
  val id: String,
  val uri: Uri? = null,
  val filePath: String? = null,
  val fileName: String,
  val timestamp: Long = System.currentTimeMillis(),
  val isVideo: Boolean = false,
  val durationSeconds: Int = 0,
  val width: Int = 4000,
  val height: Int = 3000,
  val isFavorite: Boolean = false,
  val filterId: String = "c_chrome",
  val filterIntensity: Float = 0.8f,
  val recipeName: String? = null,
  val aiScene: String = "Portrait",
  val compositionScore: Int = 92,
  val isBestShot: Boolean = true,
  val isMotionPhoto: Boolean = false,
  val iso: Int = 125,
  val shutterSpeed: String = "1/250s",
  val ev: Float = 0.0f,
  val focalLength: String = "24mm eq.",
  val albumName: String = "Camera",
  val editInstructions: EditInstruction = EditInstruction(),
  val dateStampStyle: DateStampStyle = DateStampStyle.OFF,
  val frameBorder: FilmFrameBorder = FilmFrameBorder.NONE,
  val geminiCritique: String? = null,
  val burstGroupCount: Int = 1,
  val isAnalogRollShot: Boolean = false,
  val rollName: String? = null
)

data class EditInstruction(
  val exposure: Float = 0f, // -100 to 100
  val brilliance: Float = 0f,
  val highlights: Float = 0f,
  val shadows: Float = 0f,
  val contrast: Float = 0f,
  val brightness: Float = 0f,
  val saturation: Float = 0f,
  val vibrance: Float = 0f,
  val warmth: Float = 0f,
  val tint: Float = 0f,
  val sharpness: Float = 0f,
  val vignette: Float = 0f,
  val grain: Float = 0f,
  val halation: Float = 0f,
  val filterId: String = "none",
  val filterIntensity: Float = 0.75f,
  val cropRatio: String = "Original",
  val rotationDegrees: Float = 0f,
  val straightenAngle: Float = 0f,
  val flipHorizontal: Boolean = false,
  val flipVertical: Boolean = false,
  val autoEnhanceApplied: Boolean = false,
  val aiRelightPreset: String? = null,
  val aiSkyEnhanced: Boolean = false,
  val blemishCleanCount: Int = 0,
  val dateStamp: DateStampStyle = DateStampStyle.OFF,
  val frameBorder: FilmFrameBorder = FilmFrameBorder.NONE,
  val anamorphicFlare: Boolean = false,
  // HSL Color Tuning
  val hslHueShift: Float = 0f,
  val hslSatShift: Float = 0f,
  val hslLumShift: Float = 0f,
  val activeHslColor: String = "Orange",
  // Tone Curves
  val curveShadows: Float = 0f,
  val curveMidtones: Float = 0f,
  val curveHighlights: Float = 0f,
  // Split Toning
  val splitHighlightsHue: Float = 40f,
  val splitHighlightsSat: Float = 0f,
  val splitShadowsHue: Float = 210f,
  val splitShadowsSat: Float = 0f,
  // Pro Watermark Stamp
  val watermarkStyle: String = "NONE" // NONE, SHOT_ON_SPECTRA, HASSELBLAD_BAR, SIGNATURE
)

data class ProSettings(
  val isManualIso: Boolean = false,
  val iso: Int = 100,
  val isManualShutter: Boolean = false,
  val shutterFractionSec: Float = 1f / 125f,
  val ev: Float = 0.0f,
  val isManualWb: Boolean = false,
  val wbKelvin: Int = 5500,
  val isManualFocus: Boolean = false,
  val focusDistance: Float = 0.5f,
  val isHistogramVisible: Boolean = true,
  val isZebraEnabled: Boolean = false,
  val zebraThreshold: Int = 85,
  val isFocusPeakingEnabled: Boolean = false,
  val gridType: GridType = GridType.RULE_OF_THIRDS,
  val isLevelGaugeEnabled: Boolean = true,
  val isRawCapture: Boolean = false,
  val isHdrActive: Boolean = true,
  val defaultDateStamp: DateStampStyle = DateStampStyle.ORANGE_90S,
  val defaultBorder: FilmFrameBorder = FilmFrameBorder.NONE
)

data class VideoSettings(
  val resolution: String = "4K",
  val fps: Int = 60,
  val stabilizationMode: String = "Enhanced EIS",
  val isFlatProfile: Boolean = false,
  val micSource: String = "Stereo Array",
  val audioMeterDb: Float = -18f,
  val isCinemaScope: Boolean = false
)
