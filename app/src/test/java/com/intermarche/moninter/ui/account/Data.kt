package com.intermarche.moninter.ui.account

import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Account.Country.Companion
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.account.BillingAddress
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
            birthDate = "1970-01-01",
            phone = "0100000000",
            cellPhone = "0600000000",
            address = null,
            optins = null,
            corporation = null,
            storeId = "storeId",
            isLoyaltyPending = false,
            loyaltyCard = null,
            driveStoreId = "driveStoreId"
    )


    val store = Store("storeId",
                      "tradeNameLabel",
                      "modelLabel",
                      Contact("tel", "mail", "fax", "mobile"),
                      Address("address", null,
                              LatLon(0.0, 0.0),
                              "postCode",
                              "townLabel",
                              "region"),
                      listOf(Service("serviceCode", "serviceName")),
                      emptyList(),
                      emptyList(),
                      1)

    private val country = Account.Country(Country.FRANCE_CODE, "France Métropolitaine et Corse")
    private val gender = Account.Gender(0, "gender")

    val onlineAccount = Account(
            isPro = false,
            email = "email",
            password = "password",
            address = BillingAddress("Address", "zipcode", "city", country, null, null, null),
            birthDate = "birthdate",
            cellPhone = "0600000000",
            corporation = Account.Corporation("companyName", "siren"),
            firstName = "firstName",
            lastName = "lastName",
            gender = gender,
            isLoyaltyPending = false,
            loyaltyCard = Account.LoyaltyCard("cardNumber", "storeId"),
            optins = Account.Optins(true, true, true, true),
            phone = "0100000000",
            storeId = "storeId",
            driveStoreId = "driveStoreId"
    )

    val authProfile = AuthProfile("accessToken", "accountId")

    val cancelledLoyaltyState = LoyaltyState(
            infos = null,
            status = LoyaltyState.Status.CANCELED
    )

    val loyaltyState = LoyaltyState(
            infos = LoyaltyState.Infos("12345", 2, 4, 2, "storeId", now(), "Encore 2 visites !", BalanceReset(1, LocalDate.now(), LocalDate.now().plusDays(1))),
            status = LoyaltyState.Status.OK
    )
}