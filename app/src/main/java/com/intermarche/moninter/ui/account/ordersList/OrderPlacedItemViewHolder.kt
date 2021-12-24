package com.intermarche.moninter.ui.account.ordersList

import android.content.Context
import android.view.View
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.R.plurals
import com.intermarche.moninter.core.extraWording
import com.intermarche.moninter.core.shouldShowDateIndicative
import com.intermarche.moninter.core.toImageResource
import com.intermarche.moninter.core.toStatusLabel
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.domain.order.OrderPlacedV2MinimInfo
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.RemoteOrderStatusConfig
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.getRemoteMkpOrderColor
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.marketplace.isDataAvailableToShowDateIndicative
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.PriceFormatter

class OrderPlacedItemViewHolder(
    private val orderPlaced: OrderPlacedV2Created,
    val clickOnMkpCommand:
        MutableLiveData<OrderPlacedV2Created>,
    private val remoteOrderStatusConfig: RemoteOrderStatusConfig?,
    override val layout: Int = R.layout.order_placed_layout,
    override val variable: Int = BR.model
) : AutobindedViewModel {
    val deliveryIcon = orderPlaced.shippingDetails?.shippingTypeEnum?.toImageResource() ?: 0
    val itemsCount = arrayOf(orderPlaced.itemCount)
    val isShippingFree = orderPlaced.shippingDetails?.price == 0.0
    val shippingPrice = PriceFormatter.format(
        price = orderPlaced.shippingDetails?.price
            ?: 0.0
    )
    val transactionId = orderPlaced.id
    val amount = PriceFormatter.format(price = orderPlaced.amount)
    val orderLeadTimeDate = orderPlaced.shippingDetails?.leadTimeToShipDate ?: ""
    val orderShippingMode = orderPlaced.shippingDetails?.label ?: ""
    val productCountTextRes: Int = plurals.op_cart_header_product_number
    fun getStatusText(context: Context): String {
        return orderPlaced.status.toStatusLabel(remoteOrderStatusConfig, AndroidResources(context))
    }

    val statusColor = remoteOrderStatusConfig?.getRemoteMkpOrderColor(orderPlaced.status)
        ?: orderPlaced.status.color
    val seller = orderPlaced.seller.name
    val shippingVisible =
        orderPlaced.status.shouldShowDateIndicative() && orderPlaced.isDataAvailableToShowDateIndicative()

    fun onClick(view: View) {
        if (orderPlaced.status.hasMoreDataToShow) {
            clickOnMkpCommand.value = orderPlaced
        }
    }
}

class OrderPlacedCreationInProgressItemView(
    private val orderPlaced: OrderPlacedV2MinimInfo,
    val remoteOrderStatusConfig: RemoteOrderStatusConfig?,
    override val layout: Int = R.layout.order_placed_creation_in_progress_layout,
    override val variable: Int = BR.model
) : AutobindedViewModel {
    val transactionId = orderPlaced.id
    fun getStatusText(context: Context): String {
        return orderPlaced.status.toStatusLabel(remoteOrderStatusConfig, AndroidResources(context))
    }

    fun getExtraWording(context: Context): String {
        return orderPlaced.status.extraWording(AndroidResources(context))
    }

    val statusColor = remoteOrderStatusConfig?.getRemoteMkpOrderColor(orderPlaced.status)
        ?: orderPlaced.status.color
}
