package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.cart.ShippingTypeEnum
import com.intermarche.moninter.domain.cart.SynchronizedItems

import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime

object Data {
    val deliveryMethod = DeliveryMethod(
        accessMode = Store.AccessMode.SHIPPING,
        deliveryType = Store.AccessMode.SHIPPING.value,
        serviceStatus = null,
        volumeFees = 0.0,
        locationFees = 0.0,
        minAmount = 40.0,
        firstDeliveryMsg = null,
        smallCartThreshold = 0,
        bigCartThreshold = 0,
        smallCartNormalPricing = 0.0,
        normalCartNormalPricing = 0.0,
        bigCartNormalPricing = 0.0,
        smallCartIncreasedPricing = 0.0,
        normalCartIncreasedPricing = 0.0,
        bigCartIncreasedPricing = 0.0,
        smallCartPromoPricing = 0.0,
        normalCartPromoPricing = 0.0,
        bigCartPromoPricing = 0.0,
        hasLocationExtraCost = false,
        locationExtraCostAmount = 0.0,
        floorType = 0,
        hasVolumeExtraCost = false,
        volumeExtraCostAmount = 0.0,
        volumeExtraCost = 0,
        daysList = listOf(
                DeliveryMethod.Day(date = LocalDate.now(), timeSlots = listOf(
                    com.intermarche.moninter.domain.store.Data.availableSlot1))),
        paymentsList = listOf(DeliveryMethod.PaymentOption(
            method = DeliveryMethod.PaymentOption.Method.CARD,
            type = DeliveryMethod.PaymentOption.Type.ONLINE,
            isBlockingOrderAmount = true,
            maxOrderAmount = 1500.0,
            isBlockingFirstOrderAmount = false,
            maxFirstOrderAmount = 0.0,
            isBlockingAlcoholOrderAmount = false,
            maxAlcoholOrderAmount = 0.0,
            paymentCardsList = emptyList())),
        hasMobileParking = false,
        isMovingForThePlanet = false)


    val deliveryMethods = DeliveryMethods(deliveryMethods = mapOf(Store.AccessMode.SHIPPING to deliveryMethod))

    val itmCart = SynchronizedItems.Cart(
            cartId = null,
            animations = null,
            valorization = null,
            items = emptyList(),
            acceptsSubstitution = false,
            cartType = SynchronizedItems.CartType.PDV,
            amount = 0.0,
            numberItems = 0,
            seller = null,
            conflict = null,
            delivery = SynchronizedItems.Delivery(
                    catalog = SynchronizedItems.CartType.PDV,
                    timeSlots = deliveryMethods,
                    packages = null))

    val seller = SynchronizedItems.CartSeller(id = "1", name = "Boutique de test", amount = 1000.0)

    val shippingType = SynchronizedItems.Delivery.Package.ShippingType(type = ShippingTypeEnum.RETPDV, price = 10.0, name = "Retrait Pdv")
    val packageItem = SynchronizedItems.Delivery.Package.PackageItem(id = "1", amount = 100.0, quantity = "2", catalog = SynchronizedItems.CartType.MKP, unitPrice = "100.0")

    val pkg = SynchronizedItems.Delivery.Package(leadTimeToShip = 10,
                    pickedShippingType = null,
                    allowedShippingTypes = listOf(shippingType,
                            shippingType.copy(type = ShippingTypeEnum.EXP)),
                    items = listOf(packageItem))

    val deliveries = GetDeliveriesUseCase.Deliveries(
            itmDeliveryMethods = deliveryMethods,
            mkpDeliveryMethods = mapOf(seller to listOf(pkg))
            )

    val filledSynchronizedItems = SynchronizedItems.FilledSynchronizedItems(
        lastSynchronizedDateTime = ZonedDateTime.now(),
        items = emptyList(),
        totalLoyaltyCardBenefit = 0.0,
        totalDiscount = 0.0,
        acceptsSubstitution = false,
        amount = 0.0,
        animations = emptyList(),
        carts = listOf(itmCart))


    val checkoutData = CheckoutData(deliveries = deliveries)
}
