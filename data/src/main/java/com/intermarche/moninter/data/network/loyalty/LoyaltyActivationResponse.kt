package com.intermarche.moninter.data.network.loyalty

import com.google.gson.annotations.SerializedName

data class LoyaltyActivationResponse(@SerializedName("code") val code: String,
                                     @SerializedName("message") val message: String)
