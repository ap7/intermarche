package com.intermarche.moninter.ui.utils.databinding

import android.databinding.BindingAdapter
import android.support.annotation.DrawableRes
import android.support.v4.content.ContextCompat
import android.widget.ImageView
import com.intermarche.moninter.ui.shared.views.loadUrl


@BindingAdapter("drawableRes")
fun drawableRes(view: ImageView, @DrawableRes drawableRes: Int) {
    view.setImageDrawable(ContextCompat.getDrawable(view.context, drawableRes))
}

@BindingAdapter("imageUrl")
fun loadImage(imageView: ImageView, url: String?) {
    imageView.loadUrl(url)
}