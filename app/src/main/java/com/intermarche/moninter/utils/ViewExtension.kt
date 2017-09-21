package com.intermarche.moninter.utils

import android.content.res.TypedArray
import android.support.design.widget.TextInputLayout
import android.text.Editable
import android.view.View
import android.view.ViewGroup
import kotlin.LazyThreadSafetyMode.NONE

inline fun <reified T> View.findById(resId: Int): T = findViewById<View>(resId) as T
inline fun <reified T : View?> View.bindView(viewId: Int): Lazy<T> = lazy(NONE) { findViewById<View>(viewId) as T }

fun View.hideKeyboard() {
    context.inputMethodManager.hideSoftInputFromWindow(windowToken, 0)
}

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

inline fun ViewGroup.forEachChild(f: (View) -> Unit) {
    (0 until childCount).forEach { f(getChildAt(it)) }
}
