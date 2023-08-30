package com.intermarche.moninter.ui.product.families

import androidx.lifecycle.MediatorLiveData
import com.intermarche.moninter.core.analytics.TagContext
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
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
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow.DROP_OLDEST
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

@Suppress("LongParameterList")
class ProductFamiliesViewModel(
    private val repository: ProductCategoryRepository,
    val shoppingCart: ShoppingCart,
    private val storesManager: UserStoresManager,
    tagContext: TagContext,
    private val retailMediaUseCase: RetailMediaUseCase,
    val onlinePreferences: OnlinePreferences,
    quantityUpdateUseCase: QuantityUpdateUseCase,
    backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : QuantityUpdateViewModel(quantityUpdateUseCase, tagContext, backgroundDispatcher) {

    val currentCategoryProductsCount = MediatorLiveData<Pair<Int, Int>>()

    val compositeDisposable = CompositeDisposable()

    private val _endcapsBottomSheetState = MutableSharedFlow<Boolean>(
        replay = 1,
        extraBufferCapacity = 1,
        onBufferOverflow = DROP_OLDEST,
    ).apply {
        tryEmit(false)
    }
    val endcapsBottomSheetState: SharedFlow<Boolean> = _endcapsBottomSheetState
    private val _currentEndCapProducts: MutableStateFlow<List<Product>> =
        MutableStateFlow(emptyList())
    val currentEndCapProducts: StateFlow<List<Product>> = _currentEndCapProducts

    fun updateEndCapProduct(products: List<Product>) {
        _currentEndCapProducts.update { products }
    }

    fun showAllEndCapProducts() {
        _endcapsBottomSheetState.tryEmit(true)
    }

    fun observeFamilies(parent: ProductCategory): Observable<List<UiCategory>> =
        repository.observeCategories(parent)
            .map { categories -> categories.map { UiCategory(it) } }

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
