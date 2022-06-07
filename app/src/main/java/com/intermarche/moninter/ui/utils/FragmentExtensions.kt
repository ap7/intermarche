package com.intermarche.moninter.ui.utils

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

inline fun <T> Fragment.requiredArguments(closure: Bundle.() -> T): T {
    val arguments =
        arguments ?: throw IllegalStateException("Arguments were null for this fragment")
    try {
        return arguments.closure()
    } catch (e: Exception) {
        throw IllegalStateException("Extracting arguments failed", e)
    }
}

fun Fragment.navigateBackWithNavControllerOrCloseHostActivity() {
    if (!findNavController().popBackStack()) {
        requireActivity().finish()
    }
}
