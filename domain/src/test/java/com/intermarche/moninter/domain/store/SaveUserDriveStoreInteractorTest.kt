package com.intermarche.moninter.domain.store

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer.Event.StoreUpdated
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.inOrder
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import io.reactivex.Completable
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class SaveUserDriveStoreInteractorTest {

    @Mock lateinit var userProfile: UserProfile
    @Mock lateinit var storesManager: UserStoresManager
    @Mock lateinit var appLifecycleSyncer: AppLifecycleSyncer

    lateinit var interactor: SaveUserDriveStoreInteractor

    @Before
    fun setUp() {
        interactor = SaveUserDriveStoreInteractor(userProfile, storesManager, appLifecycleSyncer)
    }

    @Test
    fun should_simply_save_to_local_preferences_when_user_is_not_authenticated() {
        // Given
        given(storesManager.saveStore(any())).willReturn(Completable.complete())

        // When
        val test = interactor.execute(Data.store).test()

        // Then
        test.assertComplete()
        verify(storesManager).saveStore(eq(Data.store))
        verify(appLifecycleSyncer, once()).processLifecycleEvent(any(StoreUpdated()))
    }

    @Test
    fun should_save_to_cloud_then_to_local_store_when_user_has_auth_profile() {
        // Given
        given(storesManager.saveStore(any())).willReturn(Completable.complete())

        // When
        val test = interactor.execute(Data.store).test()

        // Then
        test.assertComplete()
        inOrder(storesManager, appLifecycleSyncer) {
            verify(storesManager).saveStore(eq(Data.store))
            verify(appLifecycleSyncer, once()).processLifecycleEvent(any(StoreUpdated()))
            verifyNoMoreInteractions()
        }
    }

    @Test
    fun should_trigger_error_and_not_do_local_save_when_web_sync_failed() {
        // Given
        given(storesManager.saveStore(any())).willReturn(Completable.error(RuntimeException("test error")))

        // When
        val test = interactor.execute(Data.store).test()

        // Then
        test.assertFailure(RuntimeException::class.java)
        inOrder(storesManager, appLifecycleSyncer) {
            verify(storesManager).saveStore(eq(Data.store))
            verify(appLifecycleSyncer, never()).processLifecycleEvent(any(StoreUpdated()))
            verifyNoMoreInteractions()
        }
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
    }
}
