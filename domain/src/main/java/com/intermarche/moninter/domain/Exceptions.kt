package com.intermarche.moninter.domain

import androidx.annotation.Keep
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems

open class NetworkBaseException : Exception {
    constructor()
    constructor(t: Throwable) : super(t)
    constructor(message: String) : super(message)
    constructor(message: String, t: Throwable) : super(message, t)
}

class NetworkUnavailableException : Exception {
    constructor(t: Throwable) : super(t)
    constructor(message: String) : super(message)
    constructor(message: String, t: Throwable) : super(message, t)
}

class UnexpectedException : RuntimeException {
    constructor(t: Throwable) : super(t)
    constructor(message: String) : super(message)
    constructor(message: String, t: Throwable) : super(message, t)
}

open class BusinessException : NetworkBaseException {
    constructor(t: Throwable) : super(t)
    constructor(message: String) : super(message)
    constructor(message: String, t: Throwable) : super(message, t)
    constructor() : super()
}

abstract class ApiException(
    val errorBody: String?,
    throwable: Throwable,
    message: String = "",
    val traceId: String? = "",
) :
    NetworkBaseException(message, throwable)

open class ServiceNotFoundException(
    val errorCode: String?,
    errorBody: String?,
    throwable: Throwable,
    message: String = "",
) :
    ApiException(errorBody, throwable, message)

class ServiceUnavailableException : Exception {
    constructor(t: Throwable) : super(t)
    constructor() : super()
}

class UnavailableServiceException(errorBody: String?, throwable: Throwable, message: String = "") :
    ApiException(errorBody, throwable, message)

class BadRequestException(
    errorBody: String?,
    throwable: Throwable,
    message: String = "",
    val code: String? = "",
    traceId: String? = "",
) : ApiException(errorBody, throwable, message, traceId)

class UnauthorizedException(errorBody: String?, throwable: Throwable, message: String = "") :
    ApiException(errorBody, throwable, message)

class ShoppingCartConflictFoundException(
    val synchronizedItems: FilledSynchronizedItems,
    errorBody: String?,
    throwable: Throwable,
    message: String = "",
) : CommonConflictFoundException(errorBody, throwable, message)

open class CommonConflictFoundException(
    errorBody: String?,
    throwable: Throwable,
    message: String = "",
) : ApiException(errorBody, throwable, message)

class ConflictNameSoppingListException(val name: String?) : Exception() {
    companion object {
        const val CODE = "CONFLICT_SHOPPING_LIST_NAME"
        const val NAME_SHOPPING_LIST_KEY = "name"
    }
}

class NotModifiedException : Exception()

class UnexpectedHttpException(val errorBody: String?, throwable: Throwable, message: String = "") :
    NetworkBaseException(message, throwable)

class ShoppingCartNotSynced : BusinessException("Shopping cart never synced")

class PaylineNotConfiguredException(
    errorBody: String?,
    throwable: Throwable,
    message: String = "",
) : ApiException(errorBody, throwable, message)

class NoDataAvailableException : Exception()

class DisabledException : Exception()

class DataFormatException : Exception {
    constructor()
    constructor(throwable: Throwable) : super(throwable)
    constructor(message: String) : super(message)
}

class TechnicalException : Exception()

@Keep
class CaptchaErrorException : Exception() {

    @Keep
    enum class CaptchaErrorCodes {
        TIMEOUT_OR_DUPLICATE_CAPTCHA, INVALID_CAPTCHA, CAPTCHA_VALIDATION_ERROR, MISSING_CAPTCHA
    }
}
