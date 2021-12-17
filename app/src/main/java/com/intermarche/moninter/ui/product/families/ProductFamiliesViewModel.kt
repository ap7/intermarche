package com.intermarche.moninter.ui.product.families


import androidx.lifecycle.MediatorLiveData
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.retailmedia.Dyptique
import com.intermarche.moninter.domain.retailmedia.RetailMediaRequest
import com.intermarche.moninter.domain.retailmedia.RetailMediaUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.product.UiCategory
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.logic.observeSearchTextAvailability
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable

class ProductFamiliesViewModel(private val repository: ProductCategoryRepository,
                               override val shoppingCart: ShoppingCart,
                               private val storesManager: UserStoresManager,
                               userSession: UserSession,
                               tagContext: TagContext,
                               private val retailMediaUseCase: RetailMediaUseCase) : QuantityUpdateViewModel(shoppingCart, userSession, tagContext) {

    val currentCategoryProductsCount = MediatorLiveData<Pair<Int, Int>>()

    val compositeDisposable = CompositeDisposable()

    fun observeFamilies(parent: ProductCategory): Observable<List<UiCategory>> = repository.observeCategories(parent)
            .map { categories -> categories.map { UiCategory(it) } }

    fun observeShoppingCart() = observeShoppingCartForToolbar(storesManager, shoppingCart)

    fun observeSearchAvailability() = observeSearchTextAvailability(storesManager)

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

    fun fetchRetailMedia(retailMediaRequest: RetailMediaRequest): Single<Dyptique> {
        return retailMediaUseCase.fetchDyptique(retailMediaRequest)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
    }


}


