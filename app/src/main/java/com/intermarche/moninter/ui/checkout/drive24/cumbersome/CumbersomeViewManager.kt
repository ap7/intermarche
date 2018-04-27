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
import com.intermarche.moninter.ui.cart.UiUniverse
import com.intermarche.moninter.ui.cart.decoratePrice
import com.intermarche.moninter.ui.cart.decoratePriceBeforeDiscount
import com.intermarche.moninter.ui.order.ReadOnlyProductView
import com.intermarche.moninter.ui.order.UiReadOnlyProduct
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.Binder
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate.Item
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy
import java.util.Currency
import java.util.Locale

class CumbersomeViewManager(private val view: RecyclerView,
                            products: List<ShoppingCart.Item>,
                            universes: List<UiUniverse>,
                            onDeleteProductsClicked: () -> Unit) {

    private val orderAdapter by unsafeLazy {
        ArrayAdapter<Item>(MixedDelegate(
                Binder(R.id.type_cumbersome_recap_item,
                       R.layout.cumbersome_list_recap_item,
                       { view -> CumbersomeRecapView(view, onDeleteProductsClicked) }),
                Binder(R.id.type_cumbersome_product_header,
                       R.layout.universe_list_header,
                       { view -> CumbersomeHeaderView(view) }),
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
        orderAdapter.setItems(computeItemList(products, universes))
    }

    private fun computeItemList(product: List<ShoppingCart.Item>, universes: List<UiUniverse>): MutableList<MixedDelegate.Item> {
        product.partition { cell -> universes.any { it.id == cell.product.universeId } }.run {
            val productsGrouped = first.groupBy { it.product.universeId }
            val productsWithoutUniverses = second
            val resultList = mutableListOf<Item>(UiCumbersomeRecap())
            universes.fold(resultList) { acc, universe ->
                //list all available products grouped by universe
                acc.apply {
                    productsGrouped[universe.id]?.let {
                        add(UiCumbersomeHeader(title = view.resources.getString(R.string.universe_products_list_header, universe.name, it.size)))
                        addAll(it.map { it.toReadOnlyProduct(resources = AndroidResources(view.context)) })
                    }
                }
            }.apply {
                with(productsWithoutUniverses.size) {
                    if (this > 0) {
                        add(UiCumbersomeHeader(title = view.resources.getString(R.string.universe_products_list_header_other_categories, this)))
                        addAll(productsWithoutUniverses.map { it.toReadOnlyProduct(resources = AndroidResources(view.context)) })
                    }
                }
            }
            return resultList
        }
    }

    fun hide() {
        view.hide(animated = true)
    }

    fun show() {
        view.show(animated = true)
    }
}

data class UiCumbersomeRecap(override val viewType: Int = R.id.type_cumbersome_recap_item) : MixedDelegate.Item

data class UiCumbersomeHeader(override val viewType: Int = R.id.type_cumbersome_product_header, val title: String) : MixedDelegate.Item

fun ShoppingCart.Item.toReadOnlyProduct(locale: Locale = Locale.getDefault(), localCurrency: Currency = currency, resources: AndroidResources): UiReadOnlyProduct {
    return UiReadOnlyProduct(product = product,
                             description = product.decorateLabel,
                             imageUrl = product.imageUrl,
                             totalPriceLabel = decoratePrice(resources, locale, localCurrency),
                             totalInitialPriceLabel = decoratePriceBeforeDiscount(locale, localCurrency),
                             quantityLabel = getQuantityLabel(locale),
                             locale = locale,
                             currency = localCurrency,
                             resources = resources)
}