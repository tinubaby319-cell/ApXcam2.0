package com.example.service

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class VoiceShutterService(private val context: Context) {

  private var speechRecognizer: SpeechRecognizer? = null
  private val _isListening = MutableStateFlow(false)
  val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

  private val _lastDetectedCommand = MutableStateFlow<String?>(null)
  val lastDetectedCommand: StateFlow<String?> = _lastDetectedCommand.asStateFlow()

  private var onCommandTriggered: ((String) -> Unit)? = null

  fun startListening(onTrigger: (String) -> Unit) {
    if (!SpeechRecognizer.isRecognitionAvailable(context)) {
      return
    }
    this.onCommandTriggered = onTrigger
    try {
      if (speechRecognizer == null) {
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
      }

      val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
      }

      speechRecognizer?.setRecognitionListener(object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
          _isListening.value = true
        }

        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}

        override fun onError(error: Int) {
          _isListening.value = false
          // Restart listening after short delay if active
        }

        override fun onResults(results: Bundle?) {
          val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
          if (matches != null) {
            for (phrase in matches) {
              val clean = phrase.lowercase().trim()
              if (clean.contains("cheese") || clean.contains("shoot") || clean.contains("snap") || clean.contains("capture") || clean.contains("photo") || clean.contains("record") || clean.contains("action")) {
                _lastDetectedCommand.value = clean
                onCommandTriggered?.invoke(clean)
                break
              }
            }
          }
          _isListening.value = false
        }

        override fun onPartialResults(partialResults: Bundle?) {
          val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
          matches?.firstOrNull()?.let { phrase ->
            val clean = phrase.lowercase().trim()
            if (clean.contains("cheese") || clean.contains("snap") || clean.contains("shoot")) {
              _lastDetectedCommand.value = clean
              onCommandTriggered?.invoke(clean)
            }
          }
        }

        override fun onEvent(eventType: Int, params: Bundle?) {}
      })

      speechRecognizer?.startListening(intent)
      _isListening.value = true
    } catch (e: Exception) {
      _isListening.value = false
    }
  }

  fun stopListening() {
    try {
      speechRecognizer?.stopListening()
      speechRecognizer?.destroy()
      speechRecognizer = null
      _isListening.value = false
    } catch (e: Exception) {
      _isListening.value = false
    }
  }
}
