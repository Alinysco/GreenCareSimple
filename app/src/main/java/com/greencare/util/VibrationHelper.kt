package com.greencare.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Contrainte technique #5 : permission ordinaire VIBRATE pour les rappels d'entretien.
 */
object VibrationHelper {

    fun triggerReminderVibration(context: Context): Boolean = vibrate(context, 300L)

    fun triggerLightConfirmVibration(context: Context) {
        vibrate(context, 60L)
    }

    private fun vibrate(context: Context, durationMs: Long): Boolean {
        return runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(durationMs)
                }
                true
            } else {
                false
            }
        }.getOrDefault(false)
    }
}
