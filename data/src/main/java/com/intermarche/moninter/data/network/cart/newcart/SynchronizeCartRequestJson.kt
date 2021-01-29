package com.intermarche.moninter.data.network.cart.newcart

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.checkout.newcheckout.CheckoutRequestV2Json
import com.intermarche.moninter.domain.cart.CatalogType
import org.threeten.bp.ZonedDateTime

data class SynchronizeCartRequestJson(
        @SerializedName("customerDateTime") val dateClient: String = ZonedDateTime.now().toOffsetDateTime().toString(),
        @SerializedName("lastSynchronizedCart") val lastSynchronizedCart: CheckoutRequestV2Json?,
        @SerializedName("events") val events: List<EventJsonV2>)

sealed class EventJsonV2(@SerializedName("type") val type: String) {

    data class QuantityEventJsonV2(
            @SerializedName("catalog") val catalog: CatalogType?,
            @SerializedName("itemId") val itemId: String?,
            @SerializedName("itemParentId") val itemParentId: String?,
            @SerializedName("dateTime") val modificationDate: ZonedDateTime,
            @SerializedName("quantity") val quantityDiff: Int,
            @SerializedName("lastQuantity") val lastQuantity: Int?
    ) : EventJsonV2("QUANTITY")

    data class ProductSubstitutionEventJsonV2(
            @SerializedName("catalog") val catalog: CatalogType?,
            @SerializedName("itemId") val itemId: String?,
            @SerializedName("itemParentId") val itemParentId: String?,
            @SerializedName("dateTime") val modificationDate: ZonedDateTime,
            @SerializedName("accepteSubstitution") val acceptsSubstitution: Boolean?
    ) : EventJsonV2("PRODUCT_SUBSTITUTION")

    data class ProductCommentEventJsonV2(
            @SerializedName("catalog") val catalog: CatalogType?,
            @SerializedName("itemId") val itemId: String?,
            @SerializedName("itemParentId") val itemParentId: String?,
            @SerializedName("dateTime") val modificationDate: ZonedDateTime,
            @SerializedName("comment") val comment: String
    ) : EventJsonV2("COMMENT")

    data class CartSubstitutionEventJsonV2(
            @SerializedName("catalog") val catalog: CatalogType?,
            @SerializedName("dateTime") val modificationDate: ZonedDateTime,
            @SerializedName("accepteSubstitution") val acceptsSubstitution: Boolean?
    ) : EventJsonV2("CART_SUBSTITUTION")
}






