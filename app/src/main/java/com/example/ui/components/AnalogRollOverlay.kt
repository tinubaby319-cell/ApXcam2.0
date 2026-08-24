package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.AnalogFilmRoll

@Composable
fun AnalogRollViewfinderBar(
  roll: AnalogFilmRoll?,
  isWinding: Boolean,
  onWind: () -> Unit,
  onDevelop: () -> Unit,
  modifier: Modifier = Modifier
) {
  if (roll == null) return

  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp)
      .clip(RoundedCornerShape(18.dp))
      .background(Color(0xE614141A))
      .border(1.dp, Color(0xFFFBBF24).copy(alpha = 0.5f), RoundedCornerShape(18.dp))
      .padding(horizontal = 14.dp, vertical = 8.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    // Film Roll Name & ISO
    Column {
      Text(
        text = roll.name.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = Color(0xFFFBBF24),
        fontWeight = FontWeight.Bold
      )
      Text(
        text = "ISO ${roll.iso} • 35mm Color Negative",
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
        color = Color.White.copy(alpha = 0.6f)
      )
    }

    // Remaining Frames Counter
    Box(
      modifier = Modifier
        .clip(RoundedCornerShape(8.dp))
        .background(Color(0xFF22222E))
        .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
        .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
      Text(
        text = "EXP ${roll.remainingFrames}/${roll.totalFrames}",
        style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
        color = if (roll.remainingFrames <= 3) Color(0xFFEF4444) else Color(0xFFFBBF24),
        fontWeight = FontWeight.Black
      )
    }

    // Mechanical Winder Wheel or Develop button
    if (roll.remainingFrames <= 0) {
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(12.dp))
          .background(Color(0xFFE11D48))
          .clickable { onDevelop() }
          .padding(horizontal = 10.dp, vertical = 6.dp)
      ) {
        Text(
          text = "DEVELOP ROLL",
          style = MaterialTheme.typography.labelSmall,
          color = Color.White,
          fontWeight = FontWeight.Bold
        )
      }
    } else if (!roll.isWound) {
      // Need winding
      val rotation = remember { Animatable(0f) }
      LaunchedEffect(isWinding) {
        if (isWinding) {
          rotation.animateTo(360f, animationSpec = tween(600, easing = LinearEasing))
          rotation.snapTo(0f)
        }
      }

      Row(
        modifier = Modifier
          .clip(RoundedCornerShape(20.dp))
          .background(Color(0xFFF59E0B))
          .clickable { onWind() }
          .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        Icon(
          imageVector = Icons.Default.RotateRight,
          contentDescription = "Wind Film",
          tint = Color.Black,
          modifier = Modifier
            .size(16.dp)
            .rotate(rotation.value)
        )
        Text(
          text = if (isWinding) "WINDING..." else "WIND FILM",
          style = MaterialTheme.typography.labelSmall,
          color = Color.Black,
          fontWeight = FontWeight.Bold
        )
      }
    } else {
      // Armed & Ready
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(12.dp))
          .background(Color(0xFF10B981).copy(alpha = 0.2f))
          .border(1.dp, Color(0xFF10B981), RoundedCornerShape(12.dp))
          .padding(horizontal = 8.dp, vertical = 4.dp)
      ) {
        Text(
          text = "ARMED ✓",
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFF10B981),
          fontWeight = FontWeight.Bold
        )
      }
    }
  }
}

@Composable
fun DarkroomDevelopingDialog(isVisible: Boolean) {
  if (!isVisible) return

  Dialog(onDismissRequest = {}) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = Color(0xFF180A0A),
      border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFE11D48)),
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        Box(
          modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(Color(0xFFE11D48).copy(alpha = 0.2f)),
          contentAlignment = Alignment.Center
        ) {
          CircularProgressIndicator(color = Color(0xFFE11D48), modifier = Modifier.size(48.dp))
        }

        Text(
          text = "DARKROOM LAB DEVELOPING",
          style = MaterialTheme.typography.titleMedium,
          color = Color.White,
          fontWeight = FontWeight.Black,
          letterSpacing = 1.sp
        )

        Text(
          text = "C-41 Chemical Bath • Emulsion Fixing • Contact Sheet Print",
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFFFCA5A5)
        )
      }
    }
  }
}
