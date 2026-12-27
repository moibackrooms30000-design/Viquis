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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FREE_PLAN_IMAGE_LIMIT
import com.example.data.TRIAL_DURATION_DAYS
import com.example.data.TrialStatus
import com.example.data.TrialUiState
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
import com.example.ui.theme.ViquisSlate

private data class ViquisPlan(
    val id: String,
    val name: String,
    val tagline: String,
    val monthlyPrice: String,
    val annualMonthlyPrice: String,
    val annualTotalNote: String,
    val accent: Color,
    val badge: String? = null,
    val features: List<String>,
)

private val ViquisPlans = listOf(
    ViquisPlan(
        id = "free",
        name = "Gratis",
        tagline = "Ideal para conocer a Viquis",
        monthlyPrice = "$0",
        annualMonthlyPrice = "$0",
        annualTotalNote = "Sin costo",
        accent = ViquisSlate,
        features = listOf(
            "60 imágenes cada 24 horas",
            "Chat con personalidad Viquis y modos estándar",
            "Galería a video básico (hasta 4 fotos)",
            "Historial guardado en tu dispositivo",
        ),
    ),
    ViquisPlan(
        id = "lite",
        name = "Viquis Lite",
        tagline = "Gran volumen de imágenes para el día a día",
        monthlyPrice = "$3.99",
        annualMonthlyPrice = "$3.19",
        annualTotalNote = "$38.30 USD/año",
        accent = ViquisGreen,
        features = listOf(
            "100,000 imágenes incluidas",
            "Galería a video en calidad HD",
            "Lectura en voz alta y dictado en español",
            "Acciones rápidas de redacción y resumen",
        ),
    ),
    ViquisPlan(
        id = "plus",
        name = "Viquis Plus",
        tagline = "Equilibrio ideal entre poder y precio",
        monthlyPrice = "$8.99",
        annualMonthlyPrice = "$7.19",
        annualTotalNote = "$86.30 USD/año",
        accent = ViquisSkyBlue,
        badge = "Recomendado",
        features = listOf(
            "5,000 imágenes incluidas",
            "Galería a video con transiciones y formato 9:16 / 16:9",
            "Importación y resumen de documentos largos",
            "Respuestas más rápidas y mayor historial",
        ),
    ),
    ViquisPlan(
        id = "pro",
        name = "Viquis Pro",
        tagline = "Para trabajo profesional y creatividad",
        monthlyPrice = "$17.99",
        annualMonthlyPrice = "$14.39",
        annualTotalNote = "$172.70 USD/año",
        accent = ViquisAmber,
        features = listOf(
            "300 imágenes incluidas",
            "Galería a video con títulos y exportación prioritaria",
            "Redacción profesional y estrategia avanzada",
            "Voz continua y flujos con apps conectadas",
        ),
    ),
    ViquisPlan(
        id = "premium",
        name = "Viquis Premium",
        tagline = "Máxima prioridad para proyectos exigentes",
        monthlyPrice = "$34.99",
        annualMonthlyPrice = "$27.99",
        annualTotalNote = "$335.90 USD/año",
        accent = ViquisRed,
        badge = "Máximo",
        features = listOf(
            "Prioridad máxima en horas de alta demanda",
            "Galería a video extendida (hasta 12 fotos por clip)",
            "Estudio profundo, documentos extensos y proyectos",
            "Acceso anticipado a nuevas funciones de Viquis",
        ),
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViquisProSheet(
    trialState: TrialUiState,
    imagesUsedInWindow: Int,
    resetLabel: String,
    onActivateTrial: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isAnnual by remember { mutableStateOf(true) }
    var selectedPlanId by remember { mutableStateOf("plus") }
    val selectedPlan = ViquisPlans.firstOrNull { it.id == selectedPlanId } ?: ViquisPlans[2]

    val gradient = Brush.linearGradient(
        listOf(ViquisRed, ViquisAmber, ViquisGreen, ViquisSkyBlue)
    )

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
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(gradient)
                    .padding(3.dp)
                    .clip(CircleShape)
                    .background(ObsidianBlack),
                contentAlignment = Alignment.Center,
            ) {
                ViquisLogoMark(size = 42.dp)
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Planes de Viquis",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Elige el nivel que mejor se adapta a tu ritmo.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Always-visible image quota meter showing exact current usage
            val activeLimit = if (trialState.status == TrialStatus.ACTIVE) {
                trialState.imagesLimit
            } else {
                FREE_PLAN_IMAGE_LIMIT
            }
            val currentUsed = if (trialState.status == TrialStatus.ACTIVE) {
                trialState.imagesUsed
            } else {
                imagesUsedInWindow
            }
            val currentRemaining = (activeLimit - currentUsed).coerceAtLeast(0)
            val usageRatio = (currentUsed.toFloat() / activeLimit.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, OutlineSubtle, RoundedCornerShape(18.dp))
                    .testTag("plans_image_usage_card"),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (trialState.status == TrialStatus.ACTIVE) {
                                "Uso en prueba gratis"
                            } else {
                                "Tu uso de imágenes (Gratis)"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                        )
                        Text(
                            text = "$currentUsed / $activeLimit",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (usageRatio > 0.85f) ViquisAmber else ViquisSkyBlue,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { usageRatio },
                        color = if (usageRatio > 0.85f) ViquisAmber else ViquisSkyBlue,
                        trackColor = SurfaceBubble,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape),
                    )
                    Text(
                        text = if (trialState.status == TrialStatus.ACTIVE) {
                            "Te quedan $currentRemaining imágenes · ${trialState.timeRemainingLabel}."
                        } else {
                            "Te quedan $currentRemaining imágenes de $activeLimit · $resetLabel."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3–4 day free trial (100 images) — disappears permanently once expired or depleted
            when (trialState.status) {
                TrialStatus.NOT_STARTED -> {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = SurfaceBubble,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.5.dp,
                                brush = gradient,
                                shape = RoundedCornerShape(22.dp),
                            )
                            .testTag("free_trial_offer_card"),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ViquisGreen.copy(alpha = 0.2f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                                ) {
                                    Text(
                                        text = "OFERTA ÚNICA",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ViquisGreen,
                                    )
                                }
                                Text(
                                    text = "3–4 días gratis",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                )
                            }
                            Text(
                                text = "Prueba Viquis gratis hasta $TRIAL_DURATION_DAYS días con ${trialState.imagesLimit} imágenes incluidas. Al vencer el plazo o agotar las imágenes, esta opción desaparece para siempre.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                            Button(
                                onClick = onActivateTrial,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ViquisGreen,
                                    contentColor = ObsidianBlack,
                                ),
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("activate_trial_button"),
                            ) {
                                Text(
                                    text = "Activar 3–4 días gratis (100 imágenes)",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                TrialStatus.ACTIVE -> {
                    val progress = trialState.imagesRemaining.toFloat() / trialState.imagesLimit.toFloat()
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = SurfaceBubble,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ViquisGreen.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
                            .testTag("free_trial_active_card"),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Prueba gratuita activa",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ViquisGreen,
                                )
                                Text(
                                    text = trialState.timeRemainingLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progress.coerceIn(0f, 1f) },
                                color = ViquisGreen,
                                trackColor = SurfaceElevated,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape),
                            )
                            Text(
                                text = "${trialState.imagesRemaining} de ${trialState.imagesLimit} imágenes restantes",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                TrialStatus.EXPIRED -> Unit // Permanently hidden once expired or depleted
            }

            // Billing period selector (Mensual / Anual -20%)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(SurfaceElevated)
                    .border(1.dp, OutlineHairline, RoundedCornerShape(26.dp))
                    .padding(4.dp),
            ) {
                BillingCycleButton(
                    label = "Mensual",
                    selected = !isAnnual,
                    badge = null,
                    onClick = { isAnnual = false },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("billing_monthly_button"),
                )
                BillingCycleButton(
                    label = "Anual",
                    selected = isAnnual,
                    badge = "-20%",
                    onClick = { isAnnual = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("billing_annual_button"),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ViquisPlans.forEach { plan ->
                    PlanComparisonCard(
                        plan = plan,
                        isAnnual = isAnnual,
                        isSelected = plan.id == selectedPlanId,
                        onClick = { selectedPlanId = plan.id },
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Vista previa de precios en USD. Los cobros de suscripción aún no están habilitados en esta versión.",
                style = MaterialTheme.typography.bodySmall,
                color = TextTertiary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = TextPrimary,
                    contentColor = ObsidianBlack,
                ),
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("plans_continue_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (selectedPlan.id == "free") {
                        "Continuar con Gratis"
                    } else {
                        "Seguir usando ${selectedPlan.name} (vista previa)"
                    },
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun BillingCycleButton(
    label: String,
    selected: Boolean,
    badge: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = if (selected) TextPrimary else Color.Transparent,
        modifier = modifier.heightIn(min = 48.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                ),
                color = if (selected) ObsidianBlack else TextSecondary,
            )
            if (badge != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (selected) ViquisGreen.copy(alpha = 0.2f) else ViquisGreen.copy(alpha = 0.16f)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                        ),
                        color = if (selected) Color(0xFF1F4D00) else ViquisGreen,
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanComparisonCard(
    plan: ViquisPlan,
    isAnnual: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val displayedPrice = if (isAnnual) plan.annualMonthlyPrice else plan.monthlyPrice
    val borderColor = if (isSelected) plan.accent else OutlineSubtle

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) SurfaceBubble else SurfaceElevated)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(20.dp),
            )
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag("plan_card_${plan.id}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(plan.accent),
                    )
                    Text(
                        text = plan.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                    if (plan.badge != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(plan.accent.copy(alpha = 0.18f))
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = plan.badge,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = plan.accent,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = plan.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = displayedPrice,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = TextPrimary,
                    )
                    if (plan.id != "free") {
                        Text(
                            text = "/mes",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(bottom = 3.dp, start = 2.dp),
                        )
                    }
                }
                Text(
                    text = if (isAnnual || plan.id == "free") plan.annualTotalNote else "Facturado al mes",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isAnnual && plan.id != "free") plan.accent else TextTertiary,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            plan.features.forEach { feature ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = plan.accent,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = feature,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        color = if (isSelected) TextPrimary else TextSecondary,
                    )
                }
            }
        }
    }
}
