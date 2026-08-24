package com.example.ui.screens

import android.content.Intent
import android.widget.VideoView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DateStampStyle
import com.example.model.FilmFilterRepository
import com.example.model.FilmFrameBorder
import com.example.model.MediaItem
import com.example.ui.components.AiCritiqueDialog
import com.example.ui.components.HighDensityMetricCard
import com.example.ui.components.HighDensityStatusBadge
import com.example.ui.components.RgbHistogramView
import com.example.ui.theme.AiCyan
import com.example.ui.theme.HighDensityOnPrimaryContainer
import com.example.ui.theme.HighDensityOnSurfaceVariant
import com.example.ui.theme.HighDensityOutlineVariant
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensitySurface
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaViewerScreen(
  viewModel: MainViewModel,
  mediaList: List<MediaItem>,
  initialItem: MediaItem,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  val initialIdx = mediaList.indexOfFirst { it.id == initialItem.id }.coerceAtLeast(0)
  val pagerState = rememberPagerState(initialPage = initialIdx, pageCount = { mediaList.size })
  val currentItem = mediaList.getOrNull(pagerState.currentPage) ?: initialItem
  val filmstripListState = rememberLazyListState()

  var showInfoSheet by remember { mutableStateOf(false) }
  var showCritiqueDialog by remember { mutableStateOf(false) }
  var showPolaroidDialog by remember { mutableStateOf(false) }
  var showHistogramOverlay by remember { mutableStateOf(false) }
  var isControlsVisible by remember { mutableStateOf(true) }

  // Auto scroll filmstrip to selected page
  LaunchedEffect(pagerState.currentPage) {
    if (mediaList.isNotEmpty()) {
      filmstripListState.animateScrollToItem(pagerState.currentPage)
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFF09090D))
  ) {
    // 1. Horizontal Pager for Swipe Left/Right Navigation
    HorizontalPager(
      state = pagerState,
      modifier = Modifier.fillMaxSize()
    ) { page ->
      val item = mediaList[page]
      val filter = FilmFilterRepository.getFilterById(item.filterId)
      var scale by remember { mutableFloatStateOf(1f) }
      var offset by remember { mutableStateOf(Offset.Zero) }

      Box(
        modifier = Modifier
          .fillMaxSize()
          .pointerInput(Unit) {
            detectTapGestures(
              onDoubleTap = {
                scale = if (scale > 1f) 1f else 2.5f
                offset = Offset.Zero
              },
              onTap = {
                isControlsVisible = !isControlsVisible
              }
            )
          }
          .pointerInput(Unit) {
            detectTransformGestures { _, pan, zoom, _ ->
              scale = (scale * zoom).coerceIn(1f, 4f)
              if (scale > 1f) {
                offset = Offset(offset.x + pan.x, offset.y + pan.y)
              } else {
                offset = Offset.Zero
              }
            }
          },
        contentAlignment = Alignment.Center
      ) {
        if (item.uri != null) {
          if (item.isVideo) {
            VideoPreview(
              uri = item.uri,
              filter = filter,
              intensity = item.filterIntensity,
              modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 50.dp)
                .graphicsLayer(
                  scaleX = scale,
                  scaleY = scale,
                  translationX = offset.x,
                  translationY = offset.y
                )
            )
          } else {
            coil.compose.AsyncImage(
              model = item.uri,
              contentDescription = item.fileName,
              contentScale = androidx.compose.ui.layout.ContentScale.Fit,
              modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 50.dp)
                .graphicsLayer(
                  scaleX = scale,
                  scaleY = scale,
                  translationX = offset.x,
                  translationY = offset.y
                )
            )
          }
        } else {
          Canvas(
            modifier = Modifier
              .fillMaxSize()
              .padding(vertical = 50.dp)
          ) {
            drawRect(
              brush = Brush.radialGradient(
                listOf(filter.accentColor.copy(alpha = 0.35f), Color(0xFF161622)),
                center = center,
                radius = size.width * 0.7f
              )
            )
          }
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            if (item.isVideo) {
              Box(
                modifier = Modifier
                  .size(72.dp)
                  .clip(CircleShape)
                  .background(Color.Black.copy(alpha = 0.6f))
                  .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.PlayArrow,
                  contentDescription = "Play Video",
                  tint = Color.White,
                  modifier = Modifier.size(44.dp)
                )
              }
              Text(
                text = "Recorded ${item.durationSeconds}s Video",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
              )
            } else {
              Text(
                text = "${item.aiScene} Shot",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = "Film LUT: ${filter.name}",
                style = MaterialTheme.typography.bodyMedium,
                color = filter.accentColor
              )
            }
          }
        }

        // Overlay Metadata Badges (DateStamp / Analog Roll)
        Row(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(start = 16.dp, bottom = 140.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          if (item.isAnalogRollShot) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFF59E0B).copy(alpha = 0.25f))
                .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
              Text(
                text = "🎞️ ${item.rollName ?: "ANALOG ROLL"}",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFFBBF24),
                fontWeight = FontWeight.Bold
              )
            }
          }
          if (item.dateStampStyle != DateStampStyle.OFF) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.7f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
              Text(
                text = "STAMP: ${item.dateStampStyle.displayName}",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                color = Color(0xFFFF9500),
                fontWeight = FontWeight.Bold
              )
            }
          }
        }
      }
    }

    // 2. Floating RGB Histogram Overlay (if enabled)
    if (showHistogramOverlay) {
      Box(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(top = 74.dp, end = 16.dp)
          .width(130.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(Color.Black.copy(alpha = 0.8f))
          .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
          .padding(8.dp)
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text("RGB HISTOGRAM", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontFamily = FontFamily.Monospace), color = Color.Gray)
          RgbHistogramView(modifier = Modifier.fillMaxWidth().height(48.dp))
        }
      }
    }

    // 3. Top Header Bar
    AnimatedVisibility(
      visible = isControlsVisible,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier.align(Alignment.TopCenter)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(64.dp)
          .background(Color.Black.copy(alpha = 0.7f))
          .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = { viewModel.navigateTo(AppScreen.GALLERY) },
          modifier = Modifier.testTag("viewer_back_button")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = Color.White
          )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = currentItem.fileName,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
          )
          Text(
            text = "${pagerState.currentPage + 1} of ${mediaList.size} • ISO ${currentItem.iso} ${currentItem.shutterSpeed}",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = Color.White.copy(alpha = 0.7f)
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
          // AI Critique Button
          Box(
            modifier = Modifier
              .testTag("button_ai_critique")
              .clip(RoundedCornerShape(14.dp))
              .background(AiCyan.copy(alpha = 0.25f))
              .border(1.dp, AiCyan, RoundedCornerShape(14.dp))
              .clickable {
                showCritiqueDialog = true
                viewModel.requestGeminiCritique(currentItem)
              }
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
              Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "AI Critique", tint = AiCyan, modifier = Modifier.size(13.dp))
              Text("AI", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
            }
          }

          // Histogram Toggle
          IconButton(
            onClick = { showHistogramOverlay = !showHistogramOverlay },
            modifier = Modifier.size(34.dp)
          ) {
            Icon(imageVector = Icons.Default.GraphicEq, contentDescription = "Histogram", tint = if (showHistogramOverlay) AiCyan else Color.White)
          }

          // Favorite
          IconButton(
            onClick = { viewModel.toggleFavorite(currentItem.id) },
            modifier = Modifier.size(34.dp).testTag("viewer_favorite_button")
          ) {
            Icon(
              imageVector = if (currentItem.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
              contentDescription = "Favorite",
              tint = if (currentItem.isFavorite) Color(0xFFE11D48) else Color.White
            )
          }

          // Info Sheet
          IconButton(
            onClick = { showInfoSheet = true },
            modifier = Modifier.size(34.dp).testTag("viewer_info_button")
          ) {
            Icon(imageVector = Icons.Default.Info, contentDescription = "Info", tint = Color.White)
          }
        }
      }
    }

    // 4. Bottom Controls: Filmstrip Scrubber + Action Dock
    AnimatedVisibility(
      visible = isControlsVisible,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier.align(Alignment.BottomCenter)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(Color.Black.copy(alpha = 0.88f))
      ) {
        // Filmstrip Scrubber
        LazyRow(
          state = filmstripListState,
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          itemsIndexed(mediaList) { index, item ->
            val isCurrent = index == pagerState.currentPage
            Box(
              modifier = Modifier
                .size(width = 46.dp, height = 46.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF1E1E28))
                .border(
                  width = if (isCurrent) 2.dp else 0.5.dp,
                  color = if (isCurrent) HighDensityPrimary else Color.White.copy(alpha = 0.2f),
                  shape = RoundedCornerShape(8.dp)
                )
                .clickable {
                  coroutineScope.launch { pagerState.animateScrollToPage(index) }
                }
            ) {
              if (item.uri != null) {
                coil.compose.AsyncImage(
                  model = item.uri,
                  contentDescription = null,
                  contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                  modifier = Modifier.fillMaxSize()
                )
              }
              if (item.isVideo) {
                Icon(
                  imageVector = Icons.Default.PlayArrow,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(12.dp).align(Alignment.Center)
                )
              }
            }
          }
        }

        // Action Buttons Row
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 20.dp),
          horizontalArrangement = Arrangement.SpaceAround,
          verticalAlignment = Alignment.CenterVertically
        ) {
          // Edit Action
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
              .testTag("viewer_edit_button")
              .clickable {
                val targetScreen = if (currentItem.isVideo) AppScreen.VIDEO_EDITOR else AppScreen.PHOTO_EDITOR
                viewModel.navigateTo(targetScreen, currentItem)
              }
          ) {
            Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = HighDensityPrimaryContainer)
            Text("Edit", style = MaterialTheme.typography.labelSmall, color = Color.White)
          }

          // Share Action
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
              .testTag("viewer_share_button")
              .clickable {
                val sendIntent = Intent().apply {
                  action = Intent.ACTION_SEND
                  if (currentItem.uri != null) {
                    putExtra(Intent.EXTRA_STREAM, currentItem.uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                  } else {
                    putExtra(Intent.EXTRA_TEXT, "Shared from Spectra AI: ${currentItem.fileName}")
                  }
                  type = if (currentItem.isVideo) "video/mp4" else "image/jpeg"
                }
                context.startActivity(Intent.createChooser(sendIntent, "Share Media"))
              }
          ) {
            Icon(imageVector = Icons.Default.Share, contentDescription = "Share", tint = Color.White)
            Text("Share", style = MaterialTheme.typography.labelSmall, color = Color.White)
          }

          // Print Polaroid Action (for photos)
          if (!currentItem.isVideo) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier
                .testTag("viewer_print_polaroid_button")
                .clickable { showPolaroidDialog = true }
            ) {
              Icon(imageVector = Icons.Default.CameraAlt, contentDescription = "Print Card", tint = Color(0xFFFBBF24))
              Text("Print Card", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFBBF24))
            }
          }

          // Delete Action
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
              .testTag("viewer_delete_button")
              .clickable { viewModel.deleteMedia(currentItem.id) }
          ) {
            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFFB4AB))
            Text("Delete", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFB4AB))
          }
        }
      }
    }

    // 5. EXIF & AI Telemetry Bottom Sheet
    if (showInfoSheet) {
      val filter = FilmFilterRepository.getFilterById(currentItem.filterId)
      ModalBottomSheet(
        onDismissRequest = { showInfoSheet = false },
        sheetState = rememberModalBottomSheetState(),
        containerColor = HighDensitySurface
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "TELEMETRY & EXIF",
              style = MaterialTheme.typography.labelMedium,
              color = HighDensityOnSurfaceVariant,
              letterSpacing = 1.sp
            )
            HighDensityStatusBadge(text = if (currentItem.isBestShot) "BEST SHOT" else "CAPTURED", isSuccess = true)
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            HighDensityMetricCard(title = "ISO", value = "${currentItem.iso}", modifier = Modifier.weight(1f))
            HighDensityMetricCard(title = "Shutter", value = currentItem.shutterSpeed, modifier = Modifier.weight(1f))
            HighDensityMetricCard(title = "EV", value = "${currentItem.ev}", modifier = Modifier.weight(1f))
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            HighDensityMetricCard(title = "Lens", value = currentItem.focalLength, modifier = Modifier.weight(1f))
            HighDensityMetricCard(title = "Filter", value = filter.name, modifier = Modifier.weight(1f))
            HighDensityMetricCard(title = "AI Score", value = "${currentItem.compositionScore}", modifier = Modifier.weight(1f), valueColor = AiCyan)
          }

          if (currentItem.geminiCritique != null) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(HighDensityPrimaryContainer.copy(alpha = 0.2f))
                .border(1.dp, HighDensityPrimary, RoundedCornerShape(12.dp))
                .padding(12.dp)
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("GEMINI DIRECTOR CRITIQUE", style = MaterialTheme.typography.labelSmall, color = HighDensityPrimary, fontWeight = FontWeight.Bold)
                Text(currentItem.geminiCritique, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }

    // 6. AI Critique Dialog
    val critiqueResult = viewModel.uiState.collectAsState().value.currentCritiqueResult
    val isCritiqueLoading = viewModel.uiState.collectAsState().value.aiCritiqueLoading
    if (showCritiqueDialog) {
      AiCritiqueDialog(
        isLoading = isCritiqueLoading,
        critique = critiqueResult,
        onDismiss = { showCritiqueDialog = false }
      )
    }

    // 7. Instant Polaroid Card Export Dialog
    if (showPolaroidDialog) {
      com.example.ui.components.InstantPolaroidCardExportDialog(
        mediaItem = currentItem,
        viewModel = viewModel,
        onDismiss = { showPolaroidDialog = false }
      )
    }
  }
}


@Composable
private fun VideoPreview(
  uri: android.net.Uri,
  filter: com.example.model.FilmFilter,
  intensity: Float,
  modifier: Modifier = Modifier
) {
  var videoView by remember { mutableStateOf<VideoView?>(null) }
  var isPlaying by remember { mutableStateOf(false) }

  DisposableEffect(Unit) {
    onDispose { videoView?.stopPlayback() }
  }

  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    AndroidView(
      factory = { ctx ->
        VideoView(ctx).apply {
          setBackgroundColor(android.graphics.Color.BLACK)
          setVideoURI(uri)
          setOnPreparedListener { it.isLooping = false }
          setOnCompletionListener { isPlaying = false }
          setOnErrorListener { _, _, _ ->
            isPlaying = false
            true
          }
          videoView = this
        }
      },
      update = { videoView = it },
      modifier = Modifier.fillMaxSize()
    )
    if (filter.id != "none") {
      Canvas(modifier = Modifier.fillMaxSize()) {
        if (filter.isMonochrome) drawRect(Color.Gray.copy(alpha = 0.30f * intensity))
        drawRect(filter.accentColor.copy(alpha = 0.22f * intensity))
      }
    }
    IconButton(
      onClick = {
        val player = videoView ?: return@IconButton
        if (isPlaying) {
          player.pause()
          isPlaying = false
        } else {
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
        contentDescription = "Play video",
        tint = Color.White,
        modifier = Modifier.size(36.dp)
      )
    }
  }
}
