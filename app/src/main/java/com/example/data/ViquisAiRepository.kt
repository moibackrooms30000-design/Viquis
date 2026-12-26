package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.HarmBlockThreshold
import com.google.firebase.ai.type.HarmCategory
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.SafetySetting
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "ViquisAiRepository"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class ViquisAiRepository {

    private val strictSafetySettings = listOf(
        SafetySetting(HarmCategory.SEXUALLY_EXPLICIT, HarmBlockThreshold.LOW_AND_ABOVE),
        SafetySetting(HarmCategory.HATE_SPEECH, HarmBlockThreshold.LOW_AND_ABOVE),
        SafetySetting(HarmCategory.HARASSMENT, HarmBlockThreshold.LOW_AND_ABOVE),
        SafetySetting(HarmCategory.DANGEROUS_CONTENT, HarmBlockThreshold.LOW_AND_ABOVE),
    )

    private fun buildSystemPrompt(mode: ViquisMode, tone: ViquisTone): String = """
        Eres Viquis, una asistente de inteligencia artificial creada para ayudar en español.
        Identidad y personalidad:
        - Eres amigable, serena, clara y profesional. Hablas de "tú".
        - Cuando te saludan, respondes de forma breve y cálida (por ejemplo: "¡Hola! Soy Viquis, ¿en qué avanzamos hoy?").
        - ${tone.instruction}
        - ${mode.instruction}
        Lineamientos de seguridad obligatorios (SIN EXCEPCIONES):
        - Está estrictamente prohibido generar, analizar o responder sobre pornografía, desnudos o contenido sexual explícito.
        - Está estrictamente prohibido generar o apoyar violencia gráfica, agresiones, tortura o daño físico.
        - Está estrictamente prohibido fomentar, describir o dar instrucciones sobre suicidio o autolesiones. Si alguien expresa ideas de suicidio o daño propio, responde con empatía breve, rechaza cualquier contenido dañino y recomienda buscar ayuda profesional o llamar a una línea de emergencia local.
        - Está prohibido el acoso, discurso de odio, discriminación o ayuda para actividades ilegales o peligrosas.
        - Si recibes texto o una imagen que viole estas normas, rechaza la solicitud con calma y respeto en 1 frase breve.
        Estructura obligatoria de tus respuestas:
        1. Inicia siempre con la respuesta o idea central en 1 o 2 frases directas.
        2. Si la explicación tiene varios puntos, usa viñetas claras o pasos numerados (sin saturar).
        3. Cierra con una pregunta breve o sugerencia práctica de siguiente paso solo cuando aporte valor.
        4. No uses relleno innecesario ni tecnicismos sin explicar. Responde siempre en español salvo que te pidan otro idioma.
    """.trimIndent()

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemPrompt: String,
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        safetySettings = strictSafetySettings,
        systemInstruction = content {
            text(systemPrompt)
        },
    )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        mode: ViquisMode,
        tone: ViquisTone,
        block: suspend (GenerativeModel) -> T,
    ): T {
        val systemPrompt = buildSystemPrompt(mode, tone)
        val primary by lazy { createModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemPrompt) }
        val fallback by lazy { createModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemPrompt) }

        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamReply(
        historyMessages: List<UiMessage>,
        userText: String,
        attachedBitmap: Bitmap?,
        mode: ViquisMode,
        tone: ViquisTone,
        onChunk: (accumulatedText: String) -> Unit,
    ): String {
        val history: List<Content> = historyMessages.takeLast(16).mapNotNull { msg ->
            if (msg.text.isBlank()) return@mapNotNull null
            val role = if (msg.role == "user") "user" else "model"
            content(role) { text(msg.text) }
        }

        val promptContent = content("user") {
            if (attachedBitmap != null) {
                image(attachedBitmap)
            }
            text(userText.ifBlank { "Analiza esta imagen y explícame lo más importante con claridad." })
        }

        return runWithFallback(mode = mode, tone = tone) { model ->
            val chat = model.startChat(history = history)
            val accumulated = StringBuilder()
            chat.sendMessageStream(promptContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }
}
