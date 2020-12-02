package com.intermarche.moninter.ui

import androidx.databinding.BindingAdapter
import com.intermarche.moninter.ui.widget.CartFooterView


@BindingAdapter("setTotalPrice")
fun setTotalPrice(footer: CartFooterView, price: Double) {
    footer.setTotalPrice(price)
}


@BindingAdapter("setTotalProducts")
fun setTotalProducts(footer: CartFooterView, count: Int) {
    footer.setTotalProducts(count)
}


@BindingAdapter("setEconomies")
fun setEconomies(footer: CartFooterView, ecoPrice: Double) {
    footer.setEconomies(ecoPrice)
}


@BindingAdapter("setNextText")
fun setNextText(footer: CartFooterView, nextText: String) {
    footer.setNextText(nextText)
}


@BindingAdapter("setValid")
fun setValid(footer: CartFooterView, isValid: Boolean) {
    footer.setValid(isValid)
}