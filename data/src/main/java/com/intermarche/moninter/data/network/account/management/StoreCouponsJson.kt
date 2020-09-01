package com.intermarche.moninter.data.network.account.management

import com.google.gson.annotations.SerializedName
import org.threeten.bp.ZonedDateTime


data class StoreCouponsJson(@SerializedName("pdv") val store: CouponStoreJson,
                            @SerializedName("dateLimite") val expirationDate: ZonedDateTime,
                            @SerializedName("montantTotalActifs") val totalActiveAmount: Double,
                            @SerializedName("bonsAchat") val coupons: List<CouponJson>)

data class CouponJson(
        @SerializedName("commentaireInterne") val internalComment: String,
        @SerializedName("dateCreation") val creationDate: ZonedDateTime,
        @SerializedName("dateFin") val endDate: ZonedDateTime,
        @SerializedName("dateUtilisation") val usageDate: ZonedDateTime?,
        @SerializedName("emetteur") val emitter: String,
        @SerializedName("id") val id: Int,
        @SerializedName("idCommande") val orderId: Int?,
        @SerializedName("montant") val amount: Double,
        @SerializedName("motif") val motive: String?,
        @SerializedName("statut") val status: String,
        @SerializedName("type") val type: String,
        @SerializedName("typeLivraison") val deliveryMode: String?
)

data class CouponStoreJson(
        @SerializedName("enseigne") val name: String,
        @SerializedName("idPdv") val id: String,
        @SerializedName("ville") val cityName: String,
        @SerializedName("vocation") val vocation: String)