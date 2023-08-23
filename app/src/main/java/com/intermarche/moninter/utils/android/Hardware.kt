package com.intermarche.moninter.utils.android

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator

fun Context.vibratePhone() {
    val vibrationDuration = 500L
    val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator?
    // Vibrate for 500 milliseconds
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator?.vibrate(
            VibrationEffect.createOneShot(
                vibrationDuration,
                VibrationEffect.DEFAULT_AMPLITUDE,
            ),
        )
    } else { // deprecated in API 26
        vibrator?.vibrate(vibrationDuration)
    }
}
