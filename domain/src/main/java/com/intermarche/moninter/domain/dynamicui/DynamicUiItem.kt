package com.intermarche.moninter.domain.dynamicui


data class DynamicUiItem (
        val id : String,
        val textColor : Int,
        val isBold : Boolean,
        val textAlignment : String,
        val fontSize : Int,
        val textPosition: Position?,
        val backgroundImage: String?,
        val gridImage: String?
) {
    enum class Position { TOP, BOTTOM, CENTER }
}


