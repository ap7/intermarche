package com.intermarche.moninter.ui

import io.reactivex.Observable
import timber.log.Timber

sealed class State<T>(val loading: Boolean = false,
                      val success: Boolean = false,
                      val error: Boolean = false) {

    class Loading<T>() : State<T>(loading = true)
    class Error<T>(val throwable: Throwable) : State<T>(error = true)
    class Success<T>(val data: T) : State<T>(success = true)
}

// Factory helper methods
fun <T> T.toState(): State<T> = State.Success(this)

fun <T> Throwable.toState(): State<T> = State.Error<T>(this)
fun <T> loading(): State<T> = State.Loading<T>()

fun <T> Observable<T>.mapState(): Observable<State<T>> = map { item -> item.toState() }
        .startWith(loading())
        .onErrorResumeNext { throwable: Throwable ->
            Timber.w(throwable)
            Observable.just(throwable.toState())
        }

fun <T> Observable<T>.mapStateWithRetry(retry: Observable<*>): Observable<State<T>> = map { item -> item.toState() }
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
