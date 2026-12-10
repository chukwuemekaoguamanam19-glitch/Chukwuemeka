package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ShonaRepository
import com.example.data.local.DictionaryEntry
import com.example.data.local.TranslationHistoryEntity
import com.example.domain.LanguageDirection
import com.example.domain.TranslationMode
import com.example.domain.TranslationResult
import com.example.domain.TranslationUiState
import com.example.domain.VoiceInputState
import com.example.speech.SpeechCoordinator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val TAG = "TranslatorViewModel"

class TranslatorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ShonaRepository(application.applicationContext)
    private val speechCoordinator = SpeechCoordinator(application.applicationContext)

    private val _direction = MutableStateFlow(LanguageDirection.SHONA_TO_ENGLISH)
    val direction: StateFlow<LanguageDirection> = _direction.asStateFlow()

    private val _translationMode = MutableStateFlow(TranslationMode.SMART_AUTO)
    val translationMode: StateFlow<TranslationMode> = _translationMode.asStateFlow()

    private val _useAiVoiceCapture = MutableStateFlow(false)
    val useAiVoiceCapture: StateFlow<Boolean> = _useAiVoiceCapture.asStateFlow()

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    private val _translationState = MutableStateFlow<TranslationUiState>(TranslationUiState.Idle)
    val translationState: StateFlow<TranslationUiState> = _translationState.asStateFlow()

    private val _voiceState = MutableStateFlow<VoiceInputState>(VoiceInputState.Idle)
    val voiceState: StateFlow<VoiceInputState> = _voiceState.asStateFlow()

    private val _dictionaryQuery = MutableStateFlow("")
    val dictionaryQuery: StateFlow<String> = _dictionaryQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _isOnline = MutableStateFlow(repository.isNetworkAvailable())
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    val categories: StateFlow<List<String>> = repository.observeCategories()
        .combine(MutableStateFlow(Unit)) { cats, _ -> listOf("All") + cats }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = listOf("All")
        )

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val dictionaryEntries: StateFlow<List<DictionaryEntry>> =
        combine(_dictionaryQuery, _selectedCategory) { query, category -> query to category }
            .flatMapLatest { (query, category) ->
                repository.searchDictionary(query, category)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    val favoriteEntries: StateFlow<List<DictionaryEntry>> = repository.observeFavoriteEntries()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val historyItems: StateFlow<List<TranslationHistoryEntity>> = repository.observeHistory()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val savedTranslations: StateFlow<List<TranslationHistoryEntity>> =
        repository.observeSavedTranslations()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    private var amplitudePollingJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureDictionarySeeded()
            refreshNetworkStatus()
        }
    }

    fun refreshNetworkStatus() {
        _isOnline.value = repository.isNetworkAvailable()
    }

    fun onInputTextChanged(newText: String) {
        _inputText.value = newText
        if (newText.isBlank()) {
            _translationState.value = TranslationUiState.Idle
        }
    }

    fun clearInput() {
        _inputText.value = ""
        _translationState.value = TranslationUiState.Idle
    }

    fun swapDirection() {
        val currentResult = (_translationState.value as? TranslationUiState.Success)?.result
        _direction.value = _direction.value.swapped()
        if (currentResult != null) {
            _inputText.value = currentResult.translatedText
            translateNow()
        }
    }

    fun setTranslationMode(mode: TranslationMode) {
        _translationMode.value = mode
        if (_inputText.value.isNotBlank()) {
            translateNow()
        }
    }

    fun toggleAiVoiceMode(enabled: Boolean) {
        _useAiVoiceCapture.value = enabled
    }

    fun applyQuickPhrase(phrase: String) {
        _inputText.value = phrase
        translateNow()
    }

    fun translateNow(forceAi: Boolean = false) {
        val text = _inputText.value.trim()
        if (text.isBlank()) {
            _translationState.value = TranslationUiState.Idle
            return
        }
        refreshNetworkStatus()
        viewModelScope.launch {
            _translationState.value = TranslationUiState.Loading
            try {
                val outcome = repository.translate(
                    rawText = text,
                    direction = _direction.value,
                    mode = _translationMode.value,
                    forceAi = forceAi
                )
                val result = outcome.result
                val errorMsg = outcome.errorMessage
                _translationState.value = when {
                    result != null && errorMsg == null -> TranslationUiState.Success(
                        result = result,
                        historyId = outcome.historyId,
                        isSaved = false
                    )
                    result != null && errorMsg != null -> TranslationUiState.Error(
                        message = errorMsg,
                        offlineFallback = result
                    )
                    else -> TranslationUiState.Error(
                        message = errorMsg ?: "Could not translate this phrase."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Translation failed", e)
                _translationState.value = TranslationUiState.Error(
                    message = e.localizedMessage ?: "Translation failed."
                )
            }
        }
    }

    fun startSpeechToText() {
        refreshNetworkStatus()
        val currentDirection = _direction.value
        val preferOffline = _translationMode.value == TranslationMode.OFFLINE_ONLY

        // If user explicitly selected AI Voice Capture or device speech is unavailable while online
        if (_useAiVoiceCapture.value || (!speechCoordinator.isDeviceSpeechAvailable() && _isOnline.value && !preferOffline)) {
            startAiAudioRecording()
            return
        }

        _voiceState.value = VoiceInputState.Listening(partialText = "", rmsLevel = 0.1f, isAiVoiceFallback = false)
        speechCoordinator.startDeviceListening(
            languageTag = currentDirection.speechLocaleTag,
            preferOffline = preferOffline,
            onPartial = { partial ->
                _voiceState.value = VoiceInputState.Listening(
                    partialText = partial,
                    rmsLevel = (_voiceState.value as? VoiceInputState.Listening)?.rmsLevel ?: 0.2f,
                    isAiVoiceFallback = false
                )
                _inputText.value = partial
            },
            onRms = { rms ->
                val prev = _voiceState.value
                if (prev is VoiceInputState.Listening) {
                    _voiceState.value = prev.copy(rmsLevel = rms)
                }
            },
            onResult = { finalText ->
                _voiceState.value = VoiceInputState.Idle
                _inputText.value = finalText
                translateNow()
            },
            onUnsupportedLanguageOrUnavailable = { reason ->
                if (_translationMode.value != TranslationMode.OFFLINE_ONLY && repository.isNetworkAvailable()) {
                    Log.i(TAG, "Falling back to AI audio recording for speech-to-text: $reason")
                    _useAiVoiceCapture.value = true
                    startAiAudioRecording()
                } else {
                    _voiceState.value = VoiceInputState.Error(
                        "$reason Connect online to use AI Shona voice recognition."
                    )
                }
            },
            onError = { message ->
                _voiceState.value = VoiceInputState.Error(message)
            }
        )
    }

    private fun startAiAudioRecording() {
        val started = speechCoordinator.startAudioRecording()
        if (!started) {
            _voiceState.value = VoiceInputState.Error("Unable to access microphone for audio recording.")
            return
        }
        _voiceState.value = VoiceInputState.Listening(
            partialText = "Speak Shona or English clearly, then tap Stop",
            rmsLevel = 0.15f,
            isAiVoiceFallback = true
        )
        amplitudePollingJob?.cancel()
        amplitudePollingJob = viewModelScope.launch {
            while (isActive) {
                delay(120L)
                val level = speechCoordinator.sampleRecordingAmplitude()
                val current = _voiceState.value
                if (current is VoiceInputState.Listening && current.isAiVoiceFallback) {
                    _voiceState.value = current.copy(rmsLevel = level)
                }
            }
        }
    }

    fun stopSpeechToText() {
        val current = _voiceState.value
        if (current !is VoiceInputState.Listening) {
            speechCoordinator.stopDeviceListening()
            _voiceState.value = VoiceInputState.Idle
            return
        }

        if (!current.isAiVoiceFallback) {
            speechCoordinator.stopDeviceListening()
            _voiceState.value = VoiceInputState.Idle
            return
        }

        amplitudePollingJob?.cancel()
        _voiceState.value = VoiceInputState.ProcessingAudio
        viewModelScope.launch {
            try {
                val bytes = speechCoordinator.stopAudioRecordingAndReadBytes()
                if (bytes == null || bytes.isEmpty()) {
                    _voiceState.value = VoiceInputState.Error("No audio was captured. Please try again.")
                    return@launch
                }
                val aiVoice = repository.transcribeAndTranslateAudio(
                    audioBytes = bytes,
                    mimeType = "audio/mp4",
                    direction = _direction.value
                )
                _inputText.value = aiVoice.transcribedText
                val historyId = repository.saveTranslationToHistory(aiVoice.translationResult)
                _translationState.value = TranslationUiState.Success(
                    result = aiVoice.translationResult,
                    historyId = historyId,
                    isSaved = false
                )
                _voiceState.value = VoiceInputState.Idle
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI voice transcription failed", e)
                _voiceState.value = VoiceInputState.Error(
                    e.localizedMessage ?: "Voice transcription failed. Please try again."
                )
            }
        }
    }

    fun dismissVoiceError() {
        if (_voiceState.value is VoiceInputState.Error) {
            _voiceState.value = VoiceInputState.Idle
        }
    }

    fun speakText(text: String, isEnglish: Boolean) {
        speechCoordinator.speak(text, isEnglish)
    }

    fun toggleCurrentTranslationSaved() {
        val success = _translationState.value as? TranslationUiState.Success ?: return
        val id = success.historyId ?: return
        viewModelScope.launch {
            repository.toggleHistorySaved(id, success.isSaved)
            _translationState.value = success.copy(isSaved = !success.isSaved)
        }
    }

    fun toggleHistorySaved(item: TranslationHistoryEntity) {
        viewModelScope.launch {
            repository.toggleHistorySaved(item.id, item.isSaved)
        }
    }

    fun deleteHistoryItem(item: TranslationHistoryEntity) {
        viewModelScope.launch {
            repository.deleteHistoryItem(item.id)
        }
    }

    fun clearUnsavedHistory() {
        viewModelScope.launch {
            repository.clearUnsavedHistory()
        }
    }

    fun loadHistoryIntoTranslator(item: TranslationHistoryEntity) {
        _direction.value = if (item.sourceLanguage == LanguageDirection.SHONA_TO_ENGLISH.sourceLabel) {
            LanguageDirection.SHONA_TO_ENGLISH
        } else {
            LanguageDirection.ENGLISH_TO_SHONA
        }
        _inputText.value = item.sourceText
        translateNow()
    }

    fun onDictionaryQueryChange(query: String) {
        _dictionaryQuery.value = query
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
    }

    fun toggleDictionaryFavorite(entry: DictionaryEntry) {
        viewModelScope.launch {
            repository.toggleDictionaryFavorite(entry.id, entry.isFavorite)
        }
    }

    fun translateDictionaryEntry(entry: DictionaryEntry) {
        _direction.value = LanguageDirection.SHONA_TO_ENGLISH
        _inputText.value = entry.shona
        translateNow()
    }

    fun displayOfflineResult(result: TranslationResult) {
        viewModelScope.launch {
            val id = repository.saveTranslationToHistory(result)
            _translationState.value = TranslationUiState.Success(result = result, historyId = id)
        }
    }

    override fun onCleared() {
        amplitudePollingJob?.cancel()
        speechCoordinator.release()
        super.onCleared()
    }
}
