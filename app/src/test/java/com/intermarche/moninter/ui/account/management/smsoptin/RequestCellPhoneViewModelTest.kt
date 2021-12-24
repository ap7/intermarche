package com.intermarche.moninter.ui.account.management.smsoptin

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.account.SubmitSmsOptinAndPhoneInteractor
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.account.management.smsoptin.RequestCellPhoneViewModel.Listener
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import io.reactivex.Completable
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class RequestCellPhoneViewModelTest {

    @Mock
    lateinit var validator: FormValidator

    @Mock
    lateinit var submitInteractor: SubmitSmsOptinAndPhoneInteractor
    lateinit var viewModel: RequestCellPhoneViewModel

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        viewModel =
            RequestCellPhoneViewModel(submitSmsInteractor = submitInteractor, validator = validator)
    }

    @Test
    fun should_not_try_submit_when_validator_does_not_validate_field() {
        // Given
        given(validator.validateForm()).willReturn(false)

        // When
        viewModel.validate()

        // Then
        verify(submitInteractor, never()).activateSmsOptinWithPhone(any())
    }

    @Test
    fun should_invoke_interactor_then_listener_success_when_validator_is_valid() {
        // Given
        given(validator.validateForm()).willReturn(true)
        viewModel.cellphone.set("phone")
        given(submitInteractor.activateSmsOptinWithPhone(eq("phone"))).willReturn(Completable.complete())
        val listener = mock<Listener>()
        viewModel.listener = listener

        // When
        viewModel.validate()

        // Then
        verify(submitInteractor).activateSmsOptinWithPhone(eq("phone"))
        verify(listener).onSuccess()
    }

    @Test
    fun should_set_error_when_network_call_failed() {
        // Given
        given(validator.validateForm()).willReturn(true)
        viewModel.cellphone.set("phone")
        given(submitInteractor.activateSmsOptinWithPhone(eq("phone"))).willReturn(
            Completable.error(
                RuntimeException("Test error")
            )
        )
        val listener = mock<Listener>()
        viewModel.listener = listener

        // When
        viewModel.validate()

        // Then
        verify(submitInteractor).activateSmsOptinWithPhone(eq("phone"))
        verify(listener, never()).onSuccess()
        assertThat(viewModel.serverError.get()).isNotEqualTo(0)
        assertThat(viewModel.isLoading.get()).isFalse()
    }

    @Test
    fun should_be_loading_when_network_call_pending() {
        // Given
        given(validator.validateForm()).willReturn(true)
        viewModel.cellphone.set("phone")
        given(submitInteractor.activateSmsOptinWithPhone(eq("phone"))).willReturn(Completable.create { /* Do Nothing */ })
        val listener = mock<Listener>()
        viewModel.listener = listener

        // When
        viewModel.validate()

        // Then
        verify(submitInteractor).activateSmsOptinWithPhone(eq("phone"))
        verify(listener, never()).onSuccess()
        assertThat(viewModel.serverError.get()).isEqualTo(0)
        assertThat(viewModel.isLoading.get()).isTrue()
    }
}
