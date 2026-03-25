package org.navgurukul.ella.ui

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
import org.json.JSONObject
import org.navgurukul.ella.ConversationState
import org.navgurukul.ella.Message
import org.navgurukul.ella.R
import org.navgurukul.ella.SttMode
import org.navgurukul.ella.audio.AudioRecorder
import org.navgurukul.ella.llm.GeminiClient
import org.navgurukul.ella.stt.SherpaOnnxSttEngine
import org.navgurukul.ella.stt.SpeechEngine
import org.navgurukul.ella.tts.TtsEngine

data class PlacementAssessment(
    val studentName: String,
    val estimatedLevel: String,
    val subLevel: String,
    val confidence: String,
    val strengths: List<String>,
    val areasForGrowth: List<String>,
    val engagementNotes: String,
    val suggestedStartingPoint: String,
)

class PlacementViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        private const val TAG = "PlacementViewModel"
        private const val MAX_TURNS = 10
    }

    private val gemini = GeminiClient()
    private val tts = TtsEngine(application)
    private val sherpaOnnxStt = SherpaOnnxSttEngine(application)
    private val audioRecorder = AudioRecorder()
    private val speechEngine = SpeechEngine(application)

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private val _state = MutableStateFlow(ConversationState.IDLE)
    val state: StateFlow<ConversationState> = _state.asStateFlow()

    private val _turnCount = MutableStateFlow(0)
    val turnCount: StateFlow<Int> = _turnCount.asStateFlow()

    private val _assessment = MutableStateFlow<PlacementAssessment?>(null)
    val assessment: StateFlow<PlacementAssessment?> = _assessment.asStateFlow()

    private val _sttMode = MutableStateFlow(SttMode.ANDROID)

    private var sttReady = false
    private var recordingJob: Job? = null
    private var initialized = false

    val isPiperAvailable get() = tts.piperReady

    init {
        viewModelScope.launch {
            try {
                tts.initialize()
            } catch (e: Exception) {
                Log.e(TAG, "TTS init failed", e)
            }
        }
    }

    fun initPlacement(userName: String) {
        if (initialized) return
        initialized = true

        val prompt = getApplication<Application>().resources
            .openRawResource(R.raw.placement_prompt)
            .bufferedReader()
            .readText()

        gemini.systemPrompt = prompt
        gemini.clearHistory()
        _messages.value = emptyList()
        _turnCount.value = 0

        val greeting = "Hi $userName! I'm Zoe! So, what do you like to do for fun?"
        viewModelScope.launch {
            addBotMessage(greeting)
            speakText(greeting)
        }
    }

    fun hasAudioPermission() =
        ContextCompat.checkSelfPermission(
            getApplication(),
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

    fun startListening() {
        if (_state.value != ConversationState.IDLE) return
        _state.value = ConversationState.LISTENING
        tts.stop()

        when (_sttMode.value) {
            SttMode.WHISPER -> startWhisperListening()
            SttMode.ANDROID -> startAndroidListening()
        }
    }

    fun stopListening() {
        if (_state.value == ConversationState.LISTENING && _sttMode.value == SttMode.WHISPER) {
            audioRecorder.stopRecording()
        }
    }

    private fun startWhisperListening() {
        audioRecorder.startRecording()
        recordingJob = viewModelScope.launch {
            if (!sttReady) {
                _state.value = ConversationState.PROCESSING
                try {
                    sttReady = sherpaOnnxStt.initialize()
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

    private suspend fun handleTranscript(transcript: String?, sttMs: Long = 0) {
        val userText = transcript?.takeIf { it.isNotBlank() }
            ?: run { _state.value = ConversationState.IDLE; return }

        addUserMessage(userText)
        val newTurnCount = _turnCount.value + 1
        _turnCount.value = newTurnCount

        _state.value = ConversationState.PROCESSING

        // After max turns, append a wrap-up instruction
        val textToSend = if (newTurnCount >= MAX_TURNS && _assessment.value == null) {
            "$userText\n\n[SYSTEM: This is turn $newTurnCount. Please wrap up the conversation warmly, then output your JSON assessment as described in the output format instructions.]"
        } else {
            userText
        }

        val reply = try {
            gemini.chat(textToSend)
                ?: "Sorry, I couldn't connect right now. Please try again."
        } catch (e: Exception) {
            Log.e(TAG, "Gemini failed", e)
            "Sorry, something went wrong. Please try again."
        }

        val (spokenText, parsedAssessment) = parseAssessmentFromReply(reply)

        addBotMessage(spokenText)
        speakText(spokenText)

        if (parsedAssessment != null) {
            _assessment.value = parsedAssessment
        }
    }

    // Split spoken text from JSON assessment block. Returns (spokenText, assessment or null).
    private fun parseAssessmentFromReply(reply: String): Pair<String, PlacementAssessment?> {
        val jsonStartIndex = reply.indexOf("{\"assessment\"")
        if (jsonStartIndex == -1) return Pair(reply.trim(), null)

        val spokenPart = reply.substring(0, jsonStartIndex).trim()
        val jsonPart = reply.substring(jsonStartIndex)

        return try {
            val json = JSONObject(jsonPart)
            val a = json.getJSONObject("assessment")
            val evidence = a.optJSONObject("evidence")
            val strengthsArr = a.optJSONArray("strengths")
            val growthArr = a.optJSONArray("areas_for_growth")

            val strengths = mutableListOf<String>()
            if (strengthsArr != null) {
                for (i in 0 until strengthsArr.length()) strengths.add(strengthsArr.getString(i))
            }
            val areasForGrowth = mutableListOf<String>()
            if (growthArr != null) {
                for (i in 0 until growthArr.length()) areasForGrowth.add(growthArr.getString(i))
            }

            val assessment = PlacementAssessment(
                studentName = a.optString("student_name", ""),
                estimatedLevel = a.optString("estimated_level", "A1"),
                subLevel = a.optString("sub_level", "mid"),
                confidence = a.optString("confidence", "medium"),
                strengths = strengths,
                areasForGrowth = areasForGrowth,
                engagementNotes = a.optString("engagement_notes", ""),
                suggestedStartingPoint = a.optString("suggested_starting_point", ""),
            )
            Log.i(TAG, "Parsed assessment: level=${assessment.estimatedLevel}")
            Pair(spokenPart, assessment)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse assessment JSON", e)
            Pair(reply.trim(), null)
        }
    }

    private fun addUserMessage(text: String) {
        _messages.value = _messages.value + Message(text, isUser = true)
    }

    private fun addBotMessage(text: String) {
        _messages.value = _messages.value + Message(text, isUser = false)
    }

    private suspend fun speakText(text: String) {
        try {
            _state.value = ConversationState.SPEAKING
            tts.speak(text, 0.9f)
        } catch (e: Exception) {
            Log.e(TAG, "TTS speak failed", e)
        } finally {
            _state.value = ConversationState.IDLE
        }
    }

    override fun onCleared() {
        super.onCleared()
        sherpaOnnxStt.release()
        tts.release()
    }
}
