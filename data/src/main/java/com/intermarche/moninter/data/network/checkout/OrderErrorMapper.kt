package com.intermarche.moninter.data.network.checkout

import com.google.gson.Gson
import com.intermarche.moninter.data.network.ErrorJson
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.CommonConflictFoundException
import com.intermarche.moninter.domain.ShoppingCartConflictFoundException
import com.intermarche.moninter.domain.UnavailableServiceException
import com.intermarche.moninter.domain.checkout.ErrorMapper
import com.intermarche.moninter.domain.order.MaxAmountExceededException
import com.intermarche.moninter.domain.order.MaxItemsNumberExceededException
import com.intermarche.moninter.domain.order.MaxVolumeExceededException
import com.intermarche.moninter.domain.order.MinAmountNotReachedException
import com.intermarche.moninter.domain.order.OrderBadRequestException
import com.intermarche.moninter.domain.order.OrderExceptionalPaymentRecommended
import com.intermarche.moninter.domain.order.OrderOnlinePaymentNotRecommendedException
import com.intermarche.moninter.domain.order.PaypalPaymentException
import com.intermarche.moninter.domain.order.StockChangedProductsCheckout
import com.intermarche.moninter.domain.order.UnavailableProductException

class OrderErrorMapper : ErrorMapper {
    override fun getErrorFromException(throwable: Throwable): Throwable {
        return when (throwable) {
            is ShoppingCartConflictFoundException -> {
                return throwable.synchronizedItems.conflict?.maxVolumeExceeded?.let {
                    MaxVolumeExceededException(
                        BadRequestException(
                            errorBody = throwable.errorBody,
                            throwable = throwable,
                            message = throwable.message ?: "",
                            code = "MAX_VOLUME_EXCEEDED",
                            traceId = throwable.traceId,
                        ),
                        it.toString(),
                    )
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
                    ErrorJson::class.java,
                ).errors?.firstOrNull()

                return getBadRequestException(errorObject?.code, errorObject?.message, throwable)
            }

            is UnavailableServiceException -> {
                throwable
            }

            else -> throwable
        }
    }

    fun getBadRequestException(
        errorCode: String?,
        errorMessage: String?,
        throwable: BadRequestException,
    ): Throwable = when (errorCode) {
        "ONLINE_PAYMENT_NOT_RECOMMENDED" -> OrderOnlinePaymentNotRecommendedException(throwable)

        "EXCEPTIONAL_PAYMENT_RECOMMENDED" -> OrderExceptionalPaymentRecommended(throwable)

        "MAX_VOLUME_EXCEEDED" -> MaxVolumeExceededException.create(throwable, errorMessage)

        "MAX_AMOUNT_EXCEEDED" -> MaxAmountExceededException.create(throwable, errorMessage)

        "MIN_AMOUNT_NOT_REACHED" -> MinAmountNotReachedException.create(throwable, errorMessage)

        "MAX_ITEMS_NUMBER_EXCEEDED" ->
            MaxItemsNumberExceededException.create(throwable, errorMessage)

        "REFUSED_PAYPAL_PAYMENT" -> PaypalPaymentException(throwable)

        else -> OrderBadRequestException(throwable)
    }
}
