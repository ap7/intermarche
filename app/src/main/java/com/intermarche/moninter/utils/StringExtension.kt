package com.intermarche.moninter.utils

import android.util.Patterns
import com.intermarche.moninter.R
import java.util.regex.Pattern

fun String.isEmailValid(required: Boolean = true): Either<Boolean, Int> {
    return when {
        isEmpty() -> if (required) Either(false, R.string.signup_error_field_required) else Either(true, 0)
        length > 64 -> Either(false, R.string.signup_error_email_too_long)
        !Patterns.EMAIL_ADDRESS.matcher(this).matches() -> Either(false, R.string.signup_error_invalid_email)
        else -> Either(true, 0)
    }
}

fun String.isPasswordValid(required: Boolean = true): Either<Boolean, Int> {
    return when {
        isEmpty() -> if (required) Either(false, R.string.signup_error_field_required) else Either(true, 0)
        length < 8 -> Either(false, R.string.signup_error_password_too_short)
        !Pattern.matches("^[a-zA-Z0-9]*\$", this) -> Either(false, R.string.signup_error_invalid_password)
        else -> Either(true, 0)
    }
}

data class Either<out T, out E>(val value: T, val message: E)