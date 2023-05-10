package com.intermarche.moninter.ui.shared.views.form

@Suppress("MagicNumber")
fun validateWithLhunAlgorithm(cardNumber: String): Boolean {
    var checksum = 0
    for (i in cardNumber.length - 1 downTo 0 step 2) {
        checksum += cardNumber[i] - '0'
    }
    for (i in cardNumber.length - 2 downTo 0 step 2) {
        val n: Int = (cardNumber[i] - '0') * 2
        checksum += if (n > 9) n - 9 else n
    }
    return checksum % 10 == 0
}
