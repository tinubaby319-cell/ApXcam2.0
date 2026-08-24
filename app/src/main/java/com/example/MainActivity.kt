package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.HighDensityBottomNav
import com.example.ui.screens.CameraScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.MediaViewerScreen
import com.example.ui.screens.PhotoEditorScreen
import com.example.ui.screens.RecipesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VideoEditorScreen
import com.example.ui.theme.HighDensityBackground
import com.example.ui.theme.HighDensityOnPrimaryContainer
import com.example.ui.theme.HighDensityOnSurfaceVariant
import com.example.ui.theme.HighDensityOutline
import com.example.ui.theme.HighDensityOutlineVariant
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensitySurface
import com.example.ui.theme.HighDensitySurfaceVariant
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        SpectraApp()
      }
    }
  }
}

@Composable
fun SpectraApp(viewModel: MainViewModel = viewModel()) {
  val context = LocalContext.current
  val uiState by viewModel.uiState.collectAsState()
  val mediaList by viewModel.mediaList.collectAsState()
  val recipes by viewModel.recipeList.collectAsState()

  // Permission Launcher for Camera & Audio
  var hasCameraPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    )
  }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestMultiplePermissions()
  ) { permissions ->
    hasCameraPermission = permissions[Manifest.permission.CAMERA] == true
  }

  LaunchedEffect(Unit) {
    if (!hasCameraPermission) {
      permissionLauncher.launch(
        arrayOf(
          Manifest.permission.CAMERA,
          Manifest.permission.RECORD_AUDIO
        )
      )
    }
  }

  val isFullscreenEditorOrViewer = uiState.activeScreen == AppScreen.MEDIA_VIEWER ||
      uiState.activeScreen == AppScreen.PHOTO_EDITOR ||
      uiState.activeScreen == AppScreen.VIDEO_EDITOR

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    topBar = {
      if (!isFullscreenEditorOrViewer && uiState.activeScreen != AppScreen.CAMERA) {
        HighDensityTopHeader(
          activeScreen = uiState.activeScreen,
          onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) }
        )
      }
    },
    bottomBar = {
      if (!isFullscreenEditorOrViewer) {
        HighDensityBottomNav(
          currentScreen = uiState.activeScreen,
          onNavigate = { viewModel.navigateTo(it) }
        )
      }
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      when (uiState.activeScreen) {
        AppScreen.CAMERA -> {
          CameraScreen(
            viewModel = viewModel,
            uiState = uiState,
            latestMedia = mediaList.firstOrNull()
          )
        }
        AppScreen.GALLERY -> {
          GalleryScreen(
            viewModel = viewModel,
            mediaList = mediaList
          )
        }
        AppScreen.MEDIA_VIEWER -> {
          uiState.selectedMediaItemForViewing?.let { item ->
            MediaViewerScreen(
              viewModel = viewModel,
              mediaList = mediaList,
              initialItem = item
            )
          } ?: run {
            GalleryScreen(viewModel = viewModel, mediaList = mediaList)
          }
        }
        AppScreen.PHOTO_EDITOR -> {
          uiState.editingMediaItem?.let { item ->
            PhotoEditorScreen(
              viewModel = viewModel,
              mediaItem = item
            )
          } ?: run {
            GalleryScreen(viewModel = viewModel, mediaList = mediaList)
          }
        }
        AppScreen.VIDEO_EDITOR -> {
          uiState.editingMediaItem?.let { item ->
            VideoEditorScreen(
              viewModel = viewModel,
              mediaItem = item
            )
          } ?: run {
            GalleryScreen(viewModel = viewModel, mediaList = mediaList)
          }
        }
        AppScreen.RECIPES, AppScreen.FILM_LAB -> {
          RecipesScreen(
            viewModel = viewModel,
            recipes = recipes
          )
        }
        AppScreen.SETTINGS -> {
          SettingsScreen(
            viewModel = viewModel,
            uiState = uiState
          )
        }
      }
    }
  }
}

@Composable
fun HighDensityTopHeader(
  activeScreen: AppScreen,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier
) {
  val title = when (activeScreen) {
    AppScreen.CAMERA -> "Spectra Camera"
    AppScreen.GALLERY -> "Media Library"
    AppScreen.RECIPES -> "Camera Recipes"
    AppScreen.SETTINGS -> "Spectra Settings"
    else -> "Spectra AI"
  }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .height(60.dp)
      .background(HighDensityBackground)
      .padding(horizontal = 16.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Box(
        modifier = Modifier
          .size(36.dp)
          .clip(CircleShape)
          .background(HighDensitySurfaceVariant.copy(alpha = 0.5f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.Menu,
          contentDescription = "Menu",
          tint = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.size(20.dp)
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface
      )
    }

    // User Avatar Badge (Design inspiration: JD in circle with eaddff container)
    Box(
      modifier = Modifier
        .testTag("header_user_avatar")
        .size(38.dp)
        .clip(CircleShape)
        .background(HighDensityPrimaryContainer)
        .clickable { onOpenSettings() },
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = "SP",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = HighDensityOnPrimaryContainer
      )
    }
  }
}
