package com.intermarche.moninter.ui.utils.error

import com.intermarche.moninter.R
import com.intermarche.moninter.data.network.NetworkUnavailableException
import com.intermarche.moninter.data.network.ServiceNotFoundException
import com.intermarche.moninter.data.network.ServiceUnavailableException
import com.intermarche.moninter.data.network.UnauthorizedException
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.domain.loyalty.LoyaltyException.Type.BAD_MATCHING
import com.intermarche.moninter.domain.loyalty.LoyaltyException.Type.CANCELED
import com.intermarche.moninter.domain.loyalty.LoyaltyException.Type.UNKNOWN_CARD
import com.intermarche.moninter.ui.account.loyalty.toMessage
import com.intermarche.moninter.ui.account.loyalty.toMessageRes


/**
 * Get the common transverse error resId translation for a given error. This method does not manage specific per-screen
 * errors.
 */
fun Throwable.toCommonErrorStringRes(isWriteOperation: Boolean = false, specificMessageRes: Int? = null) = when (this) {
    is NetworkUnavailableException -> R.string.error_no_network
    is ServiceUnavailableException -> R.string.error_no_network
    is ServiceNotFoundException ->  R.string.error_service_unavailable
    is UnauthorizedException -> R.string.error_not_authorized
    is LoyaltyException -> this.toMessageRes()
    else -> specificMessageRes
            ?: if (isWriteOperation) R.string.error_operation_failed else R.string.error_unexpected
}

fun Throwable.toTitleErrorDialog(): Int {
    return when (this) {
        is NetworkUnavailableException -> R.string.error_no_network_title
        is ServiceUnavailableException -> R.string.error_no_network_title
        else -> R.string.error_operation_failed_title
    }
}

fun Throwable.toMessageErrorDialog(): Int {
    return when (this) {
        is NetworkUnavailableException -> R.string.error_no_network_message
        is ServiceUnavailableException -> R.string.error_no_network_message
        else -> R.string.error_operation_failed
    }
}