package com.intermarche.moninter.ui.account

import com.intermarche.moninter.network.account.AccountService
import com.intermarche.moninter.network.account.NetworkAccountService.FieldError
import com.intermarche.moninter.network.account.NetworkAccountService.FieldValidationException
import com.intermarche.moninter.ui.account.SignUpViewModel.SignUpFormModel
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Completable
import io.reactivex.observers.TestObserver
import org.junit.Test

class SignUpViewModelTest {

    private val mockedAccountService = mock<AccountService>()
    private val viewModel = SignUpViewModel(mockedAccountService,
                                            SignUpFormModel(null),
                                            listOf(),
                                            listOf(),
                                            listOf(), true)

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
        observer.assertError(UnexpectedAccoundException::class.java)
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
        observer.assertError(UnexpectedAccoundException::class.java)
        observer.assertErrorMessage(null)
    }
}