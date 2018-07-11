package com.intermarche.moninter.ext.rx

import io.reactivex.Observable

fun <T> Observable<T>.pairWithPrevious(): Observable<StreamPair<T>> = scan(StreamPair.Initial(),
                                                                           { oldPair, new ->
                                                                               when {
                                                                                   oldPair.isInitial -> StreamPair.First(new)
                                                                                   oldPair.isFirst -> StreamPair.Valid(oldPair.asFirst().value, new)
                                                                                   else -> StreamPair.Valid(oldPair.asValid().new, new)
                                                                               }
                                                                           })

sealed class StreamPair<T>(val isInitial: Boolean = false,
                           val isFirst: Boolean = false,
                           val isValid: Boolean = false) {

    class Initial<T>() : StreamPair<T>(isInitial = true)
    class First<T>(val value: T) : StreamPair<T>(isFirst = true)
    data class Valid<T>(val old: T, val new: T) : StreamPair<T>(isValid = true)
}

// Cast helper methods
fun <T> StreamPair<T>.asFirst() = this as StreamPair.First

fun <T> StreamPair<T>.asValid() = this as StreamPair.Valid