package com.intermarche.moninter.ui.account.management.accountinfo

import app.cash.turbine.test
import com.google.common.truth.Truth
import com.intermarche.moninter.domain.account.wallet.AccountWalletUseCase
import com.intermarche.moninter.ui.account.management.accountinfo.AccountInfoViewModel.SingleEvent.FetchWalletFailure
import com.intermarche.moninter.ui.account.management.accountinfo.AccountInfoViewModel.SingleEvent.FetchWalletSuccess
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AccountInfoViewModelTest {
    private val accountWalletUseCase: AccountWalletUseCase = mock()
    private val testDispatcher = StandardTestDispatcher()

    @get:Rule
    val coroutinesTestRule = CoroutinesTestRule(testDispatcher)
    private lateinit var accountInfoViewModel: AccountInfoViewModel

    @Before
    fun setup() {
        accountInfoViewModel = AccountInfoViewModel(accountWalletUseCase, testDispatcher)
    }

    @Test
    fun shouldFail() = runTest(testDispatcher) {
        // Given
        given(accountWalletUseCase.getAccountMeansOfPayments()).willReturn(
            Result.failure(Throwable()),
        )

        // When
        accountInfoViewModel.fetchAccountMeansOfPayment()

        // Then
        accountInfoViewModel.singleEvent.test {
            advanceUntilIdle()
            val event = awaitItem()
            Truth.assertThat(event)
                .isInstanceOf(FetchWalletFailure::class.java)
        }
    }

    @Test
    fun shouldSucceed() = runTest(testDispatcher) {
        // Given
        given(accountWalletUseCase.getAccountMeansOfPayments()).willReturn(
            Result.success("url"),
        )

        // When
        accountInfoViewModel.fetchAccountMeansOfPayment()

        // Then
        accountInfoViewModel.singleEvent.test {
            advanceUntilIdle()
            val event = awaitItem()
            Truth.assertThat(event)
                .isInstanceOf(FetchWalletSuccess::class.java)
            Truth.assertThat((event as FetchWalletSuccess).url).isEqualTo("url")
        }
    }
}
