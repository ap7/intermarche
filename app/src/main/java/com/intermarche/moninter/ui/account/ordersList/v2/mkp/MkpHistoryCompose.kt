package com.intermarche.moninter.ui.account.ordersList.v2.mkp

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toStatusLabel
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.order.ORDER_STATUS
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.domain.order.OrderPlacedV2MinimInfo
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.ordersList.v2.OrdersHistoryActions
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.primary
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.designsystem.organisms.ErrorState
import com.intermarche.moninter.ui.designsystem.utils.OnBottomReached
import com.intermarche.moninter.ui.designsystem.utils.quantityStringResource
import com.intermarche.moninter.utils.PriceFormatter
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

@Composable
fun OrdersMkpHistory(
    orders: MkpHistoryUIData,
    listener: (action: OrdersHistoryActions) -> Unit
) {
    when (orders.listOrders) {
        is State.Success -> {
            val ordersReceived = orders.listOrders.data
            if (ordersReceived.isEmpty()) {
                EmptyState(
                    titleRes = R.string.account_mkp_orders_no_history_main_text,
                    descRes = R.string.account_orders_no_history_desc,
                    imageRef = R.drawable.img_order,
                    primaryActionLabelRes = R.string.account_orders_no_history_button,
                    primaryAction = { listener.invoke(OrdersHistoryActions.SeePromos) },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                MkpHistoryItmList(ordersReceived, listener)
            }
        }
        is State.Error -> {
            ErrorState(
                titleRef = R.string.error_title,
                descRef = R.string.error_tech_message,
                onClickPrimaryAction = { listener.invoke(OrdersHistoryActions.RetryMkpOrders) }
            )
        }
        is State.Loading -> {
            ItmLoaderLarge()
        }
    }
}

@Composable
fun MkpHistoryItmList(
    orders: List<MkpHistoryOrderUIData>,
    listener: (action: OrdersHistoryActions) -> Unit,
) {
    val listState = rememberLazyListState()
    LazyColumn(
        state = listState,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(ItmColors.blueGrey)
    ) {
        items(
            items = orders
        ) { order ->
            MkpHistoryItmCell(order, listener)
        }
    }
    listState.OnBottomReached {
        listener.invoke(OrdersHistoryActions.SeeMoreMkpOrders)
    }
}

@Composable
fun MkpHistoryItmCell(
    orderUiData: MkpHistoryOrderUIData,
    listener: (action: OrdersHistoryActions) -> Unit,
) {
    val order = orderUiData.order
    ItmCard(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth(),
        withElevation = false,
        onClick = {
            if (orderUiData.detailAllowed.first) {
                listener.invoke(OrdersHistoryActions.MkpClicked(orderUiData.detailAllowed.second))
            }
        }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            when (order) {
                is OrderPlacedV2Created -> {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.align(Alignment.TopStart)
                        ) {
                            TextContentLB(
                                stringResource(R.string.order_recap_number, order.id)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = spacedBy(8.dp),
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_content_panier),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                TextContentMR(
                                    quantityStringResource(
                                        R.plurals.op_cart_header_product_number,
                                        order.items.size,
                                        order.items.size
                                    )
                                )
                            }
                            TextContentMB(labelRes = R.string.mkp_detail_title_four_section)
                            TextContentMR(order.seller.name)
                            if (orderUiData.shippingVisible) {
                                TextContentMB(order.shippingDetails?.label)
                                order.shippingDetails?.leadTimeToShipDate?.let {
                                    TextContentMR(stringResource(R.string.recap_date_from, it))
                                }
                            }
                        }
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            TextContentMB(
                                labelRes = order.status.toStatusLabel(),
                                color = Color(order.status.color)
                            )
                            TextContentLB(PriceFormatter.format(price = order.amount))
                        }
                    }
                }
                is OrderPlacedV2MinimInfo -> {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.align(Alignment.TopStart)
                        ) {
                            TextContentLB(
                                stringResource(
                                    id = R.string.order_recap_number,
                                    order.id
                                )
                            )
                            TextContentMR(labelRes = R.string.order_aborted_info)
                        }
                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            TextContentMB(
                                labelRes = order.status.toStatusLabel(),
                                color = primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun MkpHistoryItmCellPreview() {
    MonInterTheme {
        MkpHistoryItmCell(
            MkpHistoryOrderUIData(
                OrderPlacedV2Created(
                    "123456",
                    ORDER_STATUS.CANCELED,
                    15.5,
                    ZonedDateTime.parse(
                        "2017-03-04T10:30:00+01:00",
                        DateTimeFormatter.ISO_OFFSET_DATE_TIME
                    ),
                    SynchronizedItems.CartSeller("", "Nom vendeur", null),
                    null,
                    null,
                    null,
                    4,
                    emptyList(),
                    emptyList(),
                    null
                )
            )
        ) { }
    }
}
