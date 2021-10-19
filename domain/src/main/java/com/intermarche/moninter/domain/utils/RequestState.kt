package com.intermarche.moninter.domain.utils

sealed class RequestState<T> {
    class Loading<T>() : RequestState<T>()
    data class Success<T>(val data: T) : RequestState<T>()
    data class Error<T>(val throwable: Throwable) : RequestState<T>()
}
