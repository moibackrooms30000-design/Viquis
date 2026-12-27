package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MemoryProvider
import com.example.data.MemoryUiState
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
import com.example.ui.theme.ViquisRed
import com.example.ui.theme.ViquisSkyBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViquisMemorySheet(
    memoryState: MemoryUiState,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectProvider: (MemoryProvider) -> Unit,
    onAddEntry: (String, MemoryProvider) -> Unit,
    onImportText: (String, MemoryProvider) -> Int,
    onImportDocument: (Uri, MemoryProvider, (Int) -> Unit, (String) -> Unit) -> Unit,
    onDeleteEntry: (Long) -> Unit,
    onClearAll: () -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedImportSource by remember {
        mutableStateOf(
            when (memoryState.connectedProvider) {
                MemoryProvider.GEMINI -> MemoryProvider.GEMINI
                else -> MemoryProvider.CHATGPT
            }
        )
    }
    var pastedMemoryText by remember { mutableStateOf("") }
    var singleFactText by remember { mutableStateOf("") }

    val memoryFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            onImportDocument(
                uri,
                selectedImportSource,
                { count -> onShowMessage("Se conectaron $count recuerdos desde ${selectedImportSource.label}.") },
                { err -> onShowMessage(err) },
            )
        }
    }

    fun copyToClipboard(label: String, text: String, toast: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        onShowMessage(toast)
    }

    fun openExternalUrl(url: String, providerLabel: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (_: Exception) {
            onShowMessage("No se pudo abrir $providerLabel en el navegador.")
        }
    }

    fun shareExportedMemory() {
        val summary = memoryState.buildExportableSummary()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, summary)
        }
        context.startActivity(Intent.createChooser(intent, "Enviar memoria de Viquis"))
    }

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
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(ViquisSkyBlue.copy(alpha = 0.18f))
                        .border(1.dp, ViquisSkyBlue.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Psychology,
                        contentDescription = null,
                        tint = ViquisSkyBlue,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Memoria conectada",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Trae tus recuerdos de ChatGPT o Gemini a Viquis",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }

            // Status & Enable Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(SurfaceElevated)
                    .border(
                        1.dp,
                        if (memoryState.isConnected && memoryState.enabled) {
                            ViquisGreen.copy(alpha = 0.55f)
                        } else {
                            OutlineSubtle
                        },
                        RoundedCornerShape(20.dp),
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (memoryState.isConnected) {
                                "Conectada con ${memoryState.connectedProvider.label}"
                            } else {
                                "Sin memoria importada aún"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = if (memoryState.isConnected) ViquisGreen else TextPrimary,
                        )
                        Text(
                            text = "${memoryState.entries.size} recuerdos activos · ${memoryState.totalChars} caracteres",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                    Switch(
                        checked = memoryState.enabled,
                        onCheckedChange = onToggleEnabled,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBlack,
                            checkedTrackColor = ViquisGreen,
                        ),
                        modifier = Modifier.testTag("memory_enabled_switch"),
                    )
                }
                Text(
                    text = "Cuando está activa, Viquis incluye estos datos de forma privada en tus conversaciones para recordar tus gustos, nombre, proyectos y estilo.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary,
                )
            }

            // Provider selection: ChatGPT or Gemini
            Text(
                text = "1. Elige de dónde traer tu memoria",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ProviderOptionCard(
                    title = "ChatGPT",
                    subtitle = "OpenAI",
                    accent = ViquisGreen,
                    selected = selectedImportSource == MemoryProvider.CHATGPT,
                    onClick = {
                        selectedImportSource = MemoryProvider.CHATGPT
                        onSelectProvider(MemoryProvider.CHATGPT)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("memory_provider_chatgpt"),
                )
                ProviderOptionCard(
                    title = "Gemini",
                    subtitle = "Google",
                    accent = ViquisSkyBlue,
                    selected = selectedImportSource == MemoryProvider.GEMINI,
                    onClick = {
                        selectedImportSource = MemoryProvider.GEMINI
                        onSelectProvider(MemoryProvider.GEMINI)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("memory_provider_gemini"),
                )
            }

            // Step 2: Copy prompt & open ChatGPT/Gemini
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(SurfaceElevated)
                    .border(1.dp, OutlineSubtle, RoundedCornerShape(20.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "2. Pídele tu resumen a ${selectedImportSource.label}",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                )
                Text(
                    text = "Copia este mensaje, pégalo en ${selectedImportSource.label} y luego trae aquí la respuesta.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceBubble,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = selectedImportSource.exportPrompt,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                        modifier = Modifier.padding(12.dp),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            copyToClipboard(
                                "Prompt de memoria",
                                selectedImportSource.exportPrompt,
                                "Prompt copiado para ${selectedImportSource.label}",
                            )
                        },
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("memory_copy_prompt_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copiar", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = {
                            openExternalUrl(selectedImportSource.url, selectedImportSource.label)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedImportSource == MemoryProvider.CHATGPT) ViquisGreen else ViquisSkyBlue,
                            contentColor = ObsidianBlack,
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("memory_open_provider_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Abrir ${selectedImportSource.label}", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Step 3: Paste or import file
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(SurfaceElevated)
                    .border(1.dp, OutlineSubtle, RoundedCornerShape(20.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "3. Importa tu memoria a Viquis",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                )
                OutlinedTextField(
                    value = pastedMemoryText,
                    onValueChange = { pastedMemoryText = it },
                    placeholder = {
                        Text(
                            text = "Pega aquí las viñetas que te dio ${selectedImportSource.label}…",
                            color = TextTertiary,
                        )
                    },
                    minLines = 3,
                    maxLines = 6,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ViquisSkyBlue,
                        unfocusedBorderColor = OutlineHairline,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = ViquisSkyBlue,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("memory_paste_field"),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = {
                            val added = onImportText(pastedMemoryText, selectedImportSource)
                            if (added > 0) {
                                pastedMemoryText = ""
                                onShowMessage("Se guardaron $added recuerdos desde ${selectedImportSource.label}.")
                            } else {
                                onShowMessage("Escribe o pega al menos un dato para importar.")
                            }
                        },
                        enabled = pastedMemoryText.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TextPrimary,
                            contentColor = ObsidianBlack,
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                            .testTag("memory_import_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Conectar memoria")
                    }
                    OutlinedButton(
                        onClick = {
                            memoryFileLauncher.launch(arrayOf("text/plain", "text/markdown", "application/json", "text/*"))
                        },
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .weight(0.9f)
                            .height(48.dp)
                            .testTag("memory_import_file_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.UploadFile,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Archivo", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Add single quick memory note
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = singleFactText,
                    onValueChange = { if (it.length <= 180) singleFactText = it },
                    placeholder = { Text("Agregar recuerdo rápido…", color = TextTertiary) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ViquisAmber,
                        unfocusedBorderColor = OutlineHairline,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = ViquisAmber,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("memory_single_input"),
                )
                Surface(
                    onClick = {
                        if (singleFactText.isNotBlank()) {
                            onAddEntry(singleFactText, selectedImportSource)
                            singleFactText = ""
                            onShowMessage("Recuerdo agregado a Viquis.")
                        }
                    },
                    shape = CircleShape,
                    color = ViquisAmber,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("memory_single_add_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Agregar recuerdo",
                            tint = ObsidianBlack,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            // Stored memory entries list
            if (memoryState.entries.isNotEmpty()) {
                HorizontalDivider(color = OutlineSubtle)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Recuerdos guardados (${memoryState.entries.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                    )
                    TextButton(
                        onClick = {
                            onClearAll()
                            onShowMessage("Memoria desconectada y limpiada.")
                        },
                        modifier = Modifier.testTag("memory_clear_all_button"),
                    ) {
                        Text("Limpiar todo", color = ViquisRed)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    memoryState.entries.forEach { entry ->
                        val sourceColor = when (entry.source) {
                            MemoryProvider.CHATGPT -> ViquisGreen
                            MemoryProvider.GEMINI -> ViquisSkyBlue
                            else -> ViquisAmber
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(SurfaceElevated)
                                .border(1.dp, OutlineSubtle, RoundedCornerShape(16.dp))
                                .padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(sourceColor.copy(alpha = 0.16f))
                                        .padding(horizontal = 7.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = entry.source.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = sourceColor,
                                    )
                                }
                                Text(
                                    text = entry.text,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary,
                                )
                            }
                            IconButton(onClick = { onDeleteEntry(entry.id) }) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = "Eliminar recuerdo",
                                    tint = TextTertiary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = ::shareExportedMemory,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("memory_export_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Exportar memoria hacia ChatGPT o Gemini", color = TextPrimary)
                }
            }
        }
    }
}

@Composable
private fun ProviderOptionCard(
    title: String,
    subtitle: String,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) accent.copy(alpha = 0.16f) else SurfaceElevated,
        modifier = modifier
            .heightIn(min = 60.dp)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) accent else OutlineHairline,
                shape = RoundedCornerShape(18.dp),
            ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) accent else TextSecondary,
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Seleccionado",
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
