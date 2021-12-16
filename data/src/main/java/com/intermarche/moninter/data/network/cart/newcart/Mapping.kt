package com.intermarche.moninter.data.network.cart.newcart

import com.intermarche.moninter.data.network.cart.VALORIZATION_STATUS_SUCCESS
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2.AnimationActionJson
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2.AnimationJson
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2.CartJson
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2.CartSellerJson
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2.DeliveryJson
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2.DeliveryJson.PackageJson
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2.DeliveryJson.PackageJson.PackageItemJson
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2.DeliveryJson.PackageJson.ShippingTypeJson
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2.ValorizationJson
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.data.network.shopAnimations.ActionTypeJson
import com.intermarche.moninter.data.network.shopAnimations.ActionTypeJson.URL
import com.intermarche.moninter.data.network.shopAnimations.ActionTypeUrlJson
import com.intermarche.moninter.data.network.shopAnimations.AnimationTypeJson.JACKPOT
import com.intermarche.moninter.data.network.shopAnimations.toShopAnimationImages
import com.intermarche.moninter.data.network.store.delivery.toCheckoutMethods
import com.intermarche.moninter.data.network.store.delivery.toPaymentType
import com.intermarche.moninter.domain.cart.ShippingTypeEnum
import com.intermarche.moninter.domain.cart.ShoppingCart.Collector
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SynchronizedItems.Cart
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType.PDV
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package.PackageItem
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package.ShippingType
import com.intermarche.moninter.domain.cart.SynchronizedItems.LotProductItem
import com.intermarche.moninter.domain.cart.SynchronizedItems.Valorization
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.ITM_SELLER_NAME
import com.intermarche.moninter.domain.product.computePrice
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationAction
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType.SHOP
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType.URL_JACKPOT
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig

fun ShoppingCartJsonV2.toSynchronizedItems() = SynchronizedItems.FilledSynchronizedItems(
        lastSynchronizedDateTime = lastSynchronizedDate,
        items = emptyList(),
        totalLoyaltyCardBenefit = if (valorization?.loyaltyStatus == VALORIZATION_STATUS_SUCCESS) valorization.totalLoyaltyCardBenefit else null,
        totalDiscount = if (valorization?.discountStatus == VALORIZATION_STATUS_SUCCESS) valorization.totalDiscount else null,
        acceptsSubstitution = carts?.firstOrNull { it.cartType == PDV }?.acceptsSubstitution ?: true,
        amount = amount,
        conflict = metaData?.toCheckoutConflicts(),
        animations = animations?.map { it.toDomain() },
        collectors = valorization?.collectors?.map {
            it.toCollector()
        } ?: emptyList(),
        cartId = globalCartId,
        detailPaniers = null,
        lotProductsList = carts?.firstOrNull { it.cartType == PDV }?.lotProductsList?.map { it.toDomain() }
                ?: emptyList(),
        carts = carts?.map { it.toDomain(metaData) },
        defaultPayments = defaultPayments?.map {
            it.paymentType.toPaymentType()
        },
        isPresentAlcoholProduct = isPresentAlcoholProduct ?: false
)

private fun CartJson.toDomain(metadata: ShoppingCartJsonV2.MetaDataJson?): Cart = Cart(
        cartId = cartId,
        lotProductsList = lotProductsList?.map { it.toDomain() } ?: emptyList(),
        animations = animations?.map { it.toDomain() },
        valorization = valorization?.toDomain(),
        items = products.map { it.toItem(seller.toDomain(cartType == PDV, amount)) },
        acceptsSubstitution = acceptsSubstitution,
        cartType = cartType,
        amount = amount,
        numberItems = numberItems,
        seller = seller.toDomain(cartType == PDV, cartAmount = amount),
        conflict = metaData?.toCheckoutConflicts(),
        delivery = delivery?.toDomain(metadata)
)

private fun DeliveryJson.toDomain(metadata: ShoppingCartJsonV2.MetaDataJson?) = Delivery(
        catalog = catalog,
        timeSlots = timeSlots?.toCheckoutMethods(metadata),
        packages = packages?.map { it.toDomain() })

private fun PackageJson.toDomain() = Package(leadTimeToShip = leadTimeToShip,
                                             allowedShippingTypes = allowedShippingTypes?.map { it.toDomain() },
                                             items = items.map { it.toDomain() })

private fun PackageItemJson.toDomain() = PackageItem(id = id,
                                                     catalog = catalog,
                                                     unitPrice = price,
                                                     amount = amount,
                                                     quantity = quantity)

private fun ShippingTypeJson.toDomain() = ShippingType(type = shippingTypeToEnum(id),
                                                       name = name,
                                                       price = price,
                                                       totalDeliveryTime = if (FeatureFlippingConfig.isDeliveryTimeEnabled()) totalDeliveryTime else null)

fun shippingTypeToEnum(id: String): ShippingTypeEnum? {
    return when (id) {
        ShippingTypeEnum.STD.name -> ShippingTypeEnum.STD
        ShippingTypeEnum.ETG.name -> ShippingTypeEnum.ETG
        ShippingTypeEnum.EXP.name -> ShippingTypeEnum.EXP
        ShippingTypeEnum.PDOM.name -> ShippingTypeEnum.PDOM
        ShippingTypeEnum.RETPDV.name -> ShippingTypeEnum.RETPDV
        else -> null
    }
}

private fun AnimationJson.toDomain() = ShopAnimation(title = title ?: "",
                                                     id = id,
                                                     text = text ?: "",
                                                     footerText = footerText,
                                                     order = order,
                                                     isJackpotGame = type == JACKPOT,
                                                     actions = actions?.toDomain()
                                                             ?: emptyList(),
                                                     images = images.toShopAnimationImages())

private fun List<AnimationActionJson>.toDomain() = map {
    it.toDomain()
}

private fun AnimationActionJson.toDomain() = ShopAnimationAction(text = text ?: "",
                                                                 value = value,
                                                                 type = toActionEnum())

private fun AnimationActionJson.toActionEnum(): ShopAnimationActionType {
    return when (type) {
        ActionTypeJson.SHOP -> SHOP
        URL -> if (typeActionUrl == null) ShopAnimationActionType.URL else {
            if (typeActionUrl == ActionTypeUrlJson.LANDING_PAGE) ShopAnimationActionType.URL else URL_JACKPOT
        }
    }
}

private fun ShoppingCartJsonV2.ItemJson.toItem(seller: CartSeller): Item {
    return product.toProduct().let { domainProduct ->
        Item(
                product = domainProduct,
                quantityIncrementCount = quantity,
                acceptsSubstitution = acceptsSubstitution,
                isSynced = true,
                price = this.amount ?: domainProduct.computePrice(quantity),
                comment = comment,
                seller = seller
        )
    }
}

private fun CartSellerJson.toDomain(isItm: Boolean, cartAmount: Double? = null) = if (isItm) CartSeller(ITM_SELLER_ID, ITM_SELLER_NAME, amount = cartAmount) else CartSeller(id = id, name = name, amount = cartAmount)

fun ValorizationJson.toDomain(): Valorization = Valorization(totalDiscount = if (discountStatus == VALORIZATION_STATUS_SUCCESS) totalDiscount else null,
                                                             totalLoyaltyCardBenefit = if (loyaltyStatus == VALORIZATION_STATUS_SUCCESS) totalLoyaltyCardBenefit else null,
                                                             collectors = collectors?.map { it.toCollector() }
                                                                     ?: emptyList())

private fun ShoppingCartJsonV2.ItemLotJson.toDomain(): LotProductItem = LotProductItem(quantity = quantity, productId = productId, lotType = typeLot)


fun ShoppingCartJsonV2.MetaDataJson.toCheckoutConflicts(): CheckoutConflicts = CheckoutConflicts(invalidAdvantagesProducts = invalid?.invalidAdvantagesProducts?.mapNotNull { it.itemId }
        ?: emptyList(),
                                                                                                 unavailableProducts = invalid?.unavailableProducts?.mapNotNull { it.itemId }
                                                                                                         ?: emptyList(),
                                                                                                 noStockProducts = invalid?.noStockProducts?.mapNotNull { it.itemId }
                                                                                                         ?: emptyList(),
                                                                                                 stockChanged = invalid?.stockChanged?.mapNotNull { it.itemId }
                                                                                                         ?: emptyList(),
                                                                                                 unsynchronizedItems = unsynchronized?.unsynchronizedClientItems?.mapNotNull { it.itemId }
                                                                                                         ?: emptyList(),
                                                                                                 maxVolumeExceeded = invalid?.volumeConflict?.firstOrNull()?.deliveryTypeAuthorizedVolume?.firstOrNull()?.authorizedVolume)

private fun ShoppingCartJsonV2.CollectorJson.toCollector(): Collector {
    return Collector(collectorId = collectorId, collectorLibelle = libelleCollector, collectorNumber = vignetteNumber, collectorPictoUrl = vignettePicto)
}
