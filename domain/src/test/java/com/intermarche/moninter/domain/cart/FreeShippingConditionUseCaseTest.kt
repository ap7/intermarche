package com.intermarche.moninter.domain.cart

import android.content.SharedPreferences
import com.intermarche.moninter.domain.checkout.deliveries.costsFixtures
import com.intermarche.moninter.domain.checkout.deliveries.shippingMethodFixture
import com.intermarche.moninter.domain.checkout.deliveries.timeSlotFixture
import com.intermarche.moninter.domain.checkout.deliveries.timeSlotsFixtures
import com.intermarche.moninter.domain.remoteParams.RemoteParamsRepository
import com.intermarche.moninter.domain.store.Data
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
@OptIn(ExperimentalCoroutinesApi::class)
class FreeShippingConditionUseCaseTest {

    @Mock
    lateinit var shoppingCart: ShoppingCart

    @Mock
    lateinit var storeRepository: StoreRepository

    @Mock
    lateinit var storesManager: UserStoresManager

    @Mock
    lateinit var remoteParamsRepository: RemoteParamsRepository

    @Mock
    lateinit var sharedPreferences: SharedPreferences

    lateinit var useCase: FreeShippingConditionUseCase

    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    @Before
    fun setup() {
        FeatureFlippingLocal.init(sharedPreferences)

        useCase = FreeShippingConditionUseCase(
            shoppingCart, storeRepository, storesManager, remoteParamsRepository
        )
    }

    @Test
    fun should_return_amount_when_remaining_below_30() = runTest {
        // Given
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(Data.store)
            )
        )
        given(storeRepository.getNextTimeSlot(eq(Data.store.id))).willReturn(
            Result.success(
                listOf(
                    Data.timeSlot.copy(
                        accessMode = Store.AccessMode.SHIPPING,
                        freeDeliveryThresholdAmount = 50.0
                    )
                )
            )
        )
        given(shoppingCart.totalPriceItm).willReturn(32.0)
        given(shoppingCart.isItmSellerPresent()).willReturn(true)

        // When
        val res = useCase.getAmountRemainingForFreeShipping()

        // Then
        assertEquals(18.0, res ?: 0.0, 0.01)
    }

    @Test
    fun should_not_return_when_itm_cart_empty() = runTest {
        given(shoppingCart.isItmSellerPresent()).willReturn(false)

        // When
        val res = useCase.getAmountRemainingForFreeShipping()

        // Then
        assertNull(res)
    }

    @Test
    fun should_not_return_amount_when_remaining_above_30() = runTest {
        // Given
        given(shoppingCart.isItmSellerPresent()).willReturn(true)
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(Data.store)
            )
        )
        given(storeRepository.getNextTimeSlot(eq(Data.store.id))).willReturn(
            Result.success(
                listOf(
                    Data.timeSlot.copy(
                        accessMode = Store.AccessMode.SHIPPING,
                        freeDeliveryThresholdAmount = 50.0
                    )
                )
            )
        )
        given(shoppingCart.totalPriceItm).willReturn(12.0)

        // When
        val res = useCase.getAmountRemainingForFreeShipping()

        // Then
        assertNull(res)
    }

    @Test
    fun should_not_return_amount_when_above_threshold() = runTest {
        // Given
        given(shoppingCart.isItmSellerPresent()).willReturn(true)
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(Data.store)
            )
        )
        given(storeRepository.getNextTimeSlot(eq(Data.store.id))).willReturn(
            Result.success(
                listOf(
                    Data.timeSlot.copy(
                        accessMode = Store.AccessMode.SHIPPING,
                        freeDeliveryThresholdAmount = 50.0
                    )
                )
            )
        )
        given(shoppingCart.totalPriceItm).willReturn(62.0)

        // When
        val res = useCase.getAmountRemainingForFreeShipping()

        // Then
        assertNull(res)
    }

    @Test
    fun should_not_return_amount_when_no_threshold() = runTest {
        // Given
        given(shoppingCart.isItmSellerPresent()).willReturn(true)
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(Data.store)
            )
        )
        given(storeRepository.getNextTimeSlot(eq(Data.store.id))).willReturn(
            Result.success(
                listOf(
                    Data.timeSlot.copy(
                        accessMode = Store.AccessMode.SHIPPING,
                        freeDeliveryThresholdAmount = null
                    )
                )
            )
        )

        // When
        val res = useCase.getAmountRemainingForFreeShipping()

        // Then
        assertNull(res)
    }

    @Test
    fun should_show_offered_when_first_delivery_and_threshold() = runTest {
        // Given
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(Data.store)
            )
        )
        given(storeRepository.getNextTimeSlot(eq(Data.store.id))).willReturn(
            Result.success(
                listOf(
                    Data.timeSlot.copy(
                        accessMode = Store.AccessMode.SHIPPING,
                        freeDeliveryThresholdAmount = 50.0,
                        firstOrderFreeDelivery = true
                    )
                )
            )
        )
        given(shoppingCart.totalPriceItm).willReturn(62.0)

        // When
        val res = useCase.isShippingOffered()

        // Then
        assertTrue(res)
    }

    @Test
    fun should_not_show_offered_when_first_delivery_but_below_threshold() = runTest {
        // Given
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(Data.store)
            )
        )
        given(storeRepository.getNextTimeSlot(eq(Data.store.id))).willReturn(
            Result.success(
                listOf(
                    Data.timeSlot.copy(
                        accessMode = Store.AccessMode.SHIPPING,
                        freeDeliveryThresholdAmount = 50.0,
                        firstOrderFreeDelivery = true
                    )
                )
            )
        )
        given(shoppingCart.totalPriceItm).willReturn(32.0)

        // When
        val res = useCase.isShippingOffered()

        // Then
        assertFalse(res)
    }

    @Test
    fun should_not_show_offered_when_not_first_delivery() = runTest {
        // Given
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(Data.store)
            )
        )
        given(storeRepository.getNextTimeSlot(eq(Data.store.id))).willReturn(
            Result.success(
                listOf(
                    Data.timeSlot.copy(
                        accessMode = Store.AccessMode.SHIPPING,
                        freeDeliveryThresholdAmount = 50.0,
                        firstOrderFreeDelivery = false
                    )
                )
            )
        )

        // When
        val res = useCase.isShippingOffered()

        // Then
        assertFalse(res)
    }

    @Test
    fun should_use_remote_param_for_threshold() = runTest {
        // Given
        given(remoteParamsRepository.getCartFreeDeliveryThresholdDiff()).willReturn(45.0)
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(Data.store)
            )
        )
        given(storeRepository.getNextTimeSlot(eq(Data.store.id))).willReturn(
            Result.success(
                listOf(
                    Data.timeSlot.copy(
                        accessMode = Store.AccessMode.SHIPPING,
                        freeDeliveryThresholdAmount = 50.0
                    )
                )
            )
        )
        given(shoppingCart.totalPriceItm).willReturn(7.0)
        given(shoppingCart.isItmSellerPresent()).willReturn(true)

        // When
        val res = useCase.getAmountRemainingForFreeShipping()

        // Then
        assertEquals(43.0, res ?: 0.0, 0.01)
    }

    @Test
    fun should_set_threshold_0_when_no_cost() = runTest {
        val deliveryMethod = shippingMethodFixture.timeSlotsFixtures(
            listOf(timeSlotFixture.costsFixtures(totalCost = 0.0))
        )

        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getNewTimeslotsId()), any()))
            .willReturn(true)
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(Data.store)
            )
        )
        given(storeRepository.getNextTimeSlot(eq(Data.store.id))).willReturn(
            Result.success(
                listOf(
                    Data.timeSlot.copy(
                        accessMode = Store.AccessMode.SHIPPING,
                        freeDeliveryThresholdAmount = null
                    )
                )
            )
        )

        // When
        val res = useCase.getThresholdForFreeShipping(deliveryMethod)

        // Then
        assertNotNull(res)
        res?.let {
            assertEquals(0.0, res.threshold, 0.01)
            assertTrue(res.isAboveThreshold)
            assertFalse(res.showRemainingAmount)
        }
    }

    @Test
    fun should_return_showRemaining_when_near() = runTest {
        val deliveryMethod: DeliveryMethod = mock()

        // Given
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(Data.store)
            )
        )
        given(storeRepository.getNextTimeSlot(eq(Data.store.id))).willReturn(
            Result.success(
                listOf(
                    Data.timeSlot.copy(
                        accessMode = Store.AccessMode.SHIPPING,
                        freeDeliveryThresholdAmount = 50.0
                    )
                )
            )
        )
        given(shoppingCart.totalPriceItm).willReturn(7.0)

        given(remoteParamsRepository.getCartFreeDeliveryThresholdDiff()).willReturn(45.0)

        // When
        val res = useCase.getThresholdForFreeShipping(deliveryMethod)

        // Then
        assertNotNull(res)
        res?.let {
            assertEquals(50.0, res.threshold, 0.01)
            assertFalse(res.isAboveThreshold)
            assertTrue(res.showRemainingAmount)
        }
    }

    @Test
    fun should_return_null_when_no_threshold() = runTest {
        val deliveryMethod = shippingMethodFixture.timeSlotsFixtures(
            listOf(timeSlotFixture.costsFixtures(totalCost = 3.0))
        )

        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getNewTimeslotsId()), any()))
            .willReturn(true)
        // Given
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(Data.store)
            )
        )
        given(storeRepository.getNextTimeSlot(eq(Data.store.id))).willReturn(
            Result.success(
                listOf(
                    Data.timeSlot.copy(
                        accessMode = Store.AccessMode.SHIPPING,
                        freeDeliveryThresholdAmount = null
                    )
                )
            )
        )

        // When
        val res = useCase.getThresholdForFreeShipping(deliveryMethod)

        // Then
        assertNull(res)
    }

    @Test
    fun should_flags_false_when_far_from_threshold() = runTest {
        val deliveryMethod: DeliveryMethod = mock()

        // Given
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(Data.store)
            )
        )
        given(storeRepository.getNextTimeSlot(eq(Data.store.id))).willReturn(
            Result.success(
                listOf(
                    Data.timeSlot.copy(
                        accessMode = Store.AccessMode.SHIPPING,
                        freeDeliveryThresholdAmount = 50.0
                    )
                )
            )
        )
        given(shoppingCart.totalPriceItm).willReturn(7.0)

        given(remoteParamsRepository.getCartFreeDeliveryThresholdDiff()).willReturn(5.0)

        // When
        val res = useCase.getThresholdForFreeShipping(deliveryMethod)

        // Then
        assertNotNull(res)
        res?.let {
            assertEquals(50.0, res.threshold, 0.01)
            assertFalse(res.isAboveThreshold)
            assertFalse(res.showRemainingAmount)
        }
    }
}
