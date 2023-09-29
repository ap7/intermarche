package com.intermarche.moninter.ui

import io.reactivex.Observable
import timber.log.Timber

sealed class State<T>(
    val loading: Boolean = false,
    val success: Boolean = false,
    val error: Boolean = false,
    open val data: T?,
) {

    data class Loading<T>(override val data: T? = null) : State<T>(loading = true, data = data)
    data class Error<T>(val throwable: Throwable, override val data: T? = null) :
        State<T>(error = true, data = data)

    data class Success<T>(override val data: T) : State<T>(success = true, data = data)
}

// Factory helper methods
fun <T> T.toState(): State<T> = State.Success(this)

fun <T> Throwable.toState(): State<T> = State.Error(this)
fun <T> loading(): State<T> = State.Loading()

fun <T : Any> Observable<T>.mapState(): Observable<State<T>> = map { item -> item.toState() }
    .startWith(loading())
    .onErrorResumeNext { throwable: Throwable ->
        Timber.w(throwable)
        Observable.just(throwable.toState())
    }

fun <T : Any> Observable<T>.mapStateWithRetry(retry: Observable<*>): Observable<State<T>> =
    map { item -> item.toState() }
        .startWith(loading())
        .onErrorResumeNext { throwable: Throwable ->
            Timber.w(throwable)
            Observable.just<State<T>>(throwable.toState())
                .concatWith(Observable.error(throwable))
        }
        .retryWhen { retry }

// Cast helper methods
fun <T> State<T>.asSuccess() = this as State.Success

fun <T> State<T>.asError() = this as State.Error

fun <T, U> State<T>.map(transform: (T) -> (U)): State<U> = when {
    success -> State.Success(transform(this.asSuccess().data))
    error -> State.Error(this.asError().throwable)
    loading -> State.Loading()
    else -> throw IllegalStateException("Inconsistent state is neither success, error nor loading")
}
