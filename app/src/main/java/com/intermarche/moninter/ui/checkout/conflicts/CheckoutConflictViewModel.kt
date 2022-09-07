package com.intermarche.moninter.ui.checkout.conflicts

import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase.Deliveries
import com.intermarche.moninter.domain.checkout.isNull
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.cart.ConflictItemType
import com.intermarche.moninter.ui.cart.ConflictItemType.INVALID_ADVANTAGE
import com.intermarche.moninter.ui.cart.ConflictItemType.NO_STOCK
import com.intermarche.moninter.ui.cart.ConflictItemType.STOCK_CHANGED
import com.intermarche.moninter.ui.cart.ConflictItemType.UNAVAILABLE
import com.intermarche.moninter.ui.cart.UiConflictCartHeaderItem
import com.intermarche.moninter.ui.cart.UiConflictCartItem
import com.intermarche.moninter.ui.cart.toUiConflictCartItem
import com.intermarche.moninter.ui.checkout.delivery.CheckoutFooterUiState
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import java.util.Locale
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class CheckoutConflictViewModel(
    private val shoppingCart: ShoppingCart,
    private val androidResources: AndroidResources,
    private val locale: Locale = countryLocale,
    private val deliveries: Deliveries?,
    tagContext: TagContext,
    private val conflict: CheckoutConflicts,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : QuantityUpdateViewModel(quantityUpdateUseCase, tagContext), LifecycleObserver {

    val compositeDisposable: CompositeDisposable = CompositeDisposable()

    var unavailableProductsList = MutableLiveData<ArrayList<UiConflictCartHeaderItem>>()

    private val _state = MutableStateFlow(
        CheckoutFooterUiState(
            actionLabelRes = R.string.checkout_conflict_validation
        )
    )
    val state: StateFlow<CheckoutFooterUiState> = _state

    init {
        unavailableProductsList.value = ArrayList()
    }

    var shouldFinishActivityListener: ShouldFinishActivityListener? = null

    fun updateData() {
        compositeDisposable.clear()
        compositeDisposable += shoppingCart.observeItems(ALL)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ onSuccess() }, ::handleError)
    }

    override fun onCleared() {
        compositeDisposable.clear()
        super.onCleared()
    }

    private fun onSuccess() {
        /*
      Add section header if list of invalidAdvantagesProducts not emty
       */
        unavailableProductsList.value?.clear()
        val productsList = ArrayList<UiConflictCartHeaderItem>()

        setListProducts(INVALID_ADVANTAGE, productsList, conflict.invalidAdvantagesProducts)
        setListProducts(NO_STOCK, productsList, conflict.noStockProducts)
        setListProducts(UNAVAILABLE, productsList, conflict.unavailableProducts)
        setListProducts(STOCK_CHANGED, productsList, conflict.stockChanged)

        if (productsList.none { it is UiConflictCartItem }) {
            shouldFinishActivityListener?.onShouldFinishActivity()
        } else {
            unavailableProductsList.value = productsList

            val balance = shoppingCart.getTotalCartsPrice()
            val savings = shoppingCart.lastGlobalCartValorisation?.totalDiscount ?: 0.0

            _state.update {
                it.copy(
                    itemsCount = shoppingCart.getTotalItemsCount(),
                    balance = balance,
                    savings = - savings,
                    total = balance + savings
                )
            }
        }
    }

    private fun handleError(t: Throwable) {
        Timber.e(t)
    }

    private fun setListProducts(
        conflictItemType: ConflictItemType,
        productList: ArrayList<UiConflictCartHeaderItem>,
        conflictEan13List: List<String>?
    ) {
        val uiConflictCartItemList = mutableListOf<UiConflictCartItem>()
        conflictEan13List?.forEach {
            shoppingCart[it]?.let {
                uiConflictCartItemList.add(
                    it.toUiConflictCartItem(
                        type = conflictItemType,
                        isHeader = false,
                        locale = locale,
                        currency = currency,
                        resources = androidResources
                    )
                )
            }
        }
        if (uiConflictCartItemList.isEmpty()) return
        if (conflictItemType == INVALID_ADVANTAGE || conflictItemType == STOCK_CHANGED) {
            productList.add(UiConflictCartHeaderItem(conflictItemType, true))
        } else {
            if (productList.firstOrNull { it.isHeaderView && it.typeConflict == NO_STOCK } == null) {
                productList.add(UiConflictCartHeaderItem(NO_STOCK, true))
            }
        }
        productList.addAll(uiConflictCartItemList)
    }

    fun getRedirectionOnActionButton(): RedirectionOnAction {
        return deliveries?.let {
            if (conflict.invalidAdvantagesProducts.isNotEmpty() && conflict.noStockProducts.isEmpty() && conflict.unavailableProducts.isEmpty() && !it.isNull()) {
                return ToDeliveryMethods(it)
            } else {
                ToShoppingCart()
            }
        } ?: ToShoppingCart()
    }

    fun deleteUnavailableItems(): List<Pair<Product, Int>> {
        val unavailable = shoppingCart.getItems().filter { !it.product.isAvailable }
        val undoRemove = unavailable
            .map {
                Pair(it.product, it.quantityIncrementCount)
            }
        deleteListItems(items = unavailable)
        return undoRemove
    }

    private fun deleteListItems(items: List<Item>) {
        shoppingCart.delete(items)
    }

    fun addListOfProductToCart(productsQuantity: List<Pair<Product, Int>>) =
        viewModelScope.launch(backgroundDispatcher) {
            quantityUpdateUseCase.addAllToCart(productsQuantity)
        }
}

interface ShouldFinishActivityListener {
    fun onShouldFinishActivity()
}

/* *****************************************************
 *  Factory for injector                               *
 * *****************************************************/
class CheckoutConflictViewModelFactory(
    private val shoppingCart: ShoppingCart,
    private val resources: AndroidResources,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val locale: Locale = countryLocale
) {

    fun supply(
        deliveries: Deliveries?,
        tagContext: TagContext,
        conflicts: CheckoutConflicts
    ) = CheckoutConflictViewModel(
        shoppingCart = shoppingCart,
        androidResources = resources,
        locale = locale,
        deliveries = deliveries,
        conflict = conflicts,
        tagContext = tagContext,
        quantityUpdateUseCase = quantityUpdateUseCase
    )
}

sealed class RedirectionOnAction()
class ToDeliveryMethods(val deliveries: Deliveries) : RedirectionOnAction()
class ToShoppingCart() : RedirectionOnAction()
class Undefined() : RedirectionOnAction()
