package com.intermarche.moninter.ui.account.ordersList.v2.tickets

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.BottomSheetScaffold
import androidx.compose.material.BottomSheetState
import androidx.compose.material.BottomSheetValue
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesBottomSheetContent
import com.intermarche.moninter.ui.account.ordersList.v2.CellOrderHistory
import com.intermarche.moninter.ui.account.ordersList.v2.OrdersHistoryActions
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.designsystem.organisms.ErrorState
import com.intermarche.moninter.ui.designsystem.utils.OnBottomReached
import com.intermarche.moninter.ui.designsystem.utils.PullRefreshBox
import com.intermarche.moninter.ui.designsystem.utils.htmlRes

@Composable
fun TicketsHistory(
    orders: TicketsHistoryUIData,
    listener: (action: OrdersHistoryActions) -> Unit,
) {
    when (orders.listTickets) {
        is State.Success -> {
            val tickets = orders.listTickets.data
            if (tickets.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ItmColors.blueGrey),
                ) {
                    if (orders.cardStatus is LoyaltyStatus.Card) {
                        val cardWording = if (orders.cardNumber.isNotBlank()) {
                            stringResource(
                                id = R.string.account_tickets_no_tickets_desc_card,
                                orders.cardNumber,
                            )
                        } else {
                            ""
                        }
                        EmptyState(
                            titleRes = R.string.account_tickets_no_tickets,
                            descResData = htmlRes(R.string.account_tickets_no_tickets_desc, cardWording),
                            imageRef = R.drawable.ic_contact_receipts,
                            modifier = Modifier.background(ItmColors.blueGrey),
                        )
                    } else {
                        TicketsHistoryEmptyNoCard(orders.cardStatus, listener)
                    }
                }
            } else {
                PullRefreshBox(
                    orders.refreshing,
                    {
                        listener.invoke(OrdersHistoryActions.RetryTicketsOrders)
                    },
                    {
                        TicketsHistoryList(tickets, listener)
                    },
                    Modifier.fillMaxSize(),
                )
            }
        }
        is State.Error -> {
            if (orders.listTickets.throwable.message.toString().contains("NOT_FOUND_LIMPIDIUS_CUSTOMER") ||
                orders.listTickets.throwable.message.toString().contains("NOT_FOUND_GLOBAL_ID")
            ) {
                ErrorState(
                    titleRef = R.string.account_tickets_error_no_retry,
                    descRef = R.string.account_tickets_error_no_retry_desc,
                    imageRef = null,
                    onClickPrimaryAction = { listener.invoke(OrdersHistoryActions.SupportLink) },
                    modifier = Modifier.background(ItmColors.blueGrey),
                    primaryActionLabelRef = R.string.account_tickets_error_no_retry_action,
                )
            } else {
                ErrorState(
                    titleRef = R.string.error_title,
                    descRef = R.string.error_tech_message,
                    imageRef = null,
                    onClickPrimaryAction = { listener.invoke(OrdersHistoryActions.RetryTicketsOrders) },
                    modifier = Modifier.background(ItmColors.blueGrey),
                )
            }
        }
        is State.Loading -> {
            ItmLoaderLarge()
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun TicketsHistoryEmptyNoCard(
    cardStatus: LoyaltyStatus,
    listener: (action: OrdersHistoryActions) -> Unit,
) {
    val bottomSheetScaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = BottomSheetState(BottomSheetValue.Collapsed),
    )
    BottomSheetScaffold(
        scaffoldState = bottomSheetScaffoldState,
        sheetContent = {
            AccountAdvantagesBottomSheetContent(
                cardStatus,
                {
                    listener.invoke(OrdersHistoryActions.CardCreate)
                },
                {
                    listener.invoke(OrdersHistoryActions.CardLink)
                },
                {
                    listener.invoke(OrdersHistoryActions.CardAdvantages)
                },
                true,
            )
        },
        sheetPeekHeight = 144.dp,
    ) {
        EmptyState(
            titleRes = R.string.account_tickets_no_tickets_no_card,
            descResData = htmlRes(R.string.account_tickets_no_tickets_no_card_desc),
            imageRef = R.drawable.ic_contact_receipts,
            modifier = Modifier
                .background(ItmColors.blueGrey)
                .padding(bottom = 64.dp),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TicketsHistoryList(
    tickets: Map<String, List<TicketDetailHistoryUIData>>,
    listener: (action: OrdersHistoryActions) -> Unit,
) {
    val listState = rememberLazyListState()
    LazyColumn(
        state = listState,
        verticalArrangement = spacedBy(1.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(ItmColors.blueGrey),
    ) {
        tickets.forEach { (date, listTickets) ->
            stickyHeader {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ItmColors.blueGrey),
                ) {
                    Spacer(modifier = Modifier.height(4.dp))
                    TextContentSB(
                        date,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }
            items(items = listTickets) { ticket ->
                CellOrderHistory(ticket.uiData) {
                    listener.invoke(OrdersHistoryActions.TicketClicked(ticket.ticket))
                }
            }
        }
    }
    listState.OnBottomReached {
        listener.invoke(OrdersHistoryActions.SeeMoreTicketsOrders)
    }
}
