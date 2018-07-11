package com.intermarche.moninter.ui.account.signup

import com.intermarche.moninter.data.network.account.management.NetworkAccountService.FieldErrorJson
import com.intermarche.moninter.data.network.account.management.NetworkAccountService.FieldValidationException
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ui.account.Data.store
import com.intermarche.moninter.utils.any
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

    @Mock private lateinit var storesManager: UserStoresManager

    private lateinit var viewModel: SignUpViewModel

    @Before
    fun before() {
        viewModel = SignUpViewModel(mockedAccountService,
                                    storesManager,
                                    FullFormModel(null, listOf(), listOf(), listOf()),
                                    true)
    }

    @Test
    fun should_complete_when_no_errors() {
        given(mockedAccountService.validateFields(any())).willReturn(Completable.complete())
        val observer = TestObserver<Unit>()
        viewModel.validateCredentials().subscribe(observer)
        observer.assertComplete()
    }

    @Test
    fun should_fail_if_email_already_exists() {
        val expectedError = FieldErrorJson("erreur.email.unique", "message")
        given(mockedAccountService.validateFields(any())).willReturn(
                Completable.error(FieldValidationException(errors = listOf(expectedError)))
        )
        val observer = TestObserver<Unit>()
        viewModel.validateCredentials().subscribe(observer)
        observer.assertError(EmailAlreadyExistException::class.java)
    }

    @Test
    fun should_fail_if_account_is_inactive() {
        val expectedError = FieldErrorJson("erreur.compte.inactif", "message")
        given(mockedAccountService.validateFields(any())).willReturn(
                Completable.error(FieldValidationException(errors = listOf(expectedError)))
        )
        val observer = TestObserver<Unit>()
        viewModel.validateCredentials().subscribe(observer)
        observer.assertError(InactiveAccountException::class.java)
    }

    @Test
    fun should_concat_all_error_messages_when_unhandled_field_error() {
        given(mockedAccountService.validateFields(any())).willReturn(
                Completable.error(FieldValidationException(errors = listOf(
                        FieldErrorJson("erreur1", "message1"),
                        FieldErrorJson("erreur2", "message2"))))
        )
        val observer = TestObserver<Unit>()
        viewModel.validateCredentials().subscribe(observer)
        observer.assertError(UnexpectedAccountException::class.java)
        observer.assertErrorMessage("""
            |- message1
            |- message2
            """.trimMargin())
    }

    @Test
    fun should_handle_unexpected_error() {
        given(mockedAccountService.validateFields(any())).willReturn(Completable.error(Exception()))

        val observer = TestObserver<Unit>()
        viewModel.validateCredentials().subscribe(observer)
        observer.assertError(UnexpectedAccountException::class.java)
        observer.assertErrorMessage(null)
    }

    @Test
    fun should_observe_nothing_when_no_store_selected() {
        // Given
        given(storesManager.getStoreOrError()).willReturn(Single.error(StoreStatusException(UserShouldChoose)))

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