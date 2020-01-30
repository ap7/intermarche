package com.intermarche.moninter.domain.home

import com.google.gson.annotations.SerializedName

data class TGTGLink(@SerializedName("itm_id") val itmId: String, @SerializedName("Hyperlink") val tgtgLink: String)
