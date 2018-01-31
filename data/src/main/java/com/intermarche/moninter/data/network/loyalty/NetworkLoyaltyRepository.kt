package com.intermarche.moninter.data.network.loyalty

import com.google.gson.Gson
import com.intermarche.moninter.data.network.ServiceUnavailableException
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.Quadruplet
import io.reactivex.Completable
import io.reactivex.Single
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import retrofit2.Response
import java.net.HttpURLConnection.HTTP_UNAVAILABLE

class NetworkLoyaltyRepository(private val loyaltyApi: LoyaltyApi,
                               private val gson: Gson,
                               private val accountService: AccountService,
                               private val onlinePreferences: OnlinePreferences) : LoyaltyRepository {

    override fun getLoyaltyInfos(loyaltyNumber: String, firstName: String, lastName: String, dateTime: ZonedDateTime): Single<LoyaltyState> {
        return getLoyaltyInfos(loyaltyNumber, firstName, lastName, null, dateTime)
    }

    override fun deleteLoyaltyCard(accountId: String): Completable {
        return accountService
                .updateAccount(accountId, AccountRequestBuilder.createAccount { loyaltyCardNumber = "" })
                .andThen(accountService.getAccount(accountId))
                .doOnSuccess(onlinePreferences::saveAccount)
                .toCompletable()
    }

    override fun verifyLoyaltyCard(quadruplet: Quadruplet, dateTime: ZonedDateTime): Completable {
        return getLoyaltyInfos(quadruplet.cardNumber, quadruplet.firstName, quadruplet.lastName, quadruplet.birthDate, dateTime).toCompletable()
    }

    private fun getLoyaltyInfos(loyaltyNumber: String, firstName: String, lastName: String, birthDate: LocalDate?, dateTime: ZonedDateTime): Single<LoyaltyState> {
        return Single.fromCallable { createLoyaltyQuery(loyaltyNumber, firstName, lastName, birthDate, dateTime) }
                .flatMap(loyaltyApi::getLoyaltyInfos)
                .map { response ->
                    when {
                        response.isSuccessful -> response.body()!!.toLoyaltyState()
                        response.code() == HTTP_UNAVAILABLE -> throw ServiceUnavailableException()
                        else -> throw response.parseError(gson).toException()
                    }
                }
    }
}

internal fun Response<*>.parseError(gson: Gson) = gson.fromJson(errorBody()!!.charStream(), LoyaltyResponseJson.ErrorJson::class.java)
