package com.intermarche.moninter.domain.account

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import io.reactivex.Completable
import io.reactivex.Single

interface AccountService {
    suspend fun validateCredentials(
        email: String,
        password: String?,
        recaptchaToken: String?
    ): Result<Unit>

    suspend fun createAccount(account: AccountRequest): Result<Unit>
    fun updateAccount(accountId: String, accountRequest: AccountRequest): Completable
    suspend fun updateAccountNew(
        accountId: String,
        accountRequest: AccountRequest
    ): Result<Unit>

    suspend fun updateSocialAccount(
        accountId: String,
        storeId: String,
        accountRequest: AccountRequest
    ): Result<Unit>

    fun fetchAccount(accountId: String): Single<Account>
    suspend fun delete(accountId: String): Result<Unit>
    fun getPELWalletUrl(accountId: String): Single<MeansOfPaymentResponse>
}

@Keep
data class MeansOfPaymentResponse(@SerializedName("redirectURL") val redirectURL: String)

class UpdateAccountException(
    val apiErrorMessage: String,
    val apiErrorCode: String,
    cause: Throwable
) : Exception(cause) {
    companion object {
        const val ERROR_LINKED = "erreur.synchro.compte.actif.impossible"
    }
}

class InvalidEmailException : Exception() {
    companion object {
        const val ERROR_CODE = "erreur.email.valide"
        const val ERROR_EMAIL_ALREADY_USED_CODE = "EMAIL_ALREADY_USED"
    }
}

class EmailDomainNotAcceptedException : Exception() {
    companion object {
        const val ERROR_CODE = "DISPOSABLE_EMAIL_NOT_ALLOWED"
    }
}

class EmailAlreadyUsedWithSocialAccountException : Exception() {
    companion object {
        const val ERROR_CODE = "EMAIL_ALREADY_USED_FOR_INCOMPLETE_ACCOUNT"
    }
}

class InvalidCardException : Exception() {
    companion object {
        const val ERROR_CARD_ALREADY_USED_CODE = "LOYALTY_CARD_ALREADY_ASSOCIATED"
    }
}

class AlreadyUsedEmailException : Exception()
