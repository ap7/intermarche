package com.intermarche.moninter.domain.loyalty

import com.intermarche.moninter.domain.account.Account
import org.threeten.bp.LocalDate

data class LoyaltyIdentifiers(var cardNumber: String,
                              var firstName: String,
                              var lastName: String,
                              var birthDate: LocalDate)

fun Account.toLoyaltyIdentifiers(): LoyaltyIdentifiers? {
    return try {
        LoyaltyIdentifiers(
                cardNumber = loyaltyCard!!.cardNumber,
                firstName = firstName!!,
                lastName = lastName!!,
                birthDate = birthDate!!
        )
    } catch (e: Exception) {
        null
    }
}

