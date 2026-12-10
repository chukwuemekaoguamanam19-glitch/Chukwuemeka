package com.example.ui

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BotStreamEvent
import com.example.data.ShonaAudioBotService
import com.example.domain.BotAudioAttachment
import com.example.domain.BotMessage
import com.example.speech.SpeechCoordinator
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

private const val TAG = "BotViewModel"
private const val MAX_INLINE_AUDIO_BYTES = 18 * 1024 * 1024 // Stay comfortably below 20MB inline limit

class BotViewModel(application: Application) : AndroidViewModel(application) {

    private val botService = ShonaAudioBotService()
    private val speechCoordinator = SpeechCoordinator(application.applicationContext)

    private val chatHistory = mutableListOf<Content>()

    private val _messages = MutableStateFlow<List<BotMessage>>(emptyList())
    val messages: StateFlow<List<BotMessage>> = _messages.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _streamingText = MutableStateFlow<String?>(null)
    val streamingText: StateFlow<String?> = _streamingText.asStateFlow()

    private val _pendingAttachment = MutableStateFlow<BotAudioAttachment?>(null)
    val pendingAttachment: StateFlow<BotAudioAttachment?> = _pendingAttachment.asStateFlow()

    private val _isRecordingAudio = MutableStateFlow(false)
    val isRecordingAudio: StateFlow<Boolean> = _isRecordingAudio.asStateFlow()

    private val _recordingRms = MutableStateFlow(0f)
    val recordingRms: StateFlow<Float> = _recordingRms.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private var amplitudeJob: Job? = null

    fun attachAudioFromUri(uri: Uri) {
        _errorMessage.value = null
        viewModelScope.launch {
            try {
                val attachment = withContext(Dispatchers.IO) {
                    val resolver = getApplication<Application>().contentResolver
                    val displayName = resolveDisplayName(uri) ?: "Shona_Audio_Clip"
                    val mimeType = resolver.getType(uri) ?: inferMimeType(displayName)
                    val bytes = resolver.openInputStream(uri)?.use { input ->
                        input.readBytes()
                    } ?: throw IllegalStateException("Could not read selected audio file.")

                    if (bytes.isEmpty()) {
                        throw IllegalStateException("The selected audio file is empty.")
                    }
                    if (bytes.size > MAX_INLINE_AUDIO_BYTES) {
                        throw IllegalStateException("Audio file exceeds 18 MB limit. Please choose a shorter clip.")
                    }

                    BotAudioAttachment(
                        displayName = displayName,
                        mimeType = mimeType,
                        bytes = bytes,
                        isMusicMode = true
                    )
                }
                _pendingAttachment.value = attachment
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed attaching audio URI", e)
                _errorMessage.value = e.localizedMessage ?: "Failed to load audio file."
            }
        }
    }

    fun startRecordingClip() {
        _errorMessage.value = null
        val started = speechCoordinator.startAudioRecording()
        if (!started) {
            _errorMessage.value = "Could not access microphone to record audio."
            return
        }
        _isRecordingAudio.value = true
        amplitudeJob?.cancel()
        amplitudeJob = viewModelScope.launch {
            while (isActive) {
                delay(120L)
                _recordingRms.value = speechCoordinator.sampleRecordingAmplitude()
            }
        }
    }

    fun stopRecordingClipAndAttach() {
        amplitudeJob?.cancel()
        _isRecordingAudio.value = false
        _recordingRms.value = 0f

        viewModelScope.launch {
            val bytes = speechCoordinator.stopAudioRecordingAndReadBytes()
            if (bytes == null || bytes.isEmpty()) {
                _errorMessage.value = "No audio was captured. Please try recording again."
                return@launch
            }
            if (bytes.size > MAX_INLINE_AUDIO_BYTES) {
                _errorMessage.value = "Recorded audio is too large (max 18 MB)."
                return@launch
            }
            _pendingAttachment.value = BotAudioAttachment(
                displayName = "Recorded Audio / Music Clip",
                mimeType = "audio/mp4",
                bytes = bytes,
                isMusicMode = true
            )
        }
    }

    fun toggleAttachmentMusicMode(isMusic: Boolean) {
        _pendingAttachment.value = _pendingAttachment.value?.copy(isMusicMode = isMusic)
    }

    fun clearPendingAttachment() {
        _pendingAttachment.value = null
    }

    fun dismissError() {
        _errorMessage.value = null
    }

    fun clearConversation() {
        chatHistory.clear()
        _messages.value = emptyList()
        _streamingText.value = null
        _pendingAttachment.value = null
        _errorMessage.value = null
    }

    fun sendMessage(userText: String) {
        if (_isGenerating.value) return
        val attachment = _pendingAttachment.value
        val trimmed = userText.trim()
        if (trimmed.isBlank() && attachment == null) return

        _errorMessage.value = null
        val effectivePrompt = when {
            trimmed.isNotBlank() -> trimmed
            attachment?.isMusicMode == true ->
                "Listen to this Shona music or song clip. Transcribe the ChiShona lyrics, translate them line-by-line into English, and explain the cultural meaning and tone."
            else ->
                "Listen to this Shona audio clip. Transcribe what is spoken in ChiShona, translate it into natural English, and explain any helpful phrases or pronunciation notes."
        }

        val attachmentLabel = attachment?.let {
            val kb = maxOf(1, it.bytes.size / 1024)
            val tag = if (it.isMusicMode) "Shona Music" else "Audio Clip"
            "$tag • ${it.displayName} (${kb} KB)"
        }

        val userMessage = BotMessage(
            id = UUID.randomUUID().toString(),
            isFromUser = true,
            text = if (trimmed.isNotBlank()) trimmed else "Translate attached ${if (attachment?.isMusicMode == true) "Shona music" else "audio"}",
            attachmentLabel = attachmentLabel
        )
        _messages.value = _messages.value + userMessage
        _pendingAttachment.value = null
        _isGenerating.value = true
        _streamingText.value = ""

        viewModelScope.launch {
            try {
                var finalResponse = ""
                botService.sendMessageStream(
                    history = chatHistory.toList(),
                    promptText = effectivePrompt,
                    audioBytes = attachment?.bytes,
                    audioMimeType = attachment?.mimeType
                ).collect { event ->
                    when (event) {
                        is BotStreamEvent.Chunk -> {
                            _streamingText.value = event.accumulatedText
                        }
                        is BotStreamEvent.Completed -> {
                            finalResponse = event.fullText
                        }
                    }
                }

                if (finalResponse.isNotBlank()) {
                    val historyPrompt = if (attachment != null) {
                        "[User attached audio '${attachment.displayName}'] $effectivePrompt"
                    } else {
                        effectivePrompt
                    }
                    chatHistory.add(content("user") { text(historyPrompt) })
                    chatHistory.add(content("model") { text(finalResponse) })

                    _messages.value = _messages.value + BotMessage(
                        id = UUID.randomUUID().toString(),
                        isFromUser = false,
                        text = finalResponse
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Bot request timed out", e)
                val msg = "The AI audio translator timed out. Try a shorter audio clip or ask again."
                _errorMessage.value = msg
                _messages.value = _messages.value + BotMessage(
                    id = UUID.randomUUID().toString(),
                    isFromUser = false,
                    text = msg,
                    isError = true
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Bot request failed", e)
                val msg = e.localizedMessage ?: "Failed to translate audio or respond."
                _errorMessage.value = msg
                _messages.value = _messages.value + BotMessage(
                    id = UUID.randomUUID().toString(),
                    isFromUser = false,
                    text = msg,
                    isError = true
                )
            } finally {
                _isGenerating.value = false
                _streamingText.value = null
            }
        }
    }

    fun speakText(text: String) {
        speechCoordinator.speak(text, isEnglish = true)
    }

    private fun resolveDisplayName(uri: Uri): String? {
        val resolver = getApplication<Application>().contentResolver
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) return cursor.getString(idx)
            }
        }
        return uri.lastPathSegment
    }

    private fun inferMimeType(name: String): String {
        val lower = name.lowercase()
        return when {
            lower.endsWith(".mp3") -> "audio/mpeg"
            lower.endsWith(".wav") -> "audio/wav"
            lower.endsWith(".m4a") || lower.endsWith(".mp4") -> "audio/mp4"
            lower.endsWith(".aac") -> "audio/aac"
            lower.endsWith(".ogg") -> "audio/ogg"
            lower.endsWith(".flac") -> "audio/flac"
            else -> "audio/mpeg"
        }
    }

    override fun onCleared() {
        amplitudeJob?.cancel()
        speechCoordinator.release()
        super.onCleared()
    }
}
