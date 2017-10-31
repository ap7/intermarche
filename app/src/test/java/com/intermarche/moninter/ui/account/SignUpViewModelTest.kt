package com.intermarche.moninter.ui.account

import com.google.gson.Gson
import com.intermarche.moninter.data.IntermarcheLocalPreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.data.remote.account.AccountService
import com.intermarche.moninter.data.remote.account.NetworkAccountService.FieldError
import com.intermarche.moninter.data.remote.account.NetworkAccountService.FieldValidationException
import com.intermarche.moninter.ui.account.signup.EmailAlreadyExistException
import com.intermarche.moninter.ui.account.signup.InactiveAccountException
import com.intermarche.moninter.ui.account.signup.SignUpViewModel
import com.intermarche.moninter.ui.account.signup.SignUpViewModel.SignUpFormModel
import com.intermarche.moninter.ui.account.signup.UnexpectedAccountException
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
class SignUpViewModelTest {

    private val mockedAccountService = mock<AccountService>()

    @Rule
    @JvmField
    val mockitoRule = MockitoJUnit.rule()

    @Mock lateinit var prefsStorage: PreferencesStorage

    private lateinit var viewModel: SignUpViewModel

    @Before
    fun before() {
        viewModel = SignUpViewModel(mockedAccountService,
                                                                       IntermarcheLocalPreferences(prefsStorage, Gson()),
                                                                       SignUpFormModel(null),
                                                                       listOf(),
                                                                       listOf(),
                                                                       listOf(), true)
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
        val expectedError = FieldError("erreur.email.unique", "message")
        given(mockedAccountService.validateFields(any())).willReturn(
                Completable.error(FieldValidationException(errors = listOf(expectedError)))
        )
        val observer = TestObserver<Unit>()
        viewModel.validateCredentials().subscribe(observer)
        observer.assertError(EmailAlreadyExistException::class.java)
    }

    @Test
    fun should_fail_if_account_is_inactive() {
        val expectedError = FieldError("erreur.compte.inactif", "message")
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
                        FieldError("erreur1", "message1"),
                        FieldError("erreur2", "message2"))))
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
}