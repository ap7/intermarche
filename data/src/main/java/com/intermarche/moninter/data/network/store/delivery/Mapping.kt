package com.intermarche.moninter.data.network.store.delivery

import androidx.annotation.Keep
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson
import com.intermarche.moninter.data.network.cart.toDomain
import com.intermarche.moninter.data.network.cart.toItem
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.data.network.shopAnimations.toShopAnimation
import com.intermarche.moninter.data.network.store.delivery.DeliveryMethodJson.DeliveryCostJson
import com.intermarche.moninter.data.network.store.delivery.DeliveryMethodJson.RayonJson
import com.intermarche.moninter.data.network.store.delivery.DeliveryMethodJson.StatusRayonJson
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.ITM_SELLER_NAME
import com.intermarche.moninter.domain.product.computePrice
import com.intermarche.moninter.domain.store.CityEligibility
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE24
import com.intermarche.moninter.domain.store.Store.AccessMode.PICKUP
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.DeliveryCost
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.RayonTimeSlot
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProviderMetaData
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.delivery.DeliveryType
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

fun StoreDeliveryJson.toCheckoutMethods(
    cartJson: SynchronizeCartResponseJson.ShoppingCartJson.CartJson? = null,
    metadata: SynchronizeCartResponseJson.ShoppingCartJson.MetaDataJson? = null,
): DeliveryMethods {
    val seller = SynchronizedItems.CartSeller(
        id = cartJson?.seller?.id ?: ITM_SELLER_ID,
        name = cartJson?.seller?.name ?: ITM_SELLER_NAME,
        amount = cartJson?.amount,
    )
    return DeliveryMethods(
        isLoyaltyActive = isLoyaltyActive ?: false,
        isDiscountActive = isDiscountActive ?: false,
        deliveryMethods = mutableMapOf<AccessMode, DeliveryMethod>().apply {
            shipping?.let { put(SHIPPING, it.toDeliveryMethod(SHIPPING, metadata)) }
            drive?.let { put(DRIVE, it.toDeliveryMethod(DRIVE, metadata)) }
            drive24?.let { put(DRIVE24, it.toDeliveryMethod(DRIVE24, metadata)) }
            pickup?.let { put(PICKUP, it.toDeliveryMethod(PICKUP, metadata)) }
        }.toMap(),
        shoppingCart = metaData?.invalid?.shoppingCartJson?.toSynchronizedItems(),
        cart = SynchronizedItems.Cart(
            cartId = null,
            lotProductsList = emptyList(),
            animations = emptyList(),
            valorization = cartJson?.valorization?.toDomain(),
            items = cartJson?.products?.map { it.toItem(seller) } ?: emptyList(),
            acceptsSubstitution = true,
            cartType = SynchronizedItems.CartType.PDV,
            amount = cartJson?.amount ?: 0.0,
            numberItems = cartJson?.numberItems ?: 0,
            seller = SynchronizedItems.CartSeller(
                id = ITM_SELLER_ID,
                name = ITM_SELLER_NAME,
                amount = cartJson?.amount ?: 0.0,
            ),
            conflict = null,
            delivery = null,
            volume = 0.0,
        ),
        conflict = metaData?.invalid?.shoppingCartJson?.metaData?.invalid?.toCheckoutConflicts(),
    )
}

internal fun DeliveryMethodJson.toDeliveryMethod(
    accessMode: AccessMode,
    metadata: SynchronizeCartResponseJson.ShoppingCartJson.MetaDataJson?,
): DeliveryMethod {
    val locationExtraCostAmount = locationExtraCostAmount ?: 0.0
    val hasPositiveLocationExtraCost =
        hasLocationExtraCost ?: false && locationExtraCostAmount > 0.0

    val volumeExtraCostAmount = volumeExtraCostAmount ?: 0.0
    val hasPositiveVolumeExtraCost = hasVolumeExtraCost ?: false && volumeExtraCostAmount > 0.0

    return DeliveryMethod(
        accessMode = accessMode,
        // deliveryType should be null only when serviceStatus is unavailable.
        deliveryType = deliveryType ?: DeliveryType.DRIVELIGHT,
        serviceStatus = serviceStatus.toServiceStatus(),
        volumeFees = volumeFees ?: 0.0,
        locationFees = locationFees ?: 0.0,
        minAmount = minAmount,
        maxVolume = null,
        firstDeliveryMsg = firstDeliveryMsg,
        smallCartThreshold = smallCartThreshold ?: 0,
        bigCartThreshold = bigCartThreshold ?: 0,
        smallCartNormalPricing = smallCartNormalPricing ?: 0.0,
        normalCartNormalPricing = normalCartNormalPricing ?: 0.0,
        bigCartNormalPricing = bigCartNormalPricing ?: 0.0,
        smallCartIncreasedPricing = smallCartIncreasedPricing ?: 0.0,
        normalCartIncreasedPricing = normalCartIncreasedPricing ?: 0.0,
        bigCartIncreasedPricing = bigCartIncreasedPricing ?: 0.0,
        smallCartPromoPricing = smallCartPromoPricing ?: 0.0,
        normalCartPromoPricing = normalCartPromoPricing ?: 0.0,
        bigCartPromoPricing = bigCartPromoPricing ?: 0.0,
        hasLocationExtraCost = hasPositiveLocationExtraCost,
        locationExtraCostAmount = locationExtraCostAmount,
        floorType = floorType ?: 0,
        hasVolumeExtraCost = hasPositiveVolumeExtraCost,
        volumeExtraCostAmount = volumeExtraCostAmount,
        volumeExtraCost = volumeExtraCost ?: 1,
        daysList = daysList?.map { it.toDay() } ?: listOf(),
        days = emptyList(),
        paymentsList = paymentsList?.toPaymentOptions() ?: listOf(),
        exceptionalPayments = exceptionalPaymentTypes?.toPaymentOptions(true),
        hasMobileParking = hasMobileParking ?: false,
        isMovingForThePlanet = isMovingForThePlanet ?: false,
        serviceProvidersMetaData = serviceProviderMetaDataJson?.map {
            ServiceProviderMetaData(
                idServiceProvider = it.idServiceProvider,
                description = it.description,
                image = it.image,
                label = it.label,
                partnerType = it.partnerType,
            )
        },
        error = metadata.toDeliveryMethodError(accessMode),
        pickupAddress = null,
        shippingAddress = null,
    )
}

internal fun SynchronizeCartResponseJson.ShoppingCartJson.MetaDataJson?.toDeliveryMethodError(
    accessMode: AccessMode,
): DeliveryMethod.Error? {
    return this?.invalid?.volumeConflict?.firstOrNull()?.deliveryTypeAuthorizedVolume
        ?.find { it.deliveryType?.toAccessMode() == accessMode }
        ?.authorizedVolume?.let {
            DeliveryMethod.Error.VolumeConflict(it)
        }

        ?: this?.invalid?.deliveryMethods
            ?.firstOrNull {
                when (it.deliveryMethod) {
                    "DRIVE" -> DRIVE == accessMode
                    "DRIVE_24" -> DRIVE24 == accessMode
                    "STORE_PICK_UP" -> PICKUP == accessMode
                    "HOME_DELIVERY",
                    "MKP_DELIVERY",
                    -> SHIPPING == accessMode
                    else -> false
                }
            }?.authorizedPaymentTypes?.let {
                DeliveryMethod.Error.AuthorizedPaymentTypes(it.map { it.toPaymentType() })
            }
}

internal fun DeliveryMethodJson.DayJson.toDay(): DeliveryMethod.Day {
    val date = LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE)
    return DeliveryMethod.Day(
        date = date,
        timeSlots = timeSlots?.map { it.toTimeSlot(date) } ?: listOf(),
    )
}

internal fun List<DeliveryMethodJson.PaymentOptionJson>.toPaymentOptions(
    exceptional: Boolean = false,
): List<DeliveryMethod.PaymentOption> {
    return this.groupBy { it.type }.entries.map { (typeString, jsons) ->
        DeliveryMethod.PaymentOption(
            type = typeString.toPaymentType(),
            methods = jsons.map { it.paymentMethod.toPaymentMethod() },
            isExceptional = exceptional,
            acceptedPaymentCards = jsons.firstOrNull {
                it.paymentMethod.toPaymentMethod() == DeliveryMethod.PaymentOption.Method.CARD
            }?.paymentCardsList?.map { it.toPaymentCard() },
        )
    }
}

private var timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

internal fun RayonJson.toRayonTimeSlot(): RayonTimeSlot {
    return RayonTimeSlot(
        id = id,
        labelRayon = labelRayon,
        productsIds = productsIds,
        open = status == StatusRayonJson.OUVERT.toString(),
    )
}

internal fun DeliveryMethodJson.TimeSlotJson.toTimeSlot(date: LocalDate): DeliveryMethod.TimeSlot {
    var startSlot = start
    var endSlot = end
    var slotStatus = status.toSlotStatus()
    if (start == null || end == null) {
        startSlot = "00:00"
        endSlot = "00:00"
        slotStatus = DeliveryMethod.TimeSlot.Status.UNAVAILABLE
    }
    return DeliveryMethod.TimeSlot(
        start = ZonedDateTime.of(date, LocalTime.parse(startSlot, timeFormatter), ZONE_ID_PARIS),
        end = ZonedDateTime.of(date, LocalTime.parse(endSlot, timeFormatter), ZONE_ID_PARIS),
        id = id,
        fees = fees ?: 0.0,
        minFees = feesMin,
        serviceProviders = serviceProviderJson?.map { it.toServiceProvider() } ?: emptyList(),
        type = type.toSlotType(),
        status = slotStatus,
        freeShipping = freeShipping ?: false,
        rayonTimeSlots = rayonJson?.map { it.toRayonTimeSlot() } ?: emptyList(),
    )
}

internal fun DeliveryMethodJson.ServiceProviderJson.toServiceProvider() =
    DeliveryMethod.ServiceProvider(
        id,
        feesMin,
        privateData,
        deliveryCost?.toDeliveryCost() ?: DeliveryCost(0.0, 0.0, 0.0, 0.0),
    )

internal fun DeliveryCostJson.toDeliveryCost() =
    DeliveryCost(locationFees ?: 0.0, volumeFees ?: 0.0, totalCost ?: 0.0, cost ?: 0.0)

internal fun NextTimeSlotJson.toNextTimeSlot(): NextTimeSlot {
    val date = LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE)
    return NextTimeSlot(
        timeSlot = timeSlots.toTimeSlot(date),
        accessMode = deliveryType?.toAccessMode() ?: DRIVE,
        firstOrderFreeDelivery = firstOrderFreeDelivery ?: false,
        freeDeliveryThresholdAmount = freeDeliveryThresholdAmount,
        existExtraCost = existExtraCost ?: true,
        existIncreasedPricing = existIncreasedPricing ?: true,
    )
}

internal fun String?.toServiceStatus(): DeliveryMethod.ServiceStatus = when (this) {
    "ACTIF" -> DeliveryMethod.ServiceStatus.ACTIVE
    "TEMPORAIREMENT_INDISPO" -> DeliveryMethod.ServiceStatus.TEMPORARILY_UNAVAILABLE
    "NON_DESSERVI" -> DeliveryMethod.ServiceStatus.IS_NOT_SERVED
    else -> DeliveryMethod.ServiceStatus.TEMPORARILY_UNAVAILABLE
}

internal fun String?.toSlotStatus(): DeliveryMethod.TimeSlot.Status = when (this) {
    "DISPONIBLE" -> DeliveryMethod.TimeSlot.Status.AVAILABLE
    "INDISPONIBLE" -> DeliveryMethod.TimeSlot.Status.UNAVAILABLE
    "COMPLET" -> DeliveryMethod.TimeSlot.Status.FULL
    "FERIE" -> DeliveryMethod.TimeSlot.Status.HOLIDAY
    else -> DeliveryMethod.TimeSlot.Status.UNAVAILABLE
}

internal fun String?.toSlotType(): DeliveryMethod.TimeSlot.PeriodType = when (this) {
    "NORMALE" -> DeliveryMethod.TimeSlot.PeriodType.NORMAL
    "MAJOREE" -> DeliveryMethod.TimeSlot.PeriodType.INCREASED
    "PROMO" -> DeliveryMethod.TimeSlot.PeriodType.PROMO
    else -> DeliveryMethod.TimeSlot.PeriodType.NORMAL
}

internal fun String?.toPaymentType(): DeliveryMethod.PaymentOption.Type = when (this) {
    "BORNE" -> DeliveryMethod.PaymentOption.Type.TERMINAL
    "EN_LIGNE" -> DeliveryMethod.PaymentOption.Type.ONLINE
    "RECEPTION" -> DeliveryMethod.PaymentOption.Type.PICKUP
    "LIVRAISON" -> DeliveryMethod.PaymentOption.Type.DELIVERY
    else -> DeliveryMethod.PaymentOption.Type.ONLINE
}

internal fun String?.toPaymentMethod(): DeliveryMethod.PaymentOption.Method = when (this) {
    "CB" -> DeliveryMethod.PaymentOption.Method.CARD
    "CHEQUE" -> DeliveryMethod.PaymentOption.Method.CHECK
    "PAYPAL" -> DeliveryMethod.PaymentOption.Method.PAYPAL
    else -> DeliveryMethod.PaymentOption.Method.CARD
}

typealias CreditCardName = String
internal fun CreditCardName?.toPaymentCard(): DeliveryMethod.PaymentOption.PaymentCard = when (this) {
    "CB" -> DeliveryMethod.PaymentOption.PaymentCard.CB
    "VISA" -> DeliveryMethod.PaymentOption.PaymentCard.VISA
    "EUROCARD_MASTERCARD" -> DeliveryMethod.PaymentOption.PaymentCard.MASTERCARD
    "AMEX" -> DeliveryMethod.PaymentOption.PaymentCard.AMEX
    "E_CARD" -> DeliveryMethod.PaymentOption.PaymentCard.ELECTRON
    else -> DeliveryMethod.PaymentOption.PaymentCard.CB
}

internal fun ZonedDateTime.toJson(): String = format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)

// TODO test substitution
// SynchronizedItems
internal fun StoreDeliveryJson.ShoppingCartJson.toSynchronizedItems() =
    SynchronizedItems.FilledSynchronizedItems(
        lastSynchronizedDateTime = lastSynchronizedDate,
        items = products.map { it.toItem() },
        totalLoyaltyCardBenefit = if (valorization?.totalLoyaltyCardBenefitStatus == VALORIZATION_STATUS_SUCCESS) {
            valorization.totalLoyaltyCardBenefit
        } else {
            null
        },
        totalDiscount =
        if (
            FeatureFlippingConfig.isAdvantagesCartEnabled() &&
            valorization?.totalDiscountStatus == VALORIZATION_STATUS_SUCCESS
        ) {
            valorization.totalDiscount
        } else {
            null
        },
        acceptsSubstitution = acceptsSubstitution ?: true,
        amount = detailPaniers?.pdvCartJson?.montantTotalPanier ?: totalPrice ?: 0.0,
        itemsCount = products.size,
        conflict = metaData?.invalid?.toCheckoutConflicts(),
        animations = animations?.map { it.toShopAnimation() },
        collectors = valorization?.collectors?.map {
            it.toCollector()
        } ?: emptyList(),
        cartId = this.cartId,
        detailPaniers = detailPaniers?.toDomain(),
        lotProductsList = lotProductsList?.map {
            it.toDomain()
        } ?: emptyList(),
        isPresentAlcoholProduct = isPresentAlcoholProduct ?: false,
    )

private fun StoreDeliveryJson.ShoppingCartJson.ItemLotJson.toDomain(): SynchronizedItems.LotProductItem =
    SynchronizedItems.LotProductItem(quantity = quantity, productId = productId, lotType = typeLot)

private fun StoreDeliveryJson.ShoppingCartJson.DetailsPaniersJson.toDomain(): SynchronizedItems.DetailsPaniers =
    SynchronizedItems.DetailsPaniers(
        markertPlaceCart = markertPlaceCart?.toDomain(),
        pdvCar = pdvCartJson?.toDomain(),
    )

private fun StoreDeliveryJson.ShoppingCartJson.CartInfoJson.toDomain(): SynchronizedItems.CartInfo =
    SynchronizedItems.CartInfo(
        montantTotalPanier,
        nombreArticles,
        valorisation = valorisation?.toDomain(),
    )

private fun StoreDeliveryJson.ShoppingCartJson.CartValorizationJson.toDomain(): SynchronizedItems.CartValorization =
    SynchronizedItems.CartValorization(
        collectors = collectors?.map {
            it.toCollector()
        },
        montantTotalBRI = montantTotalBRI,
        montantTotalFID = montantTotalFID,
        statutCalculBRI = statutCalculBRI,
        statutCalculCollectors = statutCalculCollectors,
        statutCalculFID = statutCalculFID,
    )

private fun StoreDeliveryJson.ShoppingCartJson.ItemJson.toItem(): ShoppingCart.Item {
    return product.toProduct().let { domainProduct ->
        ShoppingCart.Item(
            product = domainProduct,
            quantityIncrementCount = quantity,
            acceptsSubstitution = acceptsSubstitution,
            isSynced = true,
            price = this.price ?: domainProduct.computePrice(quantity),
            comment = comment,
        )
    }
}

private fun StoreDeliveryJson.ShoppingCartJson.CollectorJson.toCollector(): ShoppingCart.Collector {
    return ShoppingCart.Collector(
        collectorId = collectorId,
        collectorLibelle = libelleCollector,
        collectorNumber = vignetteNumber,
        collectorPictoUrl = vignettePicto,
    )
}

internal fun StoreDeliveryJson.ShoppingCartJson.CheckoutConflictsJson.toCheckoutConflicts(): CheckoutConflicts =
    CheckoutConflicts(
        invalidAdvantagesProducts = invalidAdvantagesProducts,
        unavailableProducts = unavailableProducts,
        noStockProducts = noStockProducts,
        stockChanged = stockChanged,
    )

internal fun PdvAddressesEligibilityJson.toDomain() = CityEligibility(id = id, isEligible = isEligible)

@Keep
const val VALORIZATION_STATUS_SUCCESS = "SUCCESS"
