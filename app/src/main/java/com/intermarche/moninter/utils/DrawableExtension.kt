package com.intermarche.moninter.utils

import android.graphics.drawable.Drawable
import androidx.core.graphics.BlendModeColorFilterCompat
import androidx.core.graphics.BlendModeCompat

fun Drawable.tint(color: Int): Drawable {
    return mutate().apply {
        colorFilter = BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
            color,
            BlendModeCompat.SRC_ATOP,
        )
    }
}

fun Drawable.mutateAlpha(alpha: Int): Drawable {
    return mutate().apply {
        setAlpha(alpha)
    }
}
