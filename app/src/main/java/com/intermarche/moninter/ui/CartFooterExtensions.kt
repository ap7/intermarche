package com.intermarche.moninter.ui

import androidx.databinding.BindingAdapter
import com.intermarche.moninter.ui.widget.CartFooterView


@BindingAdapter("footerTotalPrice")
fun setTotalPrice(footer: CartFooterView, price: Double) {
    footer.setTotalPrice(price)
}


@BindingAdapter("footerTotalProducts")
fun setTotalProducts(footer: CartFooterView, count: Int) {
    footer.setTotalProducts(count)
}


@BindingAdapter("footerEconomies")
fun setEconomies(footer: CartFooterView, ecoPrice: Double) {
    footer.setEconomies(ecoPrice)
}


@BindingAdapter("footerNextText")
fun setNextText(footer: CartFooterView, nextTextResource: Int) {
    footer.setNextText(nextTextResource)
}


@BindingAdapter("footerValid")
fun setValid(footer: CartFooterView, isValid: Boolean) {
    footer.setValid(isValid)
}

@BindingAdapter("footerLoading")
fun setLoading(footer: CartFooterView, loading: Boolean) {
    footer.setLoading(loading)
}

@BindingAdapter("footerNextClick")
fun setNextAction(footer: CartFooterView, clickAction: () -> Unit) {
    footer.setNextAction(clickAction)
}