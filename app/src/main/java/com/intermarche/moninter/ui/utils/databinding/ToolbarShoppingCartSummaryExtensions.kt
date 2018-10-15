package com.intermarche.moninter.ui.utils.databinding

import androidx.databinding.BindingAdapter
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary


@BindingAdapter("shoppingCartInfo")
fun bind(view: ToolbarShoppingCartSummary, shoppingCartInfo: ToolbarShoppingCartSummary.Model?) {
    shoppingCartInfo?.let { view.update(it) }
}
