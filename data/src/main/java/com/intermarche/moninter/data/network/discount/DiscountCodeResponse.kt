package com.intermarche.moninter.data.network.discount

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import org.threeten.bp.ZonedDateTime

@Keep
data class DiscountCodeResponse(
    @SerializedName("id") val id: Int?,
    @SerializedName("code") val code: String,
    @SerializedName("conditionUsage") val termsOfUse: TermsOfUseJson?,
    @SerializedName("dateDebut") val startDate: ZonedDateTime?,
    @SerializedName("dateFin") val endDate: ZonedDateTime?,
    @SerializedName("dateFinRemiseDifferee") val deferredDiscountEndDate: ZonedDateTime?,
    @SerializedName("description") val description: String?,
    @SerializedName("libelle") val label: String?,
    @SerializedName("montantMinimumPanier") val minCartAmount: Double?,
    @SerializedName("montantRemise") val discountAmount: Double?,
    @SerializedName("type") val type: String,
) {

    @Keep
    data class TermsOfUseJson(
        @SerializedName("montantMinimum") val minAmount: Double,
        @SerializedName("produits") val products: String?,
        @SerializedName("typeLivraison") val accessMode: String,
    )
}

@Keep
data class InvalidDiscountCodeJson(
    @SerializedName("Code") val code: String,
    @SerializedName("Message") val message: String,
)
