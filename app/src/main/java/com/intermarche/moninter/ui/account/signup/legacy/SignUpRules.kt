package com.intermarche.moninter.ui.account.signup.legacy

import org.threeten.bp.LocalDate

val legalSubscriptionBirthDate: LocalDate = LocalDate.now().minusYears(18)
val hintSubscriptionBirthDate: LocalDate = LocalDate.of(1990, 1, 1)
val minSubscriptionBirthDate: LocalDate = LocalDate.now().minusYears(120)
