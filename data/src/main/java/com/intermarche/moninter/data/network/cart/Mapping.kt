package com.intermarche.moninter.data.network.cart

import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson.AnimationActionJson
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson.AnimationJson
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson.CartJson
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson.CartSellerJson
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson.DeliveryJson
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson.DeliveryJson.PackageJson
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson.DeliveryJson.PackageJson.PackageItemJson
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson.DeliveryJson.PackageJson.ShippingTypeJson
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson.ValorizationJson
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
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.computePrice
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationAction
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType.SHOP
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType.URL_JACKPOT
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig

const val VALORIZATION_STATUS_SUCCESS = "SUCCESS"

fun ShoppingCartJson.toSynchronizedItems() = SynchronizedItems.FilledSynchronizedItems(
    lastSynchronizedDateTime = lastSynchronizedDate,
    items = emptyList(),
    totalLoyaltyCardBenefit = if (valorization?.loyaltyStatus == VALORIZATION_STATUS_SUCCESS) valorization.totalLoyaltyCardBenefit else null,
    totalDiscount = if (valorization?.discountStatus == VALORIZATION_STATUS_SUCCESS &&
        FeatureFlippingConfig.isAdvantagesCartEnabled()
    ) {
        valorization.totalDiscount
    } else {
        null
    },
    acceptsSubstitution = carts?.firstOrNull { it.cartType == PDV }?.acceptsSubstitution ?: true,
    amount = amount,
    itemsCount = numberItems,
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
    isPresentAlcoholProduct = isPresentAlcoholProduct ?: false,
)

private fun CartJson.toDomain(metadata: ShoppingCartJson.MetaDataJson?): Cart = Cart(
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
    delivery = delivery?.toDomain(this, metadata),
    volume = volume,
)

private fun DeliveryJson.toDomain(
    cartJson: SynchronizeCartResponseJson.ShoppingCartJson.CartJson,
    metadata: ShoppingCartJson.MetaDataJson?,
) = Delivery(
    catalog = catalog,
    timeSlots = timeSlots?.toCheckoutMethods(cartJson, metadata),
    packages = packages?.map { it.toDomain() },
)

private fun PackageJson.toDomain() = Package(
    leadTimeToShip = leadTimeToShip,
    allowedShippingTypes = allowedShippingTypes?.map { it.toDomain() },
    items = items.map { it.toDomain() },
)

fun PackageItemJson.toDomain() = PackageItem(
    id = id,
    catalog = catalog,
    unitPrice = price,
    amount = amount,
    quantity = quantity,
)

private fun ShippingTypeJson.toDomain() = ShippingType(
    type = shippingTypeToEnum(id),
    name = name,
    price = price,
    totalDeliveryTime = null,
)

fun shippingTypeToEnum(id: String?): ShippingTypeEnum? {
    return when (id) {
        ShippingTypeEnum.STD.name -> ShippingTypeEnum.STD
        ShippingTypeEnum.ETG.name -> ShippingTypeEnum.ETG
        ShippingTypeEnum.EXP.name -> ShippingTypeEnum.EXP
        ShippingTypeEnum.PDOM.name -> ShippingTypeEnum.PDOM
        ShippingTypeEnum.RETPDV.name -> ShippingTypeEnum.RETPDV
        else -> null
    }
}

private fun AnimationJson.toDomain() = ShopAnimation(
    title = title ?: "",
    id = id,
    text = text ?: "",
    footerText = footerText,
    order = order,
    isJackpotGame = type == JACKPOT,
    actions = actions?.toDomain()
        ?: emptyList(),
    images = images.toShopAnimationImages(),
)

fun List<AnimationActionJson>.toDomain() = map {
    it.toDomain()
}

private fun AnimationActionJson.toDomain() = ShopAnimationAction(
    text = text ?: "",
    value = value,
    type = toActionEnum(),
)

private fun AnimationActionJson.toActionEnum(): ShopAnimationActionType {
    return when (type) {
        ActionTypeJson.SHOP -> SHOP
        URL -> if (typeActionUrl == null) {
            ShopAnimationActionType.URL
        } else {
            if (typeActionUrl == ActionTypeUrlJson.LANDING_PAGE) ShopAnimationActionType.URL else URL_JACKPOT
        }
    }
}

fun ShoppingCartJson.ItemJson.toItem(seller: CartSeller): Item {
    return product.toProduct().let { domainProduct ->
        Item(
            product = domainProduct,
            quantityIncrementCount = quantity,
            acceptsSubstitution = acceptsSubstitution,
            isSynced = true,
            price = this.amount ?: domainProduct.computePrice(quantity),
            comment = comment,
            seller = seller,
            modificationDate = modificationDate,
        )
    }
}

private fun CartSellerJson.toDomain(isItm: Boolean, cartAmount: Double? = null) =
    if (isItm) {
        CartSeller(
            ITM_SELLER_ID,
            ITM_SELLER_NAME,
            amount = cartAmount,
        )
    } else {
        CartSeller(id = id, name = name, amount = cartAmount)
    }

fun ValorizationJson.toDomain(): Valorization =
    Valorization(
        totalDiscount = if (FeatureFlippingConfig.isAdvantagesCartEnabled()) {
            if (discountStatus == VALORIZATION_STATUS_SUCCESS) totalDiscount else null
        } else {
            null
        },
        totalLoyaltyCardBenefit = if (loyaltyStatus == VALORIZATION_STATUS_SUCCESS) totalLoyaltyCardBenefit else null,
        collectors = collectors?.map { it.toCollector() }
            ?: emptyList(),
    )

fun ShoppingCartJson.ItemLotJson.toDomain(): LotProductItem =
    LotProductItem(quantity = quantity, productId = productId, lotType = typeLot)

fun ShoppingCartJson.MetaDataJson.toCheckoutConflicts(): CheckoutConflicts = CheckoutConflicts(
    invalidAdvantagesProducts = invalid?.invalidAdvantagesProducts?.mapNotNull { it.itemId }
        ?: emptyList(),
    unavailableProducts = invalid?.unavailableProducts?.mapNotNull { it.itemId }
        ?: emptyList(),
    noStockProducts = invalid?.noStockProducts?.mapNotNull { it.itemId }
        ?: emptyList(),
    stockChanged = invalid?.stockChanged?.mapNotNull { it.itemId }
        ?: emptyList(),
    maxVolumeExceeded = invalid?.volumeConflict?.firstOrNull()
        ?.deliveryTypeAuthorizedVolume?.firstOrNull()?.authorizedVolume,
    exceededQuantities = invalid?.exceededQuantities?.map { it.toDomain() } ?: emptyList(),
    servicePromoUnavailable = invalid?.services?.firstOrNull()?.itemsWithUnavailablePromo(),
    unsynchronizedItems = unsynchronized?.unsynchronizedClientItems?.mapNotNull { it.itemId }
        ?: emptyList(),
)

fun ShoppingCartJson.CollectorJson.toCollector(): Collector {
    return Collector(
        collectorId = collectorId,
        collectorLibelle = libelleCollector,
        collectorNumber = vignetteNumber,
        collectorPictoUrl = vignettePicto,
    )
}

fun ShoppingCartJson.InvalidCartItemJson.toDomain(): Item =
    Item(
        product = Product(
            itemId = itemId,
            imageUrl = images?.firstOrNull(),
            imageUrls = images,
            label = label ?: "",
            brand = brand,
            conditioning = conditioning,
            itemParentId = parentItemId,
            quantityIncrement = 1,
            collector = null,
            familyId = null,
            firstQuantityIncrement = 1,
            idProduit = "",
            initialPrice = 0.0,
            isAvailableInStore = false,
            maxQuantityIncrementCount = maximumAllowedQuantity ?: 0,
            pictograms = emptyList(),
            pricePerUnit = 0.0,
            priceUnitLabel = "",
            privateData = null,
            shelveId = null,
            stock = availableStock ?: 0,
            type = null,
            universeId = null,
            volume = 0,
        ),

        quantityIncrementCount = quantity ?: 1,
        acceptsSubstitution = false,
        isSynced = false,
        price = 0.0,
    )

fun ShoppingCartJson.ServiceConflictJson.itemsWithUnavailablePromo(): List<String>? {
    return if (service == "PROMO" && catalog == "PDV") {
        items
    } else {
        null
    }
}
