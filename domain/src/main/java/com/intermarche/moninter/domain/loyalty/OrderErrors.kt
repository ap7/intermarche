package com.intermarche.moninter.domain.loyalty

import java.lang.Exception

sealed class OrderErrors {

    class UnavailableTimeSlotException : Exception(VALUE) {
        companion object {
            const val VALUE = "UNAVAILABLE_SLOT"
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
