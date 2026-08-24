package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AiAnalysisResult
import com.example.model.FilmFilter
import com.example.model.GridType
import com.example.ui.theme.AiCyan
import com.example.ui.theme.AiPurple
import com.example.ui.theme.AlertBadgeBg
import com.example.ui.theme.AlertBadgeText
import com.example.ui.theme.GoldenRatioYellow
import com.example.ui.theme.HighDensityBackground
import com.example.ui.theme.HighDensityOnPrimaryContainer
import com.example.ui.theme.HighDensityOnSurfaceVariant
import com.example.ui.theme.HighDensityOutline
import com.example.ui.theme.HighDensityOutlineVariant
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensitySurface
import com.example.ui.theme.HighDensitySurfaceVariant
import com.example.ui.theme.SuccessBadgeBg
import com.example.ui.theme.SuccessBadgeText
import com.example.viewmodel.AppScreen

@Composable
fun HighDensityMetricCard(
  title: String,
  value: String,
  modifier: Modifier = Modifier,
  valueColor: Color = HighDensityPrimary
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .background(Color.White)
      .border(1.dp, HighDensityOutlineVariant, RoundedCornerShape(16.dp))
      .padding(horizontal = 12.dp, vertical = 8.dp)
  ) {
    Column {
      Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = HighDensityOnSurfaceVariant,
        letterSpacing = 0.8.sp
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium.copy(
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Bold
        ),
        color = valueColor
      )
    }
  }
}

@Composable
fun HighDensityStatusBadge(
  text: String,
  isSuccess: Boolean = true,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(50))
      .background(if (isSuccess) SuccessBadgeBg else AlertBadgeBg)
      .padding(horizontal = 8.dp, vertical = 3.dp)
  ) {
    Text(
      text = text.uppercase(),
      style = MaterialTheme.typography.labelSmall,
      color = if (isSuccess) SuccessBadgeText else AlertBadgeText,
      fontWeight = FontWeight.Bold
    )
  }
}

@Composable
fun FilmFilterChipItem(
  filter: FilmFilter,
  isSelected: Boolean,
  onSelect: () -> Unit,
  onHoldCompare: (Boolean) -> Unit,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .testTag("filter_chip_${filter.id}")
      .clip(RoundedCornerShape(14.dp))
      .background(if (isSelected) HighDensityPrimaryContainer else HighDensitySurface)
      .border(
        width = if (isSelected) 2.dp else 1.dp,
        color = if (isSelected) HighDensityPrimary else HighDensityOutlineVariant,
        shape = RoundedCornerShape(14.dp)
      )
      .pointerInput(filter.id) {
        detectTapGestures(
          onPress = {
            onHoldCompare(true)
            tryAwaitRelease()
            onHoldCompare(false)
          },
          onTap = { onSelect() }
        )
      }
      .padding(horizontal = 10.dp, vertical = 6.dp)
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Box(
        modifier = Modifier
          .size(10.dp)
          .clip(CircleShape)
          .background(filter.accentColor)
          .border(0.5.dp, Color.Black.copy(alpha = 0.3f), CircleShape)
      )
      Column {
        Text(
          text = filter.name,
          style = MaterialTheme.typography.labelMedium,
          color = if (isSelected) HighDensityOnPrimaryContainer else MaterialTheme.colorScheme.onSurface,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = filter.subtitle,
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
          color = if (isSelected) HighDensityOnPrimaryContainer.copy(alpha = 0.8f) else HighDensityOnSurfaceVariant
        )
      }
    }
  }
}

@Composable
fun AiFramingOverlayView(
  aiResult: AiAnalysisResult,
  isAssistantActive: Boolean,
  modifier: Modifier = Modifier
) {
  if (!isAssistantActive) return

  Box(modifier = modifier.fillMaxSize()) {
    // Dynamic Bounding target with cyan-purple glow
    Canvas(modifier = Modifier.fillMaxSize()) {
      val canvasWidth = size.width
      val canvasHeight = size.height
      val targetCenter = Offset(
        x = aiResult.targetOffset.x * canvasWidth,
        y = aiResult.targetOffset.y * canvasHeight
      )
      val boxWidth = canvasWidth * 0.44f
      val boxHeight = canvasHeight * 0.38f

      val rectTopLeft = Offset(
        x = targetCenter.x - boxWidth / 2f,
        y = targetCenter.y - boxHeight / 2f
      )

      val brush = Brush.linearGradient(
        colors = listOf(AiCyan, AiPurple),
        start = rectTopLeft,
        end = Offset(rectTopLeft.x + boxWidth, rectTopLeft.y + boxHeight)
      )

      // Auto-framing rectangle
      drawRoundRect(
        brush = brush,
        topLeft = rectTopLeft,
        size = Size(boxWidth, boxHeight),
        cornerRadius = CornerRadius(24f, 24f),
        style = Stroke(width = 3.5f)
      )

      // Center target reticle
      drawCircle(
        color = AiCyan,
        radius = 8f,
        center = targetCenter
      )
      drawCircle(
        color = AiPurple,
        radius = 24f,
        center = targetCenter,
        style = Stroke(width = 2f)
      )
    }

    // Floating Coach Tip Card
    Box(
      modifier = Modifier
        .align(Alignment.TopCenter)
        .padding(top = 16.dp, start = 16.dp, end = 16.dp)
        .clip(RoundedCornerShape(20.dp))
        .background(Color(0xDD1B1B22))
        .border(1.dp, Brush.horizontalGradient(listOf(AiCyan, AiPurple)), RoundedCornerShape(20.dp))
        .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Icon(
          imageVector = Icons.Default.AutoAwesome,
          contentDescription = "AI Coach",
          tint = AiCyan,
          modifier = Modifier.size(18.dp)
        )
        Column {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Text(
              text = "SCORE ${aiResult.compositionScore}",
              style = MaterialTheme.typography.labelSmall,
              color = AiCyan,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = "• ${aiResult.sceneType.displayName.uppercase()}",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.8f)
            )
          }
          Text(
            text = aiResult.framingTip,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White,
            fontWeight = FontWeight.Medium
          )
        }
      }
    }
  }
}

@Composable
fun GridOverlayView(
  gridType: GridType,
  horizonAngle: Float,
  modifier: Modifier = Modifier
) {
  if (gridType == GridType.OFF) return

  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    val gridColor = Color.White.copy(alpha = 0.28f)

    when (gridType) {
      GridType.RULE_OF_THIRDS -> {
        // Vertical lines
        drawLine(gridColor, Offset(w / 3f, 0f), Offset(w / 3f, h), strokeWidth = 1.2f)
        drawLine(gridColor, Offset(2 * w / 3f, 0f), Offset(2 * w / 3f, h), strokeWidth = 1.2f)
        // Horizontal lines
        drawLine(gridColor, Offset(0f, h / 3f), Offset(w, h / 3f), strokeWidth = 1.2f)
        drawLine(gridColor, Offset(0f, 2 * h / 3f), Offset(w, 2 * h / 3f), strokeWidth = 1.2f)
      }
      GridType.SQUARE_4X4 -> {
        for (i in 1..3) {
          drawLine(gridColor, Offset(i * w / 4f, 0f), Offset(i * w / 4f, h), strokeWidth = 1.2f)
          drawLine(gridColor, Offset(0f, i * h / 4f), Offset(w, i * h / 4f), strokeWidth = 1.2f)
        }
      }
      GridType.GOLDEN_RATIO -> {
        val phi = 0.618f
        val x1 = w * (1f - phi)
        val x2 = w * phi
        val y1 = h * (1f - phi)
        val y2 = h * phi

        drawLine(gridColor, Offset(x1, 0f), Offset(x1, h), strokeWidth = 1.2f)
        drawLine(gridColor, Offset(x2, 0f), Offset(x2, h), strokeWidth = 1.2f)
        drawLine(gridColor, Offset(0f, y1), Offset(w, y1), strokeWidth = 1.2f)
        drawLine(gridColor, Offset(0f, y2), Offset(w, y2), strokeWidth = 1.2f)

        // Center crosshair
        drawCircle(GoldenRatioYellow.copy(alpha = 0.6f), 4f, Offset(x1, y1))
        drawCircle(GoldenRatioYellow.copy(alpha = 0.6f), 4f, Offset(x2, y1))
        drawCircle(GoldenRatioYellow.copy(alpha = 0.6f), 4f, Offset(x1, y2))
        drawCircle(GoldenRatioYellow.copy(alpha = 0.6f), 4f, Offset(x2, y2))
      }
      GridType.OFF -> {}
    }

    // Horizon Level Indicator Line in the center
    val centerY = h / 2f
    val centerX = w / 2f
    val lineHalfLen = w * 0.15f
    val isLevel = kotlin.math.abs(horizonAngle) < 0.6f
    val levelColor = if (isLevel) SuccessBadgeBg else AlertBadgeBg

    val rad = Math.toRadians(horizonAngle.toDouble())
    val dx = (lineHalfLen * Math.cos(rad)).toFloat()
    val dy = (lineHalfLen * Math.sin(rad)).toFloat()

    drawLine(
      color = levelColor.copy(alpha = 0.85f),
      start = Offset(centerX - dx, centerY - dy),
      end = Offset(centerX + dx, centerY + dy),
      strokeWidth = 2.5f
    )
    drawCircle(
      color = if (isLevel) SuccessBadgeText else AlertBadgeText,
      radius = 4f,
      center = Offset(centerX, centerY)
    )
  }
}

@Composable
fun RgbHistogramView(
  histogram: FloatArray = FloatArray(32) { 0.5f },
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .size(width = 96.dp, height = 48.dp)
      .clip(RoundedCornerShape(8.dp))
      .background(Color.Black.copy(alpha = 0.65f))
      .border(0.8.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
      .padding(4.dp)
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      val step = w / histogram.size.toFloat()

      val path = Path()
      path.moveTo(0f, h)
      histogram.forEachIndexed { i, value ->
        val x = i * step
        val y = h - (value * h * 0.9f)
        path.lineTo(x, y.coerceIn(2f, h))
      }
      path.lineTo(w, h)
      path.close()

      drawPath(path, color = Color.White.copy(alpha = 0.55f))
    }
  }
}

@Composable
fun AudioLevelMeterView(
  dbLevel: Float,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(6.dp))
      .background(Color.Black.copy(alpha = 0.7f))
      .padding(horizontal = 6.dp, vertical = 3.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp)
  ) {
    Text(
      text = "MIC",
      style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
      color = Color.White.copy(alpha = 0.7f),
      fontWeight = FontWeight.Bold
    )
    Row(
      horizontalArrangement = Arrangement.spacedBy(2.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      val bars = 8
      val activeBars = ((dbLevel + 40f) / 40f * bars).toInt().coerceIn(1, bars)
      for (i in 0 until bars) {
        val isActive = i < activeBars
        val barColor = when {
          i > 6 -> AlertBadgeBg
          i > 4 -> GoldenRatioYellow
          else -> SuccessBadgeBg
        }
        Box(
          modifier = Modifier
            .width(3.dp)
            .height(8.dp + (i * 1.2).dp)
            .clip(RoundedCornerShape(1.dp))
            .background(if (isActive) barColor else Color.White.copy(alpha = 0.15f))
        )
      }
    }
    Text(
      text = "${dbLevel.toInt()} dB",
      style = MaterialTheme.typography.labelSmall.copy(
        fontSize = 8.sp,
        fontFamily = FontFamily.Monospace
      ),
      color = Color.White
    )
  }
}

@Composable
fun HighDensityBottomNav(
  currentScreen: AppScreen,
  onNavigate: (AppScreen) -> Unit,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .height(64.dp)
      .background(HighDensitySurface)
      .border(1.dp, HighDensityOutlineVariant)
      .padding(horizontal = 16.dp),
    horizontalArrangement = Arrangement.SpaceAround,
    verticalAlignment = Alignment.CenterVertically
  ) {
    val items = listOf(
      Triple(AppScreen.CAMERA, "Camera", Icons.Default.CameraAlt),
      Triple(AppScreen.GALLERY, "Gallery", Icons.Default.Collections),
      Triple(AppScreen.RECIPES, "Recipes", Icons.Default.ReceiptLong),
      Triple(AppScreen.SETTINGS, "Settings", Icons.Default.Settings)
    )

    items.forEach { (screen, label, icon) ->
      val isSelected = currentScreen == screen
      Column(
        modifier = Modifier
          .testTag("nav_tab_${screen.name.lowercase()}")
          .clickable { onNavigate(screen) }
          .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
      ) {
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (isSelected) HighDensityPrimaryContainer else Color.Transparent)
            .padding(horizontal = 16.dp, vertical = 4.dp),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) HighDensityOnPrimaryContainer else HighDensityOnSurfaceVariant,
            modifier = Modifier.size(20.dp)
          )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = label.uppercase(),
          style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 9.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            letterSpacing = 0.5.sp
          ),
          color = if (isSelected) HighDensityOnPrimaryContainer else HighDensityOnSurfaceVariant
        )
      }
    }
  }
}
