package com.intermarche.moninter.ui.utils.databinding

import androidx.databinding.BindingAdapter
import androidx.annotation.StringRes
import androidx.appcompat.widget.Toolbar

@BindingAdapter("titleRes")
fun setTitle(toolbar: Toolbar, @StringRes titleRes: Int) {
    toolbar.setTitle(titleRes)
}