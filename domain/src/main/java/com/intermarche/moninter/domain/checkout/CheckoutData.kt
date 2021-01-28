package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.discount.PaymentBenefit
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod

data class CheckoutData(
        var deliveries: GetDeliveriesUseCase.Deliveries,
        var chosenAccessMode: Store.AccessMode? = null,
        var chosenSlotId: Int? = null,
        var chosenDeliveryProviderId: String? = null,
        var needBag: Boolean = true,

        val pickedPackages: MutableMap<SynchronizedItems.CartSeller, List<SynchronizedItems.Delivery.Package>> = mutableMapOf(),

        var prepareConfirmationSms: Boolean = false,
        var phoneNumber: String? = null,

        var usedLoyalty: Double = 0.0, // <-> cashback

        var usedDiscount: PaymentBenefit? = null) {

    fun getMethod(am: Store.AccessMode? = this.chosenAccessMode): DeliveryMethod? {
        return deliveries.itmDeliveryMethods?.deliveryMethods?.get(am)
    }

    fun getSlot(id: Int? = this.chosenSlotId, am: Store.AccessMode? = this.chosenAccessMode): DeliveryMethod.TimeSlot? {
        return getMethod(am)
                ?.daysList?.flatMap { it.timeSlots }
                ?.find { it.id == id }
    }

    fun getSellerPackages(sellerId: String?): List<SynchronizedItems.Delivery.Package>? {
        return deliveries.mkpDeliveryMethods?.entries?.find { it.key.id == sellerId }?.value
    }
}

