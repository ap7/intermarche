package com.intermarche.moninter.ui.cart.cartitemcomment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.BackgroundDispatcher
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.cart.ShoppingCartsUseCase
import com.intermarche.moninter.domain.product.Product
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CartItemCommentViewModel(
    private val shoppingCartsUseCase: ShoppingCartsUseCase,
    private val tagManager: TagManager,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    fun addOrUpdateComment(product: Product, comment: String) = viewModelScope.launch(backgroundDispatcher) {
        tagManager.tagAddCartCommentProduct(product.itemId)
        shoppingCartsUseCase.addOrUpdateComment(product = product, comment = comment)
    }
}

class CartItemCommentViewModelFactory(
    private val shoppingCartsUseCase: ShoppingCartsUseCase,
    private val tagManager: TagManager,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CartItemCommentViewModel(
            shoppingCartsUseCase = shoppingCartsUseCase,
            tagManager = tagManager,
        ) as T
    }
}
