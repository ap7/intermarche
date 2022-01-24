package com.intermarche.moninter.data.util

import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract
import kotlin.coroutines.cancellation.CancellationException

@OptIn(ExperimentalContracts::class)
inline fun <T> runSuspendCatching(block: () -> T): Result<T> {
    contract {
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
    }

    return runCatching(block).onFailure {
        if (it is CancellationException) {
            throw it
        }
    }
}

@ExperimentalContracts
inline fun <R, T : R> Result<T>.recoverSuspendCatching(
    transform: (exception: Throwable) -> R
): Result<R> {
    return when (val exception = exceptionOrNull()) {
        null -> this
        else -> runSuspendCatching { transform(exception) }
    }
}
