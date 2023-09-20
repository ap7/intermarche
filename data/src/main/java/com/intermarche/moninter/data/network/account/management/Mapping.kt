package com.intermarche.moninter.data.network.account.management

import com.intermarche.moninter.data.network.account.entity.NewAccountJson
import com.intermarche.moninter.data.network.account.management.UserAddressesJson.UserAddressJson
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.AccountRequest
import com.intermarche.moninter.domain.account.TosData
import com.intermarche.moninter.domain.account.address.BillingAddress
import com.intermarche.moninter.domain.account.address.Floor
import com.intermarche.moninter.domain.account.address.Floor.FLOOR_1
import com.intermarche.moninter.domain.account.address.Floor.FLOOR_10_PLUS
import com.intermarche.moninter.domain.account.address.Floor.FLOOR_2
import com.intermarche.moninter.domain.account.address.Floor.FLOOR_3
import com.intermarche.moninter.domain.account.address.Floor.FLOOR_4
import com.intermarche.moninter.domain.account.address.Floor.FLOOR_5
import com.intermarche.moninter.domain.account.address.Floor.FLOOR_6
import com.intermarche.moninter.domain.account.address.Floor.FLOOR_7
import com.intermarche.moninter.domain.account.address.Floor.FLOOR_8
import com.intermarche.moninter.domain.account.address.Floor.FLOOR_9
import com.intermarche.moninter.domain.account.address.Floor.GROUND
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.domain.account.address.UserAddressInfo
import com.intermarche.moninter.domain.account.address.UserAddresses
import com.intermarche.moninter.domain.account.address.UserInfo
import com.intermarche.moninter.domain.account.asMailInput
import com.intermarche.moninter.isPtFlavor
import com.intermarche.moninter.utils.BuildConfig
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.DateFormatter.communityDateFormatter
import com.intermarche.moninter.utils.DateFormatter.formatter
import com.intermarche.moninter.utils.toLocalDate
import org.threeten.bp.LocalDate
import timber.log.Timber

internal fun NewAccountJson.toDomain(
    genders: List<Account.Gender>,
    countries: List<Country>,
): Account {
    val corporationLocal = companyName?.let { name ->
        val id = nif ?: siren
        id?.let {
            Account.Corporation(companyName = name, companyId = it)
        }
    }

    val birthDate = birthdate?.let { DateFormatter.parse(it, communityDateFormatter) }
    val isLoyaltyPending = loyaltyCard?.status in arrayOf(STATUS_CARD_ON_GOING, STATUS_CARD_ASKED)

    val address = accountAddress?.let { address ->
        val country = countries.find { it.code == address.country }
        if (isAccountAddressValid(address, country)) {
            BillingAddress(
                address.id!!,
                address.address!!,
                address.postalCode!!,
                address.city!!,
                country!!,
                address.building,
                address.sublocality,
                address.floorNumber?.toFloor(),
            )
        } else {
            null
        }
    }

    return Account(
        id = userId,
        rcuId = rcuId,
        storeId = storeId,
        cellPhone = mobileNumber,
        phone = phoneNumber,
        lastName = lastName,
        firstName = firstName,
        birthDate = birthDate,
        email = email.asMailInput(),
        password = null,
        address = address,
        optins = optins?.toOptIns(),
        optOuts = optouts?.toOptouts(),
        corporation = corporationLocal,
        isPro = corporationLocal != null,
        gender = genders.find {
            it.value == kotlin.runCatching { gender?.toInt() }
                .getOrDefault(1)
        },
        isLoyaltyPending = isLoyaltyPending,
        loyaltyCard = loyaltyCard?.let { loyaltyCardJson ->
            loyaltyCardJson.cardNumber.takeIf { !it.isNullOrBlank() }?.let { number ->
                Account.LoyaltyCard(number, storeId)
            }
        },
        nif = nif,
        type = profileType,
        verifiedClient = verifiedClient ?: false,
    )
}

private fun isAccountAddressValid(address: NewAccountJson.NewAddressJson, country: Country?) =
    address.address != null && address.postalCode != null && address.city != null &&
        country != null

internal fun AccountRequest.toNewAccountJson(
    localStoreId: String? = null,
    withType: Boolean = false,
) = NewAccountJson(
    storeId = localStoreId ?: storeId,
    gender = gender?.value?.toString(),
    firstName = firstName,
    lastName = lastName,
    phoneNumber = phone,
    mobileNumber = cellPhone,
    profileType = if (withType) {
        isPro?.let { if (it) Account.ProfileType.LEGAL else Account.ProfileType.NATURAL }
            ?: Account.ProfileType.NATURAL
    } else {
        null
    },
    birthdate = birthDate?.toLocalDate(formatter)?.format(communityDateFormatter),
    nif = nif,
    siren = corporation?.companyId,
    companyName = corporation?.companyName,
    loyaltyCard = prepareLoyaltyCardJson(),
    optins = prepareOptinsJson(),
    optouts = prepareOptoutsJson(),
    accountAddress = prepareNewAddressJson(),
)

internal fun AccountRequest.prepareLoyaltyCardJson() =
    if (loyaltyCardNumber != null || loyaltyCardStatus != null) {
        NewAccountJson.LoyaltyCardJson(
            cardNumber = loyaltyCardNumber,
            type = null,
            status = loyaltyCardStatus,
        )
    } else {
        null
    }

private fun AccountRequest.hasOptinChange() =
    optins?.smsItm != null ||
        optins?.emailItm != null ||
        optins?.smsPartner != null ||
        optins?.emailPartner != null ||
        optins?.mail != null

internal fun AccountRequest.prepareOptinsJson() =
    if (hasOptinChange()) {
        NewAccountJson.OptinsJson(
            smsItm = optins?.smsItm,
            emailItm = optins?.emailItm,
            smsPartners = optins?.smsPartner,
            emailPartners = optins?.emailPartner,
            mail = optins?.mail,
        )
    } else {
        null
    }

private fun AccountRequest.hasOptoutChange() =
    optouts?.communications != null ||
        optouts?.navigation != null ||
        optouts?.cibling != null

internal fun AccountRequest.prepareOptoutsJson() =
    if (hasOptoutChange()) {
        NewAccountJson.OptoutsJson(
            commercialRequest = optouts?.communications,
            webNavigation = optouts?.navigation,
            digitalCrm = optouts?.cibling,
        )
    } else {
        null
    }

private fun AccountRequest.hasAddressChange() =
    floor?.serverValue != null ||
        address != null ||
        building != null ||
        sublocality != null ||
        city != null ||
        country?.code != null ||
        postCode != null

internal fun AccountRequest.prepareNewAddressJson() =
    if (hasAddressChange()) {
        NewAccountJson.NewAddressJson(
            isMainAddress = true,
            type = NewAccountJson.AddressType.BILLING,
            floor = floor?.serverValue,
            address = address,
            building = building,
            sublocality = sublocality,
            city = city,
            country = country?.code,
            postalCode = postCode,
            floorNumber = floor?.serverValueInt,
        )
    } else {
        null
    }

@Suppress("LongMethod", "CyclomaticComplexMethod")
internal fun AccountRequest.toJson() = AccountJson(
    email = email,
    password = password,
    gender = gender?.value,
    firstName = firstName,
    lastName = lastName,
    birthDate = birthDate,
    phone = phone,
    cellPhone = cellPhone,
    floor = floor?.serverValue,
    address = address,
    building = building,
    sublocality = sublocality,
    postCode = postCode,
    city = city,
    country = country?.code,
    optins = optins?.run {
        listOfNotNull(
            email?.let { AccountJson.OptinJson(OPTIN_EMAIL, it) },
            sms?.let { AccountJson.OptinJson(OPTIN_SMS, it) },
            mail?.let { AccountJson.OptinJson(OPTIN_MAIL, it) },
            shareDetails?.let { AccountJson.OptinJson(OPTIN_SHARE, it) },
            groupement?.let { AccountJson.OptinJson(OPTIN_GROUPEMENT, it) },
            phone?.let { AccountJson.OptinJson(OPTIN_PHONE, it) },
            emailItm?.let { AccountJson.OptinJson(OPTIN_EMAIL_ITM, it) },
            smsItm?.let { AccountJson.OptinJson(OPTIN_SMS_ITM, it) },
            emailPartner?.let { AccountJson.OptinJson(OPTIN_EMAIL_PARTNER, it) },
            smsPartner?.let { AccountJson.OptinJson(OPTIN_SMS_PARTNER, it) },
        )
    },
    optOuts = optouts?.run {
        listOfNotNull(
            communications?.let { AccountJson.OptoutJson(OPTOUT_COMMUNICATIONS, it) },
            navigation?.let { AccountJson.OptoutJson(OPTOUT_NAVIGATION, it) },
            cibling?.let { AccountJson.OptoutJson(OPTOUT_CIBLING, it) },
        )
    },
    corporation = corporation?.let {
        if (BuildConfig.FLAVOR == "pt") {
            AccountJson.CorporationJson(
                companyName = it.companyName,
                nif = it.companyId,
            )
        } else {
            AccountJson.CorporationJson(
                companyName = it.companyName,
                siren = it.companyId,
            )
        }
    },
    storeId = storeId,
    loyaltyStoreId = loyaltyStoreId,
    loyaltyCardNumber = loyaltyCardNumber,
    isCreatingLoyaltyCard = isCreatingLoyaltyCard,
    loyaltyCardStatus = loyaltyCardStatus,
    addressValidationDate = DateFormatter.format(LocalDate.now()),
    emailValidationDate = DateFormatter.format(LocalDate.now()),
    fidOK = null,
    pdvFidOK = null,
    attachCard = attachCard,
    activateCard = activeCard,
    cgus = listOfTos?.map { it.toJson() } ?: emptyList(),
    nif = nif,
    addressValidationStatus = 4,
)

internal fun AccountRequest.toAccountCreationRequestJson() = AccountCreationRequestJson(
    storeId = storeId,
    identity = IdentityJson(
        profileType = isPro?.let {
            if (it) Account.ProfileType.LEGAL else Account.ProfileType.NATURAL
        },
        gender = gender?.value?.toString(),
        firstName = firstName,
        lastName = lastName,
        birthdate = birthDate?.toLocalDate(formatter)?.format(communityDateFormatter),
        siren = if (isPtFlavor()) null else corporation?.companyId,
        businessName = corporation?.companyName,
        loyaltyCardId = loyaltyCardNumber,
        createLoyaltyCard = isCreatingLoyaltyCard,
        nif = if (isPtFlavor()) corporation?.companyId ?: nif else null,
    ),
    credentials = CredentialsJson(
        email = email,
        password = password,
    ),
    contact = ContactJson(
        phoneNumber = phone,
        mobileNumber = cellPhone,
        addressJson = ContactAddressJson(
            floor = floor?.serverValue,
            address = address,
            building = building,
            sublocality = sublocality,
            city = city,
            country = country?.code,
            postalCode = postCode,
        ),
    ),
    optins = NewAccountJson.OptinsJson(
        smsItm = optins?.smsItm,
        emailItm = optins?.emailItm,
        smsPartners = optins?.smsPartner,
        emailPartners = optins?.emailPartner,
        mail = optins?.mail,
    ),
    optouts = NewAccountJson.OptoutsJson(
        commercialRequest = optouts?.communications,
        webNavigation = optouts?.navigation,
        digitalCrm = optouts?.cibling,
    ),
)

private val Floor.serverValue: String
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

@Suppress("MagicNumber")
private val Floor.serverValueInt: Int
    get() = when (this) {
        GROUND -> 0
        FLOOR_1 -> 1
        FLOOR_2 -> 2
        FLOOR_3 -> 3
        FLOOR_4 -> 4
        FLOOR_5 -> 5
        FLOOR_6 -> 6
        FLOOR_7 -> 7
        FLOOR_8 -> 8
        FLOOR_9 -> 9
        FLOOR_10_PLUS -> 10
    }

@Suppress("MagicNumber")
private fun Int.toFloor(): Floor? = when (this) {
    0 -> GROUND
    1 -> FLOOR_1
    2 -> FLOOR_2
    3 -> FLOOR_3
    4 -> FLOOR_4
    5 -> FLOOR_5
    6 -> FLOOR_6
    7 -> FLOOR_7
    8 -> FLOOR_8
    9 -> FLOOR_9
    10 -> FLOOR_10_PLUS
    else -> null
}

@Suppress("CyclomaticComplexMethod")
private fun String.toFloor(): Floor? = when (this.lowercase()) {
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
    "" -> null
    else -> null.also { Timber.wtf("Unknown floor value $this") }
}

private fun TosData.toJson(): TosDataJson {
    return TosDataJson(code = code, dateAcceptation = dateOfAcceptation, version = version)
}

internal fun List<NewAccountJson.NewAddressJson>.toUserAddresses(countries: List<Country>): UserAddresses {
    val countryPerCode: Map<String, Country> = countries.associateBy { it.code }
    return UserAddresses(
        billingAddresses = filter { it.type == NewAccountJson.AddressType.BILLING }
            .map { it.toUserAddress(countryPerCode) },
        shippingAddresses = filter { it.type == NewAccountJson.AddressType.DELIVERY }
            .map { it.toUserAddress(countryPerCode) },
    )
}

fun NewAccountJson.NewAddressJson.toUserAddress(countries: Map<String, Country>): UserAddress =
    UserAddress(
        id = id ?: 0,
        isMainAddress = isMainAddress ?: false,
        label = label.orEmpty(),
        addressInfo = UserAddressInfo(
            floor = floorNumber?.toFloor(),
            building = building,
            mainAddress = address,
            postBox = sublocality,
            cityName = city.orEmpty(),
            zipCode = postalCode.orEmpty(),
            country = country.toCountry(countries),
            isGroundFloor = floorNumber?.toFloor() == GROUND,
            isFlat = isFlat ?: false,
            hasElevator = hasElevator ?: false,
            digiCode = doorCode,
            adviceForDeliveryMan = deliveryNote,
            isValid = validity?.let { it.valid || it.ignore } ?: false,
            latitude = validity?.coordinates?.latitude,
            longitude = validity?.coordinates?.longitude,
        ),
        userInfo = UserInfo(
            firstName.orEmpty(),
            lastName.orEmpty(),
            mobilePhoneNumber,
            phoneNumber,
        ),
    )

internal fun UserAddressJson.asUserAddress(countries: Map<String, Country>): UserAddress =
    UserAddress(
        id = id ?: 0,
        isMainAddress = isMainAddress ?: false,
        label = label ?: "",
        addressInfo = UserAddressInfo(
            floor = if (isFlat == true) address1?.toFloor() else null,
            building = address2,
            mainAddress = address3,
            postBox = address4,
            cityName = cityName,
            zipCode = zipCode,
            country = countryCode.toCountry(countries),
            isGroundFloor = isCRAddress
                ?: false,

            isFlat = isFlat ?: false,
            hasElevator = hasElevator ?: false,
            digiCode = digiCode,
            adviceForDeliveryMan = adviceForDeliveryMan,
            isValid = validity?.let { it.valid || it.ignore } ?: false,
        ),
        userInfo = UserInfo(firstName ?: "", lastName ?: "", mobilePhoneNumber, homePhoneNumber),
    )

internal fun UserAddressJson.toBillingAddress(countries: Map<String, Country>) = BillingAddress(
    id = id ?: 0,
    address = address3 ?: "",
    zipCode = zipCode,
    city = cityName,
    country = countryCode.toCountry(countries),
    building = address2,
    sublocality = address4,
    floor = address1?.toFloor(),
)

internal fun UserAddress.toAddressJson(isUpdate: Boolean = false) = NewAccountJson.NewAddressJson(
    isMainAddress = isMainAddress,
    type = if (!isUpdate) NewAccountJson.AddressType.DELIVERY else null,
    floor = addressInfo.floor?.serverValue.orEmpty(),
    floorNumber = addressInfo.floor?.serverValueInt,
    address = addressInfo.mainAddress,
    building = addressInfo.building,
    sublocality = addressInfo.postBox,
    city = addressInfo.cityName,
    country = addressInfo.country.code,
    postalCode = addressInfo.zipCode,
    label = label,
    checksum = addressInfo.checksum,
    ignoreValidation = addressInfo.ignoreValidation,
    deliveryNote = addressInfo.adviceForDeliveryMan,
    phoneNumber = userInfo.homePhoneNumber,
    mobilePhoneNumber = userInfo.mobilePhoneNumber,
    doorCode = addressInfo.digiCode,
    hasElevator = addressInfo.hasElevator,
    isFlat = addressInfo.isFlat,
    coordinates = if (addressInfo.latitude != null && addressInfo.longitude != null) {
        NewAccountJson.AddressCoordinatesJson(addressInfo.latitude, addressInfo.longitude)
    } else {
        null
    },
)

internal fun BillingAddress.toAddressJson(isUpdate: Boolean = false) =
    NewAccountJson.NewAddressJson(
        id = id,
        type = if (!isUpdate) NewAccountJson.AddressType.BILLING else null,
        isMainAddress = true,
        postalCode = zipCode,
        floor = floor?.serverValue.orEmpty(),
        address = address,
        building = building,
        sublocality = sublocality,
        city = city,
        country = country.code,
        label = address,
    )

private fun String?.toCountry(countries: Map<String, Country>): Country =
    countries[this]
        ?: Country(
            this.orEmpty(),
            this.orEmpty(),
        ).also { Timber.w("Unknown country with code $this") }

internal fun NewAccountJson.OptinsJson.toOptIns() =
    Account.Optins(
        email = null,
        sms = null,
        mail = mail,
        shareDetails = null,
        groupement = null,
        emailItm = emailItm,
        smsItm = smsItm,
        emailPartner = emailPartners,
        smsPartner = smsPartners,
    )

internal fun NewAccountJson.OptoutsJson.toOptouts() = Account.OptOuts(
    communications = commercialRequest,
    navigation = webNavigation,
    cibling = digitalCrm,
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

const val OPTIN_EMAIL_ITM = "emailITM"
const val OPTIN_SMS_ITM = "smsITM"
const val OPTIN_EMAIL_PARTNER = "emailGrptPrn"
const val OPTIN_SMS_PARTNER = "smsGrptPrn"

const val OPTOUT_COMMUNICATIONS = "solCom"
const val OPTOUT_NAVIGATION = "navWeb"
const val OPTOUT_CIBLING = "crmDig"
