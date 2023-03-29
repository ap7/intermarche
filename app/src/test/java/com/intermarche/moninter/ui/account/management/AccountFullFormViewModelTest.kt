package com.intermarche.moninter.ui.account.management

import android.content.SharedPreferences
import app.cash.turbine.test
import com.google.common.truth.Truth
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.UpdateAccountInformationsUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.account.signup.FullFormModel
import com.intermarche.moninter.ui.account.signup.FullFormViewModel
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnit
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.junit.MockitoRule

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class AccountFullFormViewModelTest {
    @Mock
    lateinit var localPreferences: LocalPreferences
    private val testDispatcher = StandardTestDispatcher()
    private val mockPreferences = mock<SharedPreferences>()

    @Mock
    private lateinit var updateAccountInformationsUseCase: UpdateAccountInformationsUseCase

    @Rule
    @JvmField
    val mockitoRule: MockitoRule = MockitoJUnit.rule()

    private lateinit var viewModel: AccountCompletionViewModel

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(mockPreferences)
        viewModel = AccountCompletionViewModel(
            updateAccountInformationsUseCase,
            mock(),
            form = FullFormModel(
                "FRA",
                listOf(Account.Country("FRA", "France")),
                listOf(),
                tagManager = mock()
            ),
            backgroundDispatcher = testDispatcher
        )
    }

    @Test
    fun should_complete_when_no_errors() = runTest(testDispatcher) {
        // Given
        given(updateAccountInformationsUseCase.execute(any())).willReturn(
            Result.success(
                Unit
            )
        )

        // When
        viewModel.submitForm()

        // Then
        viewModel.accountCreationState.test {
            advanceUntilIdle()
            val result = awaitItem()
            Truth.assertThat(result).isInstanceOf(
                FullFormViewModel.SingleEvent.AccountCreationSuccess::class.java
            )
        }
    }

    @Test
    fun should_handle_unexpected_error() = runTest(testDispatcher) {
        // Given
        given(updateAccountInformationsUseCase.execute(any())).willReturn(
            Result.failure(
                Exception()
            )
        )

        // When
        viewModel.submitForm()

        // Then
        viewModel.accountCreationState.test {
            advanceUntilIdle()
            val result = awaitItem()
            Truth.assertThat(result).isInstanceOf(
                FullFormViewModel.SingleEvent.AccountCreationFailure::class.java
            )
        }
    }
}
