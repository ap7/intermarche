package com.intermarche.moninter.ui.store.restricted

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.store.SaveUserDriveStoreInteractor
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.account.Data.store
import com.intermarche.moninter.ui.store.restricted.PrivateStorePasswordViewModel.Listener
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.inOrder
import com.intermarche.moninter.utils.mock
import io.reactivex.Completable
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class PrivateStorePasswordViewModelTest {

    @Mock
    private lateinit var storeRepository: StoreRepository

    @Mock
    private lateinit var localPreferences: LocalPreferences

    @Mock
    private lateinit var saveUserDriveStoreInteractor: SaveUserDriveStoreInteractor
    private lateinit var viewModel: PrivateStorePasswordViewModel

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()

        viewModel = PrivateStorePasswordViewModel(
            saveUserDriveStoreInteractor,
            localPreferences,
            storeRepository,
            store,
        )
    }

    @Test
    fun should_check_password_then_save_then_return_when_user_tries_to_continue_with_valid_password() {
        // Given
        val listener = mock<Listener>()
        viewModel.password.set("passw0rd")
        viewModel.listener = listener
        given(storeRepository.checkPassword(eq(store.id), eq("passw0rd"))).willReturn(
            Single.just(
                true,
            ),
        )
        given(
            saveUserDriveStoreInteractor.execute(
                any<Store>(),
                ArgumentMatchers.isNull(),
                ArgumentMatchers.anyBoolean(),
            ),
        ).willReturn(Completable.complete())

        // When
        viewModel.onContinue()

        // Then
        inOrder(storeRepository, localPreferences, saveUserDriveStoreInteractor, listener) {
            verify(storeRepository).checkPassword(eq(store.id), eq("passw0rd"))
            verify(localPreferences).grantAccessToStore(eq(store.id))
            verify(saveUserDriveStoreInteractor).execute(
                eq(store),
                ArgumentMatchers.isNull(),
                ArgumentMatchers.anyBoolean(),
            )
            verify(listener).onStoreSaved(eq(store))
            assertThat(viewModel.isLoading.get()).isFalse()
        }
    }

    @Test
    fun should_invoke_listener_cancel_when_cancel() {
        // Given
        val listener = mock<Listener>()
        viewModel.listener = listener

        // When
        viewModel.onCancel()

        // Then
        verify(listener).onCancel()
    }

    @Test
    fun should_set_an_error_message_when_auth_failed() {
        // Given
        val listener = mock<Listener>()
        viewModel.password.set("passw0rd")
        viewModel.listener = listener
        given(storeRepository.checkPassword(eq(store.id), eq("passw0rd"))).willReturn(
            Single.just(
                false,
            ),
        )

        // When
        viewModel.onContinue()

        // Then
        verify(localPreferences, never()).grantAccessToStore(eq(store.id))
        verify(saveUserDriveStoreInteractor, never()).execute(
            eq(store),
            ArgumentMatchers.isNull(),
            ArgumentMatchers.anyBoolean(),
        )
        verify(listener, never()).onStoreSaved(any())
        assertThat(viewModel.error.get()).isEqualTo(R.string.store_private_wrong_password)
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(viewModel.continueButtonWording.get()).isEqualTo(R.string.common_continue)
    }

    @Test
    fun should_switch_to_retry_wording_when_network_call_failed() {
        // Given
        val listener = mock<Listener>()
        viewModel.password.set("passw0rd")
        viewModel.listener = listener
        given(storeRepository.checkPassword(eq(store.id), eq("passw0rd"))).willReturn(
            Single.error(
                RuntimeException("Test error"),
            ),
        )

        // When
        viewModel.onContinue()

        // Then
        verify(localPreferences, never()).grantAccessToStore(eq(store.id))
        verify(saveUserDriveStoreInteractor, never()).execute(
            eq(store),
            ArgumentMatchers.isNull(),
            ArgumentMatchers.anyBoolean(),
        )
        verify(listener, never()).onStoreSaved(any())
        assertThat(viewModel.error.get()).isNotEqualTo(0)
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(viewModel.continueButtonWording.get()).isEqualTo(R.string.retry)
    }
}
