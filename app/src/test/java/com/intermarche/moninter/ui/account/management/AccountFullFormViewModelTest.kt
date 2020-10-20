package com.intermarche.moninter.ui.account.management

import android.content.SharedPreferences
import com.intermarche.moninter.data.IntermarcheUserProfile
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.account.signup.FullFormModel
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
import org.mockito.junit.MockitoRule

@RunWith(MockitoJUnitRunner::class)
class AccountFullFormViewModelTest {

    private val mockedAccountService = mock<AccountService>()

    @Mock lateinit var localPreferences: LocalPreferences

    @Mock private lateinit var onlinePreferences: OnlinePreferences
    private lateinit var userProfile: UserProfile
    private val mockPreferences= mock<SharedPreferences>()

    @Rule
    @JvmField
    val mockitoRule: MockitoRule = MockitoJUnit.rule()

    private lateinit var viewModel: AccountCompletionViewModel
    @Before
    fun before() {
        LocalFeatureFlipping.init(mockPreferences)
        userProfile = IntermarcheUserProfile(localPreferences, onlinePreferences)
        viewModel = AccountCompletionViewModel(mockedAccountService,
                                               userProfile,
                                               form = FullFormModel(null, listOf(), listOf()))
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