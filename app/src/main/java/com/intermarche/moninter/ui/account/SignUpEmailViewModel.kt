package com.intermarche.moninter.ui.account

import com.intermarche.moninter.data.Account
import com.intermarche.moninter.data.AccountService
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Completable
import io.reactivex.Observable

class SignUpEmailViewModel(private val accountService: AccountService) {

    fun validateForm(email: String, password: String): Completable {
        return accountService
                .validateFields(Account().apply {
                    this.email = email
                    this.password = password
                })
    }
}