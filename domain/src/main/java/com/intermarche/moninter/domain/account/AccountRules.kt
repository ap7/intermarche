package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.account.Account.Country.Companion.FRANCE_CODE
import com.intermarche.moninter.domain.account.Account.Country.Companion.PORTUGAL_CODE
import com.intermarche.moninter.isPtFlavor
import java.util.regex.Pattern

// Account
val Account.fullName: String
    get() = "$firstName $lastName"

// Phone
fun String.isMobilePhone(country: Account.Country?): Boolean {
    return if (country?.code == Account.Country.FRANCE_CODE) {
        franceMobilePhonePattern.matcher(
            replace(" ", ""),
        ).matches()
    } else {
        generalMobilePhonePatter.matcher(replace(" ", "")).matches()
    }
}

private val franceMobilePhonePattern = Pattern.compile("^0[67][0-9]{8}\$")

private val generalMobilePhonePatter = Pattern.compile("^[+]?[0-9]{4,15}\$")

// Country
val france = Account.Country(FRANCE_CODE, "France")
val portugal = Account.Country(PORTUGAL_CODE, "Portugal")

val defaultCountry: Account.Country = if (isPtFlavor()) portugal else france

val Account.isMinimal: Boolean
    get() {
        return address == null ||
            firstName.isNullOrBlank() ||
            lastName.isNullOrBlank() ||
            gender == null ||
            (phone.isNullOrBlank() && cellPhone.isNullOrBlank())
    }

fun Account.hasMobilePhone(): Boolean = when {
    cellPhone?.isMobilePhone(this.address?.country) == true -> true
    phone?.isMobilePhone(this.address?.country) == true -> true
    else -> false
}

fun Account.isAccountIncomplete() = type == Account.ProfileType.INCOMPLETE

@JvmName("asMailInputOrNull")
fun String?.asMailInput(): String? = this?.trim()?.lowercase()
fun String.asMailInput(): String = this.trim().lowercase()
