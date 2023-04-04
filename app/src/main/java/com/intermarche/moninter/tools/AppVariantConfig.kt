package com.intermarche.moninter.tools

import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.domain.account.Account.Country.Companion.FRANCE_CODE
import com.intermarche.moninter.domain.account.Account.Country.Companion.PORTUGAL_CODE
import com.intermarche.moninter.ui.account.signup.CompanyIdType

object AppVariantConfig {
    val companyIdType = if (isFrFlavor()) CompanyIdType.SIREN else CompanyIdType.NIF
    val isOptinPartenerVisible = isFrFlavor()
    val isNifVisible = isPtFlavor()
    val defaultPostalCode = if (isFrFlavor()) "\\d{5}" else "\\d{4}-\\d{3}"
    val isMkpEnabled = isFrFlavor()
    val foreignPhoneRex =
        if (isFrFlavor()) "^[0-9]{1,15}\$" else """^(?:\+?\d{1,3}|\d{1,4})\d{5,15}$"""

    val defaultCountryCode = if (isFrFlavor()) FRANCE_CODE else PORTUGAL_CODE
}

fun isFrFlavor(): Boolean {
    return BuildConfig.FLAVOR == "fr"
}

fun isPtFlavor(): Boolean {
    return BuildConfig.FLAVOR == "pt"
}
