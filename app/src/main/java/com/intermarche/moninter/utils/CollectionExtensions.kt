package com.intermarche.moninter.utils

/**
 * Strict equivalent to [Collection.removeIf()] JDK8+ method, except that it works with compat Java7.
 */
fun <T> MutableCollection<T>.deleteIf(predicate: (T) -> Boolean): Unit {
    with(iterator()) {
        while (hasNext()) {
            if (predicate(next())) {
                remove()
            }
        }
    }
}