package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChatAttachment
import com.example.data.ConversationEntity
import com.example.data.GenerationState
import com.example.data.SafetyCheckResult
import com.example.data.TrialStatus
import com.example.data.TrialUiState
import com.example.data.UiMessage
import com.example.data.UsageStats
import com.example.data.ViquisAiRepository
import com.example.data.ViquisDatabase
import com.example.data.ViquisHistoryRepository
import com.example.data.ViquisMode
import com.example.data.ViquisSafetyPolicy
import com.example.data.ViquisSettingsManager
import com.example.data.ViquisTone
import com.example.data.ViquisTrialManager
import com.example.data.VoicePreset
import com.example.data.VoiceSettings
import com.google.firebase.ai.type.PromptBlockedException
import com.google.firebase.ai.type.ResponseStoppedException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

private const val TAG = "ViquisViewModel"
private const val MAX_IMAGE_DIMENSION = 1024
private const val MAX_DOC_CHARS = 12_000

@OptIn(ExperimentalCoroutinesApi::class)
class ViquisViewModel(application: Application) : AndroidViewModel(application) {

    private val database = ViquisDatabase.getInstance(application)
    private val historyRepo = ViquisHistoryRepository(database.viquisDao())
    private val aiRepo = ViquisAiRepository()
    private val trialManager = ViquisTrialManager(application)
    private val settingsManager = ViquisSettingsManager(application)

    private val _activeConversationId = MutableStateFlow<Long?>(null)
    val activeConversationId: StateFlow<Long?> = _activeConversationId.asStateFlow()

    val conversations: StateFlow<List<ConversationEntity>> =
        historyRepo.observeConversations().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val messages: StateFlow<List<UiMessage>> = _activeConversationId
        .flatMapLatest { convId ->
            if (convId == null) {
                flowOf(emptyList())
            } else {
                historyRepo.observeMessages(convId).map { list ->
                    list.map {
                        UiMessage(
                            id = it.id,
                            role = it.role,
                            text = it.text,
                            imageUri = it.imageUri,
                            createdAt = it.createdAt,
                        )
                    }
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    private val _selectedMode = MutableStateFlow(ViquisMode.GENERAL)
    val selectedMode: StateFlow<ViquisMode> = _selectedMode.asStateFlow()

    private val _selectedTone = MutableStateFlow(ViquisTone.BALANCED)
    val selectedTone: StateFlow<ViquisTone> = _selectedTone.asStateFlow()

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    private val _attachment = MutableStateFlow<ChatAttachment?>(null)
    val attachment: StateFlow<ChatAttachment?> = _attachment.asStateFlow()

    private val _generationState = MutableStateFlow<GenerationState>(GenerationState.Idle)
    val generationState: StateFlow<GenerationState> = _generationState.asStateFlow()

    private val _voiceSettings = MutableStateFlow(settingsManager.getVoiceSettings())
    val voiceSettings: StateFlow<VoiceSettings> = _voiceSettings.asStateFlow()

    private val _usageStats = MutableStateFlow(settingsManager.getUsageStats())
    val usageStats: StateFlow<UsageStats> = _usageStats.asStateFlow()

    private val _autoSpeak = MutableStateFlow(settingsManager.getVoiceSettings().autoSpeak)
    val autoSpeak: StateFlow<Boolean> = _autoSpeak.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _trialState = MutableStateFlow(trialManager.getState())
    val trialState: StateFlow<TrialUiState> = _trialState.asStateFlow()

    private var streamingJob: Job? = null

    fun refreshTrialState() {
        _trialState.value = trialManager.getState()
        _usageStats.value = settingsManager.getUsageStats()
    }

    fun selectVoicePreset(preset: VoicePreset) {
        _voiceSettings.value = settingsManager.saveVoicePreset(preset)
    }

    fun selectDeviceVoice(voiceName: String?) {
        _voiceSettings.value = settingsManager.saveVoiceName(voiceName)
    }

    fun updateSpeechRate(rate: Float) {
        _voiceSettings.value = settingsManager.saveSpeechRate(rate)
    }

    fun updatePitch(pitch: Float) {
        _voiceSettings.value = settingsManager.savePitch(pitch)
    }

    fun recordVideoExported() {
        _usageStats.value = settingsManager.recordVideoCreated()
    }

    fun activateFreeTrial(): Boolean {
        val before = trialManager.getState()
        if (before.status != TrialStatus.NOT_STARTED) {
            _trialState.value = before
            return false
        }
        _trialState.value = trialManager.activateTrial()
        return true
    }

    fun onInputChanged(value: String) {
        _inputText.value = value
    }

    fun setListening(listening: Boolean) {
        _isListening.value = listening
    }

    fun toggleAutoSpeak() {
        val next = !_autoSpeak.value
        _autoSpeak.value = next
        _voiceSettings.value = settingsManager.saveAutoSpeak(next)
    }

    fun selectMode(mode: ViquisMode) {
        _selectedMode.value = mode
        persistStyleIfNeeded()
    }

    fun selectTone(tone: ViquisTone) {
        _selectedTone.value = tone
        persistStyleIfNeeded()
    }

    private fun persistStyleIfNeeded() {
        val convId = _activeConversationId.value ?: return
        val mode = _selectedMode.value
        val tone = _selectedTone.value
        viewModelScope.launch {
            historyRepo.updateStyle(convId, mode, tone)
        }
    }

    fun attachImage(uri: Uri) {
        _attachment.value = ChatAttachment(
            uriString = uri.toString(),
            displayName = "Imagen adjunta",
            isImage = true,
        )
    }

    fun clearAttachment() {
        _attachment.value = null
    }

    fun importTextDocument(uri: Uri, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val extracted = withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use { stream ->
                        BufferedReader(InputStreamReader(stream)).readText()
                    }.orEmpty().take(MAX_DOC_CHARS)
                }
                if (extracted.isNotBlank()) {
                    val prefix = if (_inputText.value.isBlank()) {
                        "Resume y destaca los puntos clave de este documento:\n\n"
                    } else {
                        "${_inputText.value.trim()}\n\n"
                    }
                    _inputText.value = prefix + extracted
                } else {
                    onError("El documento está vacío o no contiene texto legible.")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to read document", e)
                onError("No se pudo leer el archivo seleccionado.")
            }
        }
    }

    fun startNewConversation() {
        streamingJob?.cancel()
        streamingJob = null
        _generationState.value = GenerationState.Idle
        _activeConversationId.value = null
        _inputText.value = ""
        _attachment.value = null
    }

    fun openConversation(conversation: ConversationEntity) {
        streamingJob?.cancel()
        streamingJob = null
        _generationState.value = GenerationState.Idle
        _activeConversationId.value = conversation.id
        _selectedMode.value = ViquisMode.fromId(conversation.modeId)
        _selectedTone.value = ViquisTone.fromId(conversation.toneId)
        _attachment.value = null
    }

    fun deleteConversation(conversationId: Long) {
        viewModelScope.launch {
            if (_activeConversationId.value == conversationId) {
                startNewConversation()
            }
            historyRepo.deleteConversation(conversationId)
        }
    }

    fun stopGeneration() {
        streamingJob?.cancel()
        streamingJob = null
        val current = _generationState.value
        if (current is GenerationState.Streaming && current.partialText.isNotBlank()) {
            val convId = _activeConversationId.value
            if (convId != null) {
                viewModelScope.launch {
                    historyRepo.saveMessage(convId, "model", current.partialText)
                }
            }
        }
        _generationState.value = GenerationState.Idle
    }

    fun clearError() {
        if (_generationState.value is GenerationState.Error ||
            _generationState.value is GenerationState.SafetyBlocked
        ) {
            _generationState.value = GenerationState.Idle
        }
    }

    fun sendPrompt(
        promptOverride: String? = null,
        modeOverride: ViquisMode? = null,
        onCompletedReply: ((String) -> Unit)? = null,
    ) {
        if (modeOverride != null) {
            _selectedMode.value = modeOverride
        }
        val rawText = (promptOverride ?: _inputText.value).trim()
        val pendingAttachment = _attachment.value
        if (rawText.isEmpty() && pendingAttachment == null) return

        // Pre-send safety check (never sends prohibited content or saves it to history)
        val safetyResult = ViquisSafetyPolicy.checkInput(rawText)
        if (safetyResult is SafetyCheckResult.Blocked) {
            streamingJob?.cancel()
            _inputText.value = ""
            _attachment.value = null
            _generationState.value = GenerationState.SafetyBlocked(
                title = safetyResult.title,
                message = safetyResult.message,
                isCrisis = safetyResult.isCrisis,
                helpResource = safetyResult.helpResource,
            )
            return
        }

        streamingJob?.cancel()
        _inputText.value = ""
        _attachment.value = null
        _generationState.value = GenerationState.Thinking

        val mode = _selectedMode.value
        val tone = _selectedTone.value
        val visiblePrompt = rawText.ifEmpty { "Analiza esta imagen y dime lo más importante." }

        streamingJob = viewModelScope.launch {
            try {
                val convId = _activeConversationId.value ?: run {
                    val title = generateShortTitle(visiblePrompt)
                    val newId = historyRepo.createConversation(title, mode, tone)
                    _activeConversationId.value = newId
                    newId
                }

                val priorHistory = historyRepo.getMessagesOnce(convId).map {
                    UiMessage(
                        id = it.id,
                        role = it.role,
                        text = it.text,
                        imageUri = it.imageUri,
                        createdAt = it.createdAt,
                    )
                }

                historyRepo.saveMessage(
                    conversationId = convId,
                    role = "user",
                    text = visiblePrompt,
                    imageUri = pendingAttachment?.uriString,
                )

                val hasImg = pendingAttachment?.isImage == true
                _usageStats.value = settingsManager.recordMessage(hasImage = hasImg)
                if (hasImg) {
                    _trialState.value = trialManager.consumeImage()
                }

                val bitmap = if (pendingAttachment?.isImage == true) {
                    withContext(Dispatchers.IO) {
                        decodeDownscaledBitmap(Uri.parse(pendingAttachment.uriString))
                    }
                } else {
                    null
                }

                val finalReply = aiRepo.streamReply(
                    historyMessages = priorHistory,
                    userText = visiblePrompt,
                    attachedBitmap = bitmap,
                    mode = mode,
                    tone = tone,
                    onChunk = { accumulated ->
                        _generationState.value = GenerationState.Streaming(accumulated)
                    },
                )

                if (finalReply.isNotBlank()) {
                    historyRepo.saveMessage(
                        conversationId = convId,
                        role = "model",
                        text = finalReply,
                    )
                    _generationState.value = GenerationState.Idle
                    onCompletedReply?.invoke(finalReply)
                } else {
                    _generationState.value = GenerationState.Error(
                        message = "Viquis no recibió respuesta en este intento. Intenta de nuevo.",
                        failedPrompt = visiblePrompt,
                    )
                }
            } catch (e: PromptBlockedException) {
                Log.w(TAG, "Prompt blocked by Firebase AI safety settings", e)
                _generationState.value = GenerationState.SafetyBlocked(
                    title = "Contenido bloqueado por seguridad",
                    message = "El texto o la imagen enviada incumple los lineamientos de seguridad de Viquis (pornografía, violencia, suicidio, acoso o peligro).",
                )
            } catch (e: ResponseStoppedException) {
                Log.w(TAG, "Response stopped by Firebase AI safety filter", e)
                _generationState.value = GenerationState.SafetyBlocked(
                    title = "Respuesta detenida por seguridad",
                    message = "Esta respuesta fue detenida porque puede incumplir los lineamientos de seguridad de Viquis.",
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI generation timed out", e)
                _generationState.value = GenerationState.Error(
                    message = "La respuesta tardó demasiado. Verifica tu conexión e inténtalo de nuevo.",
                    failedPrompt = visiblePrompt,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI generation failed", e)
                val friendlyMessage = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "No se pudo conectar con la IA en este momento."
                _generationState.value = GenerationState.Error(
                    message = friendlyMessage,
                    failedPrompt = visiblePrompt,
                )
            }
        }
    }

    private fun generateShortTitle(text: String): String {
        val cleaned = text.replace(Regex("\\s+"), " ").trim()
        val words = cleaned.split(" ").take(5)
        val joined = words.joinToString(" ")
        return if (joined.length > 38) joined.take(35).trimEnd() + "…" else joined
    }

    private fun decodeDownscaledBitmap(uri: Uri): Bitmap? {
        return try {
            val resolver = getApplication<Application>().contentResolver
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            var sampleSize = 1
            while (
                boundsOpts.outWidth / sampleSize > MAX_IMAGE_DIMENSION ||
                boundsOpts.outHeight / sampleSize > MAX_IMAGE_DIMENSION
            ) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to decode attached bitmap", e)
            null
        }
    }
}
