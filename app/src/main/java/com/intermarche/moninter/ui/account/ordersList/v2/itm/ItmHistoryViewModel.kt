package com.intermarche.moninter.ui.account.ordersList.v2.itm

import androidx.annotation.VisibleForTesting
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toStatusLabel
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.order.ItmOrdersUseCase
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.isActive
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.AppVariantConfig
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.management.OrdersRedirectionType
import com.intermarche.moninter.ui.account.ordersList.ItmOrdersFiltersHeaderViewHolder
import com.intermarche.moninter.ui.account.ordersList.v2.CellOrderDataUi
import com.intermarche.moninter.ui.account.ordersList.v2.CellOrderStatusType
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.capitalize
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.runSuspendCatching
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await

class OrdersHistoryViewModelFactory(
    val itmOrdersUseCase: ItmOrdersUseCase
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return OrdersHistoryViewModel(itmOrdersUseCase) as T
    }
}

class OrdersHistoryViewModel(
    val itmOrdersUseCase: ItmOrdersUseCase,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _ordersHistory = MutableStateFlow(OrdersHistoryUIData())
    val ordersHistory: StateFlow<OrdersHistoryUIData> = _ordersHistory

    init {
        _ordersHistory.update {
            it.copy(
                mkpEnabled = AppVariantConfig.isMkpEnabled,
                ticketEnabled = FeatureFlippingConfig.isOrdersTicketsEnabled() &&
                    !itmOrdersUseCase.isUserProfessional()
            )
        }
    }

    private val listTemporality by lazy {
        ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters.values().toList()
            .mapIndexed { pos, filter ->
                when (filter) {
                    ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters.LAST_YEAR,
                    ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters.YEAR_N_MINUS_2,
                    ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters.YEAR_N_MINUS_3 ->
                        pos to stringRes(filter.textRes, filter.value)
                    else -> pos to stringRes(filter.textRes)
                }
            }
    }

    fun getItmOrders() {
        viewModelScope.launch(backgroundDispatcher) {
            val currentTimeSelected =
                ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters
                    .values()[_ordersHistory.value.temporalityPosSelected]
            val request = if (currentTimeSelected.isMonth) {
                itmOrdersUseCase.getItmOrdersForSelectedMonths(currentTimeSelected.value)
            } else itmOrdersUseCase.getItmOrdersForSelectedYear(currentTimeSelected.value)
            runSuspendCatching {
                val listOrders = request.await()
                itmOrdersLoaded(listOrders, currentTimeSelected)
            }.onFailure {
                _ordersHistory.value = _ordersHistory.value.copy(
                    listOrders = State.Error(
                        it
                    )
                )
            }
        }
    }

    @VisibleForTesting
    fun itmOrdersLoaded(
        orders: List<OrderPlaced>,
        time: ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters
    ) {
        viewModelScope.launch(backgroundDispatcher) {
            val emptyStateWording = if (time.isMonth) {
                stringRes(R.string.account_orders_no_history_main_text_months, time.value)
            } else {
                stringRes(R.string.account_orders_no_history_main_text_years, time.value)
            }
            _ordersHistory.value = _ordersHistory.value.copy(
                listOrders = State.Success(
                    createOrdersSections(
                        orders.map { order ->
                            createUiState(order)
                        }.partition {
                            it.order.isActive
                        }
                    )
                ),
                temporality = listTemporality,
                emptyStateWording = emptyStateWording
            )
        }
    }

    @VisibleForTesting
    fun createOrdersSections(
        pair: Pair<List<OrderItmUIData>,
            List<OrderItmUIData>>
    ): List<OrderItmSegmentUIData> {
        val list: ArrayList<OrderItmSegmentUIData> = arrayListOf()
        if (pair.first.isNotEmpty()) {
            list.add(OrderItmSegmentUIData(R.string.account_orders_ongoing, pair.first))
        }
        if (pair.second.isNotEmpty()) {
            list.add(OrderItmSegmentUIData(R.string.account_orders_history, pair.second))
        }
        return list
    }

    @VisibleForTesting
    fun createUiState(order: OrderPlaced) = OrderItmUIData(
        CellOrderDataUi(
            Pair(
                getOrderStatusType(order),
                LabelHolder.StringData(order.toStatusLabel(null))
            ),
            order.store?.city ?: "",
            order.creationDateTime.format(
                DateFormatter.ticketsDateFormatter.withLocale(
                    countryLocale
                )
            ).capitalize(),
            order.creationDateTime.format(
                DateFormatter.ticketsTimeFormatter.withLocale(
                    countryLocale
                )
            ).capitalize(),
            order.orderNumber,
            order.itemCount,
            PriceFormatter.format(price = order.totalPaid ?: 0.0),
            false,
            order.store?.model ?: ""
        ),
        order
    )

    @VisibleForTesting
    fun getOrderStatusType(orderPlaced: OrderPlaced): CellOrderStatusType =
        when (orderPlaced.status) {
            OrderPlaced.Status.DENIED, OrderPlaced.Status.CONTACT_STORE -> {
                CellOrderStatusType.ERROR
            }
            OrderPlaced.Status.IN_PREPARATION, OrderPlaced.Status.IN_DELIVERY,
            OrderPlaced.Status.CONFIRMED -> {
                CellOrderStatusType.WARNING
            }
            OrderPlaced.Status.CANCELED -> {
                CellOrderStatusType.DISABLED
            }
            else -> {
                CellOrderStatusType.POSITIVE
            }
        }

    fun temporalityChanged(pos: Int) {
        viewModelScope.launch(backgroundDispatcher) {
            if (pos != _ordersHistory.value.temporalityPosSelected) {
                _ordersHistory.value = _ordersHistory.value.copy(
                    listOrders = loading(),
                    temporalityPosSelected = pos
                )
                getItmOrders()
            }
        }
    }

    fun updateStartingPage(
        redirection: OrdersRedirectionType,
        mkpEnabled: Boolean = AppVariantConfig.isMkpEnabled
    ) {
        viewModelScope.launch(backgroundDispatcher) {
            val ticketEnabled = FeatureFlippingConfig.isOrdersTicketsEnabled() &&
                !itmOrdersUseCase.isUserProfessional()
            val index = when (redirection) {
                OrdersRedirectionType.RECEIPTS -> if (ticketEnabled) 1 else 0
                OrdersRedirectionType.MKP -> if (mkpEnabled) if (ticketEnabled) 2 else 1 else 0
                OrdersRedirectionType.ORDERS,
                OrdersRedirectionType.NONE -> 0
            }
            if (index > 0) {
                _ordersHistory.value = _ordersHistory.value.copy(
                    currentPagerIndex = index
                )
            }
        }
    }
}

data class OrderItmUIData(
    val uiData: CellOrderDataUi,
    val order: OrderPlaced
)

data class OrderItmSegmentUIData(
    val titleRes: Int,
    val orderUi: List<OrderItmUIData>
)

data class OrdersHistoryUIData(
    val currentPagerIndex: Int = -1,
    val mkpEnabled: Boolean = true,
    val ticketEnabled: Boolean = true,
    val listOrders: State<List<OrderItmSegmentUIData>> = loading(),
    val temporality: List<Pair<Int, LabelHolder>> = emptyList(),
    val temporalityPosSelected: Int = 0,
    val emptyStateWording: LabelHolder = stringRes(R.string.account_orders_no_history_main_text)
)
