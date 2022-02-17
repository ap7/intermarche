package com.intermarche.moninter.data.network.checkout

import com.google.gson.Gson
import com.intermarche.moninter.data.network.ErrorJson
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.CommonConflictFoundException
import com.intermarche.moninter.domain.ShoppingCartConflictFoundException
import com.intermarche.moninter.domain.UnavailableServiceException
import com.intermarche.moninter.domain.checkout.ErrorMapper
import com.intermarche.moninter.domain.checkout.ErrorMapper.Companion.getErrorTextValues
import com.intermarche.moninter.domain.order.MaxAmountExceededException
import com.intermarche.moninter.domain.order.MaxItemsNumberExceededException
import com.intermarche.moninter.domain.order.MaxVolumeExceededException
import com.intermarche.moninter.domain.order.MinAmountNotReachedException
import com.intermarche.moninter.domain.order.OrderBadRequestException
import com.intermarche.moninter.domain.order.OrderOnlinePaymentNotRecommendedException
import com.intermarche.moninter.domain.order.OrderOnlinePaymentNotRecommendedException.Companion.ROOT_CAUSE_KEY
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
                            traceId = throwable.traceId
                        ),
                        it.toString()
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
                    ErrorJson::class.java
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
        throwable: BadRequestException
    ): Throwable {
        return when (errorCode) {
            "ONLINE_PAYMENT_NOT_RECOMMENDED" -> {
                val cause = errorMessage?.let { getErrorTextValues(it) }?.get(ROOT_CAUSE_KEY)
                OrderOnlinePaymentNotRecommendedException(
                    OrderBadRequestException(
                        BadRequestException(
                            errorBody = throwable.errorBody,
                            throwable = throwable,
                            message = throwable.message ?: "",
                            code = cause,
                            traceId = throwable.traceId
                        )
                    )
                )
            }
            "MAX_VOLUME_EXCEEDED" -> MaxVolumeExceededException.create(throwable, errorMessage)

            "MAX_AMOUNT_EXCEEDED" -> MaxAmountExceededException.create(throwable, errorMessage)

            "MIN_AMOUNT_NOT_REACHED" -> MinAmountNotReachedException.create(throwable, errorMessage)

            "MAX_ITEMS_NUMBER_EXCEEDED" ->
                MaxItemsNumberExceededException.create(throwable, errorMessage)

            else -> OrderBadRequestException(throwable)
        }
    }
}
