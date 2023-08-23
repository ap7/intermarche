package com.intermarche.moninter.domain.store

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.CartsSyncerJobsRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.inOrder
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import io.reactivex.Completable
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class SaveUserDriveStoreInteractorTest {

    @Mock
    lateinit var userProfile: UserProfile

    @Mock
    lateinit var storesManager: UserStoresManager

    @Mock
    lateinit var cartSyncer: CartsSyncerJobsRepository

    @Mock
    lateinit var storeRepository: StoreRepository

    lateinit var interactor: SaveUserDriveStoreInteractor

    @Before
    fun setUp() {
        interactor =
            SaveUserDriveStoreInteractor(userProfile, storesManager, storeRepository, cartSyncer)
    }

    @Test
    fun should_simply_save_to_local_preferences_when_user_is_not_authenticated() = runTest {
        // Given
        given(storesManager.saveStore(any())).willReturn(Completable.complete())

        // When
        val test = interactor.execute(Data.store).test()

        // Then
        test.assertComplete()
        verify(storesManager).saveStore(eq(Data.store))
        verify(cartSyncer, once()).notifyChange()
        verifyNoInteractions(storeRepository)
    }

    @Test
    fun should_save_to_cloud_then_to_local_store_when_user_has_auth_profile() {
        // Given
        given(storesManager.saveStore(any())).willReturn(Completable.complete())

        // When
        val test = interactor.execute(Data.store).test()

        // Then
        test.assertComplete()
        inOrder(storesManager, cartSyncer) {
            verify(storesManager).saveStore(eq(Data.store))
            verify(cartSyncer, once()).notifyChange()
            verifyNoMoreInteractions()
        }
        verifyNoInteractions(storeRepository)
    }

    @Test
    fun should_trigger_error_and_not_do_local_save_when_web_sync_failed() {
        // Given
        given(storesManager.saveStore(any())).willReturn(
            Completable.error(RuntimeException("test error")),
        )

        // When
        val test = interactor.execute(Data.store).test()

        // Then
        test.assertFailure(RuntimeException::class.java)
        inOrder(storesManager, cartSyncer) {
            verify(storesManager).saveStore(eq(Data.store))
            verify(cartSyncer, never()).notifyChange()
            verifyNoMoreInteractions()
        }
        verifyNoInteractions(storeRepository)
    }

    @Test
    fun should_raise_an_error_when_store_is_private_and_not_in_sharedPreferences() {
        // Given
        val privateStore = Data.store.copy(id = "myPrivateStore", isPrivate = true)
        given(userProfile.hasAccessToStore("myPrivateStore")).willReturn(false)

        // When
        val test = interactor.execute(privateStore).test()

        // Then
        test.assertError { it is PrivateStoreException }
        verifyNoInteractions(storeRepository)
    }

    @Test
    fun should_save_store_when_it_is_private_but_granted_in_sharedPreferences() {
        // Given
        val privateStore = Data.store.copy(id = "myPrivateStore", isPrivate = true)
        given(userProfile.hasAccessToStore("myPrivateStore")).willReturn(true)
        given(storesManager.saveStore(any())).willReturn(Completable.complete())

        // When
        val test = interactor.execute(privateStore).test()

        // Then
        test.assertNoErrors()
        verify(storesManager).saveStore(eq(privateStore))
        verifyNoInteractions(storeRepository)
    }

    @Test
    fun should_save_store_when_invoking_interactor_with_storeId() = runTest {
        // Given
        given(storesManager.saveStore(any())).willReturn(Completable.complete())

        val savedStore = Data.store.copy(id = "storeId")
        given(storeRepository.getStoreDetails(eq("storeId"), any())).willReturn(
            Result.success(
                savedStore,
            ),
        )

        // When
        val test = interactor.execute("storeId").test().await()

        // Then
        test.assertComplete()
            .assertNoErrors()
        inOrder(storesManager, cartSyncer) {
            verify(storesManager).saveStore(eq(savedStore))
            verify(cartSyncer, once()).notifyChange()
            verifyNoMoreInteractions()
        }
    }
}
