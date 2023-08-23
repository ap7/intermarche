package com.intermarche.moninter.data.network.cart

import com.intermarche.moninter.data.network.cart.newcart.Data
import com.intermarche.moninter.data.network.cart.newcart.EventJson
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartRequestJson
import com.intermarche.moninter.data.utils.readStringContentFile
import com.intermarche.moninter.domain.cart.CartEvent
import com.intermarche.moninter.domain.cart.CartEventType
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.cart.ServerCartsRepository
import com.intermarche.moninter.domain.cart.UnknownCartIdException
import com.intermarche.moninter.domain.tools.analytics.partner.OriginType
import com.intermarche.moninter.domain.tools.analytics.partner.PartnerTrackingContextCollector
import com.intermarche.moninter.domain.utils.buildGson
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.kapture
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.ZonedDateTime
import retrofit2.HttpException
import retrofit2.Response

@RunWith(MockitoJUnitRunner::class)
class ServerCartsRepositoryImplTest {
    private val testDispatcher = UnconfinedTestDispatcher()

    @get:Rule
    val coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    @Mock
    lateinit var api: CartApi
    val gson = buildGson()

    @Mock
    private lateinit var trackingProvider: PartnerTrackingContextCollector

    lateinit var repository: ServerCartsRepository

    private var customerId = "rcId"
    private var storeId = "storeId"

    @Before
    fun setup() {
        repository = ServerCartsRepositoryImpl(api, gson, testDispatcher, trackingProvider)
    }

    @After
    fun tearDown() {
        Mockito.verifyNoMoreInteractions(trackingProvider)
    }

    @Test
    fun should_get_carts_call_api() = runTest {
        given(
            api.synchronizeCarts(
                storeId = eq(storeId),
                actions = eq(emptyList()),
                synchronizeCartRequestJson = any(),
                rcId = eq(customerId),
                anonymousCartId = any(),
                isActiveAnonymousPersistence = any(),
            ),
        ).willReturn(Data().json.responseCart1)

        // When

        val res = repository.getCarts(
            storeId = storeId,
            rcId = customerId,
            anonymousCartId = null,
            cartSnapshot = null,
        )

        // Then
        assertTrue(res.isSuccess)
    }

    @Test
    fun should_send_valuations_actions() = runTest {
        // Given
        given(
            api.synchronizeCarts(
                storeId = eq(storeId),
                actions = eq(listOf("VALUATION", "ANIMATIONS")),
                synchronizeCartRequestJson = any(),
                rcId = eq(customerId),
                anonymousCartId = any(),
                isActiveAnonymousPersistence = any(),
            ),
        ).willReturn(Data().json.responseCart1)

        // When
        val res = repository.synchronizeCarts(
            storeId = storeId,
            rcId = customerId,
            anonymousCartId = null,
            valuationNeeded = true,
            events = emptyList(),
            cartSnapshot = null,
        )

        // Then
        assertTrue(res.isSuccess)
    }

    @Test
    fun should_send_not_valuations_actions() = runTest {
        given(
            api.synchronizeCarts(
                storeId = eq(storeId),
                actions = eq(emptyList()),
                synchronizeCartRequestJson = any(),
                rcId = eq(customerId),
                anonymousCartId = any(),
                isActiveAnonymousPersistence = any(),
            ),
        ).willReturn(Data().json.responseCart1)

        // When

        val res = repository.synchronizeCarts(
            storeId = storeId,
            rcId = customerId,
            anonymousCartId = null,
            valuationNeeded = false,
            events = emptyList(),
            cartSnapshot = null,
        )

        // Then
        assertTrue(res.isSuccess)
    }

    val lastQuantity: Int? = null
    val cartEvent = CartEvent(
        id = 0,
        productId = "",
        productPrivateData = null,
        quantityDiff = 1,
        needsValorization = false,
        acceptsSubstitution = false,
        date = ZonedDateTime.now(),
        type = CartEventType.QUANTITY,
        comment = "",
    )

    @Test
    fun should_send_events() = runTest {
        val date = ZonedDateTime.parse("2022-10-18T17:10:54+02:00")
        val event = cartEvent.copy(
            quantityDiff = 1,
            needsValorization = false,
            acceptsSubstitution = false,
            catalog = CatalogType.PDV,
            itemId = "443",
            date = date,
            lastQuantity = 0,
        )
        val eventJson = EventJson.QuantityEventJson(
            catalog = CatalogType.PDV,
            itemId = "443",
            itemParentId = null,
            modificationDate = date,
            quantityDiff = 1,
            lastQuantity = 0,
            trackingCode = null,
            sponsorshipTag = null,
        )

        val captor = ArgumentCaptor.forClass(SynchronizeCartRequestJson::class.java)

        // When

        // val res =
        repository.synchronizeCarts(
            storeId = storeId,
            rcId = customerId,
            anonymousCartId = null,
            valuationNeeded = false,
            events = listOf(event),
            cartSnapshot = null,
        )

        // Then
        verify(api).synchronizeCarts(
            storeId = eq(storeId),
            actions = eq(emptyList()),
            synchronizeCartRequestJson = captor.kapture(),
            rcId = eq(customerId),
            anonymousCartId = any(),
            isActiveAnonymousPersistence = any(),
        )

        assertEquals(eventJson, captor.value.events.first())
        verify(trackingProvider).generateTrackingData(originType = OriginType.AddToBasket)
        verify(trackingProvider).recycle()
    }

    @Test
    fun should_not_send_null_synchronizedcart() = runTest {
        // Given
        val captor = ArgumentCaptor.forClass(SynchronizeCartRequestJson::class.java)

        // / When
        repository.synchronizeCarts(
            storeId = storeId,
            rcId = customerId,
            anonymousCartId = null,
            valuationNeeded = false,
            events = emptyList(),
            cartSnapshot = null,
        )

        // Then
        verify(api).synchronizeCarts(
            storeId = eq(storeId),
            actions = eq(emptyList()),
            synchronizeCartRequestJson = captor.kapture(),
            rcId = eq(customerId),
            anonymousCartId = any(),
            isActiveAnonymousPersistence = any(),
        )

        assertNull(captor.value.lastSynchronizedCart)
    }

    @Test
    fun should_send_synchronizedcart() = runTest {
        // Given
        val synchronizedCart = com.intermarche.moninter.data.network.checkout.Data().cartSnapshot

        val captor = ArgumentCaptor.forClass(SynchronizeCartRequestJson::class.java)

        // / When
        repository.synchronizeCarts(
            storeId = storeId,
            rcId = customerId,
            anonymousCartId = null,
            valuationNeeded = false,
            events = emptyList(),
            cartSnapshot = synchronizedCart,
        )

        // Then
        verify(api).synchronizeCarts(
            storeId = eq(storeId),
            actions = eq(emptyList()),
            synchronizeCartRequestJson = captor.kapture(),
            rcId = eq(customerId),
            anonymousCartId = any(),
            isActiveAnonymousPersistence = any(),
        )

        assertEquals(175.0, captor.value.lastSynchronizedCart?.amount)
    }

    private suspend fun givenCartsResponse(mockResponsePath: String) {
        val rawJson = readStringContentFile(mockResponsePath)
        val modelJson = gson.fromJson(rawJson, SynchronizeCartResponseJson.ShoppingCartJson::class.java)

        given(api.synchronizeCarts(any(), any(), any(), any(), any(), any())).willReturn(modelJson)
    }

    @Test
    fun should_parse_unavailable() = runTest(testDispatcher) {
        // Given
        givenCartsResponse("shopping_cart_synchronize_response_2_invalids.json")

        // When
        val res = repository.synchronizeCarts(storeId, customerId, null, false, emptyList(), null)

        // Then
        assertTrue(res.isSuccess)
        assertEquals(listOf("12345"), res.getOrNull()?.conflict?.unavailableProducts)
    }

    @Test
    fun should_parse_advantages() = runTest(testDispatcher) {
        // Given
        givenCartsResponse("shopping_cart_synchronize_response_2_invalids.json")

        // When
        val res = repository.synchronizeCarts(storeId, customerId, null, false, emptyList(), null)

        // Then
        assertTrue(res.isSuccess)
        assertEquals(listOf("12345"), res.getOrNull()?.conflict?.invalidAdvantagesProducts)
    }

    @Test
    fun should_parse_nostocks() = runTest(testDispatcher) {
        // Given
        givenCartsResponse("shopping_cart_synchronize_response_2_invalids.json")

        // When
        val res = repository.synchronizeCarts(storeId, customerId, null, false, emptyList(), null)

        // Then
        assertTrue(res.isSuccess)
        assertEquals(listOf("12345"), res.getOrNull()?.conflict?.noStockProducts)
    }

    @Test
    fun should_parse_partial_stocks() = runTest(testDispatcher) {
        // Given
        givenCartsResponse("shopping_cart_synchronize_response_2_invalids.json")

        // When
        val res = repository.synchronizeCarts(storeId, customerId, null, false, emptyList(), null)

        // Then
        assertTrue(res.isSuccess)
        assertEquals(listOf("12345"), res.getOrNull()?.conflict?.stockChanged)
    }

    @Test
    fun should_return_UnknownCartIdException_on_code_error() = runTest {
        // Given
        val synchronizedCart = com.intermarche.moninter.data.network.checkout.Data().cartSnapshot

        given(api.synchronizeCarts(any(), any(), any(), any(), any(), any())).willThrow(
            HttpException(
                Response.error<SynchronizeCartResponseJson>(
                    404,
                    readStringContentFile(
                        "shopping_cart_synchronize_response_404_unknown_cart_id.json",
                    ).toResponseBody(),
                ),
            ),
        )

        // When
        val res = repository.synchronizeCarts(
            storeId = storeId,
            rcId = customerId,
            anonymousCartId = null,
            valuationNeeded = false,
            events = emptyList(),
            cartSnapshot = synchronizedCart,
        )

        // Then
        assert(res.exceptionOrNull() is UnknownCartIdException)
    }

    @Test
    fun should_get_return_UnknownCartIdException_on_code_error() = runTest {
        // Given
        given(api.synchronizeCarts(any(), any(), any(), any(), any(), any())).willThrow(
            HttpException(
                Response.error<SynchronizeCartResponseJson>(
                    404,
                    readStringContentFile(
                        "shopping_cart_synchronize_response_404_unknown_cart_id.json",
                    ).toResponseBody(),
                ),
            ),
        )

        // When
        val res = repository.getCarts(
            storeId = storeId,
            rcId = customerId,
            anonymousCartId = null,
            cartSnapshot = null,
        )

        // Then
        assert(res.exceptionOrNull() is UnknownCartIdException)
    }
}
