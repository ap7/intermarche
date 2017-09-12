package com.intermarche.moninter.ui.account

import com.intermarche.moninter.network.account.AccountBuilder
import com.intermarche.moninter.network.account.AccountService
import com.intermarche.moninter.network.account.NetworkAccountService.FieldValidationException
import io.reactivex.Completable
import io.reactivex.internal.operators.completable.CompletableError

class SignUpEmailViewModel(private val accountService: AccountService) {


    fun validateForm(email: String, password: String): Completable {
        return accountService.validateFields(AccountBuilder.createAccount {
            email(email)
            password(password)
        }).onErrorResumeNext { t ->
            when (t) {
                is FieldValidationException -> {
                    when {
                        t.errors.find { it.code == "erreur.email.unique" } != null -> {
                            Completable.error(EmailAlreadyExistException())
                        }
                        t.errors.find { it.code == "erreur.compte.inactif" } != null -> {
                            Completable.error(InactiveAccountException())
                        }
                        else -> CompletableError(UnexpectedAccoundException(t.errors.joinToString("\n") { "- ${it.message}" }))
                    }
                }
                else -> CompletableError(UnexpectedAccoundException())
            }
        }
    }
}

class EmailAlreadyExistException : Exception()
class InactiveAccountException : Exception()
class UnexpectedAccoundException(message: String? = null) : Exception(message)