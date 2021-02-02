package com.intermarche.moninter.data.network.checkout

import android.content.SharedPreferences
import com.intermarche.moninter.domain.loyalty.BasketNotSyncedException
import com.intermarche.moninter.domain.loyalty.BillingAddressNotFoundException
import com.intermarche.moninter.domain.loyalty.EmptyCartException
import com.intermarche.moninter.domain.loyalty.LoyaltyBalanceExceededException
import com.intermarche.moninter.domain.loyalty.MaxAmountExceededException
import com.intermarche.moninter.domain.loyalty.MaxVolumeExceededException
import com.intermarche.moninter.domain.loyalty.MinAmountNotReachedException
import com.intermarche.moninter.domain.loyalty.MissingRequestParameterException
import com.intermarche.moninter.domain.loyalty.OrderException
import com.intermarche.moninter.domain.loyalty.UnavailableDeliverySlotException
import com.intermarche.moninter.domain.loyalty.UnavailableTimeSlotException
import com.intermarche.moninter.domain.loyalty.UnknownCustomerException
import com.intermarche.moninter.domain.loyalty.UnknownOrderRankException
import com.intermarche.moninter.domain.loyalty.UnknownSalePointException
import com.intermarche.moninter.domain.loyalty.UnsupportedPaymentProviderException
import com.intermarche.moninter.domain.loyalty.UnsupportedPaymentTypeException
import com.intermarche.moninter.domain.loyalty.UnsynchronizedCustomerException
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class OrderErrorMapperTest {


    lateinit var orderErrorRepository: OrderErrorMapperImpl
    @Mock private lateinit var mockPreferences: SharedPreferences

    @Before
    fun setup() {
        given(mockPreferences.getBoolean(eq(FeatureFlippingConfig.getUnavailableSlotsId()), any())).willReturn(true)
        given(mockPreferences.getBoolean(eq(FeatureFlippingConfig.get60lErrorManagementId()), any())).willReturn(true)
        FeatureFlippingLocal.init(mockPreferences)
        orderErrorRepository = OrderErrorMapperImpl()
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
        testBadRequest("MAX_AMOUNT_EXCEEDED")
        testBadRequest("MIN_AMOUNT_NOT_REACHED")
        testBadRequest("BASKET_NOT_SYNC")
        testBadRequest("UNSUPPORTED_PAYMENT_TYPE")
        testBadRequest("UNSUPPORTED_PAYMENT_PROVIDER")
    }

    @Test
    fun shouldGetAllErrorValues() {
        val values = orderErrorRepository.getErrorTextValues(getMaxVolumeErrorMsg())

        Assert.assertEquals("60L", values["maxVolume"])
        Assert.assertEquals("62,000L", values["orderVolume"])
    }

    private fun getMaxVolumeErrorMsg() = "The maximum volume {{maxVolume=60L}}L is exceeded {{orderVolume=62,000L}}L"

    private fun testBadRequest(errorCode: String?, errorMessage: String? = null) {
        val throwable = orderErrorRepository.getBadRequestException(errorCode, errorMessage, Exception())
        return when (errorCode) {
            "UNAVAILABLE_SLOT", "FULL_SLOT", "SLOT_NOT_FOUND" -> Assert.assertTrue(throwable is UnavailableTimeSlotException)
            "LOYALTY_BALANCE_EXCEEDED" -> Assert.assertTrue(throwable is LoyaltyBalanceExceededException)
            "MAX_VOLUME_EXCEEDED" -> Assert.assertTrue(throwable is MaxVolumeExceededException)
            "MISSING_REQUEST_PARAMETER" -> Assert.assertTrue(throwable is MissingRequestParameterException)
            "EMPTY_CART" -> Assert.assertTrue(throwable is EmptyCartException)
            "UNAVAILABLE_DELIVERY_SLOT" -> Assert.assertTrue(throwable is UnavailableDeliverySlotException)
            "UNKNOWN_CUSTOMER" -> Assert.assertTrue(throwable is UnknownCustomerException)
            "UNSYNCHRONIZED_CUSTOMER" -> Assert.assertTrue(throwable is UnsynchronizedCustomerException)
            "UNKNOWN_SALE_POINT" -> Assert.assertTrue(throwable is UnknownSalePointException)
            "UNKNOWN_ORDER_RANK" -> Assert.assertTrue(throwable is UnknownOrderRankException)
            "BILLING_ADDRESS_NOT_FOUND" -> Assert.assertTrue(throwable is BillingAddressNotFoundException)
            "MAX_AMOUNT_EXCEEDED" -> Assert.assertTrue(throwable is MaxAmountExceededException)
            "MIN_AMOUNT_NOT_REACHED" -> Assert.assertTrue(throwable is MinAmountNotReachedException)
            "BASKET_NOT_SYNC" -> Assert.assertTrue(throwable is BasketNotSyncedException)
            "UNSUPPORTED_PAYMENT_TYPE" -> Assert.assertTrue(throwable is UnsupportedPaymentTypeException)
            "UNSUPPORTED_PAYMENT_PROVIDER" -> Assert.assertTrue(throwable is UnsupportedPaymentProviderException)
            else -> {
                Assert.assertTrue(throwable is OrderException)
            }
        }
    }
}