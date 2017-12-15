package com.intermarche.moninter.utils

fun <T, R> Collection<T>.fold(createAccumulator: () -> R, operation: (R, T) -> Unit): R? {
    if (isEmpty()) return null
    val accumulator = createAccumulator()
    for (element in this) operation(accumulator, element)
    return accumulator
}

fun <T, R> Array<T>.fold(createAccumulator: () -> R, operation: (R, T) -> Unit): R? {
    if (isEmpty()) return null
    val accumulator = createAccumulator()
    for (element in this) operation(accumulator, element)
    return accumulator
}

fun <T> T?.toList(): List<T> = if (this == null) emptyList() else listOf(this)
