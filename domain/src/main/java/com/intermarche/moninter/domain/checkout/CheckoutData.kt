package com.intermarche.moninter.domain.checkout

import android.os.Parcelable
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase.Deliveries
import com.intermarche.moninter.domain.checkout.newcheckout.OrderData
import com.intermarche.moninter.domain.discount.PaymentBenefit
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProvider
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import kotlinx.android.parcel.Parcelize

@Parcelize
data class CheckoutData(
        var deliveries: Deliveries,
        var shoppingCartSummary: ShoppingCartSummary,
        var chosenAccessMode: AccessMode? = null,
        var chosenSlotId: Int? = null,
        var chosenDeliveryProviderId: String? = null,
        var needBag: Boolean = true,

        val pickedPackages: MutableMap<CartSeller, List<Package>> = mutableMapOf(),

        var prepareConfirmationSms: Boolean = false,
        var isDeliveryInstructionsOn: Boolean = false,
        var deliveryInstructions: String? = null,
        //phone optin
        var isDeliveryConfirmationOn: Boolean = false,
        var phoneNumber: String? = null,
        var useVouchers: Boolean? = null,
        var usableVouchersAmount: Double = 0.0,
        var usedLoyalty: Double = 0.0, // <-> cashbackvar loyaltyCashBackAmount: Int? = null,
        var paymentType: Type? = null,
        var paymentCard: PaymentCard? = null,
        var usedDiscount: PaymentBenefit? = null,
        var animationIds: List<Int>? = null,
        //TODO: looks unused ?
        var pickedShippingAddress: UserAddress? = null,
        var orderRecap: OrderData? = null,
        @Deprecated("Only for pre-MKPV2, user orderRecap instead")
        var orderId: String? = null,
        var cartItems: List<Item>? = emptyList(),
        val isItmOnly: Boolean = deliveries.mkpDeliveryMethods?.keys?.isEmpty() ?: false):Parcelable {

    fun getMethod(am: Store.AccessMode? = this.chosenAccessMode): DeliveryMethod? {
        return deliveries.itmDeliveryMethods?.deliveryMethods?.get(am)
    }

    fun getSlot(id: Int? = this.chosenSlotId, am: Store.AccessMode? = this.chosenAccessMode): TimeSlot? {
        return getMethod(am)
                ?.daysList?.flatMap { it.timeSlots }
                ?.find { it.id == id }
    }

    fun getChosenProvider(): ServiceProvider? {
        return getSlot()?.serviceProviders?.firstOrNull { it.id == chosenDeliveryProviderId }
    }

    fun getSellerPackages(sellerId: String?): List<SynchronizedItems.Delivery.Package>? {
        return deliveries.mkpDeliveryMethods?.entries?.find { it.key.id == sellerId }?.value
    }

    fun getPickedPackages(sellerId: String?): List<SynchronizedItems.Delivery.Package>? {
        return pickedPackages.asSequence().firstOrNull { it.key.id == sellerId }?.value
    }
}

