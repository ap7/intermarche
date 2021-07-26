package com.intermarche.moninter.ui.shared.views

import android.content.Context
import android.graphics.drawable.Drawable
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.RequestBuilder
import com.bumptech.glide.RequestManager
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.RequestOptions
import com.intermarche.moninter.R
import com.intermarche.moninter.tools.glide.GrayscaleTransformation

typealias LoadingCancellation = () -> Unit

fun ImageView.loadUrl(url: String?, vararg options: ImageOption): LoadingCancellation {
    return load({ requestManager -> requestManager.load(url) }, { requestBuilder -> requestBuilder.configure(context, *options) })
}

fun ImageView.loadResource(res: Int?, vararg options: ImageOption): LoadingCancellation {
    return load({ requestManager -> requestManager.load(res) }, { requestBuilder -> requestBuilder.configure(context, *options) })
}

private fun RequestBuilder<Drawable>.configure(context: Context, vararg options: ImageOption) =
        options.fold<ImageOption, RequestOptions?>(null, { acc, option ->
            (acc ?: RequestOptions()).apply { option.apply(this, context) }
        })
                ?.let { apply(it) }

private fun ImageView.load(load: (RequestManager) -> RequestBuilder<Drawable>, configure: ((RequestBuilder<Drawable>) -> Unit)? = null): LoadingCancellation {
    Glide.with(this).let {
        load(it).also { configure?.invoke(it) }.into(this)
        return { it.clear(this) }
    }
}

sealed class ImageOption {

    companion object {
        fun disabled(): ImageOption = Disabled()
        fun roundedCorners(): ImageOption = RoundedCorners()
        fun placeholder(resourceId: Int): ImageOption = Placeholder(resourceId)
        fun placeholder(resource: Drawable): ImageOption = RawPlaceholder(resource)
        fun error(resourceId: Int): ImageOption = OnError(resourceId)
        fun error(resource: Drawable): ImageOption = RawOnError(resource)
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

    private class RawPlaceholder(private val placeholder: Drawable) : ImageOption() {
        override fun apply(requestOptions: RequestOptions, context: Context) {
            requestOptions.placeholder(placeholder)
        }
    }

    private class OnError(private val placeholder: Int) : ImageOption() {
        override fun apply(requestOptions: RequestOptions, context: Context) {
            requestOptions.error(placeholder)
        }
    }

    private class RawOnError(private val placeholder: Drawable) : ImageOption() {
        override fun apply(requestOptions: RequestOptions, context: Context) {
            requestOptions.error(placeholder)
        }
    }

    private class CenterCrop() : ImageOption() {
        override fun apply(requestOptions: RequestOptions, context: Context) {
            requestOptions.centerCrop()
        }
    }
}

