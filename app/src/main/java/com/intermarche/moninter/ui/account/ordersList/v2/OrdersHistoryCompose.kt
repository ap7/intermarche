package com.intermarche.moninter.ui.account.ordersList.v2

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.ScrollableTabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.pager.ExperimentalPagerApi
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.pagerTabIndicatorOffset
import com.google.accompanist.pager.rememberPagerState
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.ordersList.v2.itm.OrdersHistoryItm
import com.intermarche.moninter.ui.account.ordersList.v2.itm.OrdersHistoryViewModel
import com.intermarche.moninter.ui.account.ordersList.v2.mkp.MkpHistoryViewModel
import com.intermarche.moninter.ui.account.ordersList.v2.mkp.OrdersMkpHistory
import com.intermarche.moninter.ui.account.ordersList.v2.tickets.TicketsHistory
import com.intermarche.moninter.ui.account.ordersList.v2.tickets.TicketsHistoryViewModel
import com.intermarche.moninter.ui.designsystem.ItmTab
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalPagerApi::class, kotlinx.coroutines.InternalCoroutinesApi::class)
@Composable
fun OrdersHistoryComposeScreen(
    itmViewModel: OrdersHistoryViewModel,
    mkpViewModel: MkpHistoryViewModel,
    ticketsViewModel: TicketsHistoryViewModel,
    listener: (action: OrdersHistoryActions) -> Unit,
) {
    val itmUiState = itmViewModel.ordersHistory.collectAsStateWithLifecycle().value
    val mkpUiState = mkpViewModel.ordersHistory.collectAsStateWithLifecycle().value
    val ticketsUiState = ticketsViewModel.ticketsHistory.collectAsStateWithLifecycle().value

    val pages = arrayListOf(stringResource(id = R.string.orders_list_intermarcher))
    if (itmUiState.ticketEnabled) pages.add(stringResource(id = R.string.orders_list_tickets))
    if (itmUiState.mkpEnabled) pages.add(stringResource(id = R.string.orders_list_marketPlace))

    Column {
        val scope = rememberCoroutineScope()
        val pagerState = rememberPagerState()
        ScrollableTabRow(
            selectedTabIndex = pagerState.currentPage,
            contentColor = ItmColors.primary,
            edgePadding = 0.dp,
            backgroundColor = ItmColors.white,
            indicator = { tabPositions ->
                TabRowDefaults.Indicator(
                    Modifier.pagerTabIndicatorOffset(pagerState, tabPositions),
                )
            },
            // Mandatory +1 zIndex to draw the TabRow above the PullRefreshIndicator
            // otherwise the indicator is always visible
            modifier = Modifier
                .fillMaxWidth()
                .zIndex(1f),
        ) {
            pages.forEachIndexed { index, title ->
                ItmTab(
                    text = title.uppercase(),
                    selected = pagerState.currentPage == index,
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    },
                )
            }
        }
        HorizontalPager(
            count = pages.size,
            state = pagerState,
        ) { page ->
            when (page) {
                0 -> {
                    OrdersHistoryItm(itmUiState, listener)
                }

                1 -> {
                    if (itmUiState.ticketEnabled) {
                        TicketsHistory(ticketsUiState, listener)
                    } else {
                        OrdersMkpHistory(mkpUiState, listener)
                    }
                }

                2 -> {
                    OrdersMkpHistory(mkpUiState, listener)
                }
            }
        }
        LaunchedEffect(
            key1 = itmUiState.currentPagerIndex,
        ) {
            if (itmUiState.currentPagerIndex != -1) {
                pagerState.animateScrollToPage(itmUiState.currentPagerIndex)
            }
        }
    }
}

@Composable
fun ItmOrdersHistoryOnlyScreen(
    itmViewModel: OrdersHistoryViewModel,
    listener: (action: OrdersHistoryActions) -> Unit,
) {
    val itmUiState = itmViewModel.ordersHistory.collectAsStateWithLifecycle().value
    OrdersHistoryItm(itmUiState, listener)
}
