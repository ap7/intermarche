package com.intermarche.moninter.domain.loyalty

import java.lang.Exception

sealed class OrderErrors(message:String?):Exception(message) {

    class UnavailableTimeSlotException(code: String?) : Exception(code) {
        companion object {
            private val POSSIBLE_VALUES = listOf("UNAVAILABLE_SLOT", "FULL_SLOT", "SLOT_NOT_FOUND")
            fun isUnavailableTimeSlotException(code: String?): Boolean = code in POSSIBLE_VALUES

        }

    }

    class UnavailableProductException : Exception(VALUE) {
        companion object {
            const val VALUE = "UNAVAILABLE_PRODUCTS"
        }
    }

    class OrderException : Exception(VALUE) {
        companion object {
            const val VALUE = "COMMON_ERROR"
        }
    }
}
