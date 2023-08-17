package com.intermarche.moninter.analytics

import android.os.Bundle
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.round

fun OrderPurchaseTag.toBundlePurchase(): Bundle = Bundle().apply {
    putString(ORDER_ID_KEY, orderId ?: UNDEFINED)
    putString(ORDER_TOTAL_VALUE_KEY, orderTotalValue?.round().toString())
    putString(ORDER_PREPARATION_VALUE_KEY, orderPreparationFee?.round().toString())
    putString(ORDER_DELIVERY_VALUE_KEY, orderDeliveryValue?.round().toString())
    putString(ORDER_DELIVERY_EXTRACOST_KEY, orderDeliveryExtraCost.round().toString())
    putString(ORDER_VOUCHER_CODE_VALUE_KEY, orderDiscountCodeValue.round().toString())
    putString(ORDER_COUPON_VALUE_KEY, orderCouponValue?.round().toString())
    putString(ORDER_REFUND_VALUE_KEY, orderRefundValue?.round().toString())
    putString(ORDER_PAYMENT_OPTION_KEY, orderPaymentOption)
    putString(ORDER_SLOT_TIME_KEY, orderSlotTime.toString())
    putString(ORDER_SERVICE_TYPE_KEY, orderServiceType.toString())
    putString(ORDER_PRODUCT_QUANTITY_KEY, orderProductQuantity.toString())
    putString(ORDER_ITEM_QUANTITY_KEY, orderItemQuantity.toString())
    putString(HAS_EARNED_STICKERS_KEY, if (hasEarnedStickers) "1" else "0")
    pickedDeliveryPartner?.let {
        putString(ORDER_DELIVERY_PARTNER_KEY, it)
    }
}

data class OrderPurchaseTag(
    val orderId: String? = null,
    val orderTotalValue: Double?,
    val orderPreparationFee: Double?,
    val orderDeliveryValue: Double?,
    val orderDeliveryExtraCost: Double,
    val orderDiscountCodeValue: Double,
    val orderCouponValue: Double?,
    val orderRefundValue: Double?,
    val orderPaymentOption: String,
    val orderSlotTime: String?,
    val orderServiceType: String?,
    val orderProductQuantity: Int,
    val orderItemQuantity: Int,
    val pickedDeliveryPartner: String? = null,
    val shoppingCartItems: List<ShoppingCart.Item> = emptyList(),
    val hasEarnedStickers: Boolean = false
)
