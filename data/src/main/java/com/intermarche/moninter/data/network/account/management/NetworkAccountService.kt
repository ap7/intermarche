package com.intermarche.moninter.data.network.account.management

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.BadRequestException
import com.intermarche.moninter.data.network.UnexpectedException
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.account.AccountRequest
import com.intermarche.moninter.domain.account.AccountService
import io.reactivex.Completable
import io.reactivex.Single
import java.util.Locale

class NetworkAccountService(private val accountApi: AccountApi,
                            private val onlinePreferences: OnlinePreferences,
                            private val genders: List<Gender>,
                            private val countries: List<Country>,
                            private val gson: Gson,
                            private val locale: Locale) : AccountService {

    override fun getAccount(accountId: String): Single<Account> {
        return accountApi.getAccount(accountId).map { it.toAccount(genders, countries) }
    }

    override fun identifyCard(accountId: String, account: AccountRequest): Completable {
        return Completable.create { emitter ->
            try {
                Thread.sleep(1000)
            } catch (e: InterruptedException) {
            } finally {
                emitter.onComplete()
            }
        }
    }

    override fun createAccount(account: AccountRequest): Completable {
        return account.toJson().flatMapCompletable { accountApi.createAccount(it).onErrorResumeNext(this::handleError) }
    }

    override fun updateAccount(accountId: String, account: AccountRequest): Completable {
        return account.toJson().flatMapCompletable { it ->
            accountApi.updateAccount(accountId, it)
                    .andThen(accountApi.getAccount(accountId)
                                     .doOnSuccess { accountJson -> onlinePreferences.saveAccount(accountJson.toAccount(genders, countries)) }
                                     .toCompletable())
        }
    }

    override fun validateFields(account: AccountRequest): Completable {
        return account.toJson().flatMapCompletable { accountApi.validateFields(it).onErrorResumeNext(this::handleError) }
    }

    private fun handleError(t: Throwable): Completable {
        return when (t) {
            is BadRequestException -> {
                try {
                    Completable.error(gson.fromJson(t.body.charStream(), FieldValidationException::class.java))
                } catch (e: Exception) {
                    Completable.error(UnexpectedException(e))
                }
            }
            else -> Completable.error(t)
        }
    }

    data class FieldValidationException(@SerializedName("err") val errors: List<FieldError>) : Exception()
    data class FieldError(val code: String, val message: String)
}