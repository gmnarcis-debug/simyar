package com.example.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View

object HapticUtils {

    fun tap(context: Context, view: View?, enabled: Boolean) {
        if (!enabled) return
        vibrate(context, view, durationMs = 16L, amplitude = 90, fallbackConstant = HapticFeedbackConstants.KEYBOARD_TAP)
    }

    fun strong(context: Context, view: View?, enabled: Boolean) {
        if (!enabled) return
        vibrate(context, view, durationMs = 30L, amplitude = 160, fallbackConstant = HapticFeedbackConstants.LONG_PRESS)
    }

    @Suppress("DEPRECATION")
    private fun vibrate(
        context: Context,
        view: View?,
        durationMs: Long,
        amplitude: Int,
        fallbackConstant: Int
    ) {
        var performed = false
        try {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }

            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
                } else {
                    vibrator.vibrate(durationMs)
                }
                performed = true
            }
        } catch (_: SecurityException) {
            performed = false
        } catch (_: Exception) {
            performed = false
        }

        if (!performed) {
            try {
                view?.performHapticFeedback(fallbackConstant, HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING)
            } catch (_: Exception) {
            }
        }
    }
}
