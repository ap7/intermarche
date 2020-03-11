package com.intermarche.moninter.ui.checkout.conflicts

import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.cart.ConflictItemType
import com.intermarche.moninter.ui.cart.UiConflictCartHeaderItem
import com.intermarche.moninter.ui.cart.UiConflictCartItem
import com.intermarche.moninter.ui.cart.toUiConflictCartItem
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import com.intermarche.moninter.ui.checkout.UiCartFooter
import com.intermarche.moninter.ui.checkout.toUiShoppingCartSummary
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.views.FooterCartView
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.isNullOrEmpty
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import java.util.Locale

class CheckoutConflictViewModel(shoppingCart: ShoppingCart,
                                private val androidResources: AndroidResources,
                                private val locale: Locale = Locale.getDefault(),
                                private val deliveryMethods: DeliveryMethods,
                                private val footerCartView: FooterCartView,
                                userSession: UserSession,
                                tagContext: TagContext
) : QuantityUpdateViewModel(shoppingCart, userSession, tagContext), LifecycleObserver {


    val compositeDisposable: CompositeDisposable = CompositeDisposable()

    var unavailableProductsList = MutableLiveData<ArrayList<UiConflictCartHeaderItem>>()

    init {
        unavailableProductsList.value = ArrayList()
    }

    var shouldFinishActivityListener: ShouldFinishActivityListener? = null

    fun updateData() {
        compositeDisposable.clear()
        compositeDisposable += shoppingCart.observeItems(ITM)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(::onSuccess, ::handleError)
    }

    override fun onCleared() {
        compositeDisposable.clear()
        super.onCleared()
    }

    private fun onSuccess(products: Collection<Item>) {
        /*
      Add section header if list of invalidAdvantagesProducts not emty
       */
        unavailableProductsList.value?.clear()
        val productsList = ArrayList<UiConflictCartHeaderItem>()

        if (!deliveryMethods.conflict?.invalidAdvantagesProducts.isNullOrEmpty()) {
            productsList.add(UiConflictCartHeaderItem(ConflictItemType.INVALID_ADVANTAGE, true))
            deliveryMethods.conflict?.invalidAdvantagesProducts?.forEach { ean13 ->
                shoppingCart[ean13]?.let {
                    productsList.add(it.toUiConflictCartItem(ConflictItemType.INVALID_ADVANTAGE, false, locale, currency, androidResources))
                }
            }
        }

        /*
          Add section header if list of NO_STOCK or UNAVAILABLE not emty
         */
        if (!deliveryMethods.conflict?.noStockProducts.isNullOrEmpty() ||
                !deliveryMethods.conflict?.unavailableProducts.isNullOrEmpty()) {
            productsList.add(UiConflictCartHeaderItem(ConflictItemType.NO_STOCK, true))
        }


        deliveryMethods.conflict?.noStockProducts?.forEach {
            shoppingCart[it]?.let {
                productsList.add(it.toUiConflictCartItem(ConflictItemType.NO_STOCK, false, locale, currency, androidResources))
            }
        }
        deliveryMethods.conflict?.unavailableProducts?.forEach { ean13 ->
            shoppingCart[ean13]?.let {
                productsList.add(it.toUiConflictCartItem(ConflictItemType.UNAVAILABLE, false, locale, currency, androidResources))
            }
        }
        if (productsList.none { it is UiConflictCartItem }) {
            shouldFinishActivityListener?.onShouldFinishActivity()
        } else {
            unavailableProductsList.value = productsList
            val shoppingCartSummary = ShoppingCartSummary(shoppingCart.totalPriceItm, shoppingCart.countUniqueItm)
            val uiCartFooter: UiCartFooter = shoppingCartSummary.toUiShoppingCartSummary(androidResources, locale)
            val totalPriceFormatted = PriceFormatter.format(locale, currency, shoppingCart.totalPriceItm, round = true)
            footerCartView.update(totalPriceFormatted, uiCartFooter.itemCountLabel)
        }


    }

    private fun handleError(t: Throwable) {
        Timber.e(t)
    }

    fun getRedirectionOnActionButton(): RedirectionOnAction {
        return deliveryMethods.conflict?.let {
            if (it.invalidAdvantagesProducts.isNotEmpty() && (it.noStockProducts.isEmpty() || it.unavailableProducts.isEmpty())) {
                return ToDeliveryMethods(deliveryMethods)
            } else {
                ToShoppingCart()
            }
        } ?: Undefined()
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

    fun supply(deliveryMethods: DeliveryMethods, footerCartView: FooterCartView, tagContext: TagContext) = CheckoutConflictViewModel(
            shoppingCart = shoppingCart,
            androidResources = resources,
            locale = locale,
            footerCartView = footerCartView,
            deliveryMethods = deliveryMethods,
            userSession = userSession,
            tagContext = tagContext
    )
}

sealed class RedirectionOnAction()
class ToDeliveryMethods(val deliveryMethods: DeliveryMethods) : RedirectionOnAction()
class ToShoppingCart() : RedirectionOnAction()
class Undefined() : RedirectionOnAction()


