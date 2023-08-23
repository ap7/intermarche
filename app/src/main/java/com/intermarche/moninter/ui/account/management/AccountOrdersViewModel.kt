package com.intermarche.moninter.ui.account.management

import android.content.Context
import android.view.View
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.recyclerview.widget.DividerItemDecoration
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.core.toStatusColorRes
import com.intermarche.moninter.core.toStatusLabel
import com.intermarche.moninter.domain.order.ItmOrdersUseCase
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.isActive
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.GetRemoteOrderStatusConfigUseCase
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.RemoteOrderStatusConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.account.management.AccountOrdersViewModel.Listener
import com.intermarche.moninter.ui.account.ordersList.ItmOrdersFiltersHeaderViewHolder
import com.intermarche.moninter.ui.order.itm.getStoreLabel
import com.intermarche.moninter.ui.order.itm.toUiOrderInformations
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ListHeaderViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.databinding.observe
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.capitalize
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import org.threeten.bp.format.DateTimeFormatter
import timber.log.Timber

class AccountOrdersViewModelFactory(
    val resources: AndroidResources,
    val context: Context,
    val itmOrdersUseCase: ItmOrdersUseCase,
    val remoteOrderStatusConfigUseCase: GetRemoteOrderStatusConfigUseCase,
) {
    fun supply(isSav: Boolean = false) = if (!isSav) {
        AccountOrdersViewModel(
            resources,
            context,
            itmOrdersUseCase,
            remoteOrderStatusConfigUseCase,
        )
    } else {
        SavOrdersViewModel(
            resources,
            context,
            itmOrdersUseCase,
            remoteOrderStatusConfigUseCase,
        )
    }
}

open class AccountOrdersViewModel(
    val resources: AndroidResources,
    context: Context,
    val itmOrdersUseCase: ItmOrdersUseCase,
    val remoteOrderStatusConfigUseCase: GetRemoteOrderStatusConfigUseCase,
) : ViewModel(), LifecycleObserver {

    // ================================================
    // Listener
    // ================================================

    interface Listener {
        fun onClick(order: OrderPlaced)
    }

    // ================================================
    // Exposed data
    // ================================================

    val ordersViewModel = ObservableArrayList<AutobindedViewModel>()
    val emptyStateViewModel = ObservableField<EmptyStateViewModel>()
    val itemDecoration = listOf(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
    val compositeDisposable = CompositeDisposable()
    val isLoading = ObservableBoolean(false)
    val itmOrdersFiltersHeaderViewHolder = ItmOrdersFiltersHeaderViewHolder()
    private val _onGoToPromoClick = MutableLiveData<Unit>()
    val onGoToPromoClick: LiveData<Unit> = _onGoToPromoClick

    var listener: Listener? = null

    // ================================================
    // Lifecycle
    // ================================================

    init {
        compositeDisposable += itmOrdersFiltersHeaderViewHolder.selectedFilter.observe()
            .subscribe(
                {
                    refreshData()
                },
                { Timber.e(it) },
            )
    }

    fun refreshData() {
        compositeDisposable += getFetchOrdersObservable()
            .doOnSubscribe { isLoading.set(true) }
            .doFinally { isLoading.set(false) }
            .subscribe(
                ::onOrdersLoaded,
                ::onError,
            )
    }

    private fun getFetchOrdersObservable(): Single<List<OrderPlaced>> {
        val selectedFilter = itmOrdersFiltersHeaderViewHolder.selectedFilter.get()
        return selectedFilter?.let {
            val dateValue = it.value
            if (it.isMonth) {
                itmOrdersUseCase.getItmOrdersForSelectedMonths(dateValue)
            } else {
                itmOrdersUseCase.getItmOrdersForSelectedYear(dateValue)
            }
        } ?: itmOrdersUseCase.getItmOrdersForSelectedMonths()
    }

    open fun onOrdersLoaded(orders: List<OrderPlaced>) {
        val orderStatusConfig = remoteOrderStatusConfigUseCase.remoteOrderStatusConfig
        ordersViewModel.clear()
        if (orders.isEmpty()) {
            displayNoOrdersEmptySate()
        } else {
            val (onGoingOrders, finishedOrders) = orders.partition { it.isActive }
            ordersViewModel.apply {
                if (onGoingOrders.isNotEmpty()) {
                    add(
                        ListHeaderViewModel(R.string.account_orders_ongoing),
                    )
                }
                addAll(
                    onGoingOrders.map { order ->
                        AccountOrderViewModel(
                            order,
                            resources,
                            orderStatusConfig,
                            listener,
                        )
                    },
                )
                if (finishedOrders.isNotEmpty()) {
                    add(
                        ListHeaderViewModel(R.string.account_orders_history),
                    )
                }
                addAll(
                    finishedOrders.map {
                        AccountOrderViewModel(
                            it,
                            resources,
                            remoteOrderStatusConfigUseCase.remoteOrderStatusConfig,
                            listener,
                        )
                    },
                )
            }
            emptyStateViewModel.set(null)
        }
        isLoading.set(false)
    }

    private fun displayNoOrdersEmptySate() {
        val dateValue = itmOrdersFiltersHeaderViewHolder.selectedFilter.get()
        val mainMessage = dateValue?.let {
            if (it.isMonth) {
                MonInterApplication.getStringI18N(
                    R.string.account_orders_no_history_main_text_months,
                    it.value,
                )
            } else {
                MonInterApplication.getStringI18N(
                    R.string.account_orders_no_history_main_text_years,
                    it.value,
                )
            }
        } ?: MonInterApplication.getStringI18N(R.string.account_orders_no_history_main_text)
        emptyStateViewModel.set(
            EmptyStateViewModel(
                titleString = mainMessage,
                imageRes = R.drawable.img_order,
                infoRes = R.string.account_orders_no_history_desc,
                actions = listOf(
                    ActionViewModel(
                        actionRes = R.string.account_orders_no_history_button,
                        onClick = {
                            _onGoToPromoClick.postValue(Unit)
                        },
                    ),
                ),
            ),
        )
    }

    fun onError(throwable: Throwable) {
        ordersViewModel.clear()
        Timber.e(throwable)
        emptyStateViewModel.set(
            EmptyStateViewModel(
                throwable.toCommonErrorStringRes(),
                actions = listOf(
                    ActionViewModel(actionRes = R.string.retry, onClick = { refreshData() }),
                ),
            ),
        )
        isLoading.set(false)
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }
}

class SavOrdersViewModel(
    resources: AndroidResources,
    context: Context,
    itmOrdersUseCase: ItmOrdersUseCase,
    remoteOrderStatusConfigUseCase: GetRemoteOrderStatusConfigUseCase,
) : AccountOrdersViewModel(
    resources,
    context,
    itmOrdersUseCase,
    remoteOrderStatusConfigUseCase,
) {
    override fun onOrdersLoaded(orders: List<OrderPlaced>) {
        ordersViewModel.clear()
        if (orders.isEmpty()) {
            emptyStateViewModel.set(
                EmptyStateViewModel(
                    R.string.account_orders_no_history_main_text,
                    R.drawable.img_order,
                    R.string.account_orders_no_history_secondary_text,
                ),
            )
        } else {
            ordersViewModel.addAll(
                orders.map {
                    AccountOrderViewModel(
                        it,
                        resources,
                        remoteOrderStatusConfigUseCase.remoteOrderStatusConfig,
                        listener,
                    )
                },
            )
            emptyStateViewModel.set(null)
        }
        isLoading.set(false)
    }
}

class AccountOrderViewModel(
    val order: OrderPlaced,
    resources: AndroidResources,
    private val remoteOrderStatusConfig: RemoteOrderStatusConfig?,
    val listener: Listener?,
    override val layout: Int = R.layout.orders_list_item,
    override val variable: Int = BR.model,
) : AutobindedViewModel {

    // ================================================
    // Exposed data
    // ================================================

    val orderSlotDate = order.pickupTimeSlot?.start?.format(
        DateTimeFormatter.ofPattern(
            "EEEE dd/MM/YYYY '${resources.getString(R.string.at)}' HH:mm",
            countryLocale,
        ),
    )?.capitalize()
    val orderDetails = order.toUiOrderInformations(resources, isInList = true)
    val orderStoreName = order.getStoreLabel(resources)
    val orderStatus = order.toStatusLabel(remoteOrderStatusConfig)
    val orderStatusColor = order.toStatusColorRes(resources, remoteOrderStatusConfig)
    val deliveryMethodDrawable = order.deliveryMethod.toImageRes()

    fun onClick(view: View) {
        listener?.onClick(order)
    }
}
