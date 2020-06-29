package com.intermarche.moninter.data.network.cart

import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson.ShoppingCartJson.CartInfoJson
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson.ShoppingCartJson.CartValorizationJson
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson.ShoppingCartJson.CheckoutConflictsJson
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson.ShoppingCartJson.CollectorJson
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson.ShoppingCartJson.DetailsPaniersJson
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson.ShoppingCartJson.ItemJson
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson.ShoppingCartJson.ItemLotJson
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.data.network.shopAnimations.toShopAnimation
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Collector
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartInfo
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartValorization
import com.intermarche.moninter.domain.cart.SynchronizedItems.DetailsPaniers
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.cart.SynchronizedItems.LotProductItem
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.product.GoodDealBenefit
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
                products = items.filter {
                    it.product.marketPlace == null
                }.map { it.toJson() }
        )
    }
}

// Item
internal fun ShoppingCart.Item.toJson() = LastSynchronizedShoppingCartJson.ItemJson(
        product.toJson(),
        quantityIncrementCount,
        comment ?: "",
        acceptsSubstitution = acceptsSubstitution
)

// Product
internal fun Product.toJson() = LastSynchronizedShoppingCartJson.ItemJson.ProductJson(
        idProduit,
        privateData = privateData,
        offers = offers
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
        amount = detailPaniers?.pdvCartJson?.montantTotalPanier ?: totalPrice ?: 0.0,
        conflict = metaData?.invalid?.toCheckoutConflicts(),
        animations = animations?.map { it.toShopAnimation() },
        collectors = valorization?.collectors?.map {
            it.toCollector()
        } ?: emptyList(),
        cartId = this.cartId,
        detailPaniers = detailPaniers?.toDomain(),
        lotProductsList = lotProductsList?.map {
            it.toDomain()
        } ?: emptyList())

private fun ItemLotJson.toDomain(): LotProductItem = LotProductItem(quantity = quantity, productId = productId, lotType = typeLot)


private fun DetailsPaniersJson.toDomain(): DetailsPaniers = DetailsPaniers(markertPlaceCart = markertPlaceCart?.toDomain(), pdvCar = pdvCartJson?.toDomain())

private fun CartInfoJson.toDomain(): CartInfo = CartInfo(montantTotalPanier, nombreArticles, valorisation = valorisation?.toDomain())

private fun CartValorizationJson.toDomain(): CartValorization = CartValorization(collectors = collectors?.map {
    it.toCollector()
}, montantTotalBRI = montantTotalBRI, montantTotalFID = montantTotalFID, statutCalculBRI = statutCalculBRI, statutCalculCollectors = statutCalculCollectors, statutCalculFID = statutCalculFID)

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


internal fun CheckoutConflictsJson.toCheckoutConflicts(): CheckoutConflicts = CheckoutConflicts(invalidAdvantagesProducts = invalidAdvantagesProducts.toJavaArrayList(),
                                                                                                unavailableProducts = unavailableProducts.toJavaArrayList(),
                                                                                                noStockProducts = noStockProducts.toJavaArrayList(),
                                                                                                stockChanged = stockChanged.toJavaArrayList())

private const val VALORIZATION_STATUS_SUCCESS = "SUCCESS"
