package com.intermarche.moninter.data.network.account.management

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Suppress("LongParameterList")
@Keep
data class AccountJson(
    @SerializedName("email") val email: String?,
    @SerializedName("mdp") val password: String?,
    @SerializedName("ancienMdp") val oldPassword: String?,
    @SerializedName("civilite") val gender: Int?,
    @SerializedName("prenom") val firstName: String?,
    @SerializedName("nom") val lastName: String?,
    @SerializedName("dateN") val birthDate: String?,
    @SerializedName("tel") val phone: String?,
    @SerializedName("mob") val cellPhone: String?,
    @SerializedName("adresse1") val floor: String?,
    @SerializedName("adresse3") val address: String?,
    @SerializedName("adresse2") val building: String?,
    @SerializedName("adresse4") val sublocality: String?,
    @SerializedName("codePostal") val postCode: String?,
    @SerializedName("ville") val city: String?,
    @SerializedName("pays") val country: String?,
    @SerializedName("optins") val optins: List<OptinJson>?,
    @SerializedName("optouts") val optOuts: List<OptoutJson>? = null,
    @SerializedName("personneMorale") val corporation: CorporationJson?,
    @SerializedName("pdv") val storeId: String?,
    @SerializedName("pdvFid") val loyaltyStoreId: String?,
    @SerializedName("numfid") val loyaltyCardNumber: String?,
    @SerializedName("veutCarteDemat") val isCreatingLoyaltyCard: Boolean?,
    @SerializedName("statutCarteFidDemat") val loyaltyCardStatus: Int?,
    @SerializedName("statutAdrOrda") val addressValidationStatus: Int?,
    @SerializedName("dateAdrOrda") val addressValidationDate: String?,
    @SerializedName("dateEmailOrda") val emailValidationDate: String?,
    @SerializedName("fidOK") val fidOK: String? = null,
    @SerializedName("pdvFidOK") val pdvFidOK: String? = null,
    @SerializedName("attachCard") val attachCard: Boolean? = null,
    @SerializedName("activateCard") val activateCard: Boolean? = null,
    @SerializedName("cgus") val cgus: List<TosDataJson> = emptyList(),
    @SerializedName("nif") val nif: String? = null
) {
    @Keep
    data class OptinJson(
        @SerializedName("nom") val name: String,
        @SerializedName("valeur") val value: Boolean
    )

    @Keep
    data class OptoutJson(
        @SerializedName("nom") val name: String,
        @SerializedName("valeur") val value: Boolean?
    )

    @Keep
    data class CorporationJson(
        @SerializedName("raisonSociale") val companyName: String?,
        @SerializedName("siren") val siren: String? = null,
        @SerializedName("nif") val nif: String? = null
    )
}

@Keep
data class AccountErrorJson(
    @SerializedName("code") val code: String?,
    @SerializedName("message") val message: String?
)

@Keep
data class AccountErrorWrapperJson(
    @SerializedName(value = "err", alternate = ["errors"])
    val errors: List<AccountErrorJson>?
)

@Keep
data class TosDataJson(
    @SerializedName("codeCgu") val code: String?,
    @SerializedName("dateAcceptation") val dateAcceptation: String?,
    @SerializedName("idVerCgu") val version: String?
)
