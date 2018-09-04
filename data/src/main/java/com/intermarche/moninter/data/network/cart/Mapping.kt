package com.intermarche.moninter.data.network.cart

import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository.Event
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.utils.defaultZone
import com.intermarche.moninter.utils.format
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

// Event
internal fun Event.toJson() = EventJson(
        productId = productId,
        privateData = productPrivateData,
        modificationDate = date.toJson(),
        quantityDiff = (this as? Event.CartEvent)?.quantityDiff,
        acceptsSubstitution = (this as? Event.SubstitutionEvent)?.acceptsSubstitution)

// Cart Items
internal fun ShoppingCartSyncer.SynchronizedItems.toJson(zoneId: ZoneId = defaultZone) = when (this) {
    is ShoppingCartSyncer.SynchronizedItems.Empty -> null
    is FilledSynchronizedItems -> {
        LastSynchronizedShoppingCartJson(
                lastSynchronizedDate = lastSynchronizedDateTime.toJson(zoneId),
                products = items.map { it.toJson() }
        )
    }
}

// Item
internal fun ShoppingCart.Item.toJson() = LastSynchronizedShoppingCartJson.ItemJson(
        product.toJson(),
        quantityIncrementCount,
        acceptsSubstitution
)

// Product
internal fun Product.toJson() = LastSynchronizedShoppingCartJson.ItemJson.ProductJson(
        ean13,
        privateData
)

internal fun LocalDateTime.toJson(zoneId: ZoneId = defaultZone): String = format(DateTimeFormatter.ISO_OFFSET_DATE_TIME,
                                                                                 zoneId)

//TODO test substitution
// SynchronizedItems
internal fun ShoppingCartSynchronizeResponseJson.ShoppingCartJson.toSynchronizedItems() = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(
        lastSynchronizedDateTime = ZonedDateTime.parse(lastSynchronizedDate).toLocalDateTime(),
        items = products.map { ShoppingCart.Item.create(it.product.toProduct(), it.quantity, it.acceptsSubstitution) },
        totalLoyaltyCardBenefit = if (valorization?.totalLoyaltyCardBenefitStatus == VALORIZATION_STATUS_SUCCESS) valorization.totalLoyaltyCardBenefit else null,
        totalDiscount = if (valorization?.totalDiscountStatus == VALORIZATION_STATUS_SUCCESS) valorization.totalDiscount else null,
        acceptsSubstitution = acceptsSubstitution)

private const val VALORIZATION_STATUS_SUCCESS = "SUCCESS"
