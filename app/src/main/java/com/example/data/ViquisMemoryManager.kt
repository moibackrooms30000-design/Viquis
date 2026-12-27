package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

private const val MEMORY_PREFS = "viquis_memory_prefs"
private const val KEY_MEMORY_ENABLED = "memory_enabled"
private const val KEY_CONNECTED_PROVIDER = "connected_provider"
private const val KEY_MEMORY_NOTES = "memory_notes_json"
private const val KEY_LAST_SYNC_MS = "memory_last_sync_ms"

private const val MAX_MEMORY_ITEMS = 60
private const val MAX_MEMORY_ITEM_CHARS = 280
private const val MAX_INJECTED_CHARS = 3_500

enum class MemoryProvider(
    val id: String,
    val label: String,
    val url: String,
    val exportPrompt: String,
) {
    NONE(
        id = "none",
        label = "Sin conectar",
        url = "",
        exportPrompt = "",
    ),
    CHATGPT(
        id = "chatgpt",
        label = "ChatGPT",
        url = "https://chatgpt.com",
        exportPrompt = "Resume en viñetas claras todo lo que sabes de mí en tu memoria: mi nombre o apodo, gustos, intereses, proyectos, idioma, estilo preferido de respuesta y metas actuales. No inventes nada, solo lista datos reales que recuerdes.",
    ),
    GEMINI(
        id = "gemini",
        label = "Gemini",
        url = "https://gemini.google.com",
        exportPrompt = "Resume en viñetas claras todo lo que sabes sobre mí y mis preferencias: mi nombre o apodo, intereses, proyectos, estilo de respuesta que prefiero y metas. Solo incluye datos reales de nuestras conversaciones.",
    ),
    BOTH(
        id = "both",
        label = "ChatGPT + Gemini",
        url = "https://chatgpt.com",
        exportPrompt = "Resume en viñetas claras todo lo que recuerdas sobre mí: mi nombre o apodo, gustos, proyectos, estilo preferido y metas actuales, listo para importarlo a la memoria de Viquis.",
    ),
    ;

    companion object {
        fun fromId(id: String): MemoryProvider = entries.firstOrNull { it.id == id } ?: NONE
    }
}

data class MemoryEntry(
    val id: Long,
    val text: String,
    val source: MemoryProvider,
    val createdAt: Long = System.currentTimeMillis(),
)

data class MemoryUiState(
    val enabled: Boolean = true,
    val connectedProvider: MemoryProvider = MemoryProvider.NONE,
    val entries: List<MemoryEntry> = emptyList(),
    val lastSyncMs: Long = 0L,
) {
    val isConnected: Boolean
        get() = connectedProvider != MemoryProvider.NONE && entries.isNotEmpty()

    val totalChars: Int
        get() = entries.sumOf { it.text.length }

    fun buildSystemMemoryBlock(): String {
        if (!enabled || entries.isEmpty()) return ""
        val builder = StringBuilder()
        var usedChars = 0
        for (entry in entries) {
            val line = "- (${entry.source.label}) ${entry.text}\n"
            if (usedChars + line.length > MAX_INJECTED_CHARS) break
            builder.append(line)
            usedChars += line.length
        }
        return builder.toString().trim()
    }

    fun buildExportableSummary(): String {
        if (entries.isEmpty()) {
            return "Memoria de Viquis vacía. Agrega o importa recuerdos desde ChatGPT o Gemini."
        }
        return buildString {
            appendLine("Memoria compartida de Viquis (${connectedProvider.label}):")
            entries.forEach { entry ->
                appendLine("- ${entry.text}")
            }
        }.trim()
    }
}

class ViquisMemoryManager(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(MEMORY_PREFS, Context.MODE_PRIVATE)

    fun getState(): MemoryUiState {
        val enabled = prefs.getBoolean(KEY_MEMORY_ENABLED, true)
        val provider = MemoryProvider.fromId(prefs.getString(KEY_CONNECTED_PROVIDER, MemoryProvider.NONE.id).orEmpty())
        val lastSyncMs = prefs.getLong(KEY_LAST_SYNC_MS, 0L)
        val entries = readEntries()
        return MemoryUiState(
            enabled = enabled,
            connectedProvider = provider,
            entries = entries,
            lastSyncMs = lastSyncMs,
        )
    }

    fun setEnabled(enabled: Boolean): MemoryUiState {
        prefs.edit().putBoolean(KEY_MEMORY_ENABLED, enabled).apply()
        return getState()
    }

    fun setProvider(provider: MemoryProvider): MemoryUiState {
        prefs.edit().putString(KEY_CONNECTED_PROVIDER, provider.id).apply()
        return getState()
    }

    fun addSingleEntry(rawText: String, source: MemoryProvider): MemoryUiState {
        val clean = sanitizeLine(rawText)
        if (clean.isBlank()) return getState()
        val effectiveSource = if (source == MemoryProvider.NONE) MemoryProvider.CHATGPT else source
        val current = readEntries().toMutableList()
        if (current.none { it.text.equals(clean, ignoreCase = true) }) {
            current.add(
                0,
                MemoryEntry(
                    id = System.currentTimeMillis() + current.size,
                    text = clean,
                    source = effectiveSource,
                )
            )
        }
        val trimmed = current.take(MAX_MEMORY_ITEMS)
        saveEntries(trimmed, effectiveSource)
        return getState()
    }

    fun importBulkMemory(rawContent: String, source: MemoryProvider): Pair<MemoryUiState, Int> {
        val effectiveSource = if (source == MemoryProvider.NONE) MemoryProvider.CHATGPT else source
        val parsedLines = parseImportedContent(rawContent)
        if (parsedLines.isEmpty()) {
            return getState() to 0
        }
        val current = readEntries().toMutableList()
        var addedCount = 0
        val now = System.currentTimeMillis()
        parsedLines.forEachIndexed { idx, line ->
            if (current.size < MAX_MEMORY_ITEMS &&
                current.none { it.text.equals(line, ignoreCase = true) }
            ) {
                current.add(
                    0,
                    MemoryEntry(
                        id = now + idx,
                        text = line,
                        source = effectiveSource,
                        createdAt = now,
                    )
                )
                addedCount++
            }
        }
        if (addedCount > 0) {
            val currentProvider = MemoryProvider.fromId(
                prefs.getString(KEY_CONNECTED_PROVIDER, MemoryProvider.NONE.id).orEmpty()
            )
            val nextProvider = when {
                currentProvider == MemoryProvider.NONE -> effectiveSource
                currentProvider == effectiveSource -> effectiveSource
                else -> MemoryProvider.BOTH
            }
            saveEntries(current.take(MAX_MEMORY_ITEMS), nextProvider)
        }
        return getState() to addedCount
    }

    fun deleteEntry(id: Long): MemoryUiState {
        val updated = readEntries().filterNot { it.id == id }
        val json = encodeEntries(updated)
        prefs.edit().putString(KEY_MEMORY_NOTES, json).apply()
        return getState()
    }

    fun clearAll(): MemoryUiState {
        prefs.edit()
            .putString(KEY_MEMORY_NOTES, "[]")
            .putString(KEY_CONNECTED_PROVIDER, MemoryProvider.NONE.id)
            .putLong(KEY_LAST_SYNC_MS, 0L)
            .apply()
        return getState()
    }

    private fun readEntries(): List<MemoryEntry> {
        val raw = prefs.getString(KEY_MEMORY_NOTES, "[]").orEmpty()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val text = obj.optString("text").trim()
                    if (text.isBlank()) continue
                    add(
                        MemoryEntry(
                            id = obj.optLong("id", i.toLong()),
                            text = text,
                            source = MemoryProvider.fromId(obj.optString("source", MemoryProvider.CHATGPT.id)),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveEntries(entries: List<MemoryEntry>, provider: MemoryProvider) {
        prefs.edit()
            .putString(KEY_MEMORY_NOTES, encodeEntries(entries))
            .putString(KEY_CONNECTED_PROVIDER, provider.id)
            .putLong(KEY_LAST_SYNC_MS, System.currentTimeMillis())
            .apply()
    }

    private fun encodeEntries(entries: List<MemoryEntry>): String {
        val arr = JSONArray()
        entries.forEach { entry ->
            arr.put(
                JSONObject().apply {
                    put("id", entry.id)
                    put("text", entry.text)
                    put("source", entry.source.id)
                    put("createdAt", entry.createdAt)
                }
            )
        }
        return arr.toString()
    }

    private fun parseImportedContent(raw: String): List<String> {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return emptyList()

        // Support JSON arrays exported from ChatGPT conversations.json or memory lists
        if (trimmed.startsWith("[")) {
            runCatching {
                val arr = JSONArray(trimmed)
                val extracted = mutableListOf<String>()
                for (i in 0 until minOf(arr.length(), MAX_MEMORY_ITEMS)) {
                    when (val item = arr.opt(i)) {
                        is String -> {
                            val clean = sanitizeLine(item)
                            if (clean.length >= 4) extracted.add(clean)
                        }
                        is JSONObject -> {
                            val text = item.optString("text")
                                .ifBlank { item.optString("memory") }
                                .ifBlank { item.optString("title") }
                            val clean = sanitizeLine(text)
                            if (clean.length >= 4) extracted.add(clean)
                        }
                    }
                }
                if (extracted.isNotEmpty()) return extracted.distinct().take(MAX_MEMORY_ITEMS)
            }
        }

        // Standard bullet / newline text parsing
        return trimmed.lines()
            .map { sanitizeLine(it) }
            .filter { it.length >= 4 }
            .distinct()
            .take(MAX_MEMORY_ITEMS)
    }

    private fun sanitizeLine(line: String): String {
        return line
            .trim()
            .removePrefix("- ")
            .removePrefix("• ")
            .removePrefix("* ")
            .replace(Regex("^\\d+[.)]\\s+"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(MAX_MEMORY_ITEM_CHARS)
    }
}
