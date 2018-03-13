package com.intermarche.moninter.ui.utils.error

import com.intermarche.moninter.R
import com.intermarche.moninter.data.network.NetworkUnavailableException
import com.intermarche.moninter.data.network.ServiceNotFoundException


/**
 * Get the common transverse error resId translation for a given error. This method does not manage specific per-screen
 * errors.
 */
fun Throwable.toCommonErrorStringRes() = when (this) {
    is NetworkUnavailableException, is ServiceNotFoundException -> R.string.error_no_network
    else -> R.string.error_unexpected
}