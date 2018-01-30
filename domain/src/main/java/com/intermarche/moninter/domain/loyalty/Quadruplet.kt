package com.intermarche.moninter.domain.loyalty

import org.threeten.bp.LocalDate

data class Quadruplet(var cardNumber: String,
                      var firstName: String,
                      var lastName: String,
                      var birthDate: LocalDate)