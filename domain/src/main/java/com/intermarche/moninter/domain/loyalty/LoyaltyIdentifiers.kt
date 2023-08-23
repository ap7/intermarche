package com.intermarche.moninter.domain.loyalty

import androidx.annotation.Keep
import com.intermarche.moninter.domain.account.Account
import org.threeten.bp.LocalDate

@Keep
data class LoyaltyIdentifiers(
    var cardNumber: String,
    var firstName: String,
    var lastName: String,
    var birthDate: LocalDate,
)

fun Account.toLoyaltyIdentifiers(): LoyaltyIdentifiers? {
    return kotlin.runCatching {
        LoyaltyIdentifiers(
            cardNumber = loyaltyCard!!.cardNumber,
            firstName = firstName!!,
            lastName = lastName!!,
            birthDate = birthDate!!,
        )
    }.getOrNull()
}
