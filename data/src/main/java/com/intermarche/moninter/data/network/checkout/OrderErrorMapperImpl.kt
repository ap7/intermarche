package com.intermarche.moninter.data.network.checkout

import com.google.gson.Gson
import com.intermarche.moninter.data.network.ErrorJson
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.ShoppingCartConflictFoundException
import com.intermarche.moninter.domain.checkout.OrderErrorMapper
import com.intermarche.moninter.domain.loyalty.BasketNotSyncedException
import com.intermarche.moninter.domain.loyalty.BillingAddressNotFoundException
import com.intermarche.moninter.domain.loyalty.EmptyCartException
import com.intermarche.moninter.domain.loyalty.LoyaltyBalanceExceededException
import com.intermarche.moninter.domain.loyalty.MaxAmountExceededException
import com.intermarche.moninter.domain.loyalty.MaxVolumeExceededException
import com.intermarche.moninter.domain.loyalty.MinAmountNotReachedException
import com.intermarche.moninter.domain.loyalty.MissingRequestParameterException
import com.intermarche.moninter.domain.loyalty.MkpSellerNotFoundException
import com.intermarche.moninter.domain.loyalty.OrderException
import com.intermarche.moninter.domain.loyalty.UnavailableDeliverySlotException
import com.intermarche.moninter.domain.loyalty.UnavailableProductException
import com.intermarche.moninter.domain.loyalty.UnavailableTimeSlotException
import com.intermarche.moninter.domain.loyalty.UnknownCustomerException
import com.intermarche.moninter.domain.loyalty.UnknownOrderRankException
import com.intermarche.moninter.domain.loyalty.UnknownSalePointException
import com.intermarche.moninter.domain.loyalty.UnsupportedCartsTypeException
import com.intermarche.moninter.domain.loyalty.UnsupportedPaymentProviderException
import com.intermarche.moninter.domain.loyalty.UnsupportedPaymentTypeException
import com.intermarche.moninter.domain.loyalty.UnsynchronizedCustomerException
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import java.util.regex.Pattern

class OrderErrorMapperImpl : OrderErrorMapper {

    override fun getErrorFromException(throwable: Throwable): Throwable {
        return when (throwable) {
            is ShoppingCartConflictFoundException -> {
                return throwable.synchronizedItems.conflict?.maxVolumeExceeded?.let {
                    MaxVolumeExceededException(throwable, it.toString())
                } ?: UnavailableProductException(throwable)
            }

            is BadRequestException -> {
                val errorObject = Gson().fromJson(throwable.errorBody, ErrorJson::class.java).errors?.firstOrNull()

                return getBadRequestException(errorObject?.code, errorObject?.message, throwable)
            }

            else -> {
                OrderException(throwable)
            }
        }
    }

    fun getBadRequestException(errorCode: String?, errorMessage: String?, throwable: Throwable): Throwable {
        return when (errorCode) {
            "UNAVAILABLE_SLOT", "FULL_SLOT", "SLOT_NOT_FOUND" -> {
                if (FeatureFlippingConfig.isUnavailableSlotsEnabled()) {
                    UnavailableTimeSlotException(errorCode, throwable)
                } else {
                    OrderException(throwable)
                }
            }
            "LOYALTY_BALANCE_EXCEEDED" -> LoyaltyBalanceExceededException(throwable)
            "MAX_VOLUME_EXCEEDED" -> {
                if (FeatureFlippingConfig.is60lErrorManagementEnabled()) {
                    val errorTextValues = errorMessage?.let {getErrorTextValues(it)}
                    errorTextValues?.get(MaxVolumeExceededException.MAX_VOLUME_TEXT_KEY)?.let {
                        MaxVolumeExceededException(throwable = throwable, maxVolume = it)
                    } ?: OrderException(throwable)
                } else {
                    OrderException(throwable)
                }
            }
            "MISSING_REQUEST_PARAMETER" -> MissingRequestParameterException(throwable)
            "EMPTY_CART" -> EmptyCartException(throwable)
            "UNAVAILABLE_DELIVERY_SLOT" -> UnavailableDeliverySlotException(throwable)
            "UNKNOWN_CUSTOMER" -> UnknownCustomerException(throwable)
            "UNSYNCHRONIZED_CUSTOMER" -> UnsynchronizedCustomerException(throwable)
            "UNKNOWN_SALE_POINT" -> UnknownSalePointException(throwable)
            "UNKNOWN_ORDER_RANK" -> UnknownOrderRankException(throwable)
            "BILLING_ADDRESS_NOT_FOUND" -> BillingAddressNotFoundException(throwable)
            "MAX_AMOUNT_EXCEEDED" -> MaxAmountExceededException(throwable)
            "MIN_AMOUNT_NOT_REACHED" -> MinAmountNotReachedException(throwable)
            "BASKET_NOT_SYNC" -> BasketNotSyncedException(throwable)
            "UNSUPPORTED_PAYMENT_TYPE" -> UnsupportedPaymentTypeException(Throwable())
            "UNSUPPORTED_PAYMENT_PROVIDER" -> UnsupportedPaymentProviderException(throwable)
            "MKP_SELLER_NOT_FOUND" -> MkpSellerNotFoundException(throwable)
            "UNSUPPORTED_CARTS_TYPE" -> UnsupportedCartsTypeException(throwable)
            else -> {
                OrderException(throwable)
            }
        }
    }

    /**
     * returns map of error values. Map<error key, error value>
     */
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