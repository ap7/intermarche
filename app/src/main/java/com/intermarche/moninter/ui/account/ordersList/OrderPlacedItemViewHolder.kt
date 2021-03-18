package com.intermarche.moninter.ui.account.ordersList

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.R.plurals
import com.intermarche.moninter.core.toImageResource
import com.intermarche.moninter.core.toStatusLabel
import com.intermarche.moninter.domain.order.OrderPlacedV2
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.domain.order.OrderPlacedV2CreationInProgress
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.PriceFormatter

class OrderPlacedItemViewHolder(private val orderPlaced: OrderPlacedV2Created, override val layout: Int = R.layout.order_placed_layout, override val variable: Int = BR.model) : AutobindedViewModel {
    val deliveryIcon = orderPlaced.shippingDetails?.shippingTypeEnum?.toImageResource() ?: 0
    val itemsCount = arrayOf(orderPlaced.itemCount)
    val isShippingFree = orderPlaced.shippingDetails?.price == 0.0
    val shippingPrice = PriceFormatter.format(price = orderPlaced.shippingDetails?.price
            ?: 0.0)
    val transactionId = orderPlaced.id
    val amount = PriceFormatter.format(price = orderPlaced.amount)
    val orderLeadTimeDate = orderPlaced.shippingDetails?.leadTimeToShipDate ?: ""
    val orderShippingMode = orderPlaced.shippingDetails?.label ?: ""
    val productCountTextRes: Int = plurals.op_cart_header_product_number
    val status = orderPlaced.status.toStatusLabel()
    val statusColor = orderPlaced.status.color
    val seller = orderPlaced.seller.name
    val shippingVisible = orderPlaced.shippingDetails != null
}

class OrderPlacedCreationInProgressItemView(private val orderPlaced: OrderPlacedV2CreationInProgress, override val layout: Int = R.layout.order_placed_creation_in_progress_layout, override val variable: Int = BR.model) : AutobindedViewModel {
    val transactionId = orderPlaced.id
    val status = orderPlaced.status.toStatusLabel()
    val statusColor = orderPlaced.status.color


}

