package com.intermarche.moninter.utils

import android.graphics.PorterDuff
import android.graphics.drawable.Drawable

fun Drawable.tint(color: Int): Drawable {
    return mutate().apply {
        setColorFilter(color, PorterDuff.Mode.SRC_ATOP)
    }
}

fun Drawable.mutateAlpha(alpha:Int):Drawable{
    return mutate().apply{
        setAlpha(alpha)
    }
}