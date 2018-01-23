package com.intermarche.moninter.domain.account

import io.reactivex.Completable
import io.reactivex.Single

interface AccountService {
    fun validateFields(account: AccountRequest): Completable
    fun createAccount(account: AccountRequest): Completable
    fun updateAccount(accountId: String, account: AccountRequest): Completable
    fun identifyCard(accountId: String, account: AccountRequest): Completable
    fun getAccount(accountId: String): Single<Account>
}