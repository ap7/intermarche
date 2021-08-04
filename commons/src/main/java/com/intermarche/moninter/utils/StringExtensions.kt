package com.intermarche.moninter.utils

import java.util.*

fun <T:CharSequence> T?.nullIfEmpty(): T? = if (isNullOrEmpty()) null else this

fun String.capitalize() = replaceFirstChar {
    if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
}