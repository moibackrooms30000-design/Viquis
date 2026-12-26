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
private const val KEY_VIDEOS_CREATED = "usage_videos_created"

const val FREE_PLAN_IMAGE_LIMIT = 40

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
    val videosCreated: Int = 0,
)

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

    fun getUsageStats(): UsageStats {
        val today = todayKey()
        val lastDay = prefs.getString(KEY_LAST_DAY, "")
        val todayCount = if (lastDay == today) prefs.getInt(KEY_TODAY_MESSAGES, 0) else 0
        return UsageStats(
            totalMessages = prefs.getInt(KEY_TOTAL_MESSAGES, 0),
            messagesToday = todayCount,
            totalImages = prefs.getInt(KEY_TOTAL_IMAGES, 0),
            videosCreated = prefs.getInt(KEY_VIDEOS_CREATED, 0),
        )
    }

    fun recordMessage(hasImage: Boolean): UsageStats {
        val today = todayKey()
        val lastDay = prefs.getString(KEY_LAST_DAY, "")
        val todayCount = if (lastDay == today) prefs.getInt(KEY_TODAY_MESSAGES, 0) + 1 else 1
        val totalMsg = prefs.getInt(KEY_TOTAL_MESSAGES, 0) + 1
        val totalImg = prefs.getInt(KEY_TOTAL_IMAGES, 0) + if (hasImage) 1 else 0
        prefs.edit()
            .putString(KEY_LAST_DAY, today)
            .putInt(KEY_TODAY_MESSAGES, todayCount)
            .putInt(KEY_TOTAL_MESSAGES, totalMsg)
            .putInt(KEY_TOTAL_IMAGES, totalImg)
            .apply()
        return getUsageStats()
    }

    fun recordVideoCreated(): UsageStats {
        val videos = prefs.getInt(KEY_VIDEOS_CREATED, 0) + 1
        prefs.edit().putInt(KEY_VIDEOS_CREATED, videos).apply()
        return getUsageStats()
    }
}
