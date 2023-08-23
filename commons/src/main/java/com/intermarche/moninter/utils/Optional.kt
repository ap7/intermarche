package com.intermarche.moninter.utils

data class Optional<out T>(val value: T? = null) {
    fun get(): T = value ?: throw NoSuchElementException()
    val isPresent = value != null
}

private val EMPTY = Optional<Nothing>()

fun <T> empty(): Optional<T> = EMPTY
fun <T : Any> some(value: T) = Optional(value)

inline fun <T> Optional<T>.ifPresent(action: (T) -> Unit) {
    if (isPresent) action(get())
}

inline fun <T, U> Optional<T>.map(action: (T) -> U) = Optional(value?.let { action(it) })

fun <T> Optional<T>.safeGet(): T? {
    return if (isPresent) {
        try {
            this.get()
        } catch (e: NoSuchElementException) {
            null
        }
    } else {
        null
    }
}
