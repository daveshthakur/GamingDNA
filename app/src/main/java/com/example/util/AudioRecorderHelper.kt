package com.example.util

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import java.io.File

private const val TAG = "AudioRecorderHelper"

class AudioRecorderHelper(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var currentFile: File? = null

    var isRecording: Boolean = false
        private set

    fun startRecording(): File? {
        if (isRecording) return currentFile
        try {
            val file = File(context.cacheDir, "voice_input_${System.currentTimeMillis()}.mp4")
            currentFile = file

            val rec = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }

            rec.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128000)
                setAudioSamplingRate(44100)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = rec
            isRecording = true
            return file
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start audio recording", e)
            releaseRecorder()
            return null
        }
    }

    fun stopRecording(): File? {
        if (!isRecording) return null
        val file = currentFile
        try {
            recorder?.stop()
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping recorder", e)
        } finally {
            releaseRecorder()
        }
        return file
    }

    fun cancelRecording() {
        releaseRecorder()
        try {
            currentFile?.delete()
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting cancelled audio file", e)
        }
        currentFile = null
    }

    private fun releaseRecorder() {
        try {
            recorder?.release()
        } catch (e: Exception) {
            Log.e(TAG, "Error releasing recorder", e)
        }
        recorder = null
        isRecording = false
    }
}
