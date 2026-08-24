package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Filter
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.ui.theme.HighDensityBackground
import com.example.ui.theme.HighDensityOnSurfaceVariant
import com.example.ui.theme.HighDensityOutline
import com.example.ui.theme.HighDensityOutlineVariant
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensitySurface
import com.example.ui.theme.HighDensitySurfaceVariant
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GalleryScreen(
  viewModel: MainViewModel,
  mediaList: List<MediaItem>,
  modifier: Modifier = Modifier
) {
  var selectedTab by remember { mutableStateOf(0) }
  var searchQuery by remember { mutableStateOf("") }
  var gridColumnCount by remember { mutableIntStateOf(3) } // 1 (Detailed List), 2, 3, 4
  var isSelectionMode by remember { mutableStateOf(false) }
  var selectedItemIds by remember { mutableStateOf(setOf<String>()) }
  var activeTagFilter by remember { mutableStateOf<String?>(null) }

  val tabs = listOf("ALL", "PHOTOS", "VIDEOS", "FAVORITES", "BEST SHOTS", "ANALOG ROLLS")
  val tagPills = listOf("All Tags", "Portrait", "Golden Hour", "Street", "Night", "Landscape", "Macro", "4K Video")

  val filteredList = mediaList.filter { item ->
    val matchesTab = when (selectedTab) {
      1 -> !item.isVideo
      2 -> item.isVideo
      3 -> item.isFavorite
      4 -> item.isBestShot
      5 -> item.isAnalogRollShot || item.rollName != null
      else -> true
    }

    val matchesTag = if (activeTagFilter == null || activeTagFilter == "All Tags") true else {
      item.aiScene.contains(activeTagFilter!!, ignoreCase = true) ||
          (activeTagFilter == "4K Video" && item.isVideo)
    }

    val matchesQuery = if (searchQuery.isBlank()) true else {
      item.fileName.contains(searchQuery, ignoreCase = true) ||
          item.aiScene.contains(searchQuery, ignoreCase = true) ||
          (item.recipeName?.contains(searchQuery, ignoreCase = true) == true) ||
          item.filterId.contains(searchQuery, ignoreCase = true)
    }

    matchesTab && matchesTag && matchesQuery
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(HighDensityBackground)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
      // 1. Library Overview Header
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(24.dp))
          .background(HighDensitySurface)
          .border(1.dp, HighDensityOutline, RoundedCornerShape(24.dp))
          .padding(14.dp)
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                  .size(40.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(HighDensityPrimary),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.AutoAwesome,
                  contentDescription = "Gallery Engine",
                  tint = Color.White,
                  modifier = Modifier.size(22.dp)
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
                  text = "${mediaList.size} Items • ${mediaList.count { it.isAnalogRollShot }} Roll Frames",
                  style = MaterialTheme.typography.bodySmall,
                  color = HighDensityOnSurfaceVariant
                )
              }
            }

            // Selection Mode & Grid Size Controls
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              IconButton(
                onClick = {
                  gridColumnCount = when (gridColumnCount) {
                    3 -> 4
                    4 -> 2
                    2 -> 1
                    else -> 3
                  }
                },
                modifier = Modifier.size(34.dp)
              ) {
                Icon(
                  imageVector = when (gridColumnCount) {
                    1 -> Icons.Default.ViewAgenda
                    2 -> Icons.Default.GridView
                    3 -> Icons.Default.ViewModule
                    else -> Icons.Default.GridView
                  },
                  contentDescription = "Grid layout",
                  tint = HighDensityPrimary,
                  modifier = Modifier.size(18.dp)
                )
              }

              Button(
                onClick = {
                  isSelectionMode = !isSelectionMode
                  if (!isSelectionMode) selectedItemIds = emptySet()
                },
                colors = ButtonDefaults.buttonColors(
                  containerColor = if (isSelectionMode) HighDensityPrimary else HighDensitySurfaceVariant
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp).testTag("button_toggle_select")
              ) {
                Text(
                  text = if (isSelectionMode) "Done" else "Select",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (isSelectionMode) Color.White else MaterialTheme.colorScheme.onSurface,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }

          // Summary Metrics
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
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
            HighDensityMetricCard(
              title = "Favorites",
              value = "${mediaList.count { it.isFavorite }}",
              modifier = Modifier.weight(1f),
              valueColor = Color(0xFFFBBF24)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // 2. Visual AI Search Bar
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        modifier = Modifier
          .testTag("gallery_search_input")
          .fillMaxWidth()
          .height(50.dp),
        placeholder = {
          Text(
            "Search scene tags, 'Sunset', 'Portrait', 'Tokyo'...",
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
        shape = RoundedCornerShape(14.dp),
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

      // Quick Scene Tag Filter Pills
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(vertical = 6.dp)
      ) {
        items(tagPills) { tag ->
          val isSelected = (activeTagFilter == tag) || (activeTagFilter == null && tag == "All Tags")
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(12.dp))
              .background(if (isSelected) HighDensityPrimary.copy(alpha = 0.15f) else Color.White)
              .border(1.dp, if (isSelected) HighDensityPrimary else HighDensityOutlineVariant, RoundedCornerShape(12.dp))
              .clickable {
                activeTagFilter = if (tag == "All Tags") null else tag
              }
              .padding(horizontal = 10.dp, vertical = 4.dp)
          ) {
            Text(
              text = tag,
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
              color = if (isSelected) HighDensityPrimary else HighDensityOnSurfaceVariant,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
          }
        }
      }

      // 4. Analog Roll Contact Sheet Banner (if viewing rolls)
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

            Button(
              onClick = { viewModel.exportRollContactSheet("KODAK PORTRA 400") },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24)),
              shape = RoundedCornerShape(12.dp)
            ) {
              Text("Export Proof", style = MaterialTheme.typography.labelSmall, color = Color.Black, fontWeight = FontWeight.Bold)
            }
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
      }

      // 5. Media Grid / Detailed List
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
      } else if (gridColumnCount == 1) {
        // Detailed 1-Column List View with EXIF & Scene details
        LazyVerticalGrid(
          columns = GridCells.Fixed(1),
          modifier = Modifier
            .testTag("gallery_grid")
            .fillMaxSize(),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(filteredList, key = { it.id }) { item ->
            val isSelected = item.id in selectedItemIds
            val filter = FilmFilterRepository.getFilterById(item.filterId)

            Box(
              modifier = Modifier
                .testTag("media_grid_item_${item.id}")
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .border(
                  width = if (isSelected) 2.dp else 1.dp,
                  color = if (isSelected) HighDensityPrimary else HighDensityOutlineVariant,
                  shape = RoundedCornerShape(16.dp)
                )
                .combinedClickable(
                  onClick = {
                    if (isSelectionMode) {
                      selectedItemIds = if (isSelected) selectedItemIds - item.id else selectedItemIds + item.id
                    } else {
                      viewModel.navigateTo(AppScreen.MEDIA_VIEWER, item)
                    }
                  },
                  onLongClick = {
                    isSelectionMode = true
                    selectedItemIds = selectedItemIds + item.id
                  }
                )
                .padding(10.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                // Thumbnail
                Box(
                  modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1E1E28))
                ) {
                  if (item.uri != null) {
                    coil.compose.AsyncImage(
                      model = item.uri,
                      contentDescription = item.fileName,
                      contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                      modifier = Modifier.fillMaxSize()
                    )
                  }
                  if (isSelectionMode) {
                    Box(
                      modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) HighDensityPrimary else Color.Black.copy(alpha = 0.5f)),
                      contentAlignment = Alignment.Center
                    ) {
                      if (isSelected) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                      }
                    }
                  }
                }

                // Info details
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                  Text(
                    text = item.fileName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                  )
                  Text(
                    text = "ISO ${item.iso} • ${item.shutterSpeed} • ${item.focalLength}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    color = HighDensityOnSurfaceVariant
                  )
                  Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                      modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(filter.accentColor.copy(alpha = 0.15f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                      Text(filter.name, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = filter.accentColor, fontWeight = FontWeight.Bold)
                    }
                    Text("• ${item.aiScene}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Color.Gray)
                  }
                }

                // AI Score badge & Fav
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  if (item.isFavorite) {
                    Icon(imageVector = Icons.Default.Favorite, contentDescription = "Favorite", tint = Color(0xFFE11D48), modifier = Modifier.size(16.dp))
                  }
                  Text("${item.compositionScore} pts", style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold), color = AiCyan)
                }
              }
            }
          }
        }
      } else {
        // Standard Multi-column Grid (2, 3, or 4 columns)
        LazyVerticalGrid(
          columns = GridCells.Fixed(gridColumnCount),
          modifier = Modifier
            .testTag("gallery_grid")
            .fillMaxSize(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          items(filteredList, key = { it.id }) { item ->
            val isSelected = item.id in selectedItemIds
            val filter = FilmFilterRepository.getFilterById(item.filterId)

            Box(
              modifier = Modifier
                .testTag("media_grid_item_${item.id}")
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1E1E28))
                .border(
                  width = if (isSelected) 2.dp else 0.5.dp,
                  color = if (isSelected) HighDensityPrimary else HighDensityOutlineVariant,
                  shape = RoundedCornerShape(12.dp)
                )
                .combinedClickable(
                  onClick = {
                    if (isSelectionMode) {
                      selectedItemIds = if (isSelected) selectedItemIds - item.id else selectedItemIds + item.id
                    } else {
                      viewModel.navigateTo(AppScreen.MEDIA_VIEWER, item)
                    }
                  },
                  onLongClick = {
                    isSelectionMode = true
                    selectedItemIds = selectedItemIds + item.id
                  }
                )
            ) {
              if (item.uri != null) {
                coil.compose.AsyncImage(
                  model = item.uri,
                  contentDescription = item.fileName,
                  contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                  modifier = Modifier.fillMaxSize()
                )
              } else {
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

              // Multi-select circle indicator
              if (isSelectionMode) {
                Box(
                  modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(5.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) HighDensityPrimary else Color.Black.copy(alpha = 0.6f))
                    .border(1.5.dp, Color.White, CircleShape),
                  contentAlignment = Alignment.Center
                ) {
                  if (isSelected) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                  }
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
                  Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Video", tint = Color.White, modifier = Modifier.size(12.dp))
                  Text(
                    text = "0:${item.durationSeconds.toString().padStart(2, '0')}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                    color = Color.White
                  )
                }
              } else if (!isSelectionMode) {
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
              if (item.isFavorite && !isSelectionMode) {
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
              if (!isSelectionMode) {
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

    // 6. Floating Multi-Select Action Toolbar
    AnimatedVisibility(
      visible = isSelectionMode && selectedItemIds.isNotEmpty(),
      enter = slideInVertically { it } + fadeIn(),
      exit = slideOutVertically { it } + fadeOut(),
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(16.dp)
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(20.dp))
          .background(Color(0xFF14141E))
          .border(1.dp, HighDensityPrimary, RoundedCornerShape(20.dp))
          .padding(horizontal = 16.dp, vertical = 12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "${selectedItemIds.size} Selected",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold
          )

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            // Batch Favorite
            IconButton(
              onClick = { viewModel.batchFavoriteMedia(selectedItemIds, true) },
              modifier = Modifier.size(36.dp)
            ) {
              Icon(imageVector = Icons.Default.Favorite, contentDescription = "Favorite", tint = Color(0xFFE11D48))
            }

            // Batch Delete
            IconButton(
              onClick = {
                viewModel.batchDeleteMedia(selectedItemIds)
                selectedItemIds = emptySet()
              },
              modifier = Modifier.size(36.dp)
            ) {
              Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFFB4AB))
            }

            // Select All / Clear
            Button(
              onClick = {
                selectedItemIds = if (selectedItemIds.size == filteredList.size) emptySet() else filteredList.map { it.id }.toSet()
              },
              colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary),
              shape = RoundedCornerShape(10.dp),
              contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              modifier = Modifier.height(32.dp)
            ) {
              Text(
                text = if (selectedItemIds.size == filteredList.size) "Deselect" else "All",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
              )
            }
          }
        }
      }
    }
  }
}
