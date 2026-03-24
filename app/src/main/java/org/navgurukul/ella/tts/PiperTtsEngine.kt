package org.navgurukul.ella.tts

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import com.k2fsa.sherpa.onnx.OfflineTts
import com.k2fsa.sherpa.onnx.OfflineTtsConfig
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsVitsModelConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class PiperTtsEngine(private val context: Context) {

    companion object {
        private const val TAG = "PiperTtsEngine"
        private const val MODEL_ASSET = "tts/model.onnx"
        private const val TOKENS_ASSET = "tts/tokens.txt"
        private const val ESPEAK_ASSET_DIR = "espeak-ng-data"
    }

    private var tts: OfflineTts? = null
    private var sampleRate: Int = 22050
    private var isReady = false

    @Volatile private var currentTrack: AudioTrack? = null

    suspend fun initialize(): Boolean = withContext(Dispatchers.IO) {
        try {
            val modelFile = copyAssetToCache(MODEL_ASSET, "model.onnx")
            val tokensFile = copyAssetToCache(TOKENS_ASSET, "tokens.txt")
            val espeakDir = copyAssetDirToCache(ESPEAK_ASSET_DIR)

            val config = OfflineTtsConfig(
                model = OfflineTtsModelConfig(
                    vits = OfflineTtsVitsModelConfig(
                        model = modelFile.absolutePath,
                        lexicon = "",
                        tokens = tokensFile.absolutePath,
                        dataDir = espeakDir.absolutePath
                    ),
                    numThreads = 2,
                    debug = false,
                    provider = "cpu"
                )
            )

            val ttsObj = OfflineTts(config = config)
            val ptrField = OfflineTts::class.java.getDeclaredField("ptr")
            ptrField.isAccessible = true
            val ptr = ptrField.getLong(ttsObj)
            if (ptr == 0L) throw RuntimeException("OfflineTts native init failed (ptr=0)")
            tts = ttsObj
            sampleRate = tts!!.sampleRate()
            isReady = true
            Log.i(TAG, "Piper TTS ready — sampleRate=$sampleRate")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Piper init failed", e)
            false
        }
    }

    /**
     * Synthesize and play [text] at given [speed] (lower = slower).
     * Returns synthesis time in milliseconds (excludes playback).
     */
    suspend fun speak(text: String, speed: Float = 0.9f): Long = withContext(Dispatchers.IO) {
        if (!isReady) { Log.w(TAG, "Not ready"); return@withContext 0L }
        try {
            val synthStart = System.currentTimeMillis()
            val audio = tts!!.generate(text = text, sid = 0, speed = speed)
            val synthesisMs = System.currentTimeMillis() - synthStart
            Log.d(TAG, "Synthesis took ${synthesisMs}ms for ${text.length} chars (speed=$speed)")
            playAudio(audio.samples, audio.sampleRate)
            synthesisMs
        } catch (e: Exception) {
            Log.e(TAG, "Speak failed: $text", e)
            0L
        }
    }

    fun stop() {
        currentTrack?.let { t ->
            if (t.playState == AudioTrack.PLAYSTATE_PLAYING) t.stop()
            t.release()
            currentTrack = null
        }
    }

    fun release() {
        stop()
        tts?.release()
        tts = null
        isReady = false
    }

    // ── Audio playback ────────────────────────────────────────────────────────

    private fun playAudio(samples: FloatArray, rate: Int) {
        stop()

        val pcm = ShortArray(samples.size) { i ->
            (samples[i].coerceIn(-1f, 1f) * 32767f).toInt().toShort()
        }

        val minBuf = AudioTrack.getMinBufferSize(
            rate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
        )

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(rate)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf * 4)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        currentTrack = track
        track.play()

        val chunk = minBuf / 2
        var offset = 0
        while (offset < pcm.size && track.playState == AudioTrack.PLAYSTATE_PLAYING) {
            val end = minOf(offset + chunk, pcm.size)
            track.write(pcm, offset, end - offset)
            offset = end
        }

        // Wait for buffered audio to finish playing (fixes cutoff at end of sentences)
        val totalFrames = pcm.size
        while (track.playbackHeadPosition < totalFrames &&
               track.playState == AudioTrack.PLAYSTATE_PLAYING) {
            Thread.sleep(50)
        }

        track.stop()
        track.release()
        currentTrack = null
    }

    // ── Asset helpers ─────────────────────────────────────────────────────────

    private fun copyAssetToCache(assetPath: String, fileName: String): File {
        val dest = File(context.cacheDir, fileName)
        if (!dest.exists() || dest.length() == 0L) {
            context.assets.open(assetPath).use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
        }
        return dest
    }

    private fun copyAssetDirToCache(assetDir: String): File {
        val destDir = File(context.cacheDir, assetDir)
        copyAssetDirRecursive(assetDir, destDir)
        return destDir
    }

    private fun copyAssetDirRecursive(assetPath: String, destDir: File) {
        destDir.mkdirs()
        val entries = context.assets.list(assetPath) ?: return
        for (entry in entries) {
            val subAsset = "$assetPath/$entry"
            val subDest = File(destDir, entry)
            val children = context.assets.list(subAsset)
            if (!children.isNullOrEmpty()) {
                copyAssetDirRecursive(subAsset, subDest)
            } else {
                if (!subDest.exists() || subDest.length() == 0L) {
                    context.assets.open(subAsset).use { input ->
                        subDest.outputStream().use { output -> input.copyTo(output) }
                    }
                }
            }
        }
    }
}
