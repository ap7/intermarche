package com.intermarche.moninter.ui.account.ordersList.v2.itm

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toStatusColorRes
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.ordersList.v2.OrdersHistoryActions
import com.intermarche.moninter.ui.designsystem.ItmDropdownOutlinedField
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMSB
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle1
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.designsystem.organisms.ErrorState
import com.intermarche.moninter.ui.designsystem.utils.quantityStringResource

@Composable
fun OrdersHistoryItm(
    orders: OrdersHistoryUIData,
    listener: (action: OrdersHistoryActions) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ItmDropdownOutlinedField(
            options = orders.temporality,
            selectedOption = orders.temporalityPosSelected,
            onSelectOption = { listener.invoke(OrdersHistoryActions.OrderTemporalityChanged(it)) },
            labelString = stringResource(R.string.orders_list_filter_title),
            modifier = Modifier.padding(8.dp)
        )
        when (orders.listOrders) {
            is State.Success -> {
                val ordersReceived = orders.listOrders.data
                if (ordersReceived.isEmpty()) {
                    EmptyState(
                        titleRes = R.string.account_orders_no_history_main_text,
                        descRes = R.string.account_orders_no_history_desc,
                        imageRef = R.drawable.img_order,
                        primaryActionLabelRes = R.string.account_orders_no_history_button,
                        primaryAction = { listener.invoke(OrdersHistoryActions.SeePromos) },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    OrdersHistoryItmList(ordersReceived, listener)
                }
            }
            is State.Error -> {
                ErrorState(
                    titleRef = R.string.error_title,
                    descRef = R.string.error_tech_message,
                    onClickPrimaryAction = { listener.invoke(OrdersHistoryActions.RetryItmOrders) }
                )
            }
            is State.Loading -> {
                ItmLoaderLarge()
            }
        }
    }
}

@Composable
fun OrdersHistoryItmList(
    orders: List<OrderItmUIData>,
    listener: (action: OrdersHistoryActions) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(ItmColors.blueGrey)
    ) {
        items(
            items = orders
        ) { order ->
            OrdersHistoryItmCell(order, listener)
        }
    }
}

@Composable
fun OrdersHistoryItmCell(
    order: OrderItmUIData,
    listener: (action: OrdersHistoryActions) -> Unit
) {
    ItmCard(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth(),
        withElevation = false,
        onClick = {
            listener.invoke(OrdersHistoryActions.OrderClicked(order.order))
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .padding(8.dp)
                    .align(Alignment.CenterStart)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_calendar),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    TextContentMB(order.dateOrder)
                }
                TextContentMSB(
                    stringResource(
                        R.string.order_recap_number,
                        order.order.orderNumber
                    ) + " - " + quantityStringResource(
                        R.plurals.op_cart_header_product_number,
                        order.order.itemCount,
                        order.order.itemCount
                    ),
                    modifier = Modifier.padding(start = 44.dp)
                )
                Row(
                    horizontalArrangement = Arrangement.Absolute.spacedBy(16.dp),
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Image(
                        painter = painterResource(id = order.deliveryIcon),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    TextContentMSB(order.storeName)
                }
                TextContentMB(
                    order.orderStatus,
                    color = order.order.toStatusColorRes(),
                    modifier = Modifier.padding(start = 44.dp)
                )
            }
            TextTitle1(
                order.price,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(8.dp)
            )
        }
    }
}
