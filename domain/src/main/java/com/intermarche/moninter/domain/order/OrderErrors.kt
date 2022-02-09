package com.intermarche.moninter.domain.order

import com.intermarche.moninter.domain.NetworkBaseException

class UnavailableTimeSlotException(code: String?, throwable: Throwable) :
    Exception(code, throwable) {
    companion object {
        private val POSSIBLE_VALUES = listOf("UNAVAILABLE_SLOT", "FULL_SLOT", "SLOT_NOT_FOUND")
    }
}

class UnavailableProductException(throwable: Throwable) : Exception(VALUE, throwable) {
    companion object {
        const val VALUE = "UNAVAILABLE_PRODUCTS"
    }
}

class StockChangedProductsCheckout(val productsId: List<String>) : Exception()

class OrderException(throwable: Throwable) : Exception(VALUE, throwable) {
    companion object {
        const val VALUE = "COMMON_ERROR"
    }
}

class LoyaltyBalanceExceededException(throwable: Throwable) : Exception(VALUE, throwable) {
    companion object {
        const val VALUE = "LOYALTY_BALANCE_EXCEEDED"
    }
}

class MaxVolumeExceededException(throwable: Throwable, private val maxVolume: String) :
    Exception(VALUE, throwable) {
    companion object {
        const val MAX_VOLUME_TEXT_KEY = "maxVolume"
        const val VALUE = "MAX_VOLUME_EXCEEDED"
    }

    fun formatMaxVolume(): String {
        return if (maxVolume.contains("L")) maxVolume else "$maxVolume L"
    }
}

open class OrderErrorNeedReturnToCart(
    val throwable: Throwable,
    val needToBeTracked: Boolean = false
) : NetworkBaseException(throwable)

class UnsupportedCartsTypeException(throwable: Throwable) :
    OrderErrorNeedReturnToCart(throwable, true)

class MkpSellerNotFoundException(throwable: Throwable) : OrderErrorNeedReturnToCart(throwable, true)
class UnsupportedPaymentProviderException(throwable: Throwable) :
    OrderErrorNeedReturnToCart(throwable, true)

class UnsupportedPaymentTypeException(throwable: Throwable) :
    OrderErrorNeedReturnToCart(throwable, true)

class OnlinePaymentUnavailableException(throwable: Throwable) :
    OrderErrorNeedReturnToCart(throwable, true)

class MinAmountNotReachedException(throwable: Throwable, val minAmount: Double) :
    NetworkBaseException(throwable) {
    companion object {
        const val MIN_AMOUNT_NOT_REACHED_KEY = "requestedAmount"
    }
}

class MaxAmountExceededException(throwable: Throwable, val maxAmount: Double) :
    NetworkBaseException(throwable) {
    companion object {
        const val MAX_AMOUNT_TEXT_KEY = "maxAmount"
    }
}

class BillingAddressNotFoundException(throwable: Throwable) : OrderErrorNeedReturnToCart(throwable)
class UnknownOrderRankException(throwable: Throwable) : OrderErrorNeedReturnToCart(throwable)
class UnknownSalePointException(throwable: Throwable) : OrderErrorNeedReturnToCart(throwable)
class UnsynchronizedCustomerException(throwable: Throwable) : OrderErrorNeedReturnToCart(throwable)
class UnknownCustomerException(throwable: Throwable) : OrderErrorNeedReturnToCart(throwable)
class UnavailableDeliverySlotException(throwable: Throwable) : OrderErrorNeedReturnToCart(throwable)
class EmptyCartException(throwable: Throwable) : OrderErrorNeedReturnToCart(throwable)
class MissingRequestParameterException(throwable: Throwable) : OrderErrorNeedReturnToCart(throwable)
class InvalidOrderAmountException(throwable: Throwable) : Exception(throwable)
class MaxItemsNumberException(throwable: Throwable) : Exception(throwable)
class BasketNotSyncException(throwable: Throwable) : Exception(throwable)
