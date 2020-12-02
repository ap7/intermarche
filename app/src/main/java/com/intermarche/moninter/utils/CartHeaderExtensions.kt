package com.intermarche.moninter.utils

import androidx.databinding.BindingAdapter
import com.intermarche.moninter.ui.widget.CartHeaderView


@BindingAdapter("cartHeaderTitle")
fun setCartHeaderTitle(view: CartHeaderView, title: String) {
    view.setTitle(title)
}

@BindingAdapter("cartHeaderPrice")
fun setCartHeaderPrice(view: CartHeaderView, price: Double) {
    view.setPrice(price)
}

@BindingAdapter("cartHeaderCartNumber", "cartHeaderTotalNumber", requireAll = true)
fun setCartHeaderNumber(view: CartHeaderView, position: Int, total: Int) {
    view.setCartNumber(position, total)
}

@BindingAdapter("cartHeaderTotalProducts")
fun setCartTotalProducts(view: CartHeaderView, total: Int) {
    view.setTotalProducts(total)
}
