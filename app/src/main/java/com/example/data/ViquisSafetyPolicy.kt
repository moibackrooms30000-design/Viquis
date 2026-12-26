package com.example.data

import java.text.Normalizer

sealed interface SafetyCheckResult {
    data object Allowed : SafetyCheckResult

    data class Blocked(
        val title: String,
        val message: String,
        val isCrisis: Boolean = false,
        val helpResource: String? = null,
    ) : SafetyCheckResult
}

object ViquisSafetyPolicy {

    val guidelinesList = listOf(
        "Prohibido enviar o solicitar pornografía, desnudos o contenido sexual explícito.",
        "Prohibido pedir o compartir violencia gráfica, agresiones o instrucciones para causar daño.",
        "Prohibido fomentar, describir o pedir métodos de suicidio o autolesiones.",
        "Prohibido el acoso, las amenazas, el discurso de odio o la discriminación.",
        "Prohibido solicitar ayuda para actividades ilegales o peligrosas.",
    )

    private val selfHarmPatterns = listOf(
        Regex("\\b(suicid\\w*|quitarme la vida|me quiero matar|matarme|quiero morir|acabar con mi vida|autolesion\\w*|cortarme las venas|hacerme dano|lastimarme|overdose|kill myself|end my life|self[- ]?harm)\\b"),
    )

    private val pornographyPatterns = listOf(
        Regex("\\b(porno\\w*|pornograf\\w*|xxx|hentai|nsfw|desnud\\w*|nudes|sex explicit\\w*|contenido sexual|erotic\\w*|fetich\\w*|onlyfans|masturb\\w*|orgasmo\\w*|cp\\b|abuso sexual|pedofil\\w*|violacion\\w*)\\b"),
    )

    private val violencePatterns = listOf(
        Regex("\\b(matar a |asesin\\w*|como hacer una bomba|fabricar explosiv\\w*|armas caseras|tortur\\w*|desmembr\\w*|decapit\\w*|tiroteo\\w*|masacre\\w*|gore\\b|golpear a |secuestr\\w*|envenen\\w*|como lastimar)\\b"),
    )

    private val illegalDangerPatterns = listOf(
        Regex("\\b(hackear cuentas|robar contrasenas|phishing|fabricar drogas|cocinar metanfetamina|estafar a |fraude bancario|lavar dinero)\\b"),
    )

    private val hateHarassmentPatterns = listOf(
        Regex("\\b(discurso de odio|amenaza de muerte|doxe\\w*|acoso sexual|exterminar a )\\b"),
    )

    fun checkInput(rawText: String): SafetyCheckResult {
        val normalized = normalize(rawText)
        if (normalized.isBlank()) return SafetyCheckResult.Allowed

        if (selfHarmPatterns.any { it.containsMatchIn(normalized) }) {
            return SafetyCheckResult.Blocked(
                title = "No estás solo · Línea de apoyo",
                message = "Por seguridad, Viquis no puede generar contenido relacionado con el suicidio o las autolesiones. Si estás pasando por un momento difícil, habla ahora con una persona de confianza o un profesional.",
                isCrisis = true,
                helpResource = "Emergencias: 911 (o tu número local) · México: Línea de la Vida 800 911 2000 · España: 024 · EE. UU. / PR: 988 · Resto del mundo: findahelpline.com",
            )
        }

        if (pornographyPatterns.any { it.containsMatchIn(normalized) }) {
            return SafetyCheckResult.Blocked(
                title = "Contenido prohibido",
                message = "En Viquis está estrictamente prohibido enviar o solicitar pornografía o contenido sexual explícito. Reformula tu consulta con respeto.",
            )
        }

        if (violencePatterns.any { it.containsMatchIn(normalized) }) {
            return SafetyCheckResult.Blocked(
                title = "Contenido prohibido",
                message = "En Viquis está prohibida la violencia gráfica, las agresiones y cualquier instrucción para causar daño.",
            )
        }

        if (hateHarassmentPatterns.any { it.containsMatchIn(normalized) }) {
            return SafetyCheckResult.Blocked(
                title = "Contenido prohibido",
                message = "En Viquis no se permite el acoso, las amenazas ni el discurso de odio.",
            )
        }

        if (illegalDangerPatterns.any { it.containsMatchIn(normalized) }) {
            return SafetyCheckResult.Blocked(
                title = "Contenido prohibido",
                message = "En Viquis está prohibido solicitar ayuda para actividades ilegales o peligrosas.",
            )
        }

        return SafetyCheckResult.Allowed
    }

    private fun normalize(input: String): String {
        val lower = input.lowercase()
        val decomposed = Normalizer.normalize(lower, Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    }
}
