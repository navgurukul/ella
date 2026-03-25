package org.navgurukul.ella

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.navgurukul.ella.audio.AudioRecorder
import org.navgurukul.ella.llm.GeminiClient
import org.navgurukul.ella.stt.SherpaOnnxSttEngine
import org.navgurukul.ella.stt.SpeechEngine
import org.navgurukul.ella.tts.TtsEngine
import org.navgurukul.ella.tts.TtsMode

data class Message(
    val text: String,
    val isUser: Boolean,
    val id: Long = System.nanoTime(),
    val latency: LatencyMetrics? = null
)

enum class ConversationState { IDLE, LISTENING, PROCESSING, SPEAKING }

enum class SttMode { WHISPER, ANDROID }

data class LatencyMetrics(
    val sttMs: Long = 0,
    val llmMs: Long = 0,
    val ttsMs: Long = 0,
) {
    val totalMs get() = sttMs + llmMs + ttsMs
}

class ConversationViewModel(application: Application) : AndroidViewModel(application) {

    companion object { private const val TAG = "ConversationViewModel" }

    private val sherpaOnnxStt = SherpaOnnxSttEngine(application)
    private val audioRecorder = AudioRecorder()
    private val speechEngine = SpeechEngine(application)
    val gemini = GeminiClient()
    private val tts = TtsEngine(application)

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private val _state = MutableStateFlow(ConversationState.IDLE)
    val state: StateFlow<ConversationState> = _state.asStateFlow()

    private val _sttMode = MutableStateFlow(SttMode.WHISPER)
    val sttMode: StateFlow<SttMode> = _sttMode.asStateFlow()

    private val _ttsMode = MutableStateFlow(TtsMode.PIPER)
    val ttsMode: StateFlow<TtsMode> = _ttsMode.asStateFlow()

    private val _systemPrompt = MutableStateFlow(GeminiClient.DEFAULT_SYSTEM_PROMPT)
    val systemPrompt: StateFlow<String> = _systemPrompt.asStateFlow()

    private val _speechSpeed = MutableStateFlow(0.9f)
    val speechSpeed: StateFlow<Float> = _speechSpeed.asStateFlow()

    private val _temperature = MutableStateFlow(0.7f)
    val temperature: StateFlow<Float> = _temperature.asStateFlow()

    private val _showSettings = MutableStateFlow(false)
    val showSettings: StateFlow<Boolean> = _showSettings.asStateFlow()

    val isPiperAvailable get() = tts.piperReady

    private var sttReady = false
    private var recordingJob: Job? = null
    private var userName: String = ""

    init {
        viewModelScope.launch {
            try {
                tts.initialize()
            } catch (e: Exception) {
                Log.e(TAG, "TTS init failed", e)
            }
        }
    }

    fun setUserName(name: String) {
        if (name == userName) return
        userName = name
        gemini.systemPrompt = buildPersonalizedPrompt(name)
        gemini.clearHistory()
        _messages.value = emptyList()
        viewModelScope.launch {
            val greeting = "Hi $name! I'm Zoe, your English speaking buddy. What would you like to talk about today?"
            addBotMessage(greeting)
            try {
                _state.value = ConversationState.SPEAKING
                tts.speak(greeting, _speechSpeed.value)
            } catch (e: Exception) {
                Log.e(TAG, "Greeting speak failed", e)
            } finally {
                _state.value = ConversationState.IDLE
            }
        }
    }

    private fun buildPersonalizedPrompt(name: String) =
        "You are Zoe, a friendly English language tutor for Indian students. " +
        "The student's name is $name. Address them by name occasionally. " +
        "Keep responses to 2-3 sentences since they'll be spoken aloud. " +
        "Use simple vocabulary appropriate for intermediate English learners. " +
        "If the student makes a grammar mistake, gently correct it and explain briefly. " +
        "Encourage the student to speak more and ask follow-up questions."

    fun hasAudioPermission() =
        ContextCompat.checkSelfPermission(getApplication(), Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED

    fun toggleStt() {
        _sttMode.value = if (_sttMode.value == SttMode.WHISPER) SttMode.ANDROID else SttMode.WHISPER
    }

    fun toggleTts() {
        val newMode = if (_ttsMode.value == TtsMode.PIPER) TtsMode.ANDROID else TtsMode.PIPER
        _ttsMode.value = newMode
        tts.mode = newMode
    }

    fun toggleSettings() {
        _showSettings.value = !_showSettings.value
    }

    fun setSpeechSpeed(speed: Float) {
        _speechSpeed.value = speed
    }

    fun setTemperature(temp: Float) {
        _temperature.value = temp
        gemini.temperature = temp
    }

    fun updateSystemPrompt(newPrompt: String) {
        _systemPrompt.value = newPrompt
        gemini.systemPrompt = newPrompt
        gemini.clearHistory()
        _messages.value = emptyList()
        viewModelScope.launch {
            val greeting = greetingForUser()
            addBotMessage(greeting)
            try {
                _state.value = ConversationState.SPEAKING
                tts.speak(greeting, _speechSpeed.value)
            } catch (e: Exception) {
                Log.e(TAG, "Greeting speak failed", e)
            } finally {
                _state.value = ConversationState.IDLE
            }
        }
    }

    fun resetSystemPrompt() {
        val prompt = if (userName.isNotBlank()) buildPersonalizedPrompt(userName) else GeminiClient.DEFAULT_SYSTEM_PROMPT
        updateSystemPrompt(prompt)
    }

    fun clearConversation() {
        gemini.clearHistory()
        _messages.value = emptyList()
        viewModelScope.launch {
            val greeting = greetingForUser()
            addBotMessage(greeting)
            try {
                _state.value = ConversationState.SPEAKING
                tts.speak(greeting, _speechSpeed.value)
            } catch (e: Exception) {
                Log.e(TAG, "Greeting speak failed", e)
            } finally {
                _state.value = ConversationState.IDLE
            }
        }
    }

    private fun greetingForUser() = if (userName.isNotBlank())
        "Hi $userName! I'm Zoe, your English speaking buddy. What would you like to talk about today?"
    else
        "Hello! I'm Zoe, your English speaking buddy. What would you like to talk about today?"

    // ── Listening ─────────────────────────────────────────────────────────────

    fun startListening() {
        if (_state.value != ConversationState.IDLE) return
        _state.value = ConversationState.LISTENING
        tts.stop()

        when (_sttMode.value) {
            SttMode.WHISPER -> startWhisperListening()
            SttMode.ANDROID -> startAndroidListening()
        }
    }

    private fun startWhisperListening() {
        audioRecorder.startRecording()
        recordingJob = viewModelScope.launch {
            if (!sttReady) {
                _state.value = ConversationState.PROCESSING
                try {
                    sttReady = sherpaOnnxStt.initialize()
                    if (sttReady) Log.i(TAG, "sherpa-onnx STT ready")
                    else Log.e(TAG, "sherpa-onnx STT init failed")
                } catch (t: Throwable) {
                    Log.e(TAG, "STT init failed", t)
                    sttReady = false
                }
                _state.value = ConversationState.LISTENING
            }

            val audioData = audioRecorder.recordUntilStopped()

            _state.value = ConversationState.PROCESSING
            val sttStart = System.currentTimeMillis()
            val transcript = try {
                if (sttReady) sherpaOnnxStt.transcribe(audioData) else null
            } catch (e: Exception) {
                Log.e(TAG, "Transcription failed", e)
                null
            }
            val sttMs = System.currentTimeMillis() - sttStart
            Log.i(TAG, "STT transcription: ${sttMs}ms → \"$transcript\"")
            handleTranscript(transcript, sttMs)
        }
    }

    private fun startAndroidListening() {
        viewModelScope.launch {
            val sttStart = System.currentTimeMillis()
            val transcript = try {
                withContext(Dispatchers.Main) { speechEngine.listenOnce() }
            } catch (e: Exception) {
                Log.e(TAG, "Android STT failed", e)
                null
            }
            val sttMs = System.currentTimeMillis() - sttStart
            handleTranscript(transcript, sttMs)
        }
    }

    fun stopListening() {
        if (_state.value == ConversationState.LISTENING && _sttMode.value == SttMode.WHISPER) {
            audioRecorder.stopRecording()
        }
    }

    // ── Response pipeline ─────────────────────────────────────────────────────

    private suspend fun handleTranscript(transcript: String?, sttMs: Long = 0) {
        val userText = transcript?.takeIf { it.isNotBlank() }
            ?: run { _state.value = ConversationState.IDLE; return }

        addUserMessage(userText)
        _state.value = ConversationState.PROCESSING

        val llmStart = System.currentTimeMillis()
        val reply = try {
            gemini.chat(userText) ?: "Sorry, I couldn't connect right now. Please try again."
        } catch (e: Exception) {
            Log.e(TAG, "Gemini failed", e)
            "Sorry, something went wrong. Please try again."
        }
        val llmMs = System.currentTimeMillis() - llmStart

        // Show message immediately, before TTS starts
        val msgId = addBotMessage(reply)

        _state.value = ConversationState.SPEAKING
        val ttsMs = try {
            tts.speak(reply, _speechSpeed.value)
        } catch (e: Exception) {
            Log.e(TAG, "TTS speak failed", e)
            0L
        }

        val metrics = LatencyMetrics(sttMs = sttMs, llmMs = llmMs, ttsMs = ttsMs)
        Log.i(TAG, "Latency — STT: ${sttMs}ms | LLM: ${llmMs}ms | TTS: ${ttsMs}ms | Total: ${metrics.totalMs}ms")

        // Update message with latency after TTS completes
        updateMessageLatency(msgId, metrics)
        _state.value = ConversationState.IDLE
    }

    private fun addUserMessage(text: String) {
        _messages.value = _messages.value + Message(text, isUser = true)
    }

    private fun addBotMessage(text: String, latency: LatencyMetrics? = null): Long {
        val msg = Message(text, isUser = false, latency = latency)
        _messages.value = _messages.value + msg
        return msg.id
    }

    private fun updateMessageLatency(id: Long, metrics: LatencyMetrics) {
        _messages.value = _messages.value.map { msg ->
            if (msg.id == id) msg.copy(latency = metrics) else msg
        }
    }

    override fun onCleared() {
        super.onCleared()
        sherpaOnnxStt.release()
        tts.release()
    }
}
