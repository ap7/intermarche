package com.intermarche.moninter.data.network.loyalty

import com.google.gson.Gson
import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.ErrorJson
import com.intermarche.moninter.data.network.executeNoBodyApiResponse
import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.data.network.executeSafeApiResponse
import com.intermarche.moninter.data.network.loyalty.loyaltyRequest.IssueCardRequestJson
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.ServiceUnavailableException
import com.intermarche.moninter.domain.UnexpectedException
import com.intermarche.moninter.domain.loyalty.LoyaltyActivationOptin
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.domain.loyalty.LoyaltyIdentifiers
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyTosData
import com.intermarche.moninter.domain.loyalty.LoyaltyWallet
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.SingleSource
import java.net.HttpURLConnection.HTTP_UNAVAILABLE
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import retrofit2.Response

class NetworkLoyaltyRepository(
    private val loyaltyApi: LoyaltyApi,
    private val onlinePreferences: OnlinePreferences,
    private val gson: Gson,
    private val cache: Cache<LoyaltyState>,
    private val localPreferences: LocalPreferences
) : LoyaltyRepository {

    companion object {
        private val LOYALTY_INFO_ENDPOINT_MAINSTREAM = "loyalty_card/infos"
    }

    override fun getLoyaltyInfos(
        loyaltyIdentifiers: LoyaltyIdentifiers,
        dateTime: ZonedDateTime,
        forceLoad: Boolean,
        verifyCardStatus: Boolean,
        withCacheFallBack: Boolean
    ): Single<LoyaltyState> {
        val cacheKey = buildCacheKey(
            loyaltyIdentifiers.firstName,
            loyaltyIdentifiers.lastName,
            cardNumber = loyaltyIdentifiers.cardNumber
        )
        if (!forceLoad && !verifyCardStatus) {
            cache.get(cacheKey)?.let {
                return Single.just(it)
            }
        }

        return Single.fromCallable {
            createLoyaltyQuery(
                loyaltyIdentifiers.cardNumber,
                loyaltyIdentifiers.firstName,
                loyaltyIdentifiers.lastName,
                loyaltyIdentifiers.birthDate, dateTime
            )
        }
            .flatMap { request ->
                if (verifyCardStatus) {
                    loyaltyApi.checkCardStatus(LOYALTY_INFO_ENDPOINT_MAINSTREAM, request)
                } else {
                    loyaltyApi.getLoyaltyInfos(LOYALTY_INFO_ENDPOINT_MAINSTREAM, request)
                }
            }
            .map { response ->
                handleLoyaltyStateResponse(response)
            }.onErrorResumeNext {
                handleLoyaltyStateError(it, if (!withCacheFallBack) cacheKey else null)
            }
            .doOnSuccess {
                cache.put(cacheKey, it)
            }
    }

    private fun handleLoyaltyStateError(
        it: Throwable,
        cacheKey: String?
    ): SingleSource<out LoyaltyState> {
        return if (it is LoyaltyException) {
            Single.error<LoyaltyState>(it)
        } else {
            if (cacheKey == null) {
                Single.error(it)
            } else {
                cache.get(cacheKey)?.let {
                    Single.just(it)
                } ?: Single.error(it)
            }
        }
    }

    private fun handleLoyaltyStateResponse(response: Response<out LoyaltyResponse>): LoyaltyState {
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
        oldCartNumber: String?
    ): Result<Unit> {
        return executeNoBodyApiResponse {
            loyaltyApi.detachLoyaltyCardFromProfile(accountId)
        }.onSuccess {
            onlinePreferences.deleteLoyaltyCardFromLocalAccount()
            val cacheKey = buildCacheKey(firstName, lastName, oldCartNumber)
            cache.drop(cacheKey)
        }
    }

    private fun buildCacheKey(firstName: String?, lastName: String?, cardNumber: String?): String {
        return "$cardNumber:$firstName:$lastName"
    }

    override fun activateLoyaltyCard(
        accountNumber: String,
        attachCard: Boolean,
        activeCard: Boolean,
        optins: LoyaltyActivationOptin?,
        birthDate: LocalDate?,
        firstName: String?,
        lastName: String?,
        pdvId: String?,
        fidNumber: String?,
        email: String?,
        gender: Int?,
        address1: String?,
        address2: String?,
        address3: String?,
        address4: String?,
        tel: String?,
        mob: String?,
        tosData: List<LoyaltyTosData>?
    ): Completable {
        return loyaltyApi.activateLoyaltyCard(
            accountNumber,
            createLoyaltyActivationRequest(
                attachCard,
                activeCard,
                optins,
                birthDate,
                firstName,
                lastName,
                pdvId,
                fidNumber,
                email,
                gender,
                address1,
                address2,
                address3,
                address4,
                tel,
                mob,
                tosData
            )
        ).map {
            if (it.isSuccessful) {
                if (attachCard) localPreferences.requestLSCardUpdate()
            } else {
                error(it.message())
            }
        }.ignoreElement()
    }

    override suspend fun getWalletActivationUrl(customerId: String): Result<LoyaltyWallet> =
        executeSafeApiResponse {
            loyaltyApi.getWalletActivationUrl(customerId)
        }.map {
            LoyaltyWallet(
                it.redirectUrl,
                it.saveUrl
            )
        }

    override suspend fun getLoyaltyToken(customerId: String): Result<String> =
        executeSafeApiResponse {
            loyaltyApi.getTokenForWinningChallenges(customerId)
        }.map {
            it.encryptedLoyaltyCard
        }

    override suspend fun issueLoyaltyCard(
        accountId: String,
        cardNumber: String?,
        tosData: List<LoyaltyTosData>
    ): Result<Unit> {
        return executeSafeApiCall {
            loyaltyApi.issueLoyaltyCard(
                accountId,
                IssueCardRequestJson(
                    cardNumber,
                    if (tosData.isEmpty()) {
                        null
                    } else tosData.map {
                        it.toTosJson()
                    }
                )
            )
        }.mapCatching {
            it.cardNumber?.let { number ->
                onlinePreferences.saveLoyaltyCard(number)
            }
        }
    }
}

internal fun Response<*>.parseError(gson: Gson) =
    gson.fromJson(errorBody()!!.charStream(), ErrorJson::class.java)
