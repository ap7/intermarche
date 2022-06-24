package com.intermarche.moninter.domain.order

import com.intermarche.moninter.domain.ApiException
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.BusinessException
import com.intermarche.moninter.domain.ServiceNotFoundException
import com.intermarche.moninter.domain.UnauthorizedException
import com.intermarche.moninter.domain.UnavailableServiceException
import com.intermarche.moninter.domain.checkout.ErrorMapper.Companion.getErrorTextValues

enum class OrderErrorCode {
    MISSING_REQUEST_PARAMETER,
    BAD_REQUEST,
    EMPTY_CART,
    FULL_SLOT,
    UNAVAILABLE_SLOT,
    UNAVAILABLE_DELIVERY_SLOT,
    UNKNOWN_CUSTOMER,
    UNSYNCHRONIZED_CUSTOMER,
    UNKNOWN_SALE_POINT,
    SLOT_NOT_FOUND,
    UNKNOWN_ORDER_RANK,
    BILLING_ADDRESS_NOT_FOUND,
    MAX_AMOUNT_EXCEEDED,
    MAX_VOLUME_EXCEEDED,
    MIN_AMOUNT_NOT_REACHED,
    LOYALTY_BALANCE_EXCEEDED,
    MKP_SELLER_NOT_FOUND,
    INVALID_ORDER_AMOUNT,
    MAX_ITEMS_NUMBER_EXCEEDED,
    BASKET_NOT_SYNC,
    UNSUPPORTED_CARTS_TYPE,
    UNSUPPORTED_PAYMENT_TYPE,
    UNSUPPORTED_PAYMENT_PROVIDER,
    ONLINE_PAYMENT_NOT_SUPPORTED,
    ONLINE_PAYMENT_UNAVAILABLE,
    REFUSED_PAYMENT,
    ONLINE_PAYMENT_NOT_RECOMMENDED,
    EXCEPTIONAL_PAYMENT_RECOMMENDED,
    UNEXPECTED;

    @Suppress("ComplexMethod")
    fun toSupportCode() = when (this) {
        MISSING_REQUEST_PARAMETER -> "E100"
        BAD_REQUEST -> "E101"
        EMPTY_CART -> "E102"
        FULL_SLOT -> "E103"
        UNAVAILABLE_SLOT -> "E104"
        UNAVAILABLE_DELIVERY_SLOT -> "E105"
        UNKNOWN_CUSTOMER -> "E106"
        UNSYNCHRONIZED_CUSTOMER -> "E107"
        UNKNOWN_SALE_POINT -> "E108"
        SLOT_NOT_FOUND -> "E109"
        UNKNOWN_ORDER_RANK -> "E110"
        BILLING_ADDRESS_NOT_FOUND -> "E111"
        MAX_AMOUNT_EXCEEDED -> "E112"
        MAX_VOLUME_EXCEEDED -> "E113"
        MIN_AMOUNT_NOT_REACHED -> "E114"
        LOYALTY_BALANCE_EXCEEDED -> "E115"
        MKP_SELLER_NOT_FOUND -> "E116"
        INVALID_ORDER_AMOUNT -> "E117"
        MAX_ITEMS_NUMBER_EXCEEDED -> "E118"
        BASKET_NOT_SYNC -> "E119"
        UNSUPPORTED_CARTS_TYPE -> "E121"
        UNSUPPORTED_PAYMENT_TYPE -> "E124"
        UNSUPPORTED_PAYMENT_PROVIDER -> "E125"
        ONLINE_PAYMENT_NOT_SUPPORTED -> "E126"
        ONLINE_PAYMENT_UNAVAILABLE -> "E127"
        REFUSED_PAYMENT -> "E128"
        ONLINE_PAYMENT_NOT_RECOMMENDED -> "E129"
        EXCEPTIONAL_PAYMENT_RECOMMENDED -> "E99"
        else -> "E000"
    }

    companion object {
        @Suppress("SwallowedException")
        fun fromCode(code: String?): OrderErrorCode {
            if (code == null) return UNEXPECTED

            return try {
                valueOf(code)
            } catch (e: IllegalArgumentException) {
                UNEXPECTED
            }
        }
    }
}

fun orderExceptionToSupportCode(throwable: Throwable?): String = when (throwable) {
    is OrderBadRequestException -> throwable.errorCode.toSupportCode()
    is UnauthorizedException -> "E131" // "E130" for 401
    is ServiceNotFoundException -> "E132"
    is BusinessException -> "E133"
    is UnavailableServiceException -> "E120"
    else -> "E000"
}

class UnavailableProductException(throwable: Throwable) : Exception(VALUE, throwable) {
    val traceId: String? get() = (cause as? ApiException)?.traceId

    companion object {
        const val VALUE = "UNAVAILABLE_PRODUCTS"
    }
}

class StockChangedProductsCheckout(val productsId: List<String>) : Exception()

open class OrderBadRequestException(throwable: BadRequestException) : Exception(throwable) {
    val errorCode: OrderErrorCode = OrderErrorCode.fromCode(throwable.code)
    val traceId: String? get() = (cause as? BadRequestException)?.traceId
}

open class OrderOnlinePaymentNotRecommendedException(
    throwable: OrderBadRequestException,
) : Exception(throwable) {
    constructor(throwable: BadRequestException, errorMessage: String?) : this(
        OrderBadRequestException(
            BadRequestException(
                errorBody = throwable.errorBody,
                throwable = throwable,
                message = throwable.message ?: "",
                code = errorMessage?.let { getErrorTextValues(it) }?.get(ROOT_CAUSE_KEY),
                traceId = throwable.traceId
            )
        )
    )

    open val errorCode = OrderErrorCode.ONLINE_PAYMENT_NOT_RECOMMENDED
    val traceId: String? = throwable.traceId
    companion object {
        private const val ROOT_CAUSE_KEY = "cause"
    }
}

class OrderExceptionalPaymentRecommended(
    throwable: BadRequestException,
    errorMessage: String?
) : OrderOnlinePaymentNotRecommendedException(throwable, errorMessage) {
    override val errorCode = OrderErrorCode.EXCEPTIONAL_PAYMENT_RECOMMENDED
}

class MaxAmountExceededException(
    throwable: BadRequestException,
    val maxAmount: Double
) : OrderBadRequestException(throwable) {
    companion object {
        fun create(
            throwable: BadRequestException,
            errorMessage: String?
        ): OrderBadRequestException {
            val errorTextValues = errorMessage?.let { getErrorTextValues(it) }
            return errorTextValues?.get("maxAmount")?.toDoubleOrNull()?.let {
                MaxAmountExceededException(
                    throwable = throwable,
                    maxAmount = it
                )
            } ?: OrderBadRequestException(throwable)
        }
    }
}

class MinAmountNotReachedException(
    throwable: BadRequestException,
    val minAmount: Double
) :
    OrderBadRequestException(throwable) {
    companion object {
        fun create(
            throwable: BadRequestException,
            errorMessage: String?
        ): OrderBadRequestException {
            val errorTextValues = errorMessage?.let { getErrorTextValues(it) }
            return errorTextValues?.get("minAmount")?.toDoubleOrNull()?.let {
                MinAmountNotReachedException(
                    throwable = throwable,
                    minAmount = it
                )
            } ?: OrderBadRequestException(throwable)
        }
    }
}

class MaxVolumeExceededException(
    throwable: BadRequestException,
    private val maxVolume: String,
) : OrderBadRequestException(throwable) {
    companion object {
        fun create(
            throwable: BadRequestException,
            errorMessage: String?
        ): OrderBadRequestException {
            val errorTextValues = errorMessage?.let { getErrorTextValues(it) }
            return errorTextValues?.get(MAX_VOLUME_TEXT_KEY)?.let {
                MaxVolumeExceededException(
                    throwable = throwable,
                    maxVolume = it
                )
            } ?: OrderBadRequestException(throwable)
        }

        const val MAX_VOLUME_TEXT_KEY = "maxVolume"
    }

    fun formatMaxVolume(): String {
        return if (maxVolume.contains("L")) maxVolume else "$maxVolume L"
    }
}

class MaxItemsNumberExceededException(
    throwable: BadRequestException,
    val maxItems: Int
) : OrderBadRequestException(throwable) {
    companion object {
        fun create(
            throwable: BadRequestException,
            errorMessage: String?
        ): OrderBadRequestException {
            val errorTextValues = errorMessage?.let { getErrorTextValues(it) }
            return errorTextValues?.get("maxItemsNumber")?.toIntOrNull()?.let {
                MaxItemsNumberExceededException(
                    throwable = throwable,
                    maxItems = it
                )
            } ?: OrderBadRequestException(throwable)
        }
    }
}
