package com.intermarche.moninter.tools

import com.intermarche.moninter.domain.account.Account.Country.Companion.FRANCE_CODE
import com.intermarche.moninter.domain.account.Account.Country.Companion.PORTUGAL_CODE
import com.intermarche.moninter.isFrFlavor
import com.intermarche.moninter.isPtFlavor
import com.intermarche.moninter.ui.account.signup.legacy.CompanyIdType

object AppVariantConfig {
    val companyIdType = if (isFrFlavor()) {
        CompanyIdType.SIREN
    } else {
        CompanyIdType.NIF
    }
    val isOptinPartenerVisible = isFrFlavor()
    val isNifVisible = isPtFlavor()
    val defaultPostalCode = if (isFrFlavor()) {
        "\\d{5}"
    } else {
        "\\d{4}-\\d{3}"
    }
    val isMkpEnabled = isFrFlavor()
    val foreignPhoneRex =
        if (isFrFlavor()) {
            "^[0-9]{1,15}\$"
        } else {
            "^(?!" +
                "\\+?(\\d)\\1+$|" +
                "\\+?0123456|" +
                "\\+?1234567|" +
                "\\+?2345678|" +
                "\\+?3456789|" +
                "\\+?45678910|" +
                "\\+?5678910|" +
                "\\+?0987654|" +
                "\\+?9876543|" +
                "\\+?87654321|" +
                "\\+?7654321" +
                ")\\+?\\d{7,15}$|^$"
        }

    val defaultCountryCode = if (isFrFlavor()) {
        FRANCE_CODE
    } else {
        PORTUGAL_CODE
    }
}
