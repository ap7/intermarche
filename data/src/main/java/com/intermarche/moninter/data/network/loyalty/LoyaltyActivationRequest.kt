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
                                    @SerializedName("email") val mail: String?,
                                    @SerializedName("civilite") val gender: Int?,
                                    @SerializedName("adresse1") val floor: String?,
                                    @SerializedName("adresse3") val address: String?,
                                    @SerializedName("adresse2") val building: String?,
                                    @SerializedName("adresse4") val sublocality: String?,
                                    @SerializedName("tel") val phone: String?,
                                    @SerializedName("mob") val cellPhone: String?,
                                    @SerializedName("cgus") val cgus: List<TosDataJson>? = emptyList()) {

    class OptinJson(@SerializedName("nom") val name: String,
                    @SerializedName("valeur") val value: Boolean)

    data class TosDataJson(@SerializedName("codeCgu") val code: String?,
                           @SerializedName("dateAcceptation") val dateAcceptation: String?,
                           @SerializedName("idVerCgu") val version: String?)
}

