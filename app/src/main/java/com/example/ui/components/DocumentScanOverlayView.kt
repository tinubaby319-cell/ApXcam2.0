package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AiCyan

@Composable
fun DocumentScanOverlayView(modifier: Modifier = Modifier) {
  Box(modifier = modifier.fillMaxSize()) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      val marginX = w * 0.12f
      val marginY = h * 0.15f
      val docW = w - (marginX * 2)
      val docH = h - (marginY * 2)

      // Outer darkened vignette
      val docRect = Rect(marginX, marginY, marginX + docW, marginY + docH)

      // Green / Cyan Corner brackets
      val cornerLen = 36f
      val strokeW = 4f
      val cornerColor = Color(0xFF10B981)

      // Top-Left
      drawLine(cornerColor, Offset(marginX, marginY), Offset(marginX + cornerLen, marginY), strokeW)
      drawLine(cornerColor, Offset(marginX, marginY), Offset(marginX, marginY + cornerLen), strokeW)

      // Top-Right
      drawLine(cornerColor, Offset(marginX + docW, marginY), Offset(marginX + docW - cornerLen, marginY), strokeW)
      drawLine(cornerColor, Offset(marginX + docW, marginY), Offset(marginX + docW, marginY + cornerLen), strokeW)

      // Bottom-Left
      drawLine(cornerColor, Offset(marginX, marginY + docH), Offset(marginX + cornerLen, marginY + docH), strokeW)
      drawLine(cornerColor, Offset(marginX, marginY + docH), Offset(marginX, marginY + docH - cornerLen), strokeW)

      // Bottom-Right
      drawLine(cornerColor, Offset(marginX + docW, marginY + docH), Offset(marginX + docW - cornerLen, marginY + docH), strokeW)
      drawLine(cornerColor, Offset(marginX + docW, marginY + docH), Offset(marginX + docW, marginY + docH - cornerLen), strokeW)

      // Dashed boundary
      drawRoundRect(
        color = cornerColor.copy(alpha = 0.4f),
        topLeft = Offset(marginX, marginY),
        size = androidx.compose.ui.geometry.Size(docW, docH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f),
        style = Stroke(width = 1.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 16f), 0f))
      )
    }

    Box(
      modifier = Modifier
        .align(Alignment.TopCenter)
        .padding(top = 18.dp)
        .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
        .border(1.dp, Color(0xFF10B981).copy(alpha = 0.6f), RoundedCornerShape(12.dp))
        .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
      Text(
        text = "ALIGN DOCUMENT IN FRAME • AUTO OCR",
        style = MaterialTheme.typography.labelSmall,
        color = Color(0xFF10B981),
        fontWeight = FontWeight.Bold
      )
    }
  }
}
