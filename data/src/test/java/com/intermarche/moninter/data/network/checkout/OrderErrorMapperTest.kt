package com.intermarche.moninter.data.network.checkout

import android.content.SharedPreferences
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.order.MaxAmountExceededException
import com.intermarche.moninter.domain.order.MaxItemsNumberExceededException
import com.intermarche.moninter.domain.order.MaxVolumeExceededException
import com.intermarche.moninter.domain.order.MinAmountNotReachedException
import com.intermarche.moninter.domain.order.OrderBadRequestException
import com.intermarche.moninter.domain.order.OrderErrorCode
import com.intermarche.moninter.domain.order.OrderOnlinePaymentNotRecommendedException
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class OrderErrorMapperTest {

    lateinit var orderErrorRepository: OrderErrorMapper

    @Mock
    private lateinit var mockPreferences: SharedPreferences

    @Before
    fun setup() {
        FeatureFlippingLocal.init(mockPreferences)
        orderErrorRepository = OrderErrorMapper()
    }

    @Test
    fun should_parse_order_bad_request() {
        // Given
        val cause = BadRequestException(
            errorBody = """{
                "errors": [
                    {
                        "code": "UNSUPPORTED_PAYMENT_PROVIDER",
                        "message": "The marketplace cart is not supported by Paybox payment"
                    }
                ]
            }""",
            throwable = Exception(),
            code = "UNSUPPORTED_PAYMENT_PROVIDER",
            traceId = "abcd123"
        )

        // When
        val throwable = orderErrorRepository.getBadRequestException(
            errorCode = "UNSUPPORTED_PAYMENT_PROVIDER",
            errorMessage = "The marketplace cart is not supported by Paybox payment",
            throwable = cause
        )

        // Then
        assertTrue(throwable is OrderBadRequestException)
        if (throwable is OrderBadRequestException) {
            assertEquals(OrderErrorCode.UNSUPPORTED_PAYMENT_PROVIDER, throwable.errorCode)
            assertEquals("abcd123", throwable.traceId)
        }
    }

    @Test
    fun should_parse_cause_of_online_payment_not_recommended() {
        // Given
        val source = BadRequestException(
            errorBody = """{
                "errors": [
                {
                    "code": "ONLINE_PAYMENT_NOT_RECOMMENDED",
                    "message": "{{cause=UNSUPPORTED_PAYMENT_PROVIDER}}"
                }
                ]
            }""",
            throwable = Exception(),
            code = "ONLINE_PAYMENT_NOT_RECOMMENDED",
            traceId = "abcd123"
        )

        // When
        val throwable = orderErrorRepository.getBadRequestException(
            errorCode = "ONLINE_PAYMENT_NOT_RECOMMENDED",
            errorMessage = "{{cause=UNSUPPORTED_PAYMENT_PROVIDER}}",
            throwable = source
        )

        // Then
        assertTrue(throwable is OrderOnlinePaymentNotRecommendedException)
        if (throwable is OrderOnlinePaymentNotRecommendedException) {
            assertEquals(OrderErrorCode.ONLINE_PAYMENT_NOT_RECOMMENDED, throwable.errorCode)
            assertEquals("abcd123", throwable.traceId)
            val cause = throwable.cause
            assertTrue(cause is OrderBadRequestException)
            if (cause is OrderBadRequestException) {
                assertEquals(OrderErrorCode.UNSUPPORTED_PAYMENT_PROVIDER, cause.errorCode)
                assertEquals("abcd123", cause.traceId)
            }
        }
    }

    @Test
    fun should_parse_max_volume_in_message() {
        // Given
        val errorCode = "MAX_VOLUME_EXCEEDED"
        val message = "The maximum volume {{maxVolume=60}}L is exceeded {{orderVolume=65}}"

        val cause = BadRequestException(
            errorBody = """{
                "errors": [
                    {
                        "code": "$errorCode",
                        "message": "$message"
                    }
                ]
            }""",
            throwable = Exception(),
            code = errorCode,
            traceId = "abcd123"
        )

        // When
        val throwable = orderErrorRepository.getBadRequestException(
            errorCode = errorCode,
            errorMessage = message,
            throwable = cause
        )

        // Then
        assertTrue(throwable is MaxVolumeExceededException)
        if (throwable is MaxVolumeExceededException) {
            assertEquals(OrderErrorCode.MAX_VOLUME_EXCEEDED, throwable.errorCode)
            assertEquals("abcd123", throwable.traceId)
            assertEquals("60 L", throwable.formatMaxVolume())
        }
    }

    @Test
    fun should_parse_max_amount_in_message() {
        // Given
        val errorCode = "MAX_AMOUNT_EXCEEDED"
        val message = "The maximum order amount {{maxAmount=200}}€ is exceeded {{orderAmount=300}}€"

        val cause = BadRequestException(
            errorBody = """{
                "errors": [
                    {
                        "code": "$errorCode",
                        "message": "$message"
                    }
                ]
            }""",
            throwable = Exception(),
            code = errorCode,
            traceId = "abcd123"
        )

        // When
        val throwable = orderErrorRepository.getBadRequestException(
            errorCode = errorCode,
            errorMessage = message,
            throwable = cause
        )

        // Then
        assertTrue(throwable is MaxAmountExceededException)
        if (throwable is MaxAmountExceededException) {
            assertEquals(OrderErrorCode.MAX_AMOUNT_EXCEEDED, throwable.errorCode)
            assertEquals("abcd123", throwable.traceId)
            assertEquals(200.0, throwable.maxAmount, 0.01)
        }
    }

    @Test
    fun should_parse_min_amount_in_message() {
        // Given
        val errorCode = "MIN_AMOUNT_NOT_REACHED"
        val message = "The order amount {{requestedAmount=10}}€ is less than the minimum amount {{minAmount=1}}€"

        val cause = BadRequestException(
            errorBody = """{
                "errors": [
                    {
                        "code": "$errorCode",
                        "message": "$message"
                    }
                ]
            }""",
            throwable = Exception(),
            code = errorCode,
            traceId = "abcd123"
        )

        // When
        val throwable = orderErrorRepository.getBadRequestException(
            errorCode = errorCode,
            errorMessage = message,
            throwable = cause
        )

        // Then
        assertTrue(throwable is MinAmountNotReachedException)
        if (throwable is MinAmountNotReachedException) {
            assertEquals(OrderErrorCode.MIN_AMOUNT_NOT_REACHED, throwable.errorCode)
            assertEquals("abcd123", throwable.traceId)
            assertEquals(1.0, throwable.minAmount, 0.01)
        }
    }

    @Test
    fun should_parse_max_items_in_message() {
        // Given
        val errorCode = "MAX_ITEMS_NUMBER_EXCEEDED"
        val message = "The maximum allowed items by order {{maxItemsNumber=2000}} is exceeded {{orderItemsNumber=3000}}"

        val cause = BadRequestException(
            errorBody = """{
                "errors": [
                    {
                        "code": "$errorCode",
                        "message": "$message"
                    }
                ]
            }""",
            throwable = Exception(),
            code = errorCode,
            traceId = "abcd123"
        )

        // When
        val throwable = orderErrorRepository.getBadRequestException(
            errorCode = errorCode,
            errorMessage = message,
            throwable = cause
        )

        // Then
        assertTrue(throwable is MaxItemsNumberExceededException)
        if (throwable is MaxItemsNumberExceededException) {
            assertEquals(OrderErrorCode.MAX_ITEMS_NUMBER_EXCEEDED, throwable.errorCode)
            assertEquals("abcd123", throwable.traceId)
            assertEquals(2000, throwable.maxItems)
        }
    }
}
