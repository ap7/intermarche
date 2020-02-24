package com.intermarche.moninter.data.advertisement

data class AdClickAction(
        val type: String,
        val ref: String?,
        val src: String?
) {

    companion object {
        val TYPE_BOUTIQUES = "boutique"
        val TYPE_GAME = "lucky_game"
    }

}