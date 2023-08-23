package com.intermarche.moninter.ui.account.management.smsoptin

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.account.UpdateAccountInformationsUseCase
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.never
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class RequestCellPhoneViewModelTest {

    @Mock
    lateinit var validator: FormValidator

    val testDispatcher: TestDispatcher = UnconfinedTestDispatcher()

    @get:Rule
    val coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    @Mock
    lateinit var updateAccountInformationsUseCase: UpdateAccountInformationsUseCase
    lateinit var viewModel: RequestCellPhoneViewModel

    @Before
    fun setUp() {
        viewModel =
            RequestCellPhoneViewModel(updateAccountInformationsUseCase, validator, testDispatcher)
    }

    @Test
    fun should_not_try_submit_when_validator_does_not_validate_field() = runTest(testDispatcher) {
        // Given
        given(validator.validateForm()).willReturn(false)

        // When
        viewModel.validate()
        advanceUntilIdle()

        // Then
        verify(updateAccountInformationsUseCase, never()).execute(any())
    }

    @Test
    fun should_invoke_interactor_then_listener_success_when_validator_is_valid() =
        runTest(testDispatcher) {
            // Given
            given(validator.validateForm()).willReturn(true)
            viewModel.cellphone.set("phone")
            given(
                updateAccountInformationsUseCase.execute(
                    any(),
                ),
            ).willReturn(Result.success(Unit))

            // When
            launch { viewModel.validate() }
            advanceUntilIdle()

            // Then
            verify(updateAccountInformationsUseCase).execute(
                argThat {
                    it.cellPhone == "phone"
                },
            )
            launch {
                viewModel.singleEvent.test {
                    assertThat(awaitItem())
                        .isInstanceOf(
                            RequestCellPhoneViewModel.SingleEvent.UpdateSuccessful::class.java,
                        )
                }
            }
            assertThat(viewModel.isLoading.get()).isFalse()
        }

    @Test
    fun should_set_error_when_network_call_failed() = runTest(testDispatcher) {
        // Given
        given(validator.validateForm()).willReturn(true)
        viewModel.cellphone.set("phone")
        given(
            updateAccountInformationsUseCase.execute(
                any(),
            ),
        ).willReturn(Result.failure(RuntimeException("Test error")))

        // When
        viewModel.validate()
        advanceUntilIdle()

        // Then
        verify(updateAccountInformationsUseCase).execute(
            argThat {
                it.cellPhone == "phone"
            },
        )
        launch {
            viewModel.singleEvent.test {
                val item = awaitItem()
                assertThat(item)
                    .isInstanceOf(
                        RequestCellPhoneViewModel.SingleEvent.UpdateFailed::class.java,
                    )
            }
        }
        assertThat(viewModel.isLoading.get()).isFalse()
    }
}
