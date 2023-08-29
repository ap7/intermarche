package com.intermarche.moninter.ui.favourite

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class FavouriteListProductHeaderViewModel(
    val title: String,
    val isSeeUniverseVisible: Boolean = false,
    val universe: ProductCategory? = null,
    val onSeeUniverseClick: ((ProductCategory) -> Unit)? = null,
    override val layout: Int = R.layout.universe_list_header_with_availability,
    override val variable: Int = BR.model,
) : AutobindedViewModel {
    fun onSeeUniverseClick() {
        universe?.let {
            onSeeUniverseClick?.invoke(it)
        }
    }

    override fun isSameItem(other: AutobindedViewModel?): Boolean {
        return super.isSameItem(other)
    }

    override fun equals(other: Any?): Boolean {
        return if (other is FavouriteListProductHeaderViewModel) {
            other.title == title && isSeeUniverseVisible == other.isSeeUniverseVisible
        } else {
            false
        }
    }

    override fun hashCode(): Int {
        var result = title.hashCode()
        result = 31 * result + isSeeUniverseVisible.hashCode()
        result = 31 * result + (universe?.hashCode() ?: 0)
        result = 31 * result + layout
        result = 31 * result + variable
        return result
    }
}
