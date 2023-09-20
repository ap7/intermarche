package com.intermarche.moninter.data.network.account.management

import androidx.annotation.Keep
import androidx.annotation.VisibleForTesting
import com.google.gson.Gson
import com.intermarche.moninter.data.network.ErrorJson
import com.intermarche.moninter.data.network.account.AccountApi
import com.intermarche.moninter.data.network.executeNoBodyApiResponse
import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.data.network.loyalty.toException
import com.intermarche.moninter.data.network.utils.GlobalNetworkErrorMapper
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.CaptchaErrorException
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
import com.intermarche.moninter.domain.account.signup.FieldValidationException
import com.intermarche.moninter.domain.account.wallet.MeansOfPaymentRequestJson
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.domain.store.SaveUserLoyaltyStoreInteractor
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.isPtFlavor
import com.intermarche.moninter.utils.runSuspendCatching
import io.reactivex.Single
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.rx2.await
import kotlinx.coroutines.withContext
import retrofit2.HttpException

class NetworkAccountService(
    private val accountApi: AccountApi,
    private val onlinePreferences: OnlinePreferences,
    private val saveLoyaltyStoreInteractor: SaveUserLoyaltyStoreInteractor,
    private val genders: List<Gender>,
    private val countries: List<Country>,
    private val gson: Gson,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : AccountService {

    companion object {
        private const val PEL_NOT_CONFIGURED_ERROR_CODE = "REFUSED"
        private const val ACCOUNT_PROFILE_NOT_FOUND_ERROR_CODE = "PROFILE_NOT_FOUND"
        private const val ACCOUNT_PROFILE_NOT_FOUND_ERROR_CODE_LEGACY = "erreur.identifiant.inconnu"
        private const val LOYALTY_RESPONSE_CODE = 207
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
                                ACCOUNT_PROFILE_NOT_FOUND_ERROR_CODE_LEGACY,
                            ),
                            ignoreCase = true,
                        ) != null
                    } ?: false

                Single.error(
                    if (isProfileError) {
                        AccountNotFoundException(throwable)
                    } else {
                        throwable
                    },
                )
            }
    }

    override suspend fun createAccount(
        account: AccountRequest,
        captchaToken: String?,
    ): Result<Unit> {
        return runSuspendCatching {
            accountApi.createAccount(
                account.toAccountCreationRequestJson(),
                captchaToken = captchaToken,
                captchaVersion = if (FeatureFlippingConfig.isRecaptchaEnterpriseEnabled()) {
                    CaptchaVersion.V3E.name
                } else {
                    CaptchaVersion.V2.name
                },
            )
        }.mapCatching {
            if (it.isSuccessful) {
                if (it.code() == LOYALTY_RESPONSE_CODE) {
                    throw it.body()?.toException(checkErrorList = true)
                        ?: LoyaltyException(LoyaltyException.Type.UNKNOWN_ERROR)
                } else {
                    Unit
                }
            } else {
                throw GlobalNetworkErrorMapper.handleError(HttpException(it))
            }
        }.recoverCatching {
            val throwable = handleAccountCreationError(it)
            throw throwable
        }
    }

    override suspend fun updateAccount(
        accountId: String,
        accountRequest: AccountRequest,
    ): Result<Unit> {
        return withContext(backgroundDispatcher) {
            if (isPtFlavor()) {
                executeSafeApiCall {
                    accountApi.updateAccountLegacy(
                        accountId,
                        accountRequest.toJson().copy(email = null),
                    )
                }.mapCatching {
                    val accountJson =
                        accountApi.getAccount(accountId).await()
                    onlinePreferences.saveAccount(accountJson.toDomain(genders, countries))
                }
            } else {
                executeSafeApiCall {
                    accountApi.updateAccountNew(
                        accountId,
                        accountRequest.toNewAccountJson(),
                    )
                }.mapCatching {
                    val account = it.toDomain(genders, countries)
                    onlinePreferences.saveAccount(account)
                }
            }
                .recoverCatching {
                    val throwable = wrapUpdateError(it)
                    throw throwable
                }
        }
    }

    override suspend fun updateSocialAccount(
        accountId: String,
        storeId: String,
        accountRequest: AccountRequest,
    ): Result<Unit> {
        return executeSafeApiCall {
            accountApi.updateSocialAccount(
                accountId,
                accountRequest.toNewAccountJson(
                    localStoreId = storeId,
                    withType = true,
                ),
            )
        }.mapCatching {
            val account = it.toDomain(genders, countries)
            onlinePreferences.saveAccount(account)
        }.recoverCatching {
            val throwable = wrapUpdateError(it)
            throw throwable
        }
    }

    override suspend fun validateCredentials(
        email: String,
        password: String?,
        recaptchaToken: String?,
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
                    accountApi.validateEmail(
                        email = email,
                        captchaToken = recaptchaToken,
                        captchaVersion = if (FeatureFlippingConfig.isRecaptchaEnterpriseEnabled()) {
                            CaptchaVersion.V3E.name
                        } else {
                            CaptchaVersion.V2.name
                        },
                    )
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
                    val errorCode = errorJson?.errors?.firstOrNull()?.code
                    val exception = when {
                        CaptchaErrorException.CaptchaErrorCodes.values()
                            .any { it.name == errorCode } -> CaptchaErrorException()

                        errorCode != null -> FieldValidationException(errorCode)
                        else -> UnexpectedException(throwable)
                    }
                    exception
                } catch (e: Exception) {
                    UnexpectedException(e)
                }
            }

            else -> throwable
        }
    }

    override suspend fun getPELWalletUrl(
        firstName: String,
        lastName: String,
        accountId: String,
        storeId: String,
    ): Result<String> {
        return executeSafeApiCall {
            accountApi.getPELWalletUrl(
                meansOfPaymentRequestJson = MeansOfPaymentRequestJson(
                    lastName = lastName,
                    firstName = firstName,
                    walletId = accountId,
                    storeId = storeId,
                ),
            )
        }.recoverCatching {
            val exception = if (it is BadRequestException) {
                Gson().fromJson(
                    it.errorBody,
                    ErrorJson::class.java,
                )?.errors?.firstOrNull()?.code?.let { code ->
                    if (code == PEL_NOT_CONFIGURED_ERROR_CODE) {
                        PaylineNotConfiguredException(null, it)
                    } else {
                        it
                    }
                } ?: it
            } else {
                it
            }
            throw exception
        }.map {
            it.redirectURL
        }
    }

    @Keep
    private enum class CaptchaVersion {
        V2, V3E
    }
}

@VisibleForTesting
fun AccountRequest.willInvalidateToken() = storeId != null
class AccountNotFoundException(baseError: Throwable) : Exception(baseError)
