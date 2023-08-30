package com.intermarche.moninter.ui.shared.dialog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.core.analytics.TagContext
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.product.Product
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

open class QuantityUpdateViewModel(
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    open val tagContext: TagContext,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    fun updateItemQuantity(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int = 0,
        offerId: String? = null,
    ) = viewModelScope.launch(backgroundDispatcher) {
        tagContext.updateProductQuantity(newQuantity)
        quantityUpdateUseCase.addToCart(product, newQuantity - oldQuantity, offerId)
    }

    fun isProductAdditionLimitExceededForProducts(product: Product): Boolean {
        return quantityUpdateUseCase.willITMProductCountExceed(product)
    }

    fun getShoppingCartItemQuantity(product: Product, offerId: String? = null): Int {
        return quantityUpdateUseCase.getShoppingCartItemQuantity(product, offerId) ?: 0
    }
}
