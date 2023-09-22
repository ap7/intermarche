package com.intermarche.moninter.domain.loyalty

import androidx.annotation.Keep

@Keep
data class LoyaltyDataEncrypted(
    val cardToken: String,
    val email: String,
    val firstName: String,
)
