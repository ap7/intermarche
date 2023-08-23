package com.intermarche.moninter.ui.utils.error

import android.content.res.Resources
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.intermarche.moninter.R
import com.intermarche.moninter.data.network.account.activation.ErrorBody
import com.intermarche.moninter.domain.ApiException
import com.intermarche.moninter.domain.NetworkBaseException
import com.intermarche.moninter.domain.NetworkUnavailableException
import com.intermarche.moninter.domain.ServiceNotFoundException
import com.intermarche.moninter.domain.ServiceUnavailableException
import com.intermarche.moninter.domain.TechnicalException
import com.intermarche.moninter.domain.UnauthorizedException
import com.intermarche.moninter.domain.loyalty.LoyaltyException

/**
 * Get the common transverse error resId translation for a given error. This method does not manage specific per-screen
 * errors.
 */
fun Throwable.toCommonErrorStringRes(
    isWriteOperation: Boolean = false,
    specificMessageRes: Int? = null,
) = when (this) {
    is NetworkUnavailableException -> R.string.error_no_network
    is ServiceUnavailableException -> R.string.error_no_network
    is TechnicalException -> R.string.error_tech_message
    is ServiceNotFoundException -> R.string.error_service_unavailable
    is UnauthorizedException -> R.string.error_not_authorized
    is LoyaltyException -> this.toMessageRes()
    else ->
        specificMessageRes
            ?: if (isWriteOperation) R.string.error_operation_failed else R.string.error_unexpected
}

fun Throwable.toCommonErrorString(
    resources: Resources,
    isWriteOperation: Boolean = false,
    specificMessageRes: Int? = null,
    showServiceMessage: Boolean = false,
): String {
    return when (this) {
        is NetworkBaseException -> generateMessage(
            this,
            resources,
            isWriteOperation,
            specificMessageRes,
            showServiceMessage,
        )
        else -> resources.getString(toCommonErrorStringRes(isWriteOperation, specificMessageRes))
    }
}

fun LoyaltyException.toMessageRes(): Int {
    return when (type) {
        LoyaltyException.Type.BAD_MATCHING ->
            R.string.loyalty_error_dialog_user_info_incorrect
        LoyaltyException.Type.CARD_RESILATED ->
            R.string.loyalty_error_dialog_card_resiliated
        LoyaltyException.Type.CARD_INVALID ->
            R.string.loyalty_error_dialog_invalid_card
        LoyaltyException.Type.CARD_OUTDATED ->
            R.string.loyalty_error_dialog_card_expired
        LoyaltyException.Type.LOYALTY_CARD_ALREADY_ASSOCIATED ->
            R.string.loyalty_error_dialog_card_already_associated
        LoyaltyException.Type.LOYALTY_CLOSED_STORE,
        LoyaltyException.Type.UNKNOWN_ERROR,
        LoyaltyException.Type.INVALID_CARD_STATUS,
        LoyaltyException.Type.BIN_INVALID,
        -> R.string.loyalty_error_dialog_general_error
    }
}

fun generateMessage(
    error: NetworkBaseException,
    resources: Resources,
    writeOperation: Boolean,
    specificMessageRes: Int?,
    showServiceMessage: Boolean,
): String {
    return if (error is ApiException && showServiceMessage) {
        error.errorBody?.let { body ->
            try {
                Gson().fromJson<ErrorBody>(body, ErrorBody::class.java)?.message?.let {
                    it + "\n\n" + error.message
                }
                    ?: "${
                        resources.getString(
                            error.toCommonErrorStringRes(
                                writeOperation,
                                specificMessageRes,
                            ),
                        )
                    }\n\n${error.message}"
            } catch (exception: JsonSyntaxException) {
                "${
                    resources.getString(
                        error.toCommonErrorStringRes(
                            writeOperation,
                            specificMessageRes,
                        ),
                    )
                }\n\n${error.message}"
            }
        }
            ?: "${
                resources.getString(
                    error.toCommonErrorStringRes(
                        writeOperation,
                        specificMessageRes,
                    ),
                )
            }\n\n${error.message}"
    } else {
        "${
            resources.getString(
                error.toCommonErrorStringRes(
                    writeOperation,
                    specificMessageRes,
                ),
            )
        }\n\n${error.message}"
    }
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
