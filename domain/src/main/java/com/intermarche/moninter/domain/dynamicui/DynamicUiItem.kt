package com.intermarche.moninter.domain.dynamicui

import androidx.annotation.Keep

@Keep
data class DynamicUiItem(
    val id: String,
    val textColor: Int,
    val isBold: Boolean,
    val textAlignment: String,
    val fontSize: Int,
    val textPosition: Position?,
    val backgroundImage: String?,
    val gridImage: String?,
) {
    @Keep
    enum class Position { TOP, BOTTOM, CENTER }
}
