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
val Collection<Account.Country>.france: Account.Country
    get() = find { it.code == Account.Country.FRANCE_CODE }!!

val Account.isMinimal: Boolean
    get() = address == null
