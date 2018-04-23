package com.intermarche.moninter.ui.account.management

import android.arch.lifecycle.ViewModel
import android.content.Context
import android.databinding.ObservableArrayList
import android.databinding.ObservableBoolean
import android.databinding.ObservableField
import android.support.v7.widget.DividerItemDecoration
import android.view.View
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.core.toStatusColorRes
import com.intermarche.moninter.core.toStatusLabel
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import com.intermarche.moninter.domain.order.isActive
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.account.management.AccountOrdersViewModel.Listener
import com.intermarche.moninter.ui.order.storeLabel
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ListHeaderViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.disposables.CompositeDisposable
import org.threeten.bp.format.DateTimeFormatter
import timber.log.Timber
import java.util.Currency
import java.util.Locale


class AccountOrdersViewModelFactory(val resources: AndroidResources, val context: Context, val userProfile: UserProfile, private val ordersPlacedRepository: OrdersPlacedRepository) {
    fun supply() = AccountOrdersViewModel(resources, context, userProfile, ordersPlacedRepository)
}

class AccountOrdersViewModel(val resources: AndroidResources, context: Context, val userProfile: UserProfile, private val ordersPlacedRepository: OrdersPlacedRepository) : ViewModel() {

    //================================================
    // Listener
    //================================================

    interface Listener {
        fun onClick(order: OrderPlaced)
        fun onDisplayEmptyState()
        fun onDisplayOrders()
    }

    //================================================
    // Exposed data
    //================================================

    val ordersViewModel = ObservableArrayList<AutobindedViewModel>()
    val emptyStateViewModel = ObservableField<EmptyStateViewModel>()
    val itemDecoration = listOf(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
    val compositeDisposable = CompositeDisposable()
    val isLoading = ObservableBoolean(false)

    var listener: Listener? = null

    init {
        loadOrders()
    }

    fun loadOrders() {
        compositeDisposable += ordersPlacedRepository.placedOrders(userProfile.getAuthProfile()!!.accountId,
                                                                   withOnGoing = true,
                                                                   withFulfilled = true,
                                                                   withProductDetails = true,
                                                                   withStoreDetails = true,
                                                                   withBillingAddress = false,
                                                                   resultCount = 20)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe { isLoading.set(true) }
                .doFinally { isLoading.set(false) }
                .subscribe({ orders ->
                               ordersViewModel.clear()
                               if (orders.isEmpty()) {
                                   listener?.onDisplayEmptyState()
                                   emptyStateViewModel.set(EmptyStateViewModel(R.string.account_orders_no_history_main_text,
                                                                               R.drawable.ic_cart_empty,
                                                                               R.string.account_orders_no_history_secondary_text))
                               } else {
                                   listener?.onDisplayOrders()
                                   val (onGoingOrders, finishedOrders) = orders.partition { it.isActive }
                                   ordersViewModel.apply {
                                       if (onGoingOrders.isNotEmpty()) add(ListHeaderViewModel(R.string.account_orders_ongoing))
                                       addAll(onGoingOrders.map { AccountOrderViewModel(it, resources, listener) })
                                       if (finishedOrders.isNotEmpty()) add(ListHeaderViewModel(R.string.account_orders_history))
                                       addAll(finishedOrders.map { AccountOrderViewModel(it, resources, listener) })
                                   }
                                   emptyStateViewModel.set(null)
                               }
                           },
                           {
                               Timber.e(it)
                               emptyStateViewModel.set(EmptyStateViewModel(it.toCommonErrorStringRes(),
                                                                           actions = listOf(
                                                                                   ActionViewModel(actionRes = R.string.retry, onClick = { loadOrders() })
                                                                           )))
                           })
    }

    //================================================
    // Lifecycle
    //================================================

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.dispose()
    }
}

class AccountOrderViewModel(val order: OrderPlaced, resources: AndroidResources, val listener: Listener?, override val layout: Int = R.layout.orders_list_item, override val variable: Int = BR.model) : AutobindedViewModel {

    //================================================
    // Exposed data
    //================================================

    val orderSlotDate = order.pickupTimeSlot.start.format(DateTimeFormatter.ofPattern("EEEE dd/MM à HH:mm", Locale.FRANCE)).capitalize()
    val orderDetails = resources.getString(R.string.account_orders_item_detail,
                                           order.orderNumber,
                                           resources.getPluralString(R.plurals.account_orders_item_count, order.itemCount, order.itemCount),
                                           PriceFormatter.format(Locale.FRANCE, Currency.getInstance("EUR"), order.totalPayable))
    val orderStoreName = order.storeLabel
    val orderStatus = order.toStatusLabel(resources)
    val orderStatusColor = order.toStatusColorRes()
    val deliveryMethodDrawable = order.deliveryMethod.toImageRes()

    fun onClick(view: View) {
        listener?.onClick(order)
    }
}
