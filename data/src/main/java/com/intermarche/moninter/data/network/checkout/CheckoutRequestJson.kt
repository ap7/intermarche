package com.intermarche.moninter.data.network.checkout

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.cart.EventJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson.ItemJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson.ItemJson.ProductJson
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson
import com.intermarche.moninter.data.network.product.CatalogProduct.MKP
import org.threeten.bp.ZonedDateTime

data class CheckoutRequestJson(@SerializedName("panier") val shoppingCart: ShoppingCartJson,
                               @SerializedName("pdv") val storeId: String) {
    companion object {
        fun buildShoppingCartJson(shoppingCart: ShoppingCartSynchronizeResponseJson.ShoppingCartJson): ShoppingCartJson {
            val events = emptyList<EventJson>()
            val products = ArrayList<ItemJson>()
            shoppingCart.products.filter { it.product.catalog != MKP }.forEach {
                products.add(ItemJson(acceptsSubstitution = it.acceptsSubstitution, product = ProductJson(it.product.productId
                                                                                                                  ?: "", emptyList(), it.product.privateData), comment = it.comment
                        ?: "", quantity = it.quantity))
            }
            val cartSnapshot = LastSynchronizedShoppingCartJson(lastSynchronizedDate = shoppingCart.lastSynchronizedDate, products = products)
            return ShoppingCartJson(cartSnapshot = cartSnapshot, events = events, dateClient = ZonedDateTime.now().toOffsetDateTime().toString())
        }
    }


}


data class ShoppingCartJson(
        @SerializedName("dateClient") val dateClient: String,
        @SerializedName("lastSynchronizedPanier") val cartSnapshot: LastSynchronizedShoppingCartJson?,
        @SerializedName("events") val events: List<EventJson>)


data class OrderRequestJson(@SerializedName("paymentApi") val paymentTag: String? = null,
                            @SerializedName("panier") val shoppingCart: ShoppingCartJson,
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
                            @SerializedName("identifiantsJeux") val idJackpotAccepted: List<Int>? = null,
                            @SerializedName("typeCarte") val paymentCard: String? = null,
                            @SerializedName("livraisonADomicile") val deliveryServiceProviderRequestJson: DeliveryServiceProviderRequestJson? = null,
                            @SerializedName("customerInfos") val customerInfosJson: CustomerInfosJson? = null,
                            @SerializedName("needBag") val needBag: Boolean? = null) {

    data class SmsInfosJson(@SerializedName("optinSMS") val optin: Boolean,
                            @SerializedName("numeroTelephoneSms", alternate = ["mobilePhoneNumber"]) val phoneNumber: String?)

    data class CustomerInfosJson(@SerializedName("firstName") val firstName: String,
                                 @SerializedName("lastName") val lastName: String)

    data class DeliveryServiceProviderRequestJson(@SerializedName("identifiantPrestataire") val id: String, @SerializedName("privateData") val privateData: String)
}
