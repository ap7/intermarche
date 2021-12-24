package com.intermarche.moninter.ui.criteo

import androidx.lifecycle.Lifecycle.Event.ON_CREATE
import androidx.lifecycle.Lifecycle.Event.ON_DESTROY
import androidx.lifecycle.Lifecycle.Event.ON_PAUSE
import androidx.lifecycle.Lifecycle.Event.ON_RESUME
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import com.criteo.storetailsdk.extras.StoEventCommunicator
import com.criteo.storetailsdk.extras.StoFormatsListener
import com.criteo.storetailsdk.view.models.StoButtonContent
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.criteo.CriteoProductFetched
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers
import timber.log.Timber

abstract class StoFormatViewModel(
    private val shoppingCart: ShoppingCart,
    private val storesManager: UserStoresManager,
    private val productSearchRepository: ProductSearchRepository
) : LifecycleObserver, StoFormatsListener {
    val compositeDisposable = CompositeDisposable()

    @OnLifecycleEvent(ON_CREATE)
    fun observeShoppingCartChange() {
        Timber.d("StoFormatViewModel init")
        compositeDisposable.add(
            shoppingCart.observeChanges(ITM)
                .distinctUntilChanged()
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ items ->
                    onShoppingCartChanged(items)
                }, {
                })
        )
    }

    abstract fun onShoppingCartChanged(items: Collection<Item>)

    @OnLifecycleEvent(ON_RESUME)
    fun addSotFormatsListener() {
        Timber.d("StoFormatViewModel add listener")
        StoEventCommunicator.addStoFormatsListener(this)
    }

    @OnLifecycleEvent(ON_PAUSE)
    fun removeSotFormatsListener() {
        StoEventCommunicator.removeStoFormatsListener(this)
    }

    @OnLifecycleEvent(ON_DESTROY)
    open fun onDestroy() {
        compositeDisposable.clear()
    }

    fun mapProductToButton(listButtonContent: List<StoButtonContent>): Observable<StoButtonContentModel> {
        var safeStore: Store? = null
        return storesManager.getStoreOrError()
            .flatMapObservable { store ->
                safeStore = store
                Observable.fromIterable(listButtonContent)
            }
            .map { stoButtonContent ->
                Pair<StoButtonContent, IntArray>(
                    stoButtonContent,
                    stoButtonContent.productIds.mapNotNull {
                        it.toIntOrNull()
                    }.toIntArray()
                )
            }
            .filter {
                it.second.isNotEmpty()
            }
            .flatMapSingle { button ->
                return@flatMapSingle safeStore?.let { store ->
                    productSearchRepository.getProductsByIdsNtf(
                        storeId = store.id,
                        productsIds = button.second
                    )
                        .map {
                            CriteoProductFetched.addList(it)
                            val productButton = it.firstOrNull { product -> product.isAvailable }
                            StoButtonContentModel(
                                itemShoppingCart = if (productButton != null) shoppingCart[productButton.getIdProduct()] else null,
                                product = productButton,
                                stoButtonContent = button.first
                            )
                        }.subscribeOn(Schedulers.io())
                } ?: Single.error(Throwable("No store"))
            }
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
    }

    abstract fun handleSotFormatsReceived(formats: MutableList<StoFormat>?)
    override fun onStoFormatsReceived(formats: MutableList<StoFormat>?, identifier: String?) {
        if (FeatureFlippingConfig.isCriteoEnabled()) {
            Timber.d("onStoFormatsReceived")
            handleSotFormatsReceived(formats)
        }
    }

    override fun onStoFailure(message: String?, identifier: String?) {
        Timber.e("onStoFailure $message")
    }

    abstract fun clearFormat()
}
