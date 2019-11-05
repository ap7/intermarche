package com.intermarche.moninter.ui.store.shop

import androidx.databinding.ObservableBoolean
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.shop.GetShopUseCase
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.mapStateWithRetry
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerViewModel
import com.intermarche.moninter.ui.shared.logic.observeSearchAvailability
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class ShopViewModel(private val getShopUseCase: GetShopUseCase,
                    override val shoppingCart: ShoppingCart,
                    userSession: UserSession,
                    private val storesManager: UserStoresManager,
                    tagContext: TagContext) : QuantityPickerViewModel(shoppingCart, userSession, tagContext) {

    private val retry = PublishRelay.create<Unit>()
    val isSearchAvailable = ObservableBoolean(false)
    var listener: ShopViewModelListener? = null
    private val compositeDisposable = CompositeDisposable()
    fun observeShop(shopId: String,
                    imageUrl: String?,
                    scheduler: Scheduler = ItmSchedulers.io()): Observable<State<Shop>> {
        return getShopUseCase.execute(shopId, imageUrl)
                .toObservable()
                .subscribeOn(scheduler)
                .mapStateWithRetry(retry)
    }

    fun observeSearchAvability() {
        compositeDisposable += observeSearchAvailability(storesManager)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ isSearchAvailable.set(it) },
                           {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${ShopViewModel::class.java.simpleName}observeSearchAvability")
                           })
    }

    fun onSearch() = listener?.onSearch()

    fun retry() {
        retry.accept(Unit)
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

    fun observeShoppingCart() = observeShoppingCartForToolbar(storesManager, shoppingCart)

    fun observeSearchAvailability() = observeSearchAvailability(storesManager)

    fun getShoppingCartItem(ean13: String): ShoppingCart.Item? = shoppingCart[ean13]

    /**
     * True if Store proposes Ecommerce services else False for "carrelage"
     */
    fun isEcommerceAvailable(): Observable<Boolean> {
        return storesManager.observeStoreStatus()
                .map {
                    if (it is StorePresent) {
                        it.store.eCommerceIsAvailable()
                    } else false
                }
                .observeOn(ItmSchedulers.mainThread())
                .subscribeOn(ItmSchedulers.io())
    }

}

interface ShopViewModelListener {
    fun onSearch()
}
