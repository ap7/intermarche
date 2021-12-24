package com.intermarche.moninter.domain.loyalty

import com.intermarche.moninter.utils.DateFormatter
import org.threeten.bp.LocalDate

data class LoyaltyTosData(
    val dateOfAcceptation: String = DateFormatter.format(LocalDate.now()),
    val code: String,
    val version: String
)
