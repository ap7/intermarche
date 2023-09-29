package com.intermarche.moninter.data.network.loyalty

import androidx.annotation.Keep
import com.google.gson.Gson
import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.ErrorJson
import com.intermarche.moninter.data.network.executeNoBodyApiResponse
import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.data.network.executeSafeApiResponse
import com.intermarche.moninter.data.network.loyalty.loyaltyRequest.IssueCardRequestJson
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.ServiceUnavailableException
import com.intermarche.moninter.domain.UnexpectedException
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.loyalty.LoyaltyDataEncrypted
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.domain.loyalty.LoyaltyIdentifiers
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyTosData
import com.intermarche.moninter.domain.loyalty.LoyaltyWallet
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.utils.runSuspendCatching
import io.reactivex.Single
import io.reactivex.SingleSource
import org.threeten.bp.ZonedDateTime
import retrofit2.Response
import java.net.HttpURLConnection.HTTP_UNAVAILABLE

class NetworkLoyaltyRepository(
    private val loyaltyApi: LoyaltyApi,
    private val onlinePreferences: OnlinePreferences,
    private val gson: Gson,
    private val cacheLoyaltyState: Cache<LoyaltyState>,
    private val cacheLoyaltyEncrypted: Cache<LoyaltyDataEncrypted>,
    private val exceptionReporter: ExceptionReporter,
) : LoyaltyRepository {

    companion object {
        private val LOYALTY_INFO_ENDPOINT_MAINSTREAM = "loyalty_card/infos"
    }

    override fun getLoyaltyInfos(
        loyaltyIdentifiers: LoyaltyIdentifiers,
        dateTime: ZonedDateTime,
        forceLoad: Boolean,
        withCacheFallBack: Boolean,
    ): Single<LoyaltyState> {
        val cacheKey = buildCacheKey(
            loyaltyIdentifiers.firstName,
            loyaltyIdentifiers.lastName,
            cardNumber = loyaltyIdentifiers.cardNumber,
        )
        if (!forceLoad) {
            cacheLoyaltyState.get(cacheKey)?.let {
                return Single.just(it)
            }
        }

        return Single.fromCallable {
            createLoyaltyQuery(
                loyaltyIdentifiers.cardNumber,
                loyaltyIdentifiers.firstName,
                loyaltyIdentifiers.lastName,
                loyaltyIdentifiers.birthDate,
                dateTime,
            )
        }
            .flatMap { request ->
                loyaltyApi.getLoyaltyInfos(LOYALTY_INFO_ENDPOINT_MAINSTREAM, request)
            }
            .map { response ->
                handleLoyaltyStateResponse(response)
            }.onErrorResumeNext {
                handleLoyaltyStateError(it, if (!withCacheFallBack) cacheKey else null)
            }
            .doOnSuccess {
                cacheLoyaltyState.put(cacheKey, it)
            }
    }

    private fun handleLoyaltyStateError(
        it: Throwable,
        cacheKey: String?,
    ): SingleSource<out LoyaltyState> {
        return if (it is LoyaltyException) {
            Single.error<LoyaltyState>(it)
        } else {
            if (cacheKey == null) {
                Single.error(it)
            } else {
                cacheLoyaltyState.get(cacheKey)?.let {
                    Single.just(it)
                } ?: Single.error(it)
            }
        }
    }

    @Suppress("ThrowsCount")
    private fun handleLoyaltyStateResponse(response: Response<LoyaltyResponseExtendedJson>): LoyaltyState {
        return when {
            response.isSuccessful -> {
                response.body()?.toLoyaltyState()
                    ?: throw UnexpectedException("Body null")
            }

            response.code() == HTTP_UNAVAILABLE -> throw ServiceUnavailableException()
            else -> throw response.parseError(gson).toException()
        }
    }

    override suspend fun deleteLoyaltyCard(
        accountId: String,
        firstName: String?,
        lastName: String?,
        oldCartNumber: String?,
    ): Result<Unit> {
        return executeNoBodyApiResponse {
            loyaltyApi.detachLoyaltyCardFromProfile(accountId)
        }.onSuccess {
            onlinePreferences.deleteLoyaltyCardFromLocalAccount()
            val cacheKey = buildCacheKey(firstName, lastName, oldCartNumber)
            cacheLoyaltyState.drop(cacheKey)
        }
    }

    private fun buildCacheKey(firstName: String?, lastName: String?, cardNumber: String?): String {
        return "$cardNumber:$firstName:$lastName"
    }

    override suspend fun getWalletActivationUrl(customerId: String): Result<LoyaltyWallet> =
        executeSafeApiResponse {
            loyaltyApi.getWalletActivationUrl(customerId)
        }.map {
            LoyaltyWallet(
                it.redirectUrl,
                it.saveUrl,
            )
        }

    override suspend fun getLoyaltyData(account: Account): Result<LoyaltyDataEncrypted> {
        runSuspendCatching {
            val cacheKey =
                "${account.loyaltyCard?.cardNumber}:${account.firstName}:${account.email}"
            return cacheLoyaltyEncrypted.get(cacheKey)?.let {
                Result.success(it)
            } ?: kotlin.run {
                val id = account.id ?: return Result.failure(Throwable("No ID found"))
                executeSafeApiResponse {
                    loyaltyApi.getTokenForWinningChallenges(id)
                }.mapCatching {
                    it.toDomain() ?: kotlin.run {
                        val exception = NoLoyaltyEncryptedFieldsException(
                            "Missing mandatory fields exception for account ${account.id} : $it",
                        )
                        exceptionReporter.reportException(exception)
                        throw exception
                    }
                }.onSuccess {
                    cacheLoyaltyEncrypted.put(cacheKey, it)
                }
            }
        }
    }

    override suspend fun issueLoyaltyCard(
        accountId: String,
        cardNumber: String?,
        tosData: List<LoyaltyTosData>,
    ): Result<Unit> {
        return executeSafeApiCall {
            loyaltyApi.issueLoyaltyCard(
                accountId,
                IssueCardRequestJson(
                    cardNumber,
                    if (tosData.isEmpty()) {
                        null
                    } else {
                        tosData.map {
                            it.toTosJson()
                        }
                    },
                ),
            )
        }.mapCatching {
            it.cardNumber?.let { number ->
                onlinePreferences.saveLoyaltyCard(number)
            }
            Unit
        }.recoverCatching { throwable ->
            val error = if (throwable is BadRequestException) {
                kotlin.runCatching {
                    Gson().fromJson(
                        throwable.errorBody,
                        ErrorJson::class.java,
                    ).toException(true)
                }.getOrElse { throwable }
            } else {
                throwable
            }
            throw error
        }
    }
}

internal fun Response<*>.parseError(gson: Gson) =
    gson.fromJson(errorBody()!!.charStream(), ErrorJson::class.java)

@Keep
class NoLoyaltyEncryptedFieldsException(session: String) : IllegalStateException(session)
