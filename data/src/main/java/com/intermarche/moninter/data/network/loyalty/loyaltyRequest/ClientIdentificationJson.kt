package com.intermarche.moninter.data.network.loyalty.loyaltyRequest

import com.google.gson.annotations.SerializedName

data class ClientIdentificationJson(@SerializedName("numFid") val loyaltyNumber: String,
                                    @SerializedName("lastName") val lastName: String,
                                    @SerializedName("firstName") val firstName: String,
                                    @SerializedName("dateN") val birthDate: String?,
                                    @SerializedName("countryCode") val countryCode: String,
                                    @SerializedName("cens") val cens: String) : ClientIdentificationContract
