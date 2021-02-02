package com.intermarche.moninter.domain.loyalty


class UnavailableTimeSlotException(code: String?, throwable: Throwable) : Exception(code, throwable) {
    companion object {
        private val POSSIBLE_VALUES = listOf("UNAVAILABLE_SLOT", "FULL_SLOT", "SLOT_NOT_FOUND")
        fun isUnavailableTimeSlotException(code: String?): Boolean = code in POSSIBLE_VALUES
    }

}

class UnavailableProductException(throwable: Throwable) : Exception(VALUE, throwable) {
    companion object {
        const val VALUE = "UNAVAILABLE_PRODUCTS"
    }
}

class OrderException(throwable: Throwable) : Exception(VALUE, throwable) {
    companion object {
        const val VALUE = "COMMON_ERROR"
    }
}

class LoyaltyBalanceExceededException(throwable: Throwable) : Exception(VALUE, throwable) {
    companion object {
        const val VALUE = "LOYALTY_BALANCE_EXCEEDED"
        fun isLoyaltyBalanceExceededException(code: String?): Boolean = code == VALUE
    }
}

class MaxVolumeExceededException(throwable: Throwable, val maxVolume: String) : Exception(VALUE, throwable) {
    companion object {
        const val MAX_VOLUME_TEXT_KEY = "maxVolume"
        const val VALUE = "MAX_VOLUME_EXCEEDED"
        fun isMaxVolumeExceededException(code: String?): Boolean = code == VALUE
    }
}

class UnsupportedCartsTypeException(throwable: Throwable) : Exception(throwable)
class MkpSellerNotFoundException(throwable: Throwable) : Exception(throwable)
class UnsupportedPaymentProviderException(throwable: Throwable) : Exception(throwable)
class UnsupportedPaymentTypeException(throwable: Throwable) : Exception(throwable)
class BasketNotSyncedException(throwable: Throwable) : Exception(throwable)
class MinAmountNotReachedException(throwable: Throwable) : Exception(throwable)
class MaxAmountExceededException(throwable: Throwable) : Exception(throwable)
class BillingAddressNotFoundException(throwable: Throwable) : Exception(throwable)
class UnknownOrderRankException(throwable: Throwable) : Exception(throwable)
class UnknownSalePointException(throwable: Throwable) : Exception(throwable)
class UnsynchronizedCustomerException(throwable: Throwable) : Exception(throwable)
class UnknownCustomerException(throwable: Throwable) : Exception(throwable)
class UnavailableDeliverySlotException(throwable: Throwable) : Exception(throwable)
class EmptyCartException(throwable: Throwable) : Exception(throwable)
class MissingRequestParameterException(throwable: Throwable) : Exception(throwable)

