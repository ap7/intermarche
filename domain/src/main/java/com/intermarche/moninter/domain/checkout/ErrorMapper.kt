package com.intermarche.moninter.domain.checkout

import java.util.regex.Pattern

interface ErrorMapper {

    fun getErrorFromException(throwable: Throwable): Throwable

    companion object {
        /**
         * returns map of error values. Map<error key, error value>
         */
        @Suppress("TooGenericExceptionCaught", "SwallowedException")
        fun getErrorTextValues(message: String): Map<String, String> {
            return try {
                val regex = "\\{{2}(.*?)\\}{2}"
                val pattern = Pattern.compile(regex)
                val matcher = pattern.matcher(message)
                val foundItems = mutableMapOf<String, String>()
                while (matcher.find()) {
                    matcher.group(1)?.let {
                        val value = it.split("=")
                        foundItems[value[0]] = value[1]
                    }
                }
                foundItems
            } catch (e: Exception) {
                emptyMap()
            }
        }
    }
}
