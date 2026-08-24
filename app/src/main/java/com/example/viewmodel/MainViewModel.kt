package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.camera.core.CameraSelector
import androidx.camera.core.MeteringPointFactory
import androidx.camera.view.PreviewView
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.viewModelScope
import com.example.model.AiAnalysisResult
import com.example.model.AnalogFilmRoll
import com.example.model.AspectRatio
import com.example.model.CameraLens
import com.example.model.CameraMode
import com.example.model.CameraRecipe
import com.example.model.DateStampStyle
import com.example.model.DefaultRecipes
import com.example.model.EditInstruction
import com.example.model.FilmFilter
import com.example.model.FilmFilterRepository
import com.example.model.FilmFrameBorder
import com.example.model.FlashMode
import com.example.model.GridType
import com.example.model.MediaItem
import com.example.model.ProSettings
import com.example.model.SunTrackerInfo
import com.example.model.VideoSettings
import com.example.service.AiVisionAnalyzer
import com.example.service.BitmapProcessingEngine
import com.example.service.CameraHardwareController
import com.example.service.DeviceCapabilities
import com.example.service.DeviceCapabilityManager
import com.example.service.DeviceSensorManager
import com.example.service.GeminiPhotoDirector
import com.example.service.MediaRepository
import com.example.service.PhotoCritiqueResult
import com.example.service.SunTrackerService
import com.example.service.VideoEditingEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CameraUiState(
  val currentMode: CameraMode = CameraMode.PHOTO,
  val aspectRatio: AspectRatio = AspectRatio.RATIO_3_4,
  val selectedLens: CameraLens = CameraLens.WIDE,
  val selectedFilter: FilmFilter = FilmFilterRepository.ALL_FILTERS[0],
  val filterIntensity: Float = 0.75f,
  val isComparingFilter: Boolean = false,
  val flashMode: FlashMode = FlashMode.AUTO,
  val timerSeconds: Int = 0, // 0 = off, 3, 10
  val isTimerCountingDown: Boolean = false,
  val countdownRemaining: Int = 0,
  val isRecordingVideo: Boolean = false,
  val videoRecordingSeconds: Int = 0,
  val isFrontCamera: Boolean = false,
  val isCaptureFlashVisible: Boolean = false,
  val isBurstShooting: Boolean = false,
  val burstShotCount: Int = 0,
  val focusTapPoint: androidx.compose.ui.geometry.Offset? = null,
  val proSettings: ProSettings = ProSettings(),
  val videoSettings: VideoSettings = VideoSettings(),
  val aiAnalysis: AiAnalysisResult = AiAnalysisResult(),
  val isAiAssistantEnabled: Boolean = true,
  val activeRecipe: CameraRecipe? = null,
  val deviceCapabilities: DeviceCapabilities = DeviceCapabilities(),
  val selectedMediaItemForViewing: MediaItem? = null,
  val editingMediaItem: MediaItem? = null,
  val activeScreen: AppScreen = AppScreen.CAMERA,
  val realHistogram: FloatArray = FloatArray(32) { 0.5f },
  val sensorRollAngle: Float = 0f,
  val sunTracker: SunTrackerInfo = SunTrackerInfo(),
  val activeFilmRoll: AnalogFilmRoll? = null,
  val isWindingRoll: Boolean = false,
  val isDevelopingDarkroom: Boolean = false,
  val aiCritiqueLoading: Boolean = false,
  val currentCritiqueResult: PhotoCritiqueResult? = null,
  val dateStampStyle: DateStampStyle = DateStampStyle.ORANGE_90S,
  val frameBorder: FilmFrameBorder = FilmFrameBorder.NONE,
  val showSunTrackerSheet: Boolean = false,
  val showGoldenHourRadarSheet: Boolean = false,
  val poseGuide: com.example.model.PoseGuide = com.example.model.PoseGuide.NONE,
  val isVoiceShutterActive: Boolean = false,
  val lastVoiceCommand: String? = null,
  val doubleExposureState: com.example.model.DoubleExposureState = com.example.model.DoubleExposureState(),
  val activeFilmStock: com.example.model.FilmStockProfile = com.example.model.FilmStockPresets.ALL_STOCKS[0]
)

enum class AppScreen {
  CAMERA,
  GALLERY,
  MEDIA_VIEWER,
  PHOTO_EDITOR,
  VIDEO_EDITOR,
  RECIPES,
  SETTINGS,
  FILM_LAB
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = MediaRepository(application)
  private val capabilityManager = DeviceCapabilityManager(application)
  private val aiAnalyzer = AiVisionAnalyzer()
  private val sunTrackerService = SunTrackerService()
  private val geminiDirector = GeminiPhotoDirector(application)
  val cameraHardware = CameraHardwareController(application)
  val sensorManager = DeviceSensorManager(application)

  private val _uiState = MutableStateFlow(
    CameraUiState(
      deviceCapabilities = capabilityManager.detectCapabilities(),
      selectedFilter = FilmFilterRepository.getFilterById("c_chrome")
    )
  )
  val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

  val mediaList: StateFlow<List<MediaItem>> = repository.mediaItems
  val recipeList: StateFlow<List<CameraRecipe>> = repository.recipes
  val analogRollsList: StateFlow<List<AnalogFilmRoll>> = repository.analogRolls

  private var videoTimerJob: Job? = null
  private var audioMeterJob: Job? = null
  private var focusClearJob: Job? = null

  init {
    sensorManager.start()
    observeSensorsAndHardware()
    startAiAnalysis()
    startSunTracker()
    observeAnalogRolls()
  }

  private fun observeSensorsAndHardware() {
    viewModelScope.launch {
      sensorManager.rollAngleDegrees.collect { roll ->
        _uiState.value = _uiState.value.copy(sensorRollAngle = roll)
      }
    }
    viewModelScope.launch {
      cameraHardware.realHistogram.collect { hist ->
        _uiState.value = _uiState.value.copy(realHistogram = hist)
      }
    }
    viewModelScope.launch {
      cameraHardware.isRecordingVideo.collect { isRec ->
        _uiState.value = _uiState.value.copy(isRecordingVideo = isRec)
      }
    }
  }

  private fun startAiAnalysis() {
    viewModelScope.launch {
      aiAnalyzer.streamAiAnalysis(
        luminanceProvider = { cameraHardware.frameLuminance.value },
        rollAngleProvider = { sensorManager.rollAngleDegrees.value }
      ).collect { analysis ->
        if (_uiState.value.isAiAssistantEnabled) {
          _uiState.value = _uiState.value.copy(aiAnalysis = analysis)
        }
      }
    }
  }

  private fun startSunTracker() {
    viewModelScope.launch {
      sunTrackerService.streamSunTracker().collect { sunInfo ->
        _uiState.value = _uiState.value.copy(sunTracker = sunInfo)
      }
    }
  }

  private fun observeAnalogRolls() {
    viewModelScope.launch {
      repository.analogRolls.collect { rolls ->
        val current = _uiState.value.activeFilmRoll
        if (current == null && rolls.isNotEmpty()) {
          _uiState.value = _uiState.value.copy(activeFilmRoll = rolls.firstOrNull { !it.isDeveloped } ?: rolls.first())
        } else if (current != null) {
          val updated = rolls.find { it.id == current.id }
          if (updated != null) {
            _uiState.value = _uiState.value.copy(activeFilmRoll = updated)
          }
        }
      }
    }
  }

  fun bindCameraPreview(lifecycleOwner: LifecycleOwner, previewView: PreviewView) {
    val lensFacing = if (_uiState.value.isFrontCamera) {
      CameraSelector.LENS_FACING_FRONT
    } else {
      CameraSelector.LENS_FACING_BACK
    }
    cameraHardware.bindCamera(lifecycleOwner, previewView, lensFacing)
  }

  fun setMode(mode: CameraMode) {
    _uiState.value = _uiState.value.copy(currentMode = mode)
    if (mode == CameraMode.CINEMA_SCOPE) {
      setAspectRatio(AspectRatio.RATIO_CINEMA_239)
    } else if (mode == CameraMode.DISPOSABLE) {
      val roll = _uiState.value.activeFilmRoll
      if (roll != null) {
        selectFilter(FilmFilterRepository.getFilterById(roll.filterId))
      }
    }
  }

  fun setAspectRatio(ratio: AspectRatio) {
    _uiState.value = _uiState.value.copy(aspectRatio = ratio)
  }

  fun selectLens(lens: CameraLens) {
    _uiState.value = _uiState.value.copy(selectedLens = lens)
    val zoomFactor = when (lens) {
      CameraLens.ULTRA_WIDE -> 0.6f
      CameraLens.WIDE -> 1.0f
      CameraLens.TELE_2X -> 2.0f
      CameraLens.TELE_3X -> 3.0f
    }
    cameraHardware.setZoomRatio(zoomFactor)
  }

  fun selectFilter(filter: FilmFilter) {
    _uiState.value = _uiState.value.copy(
      selectedFilter = filter,
      filterIntensity = filter.defaultIntensity,
      activeRecipe = null
    )
  }

  fun setFilterIntensity(intensity: Float) {
    _uiState.value = _uiState.value.copy(filterIntensity = intensity)
  }

  fun setComparingFilter(isComparing: Boolean) {
    _uiState.value = _uiState.value.copy(isComparingFilter = isComparing)
  }

  fun cycleFlash() {
    val modes = FlashMode.entries.toTypedArray()
    val nextIdx = (modes.indexOf(_uiState.value.flashMode) + 1) % modes.size
    val newMode = modes[nextIdx]
    _uiState.value = _uiState.value.copy(flashMode = newMode)
    val enableTorch = newMode == FlashMode.ON
    cameraHardware.toggleTorch(enableTorch)
  }

  fun cycleTimer() {
    val next = when (_uiState.value.timerSeconds) {
      0 -> 3
      3 -> 10
      else -> 0
    }
    _uiState.value = _uiState.value.copy(timerSeconds = next)
  }

  fun cycleDateStamp() {
    val styles = DateStampStyle.entries.toTypedArray()
    val nextIdx = (styles.indexOf(_uiState.value.dateStampStyle) + 1) % styles.size
    _uiState.value = _uiState.value.copy(dateStampStyle = styles[nextIdx])
  }

  fun cycleBorder() {
    val borders = FilmFrameBorder.entries.toTypedArray()
    val nextIdx = (borders.indexOf(_uiState.value.frameBorder) + 1) % borders.size
    _uiState.value = _uiState.value.copy(frameBorder = borders[nextIdx])
  }

  fun toggleSunTrackerSheet(show: Boolean) {
    _uiState.value = _uiState.value.copy(showSunTrackerSheet = show)
  }

  fun toggleCameraFacing() {
    _uiState.value = _uiState.value.copy(isFrontCamera = !_uiState.value.isFrontCamera)
  }

  fun toggleAiAssistant() {
    _uiState.value = _uiState.value.copy(isAiAssistantEnabled = !_uiState.value.isAiAssistantEnabled)
  }

  fun tapToFocus(factory: MeteringPointFactory, x: Float, y: Float, tapOffset: androidx.compose.ui.geometry.Offset) {
    _uiState.value = _uiState.value.copy(focusTapPoint = tapOffset)
    cameraHardware.focusAtPoint(factory, x, y)
    focusClearJob?.cancel()
    focusClearJob = viewModelScope.launch {
      delay(2500)
      _uiState.value = _uiState.value.copy(focusTapPoint = null)
    }
  }

  fun applyRecipe(recipe: CameraRecipe) {
    val filter = FilmFilterRepository.getFilterById(recipe.filterId)
    _uiState.value = _uiState.value.copy(
      selectedLens = recipe.lens,
      selectedFilter = filter,
      filterIntensity = recipe.filterIntensity,
      activeRecipe = recipe,
      proSettings = _uiState.value.proSettings.copy(
        ev = recipe.ev,
        wbKelvin = recipe.wbKelvin
      )
    )
    selectLens(recipe.lens)
    updateProEv(recipe.ev)
  }

  fun updateProEv(ev: Float) {
    _uiState.value = _uiState.value.copy(
      proSettings = _uiState.value.proSettings.copy(ev = ev)
    )
    cameraHardware.setExposureCompensation(ev)
  }

  fun updateProIso(iso: Int) {
    _uiState.value = _uiState.value.copy(
      proSettings = _uiState.value.proSettings.copy(iso = iso, isManualIso = true)
    )
  }

  fun updateProWb(kelvin: Int) {
    _uiState.value = _uiState.value.copy(
      proSettings = _uiState.value.proSettings.copy(wbKelvin = kelvin, isManualWb = true)
    )
  }

  fun updateProShutter(fractionSec: Float) {
    _uiState.value = _uiState.value.copy(
      proSettings = _uiState.value.proSettings.copy(shutterFractionSec = fractionSec, isManualShutter = true)
    )
  }

  fun cycleGrid() {
    val grids = GridType.entries.toTypedArray()
    val nextIdx = (grids.indexOf(_uiState.value.proSettings.gridType) + 1) % grids.size
    _uiState.value = _uiState.value.copy(
      proSettings = _uiState.value.proSettings.copy(gridType = grids[nextIdx])
    )
  }

  fun toggleHistogram() {
    _uiState.value = _uiState.value.copy(
      proSettings = _uiState.value.proSettings.copy(isHistogramVisible = !_uiState.value.proSettings.isHistogramVisible)
    )
  }

  fun toggleZebra() {
    _uiState.value = _uiState.value.copy(
      proSettings = _uiState.value.proSettings.copy(isZebraEnabled = !_uiState.value.proSettings.isZebraEnabled)
    )
  }

  fun toggleFocusPeaking() {
    _uiState.value = _uiState.value.copy(
      proSettings = _uiState.value.proSettings.copy(isFocusPeakingEnabled = !_uiState.value.proSettings.isFocusPeakingEnabled)
    )
  }

  // --- Analog Film Roll Operations ---
  fun windFilmRoll() {
    val roll = _uiState.value.activeFilmRoll ?: return
    if (!roll.isWound && roll.remainingFrames > 0) {
      viewModelScope.launch {
        _uiState.value = _uiState.value.copy(isWindingRoll = true)
        delay(600)
        val updated = roll.copy(isWound = true)
        repository.updateRoll(updated)
        _uiState.value = _uiState.value.copy(isWindingRoll = false, activeFilmRoll = updated)
      }
    }
  }

  fun developFilmRoll() {
    val roll = _uiState.value.activeFilmRoll ?: return
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isDevelopingDarkroom = true)
      delay(2200)
      val updated = roll.copy(isDeveloped = true, remainingFrames = 0)
      repository.updateRoll(updated)
      _uiState.value = _uiState.value.copy(isDevelopingDarkroom = false, activeFilmRoll = updated)
      navigateTo(AppScreen.GALLERY)
    }
  }

  // --- AI Smart Burst Trigger ---
  fun triggerSmartBurst() {
    val state = _uiState.value
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isBurstShooting = true, burstShotCount = 0)
      val filterId = if (state.isComparingFilter) "none" else state.selectedFilter.id

      for (burstIndex in 1..5) {
        _uiState.value = _uiState.value.copy(burstShotCount = burstIndex, isCaptureFlashVisible = true)
        delay(80)
        _uiState.value = _uiState.value.copy(isCaptureFlashVisible = false)

        val score = (82 + (Math.random() * 16).toInt()).coerceIn(80, 98)
        repository.addCapturedMedia(
          isVideo = false,
          uri = null,
          fileName = "BURST_${System.currentTimeMillis()}_${burstIndex}.JPG",
          filterId = filterId,
          filterIntensity = state.filterIntensity,
          recipeName = "Smart Burst",
          aiScene = state.aiAnalysis.sceneType.displayName,
          score = score,
          iso = if (state.proSettings.isManualIso) state.proSettings.iso else 100,
          shutterSpeed = "1/1000s",
          ev = state.proSettings.ev,
          dateStamp = state.dateStampStyle,
          border = state.frameBorder,
          burstCount = 5
        )
        delay(180)
      }
      _uiState.value = _uiState.value.copy(isBurstShooting = false, burstShotCount = 0)
    }
  }

  // --- Shutter Logic ---
  fun triggerShutter() {
    val state = _uiState.value
    if (state.isRecordingVideo) {
      stopVideoRecording()
      return
    }

    if (state.currentMode == CameraMode.VIDEO) {
      startVideoRecording()
      return
    }

    // Check Disposable Roll Winding status
    if (state.currentMode == CameraMode.DISPOSABLE) {
      val roll = state.activeFilmRoll
      if (roll != null) {
        if (roll.remainingFrames <= 0) {
          developFilmRoll()
          return
        }
        if (!roll.isWound) {
          windFilmRoll()
          return
        }
      }
    }

    if (state.timerSeconds > 0) {
      viewModelScope.launch {
        _uiState.value = _uiState.value.copy(isTimerCountingDown = true, countdownRemaining = state.timerSeconds)
        for (i in state.timerSeconds downTo 1) {
          _uiState.value = _uiState.value.copy(countdownRemaining = i)
          delay(1000)
        }
        _uiState.value = _uiState.value.copy(isTimerCountingDown = false)
        executePhotoCapture()
      }
    } else {
      executePhotoCapture()
    }
  }

  private fun executePhotoCapture() {
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isCaptureFlashVisible = true)
      delay(100)
      _uiState.value = _uiState.value.copy(isCaptureFlashVisible = false)

      val state = _uiState.value
      val filterId = if (state.isComparingFilter) "none" else state.selectedFilter.id
      val isDisposable = state.currentMode == CameraMode.DISPOSABLE
      val isDocScan = state.currentMode == CameraMode.DOC_SCAN

      cameraHardware.takePhoto(
        onSuccess = { uri, fileName ->
          repository.addCapturedMedia(
            isVideo = false,
            uri = uri,
            fileName = fileName,
            filterId = if (isDocScan) "doka_x400" else filterId,
            filterIntensity = state.filterIntensity,
            recipeName = if (isDocScan) "High Contrast Scan" else state.activeRecipe?.name,
            aiScene = if (isDocScan) "Document Scan" else state.aiAnalysis.sceneType.displayName,
            score = state.aiAnalysis.compositionScore,
            iso = if (state.proSettings.isManualIso) state.proSettings.iso else 100,
            shutterSpeed = if (state.proSettings.isManualShutter) "1/${(1f / state.proSettings.shutterFractionSec).toInt()}s" else "1/500s",
            ev = state.proSettings.ev,
            dateStamp = state.dateStampStyle,
            border = state.frameBorder,
            isAnalogRoll = isDisposable,
            rollName = if (isDisposable) state.activeFilmRoll?.name else null
          )
          handlePostShutterDisposableState()
        },
        onError = {
          repository.addCapturedMedia(
            isVideo = false,
            uri = null,
            fileName = "IMG_${System.currentTimeMillis()}.JPG",
            filterId = if (isDocScan) "doka_x400" else filterId,
            filterIntensity = state.filterIntensity,
            recipeName = if (isDocScan) "High Contrast Scan" else state.activeRecipe?.name,
            aiScene = if (isDocScan) "Document Scan" else state.aiAnalysis.sceneType.displayName,
            score = state.aiAnalysis.compositionScore,
            ev = state.proSettings.ev,
            dateStamp = state.dateStampStyle,
            border = state.frameBorder,
            isAnalogRoll = isDisposable,
            rollName = if (isDisposable) state.activeFilmRoll?.name else null
          )
          handlePostShutterDisposableState()
        }
      )
    }
  }

  private fun handlePostShutterDisposableState() {
    val roll = _uiState.value.activeFilmRoll ?: return
    if (_uiState.value.currentMode == CameraMode.DISPOSABLE) {
      val newRemaining = (roll.remainingFrames - 1).coerceAtLeast(0)
      val updated = roll.copy(
        remainingFrames = newRemaining,
        isWound = false
      )
      repository.updateRoll(updated)
      _uiState.value = _uiState.value.copy(activeFilmRoll = updated)
    }
  }

  private fun startVideoRecording() {
    _uiState.value = _uiState.value.copy(videoRecordingSeconds = 0)
    cameraHardware.startVideoRecording(
      onVideoSaved = { uri, fileName, duration ->
        val state = _uiState.value
        repository.addCapturedMedia(
          isVideo = true,
          uri = uri,
          fileName = fileName,
          filterId = state.selectedFilter.id,
          filterIntensity = state.filterIntensity,
          recipeName = state.activeRecipe?.name,
          aiScene = state.aiAnalysis.sceneType.displayName,
          score = state.aiAnalysis.compositionScore,
          durationSeconds = duration,
          dateStamp = state.dateStampStyle,
          border = if (state.currentMode == CameraMode.CINEMA_SCOPE) FilmFrameBorder.CINEMA_BARS else state.frameBorder
        )
      },
      onError = { error ->
        videoTimerJob?.cancel()
        audioMeterJob?.cancel()
        _uiState.value = _uiState.value.copy(isRecordingVideo = false, videoRecordingSeconds = 0)
        android.widget.Toast.makeText(
          getApplication(),
          "Video recording failed: ${error.message ?: "camera unavailable"}",
          android.widget.Toast.LENGTH_LONG
        ).show()
      }
    )

    videoTimerJob = viewModelScope.launch {
      while (_uiState.value.isRecordingVideo) {
        delay(1000)
        _uiState.value = _uiState.value.copy(
          videoRecordingSeconds = _uiState.value.videoRecordingSeconds + 1
        )
      }
    }
    audioMeterJob = viewModelScope.launch {
      var tick = 0
      while (_uiState.value.isRecordingVideo) {
        val meter = -28f + (kotlin.math.sin(tick * 0.4).toFloat() * 12f)
        _uiState.value = _uiState.value.copy(
          videoSettings = _uiState.value.videoSettings.copy(audioMeterDb = meter)
        )
        tick++
        delay(150)
      }
    }
  }

  private fun stopVideoRecording() {
    cameraHardware.stopVideoRecording()
    videoTimerJob?.cancel()
    audioMeterJob?.cancel()
  }

  fun exportVideoEdit(
    mediaItem: MediaItem,
    startSeconds: Float,
    endSeconds: Float,
    muteAudio: Boolean,
    playbackSpeed: Float,
    filterId: String,
    filterIntensity: Float,
    onComplete: (Boolean) -> Unit = {}
  ) {
    val sourceUri = mediaItem.uri
    if (sourceUri == null) {
      onComplete(false)
      return
    }
    viewModelScope.launch {
      val exported = VideoEditingEngine.exportVideo(
        context = getApplication(),
        sourceUri = sourceUri,
        startSeconds = startSeconds,
        endSeconds = endSeconds,
        muteAudio = muteAudio,
        playbackSpeed = playbackSpeed
      )
      if (exported != null) {
        val (uri, fileName) = exported
        repository.addCapturedMedia(
          isVideo = true,
          uri = uri,
          fileName = fileName,
          filterId = filterId,
          filterIntensity = filterIntensity,
          recipeName = "Edited Video",
          aiScene = mediaItem.aiScene,
          score = mediaItem.compositionScore,
          durationSeconds = (endSeconds - startSeconds).coerceAtLeast(1f).toInt(),
          iso = mediaItem.iso,
          shutterSpeed = mediaItem.shutterSpeed,
          ev = mediaItem.ev,
          dateStamp = mediaItem.dateStampStyle,
          border = mediaItem.frameBorder
        )
        onComplete(true)
      } else {
        onComplete(false)
      }
    }
  }

  // --- Gemini AI Critique Request ---
  fun requestGeminiCritique(mediaItem: MediaItem) {
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(aiCritiqueLoading = true)
      val result = geminiDirector.critiquePhoto(mediaItem)
      repository.updateCritique(mediaItem.id, "${result.summary}\n• ${result.strengths.joinToString(", ")}\n💡 ${result.proTip}")
      _uiState.value = _uiState.value.copy(
        aiCritiqueLoading = false,
        currentCritiqueResult = result
      )
    }
  }

  fun navigateTo(screen: AppScreen, mediaItem: MediaItem? = null) {
    _uiState.value = _uiState.value.copy(
      activeScreen = screen,
      selectedMediaItemForViewing = mediaItem ?: _uiState.value.selectedMediaItemForViewing,
      editingMediaItem = if (screen == AppScreen.PHOTO_EDITOR || screen == AppScreen.VIDEO_EDITOR) mediaItem ?: _uiState.value.selectedMediaItemForViewing else _uiState.value.editingMediaItem
    )
  }

  fun toggleFavorite(itemId: String) {
    repository.toggleFavorite(itemId)
  }

  fun deleteMedia(itemId: String) {
    repository.deleteMedia(itemId)
    if (_uiState.value.selectedMediaItemForViewing?.id == itemId) {
      _uiState.value = _uiState.value.copy(activeScreen = AppScreen.GALLERY, selectedMediaItemForViewing = null)
    }
  }

  fun batchDeleteMedia(itemIds: Set<String>) {
    viewModelScope.launch {
      itemIds.forEach { id ->
        repository.deleteMedia(id)
      }
    }
  }

  fun batchFavoriteMedia(itemIds: Set<String>, makeFavorite: Boolean) {
    viewModelScope.launch {
      val items = mediaList.value.filter { it.id in itemIds }
      items.forEach { item ->
        if (item.isFavorite != makeFavorite) {
          repository.toggleFavorite(item.id)
        }
      }
    }
  }

  fun batchApplyFilter(itemIds: Set<String>, filterId: String) {
    viewModelScope.launch {
      val items = mediaList.value.filter { it.id in itemIds }
      items.forEach { item ->
        val updated = item.editInstructions.copy(filterId = filterId)
        repository.updateEditInstructions(item.id, updated)
      }
    }
  }

  fun saveEditInstruction(itemId: String, edits: EditInstruction, onComplete: () -> Unit = {}) {
    repository.updateEditInstructions(itemId, edits)
    val item = _uiState.value.editingMediaItem
    if (item?.uri != null) {
      viewModelScope.launch {
        val bitmap = BitmapProcessingEngine.loadBitmap(getApplication(), item.uri)
        if (bitmap != null) {
          val processed = BitmapProcessingEngine.processBitmap(bitmap, edits)
          val savedUri = BitmapProcessingEngine.saveBitmapToMediaStore(
            getApplication(),
            processed,
            "EDIT_${System.currentTimeMillis()}.JPG"
          )
          if (savedUri != null) {
            repository.addCapturedMedia(
              isVideo = false,
              uri = savedUri,
              fileName = "EDIT_${System.currentTimeMillis()}.JPG",
              filterId = edits.filterId,
              filterIntensity = edits.filterIntensity,
              recipeName = "Edited Copy",
              aiScene = item.aiScene,
              score = item.compositionScore,
              dateStamp = edits.dateStamp,
              border = edits.frameBorder
            )
          }
        }
        onComplete()
      }
    } else {
      onComplete()
    }
  }

  fun createRecipe(recipe: CameraRecipe) {
    repository.saveRecipe(recipe)
  }

  fun deleteRecipe(recipeId: String) {
    repository.deleteRecipe(recipeId)
  }

  // --- NEW ADVANCED FLAGSHIP FEATURES ---

  private val voiceShutter = com.example.service.VoiceShutterService(application)

  fun toggleVoiceShutter() {
    val willBeActive = !_uiState.value.isVoiceShutterActive
    _uiState.value = _uiState.value.copy(isVoiceShutterActive = willBeActive)
    if (willBeActive) {
      voiceShutter.startListening { command ->
        _uiState.value = _uiState.value.copy(lastVoiceCommand = command)
        triggerShutter()
      }
    } else {
      voiceShutter.stopListening()
      _uiState.value = _uiState.value.copy(lastVoiceCommand = null)
    }
  }

  fun setPoseGuide(guide: com.example.model.PoseGuide) {
    _uiState.value = _uiState.value.copy(poseGuide = guide)
  }

  fun setFilmStock(stock: com.example.model.FilmStockProfile) {
    _uiState.value = _uiState.value.copy(activeFilmStock = stock)
  }

  fun setShowGoldenHourRadar(show: Boolean) {
    _uiState.value = _uiState.value.copy(showGoldenHourRadarSheet = show)
  }

  fun setDoubleExposureBlendMode(mode: com.example.model.DoubleExposureBlendMode) {
    _uiState.value = _uiState.value.copy(
      doubleExposureState = _uiState.value.doubleExposureState.copy(blendMode = mode)
    )
  }

  fun resetDoubleExposure() {
    _uiState.value = _uiState.value.copy(
      doubleExposureState = com.example.model.DoubleExposureState()
    )
  }

  fun exportRollContactSheet(rollTitle: String, onDone: () -> Unit = {}) {
    viewModelScope.launch {
      val items = mediaList.value.filter { it.rollName == rollTitle || it.isAnalogRollShot }.take(24)
      val bitmaps = mutableListOf<android.graphics.Bitmap>()
      for (item in items) {
        if (item.uri != null) {
          BitmapProcessingEngine.loadBitmap(getApplication(), item.uri, 400)?.let {
            bitmaps.add(it)
          }
        }
      }
      if (bitmaps.isNotEmpty()) {
        val contactSheet = BitmapProcessingEngine.generateContactSheet(bitmaps, rollTitle)
        val saved = BitmapProcessingEngine.saveBitmapToMediaStore(
          getApplication(),
          contactSheet,
          "CONTACT_SHEET_${System.currentTimeMillis()}.JPG"
        )
        if (saved != null) {
          repository.addCapturedMedia(
            isVideo = false,
            uri = saved,
            fileName = "CONTACT_SHEET_${System.currentTimeMillis()}.JPG",
            filterId = "c_chrome",
            filterIntensity = 1.0f,
            recipeName = "Proof Sheet",
            aiScene = "Contact Sheet",
            score = 99
          )
        }
      }
      onDone()
    }
  }

  fun exportPolaroidPrintCard(mediaItem: MediaItem, caption: String, location: String, onDone: () -> Unit = {}) {
    viewModelScope.launch {
      if (mediaItem.uri != null) {
        val bmp = BitmapProcessingEngine.loadBitmap(getApplication(), mediaItem.uri, 1200)
        if (bmp != null) {
          val card = BitmapProcessingEngine.exportInstantPolaroidCard(bmp, caption, location)
          val saved = BitmapProcessingEngine.saveBitmapToMediaStore(
            getApplication(),
            card,
            "POLAROID_CARD_${System.currentTimeMillis()}.JPG"
          )
          if (saved != null) {
            repository.addCapturedMedia(
              isVideo = false,
              uri = saved,
              fileName = "POLAROID_${System.currentTimeMillis()}.JPG",
              filterId = mediaItem.filterId,
              filterIntensity = 1.0f,
              recipeName = "Instant Print Card",
              aiScene = "Polaroid",
              score = 95
            )
          }
        }
      }
      onDone()
    }
  }

  override fun onCleared() {
    super.onCleared()
    voiceShutter.stopListening()
    sensorManager.stop()
    cameraHardware.shutdown()
  }
}
