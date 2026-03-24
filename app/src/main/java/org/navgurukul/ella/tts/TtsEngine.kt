package org.navgurukul.ella.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import kotlin.coroutines.resume

enum class TtsMode { PIPER, ANDROID }

class TtsEngine(private val context: Context) {
    companion object {
        private const val TAG = "TtsEngine"
    }

    private val piper = PiperTtsEngine(context)
    var piperReady = false
        private set

    private var androidTts: TextToSpeech? = null
    private var androidTtsReady = false

    var mode: TtsMode = TtsMode.PIPER

    suspend fun initialize() {
        piperReady = piper.initialize()
        if (!piperReady) {
            Log.w(TAG, "Piper unavailable — using Android TTS fallback")
        }
        initAndroidTts()
    }

    /**
     * Speak text at given speed. Returns synthesis time in ms.
     */
    suspend fun speak(text: String, speed: Float = 0.9f): Long {
        return when (mode) {
            TtsMode.PIPER -> {
                if (piperReady) piper.speak(text, speed)
                else speakAndroidBlocking(text, speed)
            }
            TtsMode.ANDROID -> {
                speakAndroidBlocking(text, speed)
            }
        }
    }

    private suspend fun speakAndroidBlocking(text: String, speed: Float = 1.0f): Long {
        if (!androidTtsReady || androidTts == null) return 0L
        androidTts!!.setSpeechRate(speed)
        val start = System.currentTimeMillis()
        suspendCancellableCoroutine { cont ->
            val id = "ella-${System.nanoTime()}"
            androidTts!!.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    if (utteranceId == id && cont.isActive) cont.resume(Unit)
                }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    if (utteranceId == id && cont.isActive) cont.resume(Unit)
                }
            })
            androidTts!!.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
            cont.invokeOnCancellation { androidTts?.stop() }
        }
        return System.currentTimeMillis() - start
    }

    fun stop() {
        piper.stop()
        androidTts?.stop()
    }

    fun release() {
        piper.release()
        androidTts?.shutdown()
        androidTts = null
    }

    private suspend fun initAndroidTts(): Boolean = suspendCancellableCoroutine { cont ->
        androidTts = TextToSpeech(context) { status ->
            androidTtsReady = status == TextToSpeech.SUCCESS
            if (androidTtsReady) androidTts?.language = Locale.US
            if (cont.isActive) cont.resume(androidTtsReady)
        }
    }
}
