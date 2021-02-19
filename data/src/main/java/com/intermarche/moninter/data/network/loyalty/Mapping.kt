package com.intermarche.moninter.data.network.loyalty

import com.intermarche.moninter.data.network.ErrorJson
import com.intermarche.moninter.data.network.account.management.OPTIN_EMAIL
import com.intermarche.moninter.data.network.account.management.OPTIN_GROUPEMENT
import com.intermarche.moninter.data.network.account.management.OPTIN_MAIL
import com.intermarche.moninter.data.network.account.management.OPTIN_PHONE
import com.intermarche.moninter.data.network.account.management.OPTIN_SHARE
import com.intermarche.moninter.data.network.account.management.OPTIN_SMS
import com.intermarche.moninter.data.network.loyalty.LoyaltyResponseExtendedJson.Companion.STATUS_CARD_OPERATIONAL
import com.intermarche.moninter.data.network.loyalty.LoyaltyResponseExtendedJson.OperationBalance
import com.intermarche.moninter.data.network.loyalty.loyaltyRequest.ClientIdentificationJson
import com.intermarche.moninter.data.network.loyalty.loyaltyRequest.ClientIdentificationJsonLegacy
import com.intermarche.moninter.data.network.loyalty.loyaltyRequest.HeaderJsonLegacy
import com.intermarche.moninter.data.network.loyalty.loyaltyRequest.HeaderJsonMainstream
import com.intermarche.moninter.data.network.loyalty.loyaltyRequest.LoyaltyRequestJson
import com.intermarche.moninter.domain.loyalty.LoyaltyActivationOptin
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.CHECK
import com.intermarche.moninter.domain.loyalty.LoyaltyState.StickersBalance
import com.intermarche.moninter.domain.loyalty.LoyaltyTosData
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import org.threeten.bp.DateTimeException
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import timber.log.Timber


internal fun createLoyaltyQuery(isFeatureLsCardEnabled: Boolean, loyaltyNumber: String, firstName: String, lastName: String, birthDate: LocalDate?, dateTime: ZonedDateTime): LoyaltyRequestJson {
    val parisDateTime = dateTime.withZoneSameInstant(ZONE_ID_PARIS)
    return LoyaltyRequestJson(
            if (isFeatureLsCardEnabled) HeaderJsonMainstream(requestDate = parisDateTime.format(DateTimeFormatter.ofPattern("yyyyMMdd")),
                                                             requestTime = parisDateTime.format(DateTimeFormatter.ofPattern("HHmmss")),
                                                             loyaltyCode = "IF",
                                                             channel = "WEB",
                                                             lang = "FR",
                                                             processType = "3")
            else HeaderJsonLegacy(requestDate = parisDateTime.format(DateTimeFormatter.ofPattern("yyyyMMdd")),
                                  requestTime = parisDateTime.format(DateTimeFormatter.ofPattern("HHmmss")),
                                  loyaltyCode = "IF",
                                  channel = "WEB",
                                  lang = "FR",
                                  processType = "3"),
            if (isFeatureLsCardEnabled)
                ClientIdentificationJson(loyaltyNumber, lastName, firstName, birthDate?.toJson(false), "FR", "IM")
            else ClientIdentificationJsonLegacy(loyaltyNumber, lastName, firstName, birthDate?.toJson(true))
    )

}

internal fun LocalDate.toJson(legacy: Boolean): String = format(if (legacy) BIRTH_DATE_FORMATTER_LEGACY else BIRTH_DATE_FORMATTER)
private val BIRTH_DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy")
private val BIRTH_DATE_FORMATTER_LEGACY = DateTimeFormatter.ofPattern("yyyy-MM-dd")

internal fun LoyaltyResponse.toLoyaltyState(featureLsCardEnabled: Boolean): LoyaltyState =
        when (this) {
            is LoyaltyResponseExtendedJson -> LoyaltyState(
                    infos = LoyaltyState.Infos(
                            loyaltyNumber = loyaltyNumber,
                            visitsInProgress = visitsInProgress,
                            minVisitsForBonus = 4, // Don't trust the service !
                            balance = balance,
                            storeId = storeId,
                            dateTime = ZonedDateTime.parse(dateTime, DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                            bonusSentence = bonusSentence,
                            balanceReset = getBalanceReset(),
                            operational = if (featureLsCardEnabled) cardStatus == STATUS_CARD_OPERATIONAL else true,
                            stickersBalances = operationsBalances?.map { it.toDomain() }?: emptyList()),
                    status = LoyaltyState.Status.OK)
            is LoyaltyResponseMinimumJson -> LoyaltyState(infos = LoyaltyState.Infos(
                    loyaltyNumber = loyaltyNumber,
                    storeId = storeId,
                    operational = if (featureLsCardEnabled) cardStatus == STATUS_CARD_OPERATIONAL else true,
                    balance = 0,
                    dateTime = ZonedDateTime.now(),
                    balanceReset = null,
                    minVisitsForBonus = 4,
                    visitsInProgress = 0,
                    bonusSentence = null,
                    stickersBalances = emptyList()
            ), status = CHECK)
        }


internal fun LoyaltyResponseExtendedJson.getBalanceReset(): LoyaltyState.BalanceReset? {
    if (!isResetPeriod || resetBalance == null || resetBalanceMeasuredDate == null || resetEndDate == null) return null

    return try {
        LoyaltyState.BalanceReset(
                amount = resetBalance,
                lastUpdateDate = LocalDate.parse(resetBalanceMeasuredDate, DateTimeFormatter.ISO_DATE),
                endDate = LocalDate.parse(resetEndDate, DateTimeFormatter.ISO_DATE)
        )
    } catch (e: DateTimeException) {
        Timber.e("Wrong date format for update or end date : ${this}", e)
        null
    }
}

internal fun LoyaltyResponseExtendedJson.ErrorJsonLegacy.toException() = when (code) {
    1, 5, 9 -> LoyaltyException(LoyaltyException.Type.UNKNOWN_CARD)
    3 -> LoyaltyException(LoyaltyException.Type.CANCELED)
    4 -> LoyaltyException(LoyaltyException.Type.BAD_MATCHING)
    else -> Exception()
}

internal fun ErrorJson.toException() = when (code) {
    "CARD_INVALID" -> LoyaltyException(LoyaltyException.Type.UNKNOWN_CARD)
    "CARD_OUTDATED" -> LoyaltyException(LoyaltyException.Type.CARD_OUTDATED)
    "CARD_RESILATED" -> LoyaltyException(LoyaltyException.Type.CANCELED)
    "INVALID-USER-DATA", "USER_INFO_INCORRECT" -> LoyaltyException(LoyaltyException.Type.BAD_MATCHING)
    else -> Exception()
}

internal fun createLoyaltyActivationRequest(attachCard: Boolean, activeCard: Boolean, optins: LoyaltyActivationOptin?, birthDate: LocalDate?, firstName: String?, lastName: String?, pdvId: String?, fidNumber: String?, email:String?, gender: Int?, address1: String?, address2: String?, address3: String?, address4: String?, tel: String?, mob: String?, tosData: List<LoyaltyTosData>?): LoyaltyActivationRequest {
    return LoyaltyActivationRequest(attachCard, activeCard, optins?.toOptinsJson(), birthDate?.toJson(false), firstName, lastName, pdvId, fidNumber, email, gender, address1, address2, address3, address4, tel, mob, tosData?.map { it.toJson() })
}

internal fun LoyaltyActivationOptin.toOptinsJson(): List<LoyaltyActivationRequest.OptinJson> = mutableListOf<LoyaltyActivationRequest.OptinJson>().apply {
    mail?.let { add(LoyaltyActivationRequest.OptinJson(OPTIN_MAIL, it)) }
    email?.let { add(LoyaltyActivationRequest.OptinJson(OPTIN_EMAIL, it)) }
    sms?.let { add(LoyaltyActivationRequest.OptinJson(OPTIN_SMS, it)) }
    groupement?.let { add(LoyaltyActivationRequest.OptinJson(OPTIN_GROUPEMENT, it)) }
    shareDetails?.let { add(LoyaltyActivationRequest.OptinJson(OPTIN_SHARE, it)) }
    phone?.let { add(LoyaltyActivationRequest.OptinJson(OPTIN_PHONE, it)) }
}

internal fun LoyaltyTosData.toJson(): LoyaltyActivationRequest.TosDataJson {
    return LoyaltyActivationRequest.TosDataJson(code = code, dateAcceptation = dateOfAcceptation, version = version)
}

internal fun OperationBalance.toDomain() = StickersBalance(
        code = code,
        balance = balance,
        dateTime = if (dateTime != null)
                ZonedDateTime.parse(dateTime, DateTimeFormatter.ISO_OFFSET_DATE_TIME)
            else null
)
