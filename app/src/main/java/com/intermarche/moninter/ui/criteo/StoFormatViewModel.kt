package com.intermarche.moninter.ui.criteo

import androidx.lifecycle.Lifecycle.Event.ON_CREATE
import androidx.lifecycle.Lifecycle.Event.ON_PAUSE
import androidx.lifecycle.Lifecycle.Event.ON_RESUME
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import com.criteo.storetailsdk.extras.StoEventCommunicator
import com.criteo.storetailsdk.extras.StoFormatsListener
import com.criteo.storetailsdk.view.models.StoButtonContent
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.tools.criteo.CriteoProductFetched
import com.intermarche.moninter.utils.Optional
import io.reactivex.Observable
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber

abstract class StoFormatViewModel(
        private val shoppingCart: ShoppingCart,
        private val storesManager: UserStoresManager,
        private val productSearchRepository: ProductSearchRepository) : ViewModel(), LifecycleObserver, StoFormatsListener {
    val compositeDisposable = CompositeDisposable()

    @OnLifecycleEvent(ON_CREATE)
    fun observeShoppingCartChange() {
        compositeDisposable.add(shoppingCart.observeChanges(ITM)
                                        .distinctUntilChanged()
                                        .observeOn(AndroidSchedulers.mainThread())
                                        .subscribe({ items ->
                                                       onShoppingCartChanged(items)
                                                   }, {

                                                   }))

    }

    abstract fun onShoppingCartChanged(items: Collection<Item>)
    @OnLifecycleEvent(ON_RESUME)
    fun addSotFormatsListener() {
        StoEventCommunicator.addStoFormatsListener(this)
    }

    @OnLifecycleEvent(ON_PAUSE)
    fun removeSotFormatsListener() {
        StoEventCommunicator.removeStoFormatsListener(this)
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

    fun mapProductToButton(listButtonContent: List<StoButtonContent>): Observable<StoButtonContentModel> {
        return storesManager.getStoreOrError()
                .flatMapObservable { store ->
                    Observable.fromIterable(listButtonContent)
                            .flatMapSingle { button ->
                                productSearchRepository.getProductsByIdsNtf(storeId = store.id, productsIds = button.productIds)
                                        .map {
                                            CriteoProductFetched.addList(it)
                                            val productButton = it.firstOrNull { product -> product.isAvailable }
                                             StoButtonContentModel(itemShoppingCart = if (productButton != null) shoppingCart[productButton.idProduit] else null, product = productButton, stoButtonContent = button)

                                        }
                            }
                }
                .observeOn(AndroidSchedulers.mainThread())
    }

    abstract fun handleSotFormatsReceived(formats: MutableList<StoFormat>?)
    override fun onStoFormatsReceived(formats: MutableList<StoFormat>?, identifier: String?) {
        handleSotFormatsReceived(formats)
    }


    override fun onStoFailure(message: String?, identifier: String?) {
        Timber.e("onStoFailure $message")
    }

    abstract fun clearFormat()

}