package com.intermarche.moninter.ui.favourite.memo.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel

class MemoSearchViewModel(
    override val shoppingCart: ShoppingCart,
    override val userSession: UserSession,
    override val tagContext: TagContext
) : QuantityUpdateViewModel(shoppingCart, userSession, tagContext)

class MemoSearchViewModelFactory(
    private val shoppingCart: ShoppingCart,
    private val userSession: UserSession,
    private val tagContext: TagContext
) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return MemoSearchViewModel(shoppingCart, userSession, tagContext) as T
    }
}
