package com.intermarche.moninter.data.network.loyalty.loyaltyRequest

import com.google.gson.annotations.SerializedName

data class LoyaltyRequestJson(@SerializedName("header") val header: HeaderJsonContract,
                              @SerializedName("identClient") val clientIdentification: ClientIdentificationContract)
