package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.service.PhotoCritiqueResult
import com.example.ui.theme.AiCyan
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensityPrimaryContainer

@Composable
fun AiCritiqueDialog(
  isLoading: Boolean,
  critique: PhotoCritiqueResult?,
  onDismiss: () -> Unit
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = Color(0xFF14141E),
      border = androidx.compose.foundation.BorderStroke(1.dp, AiCyan.copy(alpha = 0.4f)),
      modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp)
    ) {
      Box(modifier = Modifier.padding(20.dp)) {
        if (isLoading) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
          ) {
            CircularProgressIndicator(color = AiCyan, modifier = Modifier.size(48.dp))
            Text(
              text = "Gemini AI Director Analyzing...",
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = "Evaluating Rule-of-Thirds, dynamic lighting & color harmony",
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.6f)
            )
          }
        } else if (critique != null) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(AiCyan.copy(alpha = 0.2f)),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = AiCyan,
                    modifier = Modifier.size(18.dp)
                  )
                }
                Text(
                  text = "AI Photo Critique",
                  style = MaterialTheme.typography.titleMedium,
                  color = Color.White,
                  fontWeight = FontWeight.Bold
                )
              }

              IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
              }
            }

            // Score Banner
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                  Brush.horizontalGradient(listOf(Color(0xFF2E1065), Color(0xFF1E1B4B)))
                )
                .border(1.dp, AiCyan.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                .padding(14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(
                  text = "OVERALL MASTER SCORE",
                  style = MaterialTheme.typography.labelSmall,
                  color = AiCyan,
                  fontWeight = FontWeight.Bold
                )
                Text(
                  text = "${critique.overallScore} / 100",
                  style = MaterialTheme.typography.headlineMedium,
                  fontWeight = FontWeight.Black,
                  color = Color.White
                )
              }
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(12.dp))
                  .background(if (critique.overallScore >= 85) Color(0xFF10B981) else Color(0xFFF59E0B))
                  .padding(horizontal = 10.dp, vertical = 6.dp)
              ) {
                Text(
                  text = if (critique.overallScore >= 90) "EXCEPTIONAL 🏆" else if (critique.overallScore >= 80) "GREAT SHOT 🌟" else "GOOD ATTEMPT ✨",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White,
                  fontWeight = FontWeight.Bold
                )
              }
            }

            // Summary
            Text(
              text = critique.summary,
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White.copy(alpha = 0.9f)
            )

            // Metric Breakdown Bars
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              MetricRow("Composition & Framing", critique.compositionScore, Color(0xFF38BDF8))
              MetricRow("Lighting & Exposure", critique.lightingScore, Color(0xFFFBBF24))
              MetricRow("Color Balance & Tone", critique.colorScore, Color(0xFFA78BFA))
            }

            // Strengths
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = "HIGHLIGHTS",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF10B981),
                fontWeight = FontWeight.Bold
              )
              critique.strengths.forEach { str ->
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF10B981),
                    modifier = Modifier.size(14.dp)
                  )
                  Text(text = str, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                }
              }
            }

            // Pro Tip
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1E1E2C))
                .border(1.dp, Color(0xFFFBBF24).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                .padding(10.dp)
            ) {
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                Icon(imageVector = Icons.Default.TipsAndUpdates, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(16.dp))
                Text(
                  text = critique.proTip,
                  style = MaterialTheme.typography.bodySmall,
                  color = Color.White.copy(alpha = 0.9f)
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MetricRow(label: String, score: Int, color: Color) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
      Text(text = "$score%", style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
    }
    LinearProgressIndicator(
      progress = { score / 100f },
      modifier = Modifier
        .fillMaxWidth()
        .height(6.dp)
        .clip(RoundedCornerShape(3.dp)),
      color = color,
      trackColor = Color.White.copy(alpha = 0.1f)
    )
  }
}
