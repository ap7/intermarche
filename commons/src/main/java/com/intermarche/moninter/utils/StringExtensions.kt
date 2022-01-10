package com.intermarche.moninter.utils

fun <T : CharSequence> T?.nullIfEmpty(): T? = if (isNullOrEmpty()) null else this

fun String.capitalize() = replaceFirstChar {
    if (it.isLowerCase()) it.titlecase(countryLocale) else it.toString()
}
