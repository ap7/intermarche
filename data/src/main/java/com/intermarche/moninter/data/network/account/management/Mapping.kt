package com.intermarche.moninter.data.network.account.management

import com.intermarche.moninter.data.network.account.management.UserAddressesJson.UserAddressJson
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.AccountRequest
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.account.Floor
import com.intermarche.moninter.domain.account.Floor.FLOOR_1
import com.intermarche.moninter.domain.account.Floor.FLOOR_10_PLUS
import com.intermarche.moninter.domain.account.Floor.FLOOR_2
import com.intermarche.moninter.domain.account.Floor.FLOOR_3
import com.intermarche.moninter.domain.account.Floor.FLOOR_4
import com.intermarche.moninter.domain.account.Floor.FLOOR_5
import com.intermarche.moninter.domain.account.Floor.FLOOR_6
import com.intermarche.moninter.domain.account.Floor.FLOOR_7
import com.intermarche.moninter.domain.account.Floor.FLOOR_8
import com.intermarche.moninter.domain.account.Floor.FLOOR_9
import com.intermarche.moninter.domain.account.Floor.GROUND
import com.intermarche.moninter.domain.account.TosData
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.UserAddressInfo
import com.intermarche.moninter.domain.account.UserAddresses
import com.intermarche.moninter.domain.account.UserInfo
import com.intermarche.moninter.utils.DateFormatter
import org.threeten.bp.LocalDate
import timber.log.Timber

internal fun AccountJson.toAccount(genders: List<Account.Gender>, countries: List<Account.Country>): Account {
    val corporationLocal = corporation?.let {
        if (it.companyName != null && it.siren != null)
            Account.Corporation(companyName = it.companyName, siren = it.siren) else null
    }
    val birthDate = birthDate?.let { DateFormatter.parse(it) }
    val isLoyaltyPending = loyaltyCardStatus in arrayOf(STATUS_CARD_ON_GOING, STATUS_CARD_ASKED)

    val address = if (address != null && postCode != null && city != null && countries.find { it.code == country } != null)
        BillingAddress(address, postCode, city, countries.find { it.code == country }!!, building, sublocality, floor?.toFloor()) else null

    return Account(
            storeId = storeId,
            cellPhone = cellPhone,
            phone = phone,
            lastName = lastName,
            firstName = firstName,
            birthDate = birthDate,
            email = email,
            password = password,
            address = address,
            optins = optins?.toOptIns(),
            optOuts = optOuts?.toOptouts(),
            corporation = corporationLocal,
            isPro = corporationLocal != null,
            gender = genders.find { it.value == gender },
            isLoyaltyPending = isLoyaltyPending,
            loyaltyCard = if (loyaltyCardNumber == null) null else Account.LoyaltyCard(cardNumber = loyaltyCardNumber, storeId = loyaltyStoreId),
            storeLoyaltyStatus = this.pdvFidOK?.toBoolean(),
            loyaltyStatus = this.fidOK?.toBoolean())
}

internal fun AccountRequest.toJson() = AccountJson(
        storeId = storeId,
        cellPhone = cellPhone,
        phone = phone,
        gender = gender?.value,
        lastName = lastName,
        firstName = firstName,
        birthDate = birthDate,
        email = email,
        password = password,
        oldPassword = oldPassword,
        address = address,
        building = building,
        sublocality = sublocality,
        floor = floor?.serverValue,
        postCode = postCode,
        city = city,
        country = country?.code,
        addressValidationDate = DateFormatter.format(LocalDate.now()),
        emailValidationDate = DateFormatter.format(LocalDate.now()),
        addressValidationStatus = 4,
        loyaltyCardNumber = loyaltyCardNumber,
        loyaltyStoreId = loyaltyStoreId,
        isCreatingLoyaltyCard = isCreatingLoyaltyCard,
        loyaltyCardStatus = loyaltyCardStatus,
        optins = optins?.run {
            listOfNotNull(email?.let { AccountJson.OptinJson(OPTIN_EMAIL, it) },
                          sms?.let { AccountJson.OptinJson(OPTIN_SMS, it) },
                          mail?.let { AccountJson.OptinJson(OPTIN_MAIL, it) },
                          shareDetails?.let { AccountJson.OptinJson(OPTIN_SHARE, it) },
                          groupement?.let { AccountJson.OptinJson(OPTIN_GROUPEMENT, it) },
                          phone?.let { AccountJson.OptinJson(OPTIN_PHONE, it) },
                          emailItm?.let { AccountJson.OptinJson(OPTIN_EMAIL_ITM, it) },
                          smsItm?.let { AccountJson.OptinJson(OPTIN_SMS_ITM, it) },
                          emailPartner?.let { AccountJson.OptinJson(OPTIN_EMAIL_PARTNER, it) },
                          smsPartner?.let { AccountJson.OptinJson(OPTIN_SMS_PARTNER, it) },
                          smartConso?.let { AccountJson.OptinJson(OPTIN_SMART_CONSO, it) }
            )
        },
        optOuts = optouts?.run {
            listOfNotNull(communications?.let { AccountJson.OptoutJson(OPTOUT_COMMUNICATIONS, it) },
                          navigation?.let { AccountJson.OptoutJson(OPTOUT_NAVIGATION, it) },
                          cibling?.let { AccountJson.OptoutJson(OPTOUT_CIBLING, it) }
            )
        },
        corporation = corporation?.let { AccountJson.CorporationJson(companyName = it.companyName, siren = it.siren) },
        fidOK = null,
        pdvFidOK = null,
        attachCard = attachLSCard,
        activateCard = activeCard,
        cgus = listOfTos?.map { it.toJson() } ?: emptyList())


private val Floor.serverValue: String?
    get() = when (this) {
        GROUND -> "rez de chaussée"
        FLOOR_1 -> "1er étage"
        FLOOR_2 -> "2ème étage"
        FLOOR_3 -> "3ème étage"
        FLOOR_4 -> "4ème étage"
        FLOOR_5 -> "5ème étage"
        FLOOR_6 -> "6ème étage"
        FLOOR_7 -> "7ème étage"
        FLOOR_8 -> "8ème étage"
        FLOOR_9 -> "9ème étage"
        FLOOR_10_PLUS -> "10ème étage"
    }

private fun String.toFloor(): Floor? = when (this.toLowerCase()) {
    "rez de chaussée" -> GROUND
    "1er étage" -> FLOOR_1
    "2ème étage" -> FLOOR_2
    "3ème étage" -> FLOOR_3
    "4ème étage" -> FLOOR_4
    "5ème étage" -> FLOOR_5
    "6ème étage" -> FLOOR_6
    "7ème étage" -> FLOOR_7
    "8ème étage" -> FLOOR_8
    "9ème étage" -> FLOOR_9
    "10ème étage" -> FLOOR_10_PLUS
    else -> null.also { Timber.wtf("Unknown floor value $this") }
}

private fun TosData.toJson(): TosDataJson {
    return TosDataJson(code = code, dateAcceptation = dateOfAcceptation, version = version)
}

internal fun UserAddressesJson.toUserAddresses(countries: List<Country>): UserAddresses {
    val countryPerCode: Map<String, Country> = countries.associateBy { it.code }
    return UserAddresses(
            billingAddresses = billingAddresses.orEmpty().map { it.asUserAddress(countryPerCode) },
            shippingAddresses = shippingAddresses.orEmpty().map { it.asUserAddress(countryPerCode) }
    )
}

internal fun UserAddressJson.asUserAddress(countries: Map<String, Country>): UserAddress = UserAddress(
        id = id?:0,
        isMainAddress = isMainAddress?:false,
        label = label?:"",
        addressInfo = UserAddressInfo(
                floor = address1?.toFloor(),
                building = address2,
                mainAddress = address3,
                postBox = address4,
                cityName = cityName,
                zipCode = zipCode,
                country = countryCode.toCountry(countries),
                isGroundFloor = isGroundFloor
                        ?: false,
                isFlat = isFlat ?: false,
                hasElevator = hasElevator ?: false,
                digiCode = digiCode,
                adviceForDeliveryMan = adviceForDeliveryMan
        ),
        userInfo = UserInfo(firstName?:"", lastName?:"", mobilePhoneNumber, homePhoneNumber)
)

internal fun UserAddressJson.toBillingAddress(countries: Map<String, Country>) = BillingAddress(address = address3 ?: "",
                                                                                                zipCode = zipCode,
                                                                                                city = cityName,
                                                                                                country = countryCode.toCountry(countries),
                                                                                                building = address2,
                                                                                                sublocality = address4,
                                                                                                floor = address1?.toFloor())

internal fun UserAddress.toJson() = UserAddressJson(
        id = id,
        address1 = addressInfo.floor?.serverValue,
        address2 = addressInfo.building,
        address3 = addressInfo.mainAddress,
        address4 = addressInfo.postBox,
        isGroundFloor = addressInfo.isGroundFloor,
        isFlat = addressInfo.isFlat,
        adviceForDeliveryMan = addressInfo.adviceForDeliveryMan,
        cityName = addressInfo.cityName,
        countryCode = addressInfo.country.code,
        hasElevator = addressInfo.hasElevator,
        isMainAddress = isMainAddress,
        digiCode = addressInfo.digiCode,
        label = label,
        zipCode = addressInfo.zipCode,
        firstName = userInfo.firstName,
        lastName = userInfo.lastName,
        mobilePhoneNumber = userInfo.mobilePhoneNumber,
        homePhoneNumber = userInfo.homePhoneNumber
)


private fun String.toCountry(countries: Map<String, Country>): Country =
        countries[this]
                ?: Country(this, this).also { Timber.w("Unknown country with code $this") }

internal fun List<AccountJson.OptinJson>.toOptIns() = Account.Optins(email = find { it.name == OPTIN_EMAIL }?.value,
                                                                     sms = find { it.name == OPTIN_SMS }?.value,
                                                                     mail = find { it.name == OPTIN_MAIL }?.value,
                                                                     shareDetails = find { it.name == OPTIN_SHARE }?.value,
                                                                     groupement = find { it.name == OPTIN_GROUPEMENT }?.value,
                                                                     emailItm = find { it.name == OPTIN_EMAIL_ITM }?.value,
                                                                     smsItm = find { it.name == OPTIN_SMS_ITM }?.value,
                                                                     emailPartner = find { it.name == OPTIN_EMAIL_PARTNER }?.value,
                                                                     smsPartner = find { it.name == OPTIN_SMS_PARTNER }?.value,
                                                                     smartConso = find { it.name == OPTIN_SMART_CONSO }?.value)

internal fun List<AccountJson.OptoutJson>.toOptouts() = Account.OptOuts(communications = find { it.name == OPTOUT_COMMUNICATIONS }?.value,
                                                                        navigation = find { it.name == OPTOUT_NAVIGATION }?.value,
                                                                        cibling = find { it.name == OPTOUT_CIBLING }?.value
)

private const val STATUS_CARD_ON_GOING = 1
private const val STATUS_CARD_OK = 2
private const val STATUS_CARD_ASKED = 3
private const val STATUS_CARD_FAILED = 10

const val OPTIN_EMAIL = "optIn1"
const val OPTIN_MAIL = "courrier"
const val OPTIN_SMS = "mobile"
const val OPTIN_GROUPEMENT = "optIn2"
const val OPTIN_SHARE = "partenaires"
const val OPTIN_PHONE = "fixe"
const val OPTIN_SMART_CONSO = "prefSES"

const val OPTIN_EMAIL_ITM = "emailITM"
const val OPTIN_SMS_ITM = "smsITM"
const val OPTIN_EMAIL_PARTNER = "emailGrptPrn"
const val OPTIN_SMS_PARTNER = "smsGrptPrn"

const val OPTOUT_COMMUNICATIONS = "solCom"
const val OPTOUT_NAVIGATION = "navWeb"
const val OPTOUT_CIBLING = "crmDig"

