package com.intermarche.moninter.utils

inline fun <reified T : Enum<T>> safeValueOf(value: String): T? = try {
    enumValueOf<T>(value)
} catch (e: Exception) {
    null
}
