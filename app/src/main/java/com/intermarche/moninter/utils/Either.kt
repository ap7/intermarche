package com.intermarche.moninter.utils

data class Either<out T, out E>(val value: T, val message: E)