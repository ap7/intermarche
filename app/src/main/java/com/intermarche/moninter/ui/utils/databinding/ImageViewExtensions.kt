package com.intermarche.moninter.ui.utils.databinding

import android.databinding.BindingAdapter
import android.support.annotation.DrawableRes
import android.support.v4.content.ContextCompat
import android.widget.ImageView


@BindingAdapter("drawableRes")
fun drawableRes(view: ImageView, @DrawableRes drawableRes: Int) {
    view.setImageDrawable(ContextCompat.getDrawable(view.context, drawableRes))
}