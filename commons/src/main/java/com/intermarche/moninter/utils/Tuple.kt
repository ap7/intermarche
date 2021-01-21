package com.intermarche.moninter.utils

data class FourUple<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
data class FiveUple<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)
data class SixUple<A, B, C, D, E, F>(val a: A, val b: B, val c: C, val d: D, val e: E, val f: F)

fun <A, B, C, D> tuple(a: A, b: B, c: C, d: D) = FourUple(a, b, c, d)
fun <A, B, C, D, E> tuple(a: A, b: B, c: C, d: D, e: E) = FiveUple(a, b, c, d, e)
fun <A, B, C, D, E, F> tuple(a: A, b: B, c: C, d: D, e: E, f: F) = SixUple(a, b, c, d, e, f)
