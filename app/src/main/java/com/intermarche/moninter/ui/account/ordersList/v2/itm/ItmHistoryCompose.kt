package com.intermarche.moninter.ui.account.ordersList.v2.itm

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.ordersList.v2.CellOrderHistory
import com.intermarche.moninter.ui.account.ordersList.v2.OrdersHistoryActions
import com.intermarche.moninter.ui.designsystem.ItmDropdownOutlinedField
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.designsystem.organisms.ErrorState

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
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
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
    orders: List<OrderItmSegmentUIData>,
    listener: (action: OrdersHistoryActions) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(ItmColors.blueGrey)
    ) {
        orders.forEach { (type, listOrders) ->
            item {
                TextContentSB(
                    labelRes = type,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ItmColors.blueGrey)
                        .padding(start = 16.dp, end = 16.dp, bottom = 8.dp, top = 12.dp)
                )
            }
            items(items = listOrders) { order ->
                CellOrderHistory(order.uiData) {
                    listener.invoke(OrdersHistoryActions.OrderClicked(order.order))
                }
            }
        }
    }
}
