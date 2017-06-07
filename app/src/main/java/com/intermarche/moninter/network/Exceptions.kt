package com.intermarche.moninter.network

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

class BusinessException(message: String) : Exception(message)

class ServiceUnavailableException : Exception {
    constructor(t: Throwable) : super(t)
    constructor(message: String) : super(message)
    constructor(message: String, t: Throwable) : super(message, t)
}