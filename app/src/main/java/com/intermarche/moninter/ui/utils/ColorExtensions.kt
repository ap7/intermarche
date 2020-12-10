package com.intermarche.moninter.ui.utils

import android.content.res.ColorStateList
import java.lang.Exception

typealias Color = Int

fun Color.toColorStateList(): ColorStateList = ColorStateList.valueOf(this)

fun String?.toColor(defaultColor: Int = -1): Int {
    return try {
        this?.let {
            android.graphics.Color.parseColor(if (it.startsWith("#")) it else "#$it")
        } ?: defaultColor
    } catch (e: Exception) {
        defaultColor

    }
}
