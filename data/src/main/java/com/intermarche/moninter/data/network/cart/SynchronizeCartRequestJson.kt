package com.intermarche.moninter.data.network.cart.newcart

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.checkout.CheckoutRequestJson
import com.intermarche.moninter.domain.cart.CatalogType
import org.threeten.bp.ZonedDateTime

data class SynchronizeCartRequestJson(
    @SerializedName("customerDateTime") val dateClient: String = ZonedDateTime.now()
        .toOffsetDateTime().toString(),
    @SerializedName("lastSynchronizedCart") val lastSynchronizedCart: CheckoutRequestJson?,
    @SerializedName("events") val events: List<EventJson>
)

sealed class EventJson(@SerializedName("type") val type: String) {

    data class QuantityEventJson(
        @SerializedName("catalog") val catalog: CatalogType?,
        @SerializedName("itemId") val itemId: String?,
        @SerializedName("itemParentId") val itemParentId: String?,
        @SerializedName("dateTime") val modificationDate: ZonedDateTime,
        @SerializedName("quantity") val quantityDiff: Int,
        @SerializedName("lastQuantity") val lastQuantity: Int?
    ) : EventJson("QUANTITY")

    data class ProductSubstitutionEventJson(
        @SerializedName("catalog") val catalog: CatalogType?,
        @SerializedName("itemId") val itemId: String?,
        @SerializedName("itemParentId") val itemParentId: String?,
        @SerializedName("dateTime") val modificationDate: ZonedDateTime,
        @SerializedName("accepteSubstitution") val acceptsSubstitution: Boolean?
    ) : EventJson("PRODUCT_SUBSTITUTION")

    data class ProductCommentEventJson(
        @SerializedName("catalog") val catalog: CatalogType?,
        @SerializedName("itemId") val itemId: String?,
        @SerializedName("itemParentId") val itemParentId: String?,
        @SerializedName("dateTime") val modificationDate: ZonedDateTime,
        @SerializedName("comment") val comment: String
    ) : EventJson("COMMENT")

    data class CartSubstitutionEventJson(
        @SerializedName("catalog") val catalog: CatalogType?,
        @SerializedName("dateTime") val modificationDate: ZonedDateTime,
        @SerializedName("acceptSubstitution") val acceptsSubstitution: Boolean?
    ) : EventJson("CART_SUBSTITUTION")
}
