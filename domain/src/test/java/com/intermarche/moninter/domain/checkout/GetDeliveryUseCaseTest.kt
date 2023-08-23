package com.intermarche.moninter.domain.checkout

import android.content.SharedPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.GeolocationRepository
import com.intermarche.moninter.domain.account.accountFixture
import com.intermarche.moninter.domain.account.address.UserAddresses
import com.intermarche.moninter.domain.account.address.UserAddressesRepository
import com.intermarche.moninter.domain.account.address.addressAutoCompleteFixture
import com.intermarche.moninter.domain.account.address.fixtureInvalid
import com.intermarche.moninter.domain.account.address.userAddressFixture
import com.intermarche.moninter.domain.account.address.userAddressesFixture
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.cart.cartSnapshotFixture
import com.intermarche.moninter.domain.cart.itemFixture
import com.intermarche.moninter.domain.cart.itmCartFixture
import com.intermarche.moninter.domain.cart.productFixture
import com.intermarche.moninter.domain.checkout.deliveries.Deliveries
import com.intermarche.moninter.domain.checkout.deliveries.DeliveriesConflictFoundException
import com.intermarche.moninter.domain.checkout.deliveries.deliveriesFixtures
import com.intermarche.moninter.domain.checkout.deliveries.deliveryMethodFixture
import com.intermarche.moninter.domain.checkout.deliveries.deliveryTypeFixture
import com.intermarche.moninter.domain.checkout.deliveries.minAmountFixture
import com.intermarche.moninter.domain.checkout.deliveries.setConflictFixture
import com.intermarche.moninter.domain.checkout.deliveries.setDeliveryMethodFixture
import com.intermarche.moninter.domain.checkout.deliveries.setItmAmountFixture
import com.intermarche.moninter.domain.checkout.deliveries.setItmCartFixture
import com.intermarche.moninter.domain.checkout.deliveries.shippingMethodFixture
import com.intermarche.moninter.domain.checkout.deliveries.timeSlotFixture
import com.intermarche.moninter.domain.checkout.deliveries.timeSlotsFixtures
import com.intermarche.moninter.domain.checkout.deliveries.unavailableFixture
import com.intermarche.moninter.domain.product.productFixture
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryType
import com.intermarche.moninter.domain.store.storeFixture
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import io.reactivex.Single
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class GetDeliveryUseCaseTest {

    @Mock
    lateinit var deliveriesRepository: DeliveriesRepository

    @Mock
    lateinit var userStoresManager: UserStoresManager

    @Mock
    lateinit var onlinePreferences: OnlinePreferences

    @Mock
    lateinit var shoppingCartRepository: ShoppingCartRepository

    @Mock
    lateinit var userAddressRepository: UserAddressesRepository

    @Mock
    lateinit var userLocalStoreRepository: UserLocalStoreRepository

    @Mock
    lateinit var geolocationRepository: GeolocationRepository

    @Mock
    lateinit var sharedPreferences: SharedPreferences

    lateinit var useCase: GetDeliveriesUseCase

    @Before
    fun setUp() {
        runBlocking {
            ItmSchedulers.initForTests()
            FeatureFlippingLocal.init(sharedPreferences)
            useCase = GetDeliveriesUseCase(
                deliveriesRepository,
                userStoresManager,
                onlinePreferences,
                shoppingCartRepository,
                userAddressRepository,
                userLocalStoreRepository,
                geolocationRepository,
            )

            given(onlinePreferences.getAuthProfile())
                .willReturn(com.intermarche.moninter.domain.account.Data.authProfile)
            given(onlinePreferences.getAccount())
                .willReturn(accountFixture)
            given(userStoresManager.getStoreOrError())
                .willReturn(Single.just(storeFixture))
            given(shoppingCartRepository.getCartsSnapshot()).willReturn(
                cartSnapshotFixture,
            )
        }
    }

    private suspend fun testMinDeliveryValidation(
        minDeliveryAmount: Double,
        productPrice: Double,
    ): Result<Deliveries> {
        given(deliveriesRepository.getDeliveries(any(), any(), any()))
            .willReturn(
                Result.success(
                    deliveriesFixtures.setDeliveryMethodFixture(
                        deliveryMethodFixture.minAmountFixture(minDeliveryAmount),
                    ).setItmAmountFixture(productPrice),
                ),
            )

        // when
        return useCase.getDeliveries() // sub
    }

    @Test
    fun should_succeed_in_cart_validation() = runTest {
        // Given
        val minDeliveryAmount = 40.0
        val productPrice = 41.0

        // when
        val res = testMinDeliveryValidation(minDeliveryAmount, productPrice)

        // then
        assertTrue(res.isSuccess)
        assertEquals(
            minDeliveryAmount,
            res.getOrNull()?.itmDeliveryMethods?.deliveryMethods?.values?.firstOrNull()?.minAmount,
        )
    }

    @Test
    fun should_succeed_in_cart_validation_when_min_delivery_is_0() = runTest {
        // given
        val minDeliveryAmount = 0.0
        val productPrice = 25.0

        // When
        val res = testMinDeliveryValidation(minDeliveryAmount, productPrice)

        // Then
        assertTrue(res.isSuccess)
        assertEquals(
            minDeliveryAmount,
            res.getOrNull()?.itmDeliveryMethods?.deliveryMethods?.values?.firstOrNull()?.minAmount,
        )
    }

    @Test
    fun should_throw_minimum_order_amount_not_reached() = runTest {
        // Given
        val minDeliveryAmount = 40.0
        val productPrice = 39.9
        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getNewTimeslotsId()), any()))
            .willReturn(false)

        // When
        val res = testMinDeliveryValidation(minDeliveryAmount, productPrice)

        // then
        assertTrue(res.isFailure)
        assertTrue(res.exceptionOrNull() is MinimumOrderAmountNotReachedException)
        assertEquals(
            minDeliveryAmount,
            (res.exceptionOrNull() as MinimumOrderAmountNotReachedException).minDeliveryAmount,
            0.001,
        )
    }

    @Test
    fun should_throw_no_delivery_options() = runTest {
        // Given
        given(shoppingCartRepository.getCartsSnapshot()).willReturn(
            com.intermarche.moninter.domain.cart.Data.cartSnapshot,
        )
        given(deliveriesRepository.getDeliveries(any(), any(), any()))
            .willReturn(
                Result.success(
                    deliveriesFixtures.copy(
                        itmDeliveryMethods = deliveriesFixtures
                            .itmDeliveryMethods?.copy(deliveryMethods = mapOf()),
                    ),
                ),
            )

        // When
        val res = useCase.getDeliveries()

        // Then
        assertTrue(res.isFailure)
        assertTrue(res.exceptionOrNull() is NoDeliveryOptionsException)
    }

    @Test
    fun should_throw_user_not_connected() = runTest {
        // Given
        given(onlinePreferences.getAuthProfile()).willReturn(null)

        // When
        val res = useCase.getDeliveries()

        // Then
        assertTrue(res.isFailure)
        assertTrue(res.exceptionOrNull() is UserNotConnectedException)
    }

    @Test
    fun should_throw_account_minimal() = runTest {
        // Given
        given(onlinePreferences.getAccount())
            .willReturn(null)

        // When
        val res = useCase.getDeliveries()

        // Then
        assertTrue(res.isFailure)
        assertTrue(res.exceptionOrNull() is AccountIncompleteException)
    }

    @Test
    fun should_set_minamount_error() = runTest {
        // Given
        val minAmount1 = 30.0
        val minAmount2 = 60.0
        val amount = 32.0
        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getNewTimeslotsId()), any()))
            .willReturn(true)

        given(deliveriesRepository.getDeliveries(any(), any(), any())).willReturn(
            Result.success(
                deliveriesFixtures.setItmAmountFixture(amount)
                    .setDeliveryMethodFixture(
                        deliveryMethodFixture
                            .deliveryTypeFixture(DeliveryType.DRIVE)
                            .minAmountFixture(minAmount1),
                    )
                    .setDeliveryMethodFixture(
                        shippingMethodFixture
                            .minAmountFixture(minAmount2),
                    ),
            ),
        )

        // When
        val res = useCase.getDeliveries()

        // then
        assertTrue(res.isSuccess)
        assertNull(
            res.getOrNull()?.itmDeliveryMethods?.deliveryMethods
                ?.get(Store.AccessMode.DRIVE)?.error,
        )

        val error = (
            res.getOrNull()?.itmDeliveryMethods?.deliveryMethods
                ?.get(Store.AccessMode.SHIPPING)?.error as? DeliveryMethod.Error.MinimumOrderAmount
            )

        assertNotNull(error)
        error?.let {
            assertEquals(amount, it.amount, 0.01)
            assertEquals(minAmount2, it.minimumOrderAmount, 0.01)
        }
    }

    @Test
    fun should_set_delivery_unavailable_error() = runTest {
        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getNewTimeslotsId()), any()))
            .willReturn(true)

        given(deliveriesRepository.getDeliveries(any(), any(), any())).willReturn(
            Result.success(
                deliveriesFixtures.setDeliveryMethodFixture(
                    deliveryMethodFixture
                        .deliveryTypeFixture(DeliveryType.DRIVE),
                )
                    .setDeliveryMethodFixture(
                        shippingMethodFixture
                            .copy(serviceStatus = DeliveryMethod.ServiceStatus.TEMPORARILY_UNAVAILABLE),
                    ),
            ),
        )

        // When
        val res = useCase.getDeliveries()

        // then
        assertTrue(res.isSuccess)
        assertNull(
            res.getOrNull()?.itmDeliveryMethods?.deliveryMethods
                ?.get(Store.AccessMode.DRIVE)?.error,
        )

        assertNotNull(
            res.getOrNull()?.itmDeliveryMethods?.deliveryMethods
                ?.get(Store.AccessMode.SHIPPING)?.error as? DeliveryMethod.Error.Unavailable,
        )
    }

    @Test
    fun should_set_delivery_full_error() = runTest {
        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getNewTimeslotsId()), any()))
            .willReturn(true)

        given(deliveriesRepository.getDeliveries(any(), any(), any())).willReturn(
            Result.success(
                deliveriesFixtures.setDeliveryMethodFixture(
                    deliveryMethodFixture
                        .deliveryTypeFixture(DeliveryType.DRIVE),
                )
                    .setDeliveryMethodFixture(
                        shippingMethodFixture.timeSlotsFixtures(
                            listOf(
                                timeSlotFixture.unavailableFixture(),
                            ),
                        ),
                    ),
            ),
        )

        // When
        val res = useCase.getDeliveries()

        // then
        assertTrue(res.isSuccess)
        assertNull(
            res.getOrNull()?.itmDeliveryMethods?.deliveryMethods
                ?.get(Store.AccessMode.DRIVE)?.error,
        )

        assertNotNull(
            res.getOrNull()?.itmDeliveryMethods?.deliveryMethods
                ?.get(Store.AccessMode.SHIPPING)?.error as? DeliveryMethod.Error.Full,
        )
    }

    @Test
    fun should_set_delivery_mode_pickup_address() = runTest {
        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getNewTimeslotsId()), any()))
            .willReturn(true)

        given(userLocalStoreRepository.getLocalStore()).willReturn(storeFixture)
        given(deliveriesRepository.getDeliveries(any(), any(), any())).willReturn(
            Result.success(
                deliveriesFixtures.setDeliveryMethodFixture(
                    deliveryMethodFixture.deliveryTypeFixture(DeliveryType.DRIVE),
                ),
            ),
        )

        // When
        val res = useCase.getDeliveries()

        // then
        assertTrue(res.isSuccess)
        val pickupAddress = res.getOrNull()?.itmDeliveryMethods?.deliveryMethods
            ?.get(Store.AccessMode.DRIVE)?.pickupAddress

        assertNotNull(pickupAddress)
        assertEquals(storeFixture.address, pickupAddress)
    }

    @Test
    fun should_set_delivery_mode_shipping_address() = runTest {
        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getNewTimeslotsId()), any()))
            .willReturn(true)

        given(userAddressRepository.getUserAddresses(eq(true))).willReturn(
            Single.just(userAddressesFixture),
        )

        given(deliveriesRepository.getDeliveries(any(), any(), any())).willReturn(
            Result.success(
                deliveriesFixtures.setDeliveryMethodFixture(shippingMethodFixture),
            ),
        )

        // When
        val res = useCase.getDeliveries()

        // then
        assertTrue(res.isSuccess)
        val shippingAddress = res.getOrNull()?.itmDeliveryMethods?.deliveryMethods
            ?.get(Store.AccessMode.SHIPPING)?.shippingAddress

        assertNotNull(shippingAddress)
        assertEquals(userAddressFixture, shippingAddress)
    }

    @Test
    fun should_set_delivery_mode_shipping_no_address() = runTest {
        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getNewTimeslotsId()), any()))
            .willReturn(true)

        given(userAddressRepository.getUserAddresses(eq(true))).willReturn(
            Single.just(UserAddresses(emptyList(), emptyList())),
        )

        given(deliveriesRepository.getDeliveries(any(), any(), any())).willReturn(
            Result.success(
                deliveriesFixtures.setDeliveryMethodFixture(shippingMethodFixture),
            ),
        )

        // When
        val res = useCase.getDeliveries()

        // then
        assertTrue(res.isSuccess)
        assertNull(
            res.getOrNull()?.itmDeliveryMethods?.deliveryMethods
                ?.get(Store.AccessMode.SHIPPING)?.shippingAddress,
        )
        assertNotNull(
            res.getOrNull()?.itmDeliveryMethods?.deliveryMethods
                ?.get(Store.AccessMode.SHIPPING)?.error as? DeliveryMethod.Error.NoShippingAddress,
        )
    }

    @Test
    fun should_set_delivery_mode_shipping_address_unavailable() = runTest {
        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getNewTimeslotsId()), any()))
            .willReturn(true)

        given(userAddressRepository.getUserAddresses(eq(true))).willReturn(
            Single.error(Exception()),
        )

        given(deliveriesRepository.getDeliveries(any(), any(), any())).willReturn(
            Result.success(
                deliveriesFixtures.setDeliveryMethodFixture(shippingMethodFixture),
            ),
        )

        // When
        val res = useCase.getDeliveries()

        // then
        assertTrue(res.isSuccess)
        assertNull(
            res.getOrNull()?.itmDeliveryMethods?.deliveryMethods
                ?.get(Store.AccessMode.SHIPPING)?.shippingAddress,
        )
        assertNotNull(
            res.getOrNull()?.itmDeliveryMethods?.deliveryMethods
                ?.get(Store.AccessMode.SHIPPING)?.error as? DeliveryMethod.Error.Unavailable,
        )
    }

    @Test
    fun should_set_delivery_mode_shipping_invalid_address() = runTest {
        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getNewTimeslotsId()), any()))
            .willReturn(true)

        given(userAddressRepository.getUserAddresses(eq(true))).willReturn(
            Single.just(UserAddresses(emptyList(), listOf(userAddressFixture.fixtureInvalid()))),
        )

        given(deliveriesRepository.getDeliveries(any(), any(), any())).willReturn(
            Result.success(
                deliveriesFixtures.setDeliveryMethodFixture(shippingMethodFixture),
            ),
        )

        given(geolocationRepository.addressAutoComplete(any(), any())).willReturn(
            Result.success(
                listOf(addressAutoCompleteFixture),
            ),
        )

        // When
        val res = useCase.getDeliveries()

        // then
        assertTrue(res.isSuccess)
        assertNotNull(
            res.getOrNull()?.itmDeliveryMethods?.deliveryMethods
                ?.get(Store.AccessMode.SHIPPING)?.shippingAddress,
        )
        val error = (
            res.getOrNull()?.itmDeliveryMethods?.deliveryMethods
                ?.get(Store.AccessMode.SHIPPING)?.error as? DeliveryMethod.Error.AddressNeedsRectification
            )

        assertNotNull(error)
        assertEquals(addressAutoCompleteFixture, error?.suggestions?.first())
    }

    @Test
    fun should_set_delivery_mode_shipping_not_served() = runTest {
        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getNewTimeslotsId()), any()))
            .willReturn(true)

        given(deliveriesRepository.getDeliveries(any(), any(), any())).willReturn(
            Result.success(
                deliveriesFixtures.setDeliveryMethodFixture(
                    shippingMethodFixture
                        .copy(serviceStatus = DeliveryMethod.ServiceStatus.IS_NOT_SERVED),
                ),
            ),
        )

        given(userAddressRepository.getUserAddresses(eq(true))).willReturn(
            Single.just(userAddressesFixture),
        )
        // When
        val res = useCase.getDeliveries()

        // then
        assertTrue(res.isSuccess)

        assertNotNull(
            res.getOrNull()?.itmDeliveryMethods?.deliveryMethods
                ?.get(Store.AccessMode.SHIPPING)?.error as? DeliveryMethod.Error.ShippingAddressNotServed,
        )

        val shippingAddress = res.getOrNull()?.itmDeliveryMethods?.deliveryMethods
            ?.get(Store.AccessMode.SHIPPING)?.shippingAddress

        assertNotNull(shippingAddress)
        assertEquals(userAddressFixture, shippingAddress)
    }

    @Test
    fun should_set_cumbersome_items() = runTest {
        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getNewTimeslotsId()), any()))
            .willReturn(true)

        val cumbersomeItems = listOf(
            itemFixture.productFixture(
                productFixture.copy(
                    isCumbersome = true,
                ),
            ),
        )

        given(deliveriesRepository.getDeliveries(any(), any(), any())).willReturn(
            Result.success(
                deliveriesFixtures.setDeliveryMethodFixture(
                    deliveryMethodFixture.deliveryTypeFixture(DeliveryType.DRIVE24),
                ).setItmCartFixture(itmCartFixture.copy(items = cumbersomeItems)),
            ),
        )

        // When
        val res = useCase.getDeliveries()

        // then
        assertTrue(res.isSuccess)
        val error = res.getOrNull()?.itmDeliveryMethods?.deliveryMethods
            ?.get(Store.AccessMode.DRIVE24)?.error as? DeliveryMethod.Error.CumbersomeProducts
        assertNotNull(error)
        assertEquals(cumbersomeItems, error?.items)
    }

    @Test
    fun should_set_address_on_unavailable_service_promo_error() = runTest {
        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getNewTimeslotsId()), any()))
            .willReturn(true)

        given(userAddressRepository.getUserAddresses(eq(true))).willReturn(
            Single.just(userAddressesFixture),
        )

        given(deliveriesRepository.getDeliveries(any(), any(), any())).willReturn(
            Result.failure(
                DeliveriesConflictFoundException(
                    deliveries = deliveriesFixtures.setDeliveryMethodFixture(shippingMethodFixture)
                        .setConflictFixture(CheckoutConflicts(servicePromoUnavailable = listOf("123"))),
                    errorBody = null,
                    throwable = Exception(),
                ),
            ),
        )

        // When
        val res = useCase.getDeliveries()

        // then
        assertTrue(res.isFailure)

        val shippingAddress = (res.exceptionOrNull() as? ServicePromoUnavailableException)
            ?.deliveries?.itmDeliveryMethods?.deliveryMethods
            ?.get(Store.AccessMode.SHIPPING)?.shippingAddress

        assertNotNull(shippingAddress)
        assertEquals(userAddressFixture, shippingAddress)
    }

    @Test
    fun should_set_address_on_invalid_advantage_error() = runTest {
        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getNewTimeslotsId()), any()))
            .willReturn(true)

        given(userAddressRepository.getUserAddresses(eq(true))).willReturn(
            Single.just(userAddressesFixture),
        )

        given(deliveriesRepository.getDeliveries(any(), any(), any())).willReturn(
            Result.failure(
                DeliveriesConflictFoundException(
                    deliveries = deliveriesFixtures.setDeliveryMethodFixture(shippingMethodFixture)
                        .setConflictFixture(CheckoutConflicts(invalidAdvantagesProducts = listOf("123"))),
                    errorBody = null,
                    throwable = Exception(),
                ),
            ),
        )

        // When
        val res = useCase.getDeliveries()

        // then
        assertTrue(res.isFailure)
        val shippingAddress = (res.exceptionOrNull() as? InvalidAdvantageException)
            ?.deliveries?.itmDeliveryMethods?.deliveryMethods
            ?.get(Store.AccessMode.SHIPPING)?.shippingAddress

        assertNotNull(shippingAddress)
        assertEquals(userAddressFixture, shippingAddress)
    }
}
