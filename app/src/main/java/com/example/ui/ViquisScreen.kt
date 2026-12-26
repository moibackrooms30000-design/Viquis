package com.example.ui

import android.Manifest
import android.app.SearchManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.CalendarContract
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AppConnectorAction
import com.example.data.ConnectedAppTool
import com.example.data.GenerationState
import com.example.data.UiMessage
import com.example.data.ViquisMode
import com.example.data.ViquisStarters
import com.example.data.ViquisTone
import com.example.ui.components.ViquisAttachSheet
import com.example.ui.components.ViquisBottomActionRow
import com.example.ui.components.ViquisBrandGuideSheet
import com.example.ui.components.ViquisComposerBar
import com.example.ui.components.ViquisConnectedAppsSheet
import com.example.ui.components.ViquisHistorySheet
import com.example.ui.components.ViquisLogoMark
import com.example.ui.components.ViquisMarkdownText
import com.example.ui.components.ViquisModesSheet
import com.example.ui.components.ViquisNotesSheet
import com.example.ui.components.DeviceVoiceOption
import com.example.ui.components.ViquisProSheet
import com.example.ui.components.ViquisSettingsSheet
import com.example.ui.components.ViquisThinkingRow
import com.example.ui.components.ViquisTopBar
import com.example.ui.components.ViquisVideoStudioSheet
import com.example.ui.theme.ErrorContainerDark
import com.example.ui.theme.ErrorOnContainerDark
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OutlineHairline
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceBubble
import com.example.ui.theme.SurfaceButton
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.ViquisAmber
import com.example.ui.theme.ViquisGreen
import com.example.ui.theme.ViquisRed
import com.example.ui.theme.ViquisSkyBlue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private enum class ActiveSheet {
    HISTORY,
    MODES,
    APPS,
    BRAND,
    NOTES,
    ATTACH,
    PRO,
    VIDEO_STUDIO,
    SETTINGS,
}

@Composable
fun ViquisScreen(viewModel: ViquisViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()

    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val activeConversationId by viewModel.activeConversationId.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val selectedMode by viewModel.selectedMode.collectAsStateWithLifecycle()
    val selectedTone by viewModel.selectedTone.collectAsStateWithLifecycle()
    val inputText by viewModel.inputText.collectAsStateWithLifecycle()
    val attachment by viewModel.attachment.collectAsStateWithLifecycle()
    val generationState by viewModel.generationState.collectAsStateWithLifecycle()
    val autoSpeak by viewModel.autoSpeak.collectAsStateWithLifecycle()
    val isListening by viewModel.isListening.collectAsStateWithLifecycle()
    val trialState by viewModel.trialState.collectAsStateWithLifecycle()
    val voiceSettings by viewModel.voiceSettings.collectAsStateWithLifecycle()
    val usageStats by viewModel.usageStats.collectAsStateWithLifecycle()

    var activeSheet by remember { mutableStateOf<ActiveSheet?>(null) }
    var ttsReady by remember { mutableStateOf(false) }
    var availableSpanishVoices by remember { mutableStateOf<List<DeviceVoiceOption>>(emptyList()) }

    // TextToSpeech for reading Viquis replies in Spanish
    val tts = remember(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = engine?.setLanguage(Locale.forLanguageTag("es-ES"))
                if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                    ttsReady = true
                    val spanishVoices = runCatching {
                        engine?.voices
                            ?.filter { it.locale.language.equals("es", ignoreCase = true) && !it.isNetworkConnectionRequired }
                            ?.sortedBy { it.name }
                            ?.take(6)
                            ?.mapIndexed { idx, v ->
                                val region = v.locale.country.takeIf { it.isNotBlank() } ?: "ES"
                                DeviceVoiceOption(
                                    id = v.name,
                                    label = "Voz ${idx + 1} ($region)",
                                )
                            }
                            .orEmpty()
                    }.getOrDefault(emptyList())
                    availableSpanishVoices = spanishVoices
                }
            }
        }
        engine
    }

    fun speakText(text: String) {
        if (!ttsReady) {
            scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.msg_tts_unavailable)) }
            return
        }
        val selectedVoice = voiceSettings.voiceName?.let { targetName ->
            runCatching { tts.voices?.firstOrNull { it.name == targetName } }.getOrNull()
        } ?: run {
            val autoOption = availableSpanishVoices.getOrNull(
                voiceSettings.preset.preferredVoiceSlot % availableSpanishVoices.size.coerceAtLeast(1)
            )
            autoOption?.let { opt ->
                runCatching { tts.voices?.firstOrNull { it.name == opt.id } }.getOrNull()
            }
        }
        if (selectedVoice != null) {
            tts.voice = selectedVoice
        }
        tts.setPitch(voiceSettings.pitch)
        tts.setSpeechRate(voiceSettings.speechRate)
        val clean = text.replace(Regex("[*#`]+"), "").take(3800)
        tts.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "viquis_tts")
    }

    // SpeechRecognizer for live Spanish dictation
    val speechRecognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else {
            null
        }
    }

    DisposableEffect(Unit) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) = Unit
            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() {
                viewModel.setListening(false)
            }

            override fun onError(error: Int) {
                viewModel.setListening(false)
            }

            override fun onResults(results: Bundle?) {
                viewModel.setListening(false)
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    .orEmpty()
                if (spoken.isNotBlank()) {
                    viewModel.onInputChanged(spoken)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    .orEmpty()
                if (partial.isNotBlank()) {
                    viewModel.onInputChanged(partial)
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })

        onDispose {
            speechRecognizer?.destroy()
            tts.stop()
            tts.shutdown()
        }
    }

    fun beginVoiceListening() {
        if (speechRecognizer == null) {
            scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.msg_voice_unavailable)) }
            return
        }
        if (isListening) {
            speechRecognizer.stopListening()
            viewModel.setListening(false)
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-ES")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        viewModel.setListening(true)
        speechRecognizer.startListening(intent)
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            beginVoiceListening()
        } else {
            scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.msg_mic_denied)) }
        }
    }

    fun onVoiceTrigger() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            beginVoiceListening()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.attachImage(uri)
        }
    }

    // SAF Document Picker for plain text / markdown
    val docPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.importTextDocument(uri) { err ->
                scope.launch { snackbarHostState.showSnackbar(err) }
            }
        }
    }

    // Auto-scroll when messages arrive or streaming advances
    val streamLength = (generationState as? GenerationState.Streaming)?.partialText?.length ?: 0
    LaunchedEffect(messages.size, streamLength, generationState) {
        val target = messages.size + (if (generationState !is GenerationState.Idle) 1 else 0)
        if (target > 0) {
            listState.animateScrollToItem(target - 1)
        }
    }

    fun copyToClipboard(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Viquis", text))
        scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.msg_copied)) }
    }

    fun shareText(text: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(sendIntent, "Compartir con"))
    }

    fun launchConnectedTool(tool: ConnectedAppTool) {
        val lastReply = messages.lastOrNull { it.role == "model" }?.text.orEmpty()
        try {
            val intent = when (tool.action) {
                AppConnectorAction.EMAIL -> Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:")
                    putExtra(Intent.EXTRA_SUBJECT, "Nota de Viquis")
                    putExtra(Intent.EXTRA_TEXT, lastReply)
                }

                AppConnectorAction.CALENDAR -> Intent(Intent.ACTION_INSERT).apply {
                    data = CalendarContract.Events.CONTENT_URI
                    putExtra(CalendarContract.Events.TITLE, "Recordatorio de Viquis")
                    putExtra(CalendarContract.Events.DESCRIPTION, lastReply.take(500))
                }

                AppConnectorAction.WEB_SEARCH -> Intent(Intent.ACTION_WEB_SEARCH).apply {
                    putExtra(SearchManager.QUERY, inputText.ifBlank { "Viquis asistente IA" })
                }

                AppConnectorAction.SHARE -> Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, lastReply.ifBlank { "Hola desde Viquis" })
                }
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            scope.launch {
                snackbarHostState.showSnackbar("No hay una aplicación compatible instalada para ${tool.title}.")
            }
        }
    }

    val isBusy = generationState is GenerationState.Thinking || generationState is GenerationState.Streaming
    val showGreeting = messages.isEmpty() && generationState is GenerationState.Idle

    Scaffold(
        containerColor = ObsidianBlack,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack),
            contentAlignment = Alignment.TopCenter,
        ) {
            // Subtle ambient chromatic glow matching the Viquis leaf-swirl logo in the greeting view
            if (showGreeting) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    ViquisSkyBlue.copy(alpha = 0.08f),
                                    ViquisAmber.copy(alpha = 0.04f),
                                    Color.Transparent,
                                ),
                                radius = 780f,
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding(),
            ) {
                ViquisTopBar(
                    hasActiveConversation = messages.isNotEmpty(),
                    onMenuClick = { activeSheet = ActiveSheet.HISTORY },
                    onModesClick = { activeSheet = ActiveSheet.MODES },
                    onAppsClick = { activeSheet = ActiveSheet.APPS },
                    onSettingsClick = {
                        viewModel.refreshTrialState()
                        activeSheet = ActiveSheet.SETTINGS
                    },
                    onBrandClick = { activeSheet = ActiveSheet.BRAND },
                )

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    if (showGreeting) {
                        ViquisGreetingHero(
                            selectedMode = selectedMode,
                            selectedTone = selectedTone,
                            onModeBadgeClick = { activeSheet = ActiveSheet.MODES },
                            onOpenVideoStudio = { activeSheet = ActiveSheet.VIDEO_STUDIO },
                            onStarterClick = { starter ->
                                viewModel.sendPrompt(
                                    promptOverride = starter.prompt,
                                    modeOverride = starter.mode,
                                    onCompletedReply = if (autoSpeak) ::speakText else null,
                                )
                            },
                            modifier = Modifier.align(Alignment.Center),
                        )
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            items(messages, key = { it.id }) { msg ->
                                if (msg.role == "user") {
                                    UserMessageBubble(message = msg)
                                } else {
                                    ViquisMessageItem(
                                        text = msg.text,
                                        isStreaming = false,
                                        onCopy = { copyToClipboard(msg.text) },
                                        onSpeak = { speakText(msg.text) },
                                        onShare = { shareText(msg.text) },
                                    )
                                }
                            }

                            when (val state = generationState) {
                                GenerationState.Idle -> Unit
                                GenerationState.Thinking -> {
                                    item(key = "thinking") {
                                        ViquisThinkingRow()
                                    }
                                }

                                is GenerationState.Streaming -> {
                                    item(key = "streaming") {
                                        ViquisMessageItem(
                                            text = state.partialText,
                                            isStreaming = true,
                                            onCopy = { copyToClipboard(state.partialText) },
                                            onSpeak = { speakText(state.partialText) },
                                            onShare = { shareText(state.partialText) },
                                        )
                                    }
                                }

                                is GenerationState.SafetyBlocked -> {
                                    item(key = "safety_blocked") {
                                        SafetyBlockedCard(
                                            title = state.title,
                                            message = state.message,
                                            isCrisis = state.isCrisis,
                                            helpResource = state.helpResource,
                                            onDismiss = viewModel::clearError,
                                        )
                                    }
                                }

                                is GenerationState.Error -> {
                                    item(key = "error") {
                                        ErrorRetryCard(
                                            message = state.message,
                                            onRetry = {
                                                viewModel.clearError()
                                                viewModel.sendPrompt(
                                                    promptOverride = state.failedPrompt,
                                                    onCompletedReply = if (autoSpeak) ::speakText else null,
                                                )
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .padding(top = 6.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ViquisComposerBar(
                        inputText = inputText,
                        attachment = attachment,
                        isBusy = isBusy,
                        isListening = isListening,
                        onInputChanged = viewModel::onInputChanged,
                        onAttachClick = { activeSheet = ActiveSheet.ATTACH },
                        onNotesClick = { activeSheet = ActiveSheet.NOTES },
                        onVoiceClick = ::onVoiceTrigger,
                        onSendClick = {
                            viewModel.sendPrompt(
                                onCompletedReply = if (autoSpeak) ::speakText else null,
                            )
                        },
                        onStopClick = viewModel::stopGeneration,
                        onRemoveAttachment = viewModel::clearAttachment,
                    )

                    ViquisBottomActionRow(
                        onVoiceOrbClick = ::onVoiceTrigger,
                        onConnectAppsClick = { activeSheet = ActiveSheet.APPS },
                        onProClick = { activeSheet = ActiveSheet.PRO },
                    )
                }
            }
        }
    }

    when (activeSheet) {
        ActiveSheet.HISTORY -> ViquisHistorySheet(
            conversations = conversations,
            activeConversationId = activeConversationId,
            onDismiss = { activeSheet = null },
            onNewChat = viewModel::startNewConversation,
            onSelectConversation = viewModel::openConversation,
            onDeleteConversation = viewModel::deleteConversation,
            onOpenBrandGuide = { activeSheet = ActiveSheet.BRAND },
        )

        ActiveSheet.MODES -> ViquisModesSheet(
            selectedMode = selectedMode,
            selectedTone = selectedTone,
            onSelectMode = viewModel::selectMode,
            onSelectTone = viewModel::selectTone,
            onDismiss = { activeSheet = null },
        )

        ActiveSheet.APPS -> ViquisConnectedAppsSheet(
            onOpenVideoStudio = { activeSheet = ActiveSheet.VIDEO_STUDIO },
            onLaunchTool = ::launchConnectedTool,
            onInsertPrompt = { prompt -> viewModel.onInputChanged(prompt) },
            onDismiss = { activeSheet = null },
        )

        ActiveSheet.BRAND -> ViquisBrandGuideSheet(
            autoSpeak = autoSpeak,
            onToggleAutoSpeak = viewModel::toggleAutoSpeak,
            onDismiss = { activeSheet = null },
        )

        ActiveSheet.NOTES -> ViquisNotesSheet(
            onPickTemplate = { prefix -> viewModel.onInputChanged(prefix) },
            onDismiss = { activeSheet = null },
        )

        ActiveSheet.ATTACH -> ViquisAttachSheet(
            onPickImage = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onOpenVideoStudio = { activeSheet = ActiveSheet.VIDEO_STUDIO },
            onPickDocument = {
                docPickerLauncher.launch(arrayOf("text/plain", "text/markdown", "text/*"))
            },
            onDismiss = { activeSheet = null },
        )

        ActiveSheet.PRO -> {
            LaunchedEffect(Unit) { viewModel.refreshTrialState() }
            ViquisProSheet(
                trialState = trialState,
                onActivateTrial = {
                    val activated = viewModel.activateFreeTrial()
                    if (activated) {
                        scope.launch {
                            snackbarHostState.showSnackbar("Prueba activada: 3 días gratis con 100 imágenes.")
                        }
                    }
                },
                onDismiss = { activeSheet = null },
            )
        }
        ActiveSheet.VIDEO_STUDIO -> ViquisVideoStudioSheet(
            onDismiss = { activeSheet = null },
            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
            onVideoExported = viewModel::recordVideoExported,
        )

        ActiveSheet.SETTINGS -> {
            LaunchedEffect(Unit) { viewModel.refreshTrialState() }
            ViquisSettingsSheet(
                voiceSettings = voiceSettings,
                availableVoices = availableSpanishVoices,
                usageStats = usageStats,
                trialState = trialState,
                onSelectPreset = viewModel::selectVoicePreset,
                onSelectDeviceVoice = viewModel::selectDeviceVoice,
                onSpeechRateChange = viewModel::updateSpeechRate,
                onPitchChange = viewModel::updatePitch,
                onToggleAutoSpeak = viewModel::toggleAutoSpeak,
                onTestVoice = { speakText(voiceSettings.preset.samplePhrase) },
                onOpenPlans = { activeSheet = ActiveSheet.PRO },
                onOpenSafetyGuide = { activeSheet = ActiveSheet.BRAND },
                onDismiss = { activeSheet = null },
            )
        }
        null -> Unit
    }
}

@Composable
private fun ViquisGreetingHero(
    selectedMode: ViquisMode,
    selectedTone: ViquisTone,
    onModeBadgeClick: () -> Unit,
    onOpenVideoStudio: () -> Unit,
    onStarterClick: (com.example.data.PromptStarter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ViquisLogoMark(size = 56.dp)
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = stringResource(R.string.greeting_title),
            style = MaterialTheme.typography.displayMedium.copy(fontSize = 38.sp),
            color = TextPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.greeting_subtitle),
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
            color = TextSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(18.dp))

        Surface(
            onClick = onModeBadgeClick,
            shape = RoundedCornerShape(24.dp),
            color = SurfaceElevated,
            modifier = Modifier
                .border(1.dp, OutlineSubtle, RoundedCornerShape(24.dp))
                .testTag("active_mode_pill"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(selectedMode.accent),
                )
                Text(
                    text = "${selectedMode.title} · ${selectedTone.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                )
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = null,
                    tint = TextTertiary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Spacer(modifier = Modifier.width(4.dp))
            Surface(
                onClick = onOpenVideoStudio,
                shape = RoundedCornerShape(22.dp),
                color = SurfaceButton,
                modifier = Modifier
                    .border(1.dp, ViquisAmber.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                    .testTag("starter_video_studio_chip"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MovieCreation,
                        contentDescription = null,
                        tint = ViquisAmber,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Galería a video",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                    )
                }
            }
            ViquisStarters.forEach { starter ->
                Surface(
                    onClick = { onStarterClick(starter) },
                    shape = RoundedCornerShape(22.dp),
                    color = SurfaceButton,
                    modifier = Modifier
                        .border(1.dp, OutlineSubtle, RoundedCornerShape(22.dp))
                        .testTag("starter_chip"),
                ) {
                    Text(
                        text = starter.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(4.dp))
        }
    }
}

@Composable
private fun UserMessageBubble(message: UiMessage) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(initialValue = null, message.imageUri) {
        val uriStr = message.imageUri ?: return@produceState
        value = withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openInputStream(Uri.parse(uriStr))?.use { stream ->
                    val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                    BitmapFactory.decodeStream(stream, null, opts)
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 310.dp)
                .clip(RoundedCornerShape(22.dp, 22.dp, 6.dp, 22.dp))
                .background(SurfaceBubble)
                .border(1.dp, OutlineSubtle, RoundedCornerShape(22.dp, 22.dp, 6.dp, 22.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap!!.asImageBitmap(),
                    contentDescription = "Imagen enviada",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(14.dp)),
                )
            }
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary,
            )
        }
    }
}

@Composable
private fun ViquisMessageItem(
    text: String,
    isStreaming: Boolean,
    onCopy: () -> Unit,
    onSpeak: () -> Unit,
    onShare: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ViquisLogoMark(size = 22.dp)
            Text(
                text = "Viquis",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = TextSecondary,
            )
        }

        ViquisMarkdownText(
            content = text,
            modifier = Modifier.padding(start = 2.dp, end = 4.dp),
        )

        if (!isStreaming) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                IconButton(onClick = onCopy, modifier = Modifier.testTag("msg_copy_button")) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy),
                        tint = TextTertiary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                IconButton(onClick = onSpeak, modifier = Modifier.testTag("msg_speak_button")) {
                    Icon(
                        imageVector = Icons.Outlined.VolumeUp,
                        contentDescription = stringResource(R.string.cd_speak),
                        tint = TextTertiary,
                        modifier = Modifier.size(19.dp),
                    )
                }
                IconButton(onClick = onShare, modifier = Modifier.testTag("msg_share_button")) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = stringResource(R.string.cd_share),
                        tint = TextTertiary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ErrorRetryCard(
    message: String,
    onRetry: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ErrorContainerDark,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ViquisRed.copy(alpha = 0.4f), RoundedCornerShape(18.dp)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = ErrorOnContainerDark,
            )
            TextButton(
                onClick = onRetry,
                colors = ButtonDefaults.textButtonColors(contentColor = TextPrimary),
                modifier = Modifier.testTag("error_retry_button"),
            ) {
                Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.retry))
            }
        }
    }
}

@Composable
private fun SafetyBlockedCard(
    title: String,
    message: String,
    isCrisis: Boolean,
    helpResource: String?,
    onDismiss: () -> Unit,
) {
    val accent = if (isCrisis) ViquisSkyBlue else ViquisAmber
    val bg = if (isCrisis) SurfaceElevated else ErrorContainerDark.copy(alpha = 0.72f)
    val icon = if (isCrisis) Icons.Rounded.Favorite else Icons.Rounded.Shield

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bg,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
            .testTag("safety_blocked_card"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isCrisis) TextSecondary else ErrorOnContainerDark,
            )
            if (!helpResource.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceBubble,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ViquisSkyBlue.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                ) {
                    Text(
                        text = helpResource,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        color = TextPrimary,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = accent),
                modifier = Modifier.testTag("safety_dismiss_button"),
            ) {
                Text("Entendido")
            }
        }
    }
}

