package com.intermarche.moninter.data.network.loyalty

import com.google.gson.Gson
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import io.reactivex.Completable
import io.reactivex.Single
import org.threeten.bp.ZonedDateTime

class NetworkLoyaltyRepository(private val loyaltyApi: LoyaltyApi,
                               private val gson: Gson,
                               private val accountService: AccountService,
                               private val onlinePreferences: OnlinePreferences) : LoyaltyRepository {


    override fun getLoyaltyInfos(loyaltyNumber: String, firstName: String, lastName: String, dateTime: ZonedDateTime): Single<LoyaltyState> {
        return Single.fromCallable { createLoyaltyQuery(loyaltyNumber, firstName, lastName, null, dateTime) }
                .flatMap(loyaltyApi::getLoyaltyInfos)
                .map { response ->
                    if (response.isSuccessful) {
                        response.body()!!.toLoyaltyState()
                    } else {
                        val error = try {
                            gson.fromJson(response.errorBody()!!.charStream(), LoyaltyResponseJson.ErrorsJson::class.java).errors.first()
                        } catch (e: Exception) {
                            throw LoyaltyException(LoyaltyException.Type.UNKNOWN)
                        }
                        when (error.code) {
                            3 -> throw LoyaltyException(LoyaltyException.Type.CANCELED)
                            4 -> throw LoyaltyException(LoyaltyException.Type.BAD_MATCHING)
                            else -> throw LoyaltyException(LoyaltyException.Type.UNKNOWN)
                        }

                    }
                }
    }

    override fun deleteLoyaltyCard(accountId: String): Completable {
        return accountService
                .updateAccount(accountId, AccountRequestBuilder.createAccount { loyaltyCardNumber = "" })
                .andThen(accountService.getAccount(accountId))
                .doOnSuccess(onlinePreferences::saveAccount)
                .toCompletable()
    }
}
