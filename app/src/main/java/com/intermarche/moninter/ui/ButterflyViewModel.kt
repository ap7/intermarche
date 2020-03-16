package com.intermarche.moninter.ui

import androidx.lifecycle.Lifecycle.Event.ON_CREATE
import androidx.lifecycle.Lifecycle.Event.ON_PAUSE
import androidx.lifecycle.Lifecycle.Event.ON_RESUME
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import com.criteo.storetailsdk.extras.StoEventCommunicator
import com.criteo.storetailsdk.extras.StoFormatsListener
import com.criteo.storetailsdk.view.models.StoButterfly
import com.criteo.storetailsdk.view.models.StoButtonContent
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.ProductRegularListener
import com.intermarche.moninter.ui.shared.views.product.ButterFlyModel
import io.reactivex.Observable
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber

data class StoButtonContentModel(val label: String, val product: Product?, val position: Int, val itemShoppingCart: Item?, val isMandatory: Boolean)

class StoFormatViewModelFactory(
        private val shoppingCart: ShoppingCart,
        private val storesManager: UserStoresManager,
        private val productSearchRepository: ProductSearchRepository) {
    fun supply(): ButterflyViewModel {
        return ButterflyViewModel(shoppingCart, storesManager, productSearchRepository)
    }

    fun supplyFlagship(flagShipProductListener: ProductRegularListener, resources: AndroidResources, bannerClickListener: FlagShipBannerClickListener?): FlagshipViewModel {
        return FlagshipViewModel(shoppingCart, storesManager, productSearchRepository, resources, flagShipProductListener, bannerClickListener)
    }
}


class ButterflyViewModel(shoppingCart: ShoppingCart,
                         storesManager: UserStoresManager,
                         productSearchRepository: ProductSearchRepository) : StoFormatViewModel(shoppingCart, storesManager, productSearchRepository) {
    val stoFormat = MutableLiveData<ButterFlyModel>()


    override fun handleSotFormatsReceived(formats: MutableList<StoFormat>?) {
        formats?.filterIsInstance<StoButterfly>()?.firstOrNull()?.let {
            setButterflyButtons(it)
        } ?: kotlin.run {
            clearFormat()
        }
    }

    override fun onShoppingCartChanged(items: Collection<Item>) {
        val currentButterfly = stoFormat.value
        currentButterfly?.buttonsButterfly?.let {
            if (it.isNotEmpty()) {
                val buttons = mutableListOf<StoButtonContentModel>()
                it.forEach { oldStoButton: StoButtonContentModel ->
                    val button = oldStoButton.copy(itemShoppingCart = items.firstOrNull { item -> item.product.idProduit == oldStoButton.product?.idProduit })
                    buttons.add(button)
                }
                stoFormat.value = currentButterfly.copy(buttonsButterfly = buttons.toList())
            }
        }
    }

    private fun setButterflyButtons(butterflyFormat: StoButterfly) {
        val oldButterflyFormat = stoFormat.value
        val needUpdate = if (oldButterflyFormat == null) true else oldButterflyFormat.stoButterfly.uniqueID != butterflyFormat.uniqueID

        if (needUpdate) {
            val newButtons = ArrayList<StoButtonContentModel>()
            compositeDisposable.add(mapProductToButton(butterflyFormat.getButtonContentList())
                                            .subscribe({
                                                           newButtons.add(it)
                                                       },
                                                       {
                                                           Timber.e(it.toString())
                                                           stoFormat.value = ButterFlyModel(butterflyFormat, emptyList())
                                                       },
                                                       {
                                                           if (newButtons.isNotEmpty()) {
                                                               if (newButtons.none {
                                                                           it.product == null && it.isMandatory
                                                                       }) {
                                                                   newButtons.sortBy { it.position }
                                                                   stoFormat.value = ButterFlyModel(butterflyFormat, newButtons.toList())
                                                               } else {
                                                                   stoFormat.value = null
                                                               }
                                                           }
                                                       })
            )
        }

    }

    override fun clearFormat() {
        stoFormat.value = null
    }

}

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
                                            val productButton = it.firstOrNull { product -> product.isAvailable }
                                            StoButtonContentModel(label = button.buttonName, product = productButton, position = button.position, itemShoppingCart = if (productButton != null) shoppingCart[productButton.idProduit] else null, isMandatory = button.isMandatory)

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