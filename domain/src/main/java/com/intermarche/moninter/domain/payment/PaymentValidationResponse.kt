package com.intermarche.moninter.domain.payment

import com.google.gson.annotations.SerializedName

data class PaymentValidationResponse(@SerializedName("numeroCommande") val commandId: String)