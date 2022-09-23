package com.intermarche.moninter.domain.checkout

import android.os.Parcelable
import androidx.annotation.Keep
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
@Keep
data class SmsInfos(val optin: Boolean, val phoneNumber: String?) : Parcelable

@Keep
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
    @Keep
    data class Order(
        val id: String?,
        val backOfficeOrderId: String?,
        val status: OrderStatus?,
        val catalog: CatalogType?,
        val seller: CartSeller,
        val amount: Double?,
        val paidAmount: Double?,
        val totalBriAmount: Double?,
        val usedLoyaltyAmount: Double?,
        val voucherAmount: Double?,
        val discountCodeAmount: Double?,
        val valuations: Valorization?,
        val itemsCount: Int?,
        val deliveryType: AccessMode?,
        val deliveryCost: Double?,
        val volumeExtraCost: Double?,
        val housingExtraCost: Double?,
        val selectedPackage: Package?
    ) : Parcelable

    @Keep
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
