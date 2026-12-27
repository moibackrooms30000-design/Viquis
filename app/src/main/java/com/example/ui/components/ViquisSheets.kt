package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppConnectorAction
import com.example.data.ConnectedAppTool
import com.example.data.ConversationEntity
import com.example.data.ViquisConnectedTools
import com.example.data.ViquisMode
import com.example.data.ViquisNoteTemplates
import com.example.data.ViquisSafetyPolicy
import com.example.data.ViquisTone
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OutlineHairline
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceBubble
import com.example.ui.theme.SurfaceButton
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceSheet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.ViquisAmber
import com.example.ui.theme.ViquisDeepBlue
import com.example.ui.theme.ViquisGreen
import com.example.ui.theme.ViquisRed
import com.example.ui.theme.ViquisSkyBlue
import com.example.ui.theme.ViquisYellow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViquisHistorySheet(
    conversations: List<ConversationEntity>,
    activeConversationId: Long?,
    onDismiss: () -> Unit,
    onNewChat: () -> Unit,
    onSelectConversation: (ConversationEntity) -> Unit,
    onDeleteConversation: (Long) -> Unit,
    onOpenBrandGuide: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceSheet,
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ViquisLogoMark(size = 28.dp)
                    Text(
                        text = "Viquis",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                    )
                }
                Button(
                    onClick = {
                        onNewChat()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TextPrimary,
                        contentColor = ObsidianBlack,
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.testTag("sheet_new_chat_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.cd_new_chat),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Nuevo chat", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Conversaciones guardadas",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                modifier = Modifier.padding(bottom = 8.dp),
            )

            if (conversations.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, OutlineSubtle, RoundedCornerShape(18.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChatBubbleOutline,
                            contentDescription = null,
                            tint = TextTertiary,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Aún no tienes conversaciones guardadas.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(conversations, key = { it.id }) { conv ->
                        val isSelected = conv.id == activeConversationId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) SurfaceBubble else SurfaceElevated)
                                .border(
                                    1.dp,
                                    if (isSelected) AccentBlue.copy(alpha = 0.5f) else OutlineSubtle,
                                    RoundedCornerShape(16.dp),
                                )
                                .clickable {
                                    onSelectConversation(conv)
                                    onDismiss()
                                }
                                .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(ViquisMode.fromId(conv.modeId).accent),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = conv.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    ),
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${ViquisMode.fromId(conv.modeId).title} · ${ViquisTone.fromId(conv.toneId).label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextTertiary,
                                    maxLines = 1,
                                )
                            }
                            IconButton(
                                onClick = { onDeleteConversation(conv.id) },
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = stringResource(R.string.cd_delete_chat),
                                    tint = TextTertiary,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = OutlineSubtle)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        onDismiss()
                        onOpenBrandGuide()
                    }
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.RecordVoiceOver,
                    contentDescription = null,
                    tint = ViquisAmber,
                    modifier = Modifier.size(22.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Personalidad y guía de voz",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Ver logo, saludos y estilo de Viquis",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViquisModesSheet(
    selectedMode: ViquisMode,
    selectedTone: ViquisTone,
    onSelectMode: (ViquisMode) -> Unit,
    onSelectTone: (ViquisTone) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
        ) {
            Text(
                text = "Personalidad y modos",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Ajusta el tono de voz y el enfoque con el que responde Viquis.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Tono de voz",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ViquisTone.entries.forEach { tone ->
                    val active = tone == selectedTone
                    Surface(
                        onClick = { onSelectTone(tone) },
                        shape = RoundedCornerShape(20.dp),
                        color = if (active) TextPrimary else SurfaceElevated,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .border(
                                1.dp,
                                if (active) TextPrimary else OutlineHairline,
                                RoundedCornerShape(20.dp),
                            )
                            .testTag("tone_chip_${tone.id}"),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                            Text(
                                text = tone.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                ),
                                color = if (active) ObsidianBlack else TextPrimary,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = selectedTone.description,
                style = MaterialTheme.typography.bodySmall,
                color = AccentBlue,
            )

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Modo de ayuda",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
            )
            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ViquisMode.entries.forEach { mode ->
                    val active = mode == selectedMode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (active) SurfaceBubble else SurfaceElevated)
                            .border(
                                1.dp,
                                if (active) mode.accent.copy(alpha = 0.7f) else OutlineSubtle,
                                RoundedCornerShape(18.dp),
                            )
                            .clickable { onSelectMode(mode) }
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("mode_row_${mode.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(mode.accent),
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mode.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                            )
                            Text(
                                text = mode.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        if (active) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Seleccionado",
                                tint = mode.accent,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViquisConnectedAppsSheet(
    memoryConnectedLabel: String?,
    onOpenMemory: () -> Unit,
    onOpenVideoStudio: () -> Unit,
    onLaunchTool: (ConnectedAppTool) -> Unit,
    onInsertPrompt: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Conectar aplicaciones",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
            )
            Text(
                text = "Usa las acciones reales de tu teléfono junto con Viquis.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Memory bridge card for ChatGPT & Gemini
            Surface(
                onClick = {
                    onDismiss()
                    onOpenMemory()
                },
                shape = RoundedCornerShape(18.dp),
                color = SurfaceBubble,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (memoryConnectedLabel != null) ViquisGreen.copy(alpha = 0.6f) else ViquisSkyBlue.copy(alpha = 0.55f),
                        RoundedCornerShape(18.dp),
                    )
                    .testTag("apps_memory_card"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(ViquisSkyBlue.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Psychology,
                            contentDescription = null,
                            tint = if (memoryConnectedLabel != null) ViquisGreen else ViquisSkyBlue,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Memoria con ChatGPT o Gemini",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                        )
                        Text(
                            text = memoryConnectedLabel ?: "Importa y sincroniza tus recuerdos",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (memoryConnectedLabel != null) ViquisGreen else TextSecondary,
                        )
                    }
                    Text(
                        text = if (memoryConnectedLabel != null) "Activa" else "Conectar",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (memoryConnectedLabel != null) ViquisGreen else ViquisSkyBlue,
                    )
                }
            }

            Surface(
                onClick = {
                    onDismiss()
                    onOpenVideoStudio()
                },
                shape = RoundedCornerShape(18.dp),
                color = SurfaceBubble,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ViquisAmber.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                    .testTag("apps_video_studio_card"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(ViquisAmber.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MovieCreation,
                            contentDescription = null,
                            tint = ViquisAmber,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Galería a video",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                        )
                        Text(
                            text = "Convierte tus fotos en un video MP4 real",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                    Text(
                        text = "Crear",
                        style = MaterialTheme.typography.labelLarge,
                        color = ViquisAmber,
                    )
                }
            }

            ViquisConnectedTools.forEach { tool ->
                val icon = when (tool.action) {
                    AppConnectorAction.EMAIL -> Icons.Outlined.Email
                    AppConnectorAction.CALENDAR -> Icons.Outlined.CalendarMonth
                    AppConnectorAction.WEB_SEARCH -> Icons.Outlined.Language
                    AppConnectorAction.SHARE -> Icons.Outlined.Share
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, OutlineSubtle, RoundedCornerShape(18.dp)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(tool.accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = tool.accent,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tool.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                            )
                            Text(
                                text = tool.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onLaunchTool(tool)
                            },
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.testTag("app_launch_${tool.id}"),
                        ) {
                            Text("Abrir", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                        }
                    }
                }
                Text(
                    text = "Pedir borrador a Viquis →",
                    style = MaterialTheme.typography.labelSmall,
                    color = tool.accent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            onDismiss()
                            onInsertPrompt(tool.helperPrompt)
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViquisBrandGuideSheet(
    autoSpeak: Boolean,
    onToggleAutoSpeak: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center,
                ) {
                    ViquisLogoMark(size = 50.dp)
                }
                Column {
                    Text(
                        text = "Identidad de Viquis",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Logo oficial y guía de voz",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(ViquisRed, ViquisAmber, ViquisYellow, ViquisGreen, ViquisSkyBlue, ViquisDeepBlue).forEach { color ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(color),
                    )
                }
            }

            GuideSectionCard(
                title = "Personalidad",
                body = "Amigable, resolutiva y serena. Habla de \"tú\" con cercanía y respeto, manteniendo siempre un aire profesional.",
            )
            GuideSectionCard(
                title = "Saludos",
                body = "\"Hola, soy Viquis. ¿Qué tienes en mente?\" · Breves, positivos y listos para ayudar desde la primera línea.",
            )
            GuideSectionCard(
                title = "Creador de Viquis",
                body = "Creada por el YouTuber countryballscanadaYT (580 suscriptores) · Usuario de Roblox: viquibamba.",
            )
            GuideSectionCard(
                title = "Estructura de respuestas",
                body = "1) Respuesta central directa en 1–2 frases.\n2) Puntos clave o pasos numerados claros.\n3) Pregunta o siguiente paso útil cuando sume valor.",
            )

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ViquisAmber.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                    .testTag("safety_guidelines_card"),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = ViquisAmber,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Lineamientos de seguridad",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                        )
                    }
                    ViquisSafetyPolicy.guidelinesList.forEach { rule ->
                        Text(
                            text = "• $rule",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, OutlineSubtle, RoundedCornerShape(18.dp)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = ViquisSkyBlue,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Lectura en voz automática",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                        )
                        Text(
                            text = "Viquis lee cada respuesta al terminar",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                    Switch(
                        checked = autoSpeak,
                        onCheckedChange = { onToggleAutoSpeak() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBlack,
                            checkedTrackColor = ViquisSkyBlue,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun GuideSectionCard(title: String, body: String) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceElevated,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, OutlineSubtle, RoundedCornerShape(18.dp)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = body, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViquisNotesSheet(
    onPickTemplate: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceSheet,
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Acciones rápidas de texto",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
            )
            Text(
                text = "Elige una plantilla para pegar tu nota o borrador y pedir ayuda a Viquis.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            Spacer(modifier = Modifier.height(4.dp))

            ViquisNoteTemplates.forEach { template ->
                Surface(
                    onClick = {
                        onDismiss()
                        onPickTemplate(template.promptPrefix)
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, OutlineSubtle, RoundedCornerShape(18.dp)),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = template.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = template.hint,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViquisAttachSheet(
    imagesUsed: Int,
    imagesLimit: Int,
    resetLabel: String,
    onPickImage: () -> Unit,
    onOpenVideoStudio: () -> Unit,
    onPickDocument: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val remaining = (imagesLimit - imagesUsed).coerceAtLeast(0)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceSheet,
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Adjuntar a Viquis",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
            )
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceBubble,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (remaining == 0) ViquisRed.copy(alpha = 0.55f) else OutlineSubtle,
                        RoundedCornerShape(14.dp),
                    )
                    .testTag("attach_image_limit_banner"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (remaining > 0) "Imágenes disponibles: $remaining" else "Límite de imágenes alcanzado",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (remaining > 0) TextSecondary else ViquisRed,
                        )
                        Text(
                            text = "$imagesUsed / $imagesLimit usadas",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (remaining > 0) ViquisSkyBlue else ViquisRed,
                        )
                    }
                    Text(
                        text = resetLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextTertiary,
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))

            Surface(
                onClick = {
                    onDismiss()
                    onPickImage()
                },
                shape = RoundedCornerShape(18.dp),
                color = SurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, OutlineSubtle, RoundedCornerShape(18.dp))
                    .testTag("attach_image_option"),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = null,
                        tint = ViquisSkyBlue,
                        modifier = Modifier.size(24.dp),
                    )
                    Column {
                        Text("Elegir imagen", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text(
                            "Pregunta sobre una foto o captura de pantalla",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
            }

            Surface(
                onClick = {
                    onDismiss()
                    onOpenVideoStudio()
                },
                shape = RoundedCornerShape(18.dp),
                color = SurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, OutlineSubtle, RoundedCornerShape(18.dp))
                    .testTag("attach_video_studio_option"),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MovieCreation,
                        contentDescription = null,
                        tint = ViquisAmber,
                        modifier = Modifier.size(24.dp),
                    )
                    Column {
                        Text("Galería a video", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text(
                            "Convierte varias fotos de tu galería en un MP4",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
            }

            Surface(
                onClick = {
                    onDismiss()
                    onPickDocument()
                },
                shape = RoundedCornerShape(18.dp),
                color = SurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, OutlineSubtle, RoundedCornerShape(18.dp))
                    .testTag("attach_document_option"),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.UploadFile,
                        contentDescription = null,
                        tint = ViquisGreen,
                        modifier = Modifier.size(24.dp),
                    )
                    Column {
                        Text("Importar archivo de texto", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text(
                            "Carga notas .txt o .md para resumirlas",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
            }
        }
    }
}
