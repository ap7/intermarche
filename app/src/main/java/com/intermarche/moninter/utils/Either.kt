package com.intermarche.moninter.utils

data class Either<out T, out E>(val value: T, val message: E) {

    companion object {
        val OK = Either(true, 0)
    }
}

val Either<Boolean, *>.isOk: Boolean
    get() = value
