package com.intermarche.moninter.ui.checkout.conflicts

import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase.Deliveries
import com.intermarche.moninter.domain.checkout.isNull
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.cart.ConflictItemType
import com.intermarche.moninter.ui.cart.ConflictItemType.INVALID_ADVANTAGE
import com.intermarche.moninter.ui.cart.ConflictItemType.NO_STOCK
import com.intermarche.moninter.ui.cart.ConflictItemType.STOCK_CHANGED
import com.intermarche.moninter.ui.cart.ConflictItemType.UNAVAILABLE
import com.intermarche.moninter.ui.cart.UiConflictCartHeaderItem
import com.intermarche.moninter.ui.cart.UiConflictCartItem
import com.intermarche.moninter.ui.cart.toUiConflictCartItem
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import com.intermarche.moninter.ui.checkout.UiCartFooter
import com.intermarche.moninter.ui.checkout.toUiShoppingCartSummary
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.views.FooterCartView
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import java.util.Locale

class CheckoutConflictViewModel(shoppingCart: ShoppingCart,
                                private val androidResources: AndroidResources,
                                private val locale: Locale = Locale.getDefault(),
                                private val deliveries: Deliveries?,
                                private val footerCartView: FooterCartView,
                                userSession: UserSession,
                                tagContext: TagContext,
                                private val conflict: CheckoutConflicts
) : QuantityUpdateViewModel(shoppingCart, userSession, tagContext), LifecycleObserver {


    val compositeDisposable: CompositeDisposable = CompositeDisposable()

    var unavailableProductsList = MutableLiveData<ArrayList<UiConflictCartHeaderItem>>()

    init {
        unavailableProductsList.value = ArrayList()
    }

    var shouldFinishActivityListener: ShouldFinishActivityListener? = null

    fun updateData() {
        compositeDisposable.clear()
        compositeDisposable += shoppingCart.observeItems(if (FeatureFlippingConfig.isMarketplacev2Enabled()) ALL else ITM)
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
            val totalPrice = if (FeatureFlippingConfig.isMarketplacev2Enabled()) shoppingCart.getTotalCartsPrice() else shoppingCart.totalPriceItm
            val totalItemsCount = if (FeatureFlippingConfig.isMarketplacev2Enabled()) shoppingCart.getTotalItemsCount() else shoppingCart.countUniqueItm
            val shoppingCartSummary = ShoppingCartSummary(totalPrice, totalItemsCount)
            val uiCartFooter: UiCartFooter = shoppingCartSummary.toUiShoppingCartSummary(androidResources, locale)
            val totalPriceFormatted = PriceFormatter.format(locale, currency, totalPrice, round = true)
            footerCartView.update(totalPriceFormatted, uiCartFooter.itemCountLabel)
        }


    }

    private fun handleError(t: Throwable) {
        Timber.e(t)
    }

    private fun setListProducts(conflictItemType: ConflictItemType, productList: ArrayList<UiConflictCartHeaderItem>, conflictEan13List: List<String>?) {
        val uiConflictCartItemList = mutableListOf<UiConflictCartItem>()
        conflictEan13List?.forEach {
            shoppingCart[it]?.let {
                uiConflictCartItemList.add(it.toUiConflictCartItem(type = conflictItemType, isHeader = false, locale = locale, currency = currency, resources = androidResources))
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

    fun addListOfProductToCart(productsQuantity: List<Pair<Product, Int>>) {
        productsQuantity.forEach {
            updateItemQuantity(product = it.first, newQuantity = it.second, withSync = false)
        }
    }

}

interface ShouldFinishActivityListener {
    fun onShouldFinishActivity()
}


/* *****************************************************
 *  Factory for injector                               *
 * *****************************************************/
class CheckoutConflictViewModelFactory(private val shoppingCart: ShoppingCart,
                                       private val resources: AndroidResources,
                                       private val userSession: UserSession,
                                       private val locale: Locale = Locale.getDefault()) {

    fun supply(deliveries: Deliveries?, footerCartView: FooterCartView, tagContext: TagContext, conflicts: CheckoutConflicts) = CheckoutConflictViewModel(
            shoppingCart = shoppingCart,
            androidResources = resources,
            locale = locale,
            footerCartView = footerCartView,
            deliveries = deliveries,
            conflict = conflicts,
            userSession = userSession,
            tagContext = tagContext
    )
}

sealed class RedirectionOnAction()
class ToDeliveryMethods(val deliveries: Deliveries) : RedirectionOnAction()
class ToShoppingCart() : RedirectionOnAction()
class Undefined() : RedirectionOnAction()


