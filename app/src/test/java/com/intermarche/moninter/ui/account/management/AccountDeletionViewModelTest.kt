package com.intermarche.moninter.ui.account.management

import app.cash.turbine.test
import com.google.common.truth.Truth
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.ui.account.management.deletion.AccountDeletionUiState
import com.intermarche.moninter.ui.account.management.deletion.AccountDeletionViewModel
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.then

@OptIn(ExperimentalCoroutinesApi::class)
class AccountDeletionViewModelTest {

    @Mock
    private lateinit var accountRepository: AccountService

    @Mock
    private lateinit var userProfile: UserProfile

    private val testDispatcher = StandardTestDispatcher()

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    @Before
    fun before() {
        MockitoAnnotations.openMocks(this)
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("accountId"))
    }

    @Test
    fun should_delete_account() {
        runTest(testDispatcher) {
            // given
            val userSession: UserSession = mock()
            val viewModel = AccountDeletionViewModel(
                accountRepository = accountRepository,
                userProfile = userProfile,
                userSession = userSession,
                backgroundDispatcher = testDispatcher,
            )
            given(accountRepository.delete("accountId")).willReturn(
                Result.success(Unit),
            )

            // when
            viewModel.deleteAccount()
            // then
            viewModel.state.test {
                advanceUntilIdle()
                val firstItem = awaitItem()
                Truth.assertThat(firstItem)
                    .isInstanceOf(
                        AccountDeletionUiState.Init::class.java,
                    )
                val secondItem = awaitItem()
                Truth.assertThat(secondItem)
                    .isInstanceOf(
                        AccountDeletionUiState.Loading::class.java,
                    )
                val thirdItem = awaitItem()
                Truth.assertThat(thirdItem)
                    .isInstanceOf(
                        AccountDeletionUiState.FinishWithSuccess::class.java,
                    )
            }
            then(userSession).should(once()).signOut()
        }
    }

    @Test
    fun should_delete_account_fail() {
        runTest(testDispatcher) {
            // given
            val viewModel = AccountDeletionViewModel(
                accountRepository = accountRepository,
                userProfile = userProfile,
                userSession = mock(),
                backgroundDispatcher = testDispatcher,
            )
            given(accountRepository.delete("accountId")).willReturn(
                Result.failure(Throwable()),
            )

            // when
            viewModel.deleteAccount()
            // then
            viewModel.state.test {
                advanceUntilIdle()
                val firstItem = awaitItem()
                Truth.assertThat(firstItem)
                    .isInstanceOf(
                        AccountDeletionUiState.Init::class.java,
                    )
                val secondItem = awaitItem()
                Truth.assertThat(secondItem)
                    .isInstanceOf(
                        AccountDeletionUiState.Loading::class.java,
                    )
                val thirdItem = awaitItem()
                Truth.assertThat(thirdItem)
                    .isInstanceOf(
                        AccountDeletionUiState.ShowError::class.java,
                    )
            }
        }
    }
}
