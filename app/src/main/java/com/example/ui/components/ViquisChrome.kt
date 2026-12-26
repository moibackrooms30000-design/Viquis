package com.example.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ChatAttachment
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OutlineHairline
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceButton
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.ViquisAmber
import com.example.ui.theme.ViquisDeepBlue
import com.example.ui.theme.ViquisGreen
import com.example.ui.theme.ViquisRed
import com.example.ui.theme.ViquisSkyBlue
import com.example.ui.theme.ViquisYellow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ViquisLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 26.dp,
    monochromeWhite: Boolean = false,
) {
    Image(
        painter = painterResource(id = R.drawable.viquis_logo_mark),
        contentDescription = stringResource(R.string.cd_viquis_logo),
        modifier = modifier.size(size),
        contentScale = ContentScale.Fit,
        colorFilter = if (monochromeWhite) ColorFilter.tint(TextPrimary) else null,
    )
}

@Composable
fun ViquisTopBar(
    hasActiveConversation: Boolean,
    onMenuClick: () -> Unit,
    onModesClick: () -> Unit,
    onAppsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onBrandClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircularActionButton(
                onClick = onMenuClick,
                contentDescription = stringResource(R.string.cd_menu),
                testTag = "top_menu_button",
            ) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
            CircularActionButton(
                onClick = onModesClick,
                contentDescription = stringResource(R.string.cd_modes),
                testTag = "top_modes_button",
            ) {
                Icon(
                    imageVector = Icons.Rounded.SmartToy,
                    contentDescription = null,
                    tint = if (hasActiveConversation) ViquisSkyBlue else TextPrimary,
                    modifier = Modifier.size(21.dp),
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircularActionButton(
                onClick = onAppsClick,
                contentDescription = stringResource(R.string.cd_apps),
                testTag = "top_apps_button",
            ) {
                Icon(
                    imageVector = Icons.Rounded.GridView,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
            CircularActionButton(
                onClick = onSettingsClick,
                contentDescription = stringResource(R.string.cd_settings),
                testTag = "top_settings_button",
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(21.dp),
                )
            }
            CircularActionButton(
                onClick = onBrandClick,
                contentDescription = stringResource(R.string.cd_brand),
                testTag = "top_brand_button",
            ) {
                ViquisLogoMark(size = 24.dp, monochromeWhite = true)
            }
        }
    }
}

@Composable
private fun CircularActionButton(
    onClick: () -> Unit,
    contentDescription: String,
    testTag: String,
    borderColor: Color = OutlineSubtle,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = SurfaceButton,
        modifier = Modifier
            .size(48.dp)
            .border(1.dp, borderColor, CircleShape)
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
fun ViquisThinkingRow(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "viquis_spin")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "logo_rotation",
    )

    Row(
        modifier = modifier.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ViquisLogoMark(
            size = 24.dp,
            modifier = Modifier.rotate(rotation),
        )
        Text(
            text = stringResource(R.string.msg_thinking),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
        )
    }
}

@Composable
fun ViquisComposerBar(
    inputText: String,
    attachment: ChatAttachment?,
    isBusy: Boolean,
    isListening: Boolean,
    onInputChanged: (String) -> Unit,
    onAttachClick: () -> Unit,
    onNotesClick: () -> Unit,
    onVoiceClick: () -> Unit,
    onSendClick: () -> Unit,
    onStopClick: () -> Unit,
    onRemoveAttachment: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val canSend = inputText.isNotBlank() || attachment != null

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(SurfaceElevated)
            .border(
                width = 1.dp,
                color = if (isListening) ViquisSkyBlue.copy(alpha = 0.7f) else OutlineHairline,
                shape = RoundedCornerShape(28.dp),
            )
            .padding(horizontal = 6.dp, vertical = 6.dp),
    ) {
        AnimatedVisibility(
            visible = attachment != null,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            attachment?.let { att ->
                AttachmentPreviewChip(
                    attachment = att,
                    onRemove = onRemoveAttachment,
                    modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 6.dp),
                )
            }
        }

        AnimatedVisibility(
            visible = isListening,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            ListeningIndicatorStrip(
                modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 4.dp),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onAttachClick,
                modifier = Modifier.testTag("composer_attach_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.cd_attach),
                    tint = TextPrimary,
                    modifier = Modifier.size(24.dp),
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp, max = 140.dp)
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (inputText.isEmpty()) {
                    Text(
                        text = stringResource(R.string.input_placeholder),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = inputText,
                    onValueChange = onInputChanged,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary),
                    cursorBrush = SolidColor(ViquisSkyBlue),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Send,
                    ),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (canSend && !isBusy) onSendClick()
                        }
                    ),
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("composer_input_field"),
                )
            }

            IconButton(
                onClick = onNotesClick,
                modifier = Modifier.testTag("composer_notes_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Description,
                    contentDescription = stringResource(R.string.cd_notes),
                    tint = TextPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }

            when {
                isBusy -> {
                    IconButton(
                        onClick = onStopClick,
                        modifier = Modifier.testTag("composer_stop_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(TextPrimary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = stringResource(R.string.cd_stop),
                                tint = ObsidianBlack,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                canSend -> {
                    IconButton(
                        onClick = onSendClick,
                        modifier = Modifier.testTag("composer_send_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(TextPrimary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = stringResource(R.string.cd_send),
                                tint = ObsidianBlack,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }

                else -> {
                    IconButton(
                        onClick = onVoiceClick,
                        modifier = Modifier.testTag("composer_voice_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = if (isListening) {
                                stringResource(R.string.cd_listening_stop)
                            } else {
                                stringResource(R.string.cd_voice)
                            },
                            tint = if (isListening) ViquisSkyBlue else TextPrimary,
                            modifier = Modifier.size(23.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ListeningIndicatorStrip(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "wave")
    val pulse by infinite.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(ViquisRed, ViquisAmber, ViquisGreen, ViquisSkyBlue).forEachIndexed { idx, color ->
                val height = (8 + (idx % 2) * 4 + (pulse * 6)).dp
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(height)
                        .clip(CircleShape)
                        .background(color),
                )
            }
        }
        Text(
            text = stringResource(R.string.msg_listening),
            style = MaterialTheme.typography.labelMedium,
            color = ViquisSkyBlue,
        )
    }
}

@Composable
fun ViquisBottomActionRow(
    onVoiceOrbClick: () -> Unit,
    onConnectAppsClick: () -> Unit,
    onProClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val chromaticRingBrush = Brush.sweepGradient(
        colors = listOf(ViquisRed, ViquisAmber, ViquisYellow, ViquisGreen, ViquisSkyBlue, ViquisDeepBlue, ViquisRed)
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularActionButton(
            onClick = onVoiceOrbClick,
            contentDescription = stringResource(R.string.cd_voice),
            testTag = "bottom_voice_orb_button",
        ) {
            ViquisLogoMark(size = 24.dp, monochromeWhite = true)
        }

        Surface(
            onClick = onConnectAppsClick,
            shape = RoundedCornerShape(26.dp),
            color = SurfaceButton,
            modifier = Modifier
                .weight(1.18f)
                .heightIn(min = 50.dp)
                .border(1.dp, OutlineSubtle, RoundedCornerShape(26.dp))
                .testTag("bottom_connect_apps_button"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.GridView,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(R.string.action_connect_apps),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Medium,
                        lineHeight = 14.sp,
                    ),
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Surface(
            onClick = onProClick,
            shape = RoundedCornerShape(26.dp),
            color = SurfaceButton,
            modifier = Modifier
                .weight(0.95f)
                .heightIn(min = 50.dp)
                .border(1.dp, OutlineSubtle, RoundedCornerShape(26.dp))
                .testTag("bottom_pro_button"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(chromaticRingBrush)
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(ObsidianBlack),
                    contentAlignment = Alignment.Center,
                ) {
                    ViquisLogoMark(size = 20.dp)
                }
                Text(
                    text = stringResource(R.string.action_pro),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Medium,
                        lineHeight = 14.sp,
                    ),
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun AttachmentPreviewChip(
    attachment: ChatAttachment,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val thumbnail by produceState<android.graphics.Bitmap?>(initialValue = null, attachment.uriString) {
        value = withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openInputStream(Uri.parse(attachment.uriString))?.use { stream ->
                    val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                    BitmapFactory.decodeStream(stream, null, opts)
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceButton)
            .border(1.dp, OutlineSubtle, RoundedCornerShape(14.dp))
            .padding(start = 6.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (thumbnail != null) {
            Image(
                bitmap = thumbnail!!.asImageBitmap(),
                contentDescription = attachment.displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp)),
            )
        }
        Text(
            text = attachment.displayName,
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        IconButton(
            onClick = onRemove,
            modifier = Modifier.testTag("remove_attachment_button"),
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(SurfaceElevated),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_remove_image),
                    tint = TextTertiary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
