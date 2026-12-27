package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FREE_PLAN_IMAGE_LIMIT
import com.example.data.MemoryUiState
import com.example.data.TRIAL_DURATION_DAYS
import com.example.data.TrialStatus
import com.example.data.TrialUiState
import com.example.data.UsageStats
import com.example.data.VoicePreset
import com.example.data.VoiceSettings
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OutlineHairline
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceBubble
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceSheet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.ViquisAmber
import com.example.ui.theme.ViquisGreen
import com.example.ui.theme.ViquisSkyBlue
import java.util.Locale
import kotlin.math.max

data class DeviceVoiceOption(
    val id: String,
    val label: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViquisSettingsSheet(
    voiceSettings: VoiceSettings,
    availableVoices: List<DeviceVoiceOption>,
    usageStats: UsageStats,
    trialState: TrialUiState,
    memoryState: MemoryUiState,
    onSelectPreset: (VoicePreset) -> Unit,
    onSelectDeviceVoice: (String?) -> Unit,
    onSpeechRateChange: (Float) -> Unit,
    onPitchChange: (Float) -> Unit,
    onToggleAutoSpeak: () -> Unit,
    onTestVoice: () -> Unit,
    onOpenMemory: () -> Unit,
    onOpenPlans: () -> Unit,
    onOpenSafetyGuide: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val activePlanLabel = when (trialState.status) {
        TrialStatus.ACTIVE -> "Prueba $TRIAL_DURATION_DAYS días gratis"
        TrialStatus.NOT_STARTED -> "Plan Gratis ($FREE_PLAN_IMAGE_LIMIT img · prueba disponible)"
        TrialStatus.EXPIRED -> "Plan Gratis ($FREE_PLAN_IMAGE_LIMIT img)"
    }
    val activeLimit = if (trialState.status == TrialStatus.ACTIVE) {
        trialState.imagesLimit
    } else {
        FREE_PLAN_IMAGE_LIMIT
    }
    val imagesUsedShown = if (trialState.status == TrialStatus.ACTIVE) {
        trialState.imagesLimit - trialState.imagesRemaining
    } else {
        usageStats.windowImagesUsed
    }
    val imagesRemaining = max(0, activeLimit - imagesUsedShown)
    val imageProgress = (imagesUsedShown.toFloat() / max(1, activeLimit).toFloat()).coerceIn(0f, 1f)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceSheet,
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Configuración",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
            )

            // Usage & Limits Dashboard Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(SurfaceElevated)
                    .border(1.dp, OutlineSubtle, RoundedCornerShape(22.dp))
                    .padding(16.dp)
                    .testTag("settings_usage_card"),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Uso y límites",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                        Text(
                            text = activePlanLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (trialState.status == TrialStatus.ACTIVE) ViquisGreen else AccentBlue,
                        )
                    }
                    if (trialState.status == TrialStatus.ACTIVE) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(ViquisGreen.copy(alpha = 0.18f))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = trialState.timeRemainingLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = ViquisGreen,
                            )
                        }
                    }
                }

                // Image Quota Progress
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Imágenes usadas",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                        Text(
                            text = "$imagesUsedShown / $activeLimit",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { imageProgress },
                        color = if (imageProgress > 0.85f) ViquisAmber else ViquisSkyBlue,
                        trackColor = SurfaceBubble,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape),
                    )
                    Text(
                        text = if (trialState.status == TrialStatus.ACTIVE) {
                            "Te quedan $imagesRemaining imágenes en tu prueba (${trialState.timeRemainingLabel})."
                        } else {
                            "Te quedan $imagesRemaining imágenes · ${usageStats.resetTimeLabel}."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextTertiary,
                    )
                }

                HorizontalDivider(color = OutlineSubtle)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    UsageMiniStat(
                        label = "Hoy",
                        value = usageStats.messagesToday.toString(),
                        sub = "mensajes",
                        modifier = Modifier.weight(1f),
                    )
                    UsageMiniStat(
                        label = "Total IA",
                        value = usageStats.totalMessages.toString(),
                        sub = "mensajes",
                        modifier = Modifier.weight(1f),
                    )
                    UsageMiniStat(
                        label = "Videos",
                        value = usageStats.videosCreated.toString(),
                        sub = "MP4",
                        modifier = Modifier.weight(1f),
                    )
                }

                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenPlans()
                    },
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_open_plans_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = ViquisAmber,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ver planes y límites", color = TextPrimary)
                }
            }

            // Connected Memory shortcut card (ChatGPT / Gemini)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (memoryState.isConnected && memoryState.enabled) {
                            ViquisGreen.copy(alpha = 0.5f)
                        } else {
                            OutlineSubtle
                        },
                        RoundedCornerShape(18.dp),
                    )
                    .clickable {
                        onDismiss()
                        onOpenMemory()
                    }
                    .testTag("settings_memory_row"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Psychology,
                        contentDescription = null,
                        tint = if (memoryState.isConnected) ViquisGreen else ViquisSkyBlue,
                        modifier = Modifier.size(22.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Memoria con ChatGPT o Gemini",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                        )
                        Text(
                            text = if (memoryState.isConnected) {
                                "Conectada: ${memoryState.connectedProvider.label} (${memoryState.entries.size} recuerdos)"
                            } else {
                                "Conecta tus recuerdos para que Viquis te conozca mejor"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (memoryState.isConnected) ViquisGreen else TextSecondary,
                        )
                    }
                }
            }

            // Voice Customization Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(SurfaceElevated)
                    .border(1.dp, OutlineSubtle, RoundedCornerShape(22.dp))
                    .padding(16.dp)
                    .testTag("settings_voice_card"),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = null,
                        tint = ViquisSkyBlue,
                        modifier = Modifier.size(21.dp),
                    )
                    Text(
                        text = "Voz de Viquis",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                }

                // Signature Viquis voices (2x2 grid so every name reads clearly)
                val voiceRows = VoicePreset.entries.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    voiceRows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            pair.forEach { preset ->
                                val active = voiceSettings.preset == preset
                                Surface(
                                    onClick = { onSelectPreset(preset) },
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (active) TextPrimary else SurfaceBubble,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 58.dp)
                                        .border(
                                            1.dp,
                                            if (active) TextPrimary else OutlineHairline,
                                            RoundedCornerShape(18.dp),
                                        )
                                        .testTag("voice_preset_${preset.id}"),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                text = preset.label,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                ),
                                                color = if (active) ObsidianBlack else TextPrimary,
                                                maxLines = 1,
                                            )
                                            if (active) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = ObsidianBlack,
                                                    modifier = Modifier.size(15.dp),
                                                )
                                            }
                                        }
                                        Text(
                                            text = preset.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (active) ObsidianBlack.copy(alpha = 0.72f) else TextSecondary,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Installed Spanish device voices if available
                if (availableVoices.isNotEmpty()) {
                    Text(
                        text = "Voces en español instaladas",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val isDefaultSelected = voiceSettings.voiceName == null
                        DeviceVoiceChip(
                            label = "Predeterminada",
                            selected = isDefaultSelected,
                            onClick = { onSelectDeviceVoice(null) },
                        )
                        availableVoices.forEach { voice ->
                            DeviceVoiceChip(
                                label = voice.label,
                                selected = voiceSettings.voiceName == voice.id,
                                onClick = { onSelectDeviceVoice(voice.id) },
                            )
                        }
                    }
                }

                // Speed slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Speed,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Velocidad",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        Text(
                            text = String.format(Locale.US, "%.2fx", voiceSettings.speechRate),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary,
                        )
                    }
                    Slider(
                        value = voiceSettings.speechRate,
                        onValueChange = onSpeechRateChange,
                        valueRange = 0.7f..1.4f,
                        colors = SliderDefaults.colors(
                            thumbColor = TextPrimary,
                            activeTrackColor = ViquisSkyBlue,
                            inactiveTrackColor = SurfaceBubble,
                        ),
                    )
                }

                // Pitch slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Tono de voz",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                        Text(
                            text = String.format(Locale.US, "%.2fx", voiceSettings.pitch),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary,
                        )
                    }
                    Slider(
                        value = voiceSettings.pitch,
                        onValueChange = onPitchChange,
                        valueRange = 0.75f..1.3f,
                        colors = SliderDefaults.colors(
                            thumbColor = TextPrimary,
                            activeTrackColor = ViquisAmber,
                            inactiveTrackColor = SurfaceBubble,
                        ),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = ViquisSkyBlue,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Lectura automática",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                        )
                        Text(
                            text = "Lee cada respuesta al terminar",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                    Switch(
                        checked = voiceSettings.autoSpeak,
                        onCheckedChange = { onToggleAutoSpeak() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBlack,
                            checkedTrackColor = ViquisSkyBlue,
                        ),
                    )
                }

                Button(
                    onClick = onTestVoice,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TextPrimary,
                        contentColor = ObsidianBlack,
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_test_voice_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Probar voz", style = MaterialTheme.typography.labelLarge)
                }
            }

            // Safety & Identity shortcut
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, OutlineSubtle, RoundedCornerShape(18.dp))
                    .clickable {
                        onDismiss()
                        onOpenSafetyGuide()
                    }
                    .testTag("settings_safety_row"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = ViquisAmber,
                        modifier = Modifier.size(22.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Identidad y lineamientos de seguridad",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                        )
                        Text(
                            text = "Ver logo, guía de voz y reglas de contenido",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UsageMiniStat(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceBubble)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = TextPrimary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
        )
        Text(
            text = sub,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = TextTertiary,
        )
    }
}

@Composable
private fun DeviceVoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) ViquisSkyBlue.copy(alpha = 0.2f) else SurfaceBubble,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .border(
                1.dp,
                if (selected) ViquisSkyBlue else OutlineHairline,
                RoundedCornerShape(18.dp),
            ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = ViquisSkyBlue,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) TextPrimary else TextSecondary,
            )
        }
    }
}
