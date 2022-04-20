package com.intermarche.moninter.ui.home.view

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

open class HomeShopItemViewHolder(
    val title: String,
    val imageUrl: String?,
    override val layout: Int = R.layout.home_galleries_item,
    override val variable: Int = BR.model,
    val onItemClick: (() -> Unit)? = null
) : AutobindedViewModel {
    fun onItemClick() {
        onItemClick?.invoke()
    }
}
