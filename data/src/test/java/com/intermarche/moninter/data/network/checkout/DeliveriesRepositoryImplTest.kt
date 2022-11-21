package com.intermarche.moninter.data.network.checkout

import android.content.SharedPreferences
import com.intermarche.moninter.data.network.order.marketplace.contact.entity.MessageResponse
import com.intermarche.moninter.data.utils.readStringContentFile
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.checkout.DeliveriesRepository
import com.intermarche.moninter.domain.checkout.deliveries.DeliveriesConflictFoundException
import com.intermarche.moninter.domain.utils.buildGson
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.anyBoolean
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import retrofit2.HttpException
import retrofit2.Response

@RunWith(MockitoJUnitRunner::class)
class DeliveriesRepositoryImplTest {

    @get:Rule
    val coroutinesTestRule = CoroutinesTestRule()

    @Mock lateinit var sharedPreferences: SharedPreferences

    @Mock
    lateinit var checkoutTunnelApi: CheckoutTunnelApi
    val gson = buildGson()

    lateinit var repository: DeliveriesRepository

    private var customerId = "rcId"
    private var storeId = "storeId"
    private var cartSnapshot: CartSnapshot = Data().cartSnapshot

    @Before
    fun setup() {
        FeatureFlippingLocal.init(sharedPreferences)
        repository = DeliveriesRepositoryImpl(checkoutTunnelApi, gson)
    }

    private suspend fun givenGetDeliveriesErrorResponse(
        isNewTimeSlot: Boolean,
        mockResponsePath: String
    ) {
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getNewTimeslotsId()), anyBoolean()
            )
        ).willReturn(isNewTimeSlot)

        if (isNewTimeSlot) {
            given(checkoutTunnelApi.getDeliveries(any(), any(), any())).willThrow(
                HttpException(
                    Response.error<MessageResponse>(
                        409,
                        readStringContentFile(mockResponsePath)
                            .toResponseBody()
                    )
                )
            )
        } else {
            given(checkoutTunnelApi.getDeliveriesLegacy(any(), any(), any())).willThrow(
                HttpException(
                    Response.error<MessageResponse>(
                        409,
                        readStringContentFile(mockResponsePath)
                            .toResponseBody()
                    )
                )
            )
        }
    }

    @Test
    fun should_parse_409_response_volume_v2() = runTest {
        // given
        givenGetDeliveriesErrorResponse(true, "tunnelachat_deliveries_409_volume.json")

        // When
        val res = repository.getDeliveries(customerId, storeId, cartSnapshot)

        // Then
        assertTrue(res.isFailure)
        val exception = res.exceptionOrNull() as? DeliveriesConflictFoundException
        assertNotNull(exception)
        assertEquals(60, exception?.deliveries?.conflict?.maxVolumeExceeded)
    }

    @Test
    fun should_parse_409_response_volume_v2_Legacy() = runTest {
        // given
        givenGetDeliveriesErrorResponse(false, "tunnelachat_deliveries_409_volume.json")

        // When
        val res = repository.getDeliveries(customerId, storeId, cartSnapshot)

        // Then
        assertTrue(res.isFailure)
        print(res.exceptionOrNull())
        val exception = res.exceptionOrNull() as? DeliveriesConflictFoundException
        assertNotNull(exception)
        assertEquals(60, exception?.deliveries?.conflict?.maxVolumeExceeded)
    }

    @Test
    fun should_parse_409_unavailable_v2() = runTest {
        // given
        givenGetDeliveriesErrorResponse(true, "tunnelachat_deliveries_409_unavailables.json")

        // When
        val res = repository.getDeliveries(customerId, storeId, cartSnapshot)

        // Then
        assertTrue(res.isFailure)
        print(res.exceptionOrNull())
        val exception = res.exceptionOrNull() as? DeliveriesConflictFoundException
        assertNotNull(exception)
        assertEquals("366", exception?.deliveries?.conflict?.unavailableProducts?.firstOrNull())
    }

    @Test
    fun should_parse_409_unavailable_v2_Legacy() = runTest {
        // given
        givenGetDeliveriesErrorResponse(false, "tunnelachat_deliveries_409_unavailables.json")

        // When
        val res = repository.getDeliveries(customerId, storeId, cartSnapshot)

        // Then
        assertTrue(res.isFailure)
        print(res.exceptionOrNull())
        val exception = res.exceptionOrNull() as? DeliveriesConflictFoundException
        assertNotNull(exception)
        assertEquals("366", exception?.deliveries?.conflict?.unavailableProducts?.firstOrNull())
    }

    /* Waiting for dataset to generate the error to get a true response.
    @Test
    fun should_parse_409_advantages_v2() {
    -->    it.synchronizedItems.conflict?.invalidAdvantagesProducts == listOf("12345")
    }

    @Test
    fun should_parse_409_no_stocks_v2()
    -->    it.synchronizedItems.conflict?.noStockProducts == listOf("12345")
    }
    */

    @Test
    fun should_parse_409_partial_stock_v2() = runTest {
        // given
        givenGetDeliveriesErrorResponse(true, "tunnelachat_deliveries_409_partialstocks.json")

        // When
        val res = repository.getDeliveries(customerId, storeId, cartSnapshot)

        // Then
        assertTrue(res.isFailure)
        print(res.exceptionOrNull())
        val exception = res.exceptionOrNull() as? DeliveriesConflictFoundException
        assertNotNull(exception)
        assertEquals("124549", exception?.deliveries?.conflict?.stockChanged?.firstOrNull())
    }

    @Test
    fun should_parse_409_partial_stock_v2_Legacy() = runTest {
        // given
        givenGetDeliveriesErrorResponse(false, "tunnelachat_deliveries_409_partialstocks.json")

        // When
        val res = repository.getDeliveries(customerId, storeId, cartSnapshot)

        // Then
        assertTrue(res.isFailure)
        print(res.exceptionOrNull())
        val exception = res.exceptionOrNull() as? DeliveriesConflictFoundException
        assertNotNull(exception)
        assertEquals("124549", exception?.deliveries?.conflict?.stockChanged?.firstOrNull())
    }
}
