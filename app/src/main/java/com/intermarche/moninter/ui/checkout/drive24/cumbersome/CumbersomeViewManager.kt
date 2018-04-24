package com.intermarche.moninter.ui.checkout.drive24.cumbersome

import android.support.v7.widget.DividerItemDecoration
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.decorateLabel
import com.intermarche.moninter.core.getQuantityLabel
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.cart.decoratePrice
import com.intermarche.moninter.ui.cart.decoratePriceBeforeDiscount
import com.intermarche.moninter.ui.order.ReadOnlyProductView
import com.intermarche.moninter.ui.order.UiReadOnlyProduct
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.Binder
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate.Item
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy
import java.util.Currency
import java.util.Locale

class CumbersomeViewManager(private val view: RecyclerView,
                            products: List<ShoppingCart.Item>,
                            onDeleteProductsClicked: () -> Unit) {

    private val orderAdapter by unsafeLazy {
        ArrayAdapter<Item>(MixedDelegate(
                Binder(R.id.type_cumbersome_recap_item,
                       R.layout.cumbersome_list_recap_item,
                       { view -> CumbersomeRecapView(view, onDeleteProductsClicked) }),
                Binder(R.id.type_read_only_product_item,
                       R.layout.product_list_item_read_only,
                       { view -> ReadOnlyProductView(view) })
        )).also { view.adapter = it }
    }

    init {
        view.apply {
            layoutManager = LinearLayoutManager(context)
            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
        }
        val itemList = mutableListOf<Item>(UiCumbersomeRecap())
                .apply {
                    addAll(products.map {
                        it.toReadOnlyProduct(locale = Locale.getDefault(),
                                             currency = currency,
                                             resources = AndroidResources(view.context))
                    })
                }
        orderAdapter.setItems(itemList)
    }

    fun hide() {
        view.hide(animated = true)
    }

    fun show() {
        view.show(animated = true)
    }

    fun startLoading() {
        deleteButton()?.startAnimation()
    }

    fun endLoading() {
        deleteButton()?.revertAnimation()
    }

    private fun deleteButton(): LoadingButton? {
        return view.findViewHolderForAdapterPosition(0)?.itemView?.findViewById(R.id.cumbersome_recap_delete_button)
    }
}

fun ShoppingCart.Item.toReadOnlyProduct(locale: Locale, currency: Currency, resources: AndroidResources): UiReadOnlyProduct {
    return UiReadOnlyProduct(product = product,
                             description = product.decorateLabel,
                             imageUrl = product.imageUrl,
                             totalPriceLabel = decoratePrice(resources, locale, currency),
                             totalInitialPriceLabel = decoratePriceBeforeDiscount(locale, currency),
                             quantityLabel = getQuantityLabel(locale),
                             locale = locale,
                             currency = currency,
                             resources = resources)
}