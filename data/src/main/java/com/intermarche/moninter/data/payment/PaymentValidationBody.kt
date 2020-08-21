package com.intermarche.moninter.data.payment

import com.google.gson.annotations.SerializedName

data class PaymentValidationBody(@SerializedName("token") val token: String)