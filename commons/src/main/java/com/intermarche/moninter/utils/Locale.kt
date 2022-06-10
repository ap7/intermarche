package com.intermarche.moninter.utils

import java.util.Locale

val countryLocale: Locale = if (BuildConfig.FLAVOR == "pt") Locale("pt", "PT") else Locale.FRANCE
