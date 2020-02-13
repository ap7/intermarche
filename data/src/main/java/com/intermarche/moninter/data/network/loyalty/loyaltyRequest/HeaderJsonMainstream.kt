package com.intermarche.moninter.data.network.loyalty.loyaltyRequest

import com.google.gson.annotations.SerializedName

data class HeaderJsonMainstream(@SerializedName("requestDate") val requestDate: String,
                                @SerializedName("requestTime") val requestTime: String,
                                @SerializedName("loyaltyCode") val loyaltyCode: String,
                                @SerializedName("channel") val channel: String,
                                @SerializedName("lang") val lang: String,
                                @SerializedName("processType") val processType: String) : HeaderJsonContract
