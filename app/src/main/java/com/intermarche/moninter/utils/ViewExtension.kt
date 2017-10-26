package com.intermarche.moninter.utils

import android.R.anim
import android.content.Context
import android.content.res.TypedArray
import android.graphics.drawable.Drawable
import android.support.design.widget.TextInputLayout
import android.text.Editable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewStub
import android.view.animation.Animation
import android.view.animation.Animation.AnimationListener
import android.view.animation.AnimationUtils
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.RequestBuilder
import com.bumptech.glide.request.RequestOptions
import com.intermarche.moninter.glide.GrayscaleTransformation
import kotlin.LazyThreadSafetyMode.NONE

inline fun <reified T> View.findById(resId: Int): T = findViewById<View>(resId) as T
inline fun <reified T : View?> View.bindView(viewId: Int): Lazy<T> = lazy(NONE) { findViewById<View>(viewId) as T }

// View
fun View.hideKeyboard() {
    context.inputMethodManager.hideSoftInputFromWindow(windowToken, 0)
}

fun View.removeOnClickListener() = setOnClickListener(null)

inline fun <reified T : View> View.inflateStub(resId: Int) = findViewById<ViewStub>(resId).inflate() as T

fun View.fadeIn() {
    if (visibility != View.VISIBLE) {
        startAnimation(AnimationUtils.loadAnimation(context, anim.fade_in).apply {
            fillAfter = true
            setAnimationListener(object : AnimationListener {

                override fun onAnimationStart(p0: Animation?) {
                    visibility = View.VISIBLE
                }

                override fun onAnimationRepeat(p0: Animation?) {}
                override fun onAnimationEnd(p0: Animation?) {}
            })
        })
    }
}

// TextView
var TextInputLayout.text: String?
    get() = editText?.text?.toString()
    set(value) {
        value?.let { editText?.text?.set(value) }
    }

fun Editable.set(text: CharSequence) {
    clear()
    insert(0, text)
}

inline fun TypedArray.use(f: TypedArray.() -> Unit) {
    try {
        f()
    } finally {
        recycle()
    }
}

// ViewGroup
inline fun ViewGroup.forEachChild(f: (View) -> Unit) {
    (0 until childCount).forEach { f(getChildAt(it)) }
}

fun ViewGroup.inflate(layoutId: Int): View = LayoutInflater.from(context).inflate(layoutId, this, false)

fun ViewGroup.addView(layoutId: Int) = inflate(layoutId).also { this.addView(it) }


// ImageView
private fun ImageView.loadUrl(url: String?, configure: ((RequestBuilder<Drawable>) -> Unit)? = null) {
    Glide.with(this).load(url).also { configure?.invoke(it) }.into(this)
}

fun ImageView.loadUrl(url: String?, vararg options: ImageOption) {
    loadUrl(url, { requestBuilder -> options.forEach { it.action(requestBuilder, context) } })
}

enum class ImageOption(val action: (RequestBuilder<Drawable>, Context) -> Unit) {
    DISABLED({ requestBuilder, context -> requestBuilder.apply(RequestOptions().transform(GrayscaleTransformation(context))) })
}

fun ImageView.cancelUrlLoading() {
    Glide.with(this).clear(this)
}



