package com.intermarche.moninter.ui.checkout.conflicts

import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.cart.ConflictItemType
import com.intermarche.moninter.ui.cart.UiConflictCartHeaderItem
import com.intermarche.moninter.ui.cart.toUiConflictCartItem
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import com.intermarche.moninter.ui.checkout.UiCartFooter
import com.intermarche.moninter.ui.checkout.toUiShoppingCartSummary
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerViewModel
import com.intermarche.moninter.ui.shared.views.FooterCartView
import com.intermarche.moninter.utils.isNullOrEmpty
import io.reactivex.Completable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import java.util.Locale

class CheckoutConflictViewModel(shoppingCart: ShoppingCart,
                                private val androidResources: AndroidResources,
                                private val locale: Locale = Locale.getDefault(),
                                private val filledSynchronizedItems: FilledSynchronizedItems,
                                private val footerCartView: FooterCartView
) : QuantityPickerViewModel(shoppingCart), LifecycleObserver {


    val compositeDisposable: CompositeDisposable = CompositeDisposable()

    var unavailableProductsList = MutableLiveData<ArrayList<UiConflictCartHeaderItem>>()

    init {
        unavailableProductsList.value = ArrayList()
    }

    fun syncCart(): Completable = shoppingCart.syncForCheckout()

    fun updateData() {
        compositeDisposable += shoppingCart.observeItems()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(::onSuccess, ::handleError)
    }

    override fun onCleared() {
        compositeDisposable.clear()
        super.onCleared()
    }

    private fun onSuccess(products: Collection<Item>) {
        /*   unavailableProductsList.value?.clear()
           var productsList = ArrayList<UiConflictCartItem>()

           filledSynchronizedItems.invalid.invalidAdvantagesProducts.forEach {
               shoppingCart.get(it)?.let {
                   productsList?.add(it.toUiConflictCartItem(ConflictItemType.INVALID_ADVANTEGE, locale, currency, androidResources))
               }
           }
           filledSynchronizedItems.invalid.noStockProducts.forEach {
               shoppingCart.get(it)?.let {
                   productsList?.add(it.toUiConflictCartItem(ConflictItemType.UNAVAILABLE, locale, currency, androidResources))
               }
           }
           filledSynchronizedItems.invalid.unavailableProducts.forEach {
               shoppingCart.get(it)?.let {
                   productsList?.add(it.toUiConflictCartItem(ConflictItemType.No_STOCK, locale, currency, androidResources))
               }
           }

           unavailableProductsList?.let {
               it.value = productsList
           }*/

        unavailableProductsList.value?.clear()
        var productsList = ArrayList<UiConflictCartHeaderItem>()

        if (!filledSynchronizedItems.invalid.invalidAdvantagesProducts.isNullOrEmpty()) {
        }
        productsList?.add(UiConflictCartHeaderItem(ConflictItemType.INVALID_ADVANTEGE, true))

        filledSynchronizedItems.invalid.invalidAdvantagesProducts.forEach {
            shoppingCart.get(it)?.let {
                productsList?.add(it.toUiConflictCartItem(ConflictItemType.INVALID_ADVANTEGE, false, locale, currency, androidResources))
            }
        }
        filledSynchronizedItems.invalid.noStockProducts.forEach {
            shoppingCart.get(it)?.let {
                productsList?.add(it.toUiConflictCartItem(ConflictItemType.INVALID_ADVANTEGE, false, locale, currency, androidResources))
            }
        }
        filledSynchronizedItems.invalid.unavailableProducts.forEach {
            shoppingCart.get(it)?.let {
                productsList?.add(it.toUiConflictCartItem(ConflictItemType.INVALID_ADVANTEGE, false, locale, currency, androidResources))
            }
        }


        if (!filledSynchronizedItems.invalid.noStockProducts.isNullOrEmpty()) {
        }
        productsList?.add(UiConflictCartHeaderItem(ConflictItemType.No_STOCK, true))

        filledSynchronizedItems.invalid.invalidAdvantagesProducts.forEach {
            shoppingCart.get(it)?.let {
                productsList?.add(it.toUiConflictCartItem(ConflictItemType.No_STOCK, false, locale, currency, androidResources))
            }
        }
        filledSynchronizedItems.invalid.noStockProducts.forEach {
            shoppingCart.get(it)?.let {
                productsList?.add(it.toUiConflictCartItem(ConflictItemType.No_STOCK, false, locale, currency, androidResources))
            }
        }
        filledSynchronizedItems.invalid.unavailableProducts.forEach {
            shoppingCart.get(it)?.let {
                productsList?.add(it.toUiConflictCartItem(ConflictItemType.No_STOCK, false, locale, currency, androidResources))
            }
        }


        if (!filledSynchronizedItems.invalid.noStockProducts.isNullOrEmpty()) {
        }

        filledSynchronizedItems.invalid.invalidAdvantagesProducts.forEach {
            shoppingCart.get(it)?.let {
                productsList?.add(it.toUiConflictCartItem(ConflictItemType.UNAVAILABLE, false, locale, currency, androidResources))
            }
        }
        filledSynchronizedItems.invalid.noStockProducts.forEach {
            shoppingCart.get(it)?.let {
                productsList?.add(it.toUiConflictCartItem(ConflictItemType.UNAVAILABLE, false, locale, currency, androidResources))
            }
        }
        filledSynchronizedItems.invalid.unavailableProducts.forEach {
            shoppingCart.get(it)?.let {
                productsList?.add(it.toUiConflictCartItem(ConflictItemType.UNAVAILABLE, false, locale, currency, androidResources))
            }
        }



        unavailableProductsList?.let {
            it.value = productsList
        }


        val shoppingCartSummary = ShoppingCartSummary(filledSynchronizedItems.amount, shoppingCart.countUnique)
        val uiCartFooter: UiCartFooter = shoppingCartSummary.toUiShoppingCartSummary(androidResources, locale)
        footerCartView.update(uiCartFooter.priceLabel, uiCartFooter.itemCountLabel)
    }

    private fun handleError(t: Throwable) {
        Timber.e(t)
    }

    fun deleteUnavailableItems(): List<Pair<Product, Int>> {
        val unAvailable = shoppingCart.getItems().filter { !it.product.isAvailable }
        val undoRemove = unAvailable
                .map {
                    Pair(it.product, it.quantityIncrementCount)
                }
        deleteListItems(items = unAvailable)
        return undoRemove
    }

    fun deleteListItems(items: List<ShoppingCart.Item>) {
        shoppingCart.delete(items.map { it.product }, true)
    }

    fun addListOfProductToCart(productsQuantity: List<Pair<Product, Int>>) {
        productsQuantity.forEach {
            updateItemQuantity(product = it.first, newQuantity = it.second, withSync = false)
        }
       // syncCart()
    }

}


/* *****************************************************
 *  Factory for injector
 * *****************************************************/
class CheckoutConflictViewModelFactory(private val shoppingCart: ShoppingCart,
                                       private val resources: AndroidResources,
                                       private val locale: Locale = Locale.getDefault()) {

    fun supply(filledSynchronizedItems: FilledSynchronizedItems, footerCartView: FooterCartView
    ) = CheckoutConflictViewModel(
            shoppingCart = shoppingCart,
            androidResources = resources,
            locale = locale,
            footerCartView = footerCartView,
            filledSynchronizedItems = filledSynchronizedItems
    )
}

