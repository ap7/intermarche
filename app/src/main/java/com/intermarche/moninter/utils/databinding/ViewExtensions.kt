package com.intermarche.moninter.utils.databinding

import android.databinding.BindingAdapter
import android.view.View

@BindingAdapter("visible")
fun setVisible(view: View, visible: Boolean) {
    view.visibility = if (visible) View.VISIBLE else View.GONE
}
