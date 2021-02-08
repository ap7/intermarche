package com.intermarche.moninter.domain.order

import com.intermarche.moninter.domain.NetworkBaseException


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
class StockChangedProductsCheckout(val productsId:List<String>):Exception()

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

open class OrderErrorNeedReturnToCart(val throwable: Throwable,val needToBeTracked:Boolean=false): NetworkBaseException(throwable)
class UnsupportedCartsTypeException(throwable: Throwable) : OrderErrorNeedReturnToCart(throwable,true)
class MkpSellerNotFoundException(throwable: Throwable) : OrderErrorNeedReturnToCart(throwable,true)
class UnsupportedPaymentProviderException(throwable: Throwable) : OrderErrorNeedReturnToCart(throwable,true)
class UnsupportedPaymentTypeException(throwable: Throwable) : OrderErrorNeedReturnToCart(throwable,true)
class MinAmountNotReachedException(throwable: Throwable) : OrderErrorNeedReturnToCart(throwable)
class MaxAmountExceededException(throwable: Throwable) : OrderErrorNeedReturnToCart(throwable)
class BillingAddressNotFoundException(throwable: Throwable) : OrderErrorNeedReturnToCart(throwable)
class UnknownOrderRankException(throwable: Throwable) : OrderErrorNeedReturnToCart(throwable)
class UnknownSalePointException(throwable: Throwable) : OrderErrorNeedReturnToCart(throwable)
class UnsynchronizedCustomerException(throwable: Throwable) : OrderErrorNeedReturnToCart(throwable)
class UnknownCustomerException(throwable: Throwable) : OrderErrorNeedReturnToCart(throwable)
class UnavailableDeliverySlotException(throwable: Throwable) : OrderErrorNeedReturnToCart(throwable)
class EmptyCartException(throwable: Throwable) : OrderErrorNeedReturnToCart(throwable)
class MissingRequestParameterException(throwable: Throwable) : OrderErrorNeedReturnToCart(throwable)

