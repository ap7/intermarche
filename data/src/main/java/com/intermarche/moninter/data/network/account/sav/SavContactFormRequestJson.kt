package com.intermarche.moninter.data.network.account.sav

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.sav.SavContactFormClient
import com.intermarche.moninter.domain.sav.SavContactFormInformations
import com.intermarche.moninter.domain.sav.SavContactFormRequest

data class SavContactFormRequestJson(@SerializedName("reponseCaptcha") val captchaResponse: String,
                                     @SerializedName("theme") val theme: String?,
                                     @SerializedName("typeDemande") val demandType: String?,
                                     @SerializedName("sujetDemande") val demandObject: String?,
                                     @SerializedName("detailDemande") val demandDetail: String?,
                                     @SerializedName("client") val client: SavContactFormClientJson?,
                                     @SerializedName("informations") val informations: SavContactFormInformationsJson?)

data class SavContactFormClientJson(@SerializedName("nom") val lastname: String,
                                    @SerializedName("prenom") val firstname: String,
                                    @SerializedName("email") val email: String,
                                    @SerializedName("numeroTelephone") val phone: String?)

data class SavContactFormInformationsJson(@SerializedName("ville") val city: String?,
                                          @SerializedName("nomOperation") val operationName: String?,
                                          @SerializedName("numeroCommande") val orderNumber: String?,
                                          @SerializedName("numeroCarteFID") val fidNumber: String?,
                                          @SerializedName("nomProduit") val productName: String?,
                                          @SerializedName("identifiantProduit") val productBarcode: String?,
                                          @SerializedName("numeroLot") val productBatchNumber: String?,
                                          @SerializedName("idPdv") val idPdv: String?,
                                          @SerializedName("dateLimiteConsommation") val productExpirationDate: String?)

fun SavContactFormRequest.toJson(): SavContactFormRequestJson {
    return SavContactFormRequestJson(
            captchaResponse,
            theme,
            demandType,
            demandObject,
            demandDetail,
            client?.toJson(),
            informations?.toJson()
    )
}

fun SavContactFormClient.toJson() : SavContactFormClientJson {
    return SavContactFormClientJson(lastname, firstname, email, phone)
}

fun SavContactFormInformations.toJson(): SavContactFormInformationsJson {
    return SavContactFormInformationsJson(city, operationName, orderNumber, fidNumber, productName, productBarcode, productBatchNumber, idPdv, productExpirationDate)
}
