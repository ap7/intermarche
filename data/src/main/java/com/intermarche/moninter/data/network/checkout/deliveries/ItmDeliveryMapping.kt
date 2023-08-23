package com.intermarche.moninter.data.network.checkout.deliveries

import com.intermarche.moninter.data.network.cart.toDomain
import com.intermarche.moninter.data.network.cart.toItem
import com.intermarche.moninter.data.network.store.delivery.toPaymentCard
import com.intermarche.moninter.data.network.store.delivery.toPaymentMethod
import com.intermarche.moninter.data.network.store.delivery.toPaymentType
import com.intermarche.moninter.data.network.store.delivery.toServiceStatus
import com.intermarche.moninter.data.network.store.delivery.toSlotStatus
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.checkout.deliveries.Deliveries
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.ITM_SELLER_NAME
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.delivery.DeliveryType
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

fun CartDeliveryResponseJson.CartResponseJson.toItmDelivery(
    metaData: CartDeliveryResponseJson.MetaDataJson? = null,
): DeliveryMethods? {
    return kotlin.runCatching {
        with(delivery!!.deliveryMethods!!) {
            val itmSeller = SynchronizedItems.CartSeller(
                id = ITM_SELLER_ID,
                name = ITM_SELLER_NAME,
                amount = amount,
            )

            DeliveryMethods(
                isLoyaltyActive = loyaltyActivated ?: false,
                isDiscountActive = discountCodeActivated ?: false,
                deliveryMethods = mutableMapOf<Store.AccessMode, DeliveryMethod>().apply {
                    homeDelivery?.let {
                        put(
                            Store.AccessMode.SHIPPING,
                            it.toDeliveryMethod(Store.AccessMode.SHIPPING, metaData),
                        )
                    }
                    drive?.let {
                        put(
                            Store.AccessMode.DRIVE,
                            it.toDeliveryMethod(Store.AccessMode.DRIVE, metaData),
                        )
                    }
                    drive24?.let {
                        put(
                            Store.AccessMode.DRIVE24,
                            it.toDeliveryMethod(Store.AccessMode.DRIVE24, metaData),
                        )
                    }
                    storePickup?.let {
                        put(
                            Store.AccessMode.PICKUP,
                            it.toDeliveryMethod(Store.AccessMode.PICKUP, metaData),
                        )
                    }
                }.toMap(),
                cart = SynchronizedItems.Cart(
                    cartId = null,
                    lotProductsList = lots?.map { it.toDomain() } ?: emptyList(),
                    animations = emptyList(),
                    valorization = valuations?.toDomain(),
                    items = products.map { it.toItem(itmSeller) },
                    acceptsSubstitution = acceptsSubstitution,
                    cartType = SynchronizedItems.CartType.PDV,
                    amount = amount,
                    numberItems = numberItems,
                    seller = itmSeller,
                    conflict = null,
                    delivery = null,
                    volume = volume,
                ),
            )
        }
    }.getOrNull()
}

@Suppress("CyclomaticComplexMethod")
internal fun CartDeliveryResponseJson.DeliveryMethodsJson.CommonDeliveryMethodV2Json.toDeliveryMethod(
    accessMode: Store.AccessMode,
    metaData: CartDeliveryResponseJson.MetaDataJson?,
): DeliveryMethod {
    val locationExtraCostAmount = housingExtraCostAmount ?: 0.0
    val hasPositiveLocationExtraCost =
        housingExtraCostAmountEnabled ?: false && locationExtraCostAmount > 0.0

    val volumeExtraCostAmount = volumeExtraCostAmount ?: 0.0
    val hasPositiveVolumeExtraCost = volumeExtraCostAmountEnabled ?: false && volumeExtraCostAmount > 0.0

    return DeliveryMethod(
        accessMode = accessMode,
        // deliveryType should be null only when serviceStatus is unavailable.
        deliveryType = deliveryType ?: DeliveryType.DRIVELIGHT,
        serviceStatus = serviceStatus.toServiceStatus(),
        volumeFees = volumeCosts ?: 0.0,
        locationFees = housingCosts ?: 0.0,
        minAmount = minimumOrderAmount ?: 0.0,
        maxVolume = maxVolume?.takeIf { maxVolumeEnabled == true },
        firstDeliveryMsg = firstDeliveryMessage,
        smallCartThreshold = smallCartThreshold ?: 0,
        bigCartThreshold = bigCartThreshold ?: 0,
        smallCartNormalPricing = smallCartNormalPricing ?: 0.0,
        normalCartNormalPricing = normalCartNormalPricing ?: 0.0,
        bigCartNormalPricing = bigCartNormalPricing ?: 0.0,
        smallCartIncreasedPricing = smallCartEnhancedPricing ?: 0.0,
        normalCartIncreasedPricing = normalCartEnhancedPricing ?: 0.0,
        bigCartIncreasedPricing = bigCartEnhancedPricing ?: 0.0,
        smallCartPromoPricing = smallCartPromoPricing ?: 0.0,
        normalCartPromoPricing = normalCartPromoPricing ?: 0.0,
        bigCartPromoPricing = bigCartPromoPricing ?: 0.0,
        hasLocationExtraCost = hasPositiveLocationExtraCost,
        locationExtraCostAmount = locationExtraCostAmount,
        floorType = floorType ?: 0,
        hasVolumeExtraCost = hasPositiveVolumeExtraCost,
        volumeExtraCostAmount = volumeExtraCostAmount,
        volumeExtraCost = extraCostVolume ?: 1,
        daysList = emptyList(),
        days = days?.map { it.toDay(this) } ?: listOf(),
        paymentsList = availablePaymentTypes?.toPaymentOptions() ?: listOf(),
        exceptionalPayments = exceptionalPaymentTypes?.toPaymentOptions(true),
        hasMobileParking = parkingMobileEnabled ?: false,
        isMovingForThePlanet = isMovingForThePlanet ?: false,
        serviceProvidersMetaData = providerMetaData?.map { it.toDomain() },
        error = metaData?.toDeliveryMethodError(this),
        pickupAddress = null,
        shippingAddress = null,
    )
}

private fun CartDeliveryResponseJson.DeliveryMethodsJson.CreneauxByJourV2Json.toDay(
    deliveryMethodJson: CartDeliveryResponseJson.DeliveryMethodsJson.CommonDeliveryMethodV2Json,
): Deliveries.Day {
    val date = LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE)
    return Deliveries.Day(
        date = date,
        timeSlots = timeSlots?.map { it.toTimeSlot(date, deliveryMethodJson) } ?: listOf(),
    )
}

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

private fun CartDeliveryResponseJson.DeliveryMethodsJson.CreneauV2Json.toTimeSlot(
    date: LocalDate,
    deliveryMethodJson: CartDeliveryResponseJson.DeliveryMethodsJson.CommonDeliveryMethodV2Json,
): Deliveries.TimeSlot {
    var startSlot = deliveryTimeSlotStartDateTime
    var endSlot = deliveryTimeSlotEndDateTime
    var slotStatus = status.toSlotStatus()
    if (deliveryTimeSlotStartDateTime == null || deliveryTimeSlotEndDateTime == null) {
        startSlot = "00:00"
        endSlot = "00:00"
        slotStatus = DeliveryMethod.TimeSlot.Status.UNAVAILABLE
    }

    return Deliveries.TimeSlot(
        start = ZonedDateTime.of(date, LocalTime.parse(startSlot, timeFormatter), ZONE_ID_PARIS),
        end = ZonedDateTime.of(deliveryTimeSlotEndDate ?: date, LocalTime.parse(endSlot, timeFormatter), ZONE_ID_PARIS),
        id = timeSlotId,
        minCosts = minimumCosts,
        available = slotStatus == DeliveryMethod.TimeSlot.Status.AVAILABLE,
        deliveryCosts = buildDeliveryCosts(deliveryMethodJson),
    )
}

private fun CartDeliveryResponseJson.DeliveryMethodsJson.CreneauV2Json.buildDeliveryCosts(
    deliveryMethodJson: CartDeliveryResponseJson.DeliveryMethodsJson.CommonDeliveryMethodV2Json,
): List<Deliveries.DeliveryCosts> {
    return when (deliveryMethodJson.deliveryType) {
        DeliveryType.DRIVE24 -> {
            val cost = costs ?: 0.0
            listOf(
                Deliveries.DeliveryCosts(
                    cost = costs ?: 0.0,
                    volumeCost = deliveryMethodJson.volumeCosts,
                    housingCost = null,
                    totalCost = cost + (deliveryMethodJson.volumeCosts ?: 0.0),
                ),
            )
        }
        DeliveryType.DOMICILE -> {
            deliveryProvider?.mapNotNull { it.deliveryCost?.toDomain() } ?: run {
                if (costsOffered == true) {
                    emptyList()
                } else {
                    val cost = costs ?: 0.0
                    val totalCost = (
                        cost +
                            (deliveryMethodJson.volumeCosts ?: 0.0) +
                            (deliveryMethodJson.housingCosts ?: 0.0)
                        )
                    listOf(
                        Deliveries.DeliveryCosts(
                            cost = cost,
                            volumeCost = deliveryMethodJson.volumeCosts,
                            housingCost = deliveryMethodJson.housingCosts,
                            totalCost = totalCost,
                        ),
                    )
                }
            }
        }
        else -> emptyList()
    }
}

private fun CartDeliveryResponseJson.DeliveryMethodsJson.CreneauByHourCarrierDetailsJson
    .DeliveryCostJson.toDomain(): Deliveries.DeliveryCosts = Deliveries.DeliveryCosts(
    cost = cost ?: 0.0,
    volumeCost = volumeExtraTax,
    housingCost = housingExtraTax,
    totalCost = totalCost ?: 0.0,
)

private fun CartDeliveryResponseJson.DeliveryMethodsJson.CarrierMetaData.toDomain() =
    DeliveryMethod.ServiceProviderMetaData(
        idServiceProvider = id,
        description = mobileDescription,
        image = logoUrl,
        label = mobileLabel,
        partnerType = providerType,
    )

private fun List<CartDeliveryResponseJson.DeliveryMethodsJson.AvailablePaymentTypeJson>.toPaymentOptions(
    exceptional: Boolean = false,
): List<DeliveryMethod.PaymentOption> {
    return this.groupBy { it.paymentType }.entries.map { (typeString, jsons) ->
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
