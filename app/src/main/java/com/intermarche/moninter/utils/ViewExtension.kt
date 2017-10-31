package com.intermarche.moninter.utils

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.app.Activity
import android.content.Context
import android.content.res.TypedArray
import android.graphics.drawable.Drawable
import android.support.design.widget.Snackbar
import android.support.design.widget.TextInputLayout
import android.text.Editable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewStub
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.RequestBuilder
import com.bumptech.glide.request.RequestOptions
import com.intermarche.moninter.glide.GrayscaleTransformation
import com.intermarche.moninter.utils.AnimationDuration.MEDIUM
import kotlin.LazyThreadSafetyMode.NONE


inline fun <reified T> View.findById(resId: Int): T = findViewById<View>(resId) as T
inline fun <reified T : View?> View.bindView(viewId: Int): Lazy<T> = lazy(NONE) { findViewById<View>(viewId) as T }

// View
fun View.hideKeyboard() {
    context.inputMethodManager.hideSoftInputFromWindow(windowToken, 0)
}

fun View.removeOnClickListener() = setOnClickListener(null)

inline fun <reified T : View> View.inflateStub(resId: Int) = findViewById<ViewStub>(resId).inflate() as T

fun View.fadeIn(duration: AnimationDuration = MEDIUM) {
    if (visibility != View.VISIBLE) {
        alpha = 0.0f
        visibility = View.VISIBLE
        animate().alpha(1.0f)
                .setDuration(duration.duration)
                .setListener(null)
    }
}

fun View.fadeOut(duration: AnimationDuration = MEDIUM, gone: Boolean = false) {
    if (visibility == View.VISIBLE) {
        animate().alpha(0.0f)
                .setDuration(duration.duration)
                .setListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        visibility = if (gone) View.GONE else View.INVISIBLE
                    }
                })
    }
}

fun View.show(animated: Boolean = false) {
    if (animated) {
        fadeIn()
    } else {
        visibility = View.VISIBLE
    }
    alpha = 1.0f
}

fun View.hide(animated: Boolean = false) {
    if (animated) {
        fadeOut()
    } else {
        visibility = View.INVISIBLE
    }
}

fun View.go(animated: Boolean = false) {
    if (animated) {
        fadeOut(gone = true)
    } else {
        visibility = View.GONE
    }
}

enum class AnimationDuration(val duration: Long) {
    SHORT(200), MEDIUM(400), LONG(600)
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

// Snackbar
fun Activity.showSnackbar(text: String,
                          view: View = rootView,
                          duration: Int = Snackbar.LENGTH_LONG,
                          configure: ((Snackbar) -> Unit)? = null) = Snackbar.make(view, text, duration).also { configure?.invoke(it) }.show()

fun Activity.showSnackbar(text: Int,
                          view: View = rootView,
                          duration: Int = Snackbar.LENGTH_LONG,
                          configure: ((Snackbar) -> Unit)? = null) = showSnackbar(view.context.getString(text), view, duration, configure)

fun Snackbar.onDismissed(evenForAction: Boolean = false, action: (Snackbar) -> Unit) = addCallback(object : Snackbar.Callback() {
    override fun onDismissed(snackbar: Snackbar, event: Int) {
        super.onDismissed(snackbar, event)
        if (evenForAction || event != DISMISS_EVENT_ACTION) action(snackbar)
    }
})



