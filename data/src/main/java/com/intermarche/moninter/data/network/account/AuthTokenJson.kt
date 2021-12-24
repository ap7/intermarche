package com.intermarche.moninter.data.network.account

import com.google.gson.annotations.SerializedName

data class AuthTokenJson(
    @SerializedName("rcId") val accountId: String,
    @SerializedName("pdv") val storeId: String?
)
