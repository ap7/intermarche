package com.intermarche.moninter.ui

import androidx.databinding.ObservableField
import androidx.lifecycle.Lifecycle.Event.ON_PAUSE
import androidx.lifecycle.Lifecycle.Event.ON_RESUME
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.shared.logic.SearchType
import com.intermarche.moninter.ui.shared.logic.SearchType.NOT_AVAILABLE
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class ShoppingCartToolbarViewModelFactory(private val shoppingCart: ShoppingCart,
                                          private val storesManager: UserStoresManager) : Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return ShoppingCartToolbarViewModel(shoppingCart, storesManager) as T
    }
}

class ShoppingCartToolbarViewModel(private val shoppingCart: ShoppingCart,
                                   private val storesManager: UserStoresManager) : ViewModel(), LifecycleObserver {
    private val disposables = CompositeDisposable()
    val shoppingCartToolbarModel = ObservableField<ToolbarShoppingCartSummary.Model>()
    val searchClicked = MutableLiveData<SearchType>()
    val searchType = ObservableField<SearchType>()
    fun onSearchClicked(){
        searchType.get()?.let {
            if (it!=NOT_AVAILABLE){
                searchClicked.value=it
            }

        }

    }

    @OnLifecycleEvent(ON_RESUME)
    fun updateToolbar() {
        disposables += observeShoppingCart()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ shoppingCartInfos ->
                               shoppingCartToolbarModel.set(shoppingCartInfos)
                           },
                           { error -> Timber.w(error) })

        disposables += observeSearchAvailability()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               searchType.set(it)
                           },
                           { error ->
                               Timber.w(error)
                           })
    }

    @OnLifecycleEvent(ON_PAUSE)
    fun clearDisposables(){
        disposables.clear()
    }

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }

    private fun observeShoppingCart() = observeShoppingCartForToolbar(storesManager, shoppingCart)

    private fun observeSearchAvailability() = com.intermarche.moninter.ui.shared.logic.observeSearchType(storesManager)
}

