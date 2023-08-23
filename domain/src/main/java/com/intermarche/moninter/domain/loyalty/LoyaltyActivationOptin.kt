package com.intermarche.moninter.domain.loyalty

import androidx.annotation.Keep

@Keep
data class LoyaltyActivationOptin(
    val email: Boolean?,
    val sms: Boolean?,
    val mail: Boolean?,
    val groupement: Boolean?,
    val shareDetails: Boolean?,
    val phone: Boolean? = false,
)
