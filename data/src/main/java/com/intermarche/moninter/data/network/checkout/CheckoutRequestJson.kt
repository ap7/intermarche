package com.intermarche.moninter.data.network.checkout

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.cart.EventJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson

data class CheckoutRequestJson(@SerializedName("panier") val shoppingCart: ShoppingCartJson,
                               @SerializedName("pdv") val storeId: String)

data class ShoppingCartJson(
        @SerializedName("lastSynchronizedPanier") val cartSnapshot: LastSynchronizedShoppingCartJson?,
        @SerializedName("events") val events: List<EventJson>)


data class OrderRequestJson(@SerializedName("panier") val shoppingCart: ShoppingCartJson,
                            @SerializedName("pdv") val storeId: String,
                            @SerializedName("utiliserAvoir") val usedCreditNote: Boolean = false,
                            @SerializedName("consigneLivraison") val deliveryInstruction: String?,
                            @SerializedName("accepteSubstitution") val acceptsSubstitution: Boolean = true,
                            @SerializedName("idCreneau") val slotId: Int,
                            @SerializedName("smsInfos") val smsInfos: SmsInfosJson?,
                            @SerializedName("montantDecagnotageFid") val usingLoyalty: Double = 0.0,
                            @SerializedName("idCodeReduction") val dicsountId: Int = 0,
                            @SerializedName("nif") val nif: String? = "",
                            @SerializedName("idTypeLivraison") val deliveryMethodId: String,
                            @SerializedName("idTypeCommande") val orderTypeId: String,
                            @SerializedName("typePaiement") val paymentOptionId: String,
                            @SerializedName("typeCarte") val paymentCard: String? = null) {

    data class SmsInfosJson(@SerializedName("optinSMS") val optin: Boolean,
                            @SerializedName("numeroTelephoneSms") val phoneNumber: String?)
}

