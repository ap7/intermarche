package com.intermarche.moninter.ui.product.families

import androidx.lifecycle.Lifecycle.Event.ON_CREATE
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.OnLifecycleEvent
import com.criteo.storetailsdk.view.models.StoButterfly
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ui.product.UiCategory
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.logic.observeSearchAvailability
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import com.intermarche.moninter.ui.shared.views.product.ButterFlyModel
import io.reactivex.Observable
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber

class ProductFamiliesViewModel(private val repository: ProductCategoryRepository,
                               override val shoppingCart: ShoppingCart,
                               private val storesManager: UserStoresManager,
                               userSession: UserSession,
                               tagContext: TagContext,
                               private val productSearchRepository: ProductSearchRepository) : QuantityUpdateViewModel(shoppingCart, userSession, tagContext),LifecycleObserver {
    val butterFly = MutableLiveData<ButterFlyModel>()
    val compositeDisposable = CompositeDisposable()

    fun observeFamilies(parent: ProductCategory): Observable<List<UiCategory>> = repository.observeCategories(parent)
            .map { categories -> categories.map { UiCategory(it) } }

    fun observeShoppingCart() = observeShoppingCartForToolbar(storesManager, shoppingCart)

    fun observeSearchAvailability() = observeSearchAvailability(storesManager)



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
                                                               it.forEach { oldButton ->
                                                                   val button = oldButton.copy(itemShoppingCart = items.firstOrNull { item -> item.product.idProduit == oldButton.product?.idProduit })
                                                                   buttons.add(button)
                                                               }
                                                               butterFly.value = currentButterfly.copy(buttonsButterfly = buttons.toList())
                                                           }
                                                       }
                                                   }, {

                                                   }))

    }


    fun getShoppingCartItem(ean13: String, offerId: String?): Item? = if (offerId == null) shoppingCart[ean13] else shoppingCart[ean13, offerId]
    fun setButterflyButtons(butterflyFormat: StoButterfly) {
        if (butterFly.value == null) {
            val newButtons = ArrayList<ButtonButterFlyModel>()
            compositeDisposable.add(storesManager.getStoreOrError()
                                            .flatMapObservable { store ->
                                                Observable.fromIterable(butterflyFormat.getButtonContentList())
                                                        .flatMapSingle { button ->
                                                            productSearchRepository.getProductsByIdsNtf(storeId = store.id, productsIds = button.productIds)
                                                                    .map {
                                                                        val productButton = it.firstOrNull { product -> product.isAvailable }
                                                                        return@map ButtonButterFlyModel(label = button.buttonName, product = productButton, positon = button.position, itemShoppingCart = if (productButton != null) getShoppingCartItem(productButton.idProduit, null) else null, isMandatory = button.isMandatory)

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
                                                                   newButtons.sortBy { it.positon }
                                                                   butterFly.value = ButterFlyModel(butterflyFormat, newButtons.toList())
                                                               }
                                                           }
                                                       })
            )
        }

    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }
}

class ProductFamiliesViewModelFactory(private val repository: ProductCategoryRepository,
                                      private val shoppingCart: ShoppingCart,
                                      private val storesManager: UserStoresManager,
                                      private val userSession: UserSession,
                                      private val tagContext: TagContext,
                                      private val productSearchRepository: ProductSearchRepository) {
    fun supply(): ProductFamiliesViewModel {
        return ProductFamiliesViewModel(repository, shoppingCart, storesManager, userSession, tagContext, productSearchRepository)
    }
}

data class ButtonButterFlyModel(val label: String, val product: Product?, val positon: Int, val itemShoppingCart: Item?, val isMandatory: Boolean)