package com.intermarche.moninter.domain.utils

import androidx.annotation.Keep

@Keep
sealed class RequestState<T> {
    @Keep
    class Loading<T>() : RequestState<T>()

    @Keep
    data class Success<T>(val data: T) : RequestState<T>()

    @Keep
    data class Error<T>(val throwable: Throwable) : RequestState<T>()
}
