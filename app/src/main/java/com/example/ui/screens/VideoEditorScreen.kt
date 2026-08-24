package com.example.ui.screens

import android.widget.VideoView
import android.media.MediaPlayer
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.FilmFilter
import com.example.model.FilmFilterRepository
import com.example.model.MediaItem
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
import kotlinx.coroutines.delay

@Composable
fun VideoEditorScreen(
  viewModel: MainViewModel,
  mediaItem: MediaItem,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var videoView by remember { mutableStateOf<VideoView?>(null) }
  var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
  var isPlaying by remember { mutableStateOf(false) }
  var playheadSec by remember { mutableFloatStateOf(0f) }
  var startTrimSec by remember { mutableFloatStateOf(0f) }
  var endTrimSec by remember { mutableFloatStateOf(mediaItem.durationSeconds.toFloat().coerceAtLeast(1f)) }
  var totalDuration by remember { mutableFloatStateOf(mediaItem.durationSeconds.toFloat().coerceAtLeast(1f)) }
  var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
  var isMuted by remember { mutableStateOf(false) }
  var selectedFilter by remember { mutableStateOf(FilmFilterRepository.getFilterById(mediaItem.filterId)) }
  var filterIntensity by remember { mutableFloatStateOf(mediaItem.filterIntensity.coerceIn(0f, 1f)) }
  var isExporting by remember { mutableStateOf(false) }

  LaunchedEffect(videoView, isPlaying) {
    val player = videoView ?: return@LaunchedEffect
    if (isPlaying && !player.isPlaying) player.start()
    if (!isPlaying && player.isPlaying) player.pause()
  }

  LaunchedEffect(mediaPlayer, isMuted) {
    mediaPlayer?.setVolume(if (isMuted) 0f else 1f, if (isMuted) 0f else 1f)
  }

  LaunchedEffect(mediaPlayer, playbackSpeed) {
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
      runCatching {
        mediaPlayer?.playbackParams = mediaPlayer?.playbackParams?.apply { speed = playbackSpeed } ?: return@runCatching
      }
    }
  }

  LaunchedEffect(isPlaying, endTrimSec, playbackSpeed) {
    while (isPlaying) {
      val player = videoView
      if (player != null) {
        playheadSec = (player.currentPosition / 1000f).coerceIn(0f, endTrimSec)
        if (playheadSec >= endTrimSec) {
          player.pause()
          isPlaying = false
        }
      }
      delay((1000L / playbackSpeed.coerceAtLeast(0.25f)).toLong().coerceAtLeast(100L))
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      videoView?.stopPlayback()
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(HighDensityBackground)
  ) {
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

      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Video Studio", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(
          text = "${selectedFilter.name} · ${playbackSpeed}x",
          style = MaterialTheme.typography.labelSmall,
          color = selectedFilter.accentColor
        )
      }

      Button(
        onClick = {
          isExporting = true
          viewModel.exportVideoEdit(
            mediaItem = mediaItem,
            startSeconds = startTrimSec,
            endSeconds = endTrimSec,
            muteAudio = isMuted,
            playbackSpeed = playbackSpeed,
            filterId = selectedFilter.id,
            filterIntensity = filterIntensity
          ) { success ->
            isExporting = false
            if (success) viewModel.navigateTo(AppScreen.GALLERY)
            else android.widget.Toast.makeText(context, "Video export failed", android.widget.Toast.LENGTH_SHORT).show()
          }
        },
        enabled = !isExporting && mediaItem.uri != null,
        colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary),
        shape = RoundedCornerShape(20),
        modifier = Modifier.testTag("video_export_button")
      ) {
        if (isExporting) {
          CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
        } else {
          Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text("Export", style = MaterialTheme.typography.labelSmall)
      }
    }

    Box(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp)
        .clip(RoundedCornerShape(20.dp))
        .background(Color.Black)
        .border(1.dp, HighDensityOutlineVariant, RoundedCornerShape(20.dp)),
      contentAlignment = Alignment.Center
    ) {
      if (mediaItem.uri != null) {
        AndroidView(
          factory = { ctx ->
            VideoView(ctx).apply {
              setBackgroundColor(android.graphics.Color.BLACK)
              setVideoURI(mediaItem.uri)
              setOnPreparedListener { mp ->
                mediaPlayer = mp
                val duration = (mp.duration / 1000f).coerceAtLeast(1f)
                totalDuration = duration
                if (endTrimSec <= 1f || endTrimSec > duration) endTrimSec = duration
                mp.setVolume(if (isMuted) 0f else 1f, if (isMuted) 0f else 1f)
                mp.setOnCompletionListener {
                  isPlaying = false
                  playheadSec = endTrimSec
                }
              }
              setOnErrorListener { _, _, _ ->
                isPlaying = false
                true
              }
              videoView = this
            }
          },
          update = { view ->
            videoView = view
            view.setOnErrorListener { _, _, _ ->
              isPlaying = false
              true
            }
          },
          modifier = Modifier.fillMaxSize()
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
          if (selectedFilter.id != "none") {
            if (selectedFilter.isMonochrome) {
              drawRect(Color.Gray.copy(alpha = 0.30f * filterIntensity))
            }
            drawRect(selectedFilter.accentColor.copy(alpha = 0.22f * filterIntensity))
          }
        }
      } else {
        Text("This video has no playable file", color = Color.White)
      }

      IconButton(
        onClick = {
          val player = videoView ?: return@IconButton
          if (isPlaying) {
            player.pause()
            isPlaying = false
          } else {
            if (player.currentPosition >= endTrimSec * 1000) player.seekTo((startTrimSec * 1000).toInt())
            player.start()
            isPlaying = true
          }
        },
        modifier = Modifier
          .size(64.dp)
          .clip(CircleShape)
          .background(Color.Black.copy(alpha = 0.65f))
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

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
        .background(HighDensitySurface)
        .border(1.dp, HighDensityOutlineVariant, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(Icons.Default.ContentCut, contentDescription = null, tint = HighDensityPrimary, modifier = Modifier.size(16.dp))
          Text(
            text = "${String.format("%.1f", playheadSec)}s / ${String.format("%.1f", totalDuration)}s",
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
            color = HighDensityPrimary,
            fontWeight = FontWeight.Bold
          )
        }
        Text("${String.format("%.1f", startTrimSec)}–${String.format("%.1f", endTrimSec)}s", style = MaterialTheme.typography.labelSmall)
      }

      Slider(
        value = playheadSec.coerceIn(0f, totalDuration),
        onValueChange = {
          playheadSec = it
          videoView?.seekTo((it * 1000).toInt())
        },
        valueRange = 0f..totalDuration,
        colors = SliderDefaults.colors(thumbColor = HighDensityPrimary, activeTrackColor = HighDensityPrimary)
      )

      Text("Trim range", style = MaterialTheme.typography.labelSmall, color = HighDensityOnSurfaceVariant)
      Slider(
        value = endTrimSec.coerceIn(startTrimSec.coerceAtMost(totalDuration), totalDuration),
        onValueChange = { endTrimSec = it.coerceAtLeast(startTrimSec + 0.1f) },
        valueRange = 0f..totalDuration,
        colors = SliderDefaults.colors(thumbColor = HighDensityPrimary, activeTrackColor = HighDensityPrimary)
      )

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Speed, contentDescription = null, tint = HighDensityPrimary, modifier = Modifier.size(17.dp))
        listOf(0.5f, 1.0f, 1.5f, 2.0f).forEach { speed ->
          val selected = playbackSpeed == speed
          Box(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(10.dp))
              .background(if (selected) HighDensityPrimaryContainer else Color.White)
              .border(1.dp, if (selected) HighDensityPrimary else HighDensityOutlineVariant, RoundedCornerShape(10.dp))
              .clickable { playbackSpeed = speed }
              .padding(vertical = 7.dp),
            contentAlignment = Alignment.Center
          ) {
            Text("${speed}x", style = MaterialTheme.typography.labelSmall, color = if (selected) HighDensityOnPrimaryContainer else HighDensityOnSurfaceVariant, fontWeight = FontWeight.Bold)
          }
        }
        IconButton(
          onClick = {
            isMuted = !isMuted
          },
          modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .border(1.dp, HighDensityOutlineVariant, RoundedCornerShape(10.dp))
        ) {
          Icon(if (isMuted) Icons.Default.VolumeMute else Icons.Default.VolumeUp, contentDescription = "Mute", tint = if (isMuted) Color(0xFFBA1A1A) else HighDensityPrimary)
        }
      }

      Text("Live film filter preview", style = MaterialTheme.typography.labelSmall, color = HighDensityOnSurfaceVariant)
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(FilmFilterRepository.ALL_FILTERS) { filter ->
          FilterChoice(filter, selectedFilter.id == filter.id) {
            selectedFilter = filter
            filterIntensity = filter.defaultIntensity
          }
        }
      }
      Slider(
        value = filterIntensity,
        onValueChange = { filterIntensity = it },
        valueRange = 0f..1f,
        colors = SliderDefaults.colors(thumbColor = selectedFilter.accentColor, activeTrackColor = selectedFilter.accentColor)
      )
    }
  }
}

@Composable
private fun FilterChoice(filter: FilmFilter, selected: Boolean, onClick: () -> Unit) {
  Column(
    modifier = Modifier
      .width(76.dp)
      .clip(RoundedCornerShape(10.dp))
      .background(if (selected) filter.accentColor.copy(alpha = 0.26f) else Color.White.copy(alpha = 0.08f))
      .border(1.dp, if (selected) filter.accentColor else HighDensityOutline, RoundedCornerShape(10.dp))
      .clickable(onClick = onClick)
      .padding(7.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Box(
      modifier = Modifier
        .size(38.dp)
        .clip(CircleShape)
        .background(filter.accentColor.copy(alpha = 0.85f))
    )
    Text(filter.name, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, maxLines = 1, color = Color.White)
  }
}
