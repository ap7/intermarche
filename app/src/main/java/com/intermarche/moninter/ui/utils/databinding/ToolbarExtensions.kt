package com.intermarche.moninter.ui.utils.databinding

import android.databinding.BindingAdapter
import android.support.annotation.StringRes
import android.support.v7.widget.Toolbar

@BindingAdapter("titleRes")
fun setTitle(toolbar: Toolbar, @StringRes titleRes: Int) {
    toolbar.setTitle(titleRes)
}