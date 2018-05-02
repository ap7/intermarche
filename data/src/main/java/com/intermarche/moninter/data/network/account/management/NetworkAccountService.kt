package com.intermarche.moninter.data.network.account.management

import android.support.annotation.VisibleForTesting
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.local.AuthStateManager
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

class NetworkAccountService(private val accountApi: AccountApi,
                            private val authStateManager: AuthStateManager,
                            private val onlinePreferences: OnlinePreferences,
                            private val genders: List<Gender>,
                            private val countries: List<Country>,
                            private val gson: Gson) : AccountService {

    override fun getAccount(accountId: String): Single<Account> {
        return accountApi.getAccount(accountId).map { it.toAccount(genders, countries) }
    }

    override fun createAccount(account: AccountRequest, platformHeader: String?): Completable {
        return accountApi.createAccount(platformHeader, account.toJson()).onErrorResumeNext(this::handleError)
    }

    override fun updateAccount(accountId: String, accountRequest: AccountRequest): Completable {
        return accountApi.updateAccount(accountId, accountRequest.toJson())
                .andThen(accountApi.getAccount(accountId)
                                 .doOnSuccess { accountJson ->
                                     if (accountRequest.willInvalidateToken()) authStateManager.askForAFreshToken()
                                     onlinePreferences.saveAccount(accountJson.toAccount(genders, countries))
                                 }
                                 .toCompletable())
    }

    override fun validateFields(account: AccountRequest): Completable {
        return accountApi.validateFields(account.toJson()).onErrorResumeNext(this::handleError)
    }

    override fun delete(accountId: String): Completable {
        return accountApi.delete(accountId)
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

    data class FieldValidationException(@SerializedName("err") val errors: List<FieldErrorJson>) : Exception()
    data class FieldErrorJson(val code: String, val message: String)
}

@VisibleForTesting
fun AccountRequest.willInvalidateToken() = storeId != null