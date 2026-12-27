package com.example.data

import android.content.Context
import kotlin.math.max

private const val PREFS_NAME = "viquis_trial_prefs"
private const val KEY_TRIAL_STARTED_AT = "trial_started_at"
private const val KEY_TRIAL_IMAGES_USED = "trial_images_used"
private const val KEY_TRIAL_EXPIRED = "trial_expired"

const val TRIAL_DURATION_DAYS = 4
private const val TRIAL_DURATION_MS = TRIAL_DURATION_DAYS.toLong() * 24L * 60L * 60L * 1000L
const val TRIAL_IMAGE_LIMIT = 100

enum class TrialStatus {
    NOT_STARTED,
    ACTIVE,
    EXPIRED,
}

data class TrialUiState(
    val status: TrialStatus = TrialStatus.NOT_STARTED,
    val imagesRemaining: Int = TRIAL_IMAGE_LIMIT,
    val imagesLimit: Int = TRIAL_IMAGE_LIMIT,
    val remainingMillis: Long = TRIAL_DURATION_MS,
) {
    val imagesUsed: Int
        get() = max(0, imagesLimit - imagesRemaining)

    val timeRemainingLabel: String
        get() {
            val totalHours = max(0L, remainingMillis / (60L * 60L * 1000L))
            val days = totalHours / 24L
            val hours = totalHours % 24L
            return when {
                days > 0L -> "${days}d ${hours}h restantes"
                hours > 0L -> "${hours}h restantes"
                else -> "Menos de 1h restante"
            }
        }
}

class ViquisTrialManager(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getState(nowMs: Long = System.currentTimeMillis()): TrialUiState {
        if (prefs.getBoolean(KEY_TRIAL_EXPIRED, false)) {
            return TrialUiState(
                status = TrialStatus.EXPIRED,
                imagesRemaining = 0,
                imagesLimit = TRIAL_IMAGE_LIMIT,
                remainingMillis = 0L,
            )
        }

        val startedAt = prefs.getLong(KEY_TRIAL_STARTED_AT, 0L)
        if (startedAt <= 0L) {
            return TrialUiState(
                status = TrialStatus.NOT_STARTED,
                imagesRemaining = TRIAL_IMAGE_LIMIT,
                imagesLimit = TRIAL_IMAGE_LIMIT,
                remainingMillis = TRIAL_DURATION_MS,
            )
        }

        val elapsed = nowMs - startedAt
        val remainingMs = TRIAL_DURATION_MS - elapsed
        val used = prefs.getInt(KEY_TRIAL_IMAGES_USED, 0)
        val remainingImages = max(0, TRIAL_IMAGE_LIMIT - used)

        if (remainingMs <= 0L || remainingImages <= 0) {
            prefs.edit().putBoolean(KEY_TRIAL_EXPIRED, true).apply()
            return TrialUiState(
                status = TrialStatus.EXPIRED,
                imagesRemaining = 0,
                imagesLimit = TRIAL_IMAGE_LIMIT,
                remainingMillis = 0L,
            )
        }

        return TrialUiState(
            status = TrialStatus.ACTIVE,
            imagesRemaining = remainingImages,
            imagesLimit = TRIAL_IMAGE_LIMIT,
            remainingMillis = remainingMs,
        )
    }

    fun activateTrial(nowMs: Long = System.currentTimeMillis()): TrialUiState {
        val current = getState(nowMs)
        if (current.status != TrialStatus.NOT_STARTED) return current
        prefs.edit()
            .putLong(KEY_TRIAL_STARTED_AT, nowMs)
            .putInt(KEY_TRIAL_IMAGES_USED, 0)
            .putBoolean(KEY_TRIAL_EXPIRED, false)
            .apply()
        return getState(nowMs)
    }

    fun consumeImage(count: Int = 1, nowMs: Long = System.currentTimeMillis()): TrialUiState {
        val current = getState(nowMs)
        if (current.status != TrialStatus.ACTIVE) return current
        val nextUsed = prefs.getInt(KEY_TRIAL_IMAGES_USED, 0) + count
        val expiredNow = nextUsed >= TRIAL_IMAGE_LIMIT
        prefs.edit()
            .putInt(KEY_TRIAL_IMAGES_USED, nextUsed)
            .putBoolean(KEY_TRIAL_EXPIRED, expiredNow)
            .apply()
        return getState(nowMs)
    }
}
