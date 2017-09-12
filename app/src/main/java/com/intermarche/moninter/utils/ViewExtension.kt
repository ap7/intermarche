package com.intermarche.moninter.utils

import android.content.res.TypedArray
import android.support.design.widget.TextInputLayout
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.ui.account.FormTextInputLayout
import kotlin.LazyThreadSafetyMode.NONE

inline fun <reified T> View.findById(resId: Int): T = findViewById<View>(resId) as T
inline fun <reified T : View?> View.bindView(viewId: Int): Lazy<T> = lazy(NONE) { findViewById<View>(viewId) as T }


val TextInputLayout.text: String?
    get() = editText?.text?.toString()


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
