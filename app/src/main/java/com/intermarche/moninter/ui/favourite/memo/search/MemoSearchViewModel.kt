package com.intermarche.moninter.ui.favourite.memo.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.core.analytics.TagContext
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel

class MemoSearchViewModel(
    quantityUpdateUseCase: QuantityUpdateUseCase,
    tagContext: TagContext,
) : QuantityUpdateViewModel(quantityUpdateUseCase, tagContext)

class MemoSearchViewModelFactory(
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val tagContext: TagContext,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MemoSearchViewModel(quantityUpdateUseCase, tagContext) as T
    }
}
