package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import io.reactivex.Completable
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations

class AccountDeletionViewModelTest {

    lateinit var viewModel: AccountDeletionViewModel

    @Mock
    private lateinit var accountRepository: AccountService

    @Mock
    private lateinit var userProfile: UserProfile

    @Mock
    private lateinit var userSession: UserSession

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("token", "accountId"))
        viewModel = AccountDeletionViewModel(
            accountRepository = accountRepository,
            userProfile = userProfile,
            userSession = userSession
        )
    }

    @Test
    fun should_be_in_loading_state() {
        // given
        given(accountRepository.delete("accountId")).willReturn(Completable.complete())

        // when
        viewModel.deleteAccount().test()
            // then
            .assertValueAt(0) { !it.error }
            .assertValueAt(0) { it.loading }
            .assertValueAt(0) { !it.success }
            .assertComplete()
            .assertNoErrors()
    }

    @Test
    fun should_delete_account() {
        // given
        given(accountRepository.delete("accountId")).willReturn(Completable.complete())

        // when
        viewModel.deleteAccount().test()
            // then
            .assertValueAt(1) { !it.error }
            .assertValueAt(1) { !it.loading }
            .assertValueAt(1) { it.success }
            .assertComplete()
            .assertNoErrors()
    }

    @Test
    fun should_delete_account_fail() {
        // given
        given(accountRepository.delete("accountId")).willReturn(Completable.error(Throwable()))

        // when
        viewModel.deleteAccount().test()
            // then
            .assertValueAt(1) { it.error }
            .assertValueAt(1) { !it.loading }
            .assertValueAt(1) { !it.success }
            .assertComplete()
            .assertNoErrors()
    }

    @Test
    fun should_sign_out_after_deletion() {
        // given
        given(accountRepository.delete("accountId")).willReturn(Completable.complete())

        // when
        viewModel.deleteAccount().test()
        // then
        then(userSession).should(once()).signOut()
    }

    @Test
    fun should_not_sign_out_if_deletion_failed() {
        // given
        given(accountRepository.delete("accountId")).willReturn(Completable.error(Exception()))

        // when
        viewModel.deleteAccount().test()
        // then
        then(userSession).should(never()).signOut()
    }
}
