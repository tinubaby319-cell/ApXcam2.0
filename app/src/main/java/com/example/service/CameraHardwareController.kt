package com.example.service

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.camera.core.Camera
import androidx.camera.core.CameraControl
import androidx.camera.core.CameraInfo
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.MeteringPointFactory
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.nio.ByteBuffer
import java.util.concurrent.Executors

class CameraHardwareController(private val context: Context) {

  private var cameraProvider: ProcessCameraProvider? = null
  private var camera: Camera? = null
  private var imageCapture: ImageCapture? = null
  private var videoCapture: VideoCapture<Recorder>? = null
  private var activeRecording: Recording? = null

  private val analysisExecutor = Executors.newSingleThreadExecutor()

  private val _isFlashSupported = MutableStateFlow(false)
  val isFlashSupported: StateFlow<Boolean> = _isFlashSupported.asStateFlow()

  private val _currentZoomRatio = MutableStateFlow(1.0f)
  val currentZoomRatio: StateFlow<Float> = _currentZoomRatio.asStateFlow()

  private val _minZoomRatio = MutableStateFlow(1.0f)
  val minZoomRatio: StateFlow<Float> = _minZoomRatio.asStateFlow()

  private val _maxZoomRatio = MutableStateFlow(5.0f)
  val maxZoomRatio: StateFlow<Float> = _maxZoomRatio.asStateFlow()

  private val _isTorchOn = MutableStateFlow(false)
  val isTorchOn: StateFlow<Boolean> = _isTorchOn.asStateFlow()

  private val _isRecordingVideo = MutableStateFlow(false)
  val isRecordingVideo: StateFlow<Boolean> = _isRecordingVideo.asStateFlow()

  // Real frame metrics from ImageAnalysis
  private val _frameLuminance = MutableStateFlow(128)
  val frameLuminance: StateFlow<Int> = _frameLuminance.asStateFlow()

  private val _realHistogram = MutableStateFlow(FloatArray(32) { 0.5f })
  val realHistogram: StateFlow<FloatArray> = _realHistogram.asStateFlow()

  fun bindCamera(
    lifecycleOwner: LifecycleOwner,
    previewView: PreviewView,
    lensFacing: Int = CameraSelector.LENS_FACING_BACK,
    onBound: (CameraInfo?, CameraControl?) -> Unit = { _, _ -> }
  ) {
    val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
    cameraProviderFuture.addListener({
      try {
        val provider = cameraProviderFuture.get()
        cameraProvider = provider

        val preview = Preview.Builder()
          .build()
          .also { it.surfaceProvider = previewView.surfaceProvider }

        val capture = ImageCapture.Builder()
          .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
          .build()
        imageCapture = capture

        val recorder = Recorder.Builder()
          .setQualitySelector(
            QualitySelector.fromOrderedList(
              listOf(Quality.FHD, Quality.HD, Quality.SD)
            )
          )
          .build()
        val vidCap = VideoCapture.withOutput(recorder)
        videoCapture = vidCap

        val imageAnalysis = ImageAnalysis.Builder()
          .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
          .build()
          .also { analysis ->
            analysis.setAnalyzer(analysisExecutor) { imageProxy ->
              analyzeFrame(imageProxy)
            }
          }

        val cameraSelector = CameraSelector.Builder()
          .requireLensFacing(lensFacing)
          .build()

        provider.unbindAll()

        val boundCamera = provider.bindToLifecycle(
          lifecycleOwner,
          cameraSelector,
          preview,
          capture,
          vidCap,
          imageAnalysis
        )

        camera = boundCamera
        val info = boundCamera.cameraInfo
        val control = boundCamera.cameraControl

        _isFlashSupported.value = info.hasFlashUnit()
        info.zoomState.observe(lifecycleOwner) { zoomState ->
          zoomState?.let {
            _currentZoomRatio.value = it.zoomRatio
            _minZoomRatio.value = it.minZoomRatio
            _maxZoomRatio.value = it.maxZoomRatio
          }
        }

        onBound(info, control)
      } catch (exc: Exception) {
        Log.e("CameraHardware", "Use case binding failed", exc)
      }
    }, ContextCompat.getMainExecutor(context))
  }

  private fun analyzeFrame(imageProxy: ImageProxy) {
    try {
      val plane = imageProxy.planes.firstOrNull()
      if (plane != null) {
        val buffer: ByteBuffer = plane.buffer
        val data = ByteArray(buffer.remaining())
        buffer.get(data)

        var sum = 0L
        val step = maxOf(1, data.size / 1024) // Fast sampling
        var count = 0
        val histBuckets = IntArray(32)

        for (i in 0 until data.size step step) {
          val pixel = data[i].toInt() and 0xFF
          sum += pixel
          val bucketIdx = (pixel * 31 / 255).coerceIn(0, 31)
          histBuckets[bucketIdx]++
          count++
        }

        if (count > 0) {
          val avgLum = (sum / count).toInt()
          _frameLuminance.value = avgLum

          val maxBucket = histBuckets.maxOrNull()?.coerceAtLeast(1) ?: 1
          val normalizedHist = FloatArray(32) { idx ->
            (histBuckets[idx].toFloat() / maxBucket.toFloat()).coerceIn(0.05f, 1.0f)
          }
          _realHistogram.value = normalizedHist
        }
      }
    } catch (e: Exception) {
      // Ignored
    } finally {
      imageProxy.close()
    }
  }

  fun setZoomRatio(ratio: Float) {
    val target = ratio.coerceIn(_minZoomRatio.value, _maxZoomRatio.value)
    camera?.cameraControl?.setZoomRatio(target)
  }

  fun setLinearZoom(zoomPercent: Float) {
    camera?.cameraControl?.setLinearZoom(zoomPercent.coerceIn(0f, 1f))
  }

  fun setExposureCompensation(ev: Float) {
    val info = camera?.cameraInfo ?: return
    val range = info.exposureState.exposureCompensationRange
    val step = info.exposureState.exposureCompensationStep.toFloat()
    if (step > 0f) {
      val targetIndex = (ev / step).toInt().coerceIn(range.lower, range.upper)
      camera?.cameraControl?.setExposureCompensationIndex(targetIndex)
    }
  }

  fun focusAtPoint(factory: MeteringPointFactory, x: Float, y: Float) {
    try {
      val point = factory.createPoint(x, y)
      val action = FocusMeteringAction.Builder(point).build()
      camera?.cameraControl?.startFocusAndMetering(action)
    } catch (e: Exception) {
      Log.e("CameraHardware", "Focus failed", e)
    }
  }

  fun toggleTorch(enable: Boolean) {
    if (_isFlashSupported.value) {
      camera?.cameraControl?.enableTorch(enable)
      _isTorchOn.value = enable
    }
  }

  fun takePhoto(
    onSuccess: (Uri, String) -> Unit,
    onError: (Exception) -> Unit
  ) {
    val capture = imageCapture ?: run {
      onError(IllegalStateException("Camera capture not initialized"))
      return
    }

    val fileName = "IMG_${System.currentTimeMillis()}.JPG"
    val contentValues = ContentValues().apply {
      put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
      put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/SpectraAI")
      }
    }

    val outputOptions = ImageCapture.OutputFileOptions.Builder(
      context.contentResolver,
      MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
      contentValues
    ).build()

    capture.takePicture(
      outputOptions,
      ContextCompat.getMainExecutor(context),
      object : ImageCapture.OnImageSavedCallback {
        override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
          val savedUri = outputFileResults.savedUri ?: run {
            val file = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), fileName)
            Uri.fromFile(file)
          }
          onSuccess(savedUri, fileName)
        }

        override fun onError(exception: ImageCaptureException) {
          onError(exception)
        }
      }
    )
  }

  fun startVideoRecording(
    onVideoSaved: (Uri, String, Int) -> Unit,
    onError: (Exception) -> Unit
  ) {
    if (_isRecordingVideo.value || activeRecording != null) return
    val vidCap = videoCapture ?: run {
      onError(IllegalStateException("Video capture is not bound to the camera"))
      return
    }
    val fileName = "VID_${System.currentTimeMillis()}.mp4"

    val contentValues = ContentValues().apply {
      put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
      put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/SpectraAI")
        put(MediaStore.Video.Media.IS_PENDING, 1)
      }
    }

    val mediaStoreOutput = MediaStoreOutputOptions.Builder(
      context.contentResolver,
      MediaStore.Video.Media.EXTERNAL_CONTENT_URI
    ).setContentValues(contentValues).build()

    val startTime = System.currentTimeMillis()

    try {
      var pendingRecording = vidCap.output.prepareRecording(context, mediaStoreOutput)
      if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
        pendingRecording = pendingRecording.withAudioEnabled()
      }

      activeRecording = pendingRecording.start(ContextCompat.getMainExecutor(context)) { recordEvent ->
        when (recordEvent) {
          is VideoRecordEvent.Start -> {
            _isRecordingVideo.value = true
          }
          is VideoRecordEvent.Finalize -> {
            _isRecordingVideo.value = false
            if (!recordEvent.hasError()) {
              val durationSec = ((System.currentTimeMillis() - startTime) / 1000).toInt().coerceAtLeast(1)
              val uri = recordEvent.outputResults.outputUri
              publishVideo(uri)
              onVideoSaved(uri, fileName, durationSec)
            } else {
              val error = Exception("Video recording failed with error code: ${recordEvent.error}")
              Log.e("CameraHardware", error.message.orEmpty(), error)
              onError(error)
            }
            activeRecording = null
          }
        }
      }
    } catch (exception: Exception) {
      activeRecording = null
      _isRecordingVideo.value = false
      Log.e("CameraHardware", "Unable to start video recording", exception)
      onError(exception)
    }
  }

  private fun publishVideo(uri: Uri) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      runCatching {
        context.contentResolver.update(
          uri,
          ContentValues().apply { put(MediaStore.Video.Media.IS_PENDING, 0) },
          null,
          null
        )
      }.onFailure { Log.w("CameraHardware", "Could not publish video URI", it) }
    }
  }

  fun stopVideoRecording() {
    activeRecording?.stop()
    activeRecording = null
    _isRecordingVideo.value = false
  }

  fun shutdown() {
    analysisExecutor.shutdown()
    cameraProvider?.unbindAll()
  }
}
