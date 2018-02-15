package com.intermarche.moninter.utils

import java.util.ArrayList

fun <T> T?.toList(): List<T> = if (this == null) emptyList() else listOf(this)

fun <T> Collection<T>?.isNullOrEmpty() :Boolean = this?.isEmpty() ?: true

fun <T> List<T>.toJavaArrayList() = ArrayList<T>().also { it.addAll(this) }

