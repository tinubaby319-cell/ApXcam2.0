package com.example.ui.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import com.example.model.SunPhase
import com.example.model.SunTrackerInfo
import com.example.ui.theme.AiCyan
import com.example.ui.theme.AiPurple
import com.example.ui.theme.GoldenRatioYellow
import com.example.ui.theme.HighDensityBackground
import com.example.ui.theme.HighDensityOnSurfaceVariant
import com.example.ui.theme.HighDensityOutlineVariant
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensitySurface
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoldenHourRadarBottomSheet(
  sunInfo: SunTrackerInfo,
  viewModel: MainViewModel,
  onDismiss: () -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = Color(0xFF14141E)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(imageVector = Icons.Default.WbSunny, contentDescription = null, tint = Color(0xFFFBBF24))
            Text(
              text = "GOLDEN HOUR RADAR",
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
              fontWeight = FontWeight.Bold
            )
          }
          Text(
            text = "Real-time atmospheric light & cloud prediction",
            style = MaterialTheme.typography.bodySmall,
            color = Color.LightGray
          )
        }

        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF2E2E3E))
            .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
          Text(
            text = sunInfo.currentPhase.title,
            style = MaterialTheme.typography.labelSmall,
            color = Color(sunInfo.currentPhase.badgeColorHex),
            fontWeight = FontWeight.Bold
          )
        }
      }

      // Radar Arc Visualization
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(140.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(Color(0xFF0C0C14))
          .border(1.dp, Color(0xFF222234), RoundedCornerShape(16.dp))
          .padding(16.dp)
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height

          // Horizon line
          drawLine(
            color = Color(0xFF333348),
            start = Offset(0f, h * 0.75f),
            end = Offset(w, h * 0.75f),
            strokeWidth = 2.dp.toPx()
          )

          // Sun Path Trajectory Curve
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(Color(0xFFFFD54F).copy(alpha = 0.5f), Color.Transparent),
              center = Offset(w * 0.65f, h * 0.45f),
              radius = 50.dp.toPx()
            ),
            radius = 50.dp.toPx(),
            center = Offset(w * 0.65f, h * 0.45f)
          )

          drawCircle(
            color = Color(0xFFFFD54F),
            radius = 8.dp.toPx(),
            center = Offset(w * 0.65f, h * 0.45f)
          )
        }

        Column(
          modifier = Modifier.align(Alignment.BottomStart)
        ) {
          Text("Evening Window: ${sunInfo.goldenHourEvening}", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
          Text(sunInfo.nextEventCountdown, style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = Color(0xFFFBBF24))
        }

        Box(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF222234))
            .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(imageVector = Icons.Default.Cloud, contentDescription = null, tint = AiCyan, modifier = Modifier.size(12.dp))
            Text("Clear 12% Coverage", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color.White)
          }
        }
      }

      // Telemetry Cards
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        // Metric 1
        Box(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1E1E2C))
            .border(1.dp, Color(0xFF2E2E42), RoundedCornerShape(12.dp))
            .padding(12.dp)
        ) {
          Column {
            Text("DIFFUSION", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            Text("Soft 82%", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
            Text("Ideal for portraits", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = AiCyan)
          }
        }

        // Metric 2
        Box(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1E1E2C))
            .border(1.dp, Color(0xFF2E2E42), RoundedCornerShape(12.dp))
            .padding(12.dp)
        ) {
          Column {
            Text("COLOR TEMP", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            Text("3200K", style = MaterialTheme.typography.titleMedium, color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold)
            Text("Warm amber glow", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color(0xFFFBBF24))
          }
        }

        // Metric 3
        Box(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1E1E2C))
            .border(1.dp, Color(0xFF2E2E42), RoundedCornerShape(12.dp))
            .padding(12.dp)
        ) {
          Column {
            Text("SHADOWS", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            Text("Extended", style = MaterialTheme.typography.titleMedium, color = AiPurple, fontWeight = FontWeight.Bold)
            Text("Cinematic depth", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = AiPurple)
          }
        }
      }

      // Recommended Film Recipes for this exact Sun Radar state
      Text(
        text = "RECOMMENDED FILM PROFILES",
        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
        color = Color.LightGray,
        fontWeight = FontWeight.Bold
      )

      LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        val sunsetFilters = FilmFilterRepository.ALL_FILTERS.filter { it.id in listOf("c_chrome", "gold_200", "cneg_2") }
        items(sunsetFilters) { filter ->
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(12.dp))
              .background(Color(0xFF1E1E2C))
              .border(1.dp, filter.accentColor, RoundedCornerShape(12.dp))
              .clickable {
                viewModel.selectFilter(filter)
                onDismiss()
              }
              .padding(12.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Box(
                modifier = Modifier
                  .size(14.dp)
                  .clip(RoundedCornerShape(4.dp))
                  .background(filter.accentColor)
              )
              Column {
                Text(filter.name, style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                Text(filter.subtitle, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color.Gray)
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}
