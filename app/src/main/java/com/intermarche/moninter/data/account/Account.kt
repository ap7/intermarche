package com.intermarche.moninter.data.account

import com.intermarche.moninter.data.account.Account.Address
import com.intermarche.moninter.data.account.Account.Corporation
import com.intermarche.moninter.data.account.Account.Country
import com.intermarche.moninter.data.account.Account.Gender
import com.intermarche.moninter.data.account.Account.LoyaltyCard
import com.intermarche.moninter.data.account.Account.Optins
import com.intermarche.moninter.network.account.AccountJson

class Account(val isPro: Boolean,
              val email: String?,
              val password: String?,
              val gender: Gender?,
              val firstName: String?,
              val lastName: String?,
              val birthDate: String?,
              val phone: String?,
              val cellPhone: String?,
              val address: Address?,
              val optins: Optins?,
              val corporation: Corporation?,
              val storeId: String?,
              val isLoyaltyPending: Boolean,
              val loyaltyCard: LoyaltyCard?) {

    data class Optins(val email: Boolean,
                      val sms: Boolean,
                      val mail: Boolean,
                      val shareDetails: Boolean)

    data class Gender(val value: Int, val label: String) {
        override fun toString() = label
    }

    data class Country(val code: String, val label: String) {
        override fun toString() = label
    }

    data class Corporation(val companyName: String, val siren: String)

    data class LoyaltyCard(val cardNumber: String, val storeId: String)

    data class Address(val address: String,
                       val zipCode: String,
                       val city: String,
                       val country: Country,
                       val building: String?,
                       val sublocality: String?)

}

fun AccountJson.toAccount(genders: List<Gender>, countries: List<Country>): Account {
    val corporationLocal = corporation?.let {
        if (it.companyName != null && it.siren != null)
            Corporation(companyName = it.companyName, siren = it.siren) else null
    }
    val birthDate = birthDate
    val isLoyaltyPending = loyaltyCardNumber == null && loyaltyStoreId != null

    val address = if (address != null && postCode != null && city != null && countries.find { it.code == country } != null)
        Address(address, postCode, city, countries.find { it.code == country }!!, building, sublocality) else null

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
            optins = optins?.let { Optins(optins[0].value, optins[1].value, optins[2].value, optins[3].value) },
            corporation = corporationLocal,
            isPro = corporationLocal != null && birthDate != null,
            gender = genders.find { it.value == gender },
            isLoyaltyPending = isLoyaltyPending,
            loyaltyCard = if (loyaltyCardNumber == null) null else LoyaltyCard(cardNumber = loyaltyCardNumber, storeId = loyaltyStoreId!!))
}