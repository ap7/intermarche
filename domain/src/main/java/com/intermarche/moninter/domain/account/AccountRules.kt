package com.intermarche.moninter.domain.account

import java.util.regex.Pattern

// Account
val Account.fullName: String
    get() = "$firstName $lastName"

// Phone
fun String.isMobilePhone(country: Account.Country?): Boolean {
    return country?.code == Account.Country.FRANCE_CODE && mobilePhonePattern.matcher(replace(" ", "")).matches()
}

private val mobilePhonePattern = Pattern.compile("^0[67][0-9]{8}\$")

// Country
val france = Account.Country("FRA", "France")

val Account.isMinimal: Boolean
    get() = address == null

fun Account.hasMobilePhone(): Boolean = when {
    cellPhone?.isMobilePhone(this.address?.country) == true -> true
    phone?.isMobilePhone(this.address?.country) == true -> true
    else -> false
}