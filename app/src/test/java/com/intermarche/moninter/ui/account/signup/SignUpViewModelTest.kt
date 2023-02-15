package com.intermarche.moninter.ui.account.signup

import com.intermarche.moninter.data.network.account.management.NetworkAccountService.FieldValidationException
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ui.account.Data.store
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Completable
import io.reactivex.Single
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
class SignUpViewModelTest {

    private val mockedAccountService = mock<AccountService>()

    @Rule
    @JvmField
    val mockitoRule: MockitoRule = MockitoJUnit.rule()

    @Mock
    private lateinit var storesManager: UserStoresManager

    private lateinit var viewModel: SignUpViewModel

    @Before
    fun before() {
        viewModel = SignUpViewModel(
            mockedAccountService,
            storesManager,
            FullFormModel("FRA", listOf(Account.Country("FRA", "France")), listOf(), tagManager = mock()),
            mock(),
            mock(),
            shouldResetSignUpFlow = true,
            onlinePreferences = mock()
        )
    }

    val tokenRecapatcha = "test captacha"

    @Test
    fun should_complete_when_no_errors() {
        given(mockedAccountService.validateFields(any(), eq(tokenRecapatcha))).willReturn(
            Completable.complete()
        )
        val observer = TestObserver<Unit>()
        viewModel.validateCredentials(tokenRecapatcha).subscribe(observer)
        observer.assertComplete()
    }

    @Test
    fun should_fail_if_email_already_exists() {
        given(mockedAccountService.validateFields(any(), eq(tokenRecapatcha))).willReturn(
            Completable.error(FieldValidationException(code = "EMAIL_ALREADY_USED"))
        )
        val observer = TestObserver<Unit>()
        viewModel.validateCredentials(tokenRecapatcha).subscribe(observer)
        observer.assertError(EmailAlreadyExistException::class.java)
    }

    @Test
    fun should_fail_if_account_is_inactive() {
        given(mockedAccountService.validateFields(any(), eq(tokenRecapatcha))).willReturn(
            Completable.error(FieldValidationException(code = "erreur.compte.inactif"))
        )
        val observer = TestObserver<Unit>()
        viewModel.validateCredentials(tokenRecapatcha).subscribe(observer)
        observer.assertError(InactiveAccountException::class.java)
    }

    @Test
    fun should_handle_unexpected_error() {
        given(mockedAccountService.validateFields(any(), eq(tokenRecapatcha))).willReturn(
            Completable.error(Exception())
        )

        val observer = TestObserver<Unit>()
        viewModel.validateCredentials(tokenRecapatcha).subscribe(observer)
        observer.assertError(UnexpectedAccountException::class.java)
        observer.assertErrorMessage(null)
    }

    @Test
    fun should_observe_nothing_when_no_store_selected() {
        // Given
        given(storesManager.getStoreOrError()).willReturn(
            Single.error(
                StoreStatusException(
                    UserShouldChoose
                )
            )
        )

        // When
        val storeObserver = viewModel.observePreferredStore().test()

        // Then
        storeObserver.assertNoValues()
            .assertNoErrors()
            .assertComplete()
    }

    @Test
    fun should_get_user_store_when_store_is_selected() {
        // Given
        given(storesManager.getStoreOrError()).willReturn(Single.just(store))

        // When
        val storeObserver = viewModel.observePreferredStore().test()

        // Then
        storeObserver.assertValueCount(1)
            .assertValueAt(0) { it == store }
            .assertNoErrors()
            .assertComplete()
    }
}
