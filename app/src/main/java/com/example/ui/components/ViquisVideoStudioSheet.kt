package com.example.ui.components

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ErrorContainerDark
import com.example.ui.theme.ErrorOnContainerDark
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
import com.example.ui.theme.ViquisGreen
import com.example.ui.theme.ViquisRed
import com.example.ui.theme.ViquisSkyBlue
import com.example.video.GalleryToVideoEncoder
import com.example.video.VideoAspect
import com.example.video.VideoExportRequest
import com.example.video.VideoExportResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private val FRUTINOVELA_TITLES = listOf(
    "El Secreto de la Fresa",
    "Traición en el Frutero",
    "La Sandía Millonaria",
    "Drama en la Licuadora",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViquisVideoStudioSheet(
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit,
    onVideoExported: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var aspect by remember { mutableStateOf(VideoAspect.VERTICAL) }
    var secondsPerSlide by remember { mutableIntStateOf(3) }
    var titleOverlay by remember { mutableStateOf("") }
    var preserveOriginal by remember { mutableStateOf(true) }
    var isFrutinovela by remember { mutableStateOf(false) }

    var isExporting by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableStateOf(0f) }
    var exportResult by remember { mutableStateOf<VideoExportResult?>(null) }
    var exportError by remember { mutableStateOf<String?>(null) }
    var exportJob by remember { mutableStateOf<Job?>(null) }

    var previewIndex by remember { mutableIntStateOf(0) }

    // Live animated slideshow preview when photos are selected
    LaunchedEffect(selectedUris, secondsPerSlide, isExporting) {
        if (selectedUris.size > 1 && !isExporting) {
            while (true) {
                delay(secondsPerSlide * 1000L)
                previewIndex = (previewIndex + 1) % selectedUris.size
            }
        } else {
            previewIndex = 0
        }
    }

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(),
    ) { uris ->
        if (uris.isNotEmpty()) {
            selectedUris = (selectedUris + uris).distinct()
            exportResult = null
            exportError = null
        }
    }

    fun startExport() {
        if (selectedUris.isEmpty() || isExporting) return
        exportError = null
        exportResult = null
        exportProgress = 0f
        isExporting = true
        exportJob = scope.launch {
            try {
                val result = GalleryToVideoEncoder.exportVideo(
                    context = context,
                    request = VideoExportRequest(
                        imageUris = selectedUris,
                        aspect = aspect,
                        secondsPerSlide = secondsPerSlide,
                        titleOverlay = titleOverlay,
                        preserveOriginal = preserveOriginal,
                        isFrutinovela = isFrutinovela,
                    ),
                    onProgress = { progress -> exportProgress = progress },
                )
                exportResult = result
                onVideoExported()
                onShowMessage("Video MP4 guardado en Movies/Viquis")
            } catch (e: CancellationException) {
                exportError = "Exportación cancelada."
                throw e
            } catch (e: Exception) {
                exportError = e.localizedMessage ?: "No se pudo generar el video."
            } finally {
                isExporting = false
                exportJob = null
            }
        }
    }

    fun playVideo(uri: Uri) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "video/mp4")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            onShowMessage("No se encontró un reproductor de video instalado.")
        }
    }

    fun shareVideo(uri: Uri) {
        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "video/mp4"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Compartir video"))
        } catch (_: Exception) {
            onShowMessage("No se pudo compartir el video.")
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            exportJob?.cancel()
            onDismiss()
        },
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
                        .background(
                            Brush.linearGradient(listOf(ViquisRed, ViquisAmber, ViquisSkyBlue))
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MovieCreation,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column {
                    Text(
                        text = "Galería a video",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Videos ilimitados · sin cambiar caras ni recortar fotos",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }

            // Preview area
            val previewRatio = when (aspect) {
                VideoAspect.VERTICAL -> 9f / 16f
                VideoAspect.SQUARE -> 1f
                VideoAspect.HORIZONTAL -> 16f / 9f
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(ObsidianBlack)
                    .border(1.dp, OutlineSubtle, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (selectedUris.isEmpty()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddPhotoAlternate,
                            contentDescription = null,
                            tint = ViquisSkyBlue,
                            modifier = Modifier.size(34.dp),
                        )
                        Text(
                            text = "Elige todas las fotos que quieras (videos ilimitados)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    val activeUri = selectedUris[previewIndex.coerceIn(0, selectedUris.lastIndex)]
                    Box(
                        modifier = Modifier
                            .padding(vertical = 8.dp)
                            .aspectRatio(previewRatio)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ObsidianBlack),
                        contentAlignment = Alignment.Center,
                    ) {
                        Crossfade(
                            targetState = activeUri,
                            animationSpec = tween(durationMillis = 450),
                            label = "video_slide",
                        ) { uri ->
                            GalleryThumbImage(
                                uri = uri,
                                sampleSize = 2,
                                contentScale = if (preserveOriginal) ContentScale.Fit else ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        if (isFrutinovela) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SurfaceButton.copy(alpha = 0.88f),
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 8.dp)
                                    .border(1.dp, ViquisRed.copy(alpha = 0.8f), RoundedCornerShape(14.dp)),
                            ) {
                                Text(
                                    text = "FRUTINOVELA · CAP ${previewIndex + 1}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                        if (titleOverlay.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.BottomCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                                        )
                                    )
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = titleOverlay.trim(),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 2,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }

            // Pick / Add Photos button + Thumbnails strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Fotos (${selectedUris.size} · ilimitadas)",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (selectedUris.isNotEmpty() && !isExporting) {
                        OutlinedButton(
                            onClick = {
                                selectedUris = emptyList()
                                exportResult = null
                                exportError = null
                            },
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.testTag("video_clear_photos_button"),
                        ) {
                            Text("Limpiar")
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            multiPhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isExporting,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.testTag("video_pick_photos_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddPhotoAlternate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (selectedUris.isEmpty()) "Elegir fotos" else "Añadir más")
                    }
                }
            }

            if (selectedUris.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    selectedUris.forEachIndexed { idx, uri ->
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    1.dp,
                                    if (idx == previewIndex) ViquisSkyBlue else OutlineSubtle,
                                    RoundedCornerShape(14.dp),
                                ),
                        ) {
                            GalleryThumbImage(
                                uri = uri,
                                sampleSize = 4,
                                modifier = Modifier.fillMaxSize(),
                            )
                            if (!isExporting) {
                                IconButton(
                                    onClick = {
                                        selectedUris = selectedUris.toMutableList().apply { removeAt(idx) }
                                        exportResult = null
                                    },
                                    modifier = Modifier.align(Alignment.TopEnd),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.72f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Quitar foto",
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Aspect ratio selector
            Text(
                text = "Formato",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                VideoAspect.entries.forEach { option ->
                    val active = option == aspect
                    Surface(
                        onClick = {
                            if (!isExporting) {
                                aspect = option
                                exportResult = null
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = if (active) TextPrimary else SurfaceElevated,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .border(
                                1.dp,
                                if (active) TextPrimary else OutlineHairline,
                                RoundedCornerShape(18.dp),
                            ),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                            Text(
                                text = option.label.substringAfter(" "),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                ),
                                color = if (active) ObsidianBlack else TextPrimary,
                            )
                        }
                    }
                }
            }

            // Duration per photo
            Text(
                text = "Duración por foto",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(2, 3, 4).forEach { sec ->
                    val active = sec == secondsPerSlide
                    Surface(
                        onClick = {
                            if (!isExporting) {
                                secondsPerSlide = sec
                                exportResult = null
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = if (active) TextPrimary else SurfaceElevated,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .border(
                                1.dp,
                                if (active) TextPrimary else OutlineHairline,
                                RoundedCornerShape(18.dp),
                            ),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${sec}s",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                ),
                                color = if (active) ObsidianBlack else TextPrimary,
                            )
                        }
                    }
                }
            }

            // Framing mode: preserve full original image (no crop / face changes) vs fill
            Text(
                text = "Encuadre de imagen",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(true to "Original intacto", false to "Llenar pantalla").forEach { (keepOrig, label) ->
                    val active = preserveOriginal == keepOrig
                    Surface(
                        onClick = {
                            if (!isExporting) {
                                preserveOriginal = keepOrig
                                exportResult = null
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = if (active) TextPrimary else SurfaceElevated,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .border(
                                1.dp,
                                if (active) TextPrimary else OutlineHairline,
                                RoundedCornerShape(18.dp),
                            )
                            .testTag(if (keepOrig) "video_frame_original" else "video_frame_fill"),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                ),
                                color = if (active) ObsidianBlack else TextPrimary,
                            )
                        }
                    }
                }
            }

            // Frutinovela mode toggle + quick dramatic titles
            Surface(
                onClick = {
                    if (!isExporting) {
                        isFrutinovela = !isFrutinovela
                        exportResult = null
                    }
                },
                shape = RoundedCornerShape(18.dp),
                color = if (isFrutinovela) SurfaceBubble else SurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .border(
                        1.dp,
                        if (isFrutinovela) ViquisRed.copy(alpha = 0.75f) else OutlineHairline,
                        RoundedCornerShape(18.dp),
                    )
                    .testTag("video_frutinovela_toggle"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Modo Frutinovela",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                        )
                        Text(
                            text = "Agrega insignia de capítulo sobre cada escena sin tocar tus fotos",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                    Text(
                        text = if (isFrutinovela) "Activo" else "Activar",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isFrutinovela) ViquisRed else ViquisSkyBlue,
                    )
                }
            }

            if (isFrutinovela && !isExporting) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FRUTINOVELA_TITLES.forEach { preset ->
                        Surface(
                            onClick = {
                                titleOverlay = preset
                                exportResult = null
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceElevated,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .border(1.dp, ViquisAmber.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                Text(
                                    text = preset,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary,
                                )
                            }
                        }
                    }
                }
            }

            // Optional title overlay
            OutlinedTextField(
                value = titleOverlay,
                onValueChange = { if (it.length <= 48) titleOverlay = it },
                enabled = !isExporting,
                label = { Text("Título opcional sobre el video") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ViquisSkyBlue,
                    unfocusedBorderColor = OutlineHairline,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedLabelColor = ViquisSkyBlue,
                    unfocusedLabelColor = TextSecondary,
                    cursorColor = ViquisSkyBlue,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("video_title_input"),
            )

            // Progress bar during real MediaCodec encoding
            AnimatedVisibility(visible = isExporting) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceElevated)
                        .border(1.dp, OutlineSubtle, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val pct = (exportProgress * 100).toInt()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Codificando video MP4…",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                        )
                        Text(
                            text = "$pct%",
                            style = MaterialTheme.typography.labelLarge,
                            color = ViquisSkyBlue,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { exportProgress },
                        color = ViquisSkyBlue,
                        trackColor = SurfaceBubble,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                    )
                }
            }

            // Error display
            exportError?.let { msg ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ErrorContainerDark,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = ErrorOnContainerDark,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }

            // Exported video success card
            exportResult?.let { result ->
                val sizeMb = String.format(Locale.US, "%.1f MB", result.sizeBytes / (1024f * 1024f))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(SurfaceBubble)
                        .border(1.dp, ViquisGreen.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = ViquisGreen,
                            modifier = Modifier.size(22.dp),
                        )
                        Column {
                            Text(
                                text = "Video listo en tu galería",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                            )
                            Text(
                                text = "${result.durationSeconds}s · ${result.width}x${result.height} · $sizeMb",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = { playVideo(result.uri) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ViquisGreen,
                                contentColor = ObsidianBlack,
                            ),
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("video_play_button"),
                        ) {
                            Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(19.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reproducir")
                        }
                        OutlinedButton(
                            onClick = { shareVideo(result.uri) },
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("video_share_button"),
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Compartir")
                        }
                    }
                }
            }

            // Primary Export / Cancel button
            Button(
                onClick = {
                    if (isExporting) {
                        exportJob?.cancel()
                    } else {
                        startExport()
                    }
                },
                enabled = isExporting || selectedUris.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isExporting) SurfaceBubble else TextPrimary,
                    contentColor = if (isExporting) TextPrimary else ObsidianBlack,
                ),
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("video_export_button"),
            ) {
                Text(
                    text = when {
                        isExporting -> "Cancelar exportación"
                        selectedUris.isEmpty() -> "Selecciona fotos para crear tu video"
                        else -> "Generar video MP4 (${selectedUris.size * secondsPerSlide}s)"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                )
            }
        }
    }
}

@Composable
private fun GalleryThumbImage(
    uri: Uri,
    sampleSize: Int,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(initialValue = null, uri, sampleSize) {
        value = withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                    BitmapFactory.decodeStream(stream, null, opts)
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap!!.asImageBitmap(),
            contentDescription = "Foto seleccionada",
            contentScale = contentScale,
            modifier = modifier,
        )
    } else {
        Box(modifier = modifier.background(SurfaceElevated))
    }
}
