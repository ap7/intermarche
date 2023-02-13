package com.intermarche.moninter.ui.utils

import android.content.res.ColorStateList

typealias Color = Int
typealias ComposeColor = androidx.compose.ui.graphics.Color
const val INVALID_COLOR_ID = -1
fun Color.toColorStateList(): ColorStateList = ColorStateList.valueOf(this)

fun String?.toColor(defaultColor: Int = INVALID_COLOR_ID): Int {
    return kotlin.runCatching {
        this?.let {
            android.graphics.Color.parseColor(if (it.startsWith("#")) it else "#$it")
        } ?: defaultColor
    }.getOrDefault(defaultColor)
}

fun String?.toComposeColor(defaultColor: ComposeColor): ComposeColor {
    return this?.toColor()?.takeUnless { it == INVALID_COLOR_ID }?.let {
        androidx.compose.ui.graphics.Color(it)
    } ?: defaultColor
}
