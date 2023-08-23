package com.intermarche.moninter.domain.sav

import androidx.annotation.Keep

@Keep
data class SavContactFormRequest(
    val captchaResponse: String,
    val theme: String?,
    val demandType: String?,
    val demandObject: String?,
    val demandDetail: String?,
    val client: SavContactFormClient?,
    val informations: SavContactFormInformations?,
)

@Keep
data class SavContactFormClient(
    val lastname: String,
    val firstname: String,
    val email: String,
    val phone: String?,
)

@Keep
data class SavContactFormInformations(
    val city: String?,
    val operationName: String?,
    val orderNumber: String?,
    val fidNumber: String?,
    val productName: String?,
    val productBarcode: String?,
    val productBatchNumber: String?,
    val idPdv: String?,
    val productExpirationDate: String?,
)
