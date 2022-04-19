package com.intermarche.moninter.ui.account

import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.account.AddressAutoComplete
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.account.Floor
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.UserAddressInfo
import com.intermarche.moninter.domain.account.UserInfo
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.BalanceReset
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.domain.store.Store.Contact
import com.intermarche.moninter.domain.store.Store.Service
import com.intermarche.moninter.utils.now
import org.threeten.bp.LocalDate

object Data {
    val baseAccount = Account(
        isPro = false,
        email = "email@email.ml",
        password = "password",
        gender = Gender(1, "Male"),
        firstName = "firstName",
        lastName = "lastName",
        birthDate = LocalDate.of(1970, 1, 1),
        phone = "0100000000",
        cellPhone = "0600000000",
        address = null,
        optins = null,
        corporation = null,
        storeId = "storeId",
        isLoyaltyPending = false,
        loyaltyCard = null,
        nif = null
    )

    val store = Store(
        "storeId",
        "storeCode",
        "tradeNameLabel",
        "modelLabel",
        Contact("tel", "mail", "fax", "mobile"),
        Address(
            "address", null,
            LatLon(0.0, 0.0),
            "postCode",
            "townLabel",
            "region"
        ),
        listOf(Service("serviceCode", "serviceName")),
        emptyList(),
        emptyList(),
        null,
        1,
        isPrivate = false,
        isEcommerceOnly = false
    )

    private val country = Account.Country(Country.FRANCE_CODE, "France Métropolitaine et Corse")
    private val gender = Account.Gender(0, "gender")

    val onlineAccount = Account(
        isPro = false,
        email = "email",
        password = "password",
        gender = gender,
        firstName = "firstName",
        lastName = "lastName",
        birthDate = LocalDate.of(1970, 1, 1),
        phone = "0100000000",
        cellPhone = "0600000000",
        address = BillingAddress("Address", "zipcode", "city", country, null, null, null),
        optins = Account.Optins(
            email = true,
            sms = true,
            mail = true,
            groupement = true,
            shareDetails = true,
            emailItm = false,
            emailPartner = false,
            smsItm = false,
            smsPartner = false,
            smartConso = false
        ),
        corporation = Account.Corporation("companyName", "siren"),
        storeId = "storeId",
        isLoyaltyPending = false,
        loyaltyCard = Account.LoyaltyCard("cardNumber", "storeId"),
        nif = null
    )

    val authProfile = AuthProfile("accessToken", "accountId")

    val cancelledLoyaltyState = LoyaltyState(
        infos = null,
        status = LoyaltyState.Status.CANCELED
    )

    val loyaltyState = LoyaltyState(
        infos = LoyaltyState.Infos(
            "12345",
            2,
            4,
            2,
            "storeId",
            now(),
            "Encore 2 visites !",
            BalanceReset(1, LocalDate.now(), LocalDate.now().plusDays(1)),
            true,
            emptyList()
        ),
        status = LoyaltyState.Status.OK
    )

    val address = UserAddress(
        label = "Principal",
        isMainAddress = true,
        addressInfo = UserAddressInfo(
            floor = Floor.FLOOR_2,
            zipCode = "75001",
            digiCode = "Digicode",
            hasElevator = true,
            cityName = "Paris",
            adviceForDeliveryMan = "Caution !",
            isFlat = true,
            isGroundFloor = false,
            building = "Bat G1",
            country = Country("FRA", "France"),
            mainAddress = "33 rue du chemin vert",
            postBox = "BP 467"
        ),
        userInfo = UserInfo(
            firstName = "Marcèle",
            lastName = "Michu",
            mobilePhoneNumber = "0600000000",
            homePhoneNumber = "0100000000"
        )
    )

    val addressAutoComplete = AddressAutoComplete(
        postalCode = "92230",
        city = "Châtillon",
        streetNumber = "123",
        streetName = "Avenue de la République",
        label = "123 Avenue de la République 92230 Châtillon",
        country = "FRA",
        streetId = "1234",
        longitude = null,
        latitude = null,
        checksum = "AZERTY="
    )
}
