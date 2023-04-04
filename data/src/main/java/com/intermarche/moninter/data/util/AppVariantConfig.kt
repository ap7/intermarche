package com.intermarche.moninter.data.util

import com.intermarche.moninter.utils.BuildConfig

fun isPTFlavor(): Boolean = BuildConfig.FLAVOR == "pt"
fun isFRFlavor(): Boolean = BuildConfig.FLAVOR == "fr"

object AppVariantConfig {
    val loyaltyLang = if (isPTFlavor()) "PT" else "FR"
    val loyaltyCode = if (isPTFlavor()) "IP" else "IF"
    val loyaltyCountryCode = if (isPTFlavor()) "PT" else "FR"
}
