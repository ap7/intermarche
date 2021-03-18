package com.intermarche.moninter.domain.order

import android.graphics.Color
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.cart.ShippingTypeEnum
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.order.ORDER_STATUS.CREATION_IN_PROGRESS
import org.threeten.bp.ZonedDateTime

data class OrderPlacedPageResult(
        val total: Int,
        val page: Int,
        val size: Int,
        val customerId: String,
        val ordersPlaced: List<OrderPlacedV2>
)

data class ShippingDetails(
        val label: String,
        val price: Double,
        val shippingTypeEnum: ShippingTypeEnum,
        val leadTimeToShipDate: String
)

sealed class OrderPlacedV2(open val status: ORDER_STATUS)

data class OrderPlacedV2CreationInProgress(
        val id: String,
        override val status: ORDER_STATUS = CREATION_IN_PROGRESS
) : OrderPlacedV2(status = status)

data class OrderPlacedV2Created(
        val id: String,
        override val status: ORDER_STATUS,
        val amount: Double,
        val createdDate: ZonedDateTime,
        val seller: CartSeller,
        val shippingDetails: ShippingDetails?,
        val itemCount: Int
) : OrderPlacedV2(status = status)

data class OrderPlacedSlot(
        val beginDate: ZonedDateTime,
        val endDate: ZonedDateTime
)

data class OrderPlacedItem(
        val id: Int,
        val itemParentId: String,
        val quantity: Int,
        val price: Double,
        val label: String,
        val picture: String
)



