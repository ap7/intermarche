package com.intermarche.moninter.data.network.loyalty

import com.google.gson.annotations.SerializedName

data class LoyaltyActivationRequest(@SerializedName("attachCard") val attachCard: Boolean,
                                    @SerializedName("activeCard") val activeCard: Boolean,
                                    @SerializedName("optins") val optins: List<OptinJson>?,
                                    @SerializedName("dateN") val birthDate: String?,
                                    @SerializedName("firstName") val firstName: String?,
                                    @SerializedName("lastName") val lastName: String?,
                                    @SerializedName("pdvFid") val pdvId: String?,
                                    @SerializedName("numFid") val fidelityNumber: String?) {
    companion object {
        const val OPTIN_EMAIL = "optIn1"
        const val OPTIN_MAIL = "courrier"
        const val OPTIN_SMS = "mobile"
        const val OPTIN_GROUPEMENT = "optIn2"
        const val OPTIN_SHARE = "partenaires"
        const val OPTIN_PHONE = "fixe"
    }

    class OptinJson(@SerializedName("nom") val name: String,
                    @SerializedName("valeur") val value: Boolean)
}

