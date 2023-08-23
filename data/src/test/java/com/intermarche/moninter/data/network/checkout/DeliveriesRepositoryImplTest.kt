package com.intermarche.moninter.data.network.checkout

import android.content.SharedPreferences
import com.intermarche.moninter.data.network.checkout.deliveries.CartDeliveryResponseJson
import com.intermarche.moninter.data.network.order.marketplace.contact.entity.MessageResponse
import com.intermarche.moninter.data.utils.readStringContentFile
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.checkout.DeliveriesRepository
import com.intermarche.moninter.domain.checkout.deliveries.Deliveries
import com.intermarche.moninter.domain.checkout.deliveries.DeliveriesConflictFoundException
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE24
import com.intermarche.moninter.domain.store.Store.AccessMode.PICKUP
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.utils.buildGson
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.anyBoolean
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.ZonedDateTime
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
        mockResponsePath: String,
    ) {
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getNewTimeslotsId()),
                anyBoolean(),
            ),
        ).willReturn(isNewTimeSlot)

        if (isNewTimeSlot) {
            given(checkoutTunnelApi.getDeliveries(any(), any())).willThrow(
                HttpException(
                    Response.error<MessageResponse>(
                        409,
                        readStringContentFile(mockResponsePath)
                            .toResponseBody(),
                    ),
                ),
            )
        } else {
            given(checkoutTunnelApi.getDeliveriesLegacy(any(), any())).willThrow(
                HttpException(
                    Response.error<MessageResponse>(
                        409,
                        readStringContentFile(mockResponsePath)
                            .toResponseBody(),
                    ),
                ),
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
        val error = (
            (res.exceptionOrNull() as? DeliveriesConflictFoundException)?.deliveries
                ?.itmDeliveryMethods?.deliveryMethods?.get(SHIPPING)
                ?.error as? DeliveryMethod.Error.VolumeConflict
            )
        assertNotNull(error)
        assertEquals(60, error?.authorizedVolume)
    }

    @Test
    fun should_parse_409_response_volume_v2_Legacy() = runTest {
        // given
        givenGetDeliveriesErrorResponse(false, "tunnelachat_deliveries_409_volume.json")

        // When
        val res = repository.getDeliveries(customerId, storeId, cartSnapshot)

        // Then
        assertTrue(res.isFailure)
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
        val exception = res.exceptionOrNull() as? DeliveriesConflictFoundException
        assertNotNull(exception)
        assertEquals("124549", exception?.deliveries?.conflict?.stockChanged?.firstOrNull())
    }

    @Test
    fun should_parse_unavailable_timeslots() = runTest {
        // given
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getNewTimeslotsId()),
                anyBoolean(),
            ),
        ).willReturn(true)

        given(checkoutTunnelApi.getDeliveries(any(), any())).willReturn(
            buildGson().fromJson(
                readStringContentFile("tunnelachat_deliveries_200.json"),
                CartDeliveryResponseJson::class.java,
            ),
        )

        // When
        val res = repository.getDeliveries(customerId, storeId, cartSnapshot)

        // Then
        assertTrue(res.isSuccess)

        val deliveryMethods = res.getOrNull()?.itmDeliveryMethods?.deliveryMethods
        val ts1 = deliveryMethods?.get(PICKUP)?.days?.firstOrNull()?.timeSlots?.firstOrNull()
        val ts2 = deliveryMethods?.get(DRIVE24)?.days?.firstOrNull()?.timeSlots?.firstOrNull()
        val ts3 = deliveryMethods?.get(SHIPPING)?.days?.firstOrNull()?.timeSlots?.firstOrNull()

        listOf(ts1, ts2, ts3).forEach { timeSlot ->
            assertNotNull(timeSlot)
            assertFalse(timeSlot!!.available)
        }
    }

    @Test
    fun should_parse_pickup_timeslots() = runTest {
        // given
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getNewTimeslotsId()),
                anyBoolean(),
            ),
        ).willReturn(true)

        given(checkoutTunnelApi.getDeliveries(any(), any())).willReturn(
            buildGson().fromJson(
                readStringContentFile("tunnelachat_deliveries_200.json"),
                CartDeliveryResponseJson::class.java,
            ),
        )

        // When
        val res = repository.getDeliveries(customerId, storeId, cartSnapshot)

        // Then
        assertTrue(res.isSuccess)

        res.getOrNull()?.itmDeliveryMethods?.deliveryMethods?.get(PICKUP)?.days
            ?.get(1)?.timeSlots?.firstOrNull().let { timeSlot ->
                assertNotNull(timeSlot)
                assertTrue(timeSlot!!.available)
                assertEquals(67797087, timeSlot.id)
                assertTrue(timeSlot.deliveryCosts.isEmpty())
                assertNull(timeSlot.minCosts)
                assertEquals(
                    ZonedDateTime.parse("2023-02-22T10:00:00+01:00[Europe/Paris]"),
                    timeSlot.start,
                )
                assertEquals(
                    ZonedDateTime.parse("2023-02-22T11:00:00+01:00[Europe/Paris]"),
                    timeSlot.end,
                )
            }
    }

    @Test
    fun should_parse_drive24_timeslots() = runTest {
        // given
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getNewTimeslotsId()),
                anyBoolean(),
            ),
        ).willReturn(true)

        given(checkoutTunnelApi.getDeliveries(any(), any())).willReturn(
            buildGson().fromJson(
                readStringContentFile("tunnelachat_deliveries_200.json"),
                CartDeliveryResponseJson::class.java,
            ),
        )

        // When
        val res = repository.getDeliveries(customerId, storeId, cartSnapshot)

        // Then
        assertTrue(res.isSuccess)
        res.getOrNull()?.itmDeliveryMethods?.deliveryMethods?.get(DRIVE24)?.days
            ?.get(4)?.timeSlots?.get(5).let { timeSlot ->
                assertNotNull(timeSlot)
                assertTrue(timeSlot!!.available)
                assertEquals(724414, timeSlot.id)
                assertEquals(1, timeSlot.deliveryCosts.size)
                assertEquals(
                    timeSlot.deliveryCosts.first(),
                    Deliveries.DeliveryCosts(
                        cost = 0.0,
                        volumeCost = 0.0,
                        housingCost = null,
                        totalCost = 0.0,
                    ),
                )
                assertNull(timeSlot.minCosts)
                assertEquals(
                    ZonedDateTime.parse("2023-02-25T19:30:00+01:00[Europe/Paris]"),
                    timeSlot.start,
                )
                assertEquals(
                    ZonedDateTime.parse("2023-02-25T23:00:00+01:00[Europe/Paris]"),
                    timeSlot.end,
                )
            }
    }

    @Test
    fun should_parse_shipping_timeslots_offered() = runTest {
        // given
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getNewTimeslotsId()),
                anyBoolean(),
            ),
        ).willReturn(true)

        given(checkoutTunnelApi.getDeliveries(any(), any())).willReturn(
            buildGson().fromJson(
                readStringContentFile("tunnelachat_deliveries_200.json"),
                CartDeliveryResponseJson::class.java,
            ),
        )

        // When
        val res = repository.getDeliveries(customerId, storeId, cartSnapshot)

        // Then
        assertTrue(res.isSuccess)
        res.getOrNull()?.itmDeliveryMethods?.deliveryMethods?.get(SHIPPING)?.days
            ?.get(1)?.timeSlots?.firstOrNull().let { timeSlot ->
                assertNotNull(timeSlot)
                assertTrue(timeSlot!!.available)
                assertEquals(68049775, timeSlot.id)
                assertTrue(timeSlot.deliveryCosts.isEmpty()) // First delivery
                assertNull(timeSlot.minCosts)
                assertEquals(
                    ZonedDateTime.parse("2023-02-22T08:00:00+01:00[Europe/Paris]"),
                    timeSlot.start,
                )
                assertEquals(
                    ZonedDateTime.parse("2023-02-22T10:00:00+01:00[Europe/Paris]"),
                    timeSlot.end,
                )
            }
    }

    @Test
    fun should_parse_shipping_timeslots_itm_costs() = runTest {
        // given
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getNewTimeslotsId()),
                anyBoolean(),
            ),
        ).willReturn(true)

        given(checkoutTunnelApi.getDeliveries(any(), any())).willReturn(
            buildGson().fromJson(
                readStringContentFile("tunnelachat_deliveries_200_shipping.json"),
                CartDeliveryResponseJson::class.java,
            ),
        )

        // When
        val res = repository.getDeliveries(customerId, storeId, cartSnapshot)

        // Then
        assertTrue(res.isSuccess)
        res.getOrNull()?.itmDeliveryMethods?.deliveryMethods?.get(SHIPPING)?.days
            ?.get(1)?.timeSlots?.firstOrNull().let { timeSlot ->
                assertNotNull(timeSlot)
                assertTrue(timeSlot!!.available)
                assertEquals(68192564, timeSlot.id)
                assertEquals(1, timeSlot.deliveryCosts.size)
                assertEquals(
                    listOf(
                        Deliveries.DeliveryCosts(
                            cost = 9.9,
                            housingCost = 1.0,
                            volumeCost = 9.0,
                            totalCost = 19.9,
                        ),
                    ),
                    timeSlot.deliveryCosts,
                )
                assertNull(timeSlot.minCosts)
                assertEquals(
                    ZonedDateTime.parse("2023-02-22T09:00:00+01:00[Europe/Paris]"),
                    timeSlot.start,
                )
                assertEquals(
                    ZonedDateTime.parse("2023-02-22T11:00:00+01:00[Europe/Paris]"),
                    timeSlot.end,
                )
            }
    }

    @Test
    fun should_parse_itm_items() = runTest {
        // given
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getNewTimeslotsId()),
                anyBoolean(),
            ),
        ).willReturn(true)

        given(checkoutTunnelApi.getDeliveries(any(), any())).willReturn(
            buildGson().fromJson(
                readStringContentFile("tunnelachat_deliveries_200.json"),
                CartDeliveryResponseJson::class.java,
            ),
        )

        // When
        val res = repository.getDeliveries(customerId, storeId, cartSnapshot)

        // Then
        assertTrue(res.isSuccess)

        val itmCart = res.getOrNull()?.itmDeliveryMethods?.cart
        assertNotNull(itmCart)
        with(itmCart!!) {
            assertEquals(58.70, itmCart.amount, 0.001)
            assertEquals(1, numberItems)
            assertEquals(1, items.size)
            assertEquals("30685", items.first().product.itemId)
        }
    }

    @Test
    fun should_parse_mkp_items() = runTest {
        // given
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getNewTimeslotsId()),
                anyBoolean(),
            ),
        ).willReturn(true)

        given(checkoutTunnelApi.getDeliveries(any(), any())).willReturn(
            buildGson().fromJson(
                readStringContentFile("tunnelachat_deliveries_mkp_200.json"),
                CartDeliveryResponseJson::class.java,
            ),
        )

        // When
        val res = repository.getDeliveries(customerId, storeId, cartSnapshot)

        // Then
        assertTrue(res.isSuccess)

        val mkpCart = res.getOrNull()?.mkpDeliveries?.firstOrNull()?.cart
        assertNotNull(mkpCart)
        with(mkpCart!!) {
            assertEquals(40.0, mkpCart.amount, 0.001)
            assertEquals(1, numberItems)
            assertEquals(1, items.size)
            assertEquals("92387", items.first().product.itemId)
        }
    }
}
