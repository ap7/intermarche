package com.intermarche.moninter.domain.store

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class SaveUserLoyaltyStoreInteractorTest {

    @Mock
    lateinit var userProfile: UserProfile

    @Mock
    lateinit var storeRepository: StoreRepository

    lateinit var interactor: SaveUserLoyaltyStoreInteractor

    @Before
    fun setUp() {
        interactor = SaveUserLoyaltyStoreInteractor(userProfile, storeRepository)
    }

    @Test
    fun should_simply_save_to_userProfile_when_save_loyaltyStore() {
        // Given
        val loyaltyStore = Data.store

        // When
        val test = interactor.execute(loyaltyStore).test()

        // Then
        test.assertComplete()
        verify(userProfile).saveLoyaltyStore(eq(loyaltyStore))
    }

    @Test
    fun should_fail_with_rx_error_when_exception_in_store_saving() {
        // Given
        val loyaltyStore = Data.store
        given(userProfile.saveLoyaltyStore(any())).willThrow(RuntimeException("Test error"))

        // When
        val test = interactor.execute(loyaltyStore).test()

        // Then
        test.assertFailure(RuntimeException::class.java)
    }

    @Test
    fun should_get_store_detail_and_save_to_userProfile_when_save_loyaltyStore() = runTest {
        // Given
        val loyaltyStore = Data.store
        given(storeRepository.getStoreDetails(loyaltyStore.id)).willReturn(
            Result.success(
                loyaltyStore,
            ),
        )

        // When
        val test = interactor.execute(loyaltyStore.id).test().await()

        // Then
        test.assertComplete()
        verify(userProfile).saveLoyaltyStore(eq(loyaltyStore))
    }
}
