package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.remoteParams.RemoteParamsRepository
import com.intermarche.moninter.domain.store.Data
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

    lateinit var useCase: FreeShippingConditionUseCase

    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    @Before
    fun setup() {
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
        given(storeRepository.getNextTimeSlot(eq(Data.store.id), eq(false))).willReturn(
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
        given(storeRepository.getNextTimeSlot(eq(Data.store.id), eq(false))).willReturn(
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
        given(storeRepository.getNextTimeSlot(eq(Data.store.id), eq(false))).willReturn(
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
        given(storeRepository.getNextTimeSlot(eq(Data.store.id), eq(false))).willReturn(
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
        given(storeRepository.getNextTimeSlot(eq(Data.store.id), eq(false))).willReturn(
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
        given(storeRepository.getNextTimeSlot(eq(Data.store.id), eq(false))).willReturn(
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
        given(storeRepository.getNextTimeSlot(eq(Data.store.id), eq(false))).willReturn(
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
        given(storeRepository.getNextTimeSlot(eq(Data.store.id), eq(false))).willReturn(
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
        val deliveryMethod: DeliveryMethod = mock()
        given(deliveryMethod.locationFees).willReturn(0.0)
        given(deliveryMethod.volumeFees).willReturn(0.0)
        given(deliveryMethod.availableTimeslots()).willReturn(
            listOf(Data.availableSlot1.copy(fees = 0.0))
        )

        // When
        val res = useCase.getThresholdForFreeShipping(deliveryMethod)

        // Then
        assertEquals(0.0, res)
    }

    @Test
    fun should_return_threshold_when_near() = runTest {
        val deliveryMethod: DeliveryMethod = mock()
        given(deliveryMethod.locationFees).willReturn(1.0)

        // Given
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(Data.store)
            )
        )
        given(storeRepository.getNextTimeSlot(eq(Data.store.id), eq(false))).willReturn(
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
        assertEquals(50.0, res)
    }

    @Test
    fun should_return_null_when_no_threshold() = runTest {
        val deliveryMethod: DeliveryMethod = mock()
        given(deliveryMethod.locationFees).willReturn(1.0)

        // Given
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(Data.store)
            )
        )
        given(storeRepository.getNextTimeSlot(eq(Data.store.id), eq(false))).willReturn(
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
    fun should_return_null_when_far_from_threshold() = runTest {
        val deliveryMethod: DeliveryMethod = mock()
        given(deliveryMethod.locationFees).willReturn(1.0)

        // Given
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(Data.store)
            )
        )
        given(storeRepository.getNextTimeSlot(eq(Data.store.id), eq(false))).willReturn(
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
        assertNull(res)
    }
}
