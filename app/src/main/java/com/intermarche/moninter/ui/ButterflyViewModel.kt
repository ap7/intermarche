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
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ui.shared.views.product.ButterFlyModel
import io.reactivex.Observable
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber

data class ButtonButterFlyModel(val label: String, val product: Product?, val position: Int, val itemShoppingCart: Item?, val isMandatory: Boolean)

class ButterflyViewModelFactory(
        private val shoppingCart: ShoppingCart,
        private val storesManager: UserStoresManager,
        private val productSearchRepository: ProductSearchRepository) {
    fun supply(): ButterflyViewModel {
        return ButterflyViewModel(shoppingCart, storesManager, productSearchRepository)
    }
}


class ButterflyViewModel(private val shoppingCart: ShoppingCart,
                         private val storesManager: UserStoresManager,
                         private val productSearchRepository: ProductSearchRepository) : ViewModel(), LifecycleObserver, StoFormatsListener {
    val butterFly = MutableLiveData<ButterFlyModel?>()

    val compositeDisposable = CompositeDisposable()
    @OnLifecycleEvent(ON_CREATE)
    fun observeShoppingCartChange() {
        compositeDisposable.add(shoppingCart.observeChanges(ITM)
                                        .distinctUntilChanged()
                                        .observeOn(AndroidSchedulers.mainThread())
                                        .subscribe({ items ->
                                                       val currentButterfly = butterFly.value
                                                       currentButterfly?.buttonsButterfly?.let {
                                                           if (it.isNotEmpty()) {
                                                               val buttons = mutableListOf<ButtonButterFlyModel>()
                                                               it.forEach { oldButton: ButtonButterFlyModel ->
                                                                   val button = oldButton.copy(itemShoppingCart = items.firstOrNull { item -> item.product.idProduit == oldButton.product?.idProduit })
                                                                   buttons.add(button)
                                                               }
                                                               butterFly.value = currentButterfly.copy(buttonsButterfly = buttons.toList())
                                                           }
                                                       }
                                                   }, {

                                                   }))

    }


    private fun setButterflyButtons(butterflyFormat: StoButterfly) {
        val oldButterflyFormat = butterFly.value
        val needUpdate = if (oldButterflyFormat == null) true else oldButterflyFormat.stoButterfly.uniqueID != butterflyFormat.uniqueID
        if (needUpdate) {
            val newButtons = ArrayList<ButtonButterFlyModel>()
            compositeDisposable.add(storesManager.getStoreOrError()
                                            .flatMapObservable { store ->
                                                Observable.fromIterable(butterflyFormat.getButtonContentList())
                                                        .flatMapSingle { button ->
                                                            productSearchRepository.getProductsByIdsNtf(storeId = store.id, productsIds = button.productIds)
                                                                    .map {
                                                                        val productButton = it.firstOrNull { product -> product.isAvailable }
                                                                        return@map ButtonButterFlyModel(label = button.buttonName, product = productButton, position = button.position, itemShoppingCart = if (productButton != null) shoppingCart[productButton.idProduit] else null, isMandatory = button.isMandatory)

                                                                    }
                                                        }

                                            }
                                            .observeOn(AndroidSchedulers.mainThread())
                                            .subscribe({
                                                           newButtons.add(it)
                                                       },
                                                       {
                                                           Timber.e(it.toString())
                                                           butterFly.value = ButterFlyModel(butterflyFormat, emptyList())
                                                       },
                                                       {
                                                           if (newButtons.isNotEmpty()) {
                                                               if (newButtons.none {
                                                                           it.product == null && it.isMandatory
                                                                       }) {
                                                                   newButtons.sortBy { it.position }
                                                                   butterFly.value = ButterFlyModel(butterflyFormat, newButtons.toList())
                                                               } else {
                                                                   butterFly.value = null
                                                               }
                                                           }
                                                       })
            )
        }

    }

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

    override fun onStoFormatsReceived(formats: MutableList<StoFormat>?, identifier: String?) {
        formats?.filterIsInstance<StoButterfly>()?.firstOrNull()?.let {
            setButterflyButtons(it)
        } ?: kotlin.run {
            butterFly.value = null
        }
    }

    override fun onStoFailure(message: String?, identifier: String?) {
        Timber.e("onStoFailure $message")
    }

    fun clearButterfly() {
        butterFly.value = null
    }
}