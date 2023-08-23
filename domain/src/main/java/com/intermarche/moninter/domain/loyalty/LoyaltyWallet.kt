package com.intermarche.moninter.domain.loyalty

import androidx.annotation.Keep

@Keep
data class LoyaltyWallet(
    val redirectUrl: String?,
    val saveUrl: String?,
)
