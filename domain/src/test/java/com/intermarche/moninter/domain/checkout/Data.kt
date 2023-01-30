package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.cart.ShippingTypeEnum
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.checkout.deliveries.Deliveries
import com.intermarche.moninter.domain.coupon.Coupon
import com.intermarche.moninter.domain.coupon.CouponStatus
import com.intermarche.moninter.domain.coupon.CouponType
import com.intermarche.moninter.domain.coupon.StoreCoupons
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.ITM_SELLER_NAME
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.delivery.DeliveryType
import com.intermarche.moninter.utils.now
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime

object Data {
    val deliveryMethod = DeliveryMethod(
        accessMode = Store.AccessMode.SHIPPING,
        deliveryType = DeliveryType.DOMICILE,
        serviceStatus = null,
        volumeFees = 0.0,
        locationFees = 0.0,
        minAmount = 40.0,
        maxVolume = null,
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
            DeliveryMethod.Day(
                date = LocalDate.now(),
                timeSlots = listOf(
                    com.intermarche.moninter.domain.store.Data.availableSlot1
                )
            )
        ),
        paymentsList = listOf(
            DeliveryMethod.PaymentOption(
                methods = listOf(DeliveryMethod.PaymentOption.Method.CARD),
                type = DeliveryMethod.PaymentOption.Type.ONLINE
            )
        ),
        hasMobileParking = false,
        isMovingForThePlanet = false
    )

    val deliveryMethods =
        DeliveryMethods(deliveryMethods = mapOf(Store.AccessMode.SHIPPING to deliveryMethod))

    val itmCart = SynchronizedItems.Cart(
        cartId = null,
        animations = null,
        valorization = null,
        items = emptyList(),
        acceptsSubstitution = false,
        cartType = SynchronizedItems.CartType.PDV,
        amount = 0.0,
        numberItems = 0,
        seller = SynchronizedItems.CartSeller(id = ITM_SELLER_ID, name = ITM_SELLER_NAME, amount = 0.0),
        conflict = null,
        delivery = SynchronizedItems.Delivery(
            catalog = SynchronizedItems.CartType.PDV,
            timeSlots = deliveryMethods,
            packages = null
        ),
        volume = 0.0
    )

    val seller = SynchronizedItems.CartSeller(id = "1", name = "Boutique de test", amount = 1000.0)

    val shippingType = SynchronizedItems.Delivery.Package.ShippingType(
        type = ShippingTypeEnum.RETPDV,
        price = 10.0,
        name = "Retrait Pdv"
    )
    val packageItem = SynchronizedItems.Delivery.Package.PackageItem(
        id = "1",
        amount = 100.0,
        quantity = 2,
        catalog = SynchronizedItems.CartType.MKP,
        unitPrice = "100.0"
    )

    val pkg = SynchronizedItems.Delivery.Package(
        leadTimeToShip = 10,
        pickedShippingType = null,
        allowedShippingTypes = listOf(
            shippingType,
            shippingType.copy(type = ShippingTypeEnum.EXP)
        ),
        items = listOf(packageItem)
    )

    val deliveries = Deliveries(
        amount = 10.0,
        itemsCount = 2,
        valuations = SynchronizedItems.Valorization(
            totalDiscount = 1.0,
            totalLoyaltyCardBenefit = 0.0,
            collectors = emptyList()
        ),
        itmDeliveryMethods = deliveryMethods,
        mkpDeliveryMethods = mapOf(seller to listOf(pkg)),
        mkpDeliveries = null,
        conflict = null
    )

    val filledSynchronizedItems = SynchronizedItems.FilledSynchronizedItems(
        lastSynchronizedDateTime = ZonedDateTime.now(),
        items = emptyList(),
        totalLoyaltyCardBenefit = 0.0,
        totalDiscount = 0.0,
        acceptsSubstitution = false,
        amount = 0.0,
        itemsCount = 0,
        animations = emptyList(),
        carts = listOf(itmCart)
    )

    val checkoutData = CheckoutData(deliveries = deliveries)

    // /
    val coupon = Coupon(
        id = 1,
        orderId = null,
        type = CouponType.DISCOUNT_CODE,
        internalComment = "",
        amount = 12.0,
        creationDate = now().minusDays(1),
        deliveryModes = listOf(Store.AccessMode.DRIVE),
        emitter = "emitter",
        usageDate = null,
        endDate = now().plusDays(1),
        motive = "motive",
        status = CouponStatus.ACTIVE
    )

    val storeCoupon = StoreCoupons(
        storeId = "MyStoreId",
        storeName = "My Store",
        cityName = "CityName",
        vocation = "vocation",
        coupons = listOf(coupon),
        expiration = now().plusDays(1)
    )

    val loyaltyState = LoyaltyState(
        infos = LoyaltyState.Infos(
            "12345",
            2,
            4,
            2,
            "storeId",
            now(),
            "Encore 2 visites !",
            LoyaltyState.BalanceReset(1, LocalDate.now(), LocalDate.now().plusDays(1)),
            true,
            emptyList()
        ),
        status = LoyaltyState.Status.OK
    )
}
