package com.intermarche.moninter.data.network.loyalty

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.account.management.TosDataJson

data class LoyaltyActivationRequest(@SerializedName("attachCard") val attachCard: Boolean,
                                    @SerializedName("activeCard") val activeCard: Boolean,
                                    @SerializedName("optins") val optins: List<OptinJson>?,
                                    @SerializedName("dateN") val birthDate: String?,
                                    @SerializedName("firstName") val firstName: String?,
                                    @SerializedName("lastName") val lastName: String?,
                                    @SerializedName("pdvFid") val pdvId: String?,
                                    @SerializedName("numFid") val fidelityNumber: String?,
                                    @SerializedName("email") val mail: String?) {

    class OptinJson(@SerializedName("nom") val name: String,
                    @SerializedName("valeur") val value: Boolean)
}

