package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.data.IntermarcheUserProfile
import com.intermarche.moninter.data.network.account.AccountService
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Completable
import io.reactivex.observers.TestObserver
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnit
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class AccountCompleteFormViewModelTest {

    private val mockedAccountService = mock<AccountService>()

    @Mock lateinit var localPreferences: LocalPreferences

    @Mock lateinit var onlinePreferences: OnlinePreferences
    lateinit var userProfile: UserProfile

    @Rule
    @JvmField
    val mockitoRule = MockitoJUnit.rule()

    private lateinit var viewModel: AccountCompleteFormViewModel
    @Before
    fun before() {
        userProfile = IntermarcheUserProfile(localPreferences, onlinePreferences)
        viewModel = AccountCompleteFormViewModel(mockedAccountService,
                                                 userProfile,
                                                 form = CompleteFormModel(null),
                                                 countries = listOf(),
                                                 genders = listOf(),
                                                 optinValues = listOf())
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("accessToken", "accountId"))
    }


    @Test
    fun should_complete_when_no_errors() {
        given(mockedAccountService.updateAccount(any(), any())).willReturn(Completable.complete())
        val observer = TestObserver<Unit>()
        viewModel.updateAccount().subscribe(observer)
        observer.assertComplete()
    }

    @Test
    fun should_handle_unexpected_error() {
        given(mockedAccountService.updateAccount(any(), any())).willReturn(Completable.error(Exception()))
        val observer = TestObserver<Unit>()
        viewModel.updateAccount().subscribe(observer)
        observer.assertError(Exception::class.java)
        observer.assertErrorMessage(null)
    }
}