package org.navgurukul.ella.stt

import android.content.Context
import android.util.Log
import com.k2fsa.sherpa.onnx.OfflineModelConfig
import com.k2fsa.sherpa.onnx.OfflineRecognizer
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig
import com.k2fsa.sherpa.onnx.OfflineWhisperModelConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * On-device STT using Whisper tiny.en via sherpa-onnx.
 * ~51x faster than whisper.cpp for the same model.
 */
class SherpaOnnxSttEngine(private val context: Context) {

    companion object {
        private const val TAG = "SherpaOnnxSttEngine"
        private const val ENCODER_ASSET = "whisper-onnx/tiny.en-encoder.int8.onnx"
        private const val DECODER_ASSET = "whisper-onnx/tiny.en-decoder.int8.onnx"
        private const val TOKENS_ASSET = "whisper-onnx/tiny.en-tokens.txt"
    }

    private var recognizer: OfflineRecognizer? = null

    suspend fun initialize(): Boolean = withContext(Dispatchers.IO) {
        try {
            val encoderFile = copyAssetToCache(ENCODER_ASSET, "whisper-encoder.int8.onnx")
            val decoderFile = copyAssetToCache(DECODER_ASSET, "whisper-decoder.int8.onnx")
            val tokensFile = copyAssetToCache(TOKENS_ASSET, "whisper-tokens.txt")

            val config = OfflineRecognizerConfig(
                modelConfig = OfflineModelConfig(
                    whisper = OfflineWhisperModelConfig(
                        encoder = encoderFile.absolutePath,
                        decoder = decoderFile.absolutePath,
                        language = "en",
                        task = "transcribe",
                    ),
                    tokens = tokensFile.absolutePath,
                    numThreads = 2,
                    debug = false,
                    provider = "cpu",
                ),
                decodingMethod = "greedy_search",
            )

            recognizer = OfflineRecognizer(config = config)
            Log.i(TAG, "sherpa-onnx Whisper STT initialized")
            true
        } catch (t: Throwable) {
            Log.e(TAG, "Init failed", t)
            false
        }
    }

    /**
     * Transcribe 16kHz mono float32 PCM audio.
     */
    suspend fun transcribe(audioData: FloatArray, sampleRate: Int = 16000): String? =
        withContext(Dispatchers.IO) {
            val rec = recognizer ?: return@withContext null
            try {
                val stream = rec.createStream()
                stream.acceptWaveform(audioData, sampleRate = sampleRate)
                rec.decode(stream)
                val result = rec.getResult(stream)
                stream.release()
                result.text.trim().takeIf { it.isNotBlank() }
            } catch (t: Throwable) {
                Log.e(TAG, "Transcription failed", t)
                null
            }
        }

    fun release() {
        recognizer?.release()
        recognizer = null
    }

    private fun copyAssetToCache(assetPath: String, fileName: String): File {
        val dest = File(context.cacheDir, fileName)
        if (!dest.exists() || dest.length() == 0L) {
            Log.i(TAG, "Copying $assetPath to cache...")
            context.assets.open(assetPath).use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
        }
        return dest
    }
}
