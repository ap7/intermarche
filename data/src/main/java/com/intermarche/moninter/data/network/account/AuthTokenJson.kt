package com.intermarche.moninter.data.network.account

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class AuthTokenJson(
    @SerializedName("rcId") val accountId: String,
)
