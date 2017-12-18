package com.intermarche.moninter.ui.shared.views

import android.content.Context
import android.graphics.drawable.Drawable
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.RequestBuilder
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.intermarche.moninter.R
import com.intermarche.moninter.ext.glide.GrayscaleTransformation


fun ImageView.loadUrl(url: String?, vararg options: ImageOption) {
    loadUrl(url, { requestBuilder ->
        options.fold<ImageOption, RequestOptions?>(null, { acc, option -> (acc ?: RequestOptions()).apply { option.apply(this, context) } })
                ?.let { requestBuilder.apply(it) }
    })
}

private fun ImageView.loadUrl(url: String?, configure: ((RequestBuilder<Drawable>) -> Unit)? = null) {
    Glide.with(this).load(url).also { configure?.invoke(it) }.into(this)
}

fun ImageView.loadResource(res: Int?, vararg options: ImageOption) {
    loadResource(res, { requestBuilder ->
        options.fold<ImageOption, RequestOptions?>(null, { acc, option -> (acc ?: RequestOptions()).apply { option.apply(this, context) } })
                ?.let { requestBuilder.apply(it) }
    })
}

private fun ImageView.loadResource(res: Int?, configure: ((RequestBuilder<Drawable>) -> Unit)? = null) {
    Glide.with(this).load(res).also { configure?.invoke(it) }.into(this)
}

fun ImageView.cancelLoading() {
    Glide.with(this).clear(this)
}

sealed class ImageOption {

    companion object {
        fun disabled(): ImageOption = Disabled()
        fun roundedCorners(): ImageOption = RoundedCorners()
        fun placeholder(resourceId: Int): ImageOption = Placeholder(resourceId)
        fun centerCrop(): ImageOption = CenterCrop()
    }

    abstract fun apply(requestOptions: RequestOptions, context: Context)

    private class Disabled : ImageOption() {
        override fun apply(requestOptions: RequestOptions, context: Context) {
            requestOptions.transform(GrayscaleTransformation(context))
        }
    }

    private class RoundedCorners : ImageOption() {
        override fun apply(requestOptions: RequestOptions, context: Context) {
            requestOptions.transform(RoundedCorners(context.resources.getDimensionPixelSize(R.dimen.corner_radius)))
        }
    }

    private class Placeholder(private val placeholder: Int) : ImageOption() {
        override fun apply(requestOptions: RequestOptions, context: Context) {
            requestOptions.placeholder(placeholder)
        }
    }

    private class CenterCrop() : ImageOption() {
        override fun apply(requestOptions: RequestOptions, context: Context) {
            requestOptions.centerCrop()
        }
    }
}

