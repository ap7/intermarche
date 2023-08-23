package com.intermarche.moninter.data.network.cart

import com.intermarche.moninter.data.network.cart.newcart.EventJson
import com.intermarche.moninter.domain.cart.CartEvent
import com.intermarche.moninter.domain.cart.CartEventType
import org.threeten.bp.ZonedDateTime

fun CartEvent.toJson(minimumEventDate: ZonedDateTime?): EventJson {
    val eventDate = when {
        minimumEventDate == null -> date
        minimumEventDate > date -> minimumEventDate
        else -> date
    }

    return when (type) {
        CartEventType.QUANTITY -> EventJson.QuantityEventJson(
            catalog = catalog,
            itemId = itemId,
            itemParentId = itemParentId,
            modificationDate = eventDate,
            quantityDiff = quantityDiff,
            lastQuantity = lastQuantity,
            trackingCode = comment.takeIf { it.isNotBlank() },
            sponsorshipTag = sponsorshipTag,
        )

        CartEventType.SUBSTITUTION -> EventJson.ProductSubstitutionEventJson(
            catalog = catalog,
            itemId = itemId,
            itemParentId = itemParentId,
            acceptsSubstitution = acceptsSubstitution,
            modificationDate = eventDate,
        )

        CartEventType.COMMENT -> EventJson.ProductCommentEventJson(
            catalog = catalog,
            itemId = itemId,
            itemParentId = itemParentId,
            modificationDate = eventDate,
            comment = this.comment,
        )

        // Should not happen we do not have this events with V2
        CartEventType.QUANTITY_MKP -> throw IllegalStateException(
            "QUANTITY_MKP events should not exist with cart V2 !",
        )

        CartEventType.CART_SUBSTITUTION -> EventJson.CartSubstitutionEventJson(
            catalog = catalog,
            modificationDate = eventDate,
            acceptsSubstitution = acceptsSubstitution,
        )
    }
}
