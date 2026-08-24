package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.theme.HighDensitySurfaceVariant
import com.example.viewmodel.CameraUiState
import com.example.viewmodel.MainViewModel

@Composable
fun SettingsScreen(
  viewModel: MainViewModel,
  uiState: CameraUiState,
  modifier: Modifier = Modifier
) {
  var isRawCapture by remember { mutableStateOf(true) }
  var isHdrEnabled by remember { mutableStateOf(true) }
  var isAiVisionActive by remember { mutableStateOf(true) }
  var isHapticFeedback by remember { mutableStateOf(true) }
  var isAudioMetersEnabled by remember { mutableStateOf(true) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(HighDensityBackground)
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // 1. High Density Status Header
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .background(HighDensitySurface)
        .border(1.dp, HighDensityOutline, RoundedCornerShape(24.dp))
        .padding(16.dp)
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = "Spectra AI Diagnostics",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = "Real-time Telemetry & Hardware Engine",
              style = MaterialTheme.typography.bodySmall,
              color = HighDensityOnSurfaceVariant
            )
          }
          HighDensityStatusBadge(text = "HEALTHY", isSuccess = true)
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          HighDensityMetricCard(title = "Storage Free", value = "${String.format("%.1f", uiState.deviceCapabilities.freeStorageGb)} GB", modifier = Modifier.weight(1f))
          HighDensityMetricCard(title = "Thermal", value = "34°C", modifier = Modifier.weight(1f))
          HighDensityMetricCard(title = "Sensor", value = "48MP", modifier = Modifier.weight(1f))
        }
      }
    }

    // 2. Camera Configuration Group
    SettingsGroupCard(title = "PHOTO ENGINE", icon = Icons.Default.PhotoCamera) {
      SettingsToggleRow(
        title = "RAW DNG + Multi-frame Capture",
        subtitle = "Stores 14-bit uncompressed sensor data alongside JPEG",
        checked = isRawCapture,
        onCheckedChange = { isRawCapture = it }
      )
      SettingsToggleRow(
        title = "Smart Multi-Frame HDR",
        subtitle = "Ghost-free highlight recovery and shadow noise reduction",
        checked = isHdrEnabled,
        onCheckedChange = { isHdrEnabled = it }
      )
      SettingsToggleRow(
        title = "Haptic Shutter & Dials",
        subtitle = "Tactile mechanical vibration feedback on dials",
        checked = isHapticFeedback,
        onCheckedChange = { isHapticFeedback = it }
      )
    }

    // 3. Video Configuration Group
    SettingsGroupCard(title = "PRO VIDEO CAPABILITIES", icon = Icons.Default.Videocam) {
      SettingsInfoRow(title = "Maximum Resolution", value = "4K UHD (3840x2160)")
      SettingsInfoRow(title = "Frame Rates", value = "24p, 30p, 60p FPS")
      SettingsInfoRow(title = "Stabilization", value = "Optical + Enhanced EIS")
      SettingsToggleRow(
        title = "Real-time Audio VU Meters",
        subtitle = "Displays stereo clipping warnings and dB levels",
        checked = isAudioMetersEnabled,
        onCheckedChange = { isAudioMetersEnabled = it }
      )
    }

    // 4. AI & Vision Group
    SettingsGroupCard(title = "ON-DEVICE AI VISION & VOICE", icon = Icons.Default.Memory) {
      SettingsToggleRow(
        title = "Voice Command Shutter (\"Cheese\" / \"Snap\")",
        subtitle = "Hands-free voice recognition shutter trigger for tripods & selfies",
        checked = uiState.isVoiceShutterActive,
        onCheckedChange = { viewModel.toggleVoiceShutter() }
      )
      SettingsToggleRow(
        title = "Rule-of-Thirds Composition Analyzer",
        subtitle = "Continuous 20 FPS scene framing feedback",
        checked = isAiVisionActive,
        onCheckedChange = {
          isAiVisionActive = it
          viewModel.toggleAiAssistant()
        }
      )
      SettingsInfoRow(title = "AI Pose Silhouette Guides", value = "${com.example.model.PoseGuide.entries.size - 1} Pose Models")
      SettingsInfoRow(title = "Scene Classification", value = "9 Real-time Models")
      SettingsInfoRow(title = "Privacy Mode", value = "100% On-Device Neural")
    }

    // 5. About Spectra AI
    SettingsGroupCard(title = "SYSTEM INFO", icon = Icons.Default.Info) {
      SettingsInfoRow(title = "Architecture", value = "Spectra AI Camera v2.4")
      SettingsInfoRow(title = "Design Theme", value = "High Density M3")
      SettingsInfoRow(title = "Color Engine", value = "GPU 3D Film LUT Matrix")
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}

@Composable
fun SettingsGroupCard(
  title: String,
  icon: ImageVector,
  content: @Composable () -> Unit
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .background(Color.White)
      .border(1.dp, HighDensityOutlineVariant, RoundedCornerShape(20.dp))
      .padding(16.dp)
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Icon(imageVector = icon, contentDescription = null, tint = HighDensityPrimary, modifier = Modifier.size(18.dp))
        Text(
          text = title,
          style = MaterialTheme.typography.labelSmall,
          color = HighDensityOnSurfaceVariant,
          letterSpacing = 1.sp,
          fontWeight = FontWeight.Bold
        )
      }
      content()
    }
  }
}

@Composable
fun SettingsToggleRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
      Text(text = title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
      Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = HighDensityOnSurfaceVariant)
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(
        checkedThumbColor = HighDensityPrimary,
        checkedTrackColor = HighDensityPrimaryContainer
      )
    )
  }
}

@Composable
fun SettingsInfoRow(
  title: String,
  value: String
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(text = title, style = MaterialTheme.typography.bodySmall, color = HighDensityOnSurfaceVariant)
    Text(
      text = value,
      style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
      color = HighDensityPrimary,
      fontWeight = FontWeight.Bold
    )
  }
}
