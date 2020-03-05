package com.intermarche.moninter.data.network

import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems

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

open class BusinessException : Exception {
    constructor(t: Throwable) : super(t)
    constructor(message: String) : super(message)
    constructor(message: String, t: Throwable) : super(message, t)
    constructor() : super()
}

abstract class ApiException(val errorBody: String?, throwable: Throwable, message: String = "") : Exception(message, throwable)

class ServiceNotFoundException(errorBody: String?, throwable: Throwable, message: String = "") : ApiException(errorBody, throwable, message)

class ServiceUnavailableException : Exception {
    constructor(t: Throwable) : super(t)
    constructor() : super()
}

class BadRequestException(errorBody: String?, throwable: Throwable, message: String = "") : ApiException(errorBody, throwable, message)

class UnauthorizedException(errorBody: String?, throwable: Throwable, message: String = "") : ApiException(errorBody, throwable, message)

class CheckoutConflictFoundException(val synchronizedItems: FilledSynchronizedItems, errorBody: String?, throwable: Throwable, message: String = "") : ApiException(errorBody, throwable, message)

class ConflictFoundException(errorBody: String?, throwable: Throwable, message: String = "") : ApiException(errorBody, throwable, message)

class NotModifiedException : Exception()

class UnexpectedHttpException(val errorBody: String?, throwable: Throwable, message: String = "") : Exception(message, throwable)

class ShoppingCartNotSynced():BusinessException("Shopping cart never synced")