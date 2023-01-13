package com.intermarche.moninter.ui.account.ordersList.v2.mkp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.core.shouldShowDateIndicative
import com.intermarche.moninter.core.toImageResource
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.account.OrderPlacedPageUseCase
import com.intermarche.moninter.domain.order.OrderPlacedV2
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.order.mkp.isDataAvailableToShowDateIndicative
import com.intermarche.moninter.utils.runSuspendCatching
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await

class MkpHistoryViewModelFactory(
    val orderPlacedPageUseCase: OrderPlacedPageUseCase
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MkpHistoryViewModel(orderPlacedPageUseCase) as T
    }
}

class MkpHistoryViewModel(
    val useCase: OrderPlacedPageUseCase,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _ordersHistory = MutableStateFlow(MkpHistoryUIData())
    val ordersHistory: StateFlow<MkpHistoryUIData> = _ordersHistory

    private var totalOrder: Int = -1
    private var totalOrderLoaded: Int = 0

    fun getMkpOrders() {
        viewModelScope.launch(backgroundDispatcher) {
            if (totalOrder == -1 || totalOrderLoaded < totalOrder) {
                runSuspendCatching {
                    val newPage = _ordersHistory.value.currentPage + 1
                    val oldList = getCurrentList().toMutableList()
                    val newList = useCase.getNextPage(newPage).await()
                    oldList.addAll(newList.ordersPlaced)
                    _ordersHistory.value = _ordersHistory.value.copy(
                        listOrders = State.Success(oldList.map { prepareOrderUiData(it) }),
                        currentPage = newPage
                    )
                    totalOrder = newList.total
                    totalOrderLoaded += newList.size
                }.onFailure {
                    _ordersHistory.value = _ordersHistory.value.copy(
                        listOrders = State.Error(
                            it
                        )
                    )
                }
            }
        }
    }

    private fun prepareOrderUiData(order: OrderPlacedV2): MkpHistoryOrderUIData {
        if (order is OrderPlacedV2Created) {
            val shippingVisible = order.status.shouldShowDateIndicative() &&
                order.isDataAvailableToShowDateIndicative()
            val deliveryIcon = order.shippingDetails?.shippingTypeEnum?.toImageResource() ?: 0
            return MkpHistoryOrderUIData(
                order,
                shippingVisible,
                deliveryIcon,
                order.status.hasMoreDataToShow to order.id
            )
        }

        return MkpHistoryOrderUIData(order)
    }

    private fun getCurrentList(): List<OrderPlacedV2> =
        (_ordersHistory.value.listOrders as? State.Success<List<OrderPlacedV2>>)?.data
            ?: emptyList()
}

data class MkpHistoryOrderUIData(
    val order: OrderPlacedV2,
    val shippingVisible: Boolean = false,
    val deliveryIcon: Int? = null,
    val detailAllowed: Pair<Boolean, String> = false to ""
)

data class MkpHistoryUIData(
    val listOrders: State<List<MkpHistoryOrderUIData>> = loading(),
    val currentPage: Int = 0
)
