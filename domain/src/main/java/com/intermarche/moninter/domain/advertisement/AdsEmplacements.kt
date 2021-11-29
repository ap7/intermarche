package com.intermarche.moninter.domain.advertisement

import com.google.gson.annotations.SerializedName


data class AdsEmplacements(
        val boutiques: List<String>?,
        val categories: List<String>?,
        val homepage: List<String>?,
        val promotions: List<String>?,
)

data class LuckyCartAd(
        val action: Action?,
        val campaign: String?,
        @SerializedName("image_url") val imageUrl: String?,
        @SerializedName("redirect_url") val redirectUrl: String?,
        val space: String?,
)

data class Action(
        val ref: String?,
        val type: String?,
)


const val TYPE_ACTION_BOUTIQUES = "boutique"
