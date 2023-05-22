package com.intermarche.moninter.domain.account.wallet

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class MeansOfPaymentResponseJson(@SerializedName("redirectURL") val redirectURL: String)
