package com.intermarche.moninter.domain.cart

import org.threeten.bp.ZonedDateTime

data class CartEvent(
        val id: Long,
        val productId: String,
        val productPrivateData: String?,
        val quantityDiff: Int,
        val needsValorization: Boolean,
        val acceptsSubstitution: Boolean,
        val date: ZonedDateTime,
        val type: CartEventType,
        val comment: String
)

enum class CartEventType {
    QUANTITY, CLEAR, SUBSTITUTION, CART_SUBSTITUTION, COMMENT
}