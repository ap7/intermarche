package com.intermarche.moninter.data.network.loyalty.loyaltyRequest

import com.google.gson.annotations.SerializedName

data class HeaderJsonLegacy(@SerializedName("requestDate") val requestDate: String,
                            @SerializedName("requestTime") val requestTime: String,
                            @SerializedName("loyaltyCode") val loyaltyCode: String,
                            @SerializedName("Channel") val channel: String,
                            @SerializedName("Lang") val lang: String,
                            @SerializedName("processType") val processType: String) : HeaderJsonContract
