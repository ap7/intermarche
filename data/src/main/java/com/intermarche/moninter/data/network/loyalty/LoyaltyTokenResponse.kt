package com.intermarche.moninter.data.network.loyalty

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class LoyaltyTokenResponse(
    @SerializedName("encryptedLoyaltyCard") val encryptedLoyaltyCard: String,
)
