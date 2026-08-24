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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.model.FilmFilterRepository
import com.example.model.MediaItem
import com.example.ui.components.HighDensityMetricCard
import com.example.ui.components.HighDensityStatusBadge
import com.example.ui.theme.AiCyan
import com.example.ui.theme.AiPurple
import com.example.ui.theme.AlertBadgeBg
import com.example.ui.theme.AlertBadgeText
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
fun GalleryScreen(
  viewModel: MainViewModel,
  mediaList: List<MediaItem>,
  modifier: Modifier = Modifier
) {
  var selectedTab by remember { mutableStateOf(0) }
  var searchQuery by remember { mutableStateOf("") }

  val tabs = listOf("ALL", "PHOTOS", "VIDEOS", "FAVORITES", "BEST SHOTS", "ANALOG ROLLS")

  val filteredList = mediaList.filter { item ->
    val matchesTab = when (selectedTab) {
      1 -> !item.isVideo
      2 -> item.isVideo
      3 -> item.isFavorite
      4 -> item.isBestShot
      5 -> item.isAnalogRollShot || item.rollName != null
      else -> true
    }

    val matchesQuery = if (searchQuery.isBlank()) true else {
      item.fileName.contains(searchQuery, ignoreCase = true) ||
          item.aiScene.contains(searchQuery, ignoreCase = true) ||
          (item.recipeName?.contains(searchQuery, ignoreCase = true) == true) ||
          item.filterId.contains(searchQuery, ignoreCase = true)
    }

    matchesTab && matchesQuery
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(HighDensityBackground)
      .padding(horizontal = 16.dp, vertical = 8.dp)
  ) {
    // 1. High Density Top Section (Inspired by Design reference: Source info + Metric cards)
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .background(HighDensitySurface)
        .border(1.dp, HighDensityOutline, RoundedCornerShape(24.dp))
        .padding(16.dp)
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(HighDensityPrimary),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "Gallery Engine",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
              )
            }
            Column {
              Text(
                text = "Spectra Studio Library",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
              )
              Text(
                text = "${mediaList.size} Captured Assets • Local MediaStore",
                style = MaterialTheme.typography.bodySmall,
                color = HighDensityOnSurfaceVariant
              )
            }
          }
          HighDensityStatusBadge(text = "INDEXED", isSuccess = true)
        }

        // Metrics Grid (Lines / Variables style)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          HighDensityMetricCard(
            title = "Photos",
            value = "${mediaList.count { !it.isVideo }}",
            modifier = Modifier.weight(1f)
          )
          HighDensityMetricCard(
            title = "Videos",
            value = "${mediaList.count { it.isVideo }}",
            modifier = Modifier.weight(1f),
            valueColor = Color(0xFFE11D48)
          )
          HighDensityMetricCard(
            title = "Best Shots",
            value = "${mediaList.count { it.isBestShot }}",
            modifier = Modifier.weight(1f),
            valueColor = AiPurple
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // 2. Visual AI Search Bar
    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      modifier = Modifier
        .testTag("gallery_search_input")
        .fillMaxWidth()
        .height(52.dp),
      placeholder = {
        Text(
          "Search scenes, 'Sunset', 'Portrait', 'Tokyo'...",
          style = MaterialTheme.typography.bodySmall,
          color = HighDensityOnSurfaceVariant
        )
      },
      leadingIcon = {
        Icon(
          imageVector = Icons.Default.Search,
          contentDescription = "Search",
          tint = HighDensityPrimary,
          modifier = Modifier.size(18.dp)
        )
      },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(onClick = { searchQuery = "" }) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "Clear", modifier = Modifier.size(16.dp))
          }
        }
      },
      singleLine = true,
      shape = RoundedCornerShape(16.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = HighDensityPrimary,
        unfocusedBorderColor = HighDensityOutlineVariant,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White
      )
    )

    Spacer(modifier = Modifier.height(8.dp))

    // 3. Category Tabs
    ScrollableTabRow(
      selectedTabIndex = selectedTab,
      edgePadding = 0.dp,
      containerColor = Color.Transparent,
      divider = {},
      indicator = { tabPositions ->
        TabRowDefaults.SecondaryIndicator(
          modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
          height = 2.5.dp,
          color = HighDensityPrimary
        )
      }
    ) {
      tabs.forEachIndexed { index, title ->
        val isSelected = selectedTab == index
        Tab(
          selected = isSelected,
          onClick = { selectedTab = index },
          text = {
            Text(
              text = title,
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
              ),
              color = if (isSelected) HighDensityPrimary else HighDensityOnSurfaceVariant
            )
          }
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // 4. Media Grid or Analog Roll Darkroom Export Banner
    if (selectedTab == 5 && mediaList.any { it.isAnalogRollShot || it.rollName != null }) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(Color(0xFF14141E))
          .border(1.dp, Color(0xFFFBBF24).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
          .padding(12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = "🎞️ ANALOG ROLL CONTACT SHEET",
              style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
              color = Color(0xFFFBBF24),
              fontWeight = FontWeight.Bold
            )
            Text(
              text = "Generate 24-frame proof sheet ready for print",
              style = MaterialTheme.typography.bodySmall,
              color = Color.LightGray
            )
          }

          androidx.compose.material3.Button(
            onClick = { viewModel.exportRollContactSheet("KODAK PORTRA 400") },
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24)),
            shape = RoundedCornerShape(12.dp)
          ) {
            Text("Export Proof", style = MaterialTheme.typography.labelSmall, color = Color.Black, fontWeight = FontWeight.Bold)
          }
        }
      }
      Spacer(modifier = Modifier.height(8.dp))
    }

    if (filteredList.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .clip(RoundedCornerShape(20.dp))
          .background(HighDensitySurface),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            tint = HighDensityOutline,
            modifier = Modifier.size(48.dp)
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "No media found in this filter",
            style = MaterialTheme.typography.bodyMedium,
            color = HighDensityOnSurfaceVariant
          )
        }
      }
    } else {
      LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier
          .testTag("gallery_grid")
          .fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        items(filteredList, key = { it.id }) { item ->
          val filter = FilmFilterRepository.getFilterById(item.filterId)
          Box(
            modifier = Modifier
              .testTag("media_grid_item_${item.id}")
              .aspectRatio(1f)
              .clip(RoundedCornerShape(12.dp))
              .background(Color(0xFF1E1E28))
              .border(0.5.dp, HighDensityOutlineVariant, RoundedCornerShape(12.dp))
              .clickable { viewModel.navigateTo(AppScreen.MEDIA_VIEWER, item) }
          ) {
            if (item.uri != null) {
              coil.compose.AsyncImage(
                model = item.uri,
                contentDescription = item.fileName,
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
              )
            } else {
              // Simulated photographic preview thumbnail fallback
              Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val colorA = filter.accentColor
                val colorB = if (item.isVideo) Color(0xFFE11D48) else HighDensityPrimary

                drawRect(
                  brush = Brush.radialGradient(
                    colors = listOf(colorA.copy(alpha = 0.8f), colorB.copy(alpha = 0.95f), Color(0xFF111118)),
                    center = Offset(w * 0.4f, h * 0.4f),
                    radius = w * 0.9f
                  )
                )
              }
            }

            // Video Badge or Score Indicator
            if (item.isVideo) {
              Row(
                modifier = Modifier
                  .align(Alignment.BottomStart)
                  .padding(4.dp)
                  .clip(RoundedCornerShape(6.dp))
                  .background(Color.Black.copy(alpha = 0.7f))
                  .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.PlayArrow,
                  contentDescription = "Video",
                  tint = Color.White,
                  modifier = Modifier.size(12.dp)
                )
                Text(
                  text = "0:${item.durationSeconds.toString().padStart(2, '0')}",
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                  color = Color.White
                )
              }
            } else {
              // Composition score tag
              Box(
                modifier = Modifier
                  .align(Alignment.BottomStart)
                  .padding(4.dp)
                  .clip(RoundedCornerShape(4.dp))
                  .background(Color.Black.copy(alpha = 0.65f))
                  .padding(horizontal = 4.dp, vertical = 1.dp)
              ) {
                Text(
                  text = "${item.compositionScore}pts",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace
                  ),
                  color = AiCyan
                )
              }
            }

            // Favorite Heart
            if (item.isFavorite) {
              Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "Favorite",
                tint = Color(0xFFE11D48),
                modifier = Modifier
                  .align(Alignment.TopEnd)
                  .padding(4.dp)
                  .size(14.dp)
              )
            }

            // Filter Name Pill
            Box(
              modifier = Modifier
                .align(Alignment.TopStart)
                .padding(4.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.Black.copy(alpha = 0.5f))
                .padding(horizontal = 3.dp, vertical = 1.dp)
            ) {
              Text(
                text = filter.name,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp),
                color = Color.White
              )
            }
          }
        }
      }
    }
  }
}
