package com.intermarche.moninter.domain.checkout

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase.Deliveries
import com.intermarche.moninter.domain.discount.PaymentBenefit
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProvider
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.store.delivery.DeliveryType
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class CheckoutData(
    var deliveries: Deliveries,
    var shoppingCartSummary: ShoppingCartSummary,
    var chosenAccessMode: AccessMode? = null,
    var chosenSlotId: Int? = null,
    var chosenDeliveryProviderId: String? = null,
    var needBag: Boolean? = null,

    val pickedPackages: MutableMap<CartSeller, List<Package>> = mutableMapOf(),

    var prepareConfirmationSms: Boolean = false,
    var isDeliveryInstructionsOn: Boolean = false,
    var deliveryInstructions: String? = null,
    // phone optin
    var isDeliveryConfirmationOn: Boolean = false,
    var phoneNumber: String? = null,
    var useVouchers: Boolean? = null,
    var usableVouchersAmount: Double = 0.0,
    var usedLoyalty: Double = 0.0, // <-> cashbackvar loyaltyCashBackAmount: Int? = null,
    var paymentType: Type? = null,
    var paymentCard: PaymentCard? = null,
    var usedDiscount: PaymentBenefit? = null,
    var commercialGameIds: List<Int>? = null,
    // TODO: looks unused ?
    var pickedShippingAddress: UserAddress? = null,
    var orderRecap: OrderData? = null,
    var cartItems: List<Item>? = emptyList(),
    val isItmOnly: Boolean = deliveries.mkpDeliveryMethods?.keys?.isEmpty() ?: false
) : Parcelable {

    fun getMethod(am: Store.AccessMode? = this.chosenAccessMode): DeliveryMethod? {
        return deliveries.itmDeliveryMethods?.deliveryMethods?.get(am)
    }

    fun getSlot(
        id: Int? = this.chosenSlotId,
        am: Store.AccessMode? = this.chosenAccessMode
    ): TimeSlot? {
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

    fun getDeliveryType(accessMode: Store.AccessMode? = chosenAccessMode): DeliveryType? {
        return getMethod(accessMode)?.deliveryType
    }

    fun getVouchersAmount(): Double = if (useVouchers == true) usableVouchersAmount else 0.0
}
