package com.intermarche.moninter.domain.home

import com.google.gson.annotations.SerializedName

data class TGTGLink(
    @SerializedName("itemId") val itmId: String,
    @SerializedName("tgtgId") val tgtgLink: String
)
