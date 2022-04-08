package com.intermarche.moninter.ui.account.ordersList

import android.content.Context
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.LayoutManager
import com.intermarche.moninter.R.drawable
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.account.OrderPlacedPageUseCase
import com.intermarche.moninter.domain.order.ORDER_STATUS.UNKNOWN
import com.intermarche.moninter.domain.order.OrderPlacedV2
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.domain.order.OrderPlacedV2MinimInfo
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.GetRemoteOrderStatusConfigUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ListHeaderViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class MarketPlaceOrdersListFragmentViewModel(
    private val orderPlacedPageUseCase: OrderPlacedPageUseCase,
    private val remoteOrderStatusConfigUseCase: GetRemoteOrderStatusConfigUseCase
) : ViewModel() {
    val disposables: CompositeDisposable = CompositeDisposable()
    var pageIndex = 0
    var totalOrder = -1
    var totalOrderLoaded = 0
    val models: ObservableArrayList<AutobindedViewModel> = ObservableArrayList()
    val emptyStateViewModel: ObservableField<EmptyStateViewModel> = ObservableField()
    private val orderPlacedLoaded: MutableList<OrderPlacedV2> = mutableListOf()
    val isLoading: ObservableBoolean = ObservableBoolean(false)
    private val _userActions = MutableLiveData<UserActions>()
    val userActions: LiveData<UserActions> = _userActions

    fun getLayoutManager(context: Context): LayoutManager {
        return LinearLayoutManager(context, RecyclerView.VERTICAL, false)
    }

    fun onLastPositionReached() {
        getNextPage()
    }

    fun onRefresh() {
        Timber.e("onRefresh")
        pageIndex = 0
        totalOrder = -1
        totalOrderLoaded = 0
        orderPlacedLoaded.clear()
        getNextPage()
    }

    fun getNextPage() {
        if (totalOrder == -1 || totalOrderLoaded < totalOrder) {
            isLoading.set(true)
            disposables += orderPlacedPageUseCase.getNextPage(
                page = pageIndex + 1
            )
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                    {
                        isLoading.set(false)
                        pageIndex = it.page
                        totalOrder = it.total
                        totalOrderLoaded += it.size
                        orderPlacedLoaded.addAll(it.ordersPlaced)
                        processList()
                    }, {
                    isLoading.set(false)
                    if (orderPlacedLoaded.isEmpty()) {
                        models.clear()
                        emptyStateViewModel.set(
                            EmptyStateViewModel(
                                titleRes = it.toCommonErrorStringRes(),
                                actions = listOf(
                                    ActionViewModel(string.retry, { getNextPage() })
                                )
                            )
                        )
                    }
                    Timber.e(it.toString())
                }
                )
        }
    }

    private fun processList() {
        if (orderPlacedLoaded.none { it.status != UNKNOWN }) {
            emptyStateViewModel.set(
                EmptyStateViewModel(
                    titleRes = string.account_mkp_orders_no_history_main_text,
                    imageRes = drawable.img_order,
                    infoRes = string.account_orders_no_history_desc,
                    actions = listOf(
                        ActionViewModel(
                            actionRes = string.account_orders_no_history_button,
                            onClick = {
                                _userActions.postValue(UserActions.GoToPromo)
                            }
                        )
                    )
                )
            )
        } else {
            val pendingOrdersLoaded = orderPlacedLoaded.filter { it.status.isPending == true }
            val historicOrderLoaded: List<OrderPlacedV2> =
                orderPlacedLoaded.filter { it.status.isPending == false }
            val localModels: MutableList<AutobindedViewModel> = mutableListOf()
            if (pendingOrdersLoaded.isNotEmpty()) {
                localModels.add(ListHeaderViewModel(string.account_orders_ongoing))
                localModels.addAll(pendingOrdersLoaded.map { it.toViewHolder() })
            }
            if (historicOrderLoaded.isNotEmpty()) {
                localModels.add(ListHeaderViewModel(string.account_orders_history))
                localModels.addAll(historicOrderLoaded.map { it.toViewHolder() })
            }
            models.clear()
            models.addAll(localModels)
            if (emptyStateViewModel.get() != null) {
                emptyStateViewModel.set(null)
            }
        }
    }

    private fun OrderPlacedV2.toViewHolder(): AutobindedViewModel {
        val orderStatusConfig = remoteOrderStatusConfigUseCase.remoteOrderStatusConfig
        return when (this) {
            is OrderPlacedV2Created -> OrderPlacedItemViewHolder(
                orderPlaced = this,
                remoteOrderStatusConfig = orderStatusConfig,
                clickOnMkpCommand = {
                    _userActions.postValue(UserActions.ShowMkpOrderDetails(it))
                }
            )
            is OrderPlacedV2MinimInfo -> OrderPlacedCreationInProgressItemView(
                this,
                orderStatusConfig
            )
        }
    }

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }

    sealed class UserActions {
        object GoToPromo : UserActions()
        data class ShowMkpOrderDetails(
            val orderPlacedV2Created: OrderPlacedV2Created
        ) : UserActions()
    }
}
