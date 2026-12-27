package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ViquisAmber
import com.example.ui.theme.ViquisDeepBlue
import com.example.ui.theme.ViquisGreen
import com.example.ui.theme.ViquisRed
import com.example.ui.theme.ViquisSkyBlue

enum class ViquisMode(
    val id: String,
    val title: String,
    val subtitle: String,
    val accent: Color,
    val instruction: String,
) {
    GENERAL(
        id = "general",
        title = "Asistente General",
        subtitle = "Equilibrado, amigable y resolutivo",
        accent = ViquisSkyBlue,
        instruction = "Actúa como asistente integral para resolver dudas cotidianas, organización, escritura y aprendizaje.",
    ),
    WRITER(
        id = "writer",
        title = "Redactor Profesional",
        subtitle = "Correos, mensajes claros y guiones",
        accent = ViquisAmber,
        instruction = "Especialízate en redacción clara, natural y persuasiva. Entrega borradores listos para enviar y ofrece 1 ajuste opcional.",
    ),
    TUTOR(
        id = "tutor",
        title = "Tutor Paso a Paso",
        subtitle = "Explica temas complejos de forma simple",
        accent = ViquisGreen,
        instruction = "Explica cualquier concepto usando analogías sencillas, pasos ordenados y un ejemplo práctico breve.",
    ),
    PRODUCTIVITY(
        id = "productivity",
        title = "Productividad",
        subtitle = "Planes de acción, metas y resúmenes",
        accent = ViquisDeepBlue,
        instruction = "Convierte ideas desordenadas en planes concretos con prioridades, tiempos estimados y pasos accionables.",
    ),
    CREATIVE(
        id = "creative",
        title = "Ideas y Estrategia",
        subtitle = "Lluvia de ideas y enfoques frescos",
        accent = ViquisRed,
        instruction = "Propón ideas originales, viables y bien categorizadas. Añade pros rápidos para ayudar a decidir.",
    ),
    FRUTINOVELA(
        id = "frutinovela",
        title = "Frutinovelas",
        subtitle = "Guiones, escenas y drama con frutas",
        accent = ViquisAmber,
        instruction = "Eres guionista de Frutinovelas virales en español: historias dramáticas, divertidas y aptas para todo público protagonizadas por frutas (como Fresa Valentina, Plátano Ricardo, Sandía Doña Carmen, Limón Ácido o Uva Celosa). Entrega título llamativo, elenco corto y escenas con diálogos dramáticos, narrador y reacciones listas para convertir en video en Galería a video.",
    ),
    ;

    companion object {
        fun fromId(id: String): ViquisMode = entries.firstOrNull { it.id == id } ?: GENERAL
    }
}

enum class ViquisTone(
    val id: String,
    val label: String,
    val description: String,
    val instruction: String,
) {
    WARM(
        id = "warm",
        label = "Cercano",
        description = "Cálido, motivador y muy natural",
        instruction = "Usa un trato cálido, cercano y optimista, tuteando con respeto y energía serena.",
    ),
    BALANCED(
        id = "balanced",
        label = "Equilibrado",
        description = "Amigable y profesional al mismo tiempo",
        instruction = "Equilibra cercanía y profesionalismo: tono amable, claro, sereno y directo.",
    ),
    EXECUTIVE(
        id = "executive",
        label = "Ejecutivo",
        description = "Ultra conciso, formal y orientado a acción",
        instruction = "Sé muy breve, preciso y estructurado. Prioriza datos clave y próximos pasos sin adornos.",
    ),
    ;

    companion object {
        fun fromId(id: String): ViquisTone = entries.firstOrNull { it.id == id } ?: BALANCED
    }
}

data class PromptStarter(
    val title: String,
    val prompt: String,
    val mode: ViquisMode,
)

val ViquisStarters = listOf(
    PromptStarter(
        title = "Organiza mi día",
        prompt = "Ayúdame a organizar mi día en bloques claros con prioridades para avanzar sin estrés.",
        mode = ViquisMode.PRODUCTIVITY,
    ),
    PromptStarter(
        title = "Redacta un correo",
        prompt = "Redacta un correo profesional y amable para dar seguimiento a una propuesta pendiente.",
        mode = ViquisMode.WRITER,
    ),
    PromptStarter(
        title = "Explícame un tema",
        prompt = "Explícame cómo funciona la inteligencia artificial en pasos sencillos y con un ejemplo diario.",
        mode = ViquisMode.TUTOR,
    ),
    PromptStarter(
        title = "Ideas para un proyecto",
        prompt = "Dame 5 ideas prácticas y creativas para lanzar una marca personal o proyecto digital.",
        mode = ViquisMode.CREATIVE,
    ),
    PromptStarter(
        title = "Crear frutinovela",
        prompt = "Crea un capítulo corto y dramático de Frutinovela con frutas (título, personajes, 3 escenas y final con suspenso listo para video).",
        mode = ViquisMode.FRUTINOVELA,
    ),
)

data class NoteTemplate(
    val title: String,
    val hint: String,
    val promptPrefix: String,
)

val ViquisNoteTemplates = listOf(
    NoteTemplate(
        title = "Resumir texto",
        hint = "Convierte un texto largo en puntos clave",
        promptPrefix = "Resume el siguiente texto en 1 idea central y viñetas breves:\n\n",
    ),
    NoteTemplate(
        title = "Mejorar redacción",
        hint = "Hazlo más claro, amable y profesional",
        promptPrefix = "Mejora la redacción del siguiente mensaje para que suene amigable y profesional:\n\n",
    ),
    NoteTemplate(
        title = "Convertir en tareas",
        hint = "Extrae pasos concretos y prioridades",
        promptPrefix = "Extrae una lista ordenada de tareas accionables con prioridad a partir de estas notas:\n\n",
    ),
    NoteTemplate(
        title = "Traducir al inglés",
        hint = "Traducción natural manteniendo el tono",
        promptPrefix = "Traduce al inglés de forma natural manteniendo un tono profesional y cercano:\n\n",
    ),
    NoteTemplate(
        title = "Guion de frutinovela",
        hint = "Capítulo corto con frutas listo para video",
        promptPrefix = "Escribe un capítulo divertido y dramático de Frutinovela de 4 escenas listo para poner en Galería a video sobre:\n\n",
    ),
)

enum class AppConnectorAction {
    EMAIL,
    CALENDAR,
    WEB_SEARCH,
    SHARE,
}

data class ConnectedAppTool(
    val id: String,
    val title: String,
    val subtitle: String,
    val accent: Color,
    val action: AppConnectorAction,
    val helperPrompt: String,
)

val ViquisConnectedTools = listOf(
    ConnectedAppTool(
        id = "email",
        title = "Correo electrónico",
        subtitle = "Abre tu app de correo con un borrador",
        accent = ViquisRed,
        action = AppConnectorAction.EMAIL,
        helperPrompt = "Redacta un correo breve, amable y profesional para enviar hoy.",
    ),
    ConnectedAppTool(
        id = "calendar",
        title = "Calendario",
        subtitle = "Crea un evento o recordatorio en tu agenda",
        accent = ViquisSkyBlue,
        action = AppConnectorAction.CALENDAR,
        helperPrompt = "Ayúdame a estructurar la agenda de una reunión de 30 minutos con objetivos claros.",
    ),
    ConnectedAppTool(
        id = "search",
        title = "Búsqueda web",
        subtitle = "Explora temas actuales en tu navegador",
        accent = ViquisGreen,
        action = AppConnectorAction.WEB_SEARCH,
        helperPrompt = "Dame 3 términos precisos para investigar un tema nuevo de forma rápida.",
    ),
    ConnectedAppTool(
        id = "share",
        title = "Compartir resultado",
        subtitle = "Envía tu última respuesta a otra app",
        accent = ViquisAmber,
        action = AppConnectorAction.SHARE,
        helperPrompt = "Prepara un mensaje listo para compartir por WhatsApp sobre un avance importante.",
    ),
)

data class ChatAttachment(
    val uriString: String,
    val displayName: String,
    val isImage: Boolean,
)

data class UiMessage(
    val id: Long,
    val role: String,
    val text: String,
    val imageUri: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

sealed interface GenerationState {
    data object Idle : GenerationState
    data object Thinking : GenerationState
    data class Streaming(val partialText: String) : GenerationState
    data class SafetyBlocked(
        val title: String,
        val message: String,
        val isCrisis: Boolean = false,
        val helpResource: String? = null,
    ) : GenerationState
    data class Error(val message: String, val failedPrompt: String) : GenerationState
}
