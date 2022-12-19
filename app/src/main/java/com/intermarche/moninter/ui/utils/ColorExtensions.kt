package com.intermarche.moninter.ui.utils

import android.content.res.ColorStateList

typealias Color = Int
const val INVALID_COLOR_ID = -1
fun Color.toColorStateList(): ColorStateList = ColorStateList.valueOf(this)

fun String?.toColor(defaultColor: Int = INVALID_COLOR_ID): Int {
    return try {
        this?.let {
            android.graphics.Color.parseColor(if (it.startsWith("#")) it else "#$it")
        } ?: defaultColor
    } catch (e: Exception) {
        defaultColor
    }
}
