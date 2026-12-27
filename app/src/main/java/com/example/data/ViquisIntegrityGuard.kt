package com.example.data

import android.content.Context
import java.security.MessageDigest

private const val EXPECTED_PACKAGE_NAME = "com.aistudio.viquis.vrqtxm"
private const val INTEGRITY_PEPPER = "viquis_integrity_v1_countryballscanadayt"

data class IntegrityCheckResult(
    val isValid: Boolean,
    val reason: String? = null,
)

object ViquisIntegrityGuard {

    private val hookingClasses = listOf(
        "de.robv.android.xposed.XposedBridge",
        "de.robv.android.xposed.XposedHelpers",
        "com.saurik.substrate.MS",
    )

    fun verifyEnvironment(context: Context): IntegrityCheckResult {
        val pkg = context.applicationContext.packageName
        if (pkg != EXPECTED_PACKAGE_NAME) {
            return IntegrityCheckResult(
                isValid = false,
                reason = "Paquete modificado ($pkg).",
            )
        }

        val hookDetected = hookingClasses.any { className ->
            try {
                Class.forName(className)
                true
            } catch (_: ClassNotFoundException) {
                false
            } catch (_: Throwable) {
                false
            }
        }
        if (hookDetected) {
            return IntegrityCheckResult(
                isValid = false,
                reason = "Se detectó una herramienta de modificación activa.",
            )
        }

        val stackTampered = try {
            Throwable().stackTrace.any { frame ->
                frame.className.contains("xposed", ignoreCase = true) ||
                    frame.className.contains("frida", ignoreCase = true)
            }
        } catch (_: Throwable) {
            false
        }
        if (stackTampered) {
            return IntegrityCheckResult(
                isValid = false,
                reason = "Se detectó alteración en tiempo de ejecución.",
            )
        }

        return IntegrityCheckResult(isValid = true)
    }

    fun computeBanSignature(
        strikeCount: Int,
        bannedUntilMs: Long,
        isAntiCheat: Boolean,
        reason: String,
    ): String {
        val payload = "$strikeCount|$bannedUntilMs|$isAntiCheat|$reason|$INTEGRITY_PEPPER"
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(payload.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { byte -> "%02x".format(byte) }
    }
}
