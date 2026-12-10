package com.example.speech

import android.content.Context
import android.content.Intent
import android.media.MediaRecorder
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

private const val TAG = "SpeechCoordinator"

class SpeechCoordinator(private val context: Context) {

    private var speechRecognizer: SpeechRecognizer? = null
    private var mediaRecorder: MediaRecorder? = null
    private var recordingFile: File? = null

    private var tts: TextToSpeech? = null
    private var ttsReady: Boolean = false
    private var pendingSpeakText: String? = null
    private var pendingSpeakEnglish: Boolean = true

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            ttsReady = (status == TextToSpeech.SUCCESS)
            if (ttsReady) {
                pendingSpeakText?.let { text ->
                    speak(text, pendingSpeakEnglish)
                    pendingSpeakText = null
                }
            }
        }
    }

    fun isDeviceSpeechAvailable(): Boolean =
        SpeechRecognizer.isRecognitionAvailable(context)

    fun startDeviceListening(
        languageTag: String,
        preferOffline: Boolean,
        onPartial: (String) -> Unit,
        onRms: (Float) -> Unit,
        onResult: (String) -> Unit,
        onUnsupportedLanguageOrUnavailable: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!isDeviceSpeechAvailable()) {
            onUnsupportedLanguageOrUnavailable("Device speech recognition service is unavailable.")
            return
        }

        stopDeviceListening()

        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        speechRecognizer = recognizer

        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {
                val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                onRms(normalized)
            }

            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}

            override fun onError(error: Int) {
                val message = mapSpeechError(error)
                Log.w(TAG, "SpeechRecognizer error=$error ($message)")
                if (error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ||
                    error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ||
                    error == SpeechRecognizer.ERROR_CLIENT
                ) {
                    onUnsupportedLanguageOrUnavailable(message)
                } else {
                    onError(message)
                }
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val best = matches?.firstOrNull()?.trim().orEmpty()
                if (best.isNotEmpty()) {
                    onResult(best)
                } else {
                    onError("No speech detected. Please try speaking again.")
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val partial = matches?.firstOrNull()?.trim().orEmpty()
                if (partial.isNotEmpty()) {
                    onPartial(partial)
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            if (preferOffline) {
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            }
        }

        try {
            recognizer.startListening(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start SpeechRecognizer", e)
            onUnsupportedLanguageOrUnavailable(e.localizedMessage ?: "Speech recognition failed to start.")
        }
    }

    fun stopDeviceListening() {
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.destroy()
        } catch (e: Exception) {
            Log.w(TAG, "Error stopping SpeechRecognizer", e)
        } finally {
            speechRecognizer = null
        }
    }

    fun startAudioRecording(): Boolean {
        stopAudioRecording()
        val file = File(context.cacheDir, "shona_voice_${System.currentTimeMillis()}.m4a")
        recordingFile = file

        val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }

        return try {
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(16000)
                setAudioEncodingBitRate(64000)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            mediaRecorder = recorder
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start MediaRecorder", e)
            runCatching { recorder.release() }
            mediaRecorder = null
            runCatching { file.delete() }
            recordingFile = null
            false
        }
    }

    suspend fun stopAudioRecordingAndReadBytes(): ByteArray? = withContext(Dispatchers.IO) {
        val recorder = mediaRecorder
        val file = recordingFile
        mediaRecorder = null
        recordingFile = null

        try {
            recorder?.stop()
        } catch (e: Exception) {
            Log.w(TAG, "MediaRecorder stop warning", e)
        } finally {
            runCatching { recorder?.release() }
        }

        if (file == null || !file.exists()) return@withContext null
        return@withContext try {
            val bytes = file.readBytes()
            file.delete()
            bytes.takeIf { it.isNotEmpty() }
        } catch (e: Exception) {
            Log.e(TAG, "Failed reading recorded audio", e)
            null
        }
    }

    fun stopAudioRecording() {
        val recorder = mediaRecorder
        val file = recordingFile
        mediaRecorder = null
        recordingFile = null
        runCatching { recorder?.stop() }
        runCatching { recorder?.release() }
        runCatching { file?.delete() }
    }

    fun sampleRecordingAmplitude(): Float {
        return try {
            val amp = mediaRecorder?.maxAmplitude ?: 0
            (amp / 16000f).coerceIn(0f, 1f)
        } catch (_: Exception) {
            0f
        }
    }

    fun speak(text: String, isEnglish: Boolean) {
        val cleanText = text.trim()
        if (cleanText.isBlank()) return

        val engine = tts ?: return
        if (!ttsReady) {
            pendingSpeakText = cleanText
            pendingSpeakEnglish = isEnglish
            return
        }

        val targetLocale = if (isEnglish) Locale.US else Locale.forLanguageTag("sn-ZW")
        val availability = engine.isLanguageAvailable(targetLocale)
        if (availability >= TextToSpeech.LANG_AVAILABLE) {
            engine.language = targetLocale
        } else {
            // Fallback to clear phonetic reading rate with default English/bantu-friendly cadence
            engine.language = Locale.US
        }
        engine.setSpeechRate(if (isEnglish) 1.0f else 0.85f)
        engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "shonabridge_${System.currentTimeMillis()}")
    }

    fun release() {
        stopDeviceListening()
        stopAudioRecording()
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }

    private fun mapSpeechError(errorCode: Int): String = when (errorCode) {
        SpeechRecognizer.ERROR_AUDIO -> "Audio recording error. Please check your microphone."
        SpeechRecognizer.ERROR_CLIENT -> "Speech recognizer was interrupted."
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required."
        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
            "Network unavailable for on-device speech service."
        SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch that. Try speaking a bit closer to the mic."
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech recognizer is busy. Please try again."
        SpeechRecognizer.ERROR_SERVER -> "Speech recognition server error."
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech heard. Tap the mic and try again."
        SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
        SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ->
            "Shona on-device voice pack is not installed on this device."
        else -> "Speech recognition error ($errorCode)."
    }
}
