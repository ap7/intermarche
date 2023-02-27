package com.intermarche.moninter.utils

@SuppressWarnings("SwallowedException")
inline fun <reified T : Enum<T>> valueOf(value: String?, default: T): T {
    return value?.let {
        try {
            enumValueOf<T>(it)
        } catch (e: IllegalArgumentException) {
            null
        }
    } ?: default
}
