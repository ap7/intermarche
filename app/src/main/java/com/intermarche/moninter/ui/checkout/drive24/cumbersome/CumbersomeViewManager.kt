package com.intermarche.moninter.ui.checkout.drive24.cumbersome

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.decorateLabel
import com.intermarche.moninter.core.getQuantityLabel
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.cart.decoratePrice
import com.intermarche.moninter.ui.cart.decoratePriceBeforeDiscount
import com.intermarche.moninter.ui.shared.views.product.ReadOnlyProductView
import com.intermarche.moninter.ui.shared.views.product.UiReadOnlyProduct
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.Binder
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate.Item
import com.intermarche.moninter.utils.addView
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy
import java.util.Currency
import java.util.Locale

class CumbersomeViewManager(rootView: View,
                            products: List<ShoppingCart.Item>,
                            productCount: Int,
                            onDeleteProductsClicked: () -> Unit) {

    private var recyclerView: RecyclerView

    private val orderAdapter by unsafeLazy {
        ArrayAdapter<Item>(MixedDelegate(
                Binder(R.id.type_cumbersome_recap_item,
                       R.layout.cumbersome_list_recap_item,
                       { view -> CumbersomeRecapView(view, onDeleteProductsClicked) }),
                Binder(R.id.type_cumbersome_product_header,
                       R.layout.cumbersome_list_header,
                       { view -> CumbersomeHeaderView(view) }),
                Binder(R.id.type_read_only_product_item,
                       R.layout.product_list_item_read_only,
                       { view -> ReadOnlyProductView(view) })
        ))
    }


    init {
        (rootView as ViewGroup).apply { addView((R.layout.cumbersome_product_list)) }
        recyclerView = rootView.findViewById(R.id.delivery_cumbersome_products_list)
        recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
            adapter = orderAdapter.apply { setItems(computeItemList(products, productCount)) }
        }

    }

    private fun computeItemList(cumbersomeProducts: List<ShoppingCart.Item>, productCount: Int): List<MixedDelegate.Item> {
        return mutableListOf<Item>(UiCumbersomeRecap()).apply {
            add(UiCumbersomeHeader(count = recyclerView.resources.getString(R.string.delivery_drive24_cumbersome_list_header_count, cumbersomeProducts.size, productCount)))
            addAll(cumbersomeProducts.map { it.toReadOnlyProduct(resources = AndroidResources(recyclerView.context)) })
        }.toList()
    }

    fun hide() {
        recyclerView.hide(animated = true)
    }

    fun show() {
        recyclerView.show(animated = true)
    }
}

data class UiCumbersomeRecap(override val viewType: Int = R.id.type_cumbersome_recap_item) : MixedDelegate.Item

data class UiCumbersomeHeader(override val viewType: Int = R.id.type_cumbersome_product_header, val count: String) : MixedDelegate.Item

fun ShoppingCart.Item.toReadOnlyProduct(locale: Locale = Locale.getDefault(), localCurrency: Currency = currency, resources: AndroidResources): UiReadOnlyProduct {
    return UiReadOnlyProduct(product = product,
                             description = product.decorateLabel,
                             imageUrl = product.imageUrl,
                             totalPriceLabel = decoratePrice(resources, locale, localCurrency),
                             totalInitialPriceLabel = decoratePriceBeforeDiscount(locale, localCurrency),
                             quantityLabel = getQuantityLabel(locale),
                             locale = locale,
                             currency = localCurrency,
                             resources = resources,
                             quantityIncrementCount = quantityIncrementCount,
                             status = "")
}
