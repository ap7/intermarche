package com.intermarche.moninter.ui.utils

import android.os.Bundle
import androidx.fragment.app.Fragment

inline fun Fragment.requiredArguments(closure: Bundle.() -> Unit) {
    val arguments = arguments ?: throw IllegalStateException("Arguments were null for this fragment")
    try {
        arguments.closure()
    } catch (e: Exception) {
        throw IllegalStateException("Extracting arguments failed", e)
    }
}