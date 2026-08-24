package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MediaItem
import com.example.ui.components.HighDensityMetricCard
import com.example.ui.components.HighDensityStatusBadge
import com.example.ui.theme.HighDensityBackground
import com.example.ui.theme.HighDensityOnPrimaryContainer
import com.example.ui.theme.HighDensityOnSurfaceVariant
import com.example.ui.theme.HighDensityOutline
import com.example.ui.theme.HighDensityOutlineVariant
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensitySurface
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MainViewModel

@Composable
fun VideoEditorScreen(
  viewModel: MainViewModel,
  mediaItem: MediaItem,
  modifier: Modifier = Modifier
) {
  var isPlaying by remember { mutableStateOf(false) }
  var playheadSec by remember { mutableFloatStateOf(0f) }
  var startTrimSec by remember { mutableFloatStateOf(0f) }
  var endTrimSec by remember { mutableFloatStateOf(mediaItem.durationSeconds.toFloat().coerceAtLeast(10f)) }
  var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
  var isMuted by remember { mutableStateOf(false) }
  var isExporting by remember { mutableStateOf(false) }

  val totalDuration = mediaItem.durationSeconds.toFloat().coerceAtLeast(10f)

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(HighDensityBackground)
  ) {
    // 1. Top Header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(56.dp)
        .padding(horizontal = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(
        onClick = { viewModel.navigateTo(AppScreen.GALLERY) },
        modifier = Modifier.testTag("video_editor_back_button")
      ) {
        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
      }

      Text(
        text = "Video Studio (4K 60)",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold
      )

      Button(
        onClick = {
          isExporting = true
          // Save and navigate back
          viewModel.navigateTo(AppScreen.GALLERY)
        },
        colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary),
        shape = RoundedCornerShape(20),
        modifier = Modifier.testTag("video_export_button")
      ) {
        Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Export", style = MaterialTheme.typography.labelSmall)
      }
    }

    // 2. Video Player Viewport
    Box(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp)
        .clip(RoundedCornerShape(20.dp))
        .background(Color(0xFF0F0F16))
        .border(1.dp, HighDensityOutlineVariant, RoundedCornerShape(20.dp)),
      contentAlignment = Alignment.Center
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(
          brush = Brush.radialGradient(
            colors = listOf(Color(0xFFE11D48).copy(alpha = 0.7f), HighDensityPrimary.copy(alpha = 0.8f), Color(0xFF090910)),
            center = Offset(w * 0.5f, h * 0.45f),
            radius = w * 0.8f
          )
        )
      }

      IconButton(
        onClick = { isPlaying = !isPlaying },
        modifier = Modifier
          .size(64.dp)
          .clip(CircleShape)
          .background(Color.Black.copy(alpha = 0.6f))
          .border(2.dp, Color.White, CircleShape)
      ) {
        Icon(
          imageVector = Icons.Default.PlayArrow,
          contentDescription = "Play/Pause",
          tint = Color.White,
          modifier = Modifier.size(36.dp)
        )
      }
    }

    // 3. High Density Timeline & Trimmer Section
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
        .background(HighDensitySurface)
        .border(1.dp, HighDensityOutlineVariant, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
        .padding(16.dp)
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "PLAYHEAD: ${String.format("%.1f", playheadSec)}s / ${totalDuration.toInt()}s",
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
            color = HighDensityPrimary,
            fontWeight = FontWeight.Bold
          )
          HighDensityStatusBadge(text = "${playbackSpeed}X SPEED", isSuccess = true)
        }

        // Timeline Slider
        Slider(
          value = playheadSec,
          onValueChange = { playheadSec = it },
          valueRange = 0f..totalDuration,
          colors = SliderDefaults.colors(
            thumbColor = HighDensityPrimary,
            activeTrackColor = HighDensityPrimary
          )
        )

        // Trim handles & tools
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          listOf(0.5f, 1.0f, 1.5f, 2.0f).forEach { speed ->
            val isSelected = playbackSpeed == speed
            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isSelected) HighDensityPrimaryContainer else Color.White)
                .border(1.dp, if (isSelected) HighDensityPrimary else HighDensityOutlineVariant, RoundedCornerShape(12.dp))
                .clickable { playbackSpeed = speed }
                .padding(vertical = 8.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "${speed}x",
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) HighDensityOnPrimaryContainer else HighDensityOnSurfaceVariant,
                fontWeight = FontWeight.Bold
              )
            }
          }

          IconButton(
            onClick = { isMuted = !isMuted },
            modifier = Modifier
              .clip(RoundedCornerShape(12.dp))
              .background(Color.White)
              .border(1.dp, HighDensityOutlineVariant, RoundedCornerShape(12.dp))
          ) {
            Icon(
              imageVector = if (isMuted) Icons.Default.VolumeMute else Icons.Default.VolumeUp,
              contentDescription = "Mute",
              tint = if (isMuted) Color(0xFFBA1A1A) else HighDensityPrimary
            )
          }
        }
      }
    }
  }
}
