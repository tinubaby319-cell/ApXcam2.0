package com.example.service

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.model.DateStampStyle
import com.example.model.EditInstruction
import com.example.model.FilmFilterRepository
import com.example.model.FilmFrameBorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

object BitmapProcessingEngine {

  /**
   * Load and downsample bitmap efficiently from Uri or file
   */
  fun loadBitmap(context: Context, uri: Uri, maxDimension: Int = 2048): Bitmap? {
    return try {
      val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, options)
      }

      var sampleSize = 1
      while (options.outWidth / sampleSize > maxDimension || options.outHeight / sampleSize > maxDimension) {
        sampleSize *= 2
      }

      val decodeOptions = BitmapFactory.Options().apply {
        inSampleSize = sampleSize
        inPreferredConfig = Bitmap.Config.ARGB_8888
      }
      context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, decodeOptions)
      }
    } catch (e: Exception) {
      null
    }
  }

  /**
   * Apply all photographic, retro vintage stamps, borders, and filter adjustments to a Bitmap
   */
  fun processBitmap(source: Bitmap, edits: EditInstruction): Bitmap {
    val width = source.width
    val height = source.height

    // 1. Rotation and Crop
    val matrix = Matrix()
    if (edits.rotationDegrees != 0f) {
      matrix.postRotate(edits.rotationDegrees)
    }

    var baseBitmap = Bitmap.createBitmap(source, 0, 0, width, height, matrix, true)

    // Crop Aspect Ratio
    baseBitmap = applyCropRatio(baseBitmap, edits.cropRatio)

    val outWidth = baseBitmap.width
    val outHeight = baseBitmap.height
    val output = Bitmap.createBitmap(outWidth, outHeight, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(output)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    // 2. ColorMatrix combining Exposure, Contrast, Warmth, Saturation, and Film LUT
    val cm = ColorMatrix()

    // Brightness / Exposure: -100 to 100 -> offset
    val expOffset = (edits.exposure + edits.brightness) * 1.5f
    // Contrast: -100 to 100 -> scale factor (0.5 to 1.5)
    val contrastScale = 1f + (edits.contrast / 100f) * 0.6f
    // Saturation: -100 to 100 -> 0 to 2
    val satScale = (1f + (edits.saturation / 100f)).coerceAtLeast(0f)

    val contrastMatrix = ColorMatrix(
      floatArrayOf(
        contrastScale, 0f, 0f, 0f, expOffset - (contrastScale - 1f) * 128f,
        0f, contrastScale, 0f, 0f, expOffset - (contrastScale - 1f) * 128f,
        0f, 0f, contrastScale, 0f, expOffset - (contrastScale - 1f) * 128f,
        0f, 0f, 0f, 1f, 0f
      )
    )
    cm.postConcat(contrastMatrix)

    val satMatrix = ColorMatrix().apply { setSaturation(satScale) }
    cm.postConcat(satMatrix)

    // Warmth
    if (edits.warmth != 0f) {
      val rScale = 1f + (edits.warmth / 200f).coerceIn(-0.3f, 0.4f)
      val bScale = 1f - (edits.warmth / 200f).coerceIn(-0.4f, 0.3f)
      val warmthMatrix = ColorMatrix(
        floatArrayOf(
          rScale, 0f, 0f, 0f, 0f,
          0f, 1f, 0f, 0f, 0f,
          0f, 0f, bScale, 0f, 0f,
          0f, 0f, 0f, 1f, 0f
        )
      )
      cm.postConcat(warmthMatrix)
    }

    // Film LUT Tint
    if (edits.filterId != "none") {
      val filmFilter = FilmFilterRepository.getFilterById(edits.filterId)
      val filterMatrix = FilterColorEngine.buildColorMatrix(filmFilter, edits.filterIntensity)
      val androidCm = ColorMatrix(filterMatrix.values)
      cm.postConcat(androidCm)
    }

    paint.colorFilter = ColorMatrixColorFilter(cm)
    canvas.drawBitmap(baseBitmap, 0f, 0f, paint)

    // 3. Halation Red Bloom on Highlights
    if (edits.halation > 0f) {
      drawHalationBloom(canvas, outWidth, outHeight, edits.halation)
    }

    // 4. Anamorphic Blue Streak Flare
    if (edits.anamorphicFlare) {
      drawAnamorphicStreak(canvas, outWidth, outHeight)
    }

    // 5. Vignette Overlay
    if (edits.vignette > 0f) {
      val vignettePaint = Paint(Paint.ANTI_ALIAS_FLAG)
      val radius = max(outWidth, outHeight) * 0.75f
      val alpha = (edits.vignette / 100f * 180).toInt().coerceIn(0, 220)
      val gradient = RadialGradient(
        outWidth / 2f,
        outHeight / 2f,
        radius,
        intArrayOf(0x00000000, 0x00000000, (alpha shl 24) or 0x000000),
        floatArrayOf(0f, 0.5f, 1f),
        Shader.TileMode.CLAMP
      )
      vignettePaint.shader = gradient
      canvas.drawRect(0f, 0f, outWidth.toFloat(), outHeight.toFloat(), vignettePaint)
    }

    // 6. Retro Date Stamp
    if (edits.dateStamp != DateStampStyle.OFF) {
      drawDateStamp(canvas, outWidth, outHeight, edits.dateStamp)
    }

    // 7. Vintage Film Frame Border (Polaroid, 35mm Sprockets, Slide Mount)
    if (edits.frameBorder != FilmFrameBorder.NONE) {
      return applyFilmFrameBorder(output, edits.frameBorder)
    }

    return output
  }

  private fun drawHalationBloom(canvas: Canvas, w: Int, h: Int, halationStrength: Float) {
    val bloomPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.argb((halationStrength / 100f * 65).toInt().coerceIn(10, 80), 255, 60, 30)
      strokeWidth = 2f
    }
    // Subtle red halo around highlight centers
    canvas.drawCircle(w * 0.5f, h * 0.45f, w * 0.35f, bloomPaint)
  }

  private fun drawAnamorphicStreak(canvas: Canvas, w: Int, h: Int) {
    val streakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.argb(120, 60, 180, 255)
      strokeWidth = (h * 0.008f).coerceAtLeast(3f)
    }
    val yCenter = h * 0.5f
    canvas.drawLine(0f, yCenter, w.toFloat(), yCenter, streakPaint)

    val softStreak = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.argb(45, 120, 210, 255)
      strokeWidth = (h * 0.025f).coerceAtLeast(8f)
    }
    canvas.drawLine(0f, yCenter, w.toFloat(), yCenter, softStreak)
  }

  private fun drawDateStamp(canvas: Canvas, w: Int, h: Int, style: DateStampStyle) {
    val date = Date()
    val text = when (style) {
      DateStampStyle.ORANGE_90S -> {
        val sdf = SimpleDateFormat("''yy MM dd", Locale.US)
        sdf.format(date)
      }
      DateStampStyle.RED_ANALOG -> {
        val sdf = SimpleDateFormat("MMM dd ''yy", Locale.US)
        sdf.format(date).uppercase(Locale.US)
      }
      DateStampStyle.GREEN_DIGITAL -> {
        val sdf = SimpleDateFormat("yyyy.MM.dd", Locale.US)
        sdf.format(date)
      }
      DateStampStyle.NEON_CYAN -> {
        val sdf = SimpleDateFormat("yy/MM/dd HH:mm", Locale.US)
        sdf.format(date)
      }
      DateStampStyle.OFF -> return
    }

    val (mainColor, glowColor) = when (style) {
      DateStampStyle.ORANGE_90S -> Pair(Color.rgb(255, 140, 0), Color.argb(140, 255, 80, 0))
      DateStampStyle.RED_ANALOG -> Pair(Color.rgb(255, 50, 50), Color.argb(140, 200, 0, 0))
      DateStampStyle.GREEN_DIGITAL -> Pair(Color.rgb(50, 255, 100), Color.argb(140, 0, 200, 50))
      DateStampStyle.NEON_CYAN -> Pair(Color.rgb(30, 240, 255), Color.argb(140, 0, 180, 255))
      DateStampStyle.OFF -> return
    }

    val textSize = (h * 0.032f).coerceIn(24f, 72f)

    val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = glowColor
      this.textSize = textSize
      typeface = Typeface.MONOSPACE
      this.style = Paint.Style.STROKE
      strokeWidth = textSize * 0.18f
    }

    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = mainColor
      this.textSize = textSize
      typeface = Typeface.MONOSPACE
      this.style = Paint.Style.FILL
      isFakeBoldText = true
    }

    val bounds = Rect()
    textPaint.getTextBounds(text, 0, text.length, bounds)

    val marginX = w * 0.06f
    val marginY = h * 0.05f
    val x = w - bounds.width() - marginX
    val y = h - marginY

    // Draw glow then crisp 7-segment digital text
    canvas.drawText(text, x, y, glowPaint)
    canvas.drawText(text, x, y, textPaint)
  }

  private fun applyFilmFrameBorder(source: Bitmap, border: FilmFrameBorder): Bitmap {
    val srcW = source.width
    val srcH = source.height

    return when (border) {
      FilmFrameBorder.POLAROID_WHITE -> {
        val sideBorder = (srcW * 0.06f).toInt()
        val topBorder = (srcH * 0.06f).toInt()
        val bottomBorder = (srcH * 0.22f).toInt() // Classic thick bottom polaroid chin

        val newW = srcW + (sideBorder * 2)
        val newH = srcH + topBorder + bottomBorder
        val framedBitmap = Bitmap.createBitmap(newW, newH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(framedBitmap)

        // Off-white polaroid paper
        val paperPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(248, 246, 240) }
        canvas.drawRect(0f, 0f, newW.toFloat(), newH.toFloat(), paperPaint)

        // Draw image in frame
        canvas.drawBitmap(source, sideBorder.toFloat(), topBorder.toFloat(), null)

        // Subtle bottom handwritten label area
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.rgb(180, 180, 180)
          textSize = (newH * 0.024f).coerceIn(18f, 40f)
          typeface = Typeface.SERIF
        }
        val dateStr = SimpleDateFormat("MMM yyyy", Locale.US).format(Date())
        canvas.drawText("SPECTRA • $dateStr", sideBorder.toFloat() + 10f, (newH - bottomBorder * 0.35f), labelPaint)

        framedBitmap
      }
      FilmFrameBorder.FILM_35MM_SPROCKET -> {
        val sprockH = (srcH * 0.12f).toInt()
        val newH = srcH + (sprockH * 2)
        val newW = srcW
        val framedBitmap = Bitmap.createBitmap(newW, newH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(framedBitmap)

        // Black film base with gold film rebate
        canvas.drawColor(Color.rgb(12, 12, 16))
        canvas.drawBitmap(source, 0f, sprockH.toFloat(), null)

        val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(220, 220, 220) }
        val goldTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.rgb(240, 180, 40)
          textSize = sprockH * 0.38f
          typeface = Typeface.MONOSPACE
          isFakeBoldText = true
        }

        // Draw sprocket holes along top and bottom
        val holeW = srcW * 0.035f
        val holeH = sprockH * 0.45f
        val step = srcW * 0.075f

        var x = step * 0.5f
        var frameNum = 24
        while (x < newW - holeW) {
          // Top sprocket hole
          val topRect = RectF(x, sprockH * 0.25f, x + holeW, sprockH * 0.25f + holeH)
          canvas.drawRoundRect(topRect, 6f, 6f, holePaint)

          // Bottom sprocket hole
          val btmY = newH - sprockH + (sprockH * 0.25f)
          val btmRect = RectF(x, btmY, x + holeW, btmY + holeH)
          canvas.drawRoundRect(btmRect, 6f, 6f, holePaint)

          x += step
        }

        // Rebate markings
        canvas.drawText("KODAK 400-TMY", srcW * 0.15f, sprockH * 0.85f, goldTextPaint)
        canvas.drawText("▶ 24A", srcW * 0.75f, newH - (sprockH * 0.3f), goldTextPaint)

        framedBitmap
      }
      FilmFrameBorder.CINEMA_BARS -> {
        // 2.39:1 Letterbox Bars on Top and Bottom
        val targetHeight = (srcW / 2.39f).toInt()
        if (srcH > targetHeight) {
          val copy = source.copy(Bitmap.Config.ARGB_8888, true)
          val canvas = Canvas(copy)
          val barH = (srcH - targetHeight) / 2
          val barPaint = Paint().apply { color = Color.BLACK }
          canvas.drawRect(0f, 0f, srcW.toFloat(), barH.toFloat(), barPaint)
          canvas.drawRect(0f, (srcH - barH).toFloat(), srcW.toFloat(), srcH.toFloat(), barPaint)
          copy
        } else {
          source
        }
      }
      FilmFrameBorder.VINTAGE_SLIDE -> {
        val borderPad = (srcW * 0.08f).toInt()
        val newW = srcW + borderPad * 2
        val newH = srcH + borderPad * 2
        val framedBitmap = Bitmap.createBitmap(newW, newH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(framedBitmap)
        canvas.drawColor(Color.rgb(235, 230, 220))
        canvas.drawBitmap(source, borderPad.toFloat(), borderPad.toFloat(), null)
        framedBitmap
      }
      FilmFrameBorder.NONE -> source
    }
  }

  private fun applyCropRatio(bitmap: Bitmap, cropRatio: String): Bitmap {
    val srcW = bitmap.width
    val srcH = bitmap.height

    val targetRatio = when (cropRatio) {
      "1:1" -> 1.0f
      "4:5" -> 4f / 5f
      "3:4" -> 3f / 4f
      "9:16" -> 9f / 16f
      "16:9" -> 16f / 9f
      "2.39:1" -> 2.39f
      else -> return bitmap
    }

    val currentRatio = srcW.toFloat() / srcH.toFloat()
    var cropW = srcW
    var cropH = srcH

    if (currentRatio > targetRatio) {
      cropW = (srcH * targetRatio).toInt()
    } else {
      cropH = (srcW / targetRatio).toInt()
    }

    val startX = (srcW - cropW) / 2
    val startY = (srcH - cropH) / 2

    return Bitmap.createBitmap(bitmap, startX, startY, cropW, cropH)
  }

  /**
   * Save a processed Bitmap into device MediaStore / Pictures directory
   */
  suspend fun saveBitmapToMediaStore(
    context: Context,
    bitmap: Bitmap,
    fileName: String = "SPECTRA_${System.currentTimeMillis()}.JPG"
  ): Uri? = withContext(Dispatchers.IO) {
    try {
      val contentValues = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
        put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/SpectraAI")
          put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
      }

      val resolver = context.contentResolver
      val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

      if (uri != null) {
        resolver.openOutputStream(uri)?.use { out ->
          bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          contentValues.clear()
          contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
          resolver.update(uri, contentValues, null, null)
        }
        return@withContext uri
      }

      // Fallback to internal storage
      val file = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), fileName)
      FileOutputStream(file).use { out ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
      }
      Uri.fromFile(file)
    } catch (e: Exception) {
      null
    }
  }

  /**
   * Blend two bitmaps for real Double Exposure photography
   */
  fun blendDoubleExposure(
    baseBitmap: Bitmap,
    overlayBitmap: Bitmap,
    blendMode: com.example.model.DoubleExposureBlendMode = com.example.model.DoubleExposureBlendMode.SCREEN,
    overlayAlpha: Float = 0.6f
  ): Bitmap {
    val targetW = baseBitmap.width
    val targetH = baseBitmap.height
    val result = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(result)

    // Draw base layer
    canvas.drawBitmap(baseBitmap, 0f, 0f, null)

    // Scale overlay layer to match base size
    val scaledOverlay = Bitmap.createScaledBitmap(overlayBitmap, targetW, targetH, true)

    val paint = Paint().apply {
      isAntiAlias = true
      alpha = (overlayAlpha * 255).toInt().coerceIn(0, 255)
      when (blendMode) {
        com.example.model.DoubleExposureBlendMode.SCREEN -> {
          xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SCREEN)
        }
        com.example.model.DoubleExposureBlendMode.LIGHTEN -> {
          xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.LIGHTEN)
        }
        com.example.model.DoubleExposureBlendMode.MULTIPLY -> {
          xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.MULTIPLY)
        }
        com.example.model.DoubleExposureBlendMode.OVERLAY -> {
          xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.OVERLAY)
        }
      }
    }

    canvas.drawBitmap(scaledOverlay, 0f, 0f, paint)
    return result
  }

  /**
   * Apply realistic analog light leaks & dust texture
   */
  fun applyLightLeaksAndDust(source: Bitmap, intensity: Float = 0.5f): Bitmap {
    val w = source.width
    val h = source.height
    val output = source.copy(Bitmap.Config.ARGB_8888, true)
    val canvas = Canvas(output)

    // 1. Organic Light Leak Gradient (Warm orange-red flash along edge)
    val leakPaint = Paint().apply {
      isAntiAlias = true
      shader = RadialGradient(
        w * 0.05f, h * 0.15f,
        w * 0.65f,
        intArrayOf(
          Color.argb((intensity * 180).toInt(), 255, 110, 40),
          Color.argb((intensity * 90).toInt(), 255, 40, 10),
          Color.TRANSPARENT
        ),
        floatArrayOf(0f, 0.45f, 1f),
        Shader.TileMode.CLAMP
      )
      xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SCREEN)
    }
    canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), leakPaint)

    // 2. Micro Dust / Hair artifacts simulation
    val dustPaint = Paint().apply {
      color = Color.WHITE
      alpha = (intensity * 120).toInt()
      strokeWidth = 2f
      style = Paint.Style.STROKE
    }
    val random = java.util.Random(1337)
    for (i in 0 until (w * h / 30000).coerceAtLeast(15)) {
      val x = random.nextFloat() * w
      val y = random.nextFloat() * h
      val len = 4f + random.nextFloat() * 12f
      val angle = random.nextFloat() * 360f
      val rad = Math.toRadians(angle.toDouble())
      canvas.drawLine(x, y, (x + len * Math.cos(rad)).toFloat(), (y + len * Math.sin(rad)).toFloat(), dustPaint)
    }

    return output
  }

  /**
   * Generate an authentic 35mm Contact Sheet / Proof Sheet of a roll
   */
  fun generateContactSheet(
    bitmaps: List<Bitmap>,
    rollTitle: String = "KODAK PORTRA 400 - ROLL #01",
    filmIso: Int = 400
  ): Bitmap {
    val sheetW = 2400
    val sheetH = 3200
    val sheet = Bitmap.createBitmap(sheetW, sheetH, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(sheet)

    // Matte darkroom black background
    canvas.drawColor(Color.parseColor("#121214"))

    val headerPaint = Paint().apply {
      color = Color.parseColor("#E0E0E0")
      textSize = 54f
      typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
      isAntiAlias = true
    }
    val subPaint = Paint().apply {
      color = Color.parseColor("#9E9E9E")
      textSize = 34f
      typeface = Typeface.MONOSPACE
      isAntiAlias = true
    }

    // Header title
    canvas.drawText("SPECTRA DARKROOM • $rollTitle", 80f, 110f, headerPaint)
    canvas.drawText("DATE: ${SimpleDateFormat("yyyy.MM.dd - HH:mm", Locale.US).format(Date())} | ISO $filmIso | C-41 DEV", 80f, 160f, subPaint)

    // 4 Columns x 6 Rows grid
    val cols = 4
    val rows = 6
    val gridStartX = 80f
    val gridStartY = 220f
    val cellW = (sheetW - 160f - (cols - 1) * 30f) / cols
    val cellH = (sheetH - 300f - (rows - 1) * 40f) / rows

    val borderPaint = Paint().apply {
      color = Color.parseColor("#222226")
      style = Paint.Style.STROKE
      strokeWidth = 3f
    }
    val frameNumPaint = Paint().apply {
      color = Color.parseColor("#EAB308") // Kodak gold frame numbers
      textSize = 24f
      typeface = Typeface.MONOSPACE
      isAntiAlias = true
    }

    var imgIdx = 0
    for (r in 0 until rows) {
      for (c in 0 until cols) {
        val x = gridStartX + c * (cellW + 30f)
        val y = gridStartY + r * (cellH + 40f)

        // Draw cell border
        canvas.drawRect(x, y, x + cellW, y + cellH, borderPaint)

        // Frame number text
        val frameNo = (r * cols + c) + 1
        canvas.drawText("► ${String.format("%02d", frameNo)}A", x + 10f, y + cellH + 28f, frameNumPaint)

        if (imgIdx < bitmaps.size) {
          val bmp = bitmaps[imgIdx]
          val srcRect = Rect(0, 0, bmp.width, bmp.height)
          val dstRect = RectF(x + 4f, y + 4f, x + cellW - 4f, y + cellH - 4f)
          canvas.drawBitmap(bmp, srcRect, dstRect, null)
          imgIdx++
        } else {
          // Placeholder empty frame box
          val emptyPaint = Paint().apply {
            color = Color.parseColor("#1C1C22")
            style = Paint.Style.FILL
          }
          canvas.drawRect(x + 4f, y + 4f, x + cellW - 4f, y + cellH - 4f, emptyPaint)
        }
      }
    }

    return sheet
  }

  /**
   * Export an authentic Polaroid card with customizable handwritten note
   */
  fun exportInstantPolaroidCard(
    photo: Bitmap,
    caption: String = "Summer Memories '26",
    location: String = "Golden Hour Studio"
  ): Bitmap {
    val cardW = 1600
    val cardH = 2000
    val polaroid = Bitmap.createBitmap(cardW, cardH, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(polaroid)

    // Warm ivory photo paper background
    canvas.drawColor(Color.parseColor("#F9F7F1"))

    // Draw subtle drop shadow / border
    val photoPad = 120f
    val photoW = cardW - (photoPad * 2)
    val photoH = photoW // square frame

    val srcRect = Rect(0, 0, photo.width, photo.height)
    val dstRect = RectF(photoPad, photoPad, photoPad + photoW, photoPad + photoH)

    // Black photo border inside polaroid
    val innerFramePaint = Paint().apply {
      color = Color.parseColor("#0F0F12")
      style = Paint.Style.FILL
    }
    canvas.drawRect(photoPad - 6f, photoPad - 6f, photoPad + photoW + 6f, photoPad + photoH + 6f, innerFramePaint)

    // Draw main photo
    canvas.drawBitmap(photo, srcRect, dstRect, null)

    // Handwritten-style bottom caption
    val textPaint = Paint().apply {
      color = Color.parseColor("#27272A")
      textSize = 58f
      typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
      isAntiAlias = true
    }
    val locPaint = Paint().apply {
      color = Color.parseColor("#71717A")
      textSize = 34f
      typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
      isAntiAlias = true
    }

    canvas.drawText(caption, photoPad + 20f, photoPad + photoH + 160f, textPaint)
    canvas.drawText("📍 $location", photoPad + 20f, photoPad + photoH + 240f, locPaint)

    return polaroid
  }
}

