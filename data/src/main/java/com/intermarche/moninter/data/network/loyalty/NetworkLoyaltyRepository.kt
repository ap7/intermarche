package com.intermarche.moninter.data.network.loyalty

import com.google.gson.Gson
import com.intermarche.moninter.data.network.account.AccountRequestBuilder
import com.intermarche.moninter.data.network.account.AccountService
import com.intermarche.moninter.data.network.loyalty.LoyaltyApi.Query
import com.intermarche.moninter.data.network.loyalty.LoyaltyApi.Query.ClientIdentification
import com.intermarche.moninter.data.network.loyalty.LoyaltyApi.Query.Header
import com.intermarche.moninter.data.network.loyalty.LoyaltyApi.Response
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.BalanceReset
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.Logger
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import io.reactivex.Completable
import io.reactivex.Single
import org.threeten.bp.DateTimeException
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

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
                            gson.fromJson(response.errorBody()!!.charStream(), LoyaltyApi.Errors::class.java).errors.first()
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

private fun createLoyaltyQuery(loyaltyNumber: String, firstName: String, lastName: String, birthDate: String?, dateTime: ZonedDateTime): Query {
    val parisDateTime = dateTime.withZoneSameInstant(ZONE_ID_PARIS)
    return Query(Header(requestDate = parisDateTime.format(DateTimeFormatter.ofPattern("yyyyMMdd")),
                        requestTime = parisDateTime.format(DateTimeFormatter.ofPattern("HHmmss")),
                        loyaltyCode = "IF",
                        channel = "WEB",
                        lang = "FR",
                        processType = "3"),
                 ClientIdentification(loyaltyNumber, lastName, firstName, birthDate))
}

fun LoyaltyApi.Response.toLoyaltyState(): LoyaltyState {
    val balanceReset = getBalanceReset(resetBalanceMeasuredDate, resetEndDate, resetBalance)

    return LoyaltyState(
            infos = LoyaltyState.Infos(loyaltyNumber = loyaltyNumber,
                                       visitsInProgress = visitsInProgress,
                                       minVisitsForBonus = minVisitsForBonus,
                                       currentBonusRate = currentBonusRate,
                                       currentBonus = currentBonus,
                                       balance = balance,
                                       storeId = storeId,
                                       dateTime = ZonedDateTime.parse(dateTime, DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                       balanceReset = balanceReset),
            status = LoyaltyState.Status.OK
    )
}

private fun Response.getBalanceReset(resetBalanceMeasuredDate: String?, resetEndDate: String?, resetBalance: Int?): BalanceReset? {
    if (resetBalance == null || resetBalanceMeasuredDate == null || resetEndDate == null) return null

    return try {
        BalanceReset(
                amount = resetBalance,
                updatedAt = DateFormatter.parse(resetBalanceMeasuredDate),
                endDate = DateFormatter.parse(resetEndDate)
        )
    } catch (e: DateTimeException) {
        Logger.e(e) { "Wrong date format for update or end date : ${this}" }
        null
    }
}
