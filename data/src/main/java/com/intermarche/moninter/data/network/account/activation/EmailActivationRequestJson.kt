package com.intermarche.moninter.data.network.account.activation

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class EmailActivationRequestJson(@SerializedName("token") val token: String)
