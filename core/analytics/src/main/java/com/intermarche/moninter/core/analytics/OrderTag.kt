package com.intermarche.moninter.core.analytics

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.round

internal fun OrderTag.toBundle(pageName: String): Bundle {
    val bundle = Bundle()
    bundle.putString(EVENT_LABEL_KEY, orderId)
    bundle.putString(EVENT_ACTION_KEY, "purchase")
    bundle.putString(EVENT_CATEGORY_KEY, "ecommerce")
    bundle.putString(PAGE_NAME_KEY, pageName)
    bundle.putString(
        FirebaseAnalytics.Param.TRANSACTION_ID,
        orderId ?: UNDEFINED,
    )
    bundle.putString(FirebaseAnalytics.Param.CURRENCY, "EUR")
    bundle.putDouble(
        FirebaseAnalytics.Param.VALUE,
        orderTotal?.round() ?: 0.0,
    )
    bundle.putDouble(FirebaseAnalytics.Param.SHIPPING, orderShipping.round())
    if (orderCoupon != null) {
        bundle.putString(FirebaseAnalytics.Param.COUPON, orderCoupon)
    }
    val productsBundle = java.util.ArrayList<Bundle>()
    shoppingCartItems.forEach {
        productsBundle.add(
            it.product.toBundle(
                it.quantityIncrementCount,
                acceptSubstitution = it.acceptsSubstitution,
                isInDetails = false,
                productNutrition = null,
            ),
        )
    }
    bundle.putParcelableArrayList("items", productsBundle)
    return bundle
}

data class OrderTag(
    val orderId: String? = null,
    val orderTotal: Double?,
    val orderShipping: Double = 0.0,
    val orderCoupon: String?,
    val shoppingCartItems: List<ShoppingCart.Item> = emptyList(),
)

data class OrderPurchaseTagInfos(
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
    val hasEarnedStickers: Boolean = false,
)
