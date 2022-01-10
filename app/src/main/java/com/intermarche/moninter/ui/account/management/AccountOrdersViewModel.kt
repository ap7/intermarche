package com.intermarche.moninter.ui.account.management

import android.content.Context
import android.view.View
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import androidx.recyclerview.widget.DividerItemDecoration
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.core.toStatusColorRes
import com.intermarche.moninter.core.toStatusLabel
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import com.intermarche.moninter.domain.order.isActive
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.GetRemoteOrderStatusConfigUseCase
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.RemoteOrderStatusConfig
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.account.management.AccountOrdersViewModel.Listener
import com.intermarche.moninter.ui.order.getStoreLabel
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ListHeaderViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.capitalize
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import java.util.Currency
import org.threeten.bp.format.DateTimeFormatter
import timber.log.Timber

class AccountOrdersViewModelFactory(
    val resources: AndroidResources,
    val context: Context,
    val userProfile: UserProfile,
    private val ordersPlacedRepository: OrdersPlacedRepository,
    private val userLocalStoreRepository: UserLocalStoreRepository,
    val remoteOrderStatusConfigUseCase: GetRemoteOrderStatusConfigUseCase
) {
    fun supply(isSav: Boolean = false) = if (!isSav) AccountOrdersViewModel(
        resources,
        context,
        userProfile,
        ordersPlacedRepository,
        userLocalStoreRepository,
        remoteOrderStatusConfigUseCase
    ) else SavOrdersViewModel(
        resources,
        context,
        userProfile,
        ordersPlacedRepository,
        userLocalStoreRepository,
        remoteOrderStatusConfigUseCase
    )
}

open class AccountOrdersViewModel(
    val resources: AndroidResources,
    context: Context,
    val userProfile: UserProfile,
    private val ordersPlacedRepository: OrdersPlacedRepository,
    private val userLocalStoreRepository: UserLocalStoreRepository,
    val remoteOrderStatusConfigUseCase: GetRemoteOrderStatusConfigUseCase
) : ViewModel(), LifecycleObserver {

    // ================================================
    // Listener
    // ================================================

    interface Listener {
        fun onClick(order: OrderPlaced)
        fun onDisplayEmptyState()
        fun onDisplayOrders()
    }

    // ================================================
    // Exposed data
    // ================================================

    val ordersViewModel = ObservableArrayList<AutobindedViewModel>()
    val emptyStateViewModel = ObservableField<EmptyStateViewModel>()
    val itemDecoration = listOf(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
    val compositeDisposable = CompositeDisposable()
    val isLoading = ObservableBoolean(false)

    var listener: Listener? = null

    // ================================================
    // Lifecycle
    // ================================================

    fun refreshData() {
        compositeDisposable.clear()
        compositeDisposable +=
            ordersPlacedRepository.placedOrders(
                userProfile.getAuthProfile()?.accountId ?: "",
                withOnGoing = true,
                withFulfilled = true,
                withProductDetails = true,
                withStoreDetails = true,
                withBillingAddress = false,
                resultCount = 999,
                storeId = userLocalStoreRepository.getLocalStore()?.id
                    ?: ""
            )
                .subscribeOn(ItmSchedulers.io())
                .doOnSubscribe { isLoading.set(true) }
                .doFinally { isLoading.set(false) }
                .subscribe(
                    ::onOrdersLoaded,
                    ::onError
                )
    }

    open fun onOrdersLoaded(orders: List<OrderPlaced>) {
        val OrderStatusConfig = remoteOrderStatusConfigUseCase.remoteOrderStatusConfig
        ordersViewModel.clear()
        if (orders.isEmpty()) {
            listener?.onDisplayEmptyState()
            emptyStateViewModel.set(
                EmptyStateViewModel(
                    R.string.account_orders_no_history_main_text,
                    R.drawable.img_order,
                    R.string.account_orders_no_history_secondary_text
                )
            )
        } else {
            listener?.onDisplayOrders()
            val (onGoingOrders, finishedOrders) = orders.partition { it.isActive }
            ordersViewModel.apply {
                if (onGoingOrders.isNotEmpty()) add(ListHeaderViewModel(R.string.account_orders_ongoing))
                addAll(
                    onGoingOrders.map { order ->
                        AccountOrderViewModel(
                            order,
                            resources,
                            OrderStatusConfig,
                            listener
                        )
                    }
                )
                if (finishedOrders.isNotEmpty()) add(ListHeaderViewModel(R.string.account_orders_history))
                addAll(
                    finishedOrders.map {
                        AccountOrderViewModel(
                            it,
                            resources,
                            remoteOrderStatusConfigUseCase.remoteOrderStatusConfig,
                            listener
                        )
                    }
                )
            }
            emptyStateViewModel.set(null)
        }
        isLoading.set(false)
    }

    fun onError(throwable: Throwable) {
        ordersViewModel.clear()
        Timber.e(throwable)
        emptyStateViewModel.set(
            EmptyStateViewModel(
                throwable.toCommonErrorStringRes(),
                actions = listOf(
                    ActionViewModel(actionRes = R.string.retry, onClick = { refreshData() })
                )
            )
        )
        isLoading.set(false)
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
    fun refresh() = refreshData()

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }
}

class SavOrdersViewModel(
    resources: AndroidResources,
    context: Context,
    userProfile: UserProfile,
    ordersPlacedRepository: OrdersPlacedRepository,
    userLocalStoreRepository: UserLocalStoreRepository,
    remoteOrderStatusConfigUseCase: GetRemoteOrderStatusConfigUseCase
) : AccountOrdersViewModel(
    resources,
    context,
    userProfile,
    ordersPlacedRepository,
    userLocalStoreRepository,
    remoteOrderStatusConfigUseCase
) {
    override fun onOrdersLoaded(orders: List<OrderPlaced>) {
        ordersViewModel.clear()
        if (orders.isEmpty()) {
            listener?.onDisplayEmptyState()
            emptyStateViewModel.set(
                EmptyStateViewModel(
                    R.string.account_orders_no_history_main_text,
                    R.drawable.img_order,
                    R.string.account_orders_no_history_secondary_text
                )
            )
        } else {
            listener?.onDisplayOrders()
            ordersViewModel.addAll(
                orders.map {
                    AccountOrderViewModel(
                        it,
                        resources,
                        remoteOrderStatusConfigUseCase.remoteOrderStatusConfig,
                        listener
                    )
                }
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
    override val variable: Int = BR.model
) : AutobindedViewModel {

    // ================================================
    // Exposed data
    // ================================================

    val orderSlotDate = order.pickupTimeSlot.start.format(
        DateTimeFormatter.ofPattern(
            "EEEE dd/MM '${resources.getString(R.string.at)}' HH:mm",
            countryLocale
        )
    ).capitalize()
    val orderDetails = resources.getString(
        R.string.account_orders_item_detail,
        order.orderNumber,
        resources.getPluralString(
            R.plurals.account_orders_item_count,
            order.itemCount,
            order.itemCount
        ),
        PriceFormatter.format(countryLocale, Currency.getInstance("EUR"), order.totalPayable)
    )
    val orderStoreName = order.getStoreLabel(resources)
    val orderStatus = order.toStatusLabel(remoteOrderStatusConfig)
    val orderStatusColor = order.toStatusColorRes(resources, remoteOrderStatusConfig)
    val deliveryMethodDrawable = order.deliveryMethod.toImageRes()

    fun onClick(view: View) {
        listener?.onClick(order)
    }
}
