package com.intermarche.moninter.data.network.account.util

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class CityJson(@SerializedName("nom") val name: String)
