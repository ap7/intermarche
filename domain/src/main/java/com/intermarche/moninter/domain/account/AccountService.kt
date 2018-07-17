package com.intermarche.moninter.domain.account

import io.reactivex.Completable
import io.reactivex.Single

interface AccountService {
    fun validateFields(account: AccountRequest): Completable
    fun createAccount(account: AccountRequest): Completable
    fun updateAccount(accountId: String, accountRequest: AccountRequest): Completable
    fun getAccount(accountId: String): Single<Account>
    fun delete(accountId: String): Completable
}

class UpdateAccountException(val apiErrorMessage: String, cause: Throwable) : Exception(cause)