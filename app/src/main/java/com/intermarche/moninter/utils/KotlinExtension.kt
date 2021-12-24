package com.intermarche.moninter.utils

import kotlin.LazyThreadSafetyMode.NONE

fun <T> unsafeLazy(f: () -> T) = lazy(NONE, f)
fun Any.forceLoad() {}
