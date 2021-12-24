package com.intermarche.moninter.ext.rx

import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable

@Deprecated("same in rxkotlin", replaceWith = ReplaceWith("io.reactivex.rxkotlin plusAssign"))
operator fun CompositeDisposable.plusAssign(disposable: Disposable) {
    add(disposable)
}

fun <T> Observable<T>.safeSubscribe(): Disposable = subscribe({}, {})
fun <T> Observable<T>.safeSubscribe(onNext: (T) -> Unit): Disposable = subscribe(onNext, {})
fun Completable.safeSubscribe(): Disposable = subscribe({}, {})
fun Completable.safeSubscribe(onComplete: () -> Unit): Disposable = subscribe(onComplete, {})
fun <T> Single<T>.safeSubscribe(onSuccess: (T) -> Unit): Disposable = subscribe(onSuccess, {})

/**
 * Add a refresh feature upon certain events.
 * @param replayEvent the event upon which the latest result will be triggered again
 * @return a new observable on which the data is wrapped in a Pair<T, Boolean> : true when data was triggered by a replayEvent,
 * false otherwise.
 */
fun <T> Observable<T>.replayWhen(replayEvent: Observable<Unit>): Observable<Pair<T, Boolean>> {
    return this.switchMap { latestResult ->
        Observable.just(latestResult to false).concatWith(replayEvent.map { latestResult to true })
    }
}
