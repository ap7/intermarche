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
                            @SerializedName("utiliserAvoir") val useCoupons: Boolean = false,
                            @Deprecated("Instructions are now part of the address") @SerializedName("consigneLivraison") val deliveryInstruction: String? = null,
                            @SerializedName("accepteSubstitution") val acceptsSubstitution: Boolean = true,
                            @SerializedName("idCreneau") val slotId: Int,
                            @SerializedName("smsInfos") val smsInfos: SmsInfosJson?,
                            @SerializedName("montantDecagnotageFid") val usingLoyalty: Double? = null,
                            @SerializedName("codeReduction") val dicsountCode: String? = null,
                            @SerializedName("nif") val nif: String? = "",
                            @SerializedName("idTypeLivraison") val deliveryMethodId: String,
                            @SerializedName("idTypeCommande") val orderTypeId: String,
                            @SerializedName("typePaiement") val paymentOptionId: String,
                            @SerializedName("typeCarte") val paymentCard: String? = null) {

    data class SmsInfosJson(@SerializedName("optinSMS") val optin: Boolean,
                            @SerializedName("numeroTelephoneSms") val phoneNumber: String?)
}

