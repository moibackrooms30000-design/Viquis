package com.example.data

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val SETTINGS_PREFS = "viquis_settings_prefs"
private const val KEY_VOICE_NAME = "voice_name"
private const val KEY_VOICE_PRESET = "voice_preset"
private const val KEY_SPEECH_RATE = "speech_rate"
private const val KEY_PITCH = "pitch"
private const val KEY_AUTO_SPEAK = "auto_speak"

private const val KEY_TOTAL_MESSAGES = "usage_total_messages"
private const val KEY_TODAY_MESSAGES = "usage_today_messages"
private const val KEY_LAST_DAY = "usage_last_day"
private const val KEY_TOTAL_IMAGES = "usage_total_images"
private const val KEY_WINDOW_IMAGES_USED = "usage_window_images_used"
private const val KEY_IMAGE_WINDOW_START_MS = "usage_image_window_start_ms"
private const val KEY_VIDEOS_CREATED = "usage_videos_created"

const val FREE_PLAN_IMAGE_LIMIT = 60
const val IMAGE_LIMIT_RESET_MS = 24L * 60L * 60L * 1000L

enum class VoicePreset(
    val id: String,
    val label: String,
    val subtitle: String,
    val samplePhrase: String,
    val defaultPitch: Float,
    val defaultRate: Float,
    val preferredVoiceSlot: Int,
) {
    VIQUIS(
        id = "viquis",
        label = "Viquis",
        subtitle = "Predeterminada · Clara",
        samplePhrase = "Hola, soy Viquis, tu voz predeterminada. ¿Qué tienes en mente?",
        defaultPitch = 1.0f,
        defaultRate = 1.0f,
        preferredVoiceSlot = 0,
    ),
    VICO(
        id = "vico",
        label = "Vico",
        subtitle = "Grave · Serena",
        samplePhrase = "Hola, soy Vico. Aquí estoy listo para ayudarte con calma.",
        defaultPitch = 0.84f,
        defaultRate = 0.95f,
        preferredVoiceSlot = 1,
    ),
    VIQUIBAMBA(
        id = "viquibamba",
        label = "Viquibamba",
        subtitle = "Alegre · Dinámica",
        samplePhrase = "¡Hola! Soy Viquibamba, con toda la energía para avanzar hoy.",
        defaultPitch = 1.10f,
        defaultRate = 1.10f,
        preferredVoiceSlot = 2,
    ),
    LUCIA(
        id = "lucia",
        label = "Lucía",
        subtitle = "Cálida · Suave",
        samplePhrase = "Hola, soy Lucía. Cuéntame en qué puedo acompañarte hoy.",
        defaultPitch = 1.16f,
        defaultRate = 0.97f,
        preferredVoiceSlot = 3,
    ),
    ;

    companion object {
        fun fromId(id: String): VoicePreset = entries.firstOrNull { it.id == id } ?: VIQUIS
    }
}

data class VoiceSettings(
    val voiceName: String? = null,
    val preset: VoicePreset = VoicePreset.VIQUIS,
    val speechRate: Float = 1.0f,
    val pitch: Float = 1.0f,
    val autoSpeak: Boolean = false,
)

data class UsageStats(
    val totalMessages: Int = 0,
    val messagesToday: Int = 0,
    val totalImages: Int = 0,
    val windowImagesUsed: Int = 0,
    val resetRemainingMillis: Long = 0L,
    val videosCreated: Int = 0,
) {
    val resetTimeLabel: String
        get() {
            if (windowImagesUsed <= 0 || resetRemainingMillis <= 0L) {
                return "Se restablece cada 24 h"
            }
            val totalMinutes = (resetRemainingMillis / 60_000L).coerceAtLeast(1L)
            val hours = totalMinutes / 60L
            val minutes = totalMinutes % 60L
            return when {
                hours > 0L && minutes > 0L -> "Se restablece en ${hours}h ${minutes}m"
                hours > 0L -> "Se restablece en ${hours}h"
                else -> "Se restablece en ${minutes}m"
            }
        }
}

class ViquisSettingsManager(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE)

    private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun getVoiceSettings(): VoiceSettings {
        val preset = VoicePreset.fromId(prefs.getString(KEY_VOICE_PRESET, VoicePreset.VIQUIS.id).orEmpty())
        return VoiceSettings(
            voiceName = prefs.getString(KEY_VOICE_NAME, null),
            preset = preset,
            speechRate = prefs.getFloat(KEY_SPEECH_RATE, preset.defaultRate).coerceIn(0.7f, 1.4f),
            pitch = prefs.getFloat(KEY_PITCH, preset.defaultPitch).coerceIn(0.75f, 1.3f),
            autoSpeak = prefs.getBoolean(KEY_AUTO_SPEAK, false),
        )
    }

    fun saveVoicePreset(preset: VoicePreset): VoiceSettings {
        prefs.edit()
            .putString(KEY_VOICE_PRESET, preset.id)
            .putFloat(KEY_PITCH, preset.defaultPitch)
            .putFloat(KEY_SPEECH_RATE, preset.defaultRate)
            .apply()
        return getVoiceSettings()
    }

    fun saveVoiceName(voiceName: String?): VoiceSettings {
        prefs.edit().putString(KEY_VOICE_NAME, voiceName).apply()
        return getVoiceSettings()
    }

    fun saveSpeechRate(rate: Float): VoiceSettings {
        prefs.edit().putFloat(KEY_SPEECH_RATE, rate.coerceIn(0.7f, 1.4f)).apply()
        return getVoiceSettings()
    }

    fun savePitch(pitch: Float): VoiceSettings {
        prefs.edit().putFloat(KEY_PITCH, pitch.coerceIn(0.75f, 1.3f)).apply()
        return getVoiceSettings()
    }

    fun saveAutoSpeak(enabled: Boolean): VoiceSettings {
        prefs.edit().putBoolean(KEY_AUTO_SPEAK, enabled).apply()
        return getVoiceSettings()
    }

    fun getUsageStats(nowMs: Long = System.currentTimeMillis()): UsageStats {
        val today = todayKey()
        val lastDay = prefs.getString(KEY_LAST_DAY, "")
        val todayCount = if (lastDay == today) prefs.getInt(KEY_TODAY_MESSAGES, 0) else 0

        var windowStart = prefs.getLong(KEY_IMAGE_WINDOW_START_MS, 0L)
        var windowUsed = prefs.getInt(KEY_WINDOW_IMAGES_USED, 0)
        if (windowStart > 0L && nowMs - windowStart >= IMAGE_LIMIT_RESET_MS) {
            windowStart = 0L
            windowUsed = 0
            prefs.edit()
                .putLong(KEY_IMAGE_WINDOW_START_MS, 0L)
                .putInt(KEY_WINDOW_IMAGES_USED, 0)
                .apply()
        }
        val remainingMs = if (windowStart > 0L && windowUsed > 0) {
            (IMAGE_LIMIT_RESET_MS - (nowMs - windowStart)).coerceAtLeast(0L)
        } else {
            0L
        }

        return UsageStats(
            totalMessages = prefs.getInt(KEY_TOTAL_MESSAGES, 0),
            messagesToday = todayCount,
            totalImages = prefs.getInt(KEY_TOTAL_IMAGES, 0),
            windowImagesUsed = windowUsed,
            resetRemainingMillis = remainingMs,
            videosCreated = prefs.getInt(KEY_VIDEOS_CREATED, 0),
        )
    }

    fun recordMessage(hasImage: Boolean, nowMs: Long = System.currentTimeMillis()): UsageStats {
        val today = todayKey()
        val lastDay = prefs.getString(KEY_LAST_DAY, "")
        val todayCount = if (lastDay == today) prefs.getInt(KEY_TODAY_MESSAGES, 0) + 1 else 1
        val totalMsg = prefs.getInt(KEY_TOTAL_MESSAGES, 0) + 1
        val totalImg = prefs.getInt(KEY_TOTAL_IMAGES, 0) + if (hasImage) 1 else 0

        var windowStart = prefs.getLong(KEY_IMAGE_WINDOW_START_MS, 0L)
        var windowUsed = prefs.getInt(KEY_WINDOW_IMAGES_USED, 0)
        if (windowStart <= 0L || nowMs - windowStart >= IMAGE_LIMIT_RESET_MS) {
            windowStart = if (hasImage) nowMs else 0L
            windowUsed = if (hasImage) 1 else 0
        } else if (hasImage) {
            windowUsed += 1
        }

        prefs.edit()
            .putString(KEY_LAST_DAY, today)
            .putInt(KEY_TODAY_MESSAGES, todayCount)
            .putInt(KEY_TOTAL_MESSAGES, totalMsg)
            .putInt(KEY_TOTAL_IMAGES, totalImg)
            .putLong(KEY_IMAGE_WINDOW_START_MS, windowStart)
            .putInt(KEY_WINDOW_IMAGES_USED, windowUsed)
            .apply()
        return getUsageStats(nowMs)
    }

    fun recordVideoCreated(): UsageStats {
        val videos = prefs.getInt(KEY_VIDEOS_CREATED, 0) + 1
        prefs.edit().putInt(KEY_VIDEOS_CREATED, videos).apply()
        return getUsageStats()
    }
}
