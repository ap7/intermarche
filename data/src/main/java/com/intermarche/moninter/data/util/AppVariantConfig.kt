package com.intermarche.moninter.data.util

import com.intermarche.moninter.isPtFlavor

object AppVariantConfig {
    val loyaltyLang = if (isPtFlavor()) "PT" else "FR"
    val loyaltyCode = if (isPtFlavor()) "IP" else "IF"
    val loyaltyCountryCode = if (isPtFlavor()) "PT" else "FR"
}
