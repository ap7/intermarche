package com.intermarche.moninter.domain.checkout

import android.os.Parcelable
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package
import com.intermarche.moninter.domain.cart.SynchronizedItems.Valorization
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import kotlinx.parcelize.Parcelize

@Parcelize
data class SmsInfos(val optin: Boolean, val phoneNumber: String?) : Parcelable

data class OrderResponse(
    val amount: Double?,
    val billingAddress: BillingAddress?,
    val id: String?,
    val orders: List<Order>?,
    val shippingAddress: UserAddress?,
    val smsInfos: SmsInfos?,
    val valuations: Valorization?,
    val paymentType: DeliveryMethod.PaymentOption.Type
) {
    @Parcelize
    data class Order(
        val amount: Double?,
        val backOfficeOrderId: String?,
        val catalog: CatalogType?,
        val deliveryType: AccessMode?,
        val discountCodeAmount: Double?,
        val id: String?,
        val itemsNumber: Int?,
        val selectedPackage: Package?,
        val seller: CartSeller,
        val shippingPrice: Double?,
        val status: OrderStatus?,
        val usedLoyaltyAmount: Double?,
        val valuations: Valorization?,
        val voucherAmount: Double?
    ) : Parcelable

    enum class OrderStatus {
        INITIALIZED,
        SENT_BO,
        SENT_BO_FAILED,
        SENT_BO_TIMEOUT,
        PENDING,
        VALIDATED,
        PREPARATION_IN_PROGRESS,
        PREPARED,
        DELIVERY_IN_PROGRESS,
        DELIVERED,
        REFUSED,
        CANCELED,
        CONTACT_STORE
    }
}
