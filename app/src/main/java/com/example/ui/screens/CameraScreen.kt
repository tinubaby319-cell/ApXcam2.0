package com.example.ui.screens

import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BurstMode
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.FlashAuto
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.model.AspectRatio
import com.example.model.CameraLens
import com.example.model.CameraMode
import com.example.model.DateStampStyle
import com.example.model.FilmFilterRepository
import com.example.model.FilmFrameBorder
import com.example.model.FlashMode
import com.example.model.MediaItem
import com.example.ui.components.AiFramingOverlayView
import com.example.ui.components.AnalogRollViewfinderBar
import com.example.ui.components.AudioLevelMeterView
import com.example.ui.components.DarkroomDevelopingDialog
import com.example.ui.components.DocumentScanOverlayView
import com.example.ui.components.FilmFilterChipItem
import com.example.ui.components.GoldenHourRadarBottomSheet
import com.example.ui.components.GridOverlayView
import com.example.ui.components.PoseGuideOverlay
import com.example.ui.components.RgbHistogramView
import com.example.ui.components.SunTrackerBottomSheet
import com.example.ui.theme.AiCyan
import com.example.ui.theme.AlertBadgeBg
import com.example.ui.theme.AlertBadgeText
import com.example.ui.theme.HighDensityOnPrimaryContainer
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensitySurfaceVariant
import com.example.viewmodel.AppScreen
import com.example.viewmodel.CameraUiState
import com.example.viewmodel.MainViewModel

@Composable
fun CameraScreen(
  viewModel: MainViewModel,
  uiState: CameraUiState,
  latestMedia: MediaItem?,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFF0D0D11))
  ) {
    // 1. Camera Viewfinder with Live Aspect Ratio
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .padding(bottom = 140.dp, top = 56.dp),
      contentAlignment = Alignment.Center
    ) {
      val ratioFloat = when (uiState.aspectRatio) {
        AspectRatio.RATIO_3_4 -> 3f / 4f
        AspectRatio.RATIO_16_9 -> 9f / 16f
        AspectRatio.RATIO_1_1 -> 1f
        AspectRatio.RATIO_CINEMA_239 -> 2.39f
        AspectRatio.RATIO_FULL -> maxWidth / maxHeight
      }

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(if (uiState.aspectRatio == AspectRatio.RATIO_CINEMA_239) 2.39f else ratioFloat)
          .clip(RoundedCornerShape(18.dp))
          .background(Color(0xFF16161E))
          .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(18.dp))
      ) {
        // Real Hardware CameraX Live Surface
        AndroidView(
          factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
              scaleType = PreviewView.ScaleType.FILL_CENTER
            }
            previewViewRef = previewView
            viewModel.bindCameraPreview(lifecycleOwner, previewView)
            previewView
          },
          update = { pView ->
            previewViewRef = pView
          },
          modifier = Modifier.fillMaxSize()
        )

        // Touch & Tap to Focus gesture layer
        Box(
          modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
              detectTapGestures { offset ->
                previewViewRef?.let { pView ->
                  val factory = pView.meteringPointFactory
                  viewModel.tapToFocus(factory, offset.x, offset.y, offset)
                }
              }
            }
        )

        // Live Filter Tint Overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
          if (!uiState.isComparingFilter) {
            if (uiState.selectedFilter.isMonochrome) {
              drawRect(
                color = Color.Gray.copy(alpha = 0.35f * uiState.filterIntensity),
                size = size,
                blendMode = BlendMode.Saturation
              )
            }
            drawRect(
              color = uiState.selectedFilter.accentColor.copy(alpha = 0.18f * uiState.filterIntensity),
              size = size
            )
          }
        }

        // Live Grid & Real Sensor Horizon Level overlay
        GridOverlayView(
          gridType = uiState.proSettings.gridType,
          horizonAngle = if (uiState.proSettings.isLevelGaugeEnabled) uiState.sensorRollAngle else uiState.aiAnalysis.horizonAngle
        )

        // Real Live Pose Guide Silhouette Overlay
        PoseGuideOverlay(poseGuide = uiState.poseGuide)

        // AI Framing & Target Reticle
        if (uiState.currentMode != CameraMode.DOC_SCAN) {
          AiFramingOverlayView(
            aiResult = uiState.aiAnalysis,
            isAssistantActive = uiState.isAiAssistantEnabled && uiState.currentMode != CameraMode.PRO
          )
        } else {
          DocumentScanOverlayView()
        }

        // Tap to Focus Reticle Box with scale pulse animation
        uiState.focusTapPoint?.let { focusPoint ->
          val scale = remember { Animatable(1.5f) }
          LaunchedEffect(focusPoint) {
            scale.snapTo(1.5f)
            scale.animateTo(1.0f, animationSpec = tween(220))
          }

          Box(
            modifier = Modifier
              .offset { IntOffset((focusPoint.x - 30.dp.toPx()).toInt(), (focusPoint.y - 30.dp.toPx()).toInt()) }
              .size(60.dp)
              .border(1.5.dp, Color(0xFFFBBF24), RoundedCornerShape(8.dp))
          ) {
            Box(
              modifier = Modifier
                .align(Alignment.Center)
                .size(4.dp)
                .background(Color(0xFFFBBF24), CircleShape)
            )
          }
        }

        // Live Date Stamp Preview (Bottom Right of Viewfinder)
        if (uiState.dateStampStyle != DateStampStyle.OFF) {
          Box(
            modifier = Modifier
              .align(Alignment.BottomEnd)
              .padding(12.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(Color.Black.copy(alpha = 0.6f))
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Text(
              text = uiState.dateStampStyle.patternExample,
              style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
              color = Color(0xFFFF9500),
              fontWeight = FontWeight.Bold
            )
          }
        }

        // Live Histogram overlay (Top Right of viewfinder)
        if (uiState.proSettings.isHistogramVisible && uiState.currentMode == CameraMode.PRO) {
          Box(
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(10.dp)
          ) {
            RgbHistogramView(histogram = uiState.realHistogram)
          }
        }

        // Active Recipe Badge
        if (uiState.activeRecipe != null) {
          Box(
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(12.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(Color.Black.copy(alpha = 0.7f))
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Text(
              text = "RECIPE: ${uiState.activeRecipe.name.uppercase()}",
              style = MaterialTheme.typography.labelSmall,
              color = AiCyan,
              fontWeight = FontWeight.Bold
            )
          }
        }

        // Compare Filter indicator
        if (uiState.isComparingFilter) {
          Box(
            modifier = Modifier
              .align(Alignment.Center)
              .clip(RoundedCornerShape(12.dp))
              .background(Color.Black.copy(alpha = 0.8f))
              .padding(horizontal = 14.dp, vertical = 6.dp)
          ) {
            Text(
              text = "ORIGINAL SENSOR PREVIEW",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }
    }

    // 2. Top Telemetry Bar & Sun Tracker Shortcut
    Column(
      modifier = Modifier
        .align(Alignment.TopCenter)
        .fillMaxWidth()
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(56.dp)
          .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        // Flash Selector
        IconButton(
          onClick = { viewModel.cycleFlash() },
          modifier = Modifier.testTag("button_flash")
        ) {
          val icon = when (uiState.flashMode) {
            FlashMode.AUTO -> Icons.Default.FlashAuto
            FlashMode.ON, FlashMode.TORCH -> Icons.Default.FlashOn
            FlashMode.OFF -> Icons.Default.FlashOff
          }
          Icon(
            imageVector = icon,
            contentDescription = "Flash",
            tint = if (uiState.flashMode != FlashMode.OFF) HighDensityPrimaryContainer else Color.White
          )
        }

        // Aspect Ratio Selector
        Box(
          modifier = Modifier
            .testTag("button_aspect_ratio")
            .clip(RoundedCornerShape(20))
            .background(HighDensitySurfaceVariant.copy(alpha = 0.25f))
            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(20))
            .clickable {
              val ratios = AspectRatio.entries.toTypedArray()
              val next = ratios[(ratios.indexOf(uiState.aspectRatio) + 1) % ratios.size]
              viewModel.setAspectRatio(next)
            }
            .padding(horizontal = 9.dp, vertical = 5.dp)
        ) {
          Text(
            text = uiState.aspectRatio.displayName,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold
          )
        }

        // Retro Date Stamp Quick Toggle
        Box(
          modifier = Modifier
            .testTag("button_date_stamp")
            .clip(RoundedCornerShape(20))
            .background(if (uiState.dateStampStyle != DateStampStyle.OFF) Color(0xFFFF9500).copy(alpha = 0.25f) else HighDensitySurfaceVariant.copy(alpha = 0.25f))
            .border(1.dp, if (uiState.dateStampStyle != DateStampStyle.OFF) Color(0xFFFF9500) else Color.White.copy(alpha = 0.2f), RoundedCornerShape(20))
            .clickable { viewModel.cycleDateStamp() }
            .padding(horizontal = 8.dp, vertical = 5.dp)
        ) {
          Text(
            text = if (uiState.dateStampStyle != DateStampStyle.OFF) "STAMP '26" else "STAMP OFF",
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
            color = if (uiState.dateStampStyle != DateStampStyle.OFF) Color(0xFFFFB340) else Color.White,
            fontWeight = FontWeight.Bold
          )
        }

        // Golden Hour Sun Tracker & Radar Pill
        Box(
          modifier = Modifier
            .testTag("button_sun_tracker")
            .clip(RoundedCornerShape(20))
            .background(Color(uiState.sunTracker.currentPhase.badgeColorHex).copy(alpha = 0.25f))
            .border(1.dp, Color(uiState.sunTracker.currentPhase.badgeColorHex).copy(alpha = 0.6f), RoundedCornerShape(20))
            .clickable { viewModel.setShowGoldenHourRadar(true) }
            .padding(horizontal = 8.dp, vertical = 5.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(
              imageVector = Icons.Default.WbSunny,
              contentDescription = null,
              tint = Color(uiState.sunTracker.currentPhase.badgeColorHex),
              modifier = Modifier.size(13.dp)
            )
            Text(
              text = if (uiState.sunTracker.currentPhase.name.contains("GOLDEN")) "RADAR" else "SUN",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
              fontWeight = FontWeight.Bold
            )
          }
        }

        // Voice Shutter Mic Quick Toggle
        Box(
          modifier = Modifier
            .testTag("button_voice_shutter")
            .clip(RoundedCornerShape(20))
            .background(if (uiState.isVoiceShutterActive) AiCyan.copy(alpha = 0.3f) else HighDensitySurfaceVariant.copy(alpha = 0.25f))
            .border(1.dp, if (uiState.isVoiceShutterActive) AiCyan else Color.White.copy(alpha = 0.2f), RoundedCornerShape(20))
            .clickable { viewModel.toggleVoiceShutter() }
            .padding(horizontal = 7.dp, vertical = 5.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = "Voice Shutter",
              tint = if (uiState.isVoiceShutterActive) AiCyan else Color.White,
              modifier = Modifier.size(13.dp)
            )
            Text(
              text = if (uiState.isVoiceShutterActive) "VOICE ON" else "VOICE",
              style = MaterialTheme.typography.labelSmall,
              color = if (uiState.isVoiceShutterActive) AiCyan else Color.White,
              fontWeight = FontWeight.Bold
            )
          }
        }

        // AI Pose Guide Quick Selector
        Box(
          modifier = Modifier
            .testTag("button_pose_guide")
            .clip(RoundedCornerShape(20))
            .background(if (uiState.poseGuide != com.example.model.PoseGuide.NONE) Color(0xFF8B5CF6).copy(alpha = 0.35f) else HighDensitySurfaceVariant.copy(alpha = 0.25f))
            .border(1.dp, if (uiState.poseGuide != com.example.model.PoseGuide.NONE) Color(0xFFA78BFA) else Color.White.copy(alpha = 0.2f), RoundedCornerShape(20))
            .clickable {
              val guides = com.example.model.PoseGuide.entries.toTypedArray()
              val nextIdx = (guides.indexOf(uiState.poseGuide) + 1) % guides.size
              viewModel.setPoseGuide(guides[nextIdx])
            }
            .padding(horizontal = 7.dp, vertical = 5.dp)
        ) {
          Text(
            text = if (uiState.poseGuide != com.example.model.PoseGuide.NONE) uiState.poseGuide.title else "POSE",
            style = MaterialTheme.typography.labelSmall,
            color = if (uiState.poseGuide != com.example.model.PoseGuide.NONE) Color(0xFFDDD6FE) else Color.White,
            fontWeight = FontWeight.Bold
          )
        }

        // AI Assistant Toggle
        Box(
          modifier = Modifier
            .testTag("button_ai_toggle")
            .clip(RoundedCornerShape(20))
            .background(if (uiState.isAiAssistantEnabled) HighDensityPrimaryContainer else HighDensitySurfaceVariant.copy(alpha = 0.25f))
            .clickable { viewModel.toggleAiAssistant() }
            .padding(horizontal = 8.dp, vertical = 5.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = "AI Assistant",
              tint = if (uiState.isAiAssistantEnabled) HighDensityOnPrimaryContainer else Color.White,
              modifier = Modifier.size(13.dp)
            )
            Text(
              text = if (uiState.isAiAssistantEnabled) "AI" else "OFF",
              style = MaterialTheme.typography.labelSmall,
              color = if (uiState.isAiAssistantEnabled) HighDensityOnPrimaryContainer else Color.White
            )
          }
        }

        // Settings Navigation
        IconButton(
          onClick = { viewModel.navigateTo(AppScreen.SETTINGS) },
          modifier = Modifier.testTag("button_settings")
        ) {
          Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings", tint = Color.White)
        }
      }
    }

    // 3. Disposable Film Roll Winder Overlay (If in DISPOSABLE mode)
    if (uiState.currentMode == CameraMode.DISPOSABLE) {
      AnalogRollViewfinderBar(
        roll = uiState.activeFilmRoll,
        isWinding = uiState.isWindingRoll,
        onWind = { viewModel.windFilmRoll() },
        onDevelop = { viewModel.developFilmRoll() },
        modifier = Modifier
          .align(Alignment.TopCenter)
          .padding(top = 64.dp)
      )
    }

    // 4. Floating Lens Selector (0.5x, 1x, 2x, 3x)
    Row(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = 220.dp)
        .clip(RoundedCornerShape(30))
        .background(Color.Black.copy(alpha = 0.6f))
        .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(30))
        .padding(horizontal = 4.dp, vertical = 3.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      uiState.deviceCapabilities.availableLenses.forEach { lens ->
        val isSelected = uiState.selectedLens == lens
        Box(
          modifier = Modifier
            .testTag("lens_button_${lens.label}")
            .size(36.dp)
            .clip(CircleShape)
            .background(if (isSelected) HighDensityPrimaryContainer else Color.Transparent)
            .clickable { viewModel.selectLens(lens) },
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = lens.label,
            style = MaterialTheme.typography.labelSmall.copy(
              fontSize = 11.sp,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (isSelected) HighDensityOnPrimaryContainer else Color.White
          )
        }
      }
    }

    // 5. Pro Mode Sliders (ISO, EV, WB) if in PRO mode
    if (uiState.currentMode == CameraMode.PRO) {
      Box(
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .padding(bottom = 265.dp, start = 16.dp, end = 16.dp)
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(Color(0xEE161620))
          .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
          .padding(horizontal = 12.dp, vertical = 6.dp)
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "EV: ${String.format("%.1f", uiState.proSettings.ev)}",
              style = MaterialTheme.typography.labelSmall,
              color = HighDensityPrimaryContainer
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = "GRID",
                modifier = Modifier
                  .clickable { viewModel.cycleGrid() }
                  .clip(RoundedCornerShape(4.dp))
                  .background(Color.White.copy(alpha = 0.15f))
                  .padding(horizontal = 6.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White
              )
              Text(
                text = "HIST",
                modifier = Modifier
                  .clickable { viewModel.toggleHistogram() }
                  .clip(RoundedCornerShape(4.dp))
                  .background(if (uiState.proSettings.isHistogramVisible) HighDensityPrimaryContainer else Color.White.copy(alpha = 0.15f))
                  .padding(horizontal = 6.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelSmall,
                color = if (uiState.proSettings.isHistogramVisible) HighDensityOnPrimaryContainer else Color.White
              )
              Text(
                text = "ZEBRA",
                modifier = Modifier
                  .clickable { viewModel.toggleZebra() }
                  .clip(RoundedCornerShape(4.dp))
                  .background(if (uiState.proSettings.isZebraEnabled) HighDensityPrimaryContainer else Color.White.copy(alpha = 0.15f))
                  .padding(horizontal = 6.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelSmall,
                color = if (uiState.proSettings.isZebraEnabled) HighDensityOnPrimaryContainer else Color.White
              )
            }
          }
          Slider(
            value = uiState.proSettings.ev,
            onValueChange = { viewModel.updateProEv(it) },
            valueRange = -2.0f..2.0f,
            steps = 8,
            colors = SliderDefaults.colors(
              thumbColor = HighDensityPrimary,
              activeTrackColor = HighDensityPrimaryContainer
            ),
            modifier = Modifier.height(24.dp)
          )
        }
      }
    }

    // 6. Film Presets Carousel
    if (uiState.currentMode != CameraMode.DOC_SCAN) {
      LazyRow(
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .padding(bottom = 160.dp)
          .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp)
      ) {
        items(FilmFilterRepository.ALL_FILTERS) { filter ->
          val isSelected = uiState.selectedFilter.id == filter.id
          FilmFilterChipItem(
            filter = filter,
            isSelected = isSelected,
            onSelect = { viewModel.selectFilter(filter) },
            onHoldCompare = { viewModel.setComparingFilter(it) }
          )
        }
      }
    }

    // 7. Camera Modes Horizontal Picker
    LazyRow(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = 98.dp)
        .fillMaxWidth(),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
      contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 24.dp)
    ) {
      items(CameraMode.entries.toTypedArray()) { mode ->
        val isSelected = uiState.currentMode == mode
        Text(
          text = mode.title,
          modifier = Modifier
            .testTag("mode_${mode.name.lowercase()}")
            .clickable { viewModel.setMode(mode) }
            .padding(horizontal = 9.dp, vertical = 4.dp),
          style = MaterialTheme.typography.labelMedium.copy(
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            letterSpacing = 0.8.sp
          ),
          color = if (isSelected) HighDensityPrimaryContainer else Color.White.copy(alpha = 0.55f)
        )
      }
    }

    // 8. Bottom Shutter Dock & Quick Burst Button
    Row(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .height(96.dp)
        .padding(horizontal = 20.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Gallery Thumbnail Shortcut
      Box(
        modifier = Modifier
          .testTag("gallery_thumbnail_button")
          .size(52.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(Color(0xFF22222E))
          .border(1.5.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
          .clickable { viewModel.navigateTo(AppScreen.GALLERY) },
        contentAlignment = Alignment.Center
      ) {
        if (latestMedia != null) {
          if (latestMedia.uri != null) {
            AsyncImage(
              model = latestMedia.uri,
              contentDescription = "Latest Photo",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize()
            )
          } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
              drawRect(
                brush = Brush.linearGradient(
                  listOf(HighDensityPrimary, Color(0xFFEADDFF))
                )
              )
            }
          }
          if (latestMedia.isVideo) {
            Icon(
              imageVector = Icons.Default.Videocam,
              contentDescription = "Video",
              tint = Color.White,
              modifier = Modifier.size(20.dp)
            )
          }
        } else {
          Icon(
            imageVector = Icons.Default.QueryStats,
            contentDescription = "Gallery",
            tint = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.size(24.dp)
          )
        }
      }

      // Shutter Trigger & Burst Quick Action Row
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        // AI Smart Burst 5-Shot Trigger
        IconButton(
          onClick = { viewModel.triggerSmartBurst() },
          modifier = Modifier
            .testTag("button_burst")
            .size(44.dp)
            .clip(CircleShape)
            .background(if (uiState.isBurstShooting) AlertBadgeBg else Color(0xFF22222E))
            .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
        ) {
          Icon(
            imageVector = Icons.Default.BurstMode,
            contentDescription = "AI Burst Shot",
            tint = if (uiState.isBurstShooting) AlertBadgeText else Color.White,
            modifier = Modifier.size(22.dp)
          )
        }

        // Shutter / Record Trigger
        Box(
          modifier = Modifier
            .testTag("shutter_button")
            .size(76.dp)
            .clip(CircleShape)
            .border(4.dp, Color.White, CircleShape)
            .padding(6.dp)
            .clip(CircleShape)
            .background(
              if (uiState.isRecordingVideo) AlertBadgeBg
              else if (uiState.currentMode == CameraMode.VIDEO) Color(0xFFE11D48)
              else Color.White
            )
            .clickable { viewModel.triggerShutter() },
          contentAlignment = Alignment.Center
        ) {
          if (uiState.isRecordingVideo) {
            Box(
              modifier = Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(AlertBadgeText)
            )
          } else if (uiState.isTimerCountingDown) {
            Text(
              text = "${uiState.countdownRemaining}",
              style = MaterialTheme.typography.titleLarge,
              color = Color.Black,
              fontWeight = FontWeight.Bold
            )
          } else if (uiState.isBurstShooting) {
            Text(
              text = "${uiState.burstShotCount}",
              style = MaterialTheme.typography.titleMedium,
              color = Color.Black,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }

      // Front / Back Lens Switcher
      IconButton(
        onClick = { viewModel.toggleCameraFacing() },
        modifier = Modifier
          .testTag("camera_switch_button")
          .size(52.dp)
          .clip(CircleShape)
          .background(Color(0xFF22222E))
          .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
      ) {
        Icon(
          imageVector = Icons.Default.Cameraswitch,
          contentDescription = "Switch Camera",
          tint = Color.White,
          modifier = Modifier.size(24.dp)
        )
      }
    }

    // Video Recording Telemetry overlay
    if (uiState.isRecordingVideo) {
      Row(
        modifier = Modifier
          .align(Alignment.TopCenter)
          .padding(top = 64.dp)
          .clip(RoundedCornerShape(20.dp))
          .background(Color.Black.copy(alpha = 0.85f))
          .border(1.dp, AlertBadgeBg, RoundedCornerShape(20.dp))
          .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(AlertBadgeText)
        )
        val mins = uiState.videoRecordingSeconds / 60
        val secs = uiState.videoRecordingSeconds % 60
        Text(
          text = String.format("%02d:%02d", mins, secs),
          style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
          color = Color.White,
          fontWeight = FontWeight.Bold
        )
        AudioLevelMeterView(dbLevel = uiState.videoSettings.audioMeterDb)
      }
    }

    // Capture Flash White Pulse
    AnimatedVisibility(
      visible = uiState.isCaptureFlashVisible,
      enter = fadeIn(),
      exit = fadeOut()
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.White)
      )
    }

    // Golden Hour Sun Tracker Bottom Sheet
    if (uiState.showSunTrackerSheet) {
      SunTrackerBottomSheet(
        sunInfo = uiState.sunTracker,
        viewModel = viewModel,
        onDismiss = { viewModel.toggleSunTrackerSheet(false) }
      )
    }

    // Golden Hour Weather & Atmosphere Radar Bottom Sheet
    if (uiState.showGoldenHourRadarSheet) {
      GoldenHourRadarBottomSheet(
        sunInfo = uiState.sunTracker,
        viewModel = viewModel,
        onDismiss = { viewModel.setShowGoldenHourRadar(false) }
      )
    }

    // Voice Command Status Toast Overlay
    if (uiState.isVoiceShutterActive) {
      Box(
        modifier = Modifier
          .align(Alignment.TopCenter)
          .padding(top = 116.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(Color.Black.copy(alpha = 0.85f))
          .border(1.dp, AiCyan, RoundedCornerShape(16.dp))
          .padding(horizontal = 12.dp, vertical = 6.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = AiCyan, modifier = Modifier.size(14.dp))
          Text(
            text = uiState.lastVoiceCommand?.let { "Triggered: \"$it\"" } ?: "Listening for \"Cheese\" / \"Snap\"",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold
          )
        }
      }
    }

    // Darkroom Lab Developing Dialog
    DarkroomDevelopingDialog(isVisible = uiState.isDevelopingDarkroom)
  }
}
