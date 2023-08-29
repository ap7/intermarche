package com.intermarche.moninter.utils

import kotlin.math.floor

// Some prices are returned as long, with decimal included.
// We have to divive them by 100 to properly format them
// Example : 15,28€ is returned as 1528
const val DivideOperatorHundred = 100.0
fun Double.isInt() = floor(this) == this

fun Int?.isLessThan(other: Int) = this != null && this < other

fun Double?.nullIfZero(): Double? = when (this) {
    null, 0.0 -> null
    else -> this
}
