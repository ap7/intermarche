package com.intermarche.moninter.data.network.account.management

import androidx.annotation.VisibleForTesting
import com.google.gson.Gson
import com.intermarche.moninter.data.network.ErrorJson
import com.intermarche.moninter.data.network.account.AccountApi
import com.intermarche.moninter.data.network.executeNoBodyApiResponse
import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.domain.ApiException
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.PaylineNotConfiguredException
import com.intermarche.moninter.domain.ServiceNotFoundException
import com.intermarche.moninter.domain.UnexpectedException
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.account.AccountRequest
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.AlreadyUsedEmailException
import com.intermarche.moninter.domain.account.EmailDomainNotAcceptedException
import com.intermarche.moninter.domain.account.InvalidCardException
import com.intermarche.moninter.domain.account.InvalidEmailException
import com.intermarche.moninter.domain.account.MeansOfPaymentResponse
import com.intermarche.moninter.domain.account.UpdateAccountException
import com.intermarche.moninter.domain.store.SaveUserLoyaltyStoreInteractor
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Completable
import io.reactivex.Single
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber

class NetworkAccountService(
    private val accountApi: AccountApi,
    private val onlinePreferences: OnlinePreferences,
    private val saveLoyaltyStoreInteractor: SaveUserLoyaltyStoreInteractor,
    private val genders: List<Gender>,
    private val countries: List<Country>,
    private val gson: Gson,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : AccountService {

    companion object {
        private const val PEL_NOT_CONFIGURED_ERROR_CODE = "PAYLINE_NOT_CONFIGURED"
        private const val ACCOUNT_PROFILE_NOT_FOUND_ERROR_CODE = "PROFILE_NOT_FOUND"
        private const val ACCOUNT_PROFILE_NOT_FOUND_ERROR_CODE_LEGACY = "erreur.identifiant.inconnu"
    }

    override fun fetchAccount(accountId: String): Single<Account> {
        return accountApi.getAccount(accountId)
            .map { it.toDomain(genders, countries) }
            .flatMap { account ->
                account.loyaltyCard?.storeId?.let { saveLoyaltyStoreInteractor.execute(it) }
                    ?.andThen(Single.just(account))
                    ?.onErrorResumeNext(Single.just(account))
                    ?: Single.just(account)
            }
            .doOnSuccess { account ->
                onlinePreferences.saveAccount(account)
            }.onErrorResumeNext { throwable ->
                val isProfileError =
                    (throwable as? ServiceNotFoundException)?.errorBody?.let { errorBody ->
                        errorBody.findAnyOf(
                            strings = listOf(
                                ACCOUNT_PROFILE_NOT_FOUND_ERROR_CODE,
                                ACCOUNT_PROFILE_NOT_FOUND_ERROR_CODE_LEGACY
                            ),
                            ignoreCase = true
                        ) != null
                    } ?: false

                Single.error(
                    if (isProfileError) AccountNotFoundException(throwable)
                    else throwable
                )
            }
    }

    override fun createAccount(account: AccountRequest): Completable {
        return accountApi.createAccount(account.toJson()).onErrorResumeNext {
            val throwable = handleAccountCreationError(it)
            Completable.error(throwable)
        }
    }

    override fun updateAccount(accountId: String, accountRequest: AccountRequest): Completable {
        return accountApi.updateAccount(accountId, accountRequest.toJson())
            .onErrorResumeNext {
                val throwable = wrapUpdateError(it)
                Completable.error(throwable)
            }
            .andThen(
                accountApi.getAccount(accountId)
                    .doOnSuccess { accountJson ->
                        onlinePreferences.saveAccount(accountJson.toDomain(genders, countries))
                    }
                    .ignoreElement()
            )
    }

    override suspend fun updateAccountNew(
        accountId: String,
        accountRequest: AccountRequest
    ): Result<Unit> {
        return executeSafeApiCall {
            accountApi.updateAccountNew(
                accountId,
                accountRequest.toNewAccountJson()
            )
        }.mapCatching {
            val account = it.toDomain(genders, countries)
            onlinePreferences.saveAccount(account)
        }.recoverCatching {
            val throwable = wrapUpdateError(it)
            throw throwable
        }
    }

    override suspend fun updateSocialAccount(
        accountId: String,
        storeId: String,
        accountRequest: AccountRequest
    ): Result<Unit> {
        return executeSafeApiCall {
            accountApi.updateSocialAccount(
                accountId,
                accountRequest.toNewAccountJson(
                    storeId
                )
            )
        }.mapCatching {
            val account = it.toDomain(genders, countries)
            onlinePreferences.saveAccount(account)
        }.recoverCatching {
            val throwable = wrapUpdateError(it)
            throw throwable
        }
    }

    private fun wrapUpdateError(throwable: Throwable): Throwable {
        (throwable as? ApiException)?.errorBody?.let { errorBody ->
            try {
                return gson.fromJson(
                    errorBody,
                    AccountErrorJson::class.java
                ).message?.let { apiMessage ->
                    UpdateAccountException(apiMessage, "", throwable)
                } ?: manageUpdateAccountError(throwable, errorBody)
            } catch (e: Exception) {
                Timber.w(e)
            }
        }
        return throwable
    }

    private fun manageUpdateAccountError(throwable: ApiException, errorBody: String): Throwable {
        return gson.fromJson(errorBody, AccountErrorWrapperJson::class.java)?.errors?.let {
            it.firstOrNull()?.let { errorJson ->
                val exception = when (errorJson.code) {
                    InvalidEmailException.ERROR_CODE -> InvalidEmailException()
                    InvalidCardException.ERROR_CARD_ALREADY_USED_CODE ->
                        InvalidCardException()
                    InvalidEmailException.ERROR_EMAIL_ALREADY_USED_CODE -> {
                        AlreadyUsedEmailException()
                    }
                    EmailDomainNotAcceptedException.ERROR_CODE -> {
                        EmailDomainNotAcceptedException()
                    }
                    else -> UpdateAccountException(
                        apiErrorMessage = errorJson.message ?: "",
                        apiErrorCode = errorJson.code ?: "",
                        cause = throwable
                    )
                }
                exception
            } ?: throwable
        } ?: throwable
    }

    override suspend fun validateCredentials(
        email: String,
        password: String?,
        recaptchaToken: String?
    ): Result<Unit> {
        return withContext(backgroundDispatcher) {
            executeNoBodyApiResponse {
                if (!FeatureFlippingConfig.isValidationMailEnabled()) {
                    val account = AccountRequestBuilder.createAccountRequest {
                        this.email = email
                        this.password = password
                    }
                    accountApi.validateFields(account.toJson(), captchaToken = recaptchaToken)
                } else {
                    accountApi.validateEmail(email, recaptchaToken)
                }
            }.recoverCatching {
                throw handleAccountCreationError(it)
            }
        }
    }

    override suspend fun delete(accountId: String): Result<Unit> {
        return executeSafeApiCall {
            accountApi.delete(accountId)
        }
    }

    private fun handleAccountCreationError(throwable: Throwable): Throwable {
        return when (throwable) {
            is BadRequestException -> {
                try {
                    val errorJson = gson.fromJson(throwable.errorBody, ErrorJson::class.java)
                    val exception = errorJson?.errors?.firstOrNull()?.code?.let {
                        FieldValidationException(it)
                    }
                    exception ?: UnexpectedException(throwable)
                } catch (e: Exception) {
                    UnexpectedException(e)
                }
            }
            else -> throwable
        }
    }

    data class FieldValidationException(val code: String) : Exception()

    override fun getPELWalletUrl(accountId: String): Single<MeansOfPaymentResponse> {
        return accountApi.getPELWalletUrl(accountId)
            .onErrorResumeNext { throwable ->
                val exception = if (throwable is BadRequestException) {
                    Gson().fromJson(
                        throwable.errorBody,
                        ErrorJson::class.java
                    )?.errors?.firstOrNull()?.code?.let {
                        if (it == PEL_NOT_CONFIGURED_ERROR_CODE) {
                            PaylineNotConfiguredException(null, throwable)
                        } else throwable
                    } ?: throwable
                } else throwable
                Single.error(exception)
            }
    }

    override suspend fun verifyPasswordUpdatable(accountId: String): Result<Unit> {
        return executeNoBodyApiResponse {
            accountApi.verifyAccountPasswordUpdatable(accountId)
        }
    }
}

@VisibleForTesting
fun AccountRequest.willInvalidateToken() = storeId != null
class AccountNotFoundException(baseError: Throwable) : Exception(baseError)
