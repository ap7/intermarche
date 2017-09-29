package com.intermarche.moninter.data.account

import com.intermarche.moninter.data.account.Account.Corporation
import com.intermarche.moninter.data.account.Account.Country
import com.intermarche.moninter.data.account.Account.Gender
import com.intermarche.moninter.data.account.Account.Optins
import com.intermarche.moninter.network.account.AccountJson

class Account(val isPro: Boolean,
              val email: String?,
              val password: String?,
              val gender: Gender?,
              val firstName: String?,
              val lastName: String?,
              val birthdate: String?,
              val phone: String?,
              val cellPhone: String?,
              val address: String?,
              val building: String?,
              val sublocality: String?,
              val postCode: String?,
              val locality: String?,
              val country: Country?,
              val optins: Optins?,
              val corporation: Corporation?,
              val storeId: String?) {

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

}

class AccountBuilder private constructor() {

    inner class OptinBuilder {
        var email: Boolean = false
        var mail: Boolean = false
        var sms: Boolean = false
        var shareDetails: Boolean = false
    }

    class CorporationBuilder {
        lateinit var companyName: String
        lateinit var siren: String
    }

    companion object {
        fun createAccount(f: AccountBuilder.() -> Unit): Account {
            val accountBuilder = AccountBuilder()
            accountBuilder.f()
            return Account(isPro = accountBuilder.isPro,
                           email = accountBuilder.email,
                           password = accountBuilder.password,
                           firstName = accountBuilder.firstName,
                           lastName = accountBuilder.lastName,
                           birthdate = accountBuilder.birthDate,
                           gender = accountBuilder.gender,
                           phone = accountBuilder.phone,
                           cellPhone = accountBuilder.cellPhone,
                           address = accountBuilder.address,
                           building = accountBuilder.building,
                           sublocality = accountBuilder.sublocality,
                           locality = accountBuilder.locality,
                           postCode = accountBuilder.postCode,
                           country = accountBuilder.country,
                           corporation = accountBuilder.corporation,
                           optins = accountBuilder.optins,
                           storeId = accountBuilder.storeId)
        }
    }

    var storeId: String? = null
    var isPro: Boolean = false
    var firstName: String? = null
    var lastName: String? = null
    var birthDate: String? = null
    var email: String? = null
    var password: String? = null
    var phone: String? = null
    var cellPhone: String? = null
    var gender: Gender? = null
    var address: String? = null
    var sublocality: String? = null
    var building: String? = null
    var postCode: String? = null
    var locality: String? = null
    var country: Country? = null

    private var optins: Optins? = null
    private var corporation: Corporation? = null

    fun optins(f: OptinBuilder.() -> Unit) {
        val optinsBuilder = OptinBuilder()
        optinsBuilder.f()
        optins = Optins(email = optinsBuilder.email,
                        mail = optinsBuilder.mail,
                        sms = optinsBuilder.sms,
                        shareDetails = optinsBuilder.shareDetails)

    }

    fun corporation(f: CorporationBuilder.() -> Unit) {
        val corporationBuilder = CorporationBuilder()
        corporationBuilder.f()
        corporation = Corporation(companyName = corporationBuilder.companyName, siren = corporationBuilder.siren)
    }

}

fun AccountJson.genderFromInt(gender: Int?): Gender? {
    return when (gender) {
        1 -> Gender(1, "Monsieur")
        2 -> Gender(2, "Madame")
        else -> null
    }
}

fun AccountJson.toAccount(genders: List<Gender>, countries: List<Country>): Account {
    val corporationLocal = corporation?.let {
        if (it.companyName != null && it.siren != null)
            Corporation(companyName = it.companyName, siren = it.siren) else null
    }
    val birthDateLocal = birthDate

    return Account(
            storeId = storeId,
            cellPhone = cellPhone,
            phone = phone,
            lastName = lastName,
            firstName = firstName,
            birthdate = birthDateLocal,
            email = email,
            password = password,
            address = address,
            building = building,
            sublocality = sublocality,
            postCode = postCode,
            locality = locality,
            optins = optins?.let { Optins(optins[0].value, optins[1].value, optins[2].value, optins[3].value) },
            corporation = corporationLocal,
            country = countries.find { it.code == country },
            isPro = corporationLocal != null && birthDateLocal != null,
            gender = genders.find { it.value == gender }
    )
}