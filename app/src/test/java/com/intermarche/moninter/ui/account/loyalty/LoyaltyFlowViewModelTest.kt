package com.intermarche.moninter.ui.account.loyalty

import com.intermarche.moninter.data.IntermarcheUserProfile
import com.intermarche.moninter.data.network.account.AccountService
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.ui.account.management.CompleteFormModel
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Completable
import io.reactivex.observers.TestObserver
import io.reactivex.subjects.PublishSubject
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnit
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class LoyaltyFlowViewModelTest {

    private val mockedAccountService = mock<AccountService>()

    @Mock lateinit var localPreferences: LocalPreferences

    @Mock lateinit var onlinePreferences: OnlinePreferences
    lateinit var userProfile: UserProfile

    @Rule
    @JvmField
    val mockitoRule = MockitoJUnit.rule()

    private lateinit var viewModel: LoyaltyFlowViewModel
    @Before
    fun before() {
        userProfile = IntermarcheUserProfile(localPreferences, onlinePreferences)
        viewModel = LoyaltyFlowViewModel(mockedAccountService,
                                         userProfile,
                                         form = CompleteFormModel(null),
                                         barcodeEmitter = PublishSubject.create(),
                                         countries = listOf(),
                                         genders = listOf(),
                                         optinValues = listOf(),
                                         shouldResetLoyaltyFlow = true)
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("accessToken", "accountId"))
    }

    @Test
    fun should_complete_when_no_errors() {
        given(mockedAccountService.updateAccount(any(), any())).willReturn(Completable.complete())
        val observer = TestObserver<Unit>()
        viewModel.updateAccountWithLoyaltyInfo().subscribe(observer)
        observer.assertComplete()
    }

    @Test
    fun should_handle_unexpected_error() {
        given(mockedAccountService.updateAccount(any(), any())).willReturn(Completable.error(Exception()))
        val observer = TestObserver<Unit>()
        viewModel.updateAccountWithLoyaltyInfo().subscribe(observer)
        observer.assertError(Exception::class.java)
        observer.assertErrorMessage(null)
    }
}