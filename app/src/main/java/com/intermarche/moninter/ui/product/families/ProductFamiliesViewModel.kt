package com.intermarche.moninter.ui.product.families

import androidx.lifecycle.MediatorLiveData
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.retailmedia.RetailMediaAdFormat
import com.intermarche.moninter.domain.retailmedia.RetailMediaRequest
import com.intermarche.moninter.domain.retailmedia.RetailMediaUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.product.UiCategory
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.logic.observeSearchTextAvailability
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

@Suppress("LongParameterList")
class ProductFamiliesViewModel(
    private val repository: ProductCategoryRepository,
    val shoppingCart: ShoppingCart,
    private val storesManager: UserStoresManager,
    tagContext: TagContext,
    private val retailMediaUseCase: RetailMediaUseCase,
    val onlinePreferences: OnlinePreferences,
    quantityUpdateUseCase: QuantityUpdateUseCase,
    backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : QuantityUpdateViewModel(quantityUpdateUseCase, tagContext, backgroundDispatcher) {

    val currentCategoryProductsCount = MediatorLiveData<Pair<Int, Int>>()

    val compositeDisposable = CompositeDisposable()

    fun observeFamilies(parent: ProductCategory): Observable<List<UiCategory>> =
        repository.observeCategories(parent)
            .map { categories -> categories.map { UiCategory(it) } }

    fun observeShoppingCart() = observeShoppingCartForToolbar(storesManager, shoppingCart)

    fun observeSearchAvailability() = observeSearchTextAvailability(storesManager)

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

    fun fetchRetailMedia(retailMediaRequest: List<RetailMediaRequest>): Observable<RetailMediaAdFormat> {
        return retailMediaUseCase.fetchAds(retailMediaRequest)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
    }
}
