package com.intermarche.moninter.domain

import androidx.annotation.Keep

@Keep
class NeedReLoggingException(message: String = "need reLogging") : Throwable(message)

@Keep
class RefreshTokenUnexpectedException(
    message: String = "Refresh token exception",
    cause: Throwable,
) : Throwable(message, cause)
