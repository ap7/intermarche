package com.intermarche.moninter.ui.checkout.conflicts

import android.content.Context
import android.view.View
import androidx.databinding.ObservableArrayList
import androidx.lifecycle.Lifecycle.Event.ON_RESUME
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.LiveData
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import androidx.recyclerview.widget.DividerItemDecoration
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.decorateLabel
import com.intermarche.moninter.core.decoratePrice
import com.intermarche.moninter.core.decoratePriceBeforeDiscount
import com.intermarche.moninter.core.toPricePerUnitLabel
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.hasUnitDiscount
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import com.intermarche.moninter.ui.checkout.UiCartFooter
import com.intermarche.moninter.ui.checkout.toUiShoppingCartSummary
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ImportantPictoViewModel
import com.intermarche.moninter.ui.shared.views.FooterCartView
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.benefit.toUiBenefit
import com.intermarche.moninter.ui.shared.views.product.chooseImportantPictoAsViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.isNullOrEmpty
import com.jakewharton.rxrelay2.BehaviorRelay
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import java.util.Currency
import java.util.Locale

class CheckoutConflictViewModel(shoppingCart: ShoppingCart,
                                private val resources: AndroidResources,
                                private val locale: Locale = Locale.getDefault(),
                                private val filledSynchronizedItems: FilledSynchronizedItems,
                                private val footerCartView: FooterCartView,
                                val replaceItem: (Product) -> Unit,
                                val showQuantitypicker: (ShoppingCart.Item) -> Unit,
                                private val finishActivity: () -> Unit) : QuantityPickerViewModel(shoppingCart), LifecycleObserver {


    var itemsToDelete = mutableListOf<Item>()
    var deleteNoStock = false
    val compositeDisposable: CompositeDisposable = CompositeDisposable()

    fun setData() {
        compositeDisposable += shoppingCart.observeItems()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(::onSuccess, ::handleError)

    }

    override fun onCleared() {
        compositeDisposable.clear()
        super.onCleared()
    }

    var productToRemove: Product? = null
    /* *****************************************************
     * views
     * *****************************************************/

    val views = ObservableArrayList<AutobindedViewModel>()

    fun getDecorations(context: Context) = listOf(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))

    private fun onSuccess(products: Collection<Item>) {

        if (deleteNoStock) {
            finishActivity.invoke()
        } else {

            filledSynchronizedItems.invalid.noStockProducts.remove(productToRemove?.ean13)
            val itemToremove = filledSynchronizedItems.items.firstOrNull {
                it.product.ean13 == productToRemove?.ean13
            }
            if (itemToremove != null) {
                filledSynchronizedItems.items.remove(itemToremove)
            }
            val invalid = filledSynchronizedItems.invalid
            val items = filledSynchronizedItems.items

            val toReplaceItems = ArrayList<String>()
            toReplaceItems.addAll(invalid.noStockProducts)
            toReplaceItems.addAll(invalid.unavailableProducts)

            views.clear()
            if (!invalid.invalidAdvantagesProducts.isNullOrEmpty()) {
                views.add(CheckoutConflictHeaderViewModel(resources.getString(R.string.checkout_conflict_advantage_header), false, callback = {}))
                views.add(CheckoutConflictInfoItemViewModel(R.string.checkout_conflict_advantage_info))
                filledSynchronizedItems.invalid.invalidAdvantagesProducts.mapNotNull { ean ->
                    items.firstOrNull { item ->
                        item.product.ean13 == ean
                    }?.let {
                        ConflictProductViewModel(cartItem = it,
                                                 locale = locale,
                                                 currency = currency,
                                                 resources = resources,
                                                 replaceItem = replaceItem,
                                                 isAvailable = true,
                                                 showQuantitypicker = {
                                                     showQuantitypicker.invoke(it)
                                                 }


                        )
                    }
                }.let { views.addAll(it) }
            }

            if (!toReplaceItems.isNullOrEmpty()) {
                views.add(CheckoutConflictHeaderViewModel(resources.getString(R.string.checkout_conflict_no_stock_header) + "(" + toReplaceItems.size + ")", true, callback = {
                    deleteNoStock()
                }))
                views.add(CheckoutConflictInfoItemViewModel(R.string.checkout_conflict_no_stock_info))
                toReplaceItems.mapNotNull { ean ->
                    items.firstOrNull { item ->
                        item.product.ean13 == ean
                    }?.let {
                        itemsToDelete.add(it)
                        ConflictProductViewModel(cartItem = it,
                                                 locale = locale,
                                                 currency = currency,
                                                 resources = resources,
                                                 replaceItem = {
                                                     productToRemove = it
                                                     replaceItem.invoke(it)
                                                 },
                                                 isAvailable = false,
                                                 showQuantitypicker = {

                                                 }
                        )
                    }
                }.let { views.addAll(it) }
            }

            val shoppingCartSummary = ShoppingCartSummary(filledSynchronizedItems.amount, shoppingCart.countUnique)
            val uiCartFooter: UiCartFooter = shoppingCartSummary.toUiShoppingCartSummary(resources, locale)

            footerCartView.update(uiCartFooter.priceLabel, uiCartFooter.itemCountLabel)
        }
    }

    private fun handleError(t: Throwable) {
        Timber.e(t)
    }

    fun deleteNoStock() {
        deleteNoStock = true
        itemsToDelete.forEach {
            shoppingCart.delete(it.product)
        }
    }


}


/* *****************************************************
 * Conflict Product View Model
 * *****************************************************/

class ConflictProductViewModel(private val cartItem: ShoppingCart.Item,
                               locale: Locale,
                               currency: Currency,
                               resources: AndroidResources,
                               val replaceItem: (Product) -> Unit,
                               val isAvailable: Boolean,
                               val showQuantitypicker: (ShoppingCart.Item) -> Unit,
                               override val layout: Int = R.layout.checkout_conflict_product_item,
                               override val variable: Int = BR.model) : AutobindedViewModel {


    private val product = cartItem.product

    //================================================
    // Exposed data
    //================================================

    val description: CharSequence = product.decorateLabel
    val price: CharSequence = product.decoratePrice(resources, locale)
    val priceOrigin: CharSequence? = if (product.hasUnitDiscount) product.decoratePriceBeforeDiscount(locale,
                                                                                                      currency,
                                                                                                      1) else null
    val pricePerUnit: CharSequence = product.toPricePerUnitLabel(locale)
    val benefit: UiBenefit? = product.benefit?.toUiBenefit(resources, locale, currency)
    val hasBenefit: Boolean = product.benefit != null
    val imageUrl: String? = product.imageUrl
    val volume: String? = product.toVolumeLabel()
    val hasVolume: Boolean? = !product.toVolumeLabel().isNullOrEmpty()
    val conditioning: CharSequence = product.conditioning
    val importantPictoViewModel: ImportantPictoViewModel? = product.chooseImportantPictoAsViewModel()

    val quantity = cartItem.quantityIncrementCount.toString()

    fun onClickReplaceItem(view: View) {
        replaceItem.invoke(cartItem.product)
    }

    fun onQuantityClick(view: View) {
        showQuantitypicker.invoke(cartItem)
    }
}

/* *****************************************************
 *  Factory for injector
 * *****************************************************/
class CheckoutConflictViewModelFactory(private val shoppingCart: ShoppingCart,
                                       private val resources: AndroidResources,
                                       private val locale: Locale = Locale.getDefault()) {

    fun supply(filledSynchronizedItems: FilledSynchronizedItems, footerCartView: FooterCartView, finishActivity: () -> Unit, replaceItem: (Product) -> Unit, showQuantitypicker: (ShoppingCart.Item) -> Unit) = CheckoutConflictViewModel(
            shoppingCart = shoppingCart,
            resources = resources,
            locale = locale,
            footerCartView = footerCartView,
            filledSynchronizedItems = filledSynchronizedItems,
            finishActivity = finishActivity,
            showQuantitypicker = showQuantitypicker,
            replaceItem = replaceItem
    )
}
