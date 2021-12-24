package com.intermarche.moninter.domain

import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods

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

abstract class ApiException(val errorBody: String?, throwable: Throwable, message: String = "") :
    NetworkBaseException(message, throwable)

class ServiceNotFoundException(errorBody: String?, throwable: Throwable, message: String = "") :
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
    val code: String? = ""
) : ApiException(errorBody, throwable, message)

class UnauthorizedException(errorBody: String?, throwable: Throwable, message: String = "") :
    ApiException(errorBody, throwable, message)

class ShoppingCartConflictFoundException(
    val synchronizedItems: FilledSynchronizedItems,
    errorBody: String?,
    throwable: Throwable,
    message: String = ""
) : CommonConflictFoundException(errorBody, throwable, message)

class ValidationShoppingCartConflictFoundException(
    val deliveryMethods: DeliveryMethods?,
    errorBody: String?,
    throwable: Throwable,
    message: String = ""
) : CommonConflictFoundException(errorBody, throwable, message)

open class CommonConflictFoundException(
    errorBody: String?,
    throwable: Throwable,
    message: String = ""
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
    message: String = ""
) : ApiException(errorBody, throwable, message)

class NoDataAvailableException() : Exception()

class ConsentDeniedException() : Exception()
