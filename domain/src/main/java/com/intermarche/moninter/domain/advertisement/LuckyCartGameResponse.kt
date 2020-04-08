package com.intermarche.moninter.domain.advertisement

import com.google.gson.annotations.SerializedName

data class LuckyCartGameResponse(@SerializedName("ticket") val ticket: String?,
                                 @SerializedName("image_url") val imageUrl: String?,
                                 @SerializedName("game_url") val gameUrl: String?)