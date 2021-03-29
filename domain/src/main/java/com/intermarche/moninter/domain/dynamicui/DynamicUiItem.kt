package com.intermarche.moninter.domain.dynamicui


data class DynamicUiItem (
        val id : String,
        val textColor : String,
        val isBold : Boolean,
        val textAlignment : String,
        val fontSize : Int,
        val textPosition: Position?,
        val backgroundImage: String?
) {
    enum class Position { TOP, BOTTOM, CENTER }
}


