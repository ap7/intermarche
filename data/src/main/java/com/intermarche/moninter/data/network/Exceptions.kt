package com.intermarche.moninter.data.network

import okhttp3.ResponseBody
import retrofit2.HttpException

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

class UnexpectedHttpException(val error: HttpException) : Exception(error)

open class BusinessException : Exception {
    constructor(t: Throwable) : super(t)
    constructor(message: String) : super(message)
    constructor(message: String, t: Throwable) : super(message, t)
    constructor() : super()
}

class ServiceNotFoundException : Exception {
    constructor(t: Throwable) : super(t)
    constructor(message: String) : super(message)
    constructor(message: String, t: Throwable) : super(message, t)
    constructor(body: ResponseBody?, t: Throwable) : super(t)

    val body: ResponseBody? = null
}

class ServiceUnavailableException : Exception {
    constructor() : super()
    constructor(t: Throwable) : super(t)
    constructor(message: String) : super(message)
    constructor(message: String, t: Throwable) : super(message, t)
}

class BadRequestException(val body: ResponseBody) : Exception()

class UnauthorizedException(val body: ResponseBody) : Exception()

class NotModifiedException() : Exception()

class NotFoundException() : Exception()