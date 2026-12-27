package com.example.data

import android.content.Context
import kotlin.math.max

private const val BAN_PREFS = "viquis_ban_prefs"
private const val KEY_STRIKE_COUNT = "ban_strike_count"
private const val KEY_BANNED_UNTIL_MS = "ban_until_ms"
private const val KEY_IS_ANTI_CHEAT = "ban_is_anti_cheat"
private const val KEY_BAN_REASON = "ban_reason"
private const val KEY_SIGNATURE = "ban_integrity_sig"
private const val KEY_SECURITY_VERSION = "ban_security_version"
private const val CURRENT_SECURITY_VERSION = 2

private const val BAN_FIRST_STRIKE_MS = 3L * 60L * 1000L // 3 minutes
private const val BAN_SECOND_STRIKE_MS = 3L * 60L * 60L * 1000L // 3 hours
private const val BAN_THIRD_STRIKE_MS = 3L * 24L * 60L * 60L * 1000L // 3 days

data class BanUiState(
    val strikeCount: Int = 0,
    val bannedUntilMs: Long = 0L,
    val remainingMillis: Long = 0L,
    val isAntiCheat: Boolean = false,
    val reason: String? = null,
) {
    val isBanned: Boolean
        get() = remainingMillis > 0L

    val tierLabel: String
        get() = when {
            isAntiCheat -> "3 días · Antitrampa"
            strikeCount <= 1 -> "3 minutos"
            strikeCount == 2 -> "3 horas"
            else -> "3 días"
        }

    val remainingLabel: String
        get() {
            val totalSeconds = max(0L, (remainingMillis + 999L) / 1000L)
            val days = totalSeconds / 86_400L
            val hours = (totalSeconds % 86_400L) / 3_600L
            val minutes = (totalSeconds % 3_600L) / 60L
            val seconds = totalSeconds % 60L
            return when {
                days > 0L -> "${days}d ${hours}h ${minutes}m"
                hours > 0L -> String.format("%dh %02dm %02ds", hours, minutes, seconds)
                else -> String.format("%02d:%02d", minutes, seconds)
            }
        }
}

class ViquisBanManager(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(BAN_PREFS, Context.MODE_PRIVATE)

    fun getState(nowMs: Long = System.currentTimeMillis()): BanUiState {
        val envCheck = ViquisIntegrityGuard.verifyEnvironment(appContext)
        if (!envCheck.isValid) {
            return recordAntiCheatViolation(
                reason = envCheck.reason ?: "Versión modificada detectada.",
                nowMs = nowMs,
            )
        }

        val strikes = prefs.getInt(KEY_STRIKE_COUNT, 0)
        val untilMs = prefs.getLong(KEY_BANNED_UNTIL_MS, 0L)
        val isAntiCheat = prefs.getBoolean(KEY_IS_ANTI_CHEAT, false)
        val reason = prefs.getString(KEY_BAN_REASON, "").orEmpty()
        val storedSig = prefs.getString(KEY_SIGNATURE, null)
        val secVersion = prefs.getInt(KEY_SECURITY_VERSION, 0)

        if (secVersion < CURRENT_SECURITY_VERSION && storedSig == null) {
            // Migrate legacy records cleanly without triggering a false-positive anti-cheat ban
            saveSignedState(
                strikeCount = strikes,
                bannedUntilMs = untilMs,
                isAntiCheat = isAntiCheat,
                reason = reason,
            )
        } else {
            val expectedSig = ViquisIntegrityGuard.computeBanSignature(
                strikeCount = strikes,
                bannedUntilMs = untilMs,
                isAntiCheat = isAntiCheat,
                reason = reason,
            )
            if (storedSig == null || storedSig != expectedSig) {
                return recordAntiCheatViolation(
                    reason = "Se detectó manipulación de los datos de seguridad.",
                    nowMs = nowMs,
                )
            }
        }

        val remaining = max(0L, untilMs - nowMs)
        return BanUiState(
            strikeCount = strikes,
            bannedUntilMs = if (remaining > 0L) untilMs else 0L,
            remainingMillis = remaining,
            isAntiCheat = if (remaining > 0L) isAntiCheat else false,
            reason = if (remaining > 0L) reason.takeIf { it.isNotBlank() } else null,
        )
    }

    fun recordPornographyViolation(nowMs: Long = System.currentTimeMillis()): BanUiState {
        val nextStrike = max(0, prefs.getInt(KEY_STRIKE_COUNT, 0)) + 1
        val durationMs = when (nextStrike) {
            1 -> BAN_FIRST_STRIKE_MS
            2 -> BAN_SECOND_STRIKE_MS
            else -> BAN_THIRD_STRIKE_MS
        }
        val untilMs = nowMs + durationMs
        val reason = "Infracción por contenido sexual explícito."
        saveSignedState(
            strikeCount = nextStrike,
            bannedUntilMs = untilMs,
            isAntiCheat = false,
            reason = reason,
        )
        return BanUiState(
            strikeCount = nextStrike,
            bannedUntilMs = untilMs,
            remainingMillis = max(0L, untilMs - nowMs),
            isAntiCheat = false,
            reason = reason,
        )
    }

    fun recordAntiCheatViolation(
        reason: String = "Versión modificada o alterada detectada.",
        nowMs: Long = System.currentTimeMillis(),
    ): BanUiState {
        val nextStrike = max(3, prefs.getInt(KEY_STRIKE_COUNT, 0) + 1)
        val untilMs = nowMs + BAN_THIRD_STRIKE_MS
        saveSignedState(
            strikeCount = nextStrike,
            bannedUntilMs = untilMs,
            isAntiCheat = true,
            reason = reason,
        )
        return BanUiState(
            strikeCount = nextStrike,
            bannedUntilMs = untilMs,
            remainingMillis = max(0L, untilMs - nowMs),
            isAntiCheat = true,
            reason = reason,
        )
    }

    fun clearBanForCreator(): BanUiState {
        saveSignedState(
            strikeCount = 0,
            bannedUntilMs = 0L,
            isAntiCheat = false,
            reason = "",
        )
        return BanUiState()
    }

    private fun saveSignedState(
        strikeCount: Int,
        bannedUntilMs: Long,
        isAntiCheat: Boolean,
        reason: String,
    ) {
        val sig = ViquisIntegrityGuard.computeBanSignature(
            strikeCount = strikeCount,
            bannedUntilMs = bannedUntilMs,
            isAntiCheat = isAntiCheat,
            reason = reason,
        )
        prefs.edit()
            .putInt(KEY_STRIKE_COUNT, strikeCount)
            .putLong(KEY_BANNED_UNTIL_MS, bannedUntilMs)
            .putBoolean(KEY_IS_ANTI_CHEAT, isAntiCheat)
            .putString(KEY_BAN_REASON, reason)
            .putString(KEY_SIGNATURE, sig)
            .putInt(KEY_SECURITY_VERSION, CURRENT_SECURITY_VERSION)
            .apply()
    }
}
