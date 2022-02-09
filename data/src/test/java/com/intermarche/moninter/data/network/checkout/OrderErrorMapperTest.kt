package com.intermarche.moninter.data.network.checkout

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.order.BasketNotSyncException
import com.intermarche.moninter.domain.order.BillingAddressNotFoundException
import com.intermarche.moninter.domain.order.EmptyCartException
import com.intermarche.moninter.domain.order.InvalidOrderAmountException
import com.intermarche.moninter.domain.order.LoyaltyBalanceExceededException
import com.intermarche.moninter.domain.order.MaxAmountExceededException
import com.intermarche.moninter.domain.order.MaxItemsNumberException
import com.intermarche.moninter.domain.order.MaxVolumeExceededException
import com.intermarche.moninter.domain.order.MinAmountNotReachedException
import com.intermarche.moninter.domain.order.MissingRequestParameterException
import com.intermarche.moninter.domain.order.OrderException
import com.intermarche.moninter.domain.order.UnavailableDeliverySlotException
import com.intermarche.moninter.domain.order.UnavailableTimeSlotException
import com.intermarche.moninter.domain.order.UnknownCustomerException
import com.intermarche.moninter.domain.order.UnknownOrderRankException
import com.intermarche.moninter.domain.order.UnknownSalePointException
import com.intermarche.moninter.domain.order.UnsupportedPaymentProviderException
import com.intermarche.moninter.domain.order.UnsupportedPaymentTypeException
import com.intermarche.moninter.domain.order.UnsynchronizedCustomerException
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import org.junit.Assert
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
    fun test_correct_bad_request_error() {
        testBadRequest("UNAVAILABLE_SLOT")
        testBadRequest("FULL_SLOT")
        testBadRequest("SLOT_NOT_FOUND")
        testBadRequest("LOYALTY_BALANCE_EXCEEDED")
        testBadRequest("MAX_VOLUME_EXCEEDED", getMaxVolumeErrorMsg())
        testBadRequest("MISSING_REQUEST_PARAMETER")
        testBadRequest("EMPTY_CART")
        testBadRequest("UNAVAILABLE_DELIVERY_SLOT")
        testBadRequest("UNKNOWN_CUSTOMER")
        testBadRequest("UNSYNCHRONIZED_CUSTOMER")
        testBadRequest("UNKNOWN_SALE_POINT")
        testBadRequest("UNKNOWN_ORDER_RANK")
        testBadRequest("BILLING_ADDRESS_NOT_FOUND")
        testBadRequest("MAX_AMOUNT_EXCEEDED", getMaxAmountErrorMsg())
        testBadRequest("MIN_AMOUNT_NOT_REACHED", getMinAmountErrorMsg())
        testBadRequest("UNSUPPORTED_PAYMENT_TYPE")
        testBadRequest("UNSUPPORTED_PAYMENT_PROVIDER")
        testBadRequest("INVALID_ORDER_AMOUNT")
        testBadRequest("MAX_ITEMS_NUMBER_EXCEEDED")
        testBadRequest("BASKET_NOT_SYNC")
        testBadRequest("ONLINE_PAYMENT_NOT_RECOMMENDED")
    }

    @Test
    fun shouldGetAllErrorValues() {
        val values = orderErrorRepository.getErrorTextValues(getMaxVolumeErrorMsg())

        Assert.assertEquals("60", values["maxVolume"])
        Assert.assertEquals("62,000", values["orderVolume"])
    }

    @Test
    fun should_put_L_for_MaxVolumeExceded() {
        // GIVIN
        val badRequestException = BadRequestException(
            errorBody = "{\n" +
                "  \"errors\": [{\n" +
                "    \"code\": \"MAX_VOLUME_EXCEEDED\",\n" +
                "    \"message\": \"The maximum volume {{maxVolume=60}}L is exceeded {{orderVolume=60}}L\"\n" +
                "  }]\n" +
                "}",
            throwable = Throwable()
        )
        // WHEN
        val maxVolumeExceededException =
            orderErrorRepository.getErrorFromException(badRequestException)
        // THEN
        Truth.assertThat(maxVolumeExceededException is MaxVolumeExceededException && maxVolumeExceededException.formatMaxVolume() == "60 L")
            .isTrue()
    }

    private fun getMaxVolumeErrorMsg() =
        "The maximum volume {{maxVolume=60}}L is exceeded {{orderVolume=62,000}}L"

    private fun getMaxAmountErrorMsg() =
        "The maximum order amount {{maxAmount=100}}€ is exceeded {{orderAmount=30}}€"

    private fun getMinAmountErrorMsg() =
        "The order amount {{requestedAmount=30}}€ is less than the minimum amount"

    private fun testBadRequest(errorCode: String?, errorMessage: String? = null) {
        val throwable =
            orderErrorRepository.getBadRequestException(errorCode, errorMessage, Exception())
        return when (errorCode) {
            "UNAVAILABLE_SLOT", "FULL_SLOT", "SLOT_NOT_FOUND" -> Assert.assertTrue(
                throwable is UnavailableTimeSlotException
            )
            "UNAVAILABLE_DELIVERY_SLOT" -> Assert.assertTrue(
                throwable is UnavailableDeliverySlotException
            )
            "LOYALTY_BALANCE_EXCEEDED" -> Assert.assertTrue(throwable is LoyaltyBalanceExceededException)
            "MAX_VOLUME_EXCEEDED" -> Assert.assertTrue(throwable is MaxVolumeExceededException)
            "MISSING_REQUEST_PARAMETER" -> Assert.assertTrue(throwable is MissingRequestParameterException)
            "EMPTY_CART" -> Assert.assertTrue(throwable is EmptyCartException)
            "UNKNOWN_CUSTOMER" -> Assert.assertTrue(throwable is UnknownCustomerException)
            "UNSYNCHRONIZED_CUSTOMER" -> Assert.assertTrue(throwable is UnsynchronizedCustomerException)
            "UNKNOWN_SALE_POINT" -> Assert.assertTrue(throwable is UnknownSalePointException)
            "UNKNOWN_ORDER_RANK" -> Assert.assertTrue(throwable is UnknownOrderRankException)
            "BILLING_ADDRESS_NOT_FOUND" -> Assert.assertTrue(throwable is BillingAddressNotFoundException)
            "MAX_AMOUNT_EXCEEDED" -> Assert.assertTrue(throwable is MaxAmountExceededException && throwable.maxAmount == 100.0)
            "MIN_AMOUNT_NOT_REACHED" -> Assert.assertTrue(throwable is MinAmountNotReachedException && throwable.minAmount == 30.0)
            "UNSUPPORTED_PAYMENT_TYPE" -> Assert.assertTrue(throwable is UnsupportedPaymentTypeException)
            "UNSUPPORTED_PAYMENT_PROVIDER" -> Assert.assertTrue(throwable is UnsupportedPaymentProviderException)
            "INVALID_ORDER_AMOUNT" -> Assert.assertTrue(throwable is InvalidOrderAmountException)
            "MAX_ITEMS_NUMBER_EXCEEDED" -> Assert.assertTrue(throwable is MaxItemsNumberException)
            "BASKET_NOT_SYNC" -> Assert.assertTrue(throwable is BasketNotSyncException)
            "ONLINE_PAYMENT_NOT_RECOMMENDED" -> Assert.assertTrue(
                throwable is OnlinePaymentNotRecommendedException
            )

            else -> {
                Assert.assertTrue(throwable is OrderException)
            }
        }
    }
}
