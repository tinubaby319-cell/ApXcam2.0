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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FilmFilterRepository
import com.example.model.SunTrackerInfo
import com.example.ui.theme.AiCyan
import com.example.ui.theme.HighDensityOnPrimaryContainer
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensitySurfaceVariant
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SunTrackerBottomSheet(
  sunInfo: SunTrackerInfo,
  viewModel: MainViewModel,
  onDismiss: () -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = Color(0xFF13131A),
    contentColor = Color.White
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 36.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(Color(0xFFF59E0B).copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.WbSunny,
              contentDescription = null,
              tint = Color(0xFFF59E0B),
              modifier = Modifier.size(20.dp)
            )
          }
          Column {
            Text(
              text = "Sun & Golden Hour Tracker",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = sunInfo.currentPhase.title,
              style = MaterialTheme.typography.labelSmall,
              color = Color(sunInfo.currentPhase.badgeColorHex)
            )
          }
        }

        IconButton(onClick = onDismiss) {
          Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
        }
      }

      // Next Event Banner
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(
            Brush.horizontalGradient(
              listOf(Color(0xFFF59E0B).copy(alpha = 0.25f), Color(0xFF3B82F6).copy(alpha = 0.2f))
            )
          )
          .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.4f), RoundedCornerShape(16.dp))
          .padding(16.dp)
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "NEXT LIGHTING WINDOW",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFFBBF24),
            fontWeight = FontWeight.Bold
          )
          Text(
            text = sunInfo.nextEventCountdown,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
          )
          Text(
            text = "Sun Altitude: ${String.format("%.1f", sunInfo.sunAltitudeDegrees)}°",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.7f)
          )
        }
      }

      // 24-Hour Sun Arc Graphic
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(110.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(Color(0xFF1E1E28))
          .padding(12.dp)
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height

          // Horizon line
          val horizonY = h * 0.75f
          drawLine(
            color = Color.White.copy(alpha = 0.2f),
            start = Offset(0f, horizonY),
            end = Offset(w, horizonY),
            strokeWidth = 2f
          )

          // Sun Arc Curve
          val path = Path()
          path.moveTo(0f, horizonY + 15f)
          path.cubicTo(
            w * 0.25f, h * 0.05f,
            w * 0.75f, h * 0.05f,
            w, horizonY + 15f
          )

          drawPath(
            path = path,
            color = Color(0xFFF59E0B).copy(alpha = 0.8f),
            style = Stroke(width = 3f)
          )

          // Current Sun Position marker
          val normSun = ((sunInfo.sunAltitudeDegrees + 60f) / 128f).coerceIn(0.05f, 0.95f)
          val sunX = w * normSun
          val sunY = (horizonY - (sunInfo.sunAltitudeDegrees / 68f * (horizonY - 15f))).coerceIn(15f, horizonY + 10f)

          drawCircle(
            color = Color(0xFFFBBF24),
            radius = 7.dp.toPx(),
            center = Offset(sunX, sunY)
          )
          drawCircle(
            color = Color(0xFFFBBF24).copy(alpha = 0.35f),
            radius = 14.dp.toPx(),
            center = Offset(sunX, sunY)
          )
        }
      }

      // Schedule Grid
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ScheduleRow(title = "Morning Blue Hour", time = sunInfo.blueHourMorning, color = Color(0xFF60A5FA))
        ScheduleRow(title = "Morning Golden Hour", time = sunInfo.goldenHourMorning, color = Color(0xFFFBBF24))
        ScheduleRow(title = "Solar Noon Peak", time = sunInfo.solarNoon, color = Color(0xFFF87171))
        ScheduleRow(title = "Evening Golden Hour", time = sunInfo.goldenHourEvening, color = Color(0xFFF59E0B))
        ScheduleRow(title = "Evening Blue Hour", time = sunInfo.blueHourEvening, color = Color(0xFF38BDF8))
      }

      // Pro Photography Recommendation
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(Color(0xFF222230))
          .padding(12.dp)
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "DIRECTOR'S LIGHTING TIP",
            style = MaterialTheme.typography.labelSmall,
            color = AiCyan,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = sunInfo.recommendedTip,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.9f)
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            val filter = FilmFilterRepository.getFilterById(sunInfo.recommendedFilter)
            Text(
              text = "Recommended LUT: ${filter.name}",
              style = MaterialTheme.typography.labelSmall,
              color = filter.accentColor,
              fontWeight = FontWeight.Bold
            )
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(HighDensityPrimaryContainer)
                .clickable {
                  viewModel.selectFilter(filter)
                  onDismiss()
                }
                .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
              Text(
                text = "Apply LUT",
                style = MaterialTheme.typography.labelSmall,
                color = HighDensityOnPrimaryContainer,
                fontWeight = FontWeight.Bold
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ScheduleRow(title: String, time: String, color: Color) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(8.dp))
      .background(Color(0xFF1A1A24))
      .padding(horizontal = 12.dp, vertical = 8.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Box(
        modifier = Modifier
          .size(8.dp)
          .clip(CircleShape)
          .background(color)
      )
      Text(text = title, style = MaterialTheme.typography.bodySmall, color = Color.White)
    }
    Text(text = time, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f), fontWeight = FontWeight.Bold)
  }
}
