package com.intermarche.moninter.utils

import android.util.Patterns
import com.intermarche.moninter.R
import java.util.regex.Pattern

fun String.isEmailValid(): Either<Boolean, Int> {
    return when {
        length > 64 -> Either(false, R.string.signup_error_email_too_long)
        !Patterns.EMAIL_ADDRESS.matcher(this).matches() -> Either(false, R.string.signup_error_invalid_email)
        else -> Either(true, 0)
    }
}

fun String.isPasswordValid(): Either<Boolean, Int> {
    return when {
        length < 8 -> Either(false, R.string.signup_error_password_too_short)
        !Pattern.matches("^[a-zA-Z0-9]*\$", this) -> Either(false, R.string.signup_error_invalid_password)
        else -> Either(true, 0)
    }
}

fun String.isPhoneValid(): Either<Boolean, Int> {
    fun validatePhone(phone: String): Boolean {
        val formattedPhone = phone.replace(" ", "")
        return Patterns.PHONE.matcher(formattedPhone).matches()
                && formattedPhone.length == 10
                && formattedPhone[0] == '0'
                && formattedPhone[1] !in arrayOf('0', '8')
    }

    return when {
        !validatePhone(this) -> Either(false, R.string.signup_error_invalid_phone)
        else -> Either(true, 0)
    }


}

data class Either<out T, out E>(val value: T, val message: E)