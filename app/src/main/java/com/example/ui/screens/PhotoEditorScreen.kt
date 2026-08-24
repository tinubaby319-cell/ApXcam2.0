package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Filter
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DateStampStyle
import com.example.model.EditInstruction
import com.example.model.FilmFilterRepository
import com.example.model.FilmFrameBorder
import com.example.model.MediaItem
import com.example.service.FilterColorEngine
import com.example.ui.components.FilmFilterChipItem
import com.example.ui.components.HighDensityStatusBadge
import com.example.ui.theme.AiCyan
import com.example.ui.theme.AiPurple
import com.example.ui.theme.HighDensityBackground
import com.example.ui.theme.HighDensityOnPrimaryContainer
import com.example.ui.theme.HighDensityOnSurfaceVariant
import com.example.ui.theme.HighDensityOutline
import com.example.ui.theme.HighDensityOutlineVariant
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensitySurface
import com.example.ui.theme.HighDensitySurfaceVariant
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MainViewModel

@Composable
fun PhotoEditorScreen(
  viewModel: MainViewModel,
  mediaItem: MediaItem,
  modifier: Modifier = Modifier
) {
  var edits by remember { mutableStateOf(mediaItem.editInstructions) }
  var history by remember { mutableStateOf(listOf(edits)) }
  var historyIndex by remember { mutableIntStateOf(0) }
  var isHoldingCompare by remember { mutableStateOf(false) }

  var activeTab by remember { mutableIntStateOf(0) }
  val toolTabs = listOf("ADJUST", "FILTERS", "RETRO LAB", "CROP", "AI MAGIC")

  // Sub-tools for adjust tab
  var activeAdjustKey by remember { mutableStateOf("Exposure") }
  val adjustKeys = listOf("Exposure", "Contrast", "Highlights", "Shadows", "Warmth", "Saturation", "Vignette", "Grain", "Halation")

  fun pushHistory(newEdits: EditInstruction) {
    edits = newEdits
    val sub = history.subList(0, historyIndex + 1)
    history = sub + listOf(newEdits)
    historyIndex = history.size - 1
  }

  fun undo() {
    if (historyIndex > 0) {
      historyIndex--
      edits = history[historyIndex]
    }
  }

  fun redo() {
    if (historyIndex < history.size - 1) {
      historyIndex++
      edits = history[historyIndex]
    }
  }

  val baseFilter = FilmFilterRepository.getFilterById(if (edits.filterId != "none") edits.filterId else mediaItem.filterId)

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
        modifier = Modifier.testTag("editor_back_button")
      ) {
        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        IconButton(
          onClick = { undo() },
          enabled = historyIndex > 0,
          modifier = Modifier.testTag("editor_undo_button")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Undo,
            contentDescription = "Undo",
            tint = if (historyIndex > 0) HighDensityPrimary else HighDensityOutline
          )
        }
        IconButton(
          onClick = { redo() },
          enabled = historyIndex < history.size - 1,
          modifier = Modifier.testTag("editor_redo_button")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Redo,
            contentDescription = "Redo",
            tint = if (historyIndex < history.size - 1) HighDensityPrimary else HighDensityOutline
          )
        }
        IconButton(
          onClick = { pushHistory(EditInstruction()) },
          modifier = Modifier.testTag("editor_reset_button")
        ) {
          Icon(imageVector = Icons.Default.RestartAlt, contentDescription = "Reset")
        }
      }

      Button(
        onClick = {
          viewModel.saveEditInstruction(mediaItem.id, edits) {
            viewModel.navigateTo(AppScreen.GALLERY)
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary),
        shape = RoundedCornerShape(20),
        modifier = Modifier.testTag("editor_save_button")
      ) {
        Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Save Copy", style = MaterialTheme.typography.labelSmall)
      }
    }

    // 2. Photo Canvas with Real-Time Retro Stamps & Borders Preview
    Box(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp)
        .clip(RoundedCornerShape(20.dp))
        .background(Color(0xFF13131A))
        .border(1.dp, HighDensityOutlineVariant, RoundedCornerShape(20.dp))
        .pointerInput(Unit) {
          detectTapGestures(
            onPress = {
              isHoldingCompare = true
              tryAwaitRelease()
              isHoldingCompare = false
            }
          )
        },
      contentAlignment = Alignment.Center
    ) {
      if (mediaItem.uri != null) {
        coil.compose.AsyncImage(
          model = mediaItem.uri,
          contentDescription = mediaItem.fileName,
          contentScale = androidx.compose.ui.layout.ContentScale.Fit,
          modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
        )
      } else {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height

          val activeFilter = if (isHoldingCompare) {
            FilmFilterRepository.getFilterById("none")
          } else baseFilter

          val colorA = activeFilter.accentColor
          val colorB = if (edits.autoEnhanceApplied) AiCyan else HighDensityPrimary

          drawRect(
            brush = Brush.radialGradient(
              colors = listOf(colorA.copy(alpha = 0.85f), colorB.copy(alpha = 0.75f), Color(0xFF101018)),
              center = Offset(w * 0.5f, h * 0.5f),
              radius = w * 0.85f
            )
          )
        }
      }

      // Dynamic Adjustments Overlay
      Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        if (!isHoldingCompare) {
          if (edits.warmth != 0f) {
            val warmthAlpha = (kotlin.math.abs(edits.warmth) / 100f * 0.2f)
            val tintColor = if (edits.warmth > 0) Color(0xFFFFB74D) else Color(0xFF64B5F6)
            drawRect(color = tintColor.copy(alpha = warmthAlpha))
          }
          if (edits.vignette > 0f) {
            drawCircle(
              color = Color.Black.copy(alpha = edits.vignette / 100f * 0.4f),
              radius = w * 0.5f,
              center = Offset(w * 0.5f, h * 0.5f)
            )
          }
          if (edits.filterId != "none") {
            drawRect(
              color = baseFilter.accentColor.copy(alpha = 0.12f * edits.filterIntensity),
              size = size
            )
          }
          if (edits.halation > 0f) {
            drawCircle(
              color = Color(0xFFEF4444).copy(alpha = edits.halation / 100f * 0.25f),
              radius = w * 0.35f,
              center = Offset(w * 0.5f, h * 0.45f)
            )
          }
          if (edits.anamorphicFlare) {
            drawLine(
              color = Color(0xFF38BDF8).copy(alpha = 0.7f),
              start = Offset(0f, h * 0.5f),
              end = Offset(w, h * 0.5f),
              strokeWidth = 3f
            )
          }
        }
      }

      // Live Date Stamp Preview
      if (edits.dateStamp != DateStampStyle.OFF && !isHoldingCompare) {
        Box(
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(16.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color.Black.copy(alpha = 0.65f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
          Text(
            text = edits.dateStamp.patternExample,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
            color = Color(0xFFFF9500),
            fontWeight = FontWeight.Bold
          )
        }
      }

      // Live Frame Border Preview
      if (edits.frameBorder != FilmFrameBorder.NONE && !isHoldingCompare) {
        Box(
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(16.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black.copy(alpha = 0.7f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
          Text(
            text = "BORDER: ${edits.frameBorder.displayName.uppercase()}",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFFBBF24),
            fontWeight = FontWeight.Bold
          )
        }
      }

      // Comparison pill overlay
      if (isHoldingCompare) {
        Box(
          modifier = Modifier
            .align(Alignment.Center)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.8f))
            .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
          Text("ORIGINAL UNEDITED", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
        }
      } else {
        Text(
          text = "Hold photo to compare",
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
          color = Color.White.copy(alpha = 0.5f),
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 8.dp)
        )
      }
    }

    // 3. High Density Tool Controls Area
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
        .background(HighDensitySurface)
        .border(1.dp, HighDensityOutlineVariant, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
        .padding(16.dp)
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Tab Selector (ADJUST, FILTERS, RETRO LAB, CROP, AI MAGIC)
        TabRow(
          selectedTabIndex = activeTab,
          containerColor = Color.Transparent,
          indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
              modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
              height = 2.dp,
              color = HighDensityPrimary
            )
          },
          divider = {}
        ) {
          toolTabs.forEachIndexed { idx, label ->
            val isSelected = activeTab == idx
            Tab(
              selected = isSelected,
              onClick = { activeTab = idx },
              text = {
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                  ),
                  color = if (isSelected) HighDensityPrimary else HighDensityOnSurfaceVariant
                )
              }
            )
          }
        }

        // Sub-tool content based on activeTab
        when (activeTab) {
          0 -> {
            // ADJUST TOOLS
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(adjustKeys) { key ->
                  val isSelected = activeAdjustKey == key
                  Box(
                    modifier = Modifier
                      .testTag("adjust_chip_${key.lowercase()}")
                      .clip(RoundedCornerShape(12.dp))
                      .background(if (isSelected) HighDensityPrimaryContainer else Color.White)
                      .border(1.dp, if (isSelected) HighDensityPrimary else HighDensityOutlineVariant, RoundedCornerShape(12.dp))
                      .clickable { activeAdjustKey = key }
                      .padding(horizontal = 10.dp, vertical = 6.dp)
                  ) {
                    Text(
                      text = key.uppercase(),
                      style = MaterialTheme.typography.labelSmall,
                      color = if (isSelected) HighDensityOnPrimaryContainer else HighDensityOnSurfaceVariant,
                      fontWeight = FontWeight.Bold
                    )
                  }
                }
              }

              val currentValue = when (activeAdjustKey) {
                "Exposure" -> edits.exposure
                "Contrast" -> edits.contrast
                "Highlights" -> edits.highlights
                "Shadows" -> edits.shadows
                "Warmth" -> edits.warmth
                "Saturation" -> edits.saturation
                "Vignette" -> edits.vignette
                "Grain" -> edits.grain
                "Halation" -> edits.halation
                else -> 0f
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "$activeAdjustKey: ${currentValue.toInt()}",
                  style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                  color = HighDensityPrimary,
                  fontWeight = FontWeight.Bold
                )
              }

              Slider(
                value = currentValue,
                onValueChange = { newVal ->
                  val updated = when (activeAdjustKey) {
                    "Exposure" -> edits.copy(exposure = newVal)
                    "Contrast" -> edits.copy(contrast = newVal)
                    "Highlights" -> edits.copy(highlights = newVal)
                    "Shadows" -> edits.copy(shadows = newVal)
                    "Warmth" -> edits.copy(warmth = newVal)
                    "Saturation" -> edits.copy(saturation = newVal)
                    "Vignette" -> edits.copy(vignette = newVal)
                    "Grain" -> edits.copy(grain = newVal)
                    "Halation" -> edits.copy(halation = newVal)
                    else -> edits
                  }
                  pushHistory(updated)
                },
                valueRange = -100f..100f,
                colors = SliderDefaults.colors(
                  thumbColor = HighDensityPrimary,
                  activeTrackColor = HighDensityPrimary
                )
              )
            }
          }
          1 -> {
            // FILTERS & INTENSITY
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FilmFilterRepository.ALL_FILTERS) { filter ->
                  val isSelected = edits.filterId == filter.id
                  FilmFilterChipItem(
                    filter = filter,
                    isSelected = isSelected,
                    onSelect = { pushHistory(edits.copy(filterId = filter.id, filterIntensity = filter.defaultIntensity)) },
                    onHoldCompare = { isHoldingCompare = it }
                  )
                }
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "INTENSITY: ${(edits.filterIntensity * 100).toInt()}%",
                  style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                  color = HighDensityPrimary
                )
              }
              Slider(
                value = edits.filterIntensity,
                onValueChange = { pushHistory(edits.copy(filterIntensity = it)) },
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(
                  thumbColor = HighDensityPrimary,
                  activeTrackColor = HighDensityPrimary
                )
              )
            }
          }
          2 -> {
            // RETRO LAB (Date Stamps & Vintage Borders & Anamorphic Flare)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text(
                text = "DATE STAMP STYLE",
                style = MaterialTheme.typography.labelSmall,
                color = HighDensityOnSurfaceVariant,
                fontWeight = FontWeight.Bold
              )
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DateStampStyle.entries.toTypedArray()) { style ->
                  val isSelected = edits.dateStamp == style
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(10.dp))
                      .background(if (isSelected) HighDensityPrimaryContainer else Color.White)
                      .border(1.dp, if (isSelected) HighDensityPrimary else HighDensityOutlineVariant, RoundedCornerShape(10.dp))
                      .clickable { pushHistory(edits.copy(dateStamp = style)) }
                      .padding(horizontal = 10.dp, vertical = 6.dp)
                  ) {
                    Text(
                      text = style.displayName,
                      style = MaterialTheme.typography.labelSmall,
                      color = if (isSelected) HighDensityOnPrimaryContainer else HighDensityOnSurfaceVariant,
                      fontWeight = FontWeight.Bold
                    )
                  }
                }
              }

              Text(
                text = "FILM FRAME BORDER",
                style = MaterialTheme.typography.labelSmall,
                color = HighDensityOnSurfaceVariant,
                fontWeight = FontWeight.Bold
              )
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FilmFrameBorder.entries.toTypedArray()) { border ->
                  val isSelected = edits.frameBorder == border
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(10.dp))
                      .background(if (isSelected) HighDensityPrimaryContainer else Color.White)
                      .border(1.dp, if (isSelected) HighDensityPrimary else HighDensityOutlineVariant, RoundedCornerShape(10.dp))
                      .clickable { pushHistory(edits.copy(frameBorder = border)) }
                      .padding(horizontal = 10.dp, vertical = 6.dp)
                  ) {
                    Text(
                      text = border.displayName,
                      style = MaterialTheme.typography.labelSmall,
                      color = if (isSelected) HighDensityOnPrimaryContainer else HighDensityOnSurfaceVariant,
                      fontWeight = FontWeight.Bold
                    )
                  }
                }
              }

              // Anamorphic Blue Streak Flare Toggle
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(if (edits.anamorphicFlare) HighDensityPrimaryContainer else Color.White)
                  .border(1.dp, if (edits.anamorphicFlare) HighDensityPrimary else HighDensityOutlineVariant, RoundedCornerShape(12.dp))
                  .clickable { pushHistory(edits.copy(anamorphicFlare = !edits.anamorphicFlare)) }
                  .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  Icon(imageVector = Icons.Default.Flare, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(18.dp))
                  Text(text = "Anamorphic Blue Streak Flare", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                HighDensityStatusBadge(text = if (edits.anamorphicFlare) "ACTIVE" else "OFF", isSuccess = edits.anamorphicFlare)
              }

              // Light Leaks & Vintage Dust Toggle
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(if (edits.halation > 20f) HighDensityPrimaryContainer else Color.White)
                  .border(1.dp, if (edits.halation > 20f) HighDensityPrimary else HighDensityOutlineVariant, RoundedCornerShape(12.dp))
                  .clickable {
                    val nextHal = if (edits.halation > 20f) 0f else 65f
                    pushHistory(edits.copy(halation = nextHal, grain = if (nextHal > 0) 35f else edits.grain))
                  }
                  .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  Icon(imageVector = Icons.Default.Flare, contentDescription = null, tint = Color(0xFFFF7043), modifier = Modifier.size(18.dp))
                  Text(text = "Analog Light Leak & Dust Overlay", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                HighDensityStatusBadge(text = if (edits.halation > 20f) "ACTIVE" else "OFF", isSuccess = edits.halation > 20f)
              }
            }
          }
          3 -> {
            // CROP & ROTATE
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              val cropRatios = listOf("Original", "1:1", "4:5", "3:4", "9:16", "16:9", "2.39:1")
              cropRatios.forEach { ratio ->
                val isSelected = edits.cropRatio == ratio
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) HighDensityPrimaryContainer else Color.White)
                    .border(1.dp, if (isSelected) HighDensityPrimary else HighDensityOutlineVariant, RoundedCornerShape(12.dp))
                    .clickable { pushHistory(edits.copy(cropRatio = ratio)) }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                  Text(
                    text = ratio,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) HighDensityOnPrimaryContainer else HighDensityOnSurfaceVariant
                  )
                }
              }
              IconButton(
                onClick = { pushHistory(edits.copy(rotationDegrees = (edits.rotationDegrees + 90f) % 360f)) }
              ) {
                Icon(imageVector = Icons.Default.RotateRight, contentDescription = "Rotate")
              }
            }
          }
          4 -> {
            // AI MAGIC TOOLS
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Box(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(14.dp))
                  .background(if (edits.autoEnhanceApplied) HighDensityPrimaryContainer else Color.White)
                  .border(1.dp, if (edits.autoEnhanceApplied) HighDensityPrimary else HighDensityOutlineVariant, RoundedCornerShape(14.dp))
                  .clickable { pushHistory(edits.copy(autoEnhanceApplied = !edits.autoEnhanceApplied)) }
                  .padding(10.dp),
                contentAlignment = Alignment.Center
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = HighDensityPrimary, modifier = Modifier.size(20.dp))
                  Spacer(modifier = Modifier.height(4.dp))
                  Text("AI Enhance", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
              }

              Box(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(14.dp))
                  .background(if (edits.aiSkyEnhanced) HighDensityPrimaryContainer else Color.White)
                  .border(1.dp, if (edits.aiSkyEnhanced) HighDensityPrimary else HighDensityOutlineVariant, RoundedCornerShape(14.dp))
                  .clickable { pushHistory(edits.copy(aiSkyEnhanced = !edits.aiSkyEnhanced)) }
                  .padding(10.dp),
                contentAlignment = Alignment.Center
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Icon(imageVector = Icons.Default.Tune, contentDescription = null, tint = AiPurple, modifier = Modifier.size(20.dp))
                  Spacer(modifier = Modifier.height(4.dp))
                  Text("Sky Polish", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
              }

              Box(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(14.dp))
                  .background(Color.White)
                  .border(1.dp, HighDensityOutlineVariant, RoundedCornerShape(14.dp))
                  .clickable { pushHistory(edits.copy(blemishCleanCount = edits.blemishCleanCount + 1)) }
                  .padding(10.dp),
                contentAlignment = Alignment.Center
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Icon(imageVector = Icons.Default.Draw, contentDescription = null, tint = Color(0xFF14532D), modifier = Modifier.size(20.dp))
                  Spacer(modifier = Modifier.height(4.dp))
                  Text("Object Clean", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }
      }
    }
  }
}
