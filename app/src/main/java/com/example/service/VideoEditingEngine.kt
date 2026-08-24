package com.example.service

import android.content.ContentValues
import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer

/**
 * Performs fast container-level MP4 edits without re-encoding video frames.
 * This supports trim and mute while preserving the camera recording quality.
 */
object VideoEditingEngine {
  fun exportVideo(
    context: Context,
    sourceUri: Uri,
    startSeconds: Float,
    endSeconds: Float,
    muteAudio: Boolean,
    playbackSpeed: Float
  ): Pair<Uri, String>? {
    val resolver = context.contentResolver
    val fileName = "EDIT_${System.currentTimeMillis()}.mp4"
    val tempFile = File.createTempFile("spectra_edit_", ".mp4", context.cacheDir)
    return try {
      val sourcePfd = resolver.openFileDescriptor(sourceUri, "r") ?: return null
      sourcePfd.use { pfd ->
        val extractor = MediaExtractor()
        extractor.setDataSource(pfd.fileDescriptor)
        val muxer = MediaMuxer(tempFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        try {
          val trackMap = mutableMapOf<Int, Int>()
          for (trackIndex in 0 until extractor.trackCount) {
            val format = extractor.getTrackFormat(trackIndex)
            val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
            if (mime.startsWith("video/") || (mime.startsWith("audio/") && !muteAudio)) {
              trackMap[trackIndex] = muxer.addTrack(format)
            }
          }
          if (trackMap.isEmpty()) return null

          muxer.start()
          val startUs = (startSeconds.coerceAtLeast(0f) * 1_000_000L).toLong()
          val endUs = (endSeconds.coerceAtLeast(startSeconds) * 1_000_000L).toLong()
          val buffer = ByteBuffer.allocate(2 * 1024 * 1024)
          val bufferInfo = MediaCodec.BufferInfo()

          trackMap.keys.forEach { trackIndex ->
            extractor.selectTrack(trackIndex)
            extractor.seekTo(startUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)
            while (true) {
              val sampleTime = extractor.sampleTime
              if (sampleTime < 0L || sampleTime > endUs) break
              buffer.clear()
              val sampleSize = extractor.readSampleData(buffer, 0)
              if (sampleSize < 0) break
              val scaledTimeUs = ((sampleTime - startUs).coerceAtLeast(0L) / playbackSpeed.coerceIn(0.25f, 4f)).toLong()
              bufferInfo.set(0, sampleSize, scaledTimeUs, extractor.sampleFlags)
              muxer.writeSampleData(trackMap.getValue(trackIndex), buffer, bufferInfo)
              if (!extractor.advance()) break
            }
            extractor.unselectTrack(trackIndex)
          }
          muxer.stop()
        } finally {
          runCatching { muxer.release() }
          runCatching { extractor.release() }
        }
      }

      val values = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
        put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/SpectraAI")
          put(MediaStore.Video.Media.IS_PENDING, 1)
        }
      }
      val outputUri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values) ?: return null
      try {
        val output = resolver.openOutputStream(outputUri)
          ?: throw IllegalStateException("Unable to open gallery output")
        output.use {
          tempFile.inputStream().use { input -> input.copyTo(it) }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          resolver.update(
            outputUri,
            ContentValues().apply { put(MediaStore.Video.Media.IS_PENDING, 0) },
            null,
            null
          )
        }
        outputUri to fileName
      } catch (_: Exception) {
        resolver.delete(outputUri, null, null)
        null
      }
    } catch (_: Exception) {
      null
    } finally {
      tempFile.delete()
    }
  }
}
