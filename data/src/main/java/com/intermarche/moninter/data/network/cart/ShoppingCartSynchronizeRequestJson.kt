package com.intermarche.moninter.data.network.cart

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.cart.Catalogue.MKP
import com.intermarche.moninter.domain.product.SimilarOffer
import org.threeten.bp.ZonedDateTime

data class ShoppingCartSynchronizeRequestJson(
        @SerializedName("dateClient") val dateClient: String = ZonedDateTime.now().toOffsetDateTime().toString(),
        @SerializedName("lastSynchronizedPanier") val shoppingCart: LastSynchronizedShoppingCartJson?,
        @SerializedName("events") val events: List<EventJson>)

data class LastSynchronizedShoppingCartJson(
        @SerializedName("lastSynchronizedDate") val lastSynchronizedDate: ZonedDateTime?,
        @SerializedName("products") val products: List<ItemJson>) {

    data class ItemJson(
            @SerializedName("product") val product: ProductJson,
            @SerializedName("quantity") val quantity: Int,
            @SerializedName(value = "commentaire") val comment: String,
            @SerializedName("accepteSubstitution") val acceptsSubstitution: Boolean) {

        data class ProductJson(
                @SerializedName("idProduit") val productId: String,
                @SerializedName("offers") val offers: List<SimilarOffer>? = emptyList(),
                @SerializedName("privateData") val privateData: String?)
    }
}

sealed class EventJson(@SerializedName("type") val type: String) {

    data class QuantityEventJson(
            @SerializedName("productId") val productId: String,
            @SerializedName("privateData") val privateData: String?,
            @SerializedName("modificationDate") val modificationDate: ZonedDateTime,
            @SerializedName("quantity") val quantityDiff: Int
    ) : EventJson("QUANTITY")

    data class ProductSubstitutionEventJson(
            @SerializedName("productId") val productId: String,
            @SerializedName("privateData") val privateData: String?,
            @SerializedName("modificationDate") val modificationDate: ZonedDateTime,
            @SerializedName("accepteSubstitution") val acceptsSubstitution: Boolean?
    ) : EventJson("SUBSTITUTION_PRODUIT")

    data class ProductCommentEventJson(
            @SerializedName("productId") val productId: String,
            @SerializedName("privateData") val privateData: String?,
            @SerializedName("modificationDate") val modificationDate: ZonedDateTime,
            @SerializedName("commentaire") val comment: String
    ) : EventJson("COMMENTAIRE")

    data class CartSubstitutionEventJson(
            @SerializedName("modificationDate") val modificationDate: ZonedDateTime,
            @SerializedName("accepteSubstitution") val acceptsSubstitution: Boolean?
    ) : EventJson("SUBSTITUTION_PANIER")

    data class MkpQuantityEventJson(
            @SerializedName("productId") val productId: String,
            @SerializedName("catalog") val cart: String = MKP.cart,
            @SerializedName("quantity") val quantityIncrementation: Int,
            @SerializedName("globalQuantity") val quantityCount: Int,
            @SerializedName("modificationDate") val modificationDate: ZonedDateTime,
            @SerializedName("offerId") val offerId: String?,
            @SerializedName("privateData") val privateData: String? = null
    ) : EventJson(MKP.typeEvent)

}






