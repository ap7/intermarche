package com.intermarche.moninter.domain.home

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class TGTGLink(
    @SerializedName("itemId") val itmId: String,
    @SerializedName("tgtgId") val tgtgLink: String,
)
