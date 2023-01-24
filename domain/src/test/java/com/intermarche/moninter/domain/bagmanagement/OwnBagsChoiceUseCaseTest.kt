package com.intermarche.moninter.domain.bagmanagement

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.checkout.CheckoutData
import com.intermarche.moninter.domain.checkout.CheckoutInfosRepository
import com.intermarche.moninter.domain.checkout.Data
import com.intermarche.moninter.domain.checkout.deliveries.Deliveries
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class OwnBagsChoiceUseCaseTest {
    @Mock
    lateinit var checkoutInfosRepository: CheckoutInfosRepository

    @Mock
    lateinit var localPreferences: LocalPreferences

    lateinit var useCase: OwnBagsChoiceUseCase

    @Before
    fun setup() {
        useCase = OwnBagsChoiceUseCase(checkoutInfosRepository, localPreferences)
    }

    @Test
    fun should_apply_choice_when_saved() {
        // Given
        val checkoutData = getCheckoutDataWithBagManagement()
        checkoutData.needBag = null
        given(checkoutInfosRepository.checkoutData).willReturn(checkoutData)

        given(localPreferences.isUseOwnBagsChoiceSaved()).willReturn(true)
        given(localPreferences.isUseOwnBags()).willReturn(true)

        // When
        useCase.applySavedUserChoice(Store.AccessMode.DRIVE)

        // Then
        assertEquals(false, checkoutData.needBag)
        verify(checkoutInfosRepository).updateData(checkoutData)
    }

    @Test
    fun should_reset_needbag_when_not_available() {
        // Given
        val checkoutData = Data.checkoutData.copy()
        checkoutData.chosenAccessMode = Store.AccessMode.SHIPPING
        checkoutData.needBag = true

        given(checkoutInfosRepository.checkoutData).willReturn(checkoutData)

        // When
        useCase.applySavedUserChoice(Store.AccessMode.SHIPPING)

        // Then
        assertEquals(null, checkoutData.needBag)
        verify(checkoutInfosRepository).updateData(checkoutData)
    }

    @Test
    fun should_reset_needbag_when_not_saved() {
        // Given
        val checkoutData = getCheckoutDataWithBagManagement()
        checkoutData.needBag = false
        given(checkoutInfosRepository.checkoutData).willReturn(checkoutData)

        given(localPreferences.isUseOwnBagsChoiceSaved()).willReturn(false)

        // When
        useCase.applySavedUserChoice(Store.AccessMode.DRIVE)

        // Then
        assertEquals(null, checkoutData.needBag)
        verify(checkoutInfosRepository).updateData(checkoutData)
    }

    @Test
    fun should_set_needbag_when_no_ownbags() {
        // Given
        val checkoutData = Data.checkoutData.copy()
        checkoutData.needBag = false

        given(checkoutInfosRepository.checkoutData).willReturn(checkoutData)

        // When
        useCase.setUseOwnBags(false, false)

        // Then
        assertTrue(checkoutData.needBag == true)
        verify(checkoutInfosRepository).updateData(checkoutData)
    }

    @Test
    fun should_set_persistance() {
        // Given
        val checkoutData = Data.checkoutData.copy()
        given(checkoutInfosRepository.checkoutData).willReturn(checkoutData)

        // When
        useCase.setUseOwnBags(true)

        // Then
        verify(localPreferences).setUseOwnBags(true)

        assertTrue(checkoutData.needBag == false)
        verify(checkoutInfosRepository).updateData(checkoutData)
    }

    @Test
    fun should_not_ask_user_for_choice_when_no_bagamanagement() {
        // Given
        val checkoutData = Data.checkoutData.copy()
        checkoutData.needBag = null

        given(checkoutInfosRepository.checkoutData).willReturn(checkoutData)

        // When // Then
        assertFalse(useCase.userHasToChoose())
    }

    @Test
    fun should_not_ask_user_for_choice_when_choice_done() {
        // Given
        val checkoutData = getCheckoutDataWithBagManagement()
        checkoutData.needBag = false

        given(checkoutInfosRepository.checkoutData).willReturn(checkoutData)

        // When // Then
        assertFalse(useCase.userHasToChoose())
    }

    @Test
    fun should_ask_user_for_choice() {
        // Given
        val checkoutData = getCheckoutDataWithBagManagement()
        checkoutData.needBag = null

        given(checkoutInfosRepository.checkoutData).willReturn(checkoutData)

        // When // Then
        assertTrue(useCase.userHasToChoose())
    }

    @Test
    fun should_not_propose_user_change_his_choice_when_no_baga_management() {
        // When // Then
        assertFalse(useCase.userCanChangeChoice(Store.AccessMode.SHIPPING))
    }

    @Test
    fun should_not_propose_user_change_his_choice_when_not_saved() {
        // Given
        val checkoutData = getCheckoutDataWithBagManagement()
        checkoutData.needBag = null

        given(checkoutInfosRepository.checkoutData).willReturn(checkoutData)
        given(localPreferences.isUseOwnBagsChoiceSaved()).willReturn(false)
        // When // Then
        assertFalse(useCase.userCanChangeChoice(Store.AccessMode.DRIVE))
    }

    @Test
    fun should_propose_user_change_his_choice() {
        // Given
        val checkoutData = getCheckoutDataWithBagManagement()
        checkoutData.needBag = null

        given(checkoutInfosRepository.checkoutData).willReturn(checkoutData)
        given(localPreferences.isUseOwnBagsChoiceSaved()).willReturn(true)
        // When // Then
        assertTrue(useCase.userCanChangeChoice(Store.AccessMode.DRIVE))
    }

    private fun getCheckoutDataWithBagManagement(): CheckoutData {
        val checkoutData = Data.checkoutData.copy(
            deliveries = Deliveries(
                amount = 0.0,
                itemsCount = 0,
                valuations = null,
                itmDeliveryMethods = DeliveryMethods(
                    deliveryMethods = mapOf(
                        Store.AccessMode.DRIVE to Data.deliveryMethod.copy(
                            accessMode = Store.AccessMode.DRIVE,
                            isMovingForThePlanet = true
                        )
                    )
                ),
                mkpDeliveries = null,
                conflict = null
            )
        )
        checkoutData.chosenAccessMode = Store.AccessMode.DRIVE
        return checkoutData
    }
}
