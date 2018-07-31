package com.intermarche.moninter.utils

import kotlin.math.floor


fun Double.isInt() = floor(this) == this

fun Int?.isLessThan(other: Int) = this != null && this < other
