package com.intermarche.moninter.domain.checkout

import android.os.Parcelable
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.cart.ShippingTypeEnum
import com.intermarche.moninter.domain.cart.SynchronizedItems.Valorization
import com.intermarche.moninter.domain.checkout.OrderResponse.Order
import com.intermarche.moninter.domain.checkout.OrderResponse.OrderStatus.SENT_BO
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import kotlinx.parcelize.Parcelize

@Parcelize
data class OrderData(
    val amount: Double?,
    val billingAddress: BillingAddress?,
    val id: String?,
    val orders: List<Order>?,
    val shippingAddress: UserAddress?,
    val smsInfos: SmsInfos?,
    val valuations: Valorization?,
    val paymentOption: DeliveryMethod.PaymentOption
) : Parcelable {
    val hasMkpCart: Boolean get() = orders?.any { it.seller.id != ITM_SELLER_ID } == true

    val itmOrder: Order? get() = orders?.first { it.seller.id == ITM_SELLER_ID }

    val isPaymentOnline: Boolean
        get() = paymentOption.type == DeliveryMethod.PaymentOption.Type.ONLINE
}

fun OrderData.getItmOrder() = this.orders?.firstOrNull { it.seller.id == ITM_SELLER_ID }

fun OrderData.isShippingMode(): Boolean {
    return orders?.any {
        it.deliveryType == SHIPPING || it.selectedPackage?.pickedShippingType?.type != null && it.selectedPackage.pickedShippingType.type != ShippingTypeEnum.RETPDV
    } ?: false
}

fun OrderData.isDriveMode(): Boolean {
    return orders?.any {
        it.deliveryType != null && it.deliveryType != SHIPPING || it.selectedPackage?.pickedShippingType?.type == ShippingTypeEnum.RETPDV
    } ?: false
}

fun OrderData.getSuccessfulOrdersSellerIds(): List<String> {
    return this.orders?.filter { it.status == SENT_BO }?.map { it.seller.id } ?: emptyList()
}
