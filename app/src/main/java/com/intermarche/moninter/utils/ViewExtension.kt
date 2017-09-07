package com.intermarche.moninter.utils

import android.content.res.TypedArray
import android.support.design.widget.TextInputLayout
import android.view.View
import com.intermarche.moninter.R
import kotlin.LazyThreadSafetyMode.NONE

inline fun <reified T> View.findById(resId: Int): T = findViewById<View>(resId) as T
inline fun <reified T : View?> View.bindView(viewId: Int): Lazy<T> = lazy(NONE) { findViewById<View>(viewId) as T }

inline fun TextInputLayout.validateField(required: Boolean, f: (String) -> Either<Boolean, Int>): Boolean {
    val isEmpty = editText?.text?.toString()?.isBlank() ?: false

    if (!required && isEmpty) Either(true, 0)
    val result = if (isEmpty) {
        if (required) Either(false, R.string.signup_error_field_required) else Either(true, 0)
    } else {
        f(text!!.toString())
    }

    if (!result.value) {
        error = context.getString(result.message)
    }
    return result.value
}

fun TextInputLayout.validateField(required: Boolean): Boolean {
    return validateField(required) { Either(true, 0) }
}

val TextInputLayout.text: String?
    get() = editText?.text?.toString()


inline fun TypedArray.use(f: TypedArray.() -> Unit) {
    try {
        f()
    } finally {
        recycle()
    }
}
