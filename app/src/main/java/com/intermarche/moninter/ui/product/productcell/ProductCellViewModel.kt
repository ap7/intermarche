package com.intermarche.moninter.ui.product.productcell

import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.core.calculatePriceBeforeDiscount
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.formatQuantity
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getQuantity
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale

class ProductCellViewModel(
    private val product: Product,
    private val quantity: Int,
    private val isConnected: Boolean,
    private val cartRendering: CellProductCartRendering = CellProductCartRendering.SHELF,
) {
    val itemId: String? = product.itemId

    private var listenerItem: ((CellProductActions, ShoppingCart.Item) -> Unit)? = null

    fun initListener(listenerItem: (CellProductActions, ShoppingCart.Item) -> Unit) {
        this.listenerItem = listenerItem
    }

    val item: ShoppingCart.Item = ShoppingCart.Item(
        product = product,
        quantityIncrementCount = quantity,
        acceptsSubstitution = true,
        isSynced = false,
        price = product.price,
    )

    val listener: (CellProductActions, CellProductUiState) -> Unit = { action, _ ->
        listenerItem?.invoke(action, item)
    }

    val overflowActions = arrayListOf<Pair<String, () -> Unit>>()

    val state: CellProductUiState

    init {
        state = product.toCellProductUiState(
            cartRendering,
            buildQuantityLabel(),
            quantity,
            price = buildPrice(),
            strikeThroughPrice = buildStrikethroughPrice(),
        )
        buildOverflowActions()
    }

    private fun buildQuantityLabel(): String {
        return formatQuantity(
            quantity = product.getQuantity(quantity),
            type = product.type,
        )
    }

    private fun buildPrice(): String {
        return PriceFormatter.format(price = product.price)
    }

    private fun buildStrikethroughPrice(): String? {
        return with(product) {
            this.calculatePriceBeforeDiscount(1, cartRendering == CellProductCartRendering.CART)
        }?.run {
            PriceFormatter.format(countryLocale, currency, this)
        }
    }

    private fun buildOverflowActions() {
        if (isShoppingListAllowed()) {
            overflowActions.add(
                0,
                getStringI18N(R.string.scan_history_add_list) to {
                    listenerItem?.invoke(CellProductActions.SHOPPING_LIST, item)
                },
            )
        }
    }

    private fun isShoppingListAllowed(): Boolean {
        return (
            !product.isMarketPlace &&
                product.idProduit.isNotBlank() &&
                isConnected
            )
    }
}
