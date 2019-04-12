package com.intermarche.moninter.data.network.cart

import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson.ShoppingCartJson.CheckoutConflictsJson
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson.ShoppingCartJson.CollectorJson
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson.ShoppingCartJson.ItemJson
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.data.network.shopAnimations.toShopAnimation
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Collector
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.computePrice
import com.intermarche.moninter.utils.toJavaArrayList
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter


// Cart Items
internal fun SynchronizedItems.toJson() = when (this) {
    is SynchronizedItems.Empty -> null
    is FilledSynchronizedItems -> {
        LastSynchronizedShoppingCartJson(
                lastSynchronizedDate = lastSynchronizedDateTime,
                products = items.map { it.toJson() }
        )
    }
}

// Item
internal fun ShoppingCart.Item.toJson() = LastSynchronizedShoppingCartJson.ItemJson(
        product.toJson(),
        quantityIncrementCount,
        comment ?: "",
        acceptsSubstitution
)

// Product
internal fun Product.toJson() = LastSynchronizedShoppingCartJson.ItemJson.ProductJson(
        ean13,
        privateData
)

internal fun ZonedDateTime.toJson(): String = format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)

//TODO test substitution
// SynchronizedItems
internal fun ShoppingCartSynchronizeResponseJson.ShoppingCartJson.toSynchronizedItems() = SynchronizedItems.FilledSynchronizedItems(
        lastSynchronizedDateTime = lastSynchronizedDate,
        items = products.map { it.toItem() }.toJavaArrayList(),
        totalLoyaltyCardBenefit = if (valorization?.totalLoyaltyCardBenefitStatus == VALORIZATION_STATUS_SUCCESS) valorization.totalLoyaltyCardBenefit else null,
        totalDiscount = if (valorization?.totalDiscountStatus == VALORIZATION_STATUS_SUCCESS) valorization.totalDiscount else null,
        acceptsSubstitution = acceptsSubstitution ?: true,
        amount = totalPrice ?: 0.0,
        invalid = metaData?.invalid?.toCheckoutConflicts() ?: CheckoutConflicts(ArrayList(), ArrayList(),ArrayList()),
        animations = animations?.map { it.toShopAnimation() },
        collectors = valorization?.collectors?.map {
            it.toCollector()
        } ?: emptyList())

private fun ItemJson.toItem(): Item {
    return product.toProduct().let { domainProduct ->
        Item(
                product = domainProduct,
                quantityIncrementCount = quantity,
                acceptsSubstitution = acceptsSubstitution,
                isSynced = true,
                price = this.price ?: domainProduct.computePrice(quantity),
                comment = comment
        )
    }
}

private fun CollectorJson.toCollector(): Collector {
    return Collector(collectorId = collectorId, collectorLibelle = libelleCollector, collectorNumber = vignetteNumber, collectorPictoUrl = vignettePicto)
}


private fun CheckoutConflictsJson.toCheckoutConflicts(): CheckoutConflicts = CheckoutConflicts(invalidAdvantagesProducts = invalidAdvantagesProducts.toJavaArrayList(),
                                                                                               unavailableProducts = unavailableProducts.toJavaArrayList(),
                                                                                               noStockProducts = noStockProducts.toJavaArrayList())

private const val VALORIZATION_STATUS_SUCCESS = "SUCCESS"
