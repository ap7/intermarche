package com.intermarche.moninter.ui

import androidx.databinding.ObservableField
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.domain.cart.CartsState
import com.intermarche.moninter.domain.cart.CartsStateUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.shared.logic.SearchType
import com.intermarche.moninter.ui.shared.logic.SearchType.NOT_AVAILABLE
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import timber.log.Timber

class ShoppingCartToolbarViewModelFactory(
//    private val shoppingCart: ShoppingCart,
    private val storesManager: UserStoresManager,
    private val cartsStateUseCase: CartsStateUseCase
) : Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ShoppingCartToolbarViewModel(storesManager, cartsStateUseCase) as T
    }
}

class ShoppingCartToolbarViewModel(
    private val storesManager: UserStoresManager,
    private val cartsStateUseCase: CartsStateUseCase
) : ViewModel(), DefaultLifecycleObserver {
    private val disposables = CompositeDisposable()
    private var updateCartsStateJob: Job? = null
    val shoppingCartToolbarModel = ObservableField<ToolbarShoppingCartSummary.Model>()
    val searchClicked = MutableLiveData<SearchType>()
    val searchType = ObservableField<SearchType>()
    fun onSearchClicked() {
        searchType.get()?.let {
            if (it != NOT_AVAILABLE) {
                searchClicked.value = it
            }
        }
    }

    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        updateToolbar()
    }

    fun updateToolbar() {
        updateCartsStateJob = viewModelScope.launch {
            cartsStateUseCase.cartsState.map {
                when (it) {
                    is CartsState.EmptyCart -> ToolbarShoppingCartSummary.Model.EmptyCart
                    is CartsState.UnavailableCart -> ToolbarShoppingCartSummary.Model.UnavailableCart
                    is CartsState.FilledCart -> ToolbarShoppingCartSummary.Model.FilledCart(
                        price = PriceFormatter.itmPriceFormat(price = it.balance),
                        productCount = it.itemsCount
                    )
                }
            }.collect { shoppingCartToolbarModel.set(it) }
        }

        disposables += observeSearchAvailability()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(
                {
                    searchType.set(it)
                },
                { error ->
                    Timber.w(error)
                }
            )
    }

    override fun onPause(owner: LifecycleOwner) {
        super.onPause(owner)
        clearDisposables()
        updateCartsStateJob?.cancel()
        updateCartsStateJob = null
    }

    private fun clearDisposables() {
        disposables.clear()
    }

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }

    private fun observeSearchAvailability() =
        com.intermarche.moninter.ui.shared.logic.observeSearchType(storesManager)
}
