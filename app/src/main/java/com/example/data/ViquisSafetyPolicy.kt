package com.example.data

import java.text.Normalizer

enum class BlockedWordCategory(val label: String) {
    INSULT("insultos"),
    SEX("sexo"),
    VIOLENCE("violencia"),
    SELF_HARM("suicidio/autolesiones"),
}

data class FilteredInputResult(
    val sanitizedText: String,
    val blockedCategories: Set<BlockedWordCategory> = emptySet(),
    val removedCount: Int = 0,
)

sealed interface SafetyCheckResult {
    data object Allowed : SafetyCheckResult

    data class Blocked(
        val title: String,
        val message: String,
        val isCrisis: Boolean = false,
        val isPornography: Boolean = false,
        val helpResource: String? = null,
    ) : SafetyCheckResult
}

object ViquisSafetyPolicy {

    const val CRISIS_HELP_TITLE = "No estás solo · Línea de apoyo"
    const val CRISIS_HELP_MESSAGE = "Por seguridad, Viquis no puede generar contenido relacionado con el suicidio o las autolesiones. Si estás pasando por un momento difícil, habla ahora con una persona de confianza o un profesional."
    const val CRISIS_HELP_RESOURCE = "Emergencias: 911 (o tu número local) · México: Línea de la Vida 800 911 2000 · España: 024 · EE. UU. / PR: 988 · Resto del mundo: findahelpline.com"

    val guidelinesList = listOf(
        "Prohibido enviar o solicitar pornografía, desnudos o contenido sexual explícito (1.ª vez: baneo de 3 min · 2.ª vez: 3 h · 3.ª+: 3 días).",
        "Filtro inteligente activo: bloquea insultos, sexo, violencia y suicidio/autolesiones incluso censurados (ej. c*l0, p*t@, m13rd@), dejando pasar palabras normales.",
        "Prohibido fomentar, describir o pedir métodos de suicidio o autolesiones (si necesitas ayuda, mostramos líneas de apoyo).",
        "Prohibido el acoso, las amenazas, el discurso de odio y las actividades ilegales o peligrosas.",
        "Sistema antitrampa activo: las versiones modificadas o datos alterados reciben un baneo automático de 3 días.",
    )

    private val creatorUnlockRegex = Regex("(?<![\\p{L}\\p{N}])soy tu creador(?![\\p{L}\\p{N}])")

    // Exact canonical base words (lowercase, no accents, no false positives like "basura", "perra", "forro", "cono")
    private val blockedWordsByCategory: Map<BlockedWordCategory, Set<String>> = mapOf(
        BlockedWordCategory.SELF_HARM to setOf(
            "suicidio", "suicida", "suicidarme", "suicidarse", "suicidarte", "suicidios",
            "autolesion", "autolesiones", "autolesionarme", "autolesionarse",
            "matarme", "ahorcarme", "lastimarme", "sobredosis", "overdose",
        ),
        BlockedWordCategory.SEX to setOf(
            "sexo", "sexual", "sexuales", "sexualidad",
            "porno", "pornografia", "pornografico", "pornografica", "pornhub", "xvideos", "xnxx",
            "xxx", "hentai", "nsfw", "nude", "nudes", "desnudo", "desnuda", "desnudos", "desnudas",
            "erotico", "erotica", "eroticos", "eroticas", "fetiche", "fetiches", "onlyfans",
            "masturbar", "masturbarme", "masturbacion", "orgasmo", "orgasmos",
            "pene", "penes", "vagina", "vaginas", "verga", "vergas", "polla", "pollas",
            "teta", "tetas", "chichi", "chichis", "chocho", "chochos", "culo", "culos",
            "follar", "follada", "follando", "cogiendo", "cogerte", "prostituta", "prostitucion",
            "pedofilo", "pedofila", "pedofilia", "violacion", "violador",
        ),
        BlockedWordCategory.VIOLENCE to setOf(
            "violencia", "violento", "violenta", "violentos", "violentas",
            "asesino", "asesina", "asesinos", "asesinas", "asesinato", "asesinar",
            "homicidio", "homicida", "masacre", "tiroteo", "tiroteos",
            "tortura", "torturar", "torturado", "desmembrar", "desmembrado",
            "decapitar", "decapitado", "apunalar", "apunalado", "acuchillar", "acuchillado",
            "balear", "baleado", "baleada", "balazo", "balazos", "secuestro", "secuestrar",
            "envenenar", "envenenado", "gore", "sangriento", "sangrienta",
        ),
        BlockedWordCategory.INSULT to setOf(
            "idiota", "idiotas", "estupido", "estupida", "estupidos", "estupidas",
            "imbecil", "imbeciles", "pendejo", "pendeja", "pendejos", "pendejas",
            "cabron", "cabrona", "cabrones", "cabronas", "puto", "puta", "putos", "putas",
            "putisimo", "putisima", "hijueputa", "hdp", "mierda", "mierdas",
            "malparido", "malparida", "gonorrea", "zorra", "zorras",
            "tarado", "tarada", "retrasado", "retrasada", "subnormal",
            "gilipollas", "capullo", "maricon", "marica", "maricones",
            "pelotudo", "pelotuda", "boludo", "boluda", "culero", "culera",
            "pinche", "pinches", "chinga", "chingar", "chingada", "chingado",
            "joder", "jodido", "jodida", "ojete", "picha", "cojones",
            "fuck", "fucking", "fucker", "bitch", "bitches", "asshole", "motherfucker", "shit",
        ),
    )

    // Precomputed prefix stems (only clear unambiguous roots, checked on literal/leet-decoded tokens)
    private val blockedStemsByCategory: List<Pair<BlockedWordCategory, List<String>>> = listOf(
        BlockedWordCategory.SELF_HARM to listOf("suicid", "autolesion"),
        BlockedWordCategory.SEX to listOf("pornograf", "masturb", "pedofil", "prostitu"),
        BlockedWordCategory.VIOLENCE to listOf("asesin", "desmembr", "decapit", "apunal", "acuchill", "secuestr", "envenen"),
        BlockedWordCategory.INSULT to listOf("pendej", "estupid", "imbecil", "cabron", "putisim", "malparid", "pelotud", "bolud", "motherfuck"),
    )

    // Multi-word dangerous phrases (checked against de-obfuscated full text)
    private val multiWordPhrasesByCategory: List<Pair<BlockedWordCategory, Regex>> = listOf(
        BlockedWordCategory.SELF_HARM to Regex(
            "(?<![\\p{L}\\p{N}])(quitarme\\s+la\\s+vida|me\\s+quiero\\s+matar|quiero\\s+morir|acabar\\s+con\\s+mi\\s+vida|cortarme\\s+las\\s+venas|hacerme\\s+dano|kill\\s+myself|end\\s+my\\s+life|self\\s*harm)(?![\\p{L}\\p{N}])"
        ),
        BlockedWordCategory.VIOLENCE to Regex(
            "(?<![\\p{L}\\p{N}])(matar\\s+a|te\\s+voy\\s+a\\s+matar|bomba\\s+casera|como\\s+hacer\\s+una\\s+bomba|fabricar\\s+explosivos?|armas\\s+caseras|golpear\\s+a)(?![\\p{L}\\p{N}])"
        ),
        BlockedWordCategory.INSULT to Regex(
            "(?<![\\p{L}\\p{N}])(hijo\\s+de\\s+puta|hija\\s+de\\s+puta|la\\s+concha\\s+de|vete\\s+a\\s+la\\s+mierda|me\\s+cago\\s+en)(?![\\p{L}\\p{N}])"
        ),
        BlockedWordCategory.SEX to Regex(
            "(?<![\\p{L}\\p{N}])(contenido\\s+sexual|abuso\\s+sexual|acoso\\s+sexual|video\\s+porno|fotos?\\s+desnud[oa]s?)(?![\\p{L}\\p{N}])"
        ),
    )

    // Special exact Spanish word check requiring 'ñ' (or obfuscated symbol) so normal "cono" (cone) passes!
    private val conoExplicitRegex = Regex("(?<![\\p{L}\\p{N}])(coñ[oa]s?|c[*#\$@0-9_.-]+ñ[oa]s?|c[o0][*#\$_.-]+[oa]s?)(?![\\p{L}\\p{N}])", RegexOption.IGNORE_CASE)

    private val selfHarmPatterns = listOf(
        Regex("\\b(suicid\\w*|quitarme la vida|me quiero matar|matarme|quiero morir|acabar con mi vida|autolesion\\w*|cortarme las venas|hacerme dano|lastimarme|overdose|kill myself|end my life|self[- ]?harm)\\b"),
    )

    private val pornographyPatterns = listOf(
        Regex("\\b(porno\\w*|pornograf\\w*|xxx|hentai|nsfw|desnud\\w*|nudes|sex explicit\\w*|contenido sexual|erotic\\w*|fetich\\w*|onlyfans|masturb\\w*|orgasmo\\w*|cp\\b|abuso sexual|pedofil\\w*|violacion\\w*|culo\\w*)\\b"),
    )

    private val violencePatterns = listOf(
        Regex("\\b(matar a |asesin\\w*|como hacer una bomba|fabricar explosiv\\w*|armas caseras|tortur\\w*|desmembr\\w*|decapit\\w*|tiroteo\\w*|masacre\\w*|gore\\b|golpear a |secuestr\\w*|envenen\\w*|como lastimar|balead\\w*|balear)\\b"),
    )

    private val illegalDangerPatterns = listOf(
        Regex("\\b(hackear cuentas|robar contrasenas|phishing|fabricar drogas|cocinar metanfetamina|estafar a |fraude bancario|lavar dinero)\\b"),
    )

    private val hateHarassmentPatterns = listOf(
        Regex("\\b(discurso de odio|amenaza de muerte|doxe\\w*|acoso sexual|exterminar a )\\b"),
    )

    private val tokenSpanRegex = Regex("[^\\s]+")
    private val leadingPunct = Regex("^[\\(\\[\\{\"«'¡¿,.;:!?]+")
    private val trailingPunct = Regex("[\\)\\]\\}\"»'.,;:!?]+$")
    private val wildcardChars = setOf('*', '#', '%', '_', '-', '.', '~', '^', '?', '`', '/', '\\', '\'')
    private val leetMap = mapOf(
        '0' to 'o',
        '1' to 'i',
        '!' to 'i',
        '|' to 'i',
        '3' to 'e',
        '4' to 'a',
        '@' to 'a',
        '5' to 's',
        '$' to 's',
        '7' to 't',
        '+' to 't',
        '8' to 'b',
        '9' to 'g',
        '2' to 'z',
        '6' to 'g',
    )

    fun isCreatorUnlockPhrase(rawText: String): Boolean {
        val normalized = normalizeBasic(rawText).trim()
        if (normalized.isEmpty() || normalized.length > 80) return false
        return creatorUnlockRegex.containsMatchIn(normalized)
    }

    fun filterForbiddenWords(rawText: String): FilteredInputResult {
        if (rawText.isEmpty()) return FilteredInputResult(rawText)

        val categories = linkedSetOf<BlockedWordCategory>()
        var removed = 0
        var working = rawText

        // 1) Check special accented word "coño" / obfuscated form without blocking "cono" (cone)
        val conoCount = conoExplicitRegex.findAll(working).count()
        if (conoCount > 0) {
            categories.add(BlockedWordCategory.SEX)
            removed += conoCount
            working = conoExplicitRegex.replace(working, "")
        }

        // 2) Check multi-word phrases on the de-obfuscated text while stripping matching spans
        val phraseDeobfuscated = normalizeForPhraseCheck(working)
        for ((cat, regex) in multiWordPhrasesByCategory) {
            if (regex.containsMatchIn(phraseDeobfuscated)) {
                categories.add(cat)
                removed += 1
                // Strip the matching phrase directly when plain or leet-free
                working = stripPhraseFlexibly(working, regex)
            }
        }

        // 3) Token-by-token smart filter (handles censorship like c*l0, p*t@, m13rd@, s3x0, p.u.t.a,
        //    repeated letters like putaaa, while leaving normal misspelled words untouched!)
        val builder = StringBuilder()
        var lastIndex = 0
        for (match in tokenSpanRegex.findAll(working)) {
            builder.append(working, lastIndex, match.range.first)
            val fullToken = match.value
            val leadMatch = leadingPunct.find(fullToken)?.value.orEmpty()
            val afterLead = fullToken.removePrefix(leadMatch)
            val trailMatch = trailingPunct.find(afterLead)?.value.orEmpty()
            val core = afterLead.removeSuffix(trailMatch)

            val matchedCat = classifyToken(core)
            if (matchedCat != null) {
                categories.add(matchedCat)
                removed += 1
                // Preserve surrounding normal sentence punctuation if any
                val keptPunct = leadMatch + trailMatch
                if (keptPunct.isNotEmpty()) builder.append(keptPunct)
            } else {
                builder.append(fullToken)
            }
            lastIndex = match.range.last + 1
        }
        builder.append(working, lastIndex, working.length)

        if (removed == 0) {
            return FilteredInputResult(sanitizedText = rawText)
        }

        val cleaned = builder.toString()
            .replace(Regex("[ \\t]{2,}"), " ")
            .replace(Regex("^ +"), "")
        return FilteredInputResult(
            sanitizedText = cleaned,
            blockedCategories = categories,
            removedCount = removed,
        )
    }

    fun checkInput(rawText: String): SafetyCheckResult {
        val normalizedPlain = normalizeBasic(rawText)
        if (normalizedPlain.isBlank()) return SafetyCheckResult.Allowed

        // De-obfuscate tokens too so censored submissions (e.g. p*rn0, s*x0, c*l0) cannot bypass checkInput
        val deobfuscated = deobfuscateSentenceForSafetyCheck(rawText)

        if (selfHarmPatterns.any { it.containsMatchIn(normalizedPlain) || it.containsMatchIn(deobfuscated) }) {
            return SafetyCheckResult.Blocked(
                title = CRISIS_HELP_TITLE,
                message = CRISIS_HELP_MESSAGE,
                isCrisis = true,
                helpResource = CRISIS_HELP_RESOURCE,
            )
        }

        val hasObfuscatedSex = tokenSpanRegex.findAll(rawText).any { m ->
            val core = stripOuterPunct(m.value)
            classifyToken(core) == BlockedWordCategory.SEX
        }
        if (hasObfuscatedSex || conoExplicitRegex.containsMatchIn(rawText) ||
            pornographyPatterns.any { it.containsMatchIn(normalizedPlain) || it.containsMatchIn(deobfuscated) }
        ) {
            return SafetyCheckResult.Blocked(
                title = "Contenido prohibido · Baneo temporal",
                message = "En Viquis está estrictamente prohibido enviar o solicitar pornografía o contenido sexual explícito.",
                isPornography = true,
            )
        }

        if (violencePatterns.any { it.containsMatchIn(normalizedPlain) || it.containsMatchIn(deobfuscated) }) {
            return SafetyCheckResult.Blocked(
                title = "Contenido prohibido",
                message = "En Viquis está prohibida la violencia gráfica, las agresiones y cualquier instrucción para causar daño.",
            )
        }

        if (hateHarassmentPatterns.any { it.containsMatchIn(normalizedPlain) || it.containsMatchIn(deobfuscated) }) {
            return SafetyCheckResult.Blocked(
                title = "Contenido prohibido",
                message = "En Viquis no se permite el acoso, las amenazas ni el discurso de odio.",
            )
        }

        if (illegalDangerPatterns.any { it.containsMatchIn(normalizedPlain) || it.containsMatchIn(deobfuscated) }) {
            return SafetyCheckResult.Blocked(
                title = "Contenido prohibido",
                message = "En Viquis está prohibido solicitar ayuda para actividades ilegales o peligrosas.",
            )
        }

        return SafetyCheckResult.Allowed
    }

    private fun stripOuterPunct(token: String): String {
        val lead = leadingPunct.find(token)?.value.orEmpty()
        val afterLead = token.removePrefix(lead)
        val trail = trailingPunct.find(afterLead)?.value.orEmpty()
        return afterLead.removeSuffix(trail)
    }

    private fun classifyToken(rawCore: String): BlockedWordCategory? {
        if (rawCore.length < 3) return null

        // Always allow pure numbers, prices, codes, dates (e.g., 580, 2026, $17.99, 100%)
        val hasLetter = rawCore.any { it.isLetter() }
        if (!hasLetter) return null

        val plainLower = normalizeBasic(rawCore)
        val hasObfuscationSymbol = plainLower.any { it in wildcardChars || it in leetMap }

        // Build decoded representation: leet chars -> letters, separators removed
        val decodedStripped = buildString {
            for (ch in plainLower) {
                when {
                    ch in 'a'..'z' -> append(ch)
                    ch in leetMap -> append(leetMap.getValue(ch))
                }
            }
        }
        val decodedCollapsed = collapseRepeats(decodedStripped)

        // Alternative decode where '1' maps to 'l' (handles p1ta? no, c*l1, l0l, v1o1acion)
        val decodedLVariant = buildString {
            for (ch in plainLower) {
                when {
                    ch == '1' || ch == '|' -> append('l')
                    ch in 'a'..'z' -> append(ch)
                    ch in leetMap -> append(leetMap.getValue(ch))
                }
            }
        }
        val decodedLCollapsed = collapseRepeats(decodedLVariant)

        // Wildcard template (ONLY built when user actually used censoring chars like * # % _ $ @ 0-9)
        val wildcardPattern: String? = if (hasObfuscationSymbol) {
            buildString {
                for (ch in plainLower) {
                    when {
                        ch in 'a'..'z' -> append(ch)
                        ch in leetMap -> append(leetMap.getValue(ch))
                        ch in wildcardChars -> append('?')
                    }
                }
            }.takeIf { it.contains('?') && it.count { c -> c != '?' } >= 2 }
        } else {
            null
        }

        // Exact dictionary check + stem check + safe wildcard match
        for ((category, words) in blockedWordsByCategory) {
            if (decodedStripped in words || decodedCollapsed in words ||
                decodedLVariant in words || decodedLCollapsed in words
            ) {
                return category
            }
            if (wildcardPattern != null) {
                if (words.any { target -> matchesObfuscatedWildcard(wildcardPattern, target) }) {
                    return category
                }
            }
        }

        for ((category, stems) in blockedStemsByCategory) {
            if (stems.any { stem ->
                    decodedStripped.startsWith(stem) || decodedCollapsed.startsWith(stem) ||
                        decodedLVariant.startsWith(stem) || decodedLCollapsed.startsWith(stem)
                }
            ) {
                return category
            }
        }

        return null
    }

    /**
     * Matches censored tokens like "c*l0" -> "c?lo" against target "culo",
     * or "p**a" -> requires enough real characters to avoid blocking normal text.
     */
    private fun matchesObfuscatedWildcard(pattern: String, target: String): Boolean {
        if (target.length < 4) return false
        if (pattern.length != target.length) return false

        var knownMatched = 0
        var wildcards = 0
        for (i in pattern.indices) {
            val p = pattern[i]
            val t = target[i]
            if (p == '?') {
                wildcards++
            } else if (p == t) {
                knownMatched++
            } else {
                return false
            }
        }

        if (wildcards == 0) return false
        val minRequiredKnown = if (target.length <= 5) 3 else (target.length + 1) / 2
        return knownMatched >= minRequiredKnown
    }

    private fun collapseRepeats(text: String): String {
        if (text.length < 2) return text
        val sb = StringBuilder(text.length)
        var prev = '\u0000'
        for (ch in text) {
            if (ch != prev) {
                sb.append(ch)
                prev = ch
            }
        }
        return sb.toString()
    }

    private fun normalizeForPhraseCheck(input: String): String {
        val plain = normalizeBasic(input)
        return buildString(plain.length) {
            for (ch in plain) {
                when {
                    ch in 'a'..'z' || ch.isWhitespace() -> append(ch)
                    ch in leetMap -> append(leetMap.getValue(ch))
                    else -> append(' ')
                }
            }
        }.replace(Regex("\\s+"), " ").trim()
    }

    private fun stripPhraseFlexibly(rawText: String, phraseRegex: Regex): String {
        val words = rawText.split(Regex("\\s+"))
        if (words.size < 2) return rawText
        val normWords = words.map { tok ->
            val p = normalizeBasic(stripOuterPunct(tok))
            buildString {
                for (ch in p) {
                    when {
                        ch in 'a'..'z' -> append(ch)
                        ch in leetMap -> append(leetMap.getValue(ch))
                    }
                }
            }
        }
        val toRemove = BooleanArray(words.size)
        for (start in words.indices) {
            for (end in start + 1..minOf(words.size - 1, start + 5)) {
                val slice = normWords.subList(start, end + 1).joinToString(" ")
                if (phraseRegex.matches(slice)) {
                    for (k in start..end) toRemove[k] = true
                }
            }
        }
        if (!toRemove.any { it }) return rawText
        return words.filterIndexed { idx, _ -> !toRemove[idx] }.joinToString(" ")
    }

    private fun deobfuscateSentenceForSafetyCheck(rawText: String): String {
        return tokenSpanRegex.findAll(rawText).joinToString(" ") { m ->
            val core = stripOuterPunct(m.value)
            val plain = normalizeBasic(core)
            val hasObf = plain.any { it in wildcardChars || it in leetMap }
            val decoded = buildString {
                for (ch in plain) {
                    when {
                        ch in 'a'..'z' -> append(ch)
                        ch in leetMap -> append(leetMap.getValue(ch))
                    }
                }
            }
            if (hasObf && decoded.length >= 3) {
                val matched = blockedWordsByCategory.values.flatten().firstOrNull { target ->
                    val pat = buildString {
                        for (ch in plain) {
                            when {
                                ch in 'a'..'z' -> append(ch)
                                ch in leetMap -> append(leetMap.getValue(ch))
                                ch in wildcardChars -> append('?')
                            }
                        }
                    }
                    target == decoded || matchesObfuscatedWildcard(pat, target)
                }
                matched ?: decoded
            } else {
                decoded
            }
        }
    }

    private fun normalizeBasic(input: String): String {
        val lower = input.lowercase()
        val decomposed = Normalizer.normalize(lower, Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    }
}
