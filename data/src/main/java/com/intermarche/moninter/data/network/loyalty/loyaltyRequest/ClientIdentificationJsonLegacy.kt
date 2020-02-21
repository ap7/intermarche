package com.intermarche.moninter.data.network.loyalty.loyaltyRequest

import com.google.gson.annotations.SerializedName

data class ClientIdentificationJsonLegacy(@SerializedName("numfid") val loyaltyNumber: String,
                                          @SerializedName("nom") val lastName: String,
                                          @SerializedName("prenom") val firstName: String,
                                          @SerializedName("dateN") val birthDate: String?) : ClientIdentificationContract
