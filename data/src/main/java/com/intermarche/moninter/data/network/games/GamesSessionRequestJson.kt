package com.intermarche.moninter.data.network.games

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class GamesSessionRequestJson(
    @SerializedName("code_type") val type: String,
    @SerializedName("code_play") val card: String
)

@Keep
data class GamesSessionPlayRequestJson(
    @SerializedName("session_id") val session: String,
    @SerializedName("chance_id") val chance: String?
)
