package com.intermarche.moninter.utils

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.widget.ImageView

fun ImageView.setDisabled() {
    val matrix = ColorMatrix()
    matrix.setSaturation(0f)  //0 means grayscale
    val cf = ColorMatrixColorFilter(matrix)
    this.colorFilter = cf
    this.imageAlpha = 128   // 128 = 0.5
}

fun ImageView.setEnabled() {
    this.colorFilter = null
    this.imageAlpha = 255
}