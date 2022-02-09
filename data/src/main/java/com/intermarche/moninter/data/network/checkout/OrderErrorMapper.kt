package com.intermarche.moninter.data.network.checkout

import com.google.gson.Gson
import com.intermarche.moninter.data.network.ErrorJson
import com.intermarche.moninter.data.network.checkout.OnlinePaymentNotRecommendedException.Companion.ROOT_CAUSE_KEY
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.CommonConflictFoundException
import com.intermarche.moninter.domain.ShoppingCartConflictFoundException
import com.intermarche.moninter.domain.UnavailableServiceException
import com.intermarche.moninter.domain.checkout.ErrorMapper
import com.intermarche.moninter.domain.order.BasketNotSyncException
import com.intermarche.moninter.domain.order.BillingAddressNotFoundException
import com.intermarche.moninter.domain.order.EmptyCartException
import com.intermarche.moninter.domain.order.InvalidOrderAmountException
import com.intermarche.moninter.domain.order.LoyaltyBalanceExceededException
import com.intermarche.moninter.domain.order.MaxAmountExceededException
import com.intermarche.moninter.domain.order.MaxAmountExceededException.Companion.MAX_AMOUNT_TEXT_KEY
import com.intermarche.moninter.domain.order.MaxItemsNumberException
import com.intermarche.moninter.domain.order.MaxVolumeExceededException
import com.intermarche.moninter.domain.order.MinAmountNotReachedException
import com.intermarche.moninter.domain.order.MinAmountNotReachedException.Companion.MIN_AMOUNT_NOT_REACHED_KEY
import com.intermarche.moninter.domain.order.MissingRequestParameterException
import com.intermarche.moninter.domain.order.MkpSellerNotFoundException
import com.intermarche.moninter.domain.order.OnlinePaymentUnavailableException
import com.intermarche.moninter.domain.order.OrderErrorNeedReturnToCart
import com.intermarche.moninter.domain.order.OrderException
import com.intermarche.moninter.domain.order.StockChangedProductsCheckout
import com.intermarche.moninter.domain.order.UnavailableDeliverySlotException
import com.intermarche.moninter.domain.order.UnavailableProductException
import com.intermarche.moninter.domain.order.UnavailableTimeSlotException
import com.intermarche.moninter.domain.order.UnknownCustomerException
import com.intermarche.moninter.domain.order.UnknownOrderRankException
import com.intermarche.moninter.domain.order.UnknownSalePointException
import com.intermarche.moninter.domain.order.UnsupportedCartsTypeException
import com.intermarche.moninter.domain.order.UnsupportedPaymentProviderException
import com.intermarche.moninter.domain.order.UnsupportedPaymentTypeException
import com.intermarche.moninter.domain.order.UnsynchronizedCustomerException

class OrderErrorMapper : ErrorMapper {

    override fun getErrorFromException(throwable: Throwable): Throwable {
        return when (throwable) {
            is ShoppingCartConflictFoundException -> {
                return throwable.synchronizedItems.conflict?.maxVolumeExceeded?.let {
                    MaxVolumeExceededException(throwable, it.toString())
                } ?: kotlin.run {
                    throwable.synchronizedItems.conflict?.let {
                        if (it.stockChanged.isNotEmpty()) {
                            return StockChangedProductsCheckout(it.stockChanged)
                        }
                    }
                    UnavailableProductException(throwable)
                }
            }

            is CommonConflictFoundException -> {
                UnavailableProductException(throwable)
            }

            is BadRequestException -> {
                val errorObject = Gson().fromJson(
                    throwable.errorBody,
                    ErrorJson::class.java
                ).errors?.firstOrNull()

                return getBadRequestException(errorObject?.code, errorObject?.message, throwable)
            }

            is UnavailableServiceException -> {
                throwable
            }

            else -> {
                OrderException(throwable)
            }
        }
    }

    fun getBadRequestException(
        errorCode: String?,
        errorMessage: String?,
        throwable: Throwable
    ): Throwable {
        return when (errorCode) {
            "UNAVAILABLE_SLOT", "FULL_SLOT", "SLOT_NOT_FOUND" ->
                UnavailableTimeSlotException(errorCode, throwable)
            "UNAVAILABLE_DELIVERY_SLOT" -> UnavailableDeliverySlotException(throwable)
            "LOYALTY_BALANCE_EXCEEDED" -> LoyaltyBalanceExceededException(throwable)
            "MAX_VOLUME_EXCEEDED" -> {
                val errorTextValues = errorMessage?.let { getErrorTextValues(it) }
                errorTextValues?.get(MaxVolumeExceededException.MAX_VOLUME_TEXT_KEY)?.let {
                    MaxVolumeExceededException(throwable = throwable, maxVolume = it)
                } ?: OrderErrorNeedReturnToCart(throwable)
            }
            "MAX_AMOUNT_EXCEEDED" -> {
                val errorTextValues = errorMessage?.let { getErrorTextValues(it) }
                errorTextValues?.get(MAX_AMOUNT_TEXT_KEY)?.toDoubleOrNull()?.let {
                    MaxAmountExceededException(throwable = throwable, maxAmount = it)
                } ?: OrderErrorNeedReturnToCart(throwable)
            }
            "MIN_AMOUNT_NOT_REACHED" -> {
                val errorTextValues = errorMessage?.let { getErrorTextValues(it) }
                errorTextValues?.get(MIN_AMOUNT_NOT_REACHED_KEY)?.toDoubleOrNull()?.let {
                    MinAmountNotReachedException(throwable = throwable, minAmount = it)
                } ?: OrderErrorNeedReturnToCart(throwable)
            }
            "MISSING_REQUEST_PARAMETER" -> MissingRequestParameterException(throwable)
            "EMPTY_CART" -> EmptyCartException(throwable)
            "UNKNOWN_CUSTOMER" -> UnknownCustomerException(throwable)
            "UNSYNCHRONIZED_CUSTOMER" -> UnsynchronizedCustomerException(throwable)
            "UNKNOWN_SALE_POINT" -> UnknownSalePointException(throwable)
            "UNKNOWN_ORDER_RANK" -> UnknownOrderRankException(throwable)
            "BILLING_ADDRESS_NOT_FOUND" -> BillingAddressNotFoundException(throwable)
            "UNSUPPORTED_PAYMENT_TYPE" -> UnsupportedPaymentTypeException(throwable)
            "UNSUPPORTED_PAYMENT_PROVIDER" -> UnsupportedPaymentProviderException(throwable)
            "MKP_SELLER_NOT_FOUND" -> MkpSellerNotFoundException(throwable)
            "UNSUPPORTED_CARTS_TYPE" -> UnsupportedCartsTypeException(throwable)
            "ONLINE_PAYMENT_NOT_SUPPORTED" -> OnlinePaymentNotSupportedException(throwable)
            "REFUSED_PAYMENT" -> RefusedPaymentException(throwable)
            "ONLINE_PAYMENT_UNAVAILABLE" -> OnlinePaymentUnavailableException(throwable)
            "INVALID_ORDER_AMOUNT" -> InvalidOrderAmountException(throwable)
            "MAX_ITEMS_NUMBER_EXCEEDED" -> MaxItemsNumberException(throwable)
            "BASKET_NOT_SYNC" -> BasketNotSyncException(throwable)
            "ONLINE_PAYMENT_NOT_RECOMMENDED" -> {
                val cause = errorMessage?.let { getErrorTextValues(it) }?.get(ROOT_CAUSE_KEY)
                OnlinePaymentNotRecommendedException(
                    if (cause != null) getBadRequestException(cause, null, throwable) else throwable
                )
            }

            else -> {
                OrderErrorNeedReturnToCart(throwable)
            }
        }
    }
}
