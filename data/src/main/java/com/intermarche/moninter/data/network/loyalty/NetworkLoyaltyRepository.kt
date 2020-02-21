package com.intermarche.moninter.data.network.loyalty

import com.google.gson.Gson
import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.ServiceUnavailableException
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.loyalty.*
import io.reactivex.Completable
import io.reactivex.Single
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import retrofit2.Response
import java.lang.Exception
import java.net.HttpURLConnection.HTTP_UNAVAILABLE

class NetworkLoyaltyRepository(private val loyaltyApi: LoyaltyApi,
                               private val gson: Gson,
                               private val accountService: AccountService,
                               private val cache: Cache<LoyaltyState>,
                               private val isFeatureLsCardEnabled: Boolean,
                               private val localPreferences: LocalPreferences) : LoyaltyRepository {

    companion object {
        private val LOYALTY_INFO_ENDPOINT_LEGACY = "cardbonusinfo2"
        private val LOYALTY_INFO_ENDPOINT_MAINSTREAM = "loyalty_card/infos"
    }

    override fun getLoyaltyInfos(loyaltyNumber: String, firstName: String, lastName: String, dateTime: ZonedDateTime, forceLoad: Boolean): Single<LoyaltyState> {
        return getLoyaltyInfos(loyaltyNumber, firstName, lastName, null, dateTime, forceLoad)
    }

    override fun deleteLoyaltyCard(accountId: String, firstName: String?, lastName: String?, oldCartNumber: String?): Completable {
        return accountService
                .updateAccount(accountId, AccountRequestBuilder.createAccount { loyaltyCardNumber = "" })
                .doOnComplete {
                    val cacheKey = buildCacheKey(firstName, lastName, oldCartNumber)
                    cache.drop(cacheKey)
                }
    }

    override fun verifyLoyaltyCard(quadruplet: Quadruplet, dateTime: ZonedDateTime): Single<Boolean> {
        return getLoyaltyInfos(quadruplet.cardNumber, quadruplet.firstName, quadruplet.lastName, quadruplet.birthDate, dateTime, true).map {
            if (isFeatureLsCardEnabled) {
                it.infos?.operational?.let { ope ->
                    ope
                } ?: error("loyalty state not resolved.")
            } else {
                true
            }
        }
    }

    private fun buildCacheKey(firstName: String?, lastName: String?, cardNumber: String?): String {
        return "$cardNumber:$firstName:$lastName"
    }

    private fun getLoyaltyInfos(loyaltyNumber: String, firstName: String, lastName: String, birthDate: LocalDate?, dateTime: ZonedDateTime, forceLoad: Boolean): Single<LoyaltyState> {
        val cacheKey = buildCacheKey(firstName, lastName, cardNumber = loyaltyNumber)
        if (!forceLoad) {
            cache.get(cacheKey)?.let {
                return Single.just(it)
            }
        }

        return Single.fromCallable { createLoyaltyQuery(isFeatureLsCardEnabled, loyaltyNumber, firstName, lastName, birthDate, dateTime) }
                .flatMap { request ->
                    if (isFeatureLsCardEnabled) loyaltyApi.getLoyaltyInfos(LOYALTY_INFO_ENDPOINT_MAINSTREAM, request)
                    else loyaltyApi.getLoyaltyInfos(LOYALTY_INFO_ENDPOINT_LEGACY, request)
                }
                .map { response ->
                    when {
                        response.isSuccessful -> response.body()!!.toLoyaltyState()
                        response.code() == HTTP_UNAVAILABLE -> throw ServiceUnavailableException()
                        else -> {
                            if (isFeatureLsCardEnabled) {
                                throw response.parseError(gson).toException()
                            } else {
                                throw response.parseErrorLegacy(gson).toException()
                            }
                        }
                    }
                }.onErrorResumeNext {
                    if (it is LoyaltyException) {
                        Single.error<LoyaltyState>(it)
                    } else {
                        cache.get(cacheKey)?.let {
                            Single.just(it)
                        } ?: Single.error(it)
                    }
                }
                .doOnSuccess {
                    cache.put(cacheKey, it)
                }
    }

    override fun activateLoyaltyCard(accountNumber: String, attachCard: Boolean, activeCard: Boolean, optins: LoyaltyActivationOptin?, birthDate: LocalDate?, firstName: String?, lastName: String?, pdvId: String?, fidNumber: String?): Completable {
        return loyaltyApi.activateLoyaltyCard(accountNumber, createLoyaltyActivationRequest(attachCard, activeCard, optins, birthDate, firstName, lastName, pdvId, fidNumber)).map {
            if (it.isSuccessful) {
                if (attachCard) localPreferences.requestLSCardUpdate()
            } else {
                error(it.message())
            }
        }.toCompletable()
    }
}

internal fun Response<*>.parseErrorLegacy(gson: Gson) = gson.fromJson(errorBody()!!.charStream(), LoyaltyResponseJson.ErrorJson::class.java)
internal fun Response<*>.parseError(gson: Gson) = gson.fromJson(errorBody()!!.charStream(), LoyaltyResponseJson.ErrorJsonLegacy::class.java)
