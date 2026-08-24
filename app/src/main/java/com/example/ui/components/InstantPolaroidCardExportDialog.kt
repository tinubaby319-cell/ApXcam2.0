package com.example.ui.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.MediaItem
import com.example.ui.theme.AiCyan
import com.example.ui.theme.HighDensityBackground
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensitySurface
import com.example.viewmodel.MainViewModel

@Composable
fun InstantPolaroidCardExportDialog(
  mediaItem: MediaItem,
  viewModel: MainViewModel,
  onDismiss: () -> Unit
) {
  var captionText by remember { mutableStateOf("Golden Hour Memories '26") }
  var locationText by remember { mutableStateOf("Sunset Blvd, Los Angeles") }
  var isExporting by remember { mutableStateOf(false) }
  var isSuccess by remember { mutableStateOf(false) }

  Dialog(onDismissRequest = onDismiss) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(24.dp)),
      colors = CardDefaults.cardColors(containerColor = Color(0xFF14141E))
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        // Title
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null, tint = Color(0xFFFBBF24))
          Text(
            text = "PRINT INSTAX POLAROID CARD",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold
          )
        }

        Text(
          text = "Generate a high-res, print-ready instant polaroid paper card with handwritten caption & location tag.",
          style = MaterialTheme.typography.bodySmall,
          color = Color.LightGray
        )

        // Caption Input
        OutlinedTextField(
          value = captionText,
          onValueChange = { captionText = it },
          label = { Text("Handwritten Note / Caption") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("polaroid_caption_input"),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AiCyan,
            unfocusedBorderColor = Color.Gray,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
          )
        )

        // Location Input
        OutlinedTextField(
          value = locationText,
          onValueChange = { locationText = it },
          label = { Text("Location Tag") },
          leadingIcon = { Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = Color.Gray) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("polaroid_location_input"),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AiCyan,
            unfocusedBorderColor = Color.Gray,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
          )
        )

        if (isSuccess) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(Color(0xFF22C55E).copy(alpha = 0.2f))
              .border(1.dp, Color(0xFF22C55E), RoundedCornerShape(12.dp))
              .padding(12.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color(0xFF4ADE80))
              Text("Polaroid Card exported to Gallery!", style = MaterialTheme.typography.bodyMedium, color = Color.White)
            }
          }
        }

        // Actions
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically
        ) {
          TextButton(onClick = onDismiss) {
            Text("Cancel", color = Color.LightGray)
          }
          Button(
            onClick = {
              isExporting = true
              viewModel.exportPolaroidPrintCard(mediaItem, captionText, locationText) {
                isExporting = false
                isSuccess = true
              }
            },
            enabled = !isExporting,
            colors = ButtonDefaults.buttonColors(containerColor = HighDensityPrimary),
            modifier = Modifier.testTag("polaroid_export_button")
          ) {
            if (isExporting) {
              CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
            } else {
              Text("Print Card", fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}
