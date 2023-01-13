package com.intermarche.moninter.ui.account.ordersList.v2.tickets

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.ordersList.v2.OrdersHistoryActions
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState

@Composable
fun TicketsHistoryItm(
    listener: (action: OrdersHistoryActions) -> Unit
) {
    EmptyState(
        titleRes = R.string.account_orders_no_history_main_text,
        descRes = R.string.account_orders_no_history_desc,
        imageRef = R.drawable.img_order,
        primaryActionLabelRes = R.string.account_orders_no_history_button,
        primaryAction = { listener.invoke(OrdersHistoryActions.SeePromos) },
        modifier = Modifier.fillMaxSize()
    )
}
