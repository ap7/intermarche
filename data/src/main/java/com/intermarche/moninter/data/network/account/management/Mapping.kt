package com.intermarche.moninter.data.network.account.management

import com.intermarche.moninter.data.network.account.management.UserAddressesJson.UserAddressJson
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountRequest
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.UserAddressInfo
import com.intermarche.moninter.domain.account.UserAddresses
import com.intermarche.moninter.domain.account.UserInfo
import com.intermarche.moninter.utils.DateFormatter
import org.threeten.bp.LocalDate

internal fun AccountJson.toAccount(genders: List<Account.Gender>, countries: List<Account.Country>): Account {
    val corporationLocal = corporation?.let {
        if (it.companyName != null && it.siren != null)
            Account.Corporation(companyName = it.companyName, siren = it.siren) else null
    }
    val birthDate = birthDate
    val isLoyaltyPending = loyaltyCardStatus in arrayOf(STATUS_CARD_ON_GOING, STATUS_CARD_ASKED)

    val address = if (address != null && postCode != null && city != null && countries.find { it.code == country } != null)
        Account.Address(address, postCode, city, countries.find { it.code == country }!!, building, sublocality) else null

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
            optins = optins?.let { Account.Optins(optins[0].value, optins[1].value, optins[2].value, optins[3].value) },
            corporation = corporationLocal,
            isPro = corporationLocal != null && birthDate != null,
            gender = genders.find { it.value == gender },
            isLoyaltyPending = isLoyaltyPending,
            loyaltyCard = if (loyaltyCardNumber == null) null else Account.LoyaltyCard(cardNumber = loyaltyCardNumber, storeId = loyaltyStoreId!!))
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
        address = address,
        building = building,
        sublocality = sublocality,
        postCode = postCode,
        city = city,
        country = country?.code,
        addressValidationDate = DateFormatter.format(LocalDate.now()),
        emailValidationDate = DateFormatter.format(LocalDate.now()),
        addressValidationStatus = 1,
        loyaltyCardNumber = loyaltyCardNumber,
        loyaltyStoreId = loyaltyStoreId,
        isCreatingLoyaltyCard = isCreatingLoyaltyCard,
        loyaltyCardStatus = loyaltyCardStatus,
        optins = optins?.run {
            listOf(AccountJson.OptinJson("email", email),
                   AccountJson.OptinJson("mobile", sms),
                   AccountJson.OptinJson("courrier", mail),
                   AccountJson.OptinJson("partenaires", shareDetails),
                   AccountJson.OptinJson("fixe", false))
        },
        corporation = corporation?.let { AccountJson.CorporationJson(companyName = it.companyName, siren = it.siren) }
)

internal fun UserAddressesJson.toUserAddresses(): UserAddresses = UserAddresses(
        billingAddresses = billingAddresses.orEmpty().map { it.toUserAddress() },
        shippingAddresses = shippingAddresses.orEmpty().map { it.toUserAddress() }
)

internal fun UserAddressJson.toUserAddress(): UserAddress = UserAddress(
        id = id,
        isMainAddress = isMainAddress,
        label = label,
        addressInfo = UserAddressInfo(
                address1, address2, address3, address4, cityName, cityId, zipCode, countryName, isGroundFloor
                ?: false, isFlat ?: false, hasElevator ?: false, digiCode, adviceForDeliveryMan
        ),
        userInfo = UserInfo(firstName, lastName, mobilePhoneNumber, homePhoneNumber)
)



private const val STATUS_CARD_ON_GOING = 1
private const val STATUS_CARD_OK = 2
private const val STATUS_CARD_ASKED = 3
private const val STATUS_CARD_FAILED = 10
