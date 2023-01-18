package com.intermarche.moninter.ui.account.ordersList.v2.tickets

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.ordersList.v2.OrdersHistoryActions
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle1
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.designsystem.organisms.ErrorState

@Composable
fun TicketsHistory(
    orders: TicketsHistoryUIData,
    listener: (action: OrdersHistoryActions) -> Unit
) {
    when (orders.listTickets) {
        is State.Success -> {
            val tickets = orders.listTickets.data
            if (tickets.isEmpty()) {
                EmptyState(
                    titleRes = R.string.account_orders_no_history_main_text,
                    descRes = R.string.account_orders_no_history_desc,
                    imageRef = R.drawable.img_order,
                    primaryActionLabelRes = R.string.account_orders_no_history_button,
                    primaryAction = { listener.invoke(OrdersHistoryActions.SeePromos) },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                TicketsHistoryList(tickets, listener)
            }
        }
        is State.Error -> {
            ErrorState(
                titleRef = R.string.error_title,
                descRef = R.string.error_tech_message,
                onClickPrimaryAction = { listener.invoke(OrdersHistoryActions.RetryTicketsOrders) }
            )
        }
        is State.Loading -> {
            ItmLoaderLarge()
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TicketsHistoryList(
    tickets: Map<String, List<TicketDetailHistoryUIData>>,
    listener: (action: OrdersHistoryActions) -> Unit
) {
    LazyColumn(
        verticalArrangement = spacedBy(1.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(ItmColors.blueGrey)
    ) {
        tickets.forEach { (date, listTickets) ->
            stickyHeader {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ItmColors.blueGrey)
                ) {
                    Spacer(modifier = Modifier.height(4.dp))
                    TextContentSB(
                        date,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
            items(items = listTickets) { ticket ->
                TicketsHistoryCell(
                    ticket,
                    listener,
                    Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun TicketsHistoryCell(
    ticket: TicketDetailHistoryUIData,
    listener: (action: OrdersHistoryActions) -> Unit,
    modifier: Modifier
) {
    ItmCard(
        modifier = modifier.fillMaxWidth(),
        withElevation = false,
        onClick = {
            listener.invoke(OrdersHistoryActions.TicketClicked(""))
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            Column(
                verticalArrangement = spacedBy(8.dp),
                modifier = Modifier
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .align(Alignment.CenterStart)
            ) {
                Row(
                    horizontalArrangement = spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_tickets_calendar),
                        contentDescription = null,
                        modifier = Modifier.size(12.dp)
                    )
                    TextContentMB(
                        stringResource(
                            R.string.account_tickets_at,
                            ticket.dateFormatted,
                            ticket.timeFormatted
                        )
                    )
                }
                Row(
                    horizontalArrangement = spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_tickets_loc),
                        contentDescription = null,
                        modifier = Modifier
                            .size(12.dp)
                    )
                    TextContentMSB(ticket.pdvName)
                }
            }
            TextTitle1(
                ticket.price,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(8.dp)
            )
        }
    }
}

private val ticketPreview = TicketDetailHistoryUIData(
    "Hyper Amberieu en Bugey",
    "Mercreddi 17/06/2022",
    "9h58",
    "21,57€",
    "Juin 2022"
)

private val ticketPreview2 = TicketDetailHistoryUIData(
    "Hyper Amberieu en Bugey",
    "Mercreddi 17/06/2022",
    "9h58",
    "21,57€",
    "Mai 2022"
)

private val ticketPreview3 = TicketDetailHistoryUIData(
    "Hyper Amberieu en Bugey",
    "Mercreddi 17/06/2022",
    "9h58",
    "21,57€",
    "Avril 2022"
)

private val listTickets = listOf(ticketPreview, ticketPreview, ticketPreview2, ticketPreview3)

@Preview
@Composable
fun TicketsHistoryCellPreview() {
    MonInterTheme {
        TicketsHistoryCell(ticketPreview, {
        }, Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
    }
}

@Preview
@Composable
fun TicketsHistoryListPreview() {
    MonInterTheme {
        TicketsHistoryList(
            listTickets.groupBy {
                it.monthSegment
            }
        ) {
        }
    }
}
