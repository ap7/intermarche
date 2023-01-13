package com.intermarche.moninter.ui.account.ordersList.v2.itm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.resources
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.core.toStatusLabel
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.order.ItmOrdersUseCase
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.ordersList.ItmOrdersFiltersHeaderViewHolder
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.order.itm.toPickUpDateTimeLabel
import com.intermarche.moninter.utils.PriceFormatter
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
        if (BuildConfig.FLAVOR == "pt") {
            _ordersHistory.update {
                it.copy(mkpEnabled = false)
            }
        }
    }

    private val listTemporality by lazy {
        ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters.values().toList()
            .mapIndexed { pos, filter ->
                val listArgs = when (filter) {
                    ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters.LAST_YEAR,
                    ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters.YEAR_N_MINUS_2,
                    ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters.YEAR_N_MINUS_3 ->
                        listOf(filter.value)
                    else -> emptyList()
                }
                pos to LabelHolder.StringResData(filter.textRes, listArgs)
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
                itmOrdersLoaded(listOrders)
            }.onFailure {
                _ordersHistory.value = _ordersHistory.value.copy(
                    listOrders = State.Error(
                        it
                    )
                )
            }
        }
    }

    private fun itmOrdersLoaded(orders: List<OrderPlaced>) {
        viewModelScope.launch(backgroundDispatcher) {
            _ordersHistory.value = _ordersHistory.value.copy(
                listOrders = State.Success(
                    orders.map {
                        OrderItmUIData(
                            fullStoreName(it.store?.model, it.store?.city),
                            it.toPickUpDateTimeLabel(at = resources.getString(R.string.at)),
                            PriceFormatter.format(price = it.totalPaid ?: 0.0),
                            it.deliveryMethod.toImageRes(),
                            it.toStatusLabel(null),
                            it
                        )
                    }
                ),
                temporality = listTemporality
            )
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
}

data class OrderItmUIData(
    val storeName: String,
    val dateOrder: String,
    val price: String,
    val deliveryIcon: Int,
    val orderStatus: String,
    val order: OrderPlaced
)

data class OrdersHistoryUIData(
    val mkpEnabled: Boolean = true,
    val ticketEnabled: Boolean = true,
    val listOrders: State<List<OrderItmUIData>> = loading(),
    val temporality: List<Pair<Int, LabelHolder.StringResData>> = emptyList(),
    val temporalityPosSelected: Int = 0
)
