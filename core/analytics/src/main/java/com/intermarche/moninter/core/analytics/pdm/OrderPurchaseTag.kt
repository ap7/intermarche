package com.intermarche.moninter.core.analytics.pdm

import android.os.Bundle
import com.intermarche.moninter.core.analytics.ECOM_BUNDLE_KEY
import com.intermarche.moninter.core.analytics.HAS_EARNED_STICKERS_KEY
import com.intermarche.moninter.core.analytics.ORDER_COUPON_VALUE_KEY
import com.intermarche.moninter.core.analytics.ORDER_DELIVERY_EXTRACOST_KEY
import com.intermarche.moninter.core.analytics.ORDER_DELIVERY_PARTNER_KEY
import com.intermarche.moninter.core.analytics.ORDER_DELIVERY_VALUE_KEY
import com.intermarche.moninter.core.analytics.ORDER_ID_KEY
import com.intermarche.moninter.core.analytics.ORDER_ITEM_QUANTITY_KEY
import com.intermarche.moninter.core.analytics.ORDER_PAYMENT_OPTION_KEY
import com.intermarche.moninter.core.analytics.ORDER_PREPARATION_VALUE_KEY
import com.intermarche.moninter.core.analytics.ORDER_PRODUCT_QUANTITY_KEY
import com.intermarche.moninter.core.analytics.ORDER_REFUND_VALUE_KEY
import com.intermarche.moninter.core.analytics.ORDER_SERVICE_TYPE_KEY
import com.intermarche.moninter.core.analytics.ORDER_SLOT_TIME_KEY
import com.intermarche.moninter.core.analytics.ORDER_TOTAL_VALUE_KEY
import com.intermarche.moninter.core.analytics.ORDER_VOUCHER_CODE_VALUE_KEY
import com.intermarche.moninter.core.analytics.PREFIX_GA
import com.intermarche.moninter.core.analytics.TagContext
import com.intermarche.moninter.core.analytics.UNDEFINED
import com.intermarche.moninter.core.analytics.data.pdm.TagAnalyticsResponseJson
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.round
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class OrderPurchaseMapper(
    val tagContext: TagContext,
    val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : BaseTagMapper(tagContext) {
    suspend fun map(
        orderPurchaseTag: OrderPurchaseTagInfos,
        eventEventTagJson: TagAnalyticsResponseJson.EventTagJson,
    ): OrderPurchaseTag {
        return withContext(backgroundDispatcher) {
            val orderBundle = orderPurchaseTag.toBundlePurchase()
            val bundleToSend = Bundle()
            eventEventTagJson.value.params.forEach { fieldJson ->
                if (fieldJson.key == ECOM_BUNDLE_KEY) {
                    fieldJson.values?.forEach {
                        if (it.value.startsWith(PREFIX_GA)) {
                            bundleToSend.putString(it.key, defineValue(it.value, orderBundle))
                        } else {
                            bundleToSend.putString(it.key, it.value)
                        }
                    }
                }
            }
            OrderPurchaseTag(eventEventTagJson.value.name, bundleToSend)
        }
    }
}

internal data class OrderPurchaseTag(override val type: String, override val bundle: Bundle) :
    TAG(type = type, bundle = bundle, debugName = "Purchase")

internal fun OrderPurchaseTagInfos.toBundlePurchase(): Bundle = Bundle().apply {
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
