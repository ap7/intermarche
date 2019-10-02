package com.intermarche.moninter.ui.favourite

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class FavouriteListProductHeaderViewModel(val title: String,
                                          val isSeeUniverseVisible: Boolean = false,
                                          val universe: ProductCategory? = null,
                                          val onSeeUniverseClick: ((ProductCategory) -> Unit)? = null,
                                          override val layout: Int = R.layout.universe_list_header_with_availability,
                                          override val variable: Int = BR.model) : AutobindedViewModel {
    fun onSeeUniverseClick() {
        universe?.let {
            onSeeUniverseClick?.invoke(it)
        }
    }
}