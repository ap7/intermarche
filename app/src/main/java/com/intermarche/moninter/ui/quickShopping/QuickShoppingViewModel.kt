package com.intermarche.moninter.ui.quickShopping

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.core.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.favourite.ShoppingListItem
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.domain.quickShopping.QuickShoppingUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber

class QuickShoppingViewModelFactory(
    private val quickShoppingUseCase: QuickShoppingUseCase,
    private val shoppingCart: ShoppingCart,
    private val resources: AndroidResources,
    private val userSession: UserSession,
    private val tagContext: TagContext,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return QuickShoppingViewModel(
            quickShoppingUseCase,
            shoppingCart,
            resources,
            userSession,
            tagContext,
            quantityUpdateUseCase,
        ) as T
    }
}

class QuickShoppingViewModel(
    private val quickShoppingUseCase: QuickShoppingUseCase,
    private val shoppingCart: ShoppingCart,
    private val resources: AndroidResources,
    private val userSession: UserSession,
    tagContext: TagContext,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : QuantityUpdateViewModel(quantityUpdateUseCase, tagContext),
    LifecycleObserver {

    private val compositeDisposable = CompositeDisposable()

    var lastOrderDataHolder by mutableStateOf(QuickShoppingLastOrderUiState())
        private set

    var favoritesDataHolder by mutableStateOf(QuickShoppingFavoritesUiState())
        private set

    var shoppingListDataHolder by mutableStateOf(QuickShoppingListsUiState())
        private set

    private val lastOrderProducts = arrayListOf<Product>()
    val lastOrderAvailableProducts = arrayListOf<Product>()
    private val favoriteProducts = arrayListOf<Product>()

    var addAllCases: QuickShoppingAddAllCases? = null

    fun getLastOrderProducts() {
        compositeDisposable += quickShoppingUseCase.getProductsFromLastOrder()
            .subscribeOn(ItmSchedulers.io())
            .map {
                it.map { product ->
                    product.toCellModel(
                        shoppingCart[product.getIdProduct()],
                        countryLocale,
                        resources,
                    )
                }
            }
            .observeOn(ItmSchedulers.mainThread())
            .doOnSubscribe {
                lastOrderProducts.clear()
                lastOrderAvailableProducts.clear()
                lastOrderDataHolder =
                    lastOrderDataHolder.copy(loading = true, listCellProducts = emptyList())
            }
            .doFinally {
                getFavoriteProducts()
                getShoppingLists()
            }
            .subscribe(
                {
                    lastOrderProducts.addAll(it.map { it.product })
                    lastOrderDataHolder = lastOrderDataHolder.copy(listCellProducts = it)
                    prepareAvailableProducts()
                    lastOrderDataHolder = lastOrderDataHolder.copy(loading = false, error = null)
                },
                {
                    Timber.d(it.toString())
                    lastOrderDataHolder =
                        lastOrderDataHolder.copy(error = it, loading = false)
                },
            )
    }

    private fun getFavoriteProducts() {
        compositeDisposable += quickShoppingUseCase.getFavoriteProducts()
            .map {
                it.map { product ->
                    product.toCellModel(
                        shoppingCart[product.getIdProduct()],
                        countryLocale,
                        resources,
                    )
                }
            }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .doOnSubscribe {
                favoriteProducts.clear()
                favoritesDataHolder = favoritesDataHolder.copy(
                    loading = true,
                    listCellProducts = emptyList(),
                )
            }
            .doFinally {
                favoritesDataHolder = favoritesDataHolder.copy(loading = false)
            }
            .subscribe(
                {
                    favoriteProducts.addAll(it.map { it.product })
                    favoritesDataHolder = favoritesDataHolder.copy(listCellProducts = it)
                },
                {
                    Timber.d("Error while fetching last order products")
                    favoritesDataHolder = favoritesDataHolder.copy(listCellProducts = null)
                },
            )
    }

    fun getShoppingLists() {
        compositeDisposable += quickShoppingUseCase.getShoppingLists()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(
                {
                    shoppingListDataHolder = shoppingListDataHolder.copy(listItem = it)
                },
                {
                    Timber.d("Error while fetching shopping lists")
                    shoppingListDataHolder = shoppingListDataHolder.copy(listItem = null)
                },
            )
    }

    private fun prepareAvailableProducts() {
        compositeDisposable += quickShoppingUseCase.getAvailableProductsFromList(
            lastOrderProducts,
            shoppingCart,
        )
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread()).subscribe(
                { filteredList ->
                    lastOrderAvailableProducts.addAll(filteredList)
                    lastOrderDataHolder = lastOrderDataHolder.copy(
                        filteredAvailableProductsPrice = filteredList.map { it.price }.sum(),
                        filteredAvailableProductsQuantity = filteredList.size,
                    )
                    computeAddAllCases(filteredList, lastOrderProducts.size == filteredList.size)
                },
                {
                    Timber.d("Error while filtering available products")
                },
            )
    }

    private fun computeAddAllCases(list: List<Product>, noneRemoved: Boolean) {
        val case = when {
            list.isEmpty() -> QuickShoppingAddAllCases.Empty()
            list.all { !it.isAvailable } -> QuickShoppingAddAllCases.NoneAvailable()
            list.none { !it.isAvailable } -> QuickShoppingAddAllCases.AllAvailable()
            else -> QuickShoppingAddAllCases.SomeAvailable()
        }
        case.productsRemoved = !noneRemoved
        addAllCases = case
    }

    private fun mapCellListWithShoppingCart(
        originList: List<CellProductModel>? = null,
    ): List<CellProductModel>? {
        return originList?.map {
            it.product
        }?.map {
            it.toCellModel(
                shoppingCart[it.getIdProduct()],
                resources = resources,
                locale = countryLocale,
            )
        }
    }

    fun addAllProductsToCart() = viewModelScope.launch(backgroundDispatcher) {
        quantityUpdateUseCase.addAllToCart(lastOrderAvailableProducts.map { it to 1 })
    }

    fun updateCellList() {
        compositeDisposable += shoppingCart.observeChanges(CartType.ALL)
            .distinctUntilChanged()
            .map {
                Pair(
                    mapCellListWithShoppingCart(lastOrderDataHolder.listCellProducts),
                    mapCellListWithShoppingCart(favoritesDataHolder.listCellProducts),
                )
            }.observeOn(ItmSchedulers.mainThread())
            .subscribe({
                Timber.e("observe Change")
                lastOrderDataHolder =
                    lastOrderDataHolder.copy(listCellProducts = it.first)
                favoritesDataHolder =
                    favoritesDataHolder.copy(listCellProducts = it.second)
            }, {
                Timber.e(it.toString())
            })
    }

    fun refreshShoppingList() {
        getShoppingLists()
    }

    fun isUserSignedIn() = userSession.isSignedIn()

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }
}

sealed class QuickShoppingActions {
    object RetryLastOrder : QuickShoppingActions()
    object AddAllProducts : QuickShoppingActions()
    object GoShopping : QuickShoppingActions()
    object CreateShoppingList : QuickShoppingActions()
    object DisplayedShoppingList : QuickShoppingActions()
    class SeeShoppingListDetail(val item: ShoppingListItem) : QuickShoppingActions()
}

sealed class QuickShoppingAddAllCases(var productsRemoved: Boolean = false) {
    class Empty : QuickShoppingAddAllCases()
    class NoneAvailable : QuickShoppingAddAllCases()
    class SomeAvailable : QuickShoppingAddAllCases()
    class AllAvailable : QuickShoppingAddAllCases()
}

data class QuickShoppingLastOrderUiState(
    val loading: Boolean = true,
    val listCellProducts: List<CellProductModel>? = null,
    val filteredAvailableProductsQuantity: Int = 0,
    val filteredAvailableProductsPrice: Double = 0.0,
    val error: Throwable? = null,
)

data class QuickShoppingFavoritesUiState(
    val loading: Boolean = true,
    val listCellProducts: List<CellProductModel>? = null,
)

data class QuickShoppingListsUiState(
    val loading: Boolean = true,
    val listItem: List<ShoppingListItem>? = null,
)
