@file:Suppress("TooManyFunctions")

package com.intermarche.moninter.data.network.loyalty

import com.intermarche.moninter.data.network.ErrorJson
import com.intermarche.moninter.data.network.loyalty.LoyaltyResponseExtendedJson.Companion.STATUS_CARD_OPERATIONAL
import com.intermarche.moninter.data.network.loyalty.LoyaltyResponseExtendedJson.OperationBalance
import com.intermarche.moninter.data.network.loyalty.loyaltyRequest.ClientIdentificationJson
import com.intermarche.moninter.data.network.loyalty.loyaltyRequest.HeaderJsonMainstream
import com.intermarche.moninter.data.network.loyalty.loyaltyRequest.LoyaltyRequestJson
import com.intermarche.moninter.data.network.loyalty.loyaltyRequest.TosJson
import com.intermarche.moninter.data.util.AppVariantConfig
import com.intermarche.moninter.data.util.isPTFlavor
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.CHECK
import com.intermarche.moninter.domain.loyalty.LoyaltyState.StickersBalance
import com.intermarche.moninter.domain.loyalty.LoyaltyTosData
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.toLocalDate
import org.threeten.bp.DateTimeException
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import timber.log.Timber

internal fun createLoyaltyQuery(
    loyaltyNumber: String,
    firstName: String,
    lastName: String,
    birthDate: LocalDate?,
    dateTime: ZonedDateTime
): LoyaltyRequestJson {
    val parisDateTime = dateTime.withZoneSameInstant(ZONE_ID_PARIS)
    return LoyaltyRequestJson(
        HeaderJsonMainstream(
            requestDate = parisDateTime.format(DateTimeFormatter.ofPattern("yyyyMMdd")),
            requestTime = parisDateTime.format(DateTimeFormatter.ofPattern("HHmmss")),
            loyaltyCode = AppVariantConfig.loyaltyCode,
            channel = "WEB",
            lang = AppVariantConfig.loyaltyLang,
            processType = "3"
        ),
        ClientIdentificationJson(
            loyaltyNumber,
            lastName,
            firstName,
            birthDate?.toJson(false),
            AppVariantConfig.loyaltyCountryCode,
            "IM"
        )
    )
}

internal fun LocalDate.toJson(legacy: Boolean): String =
    format(if (legacy) BIRTH_DATE_FORMATTER_LEGACY else BIRTH_DATE_FORMATTER)

private val BIRTH_DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy")
private val BIRTH_DATE_FORMATTER_LEGACY = DateTimeFormatter.ofPattern("yyyy-MM-dd")

internal fun LoyaltyResponse.toLoyaltyState(isPTFlavor: Boolean = isPTFlavor()): LoyaltyState =
    when (this) {
        is LoyaltyResponseExtendedJson -> LoyaltyState(
            infos = LoyaltyState.Infos(
                loyaltyNumber = loyaltyNumber,
                visitsInProgress = visitsInProgress,
                minVisitsForBonus = 4, // Don't trust the service !
                balance = if (isPTFlavor) totalBalancePT ?: balance else balance,
                storeId = storeId,
                dateTime = ZonedDateTime.parse(dateTime, DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                bonusSentence = bonusSentence,
                balanceReset = getBalanceReset(),
                operational = cardStatus == STATUS_CARD_OPERATIONAL,
                stickersBalances = operationsBalances?.map { it.toDomain() } ?: emptyList(),
                balanceList = if (isPTFlavor) this.getListBalance() else emptyList()
            ),
            status = LoyaltyState.Status.OK
        )
        is LoyaltyResponseMinimumJson -> LoyaltyState(
            infos = LoyaltyState.Infos(
                loyaltyNumber = loyaltyNumber,
                storeId = storeId,
                operational = cardStatus == STATUS_CARD_OPERATIONAL,
                balance = 0,
                dateTime = ZonedDateTime.now(),
                balanceReset = null,
                minVisitsForBonus = 4,
                visitsInProgress = 0,
                bonusSentence = null,
                stickersBalances = emptyList()
            ),
            status = CHECK
        )
    }

internal fun LoyaltyResponseExtendedJson.getListBalance(): List<LoyaltyState.LoyaltyBalance> {
    val mutableList: MutableList<LoyaltyState.LoyaltyBalance> = mutableListOf()
    mutableList.addAll(
        this.balanceAvailable?.mapNotNull {
            it.toLoyaltyBalance()
        }?.sortedBy { it.loyaltyChannel.order } ?: emptyList()
    )

    mutableList.addAll(
        this.pendingBalances?.mapNotNull {
            it.toLoyaltyBalance()
        }?.sortedBy { it.loyaltyChannel.order } ?: emptyList()
    )

    mutableList.addAll(
        this.deferredBalances?.mapNotNull {
            it.toLoyaltyBalance()
        }?.sortedBy { it.loyaltyChannel.order } ?: emptyList()
    )
    return mutableList.toList()
}

private fun LoyaltyResponseExtendedJson.BalanceAvailable.toLoyaltyBalance():
    LoyaltyState.LoyaltyBalance.Available? {
    val channel = this.channelCode?.toLoyaltyChannel()
    return if (channel == null || this.balance == null) null else {
        LoyaltyState.LoyaltyBalance.Available(
            value = this.balance,
            loyaltyChannel = channel
        )
    }
}

private fun LoyaltyResponseExtendedJson.PendingBalances.toLoyaltyBalance():
    LoyaltyState.LoyaltyBalance.Pending? {
    val channel = this.channelCode?.toLoyaltyChannel()
    val startDateZonedDateTime = this.startDate?.toDateLoyalty()
    return if (channel == null || startDateZonedDateTime == null || this.balance == null) null
    else {
        LoyaltyState.LoyaltyBalance.Pending(
            value = this.balance,
            loyaltyChannel = channel,
            startDate = startDateZonedDateTime
        )
    }
}

@Suppress("ComplexCondition")
private fun LoyaltyResponseExtendedJson.DeferredBalances.toLoyaltyBalance():
    LoyaltyState.LoyaltyBalance.Deferred? {
    val channel = this.channelCode?.toLoyaltyChannel()
    val startDateZonedDateTime = this.startDate?.toDateLoyalty()
    val endDateZonedDateTime = this.endDate?.toDateLoyalty()
    return if (channel == null ||
        startDateZonedDateTime == null ||
        endDateZonedDateTime == null ||
        this.balance == null
    )
        null else {
        LoyaltyState.LoyaltyBalance.Deferred(
            value = this.balance,
            loyaltyChannel = channel,
            startDate = startDateZonedDateTime,
            endDate = endDateZonedDateTime
        )
    }
}

internal fun String?.toLoyaltyChannel(): LoyaltyState.LoyaltyChannel? {
    return when {
        isNullOrBlank() -> LoyaltyState.LoyaltyChannel.COMMON
        this == "PDV" -> LoyaltyState.LoyaltyChannel.PDV
        this == "POC" -> LoyaltyState.LoyaltyChannel.POSTO
        else -> null
    }
}

internal fun LoyaltyResponseExtendedJson.getBalanceReset(): LoyaltyState.BalanceReset? {
    if (!isResetPeriod ||
        resetBalance == null ||
        resetBalanceMeasuredDate == null ||
        resetEndDate == null
    ) return null

    return try {
        LoyaltyState.BalanceReset(
            amount = resetBalance,
            lastUpdateDate = LocalDate.parse(resetBalanceMeasuredDate, DateTimeFormatter.ISO_DATE),
            endDate = LocalDate.parse(resetEndDate, DateTimeFormatter.ISO_DATE)
        )
    } catch (e: DateTimeException) {
        Timber.e("Wrong date format for update or end date : $this", e)
        null
    }
}

internal fun ErrorJson.toException(checkErrorList: Boolean = false) =
    when (if (checkErrorList) errors?.firstOrNull()?.code else code) {
        "CARD_INVALID" -> LoyaltyException(LoyaltyException.Type.CARD_INVALID)
        "LOYALTY_CARD_ALREADY_ASSOCIATED" ->
            LoyaltyException(LoyaltyException.Type.LOYALTY_CARD_ALREADY_ASSOCIATED)
        "CARD_OUTDATED" -> LoyaltyException(LoyaltyException.Type.CARD_OUTDATED)
        "CARD_RESILATED" -> LoyaltyException(LoyaltyException.Type.CARD_RESILATED)
        "BIN_INVALID" -> LoyaltyException(LoyaltyException.Type.BIN_INVALID)
        "INVALID_CARD_STATUS" -> LoyaltyException(LoyaltyException.Type.INVALID_CARD_STATUS)
        "LOYALTY_CLOSED_STORE" -> LoyaltyException(LoyaltyException.Type.LOYALTY_CLOSED_STORE)
        "INVALID-USER-DATA", "USER_INFO_INCORRECT" ->
            LoyaltyException(LoyaltyException.Type.BAD_MATCHING)
        else -> LoyaltyException(LoyaltyException.Type.UNKNOWN_ERROR)
    }

internal fun LoyaltyTosData.toTosJson(): TosJson = TosJson(
    code = code,
    agreementDate = dateOfAcceptation.toLocalDate(DateFormatter.formatter)
        .format(DateFormatter.communityDateFormatter)
        .toString(),
    versionId = version
)

internal fun OperationBalance.toDomain() = StickersBalance(
    code = code,
    balance = balance,
    dateTime = if (dateTime != null)
        ZonedDateTime.parse(dateTime, DateTimeFormatter.ISO_OFFSET_DATE_TIME)
    else null
)

internal fun String.toDateLoyalty(): ZonedDateTime? {
    return kotlin.runCatching {
        ZonedDateTime.parse(
            "${this}T00:00:00Z", DateTimeFormatter.ISO_OFFSET_DATE_TIME
        )
    }.getOrNull()
}
