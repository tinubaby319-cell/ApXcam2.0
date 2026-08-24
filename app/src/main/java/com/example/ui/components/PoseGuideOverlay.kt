package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.PoseGuide

@Composable
fun PoseGuideOverlay(
  poseGuide: PoseGuide,
  modifier: Modifier = Modifier
) {
  if (poseGuide == PoseGuide.NONE) return

  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    val guideColor = Color(0x9900E5FF) // Semi-transparent cyber cyan guide lines
    val accentColor = Color(0xCCFFB74D) // Warm golden eyeline
    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 10f), 0f)

    when (poseGuide) {
      PoseGuide.PORTRAIT_SOLO -> {
        // Head & Shoulders Silhouette
        val headRadius = w * 0.18f
        val headCenter = Offset(w * 0.5f, h * 0.36f)
        drawCircle(
          color = guideColor,
          radius = headRadius,
          center = headCenter,
          style = Stroke(width = 2.5f, pathEffect = dashEffect)
        )

        // Eyeline marker
        drawLine(
          color = accentColor,
          start = Offset(headCenter.x - headRadius * 0.7f, headCenter.y - headRadius * 0.1f),
          end = Offset(headCenter.x + headRadius * 0.7f, headCenter.y - headRadius * 0.1f),
          strokeWidth = 2f
        )

        // Shoulders curve
        val shoulderPath = Path().apply {
          moveTo(w * 0.15f, h * 0.75f)
          quadraticTo(w * 0.35f, h * 0.52f, headCenter.x - headRadius * 0.8f, h * 0.50f)
          moveTo(headCenter.x + headRadius * 0.8f, h * 0.50f)
          quadraticTo(w * 0.65f, h * 0.52f, w * 0.85f, h * 0.75f)
        }
        drawPath(shoulderPath, color = guideColor, style = Stroke(width = 2.5f, pathEffect = dashEffect))
      }

      PoseGuide.FASHION_FULL -> {
        // Full Standing Body
        val headRadius = w * 0.08f
        val headCenter = Offset(w * 0.5f, h * 0.20f)
        drawCircle(color = guideColor, radius = headRadius, center = headCenter, style = Stroke(width = 2f))

        // Torso & legs
        val bodyPath = Path().apply {
          moveTo(headCenter.x, headCenter.y + headRadius)
          lineTo(headCenter.x, h * 0.52f) // Spine
          // Left Leg
          moveTo(headCenter.x, h * 0.52f)
          lineTo(w * 0.42f, h * 0.85f)
          // Right Leg (Fashion Stance)
          moveTo(headCenter.x, h * 0.52f)
          lineTo(w * 0.58f, h * 0.82f)
          // Arms
          moveTo(w * 0.35f, h * 0.38f)
          lineTo(w * 0.65f, h * 0.38f)
        }
        drawPath(bodyPath, color = guideColor, style = Stroke(width = 2.5f, pathEffect = dashEffect))
      }

      PoseGuide.COUPLE_ROMANCE -> {
        // Two heads close together
        val r = w * 0.14f
        val head1 = Offset(w * 0.40f, h * 0.38f)
        val head2 = Offset(w * 0.60f, h * 0.34f)
        drawCircle(color = guideColor, radius = r, center = head1, style = Stroke(width = 2f, pathEffect = dashEffect))
        drawCircle(color = guideColor, radius = r, center = head2, style = Stroke(width = 2f, pathEffect = dashEffect))

        // Heart connection midpoint
        drawCircle(color = Color(0xFFFF4081), radius = 6f, center = Offset(w * 0.5f, h * 0.36f))
      }

      PoseGuide.STREET_WALK -> {
        // Dynamic leading line across 1/3
        drawLine(
          color = accentColor,
          start = Offset(w * 0.1f, h * 0.9f),
          end = Offset(w * 0.75f, h * 0.35f),
          strokeWidth = 3f,
          pathEffect = dashEffect
        )
        drawCircle(
          color = guideColor,
          radius = w * 0.10f,
          center = Offset(w * 0.65f, h * 0.42f),
          style = Stroke(width = 2f)
        )
      }

      PoseGuide.COFFEE_TABLE -> {
        // 45 degree flatlay alignment
        drawRect(
          color = guideColor,
          topLeft = Offset(w * 0.25f, h * 0.35f),
          size = Size(w * 0.5f, h * 0.3f),
          style = Stroke(width = 2f, pathEffect = dashEffect)
        )
        drawCircle(color = accentColor, radius = w * 0.12f, center = Offset(w * 0.65f, h * 0.45f), style = Stroke(width = 2f))
      }

      PoseGuide.PET_PORTRAIT -> {
        // Low angle horizon & eye markers
        drawLine(
          color = accentColor,
          start = Offset(0f, h * 0.60f),
          end = Offset(w, h * 0.60f),
          strokeWidth = 2f,
          pathEffect = dashEffect
        )
        drawCircle(color = guideColor, radius = w * 0.15f, center = Offset(w * 0.5f, h * 0.50f), style = Stroke(width = 2.5f))
      }

      PoseGuide.NONE -> {}
    }
  }
}
