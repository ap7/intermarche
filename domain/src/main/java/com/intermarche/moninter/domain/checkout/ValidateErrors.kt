package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.BusinessException
import com.intermarche.moninter.domain.ServiceNotFoundException
import com.intermarche.moninter.domain.UnauthorizedException
import com.intermarche.moninter.domain.UnavailableServiceException
import java.lang.IllegalArgumentException

enum class ValidationErrorCode {
    MISSING_REQUEST_PARAMETER,
    BAD_REQUEST,
    UNKNOWN_PAYLINE_TOKEN,
    ORDER_ALREADY_CREATED,
    REFUSED_PAYMENT,
    ONLINE_PAYMENT_NOT_SUPPORTED,
    PAYMENT_SESSION_EXPIRED, SESSION_EXPIRED,
    REFUSED_PAYMENT_CARD,
    INVALID_CUSTOMER_ID,
    UNKNOWN_PARENT_ORDER_REFERENCE,
    INVALID_PAYMENT_CARD,
    INVALID_ORDER_SNAPSHOT,
    ONLINE_PAYMENT_NOT_RECOMMENDED,
    EXCEPTIONAL_PAYMENT_RECOMMENDED,
    DUPLICATED_PAYMENT,
    UNEXPECTED;

    @Suppress("ComplexMethod")
    fun toSupportCode() = when (this) {
        MISSING_REQUEST_PARAMETER -> "E136"
        BAD_REQUEST -> "E137"
        UNKNOWN_PAYLINE_TOKEN -> "E138"
        ORDER_ALREADY_CREATED -> "E139"
        REFUSED_PAYMENT -> "E140"
        ONLINE_PAYMENT_NOT_SUPPORTED -> "E141"
        PAYMENT_SESSION_EXPIRED, SESSION_EXPIRED -> "E142"
        REFUSED_PAYMENT_CARD -> "E143"
        INVALID_CUSTOMER_ID -> "E144"
        UNKNOWN_PARENT_ORDER_REFERENCE -> "E145"
        INVALID_PAYMENT_CARD -> "E146"
        INVALID_ORDER_SNAPSHOT -> "E147"
        DUPLICATED_PAYMENT -> "E150"
        ONLINE_PAYMENT_NOT_RECOMMENDED -> "E149"
        EXCEPTIONAL_PAYMENT_RECOMMENDED -> "E151"
        else -> "E000"
    }

    companion object {
        @Suppress("SwallowedException")
        fun fromCode(code: String?): ValidationErrorCode {
            if (code == null) return UNEXPECTED

            return try {
                valueOf(code)
            } catch (e: IllegalArgumentException) {
                UNEXPECTED
            }
        }
    }
}

fun validateExceptionToSupportCode(throwable: Throwable?): String = when (throwable) {
    is ValidationBadRequestException -> throwable.errorCode.toSupportCode()
    is UnauthorizedException -> "E152"
    is ServiceNotFoundException -> "E153"
    is BusinessException -> "E154"
    is UnavailableServiceException -> "E148"
    else -> "E000"
}

class ValidationBadRequestException(throwable: BadRequestException) : Exception(throwable) {
    val errorCode: ValidationErrorCode = ValidationErrorCode.fromCode(throwable.code)
    val traceId: String? get() = (cause as? BadRequestException)?.traceId
}

open class ValidationOnlinePaymentNotRecommendedException(
    throwable: ValidationBadRequestException,
) : Exception(throwable) {

    constructor(throwable: BadRequestException, errorMessage: String?) : this(
        ValidationBadRequestException(
            BadRequestException(
                errorBody = throwable.errorBody,
                throwable = throwable,
                message = throwable.message ?: "",
                code = errorMessage?.let { ErrorMapper.getErrorTextValues(it) }?.get(ROOT_CAUSE_KEY),
                traceId = throwable.traceId
            )
        )
    )

    open val errorCode = ValidationErrorCode.ONLINE_PAYMENT_NOT_RECOMMENDED
    val traceId: String? = throwable.traceId
    companion object {
        private const val ROOT_CAUSE_KEY = "cause"
    }
}

class ValidationExceptionalPaymentRecommended(
    throwable: BadRequestException,
    errorMessage: String?
) : ValidationOnlinePaymentNotRecommendedException(throwable, errorMessage) {
    override val errorCode = ValidationErrorCode.EXCEPTIONAL_PAYMENT_RECOMMENDED
}
