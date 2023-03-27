package com.intermarche.moninter.tools

import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.ui.account.signup.CompanyIdType

object AppVariantConfig {
    val companyIdType = if (isFrFlavor()) CompanyIdType.SIREN else CompanyIdType.NIF
    val isOptinPartenerVisible = isFrFlavor()
    val isNifVisible = isPtFlavor()
    val defaultPostalCode = if (isFrFlavor()) "\\d{5}" else "\\d{4}-\\d{3}"
    val isMkpEnabled = isFrFlavor()
}

private fun isFrFlavor(): Boolean {
    return BuildConfig.FLAVOR == "fr"
}

private fun isPtFlavor(): Boolean {
    return BuildConfig.FLAVOR == "pt"
}
