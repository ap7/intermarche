package com.intermarche.moninter.domain.checkout

import android.content.SharedPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.GeolocationRepository
import com.intermarche.moninter.domain.account.address.UserAddressesRepository
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.checkout.deliveries.Deliveries
import com.intermarche.moninter.domain.checkout.deliveries.deliveriesFixtures
import com.intermarche.moninter.domain.checkout.deliveries.deliveryMethodFixture
import com.intermarche.moninter.domain.checkout.deliveries.minAmountFixture
import com.intermarche.moninter.domain.checkout.deliveries.setDeliveryMethodFixture
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import io.reactivex.Single
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class GetDeliveryUseCaseTest {

    @Mock lateinit var deliveriesRepository: DeliveriesRepository
    @Mock lateinit var userStoresManager: UserStoresManager
    @Mock lateinit var onlinePreferences: OnlinePreferences
    @Mock lateinit var shoppingCartRepository: ShoppingCartRepository
    @Mock lateinit var userAddressRepository: UserAddressesRepository
    @Mock lateinit var userLocalStoreRepository: UserLocalStoreRepository
    @Mock lateinit var geolocationRepository: GeolocationRepository
    @Mock lateinit var shoppingCart: ShoppingCart

    @Mock lateinit var sharedPreferences: SharedPreferences

    lateinit var useCase: GetDeliveriesUseCase

    @Before
    fun setUp() {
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
            shoppingCart
        )

        given(onlinePreferences.getAuthProfile())
            .willReturn(com.intermarche.moninter.domain.account.Data.authProfile)
        given(onlinePreferences.getAccount())
            .willReturn(com.intermarche.moninter.domain.account.Data.partAccount)
        given(userStoresManager.getStoreOrError())
            .willReturn(Single.just(com.intermarche.moninter.domain.store.Data.store))
    }

    private suspend fun testMinDeliveryValidation(
        minDeliveryAmount: Double,
        productPrice: Double
    ): Result<Deliveries> {
        given(shoppingCartRepository.getCartsSnapshot()).willReturn(
            com.intermarche.moninter.domain.cart.Data.cartSnapshot
        )
        given(deliveriesRepository.getDeliveries(any(), any(), any()))
            .willReturn(
                Result.success(
                    deliveriesFixtures.setDeliveryMethodFixture(
                        deliveryMethodFixture.minAmountFixture(minDeliveryAmount)
                    )
                )
            )
        given(shoppingCart.totalPriceItm).willReturn(productPrice)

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
            res.getOrNull()?.itmDeliveryMethods?.deliveryMethods?.values?.firstOrNull()?.minAmount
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
            res.getOrNull()?.itmDeliveryMethods?.deliveryMethods?.values?.firstOrNull()?.minAmount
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
            0.001
        )
    }

    @Test
    fun should_throw_no_delivery_options() = runTest {
        // Given
        given(shoppingCartRepository.getCartsSnapshot()).willReturn(
            com.intermarche.moninter.domain.cart.Data.cartSnapshot
        )
        given(deliveriesRepository.getDeliveries(any(), any(), any()))
            .willReturn(
                Result.success(
                    deliveriesFixtures.copy(
                        itmDeliveryMethods = deliveriesFixtures
                            .itmDeliveryMethods?.copy(deliveryMethods = mapOf())
                    )
                )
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
}
