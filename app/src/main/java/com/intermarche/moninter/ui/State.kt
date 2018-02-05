package com.intermarche.moninter.ui

sealed class State<T>(val loading: Boolean = false,
                      val success: Boolean = false,
                      val error: Boolean = false) {

    class Loading<T>() : State<T>(loading = true)
    class Error<T>(val throwable: Throwable) : State<T>(error = true)
    class Success<T>(val data: T) : State<T>(success = true)
}

// Factory helper methods
fun <T> T.toSuccess() = State.Success(this)

fun <T> Throwable.toError() = State.Error<T>(this)
fun <T> loading() = State.Loading<T>()

// Cast helper methods
fun <T> State<T>.asSuccess() = this as State.Success

fun <T> State<T>.asError() = this as State.Error
