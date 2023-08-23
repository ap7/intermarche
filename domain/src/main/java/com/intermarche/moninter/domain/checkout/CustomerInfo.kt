package com.intermarche.moninter.domain.checkout

import androidx.annotation.Keep

@Keep
data class CustomerInfo(
    val id: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val civility: String,
    val rcuId: String?,
)
