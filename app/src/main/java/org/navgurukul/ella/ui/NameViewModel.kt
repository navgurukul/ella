package org.navgurukul.ella.ui

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.navgurukul.ella.stt.SpeechEngine

class NameViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        private const val TAG = "NameViewModel"
    }

    private val speechEngine = SpeechEngine(application)

    private val _nameInput = MutableStateFlow("")
    val nameInput: StateFlow<String> = _nameInput.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun hasAudioPermission() =
        ContextCompat.checkSelfPermission(getApplication(), Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED

    fun updateName(text: String) {
        _nameInput.value = text
        if (text.isNotBlank()) _error.value = null
    }

    fun startListening() {
        if (_isListening.value) return
        _isListening.value = true
        _error.value = null

        viewModelScope.launch {
            val result = try {
                withContext(Dispatchers.Main) { speechEngine.listenOnce() }
            } catch (e: Exception) {
                Log.e(TAG, "STT error", e)
                null
            }
            _isListening.value = false
            if (!result.isNullOrBlank()) {
                _nameInput.value = result
            }
        }
    }

    fun proceed(onNavigate: (String) -> Unit) {
        val name = _nameInput.value.trim()
        if (name.isBlank()) {
            _error.value = "Please enter your name"
            return
        }
        _error.value = null
        onNavigate(name)
    }
}
