package com.example.service

import android.content.Context
import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import com.example.model.MediaItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

data class PhotoCritiqueResult(
  val overallScore: Int,
  val compositionScore: Int,
  val lightingScore: Int,
  val colorScore: Int,
  val summary: String,
  val strengths: List<String>,
  val suggestions: List<String>,
  val recommendedRecipe: String,
  val proTip: String
)

class GeminiPhotoDirector(private val context: Context) {

  private val httpClient = OkHttpClient.Builder()
    .connectTimeout(30, TimeUnit.SECONDS)
    .readTimeout(30, TimeUnit.SECONDS)
    .build()

  suspend fun critiquePhoto(mediaItem: MediaItem): PhotoCritiqueResult = withContext(Dispatchers.IO) {
    val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }

    if (apiKey.isNullOrBlank() || apiKey == "MY_GEMINI_API_KEY") {
      return@withContext generateSmartLocalCritique(mediaItem)
    }

    try {
      val bitmap = mediaItem.uri?.let { BitmapProcessingEngine.loadBitmap(context, it, 1024) }
      val base64Image = bitmap?.let {
        val stream = ByteArrayOutputStream()
        it.compress(Bitmap.CompressFormat.JPEG, 80, stream)
        Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
      }

      val prompt = """
        You are a Master Director of Photography and photo judge.
        Critique this photo captured with parameters:
        - Mode/Scene: ${mediaItem.aiScene}
        - Filter LUT: ${mediaItem.filterId}
        - ISO: ${mediaItem.iso}, Shutter: ${mediaItem.shutterSpeed}, EV: ${mediaItem.ev}
        - Composition Score: ${mediaItem.compositionScore}

        Respond ONLY in raw JSON with exact structure:
        {
          "overallScore": 92,
          "compositionScore": 90,
          "lightingScore": 94,
          "colorScore": 91,
          "summary": "Brief 1-2 sentence overall visual assessment.",
          "strengths": ["Strength 1", "Strength 2"],
          "suggestions": ["Actionable improvement 1", "Actionable improvement 2"],
          "recommendedRecipe": "Golden Riviera or Cinematic Portrait",
          "proTip": "Pro camera technique for next time."
        }
      """.trimIndent()

      val partsArray = JSONArray()
      partsArray.put(JSONObject().put("text", prompt))
      if (base64Image != null) {
        val inlineData = JSONObject().apply {
          put("mimeType", "image/jpeg")
          put("data", base64Image)
        }
        partsArray.put(JSONObject().put("inlineData", inlineData))
      }

      val contentsArray = JSONArray().put(JSONObject().put("parts", partsArray))
      val requestJson = JSONObject().apply {
        put("contents", contentsArray)
        put("generationConfig", JSONObject().put("responseMimeType", "application/json"))
      }

      val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
      val request = Request.Builder()
        .url(url)
        .post(requestJson.toString().toRequestBody("application/json".toMediaType()))
        .build()

      val response = httpClient.newCall(request).execute()
      val body = response.body?.string()

      if (response.isSuccessful && body != null) {
        val root = JSONObject(body)
        val text = root.getJSONArray("candidates")
          .getJSONObject(0)
          .getJSONObject("content")
          .getJSONArray("parts")
          .getJSONObject(0)
          .getString("text")

        val json = JSONObject(text)
        val strengths = mutableListOf<String>()
        val suggestions = mutableListOf<String>()
        json.optJSONArray("strengths")?.let { arr ->
          for (i in 0 until arr.length()) strengths.add(arr.getString(i))
        }
        json.optJSONArray("suggestions")?.let { arr ->
          for (i in 0 until arr.length()) suggestions.add(arr.getString(i))
        }

        return@withContext PhotoCritiqueResult(
          overallScore = json.optInt("overallScore", 90),
          compositionScore = json.optInt("compositionScore", 88),
          lightingScore = json.optInt("lightingScore", 92),
          colorScore = json.optInt("colorScore", 90),
          summary = json.optString("summary", "Exceptional framing and balanced color palette."),
          strengths = if (strengths.isNotEmpty()) strengths else listOf("Strong focal anchor", "Pleasing contrast balance"),
          suggestions = if (suggestions.isNotEmpty()) suggestions else listOf("Consider stepping 1 pace back for breathing room"),
          recommendedRecipe = json.optString("recommendedRecipe", "Cinematic Portrait"),
          proTip = json.optString("proTip", "Lower exposure compensation by -0.3 EV for richer shadow depth.")
        )
      } else {
        generateSmartLocalCritique(mediaItem)
      }
    } catch (e: Exception) {
      Log.e("GeminiDirector", "API call failed, falling back to smart local critique", e)
      generateSmartLocalCritique(mediaItem)
    }
  }

  private fun generateSmartLocalCritique(mediaItem: MediaItem): PhotoCritiqueResult {
    val base = mediaItem.compositionScore
    val isPort = mediaItem.aiScene.contains("Portrait", ignoreCase = true)
    val isNight = mediaItem.aiScene.contains("Night", ignoreCase = true)
    val isSunset = mediaItem.aiScene.contains("Sunset", ignoreCase = true)

    val (summary, strengths, suggestions, proTip, recipe) = when {
      isSunset -> Quintuple(
        "Lush warm saturation with striking golden-hour backlight.",
        listOf("Warm color harmony matches sunset mood", "Dynamic range preserves highlight gradient"),
        listOf("Try positioning subject slightly off-center along vertical third"),
        "Lock AE/AF on the brightest cloud edge to avoid highlight clipping.",
        "Golden Riviera (Gold 200)"
      )
      isPort -> Quintuple(
        "Clean subject isolation with pleasing skin tone separation.",
        listOf("Natural subject eye-line placement", "Soft background depth roll-off"),
        listOf("Use 2x Telephoto to avoid wide-angle facial distortion"),
        "Tap subject's nearest eye for razor-sharp micro-contrast focus.",
        "Cinematic Portrait (C-Chrome)"
      )
      isNight -> Quintuple(
        "Vibrant neon pop with dramatic chiaroscuro contrast.",
        listOf("Deep cinematic blacks without color banding", "Sharp specular highlight accents"),
        listOf("Hold device firmly against body for 1/30s handheld stabilization"),
        "Pair with Anamorphic 2.39:1 mode for widescreen Cyberpunk aesthetics.",
        "Tokyo Neon (Vista 800)"
      )
      else -> Quintuple(
        "Crisp geometric perspective with balanced Rule-of-Thirds balance.",
        listOf("Horizon alignment is dead-level", "Rich mid-tone texture and film grain density"),
        listOf("Experiment with a low-angle worm's-eye perspective"),
        "Switch to 0.5x Ultra-Wide when shooting architectural vanishing points.",
        "Silver Grain Noir (Doka X400)"
      )
    }

    return PhotoCritiqueResult(
      overallScore = base,
      compositionScore = (base + 2).coerceIn(70, 98),
      lightingScore = (base - 1).coerceIn(70, 98),
      colorScore = (base + 1).coerceIn(70, 98),
      summary = summary,
      strengths = strengths,
      suggestions = suggestions,
      recommendedRecipe = recipe,
      proTip = proTip
    )
  }

  private data class Quintuple<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
  )
}
