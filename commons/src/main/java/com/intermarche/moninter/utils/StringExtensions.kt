package com.intermarche.moninter.utils

fun <T:CharSequence> T?.nullIfEmpty(): T? = if (isNullOrEmpty()) null else this

