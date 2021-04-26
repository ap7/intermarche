package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.utils.capture
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.LocalDate


@RunWith(MockitoJUnitRunner::class)
class ChooseDeliveryUseCaseTest {
    @Mock lateinit var checkoutInfosRepository: CheckoutInfosRepository
    @Mock lateinit var shoppingCart: ShoppingCart
    @Mock lateinit var storeRepository: StoreRepository
    @Mock lateinit var storesManager: UserStoresManager

    lateinit var useCase: ChooseDeliveryUseCase

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        useCase = ChooseDeliveryUseCase(checkoutInfosRepository, shoppingCart, storeRepository, storesManager, mock())
    }

    @Test
    fun should_select_deliveryProvider_when_only_one_available() {
        // Given
        val slotId = 1
        val accessMode = Store.AccessMode.SHIPPING
        val deliveryProviderId = "deliveryProviderId"

        given(checkoutInfosRepository.checkoutData).willReturn(
                Data.checkoutData.copy(deliveries =
                Data.deliveries.copy(itmDeliveryMethods =
                Data.deliveryMethods.copy(deliveryMethods = mapOf(accessMode to
                    Data.deliveryMethod.copy(
                        accessMode = accessMode,
                        daysList = listOf(DeliveryMethod.Day(date = LocalDate.now(), timeSlots = listOf(
                            com.intermarche.moninter.domain.store.Data.availableSlot1.copy(
                                id = slotId,
                                serviceProviders = listOf(DeliveryMethod.ServiceProvider(
                                    id = deliveryProviderId,
                                    minFees = 0.0,
                                    privateData = "data",
                                    deliveryCost = DeliveryMethod.DeliveryCost(
                                            locationFees = 0.0,
                                            volumeFees = 0.0,
                                            cost = 0.0,
                                            totalCost = 0.0
                                    ))
                                        )))
                                ))
                        ))))))

        // When
        useCase.updateSlot(accessMode, slotId)

        // Then
        val arg: ArgumentCaptor<CheckoutData> = ArgumentCaptor.forClass(CheckoutData::class.java)

        verify(checkoutInfosRepository).updateData(capture(arg))
        assertEquals(accessMode, arg.value.chosenAccessMode)
        assertEquals(slotId, arg.value.chosenSlotId)
        assertEquals(deliveryProviderId, arg.value.chosenDeliveryProviderId)
    }

    @Test
    fun should_refresh_data_when_timeslot_fetched() {
        // Given
        given(checkoutInfosRepository.checkoutData).willReturn(Data.checkoutData)

        val storeId = "12345"
        val newItemdeliveries = Data.deliveryMethods.copy()
        val newDeliveries = Data.checkoutData.copy(deliveries =
        Data.deliveries.copy(itmDeliveryMethods = newItemdeliveries))

        given(storesManager.getStoreOrError()).willReturn(Single.just(
                com.intermarche.moninter.domain.store.Data.store.copy(id = storeId)))
        given(storeRepository.storeTimeSlots(storeId)).willReturn(Single.just(newItemdeliveries))

        // When
        val res = useCase.refreshItmDeliveries().test()

        // Then
        res.assertComplete()
        verify(checkoutInfosRepository).updateData(eq(newDeliveries))
    }
}
