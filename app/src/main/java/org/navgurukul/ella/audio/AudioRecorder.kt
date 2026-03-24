package org.navgurukul.ella.audio

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Records 16kHz mono 16-bit PCM audio and returns it as a float32 array
 * suitable for Whisper.cpp inference.
 */
class AudioRecorder {
    companion object {
        private const val TAG = "AudioRecorder"
        const val SAMPLE_RATE = 16000
        private const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
        private const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
    }

    @Volatile private var isRecording = false
    private val recordedData = mutableListOf<Short>()

    fun hasPermission(context: android.content.Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED

    fun startRecording() {
        recordedData.clear()
        isRecording = true
    }

    @SuppressLint("MissingPermission")
    suspend fun recordUntilStopped(): FloatArray = withContext(Dispatchers.IO) {
        val minBuf = AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT)
        val bufferSize = if (minBuf <= 0) 8192 else minBuf   // guard against ERROR / ERROR_BAD_VALUE
        val audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            SAMPLE_RATE,
            CHANNEL_CONFIG,
            AUDIO_FORMAT,
            bufferSize * 4
        )

        if (audioRecord.state != AudioRecord.STATE_INITIALIZED) {
            Log.e(TAG, "AudioRecord failed to initialize")
            audioRecord.release()
            return@withContext FloatArray(0)
        }

        val buffer = ShortArray(bufferSize)
        audioRecord.startRecording()
        Log.d(TAG, "Recording started")

        while (isRecording) {
            val read = audioRecord.read(buffer, 0, buffer.size)
            if (read > 0) {
                synchronized(recordedData) {
                    for (i in 0 until read) recordedData.add(buffer[i])
                }
            }
        }

        audioRecord.stop()
        audioRecord.release()
        Log.d(TAG, "Recording stopped — ${recordedData.size} samples")

        // Convert PCM16 → float32 normalized [-1, 1]
        FloatArray(recordedData.size) { i -> recordedData[i] / 32768.0f }
    }

    fun stopRecording() {
        isRecording = false
    }
}
