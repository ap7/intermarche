package com.intermarche.moninter.domain

class NeedReLoggingException(message: String = "need reLogging") : Throwable(message)
class RefreshTokenUnexpectedException(
    message: String = "Refresh token exception",
    cause: Throwable
) : Throwable(message, cause)
