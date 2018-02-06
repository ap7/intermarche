package com.intermarche.moninter.data.network.loyalty

import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import org.threeten.bp.DateTimeException
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import timber.log.Timber


internal fun createLoyaltyQuery(loyaltyNumber: String, firstName: String, lastName: String, birthDate: LocalDate?, dateTime: ZonedDateTime): LoyaltyRequestJson {
    val parisDateTime = dateTime.withZoneSameInstant(ZONE_ID_PARIS)
    return LoyaltyRequestJson(LoyaltyRequestJson.HeaderJson(requestDate = parisDateTime.format(DateTimeFormatter.ofPattern("yyyyMMdd")),
                                                            requestTime = parisDateTime.format(DateTimeFormatter.ofPattern("HHmmss")),
                                                            loyaltyCode = "IF",
                                                            channel = "WEB",
                                                            lang = "FR",
                                                            processType = "3"),
                              LoyaltyRequestJson.ClientIdentificationJson(loyaltyNumber, lastName, firstName, birthDate?.toJson()))
}

internal fun LocalDate.toJson(): String = format(BIRTH_DATE_FORMATTER)
private val BIRTH_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd")

internal fun LoyaltyResponseJson.toLoyaltyState(): LoyaltyState = LoyaltyState(
        infos = LoyaltyState.Infos(loyaltyNumber = loyaltyNumber,
                                   visitsInProgress = visitsInProgress,
                                   minVisitsForBonus = minVisitsForBonus,
                                   currentBonusRate = currentBonusRate,
                                   currentBonus = currentBonus,
                                   balance = balance,
                                   storeId = storeId,
                                   dateTime = ZonedDateTime.parse(dateTime, DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                   balanceReset = getBalanceReset()),
        status = LoyaltyState.Status.OK
)

internal fun LoyaltyResponseJson.getBalanceReset(): LoyaltyState.BalanceReset? {
    if (!isResetPeriod || resetBalance == null || resetBalanceMeasuredDate == null || resetEndDate == null) return null

    return try {
        LoyaltyState.BalanceReset(
                amount = resetBalance,
                lastUpdateDate = DateFormatter.parse(resetBalanceMeasuredDate),
                endDate = DateFormatter.parse(resetEndDate)
        )
    } catch (e: DateTimeException) {
        Timber.e("Wrong date format for update or end date : ${this}", e)
        null
    }
}

internal fun LoyaltyResponseJson.ErrorJson.toException() = when (code) {
    1, 5, 9 -> LoyaltyException(LoyaltyException.Type.UNKNOWN_CARD)
    3 -> LoyaltyException(LoyaltyException.Type.CANCELED)
    4 -> LoyaltyException(LoyaltyException.Type.BAD_MATCHING)
    else -> Exception()
}

