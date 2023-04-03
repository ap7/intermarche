package com.intermarche.moninter.tools

import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.ui.account.signup.CompanyIdType

object AppVariantConfig {
    val companyIdType = if (isFrFlavor()) CompanyIdType.SIREN else CompanyIdType.NIF
    val isOptinPartenerVisible = isFrFlavor()
    val isNifVisible = isPtFlavor()
    val defaultPostalCode = if (isFrFlavor()) "\\d{5}" else "\\d{4}-\\d{3}"
    val isMkpEnabled = isFrFlavor()
    val foreignPhoneRex =
        if (isFrFlavor()) "^[0-9]{1,15}\$" else """^(?:\+?\d{1,3}|\d{1,4})\d{5,15}$"""
}

private fun isFrFlavor(): Boolean {
    return BuildConfig.FLAVOR == "fr"
}

private fun isPtFlavor(): Boolean {
    return BuildConfig.FLAVOR == "pt"
}
