package com.intermarche.moninter.utils

fun <T> T?.toList(): List<T> = if (this == null) emptyList() else listOf(this)
