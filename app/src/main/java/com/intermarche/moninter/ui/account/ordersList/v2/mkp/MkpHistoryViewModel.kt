package com.intermarche.moninter.ui.account.ordersList.v2.mkp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toStatusLabel
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.account.OrderPlacedPageUseCase
import com.intermarche.moninter.domain.order.ORDER_STATUS
import com.intermarche.moninter.domain.order.OrderPlacedV2
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.domain.order.OrderPlacedV2MinimInfo
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.ordersList.v2.CellOrderDataUi
import com.intermarche.moninter.ui.account.ordersList.v2.CellOrderStatusType
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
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
                        listOrders = State.Success(
                            createOrderSections(oldList.map { prepareOrderUiData(it) })
                        ),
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

    private fun createOrderSections(
        listOrders: List<MkpHistoryOrderUIData>
    ): List<MkpHistoryOrderSegmentUIData> {
        val list: ArrayList<MkpHistoryOrderSegmentUIData> = arrayListOf()
        val pair = listOrders.partition {
            it.order.status.isPending ?: false
        }
        if (pair.first.isNotEmpty()) {
            list.add(
                MkpHistoryOrderSegmentUIData(R.string.account_orders_ongoing, pair.first)
            )
        }
        if (pair.second.isNotEmpty()) {
            list.add(
                MkpHistoryOrderSegmentUIData(R.string.account_orders_history, pair.second)
            )
        }
        return list
    }

    private fun prepareOrderUiData(order: OrderPlacedV2): MkpHistoryOrderUIData {
        return when (order) {
            is OrderPlacedV2Created -> {
                MkpHistoryOrderUIData(
                    CellOrderDataUi(
                        Pair(
                            getOrderStatusType(order.status),
                            LabelHolder.StringResData(order.status.toStatusLabel(), emptyList())
                        ),
                        order.seller.name ?: "",
                        order.createdDate.format(
                            DateFormatter.ticketsDateFormatter.withLocale(
                                countryLocale
                            )
                        ).capitalize(),
                        order.createdDate.format(
                            DateFormatter.ticketsTimeFormatter.withLocale(
                                countryLocale
                            )
                        ).capitalize(),
                        order.id,
                        order.itemCount,
                        PriceFormatter.format(price = order.amount),
                        true,
                        null
                    ),
                    order,
                    order.status.hasMoreDataToShow to order.id
                )
            }
            is OrderPlacedV2MinimInfo -> {
                val wording = if (order.status == ORDER_STATUS.CREATION_IN_PROGRESS) {
                    LabelHolder.HtmlStringResData(
                        R.string.order_cretion_in_progress_info,
                        emptyList()
                    )
                } else {
                    LabelHolder.StringResData(R.string.order_aborted_info, emptyList())
                }
                MkpHistoryOrderUIData(
                    CellOrderDataUi(
                        Pair(
                            getOrderStatusType(order.status),
                            LabelHolder.StringResData(order.status.toStatusLabel(), emptyList())
                        ),
                        null, null, null, order.id, 0, null, true, null, wording
                    ),
                    order,
                    false to ""
                )
            }
        }
    }

    private fun getOrderStatusType(status: ORDER_STATUS) = when (status) {
        ORDER_STATUS.VALIDATED, ORDER_STATUS.DELIVERED, ORDER_STATUS.PREPARATION_IN_PROGRESS,
        ORDER_STATUS.PREPARED, ORDER_STATUS.REFUNDED, ORDER_STATUS.CLOSED,
        ORDER_STATUS.DELIVERY_IN_PROGRESS
        -> CellOrderStatusType.POSITIVE
        ORDER_STATUS.PENDING, ORDER_STATUS.UNKNOWN, ORDER_STATUS.ABORTED,
        ORDER_STATUS.INCIDENT_OPEN, ORDER_STATUS.CONTACT_STORE, ORDER_STATUS.CREATION_IN_PROGRESS,
        ORDER_STATUS.PENDING_DEBIT, ORDER_STATUS.PENDING_DEBIT_PAYMENT,
        -> CellOrderStatusType.WARNING
        ORDER_STATUS.CANCELED -> CellOrderStatusType.DISABLED
        ORDER_STATUS.REFUSED -> CellOrderStatusType.ERROR
    }

    private fun getCurrentList(): List<OrderPlacedV2> =
        (_ordersHistory.value.listOrders as? State.Success<List<OrderPlacedV2>>)?.data
            ?: emptyList()
}

data class MkpHistoryOrderUIData(
    val uiData: CellOrderDataUi,
    val order: OrderPlacedV2,
    val detailAllowed: Pair<Boolean, String> = false to ""
)

data class MkpHistoryOrderSegmentUIData(
    val titleRes: Int,
    val orderUi: List<MkpHistoryOrderUIData>
)

data class MkpHistoryUIData(
    val listOrders: State<List<MkpHistoryOrderSegmentUIData>> = loading(),
    val currentPage: Int = 0
)
