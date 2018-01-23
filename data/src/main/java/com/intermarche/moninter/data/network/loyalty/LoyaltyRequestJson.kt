package com.intermarche.moninter.data.network.loyalty

import com.google.gson.annotations.SerializedName

data class LoyaltyRequestJson(@SerializedName("header") val header: HeaderJson,
                              @SerializedName("identClient") val clientIdentification: ClientIdentificationJson) {

    data class HeaderJson(@SerializedName("requestDate") val requestDate: String,
                          @SerializedName("requestTime") val requestTime: String,
                          @SerializedName("loyaltyCode") val loyaltyCode: String,
                          @SerializedName("Channel") val channel: String,
                          @SerializedName("Lang") val lang: String,
                          @SerializedName("processType") val processType: String)

    data class ClientIdentificationJson(@SerializedName("numfid") val loyaltyNumber: String,
                                        @SerializedName("nom") val lastName: String,
                                        @SerializedName("prenom") val firstName: String,
                                        @SerializedName("dateN") val birthDate: String?)
}