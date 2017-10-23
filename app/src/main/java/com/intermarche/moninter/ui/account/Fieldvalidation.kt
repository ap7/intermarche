package com.intermarche.moninter.ui.account

import android.util.Patterns
import com.intermarche.moninter.R
import com.intermarche.moninter.data.account.Account.Country
import com.intermarche.moninter.utils.Either
import java.util.regex.Pattern

sealed class Field<T> {

    abstract fun validate(value: T?, required: Boolean): Either<Boolean, Int>

    protected inline fun validateRequired(value: T?, required: Boolean, f: (T) -> Either<Boolean, Int>): Either<Boolean, Int> {
        return when (value) {
            is String? -> {
                val isEmpty = value?.isBlank() ?: false

                if (!required && isEmpty) Either(true, 0)
                return if (isEmpty) {
                    if (required) Either(false, R.string.signup_error_field_required) else Either(true, 0)
                } else {
                    f(value!!)
                }
            }
            else -> {
                value?.let { f(it) } ?:
                        if (required) Either(false, R.string.signup_error_field_required) else Either(true, 0)
            }
        }
    }

    object RequiredField : Field<Any>() {
        override fun validate(value: Any?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) { Either(true, 0) }
        }

    }

    object EmailField : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                when {
                    it.length > 64 -> Either(false, R.string.signup_error_email_too_long)
                    !Patterns.EMAIL_ADDRESS.matcher(it).matches() -> Either(false, R.string.signup_error_invalid_email)
                    else -> Either(true, 0)
                }
            }
        }
    }

    object PasswordField : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                when {
                    it.length < 8 -> Either(false, R.string.signup_error_password_too_short)
                    it.length > 64 -> Either(false, R.string.signup_error_password_too_long)
                    !Pattern.matches("^[a-zA-Z0-9]*\$", it) -> Either(false, R.string.signup_error_invalid_password)
                    else -> Either(true, 0)
                }
            }
        }
    }

    class PhoneField(private val country: Country?, private val mustBeMobile: Boolean) : Field<String>() {

        private fun validatePhone(phone: String): Boolean {
            if (country?.code != "FRA") return true
            val formattedPhone = phone.replace(" ", "")
            return Pattern.matches("^(0([1-7]|9))[0-9]{8}\$", formattedPhone)
                    && if (mustBeMobile) formattedPhone[1] in arrayOf('6', '7') else true
        }

        fun isMobilePhone(phone: String): Boolean {
            return country?.code == "FRA" && (phone[1] == '6' || phone[1] == '7')
        }

        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return PasswordField.validateRequired(value, required) {
                when {
                    !validatePhone(it) -> Either(false, R.string.signup_error_invalid_phone)
                    else -> Either(true, 0)
                }
            }
        }
    }

    object FirstNameField : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                if (!Pattern.matches("^[a-zA-Z0-9àâéèêôùûçÀÂÉÈÔÙÛÇ' -]{1,16}\$", it)) {
                    Either(false, R.string.signup_error_firstname)
                } else {
                    Either(true, 0)
                }
            }
        }
    }

    object LastNameField : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                if (!Pattern.matches("^[a-zA-Z0-9àâéèêôùûçÀÂÉÈÔÙÛÇ' -]{1,32}\$", it)) {
                    Either(false, R.string.signup_error_lastname)
                } else {
                    Either(true, 0)
                }
            }
        }
    }


    object CompanyNameField : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                if (it.length > 32) {
                    Either(false, R.string.signup_error_company_name)
                } else {
                    Either(true, 0)
                }
            }
        }
    }

    object SirenField : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                if (Pattern.matches("\\d{9,35}", it)) {
                    Either(true, 0)
                } else {
                    Either(false, R.string.signup_error_siren)
                }
            }
        }
    }

    object AddressField : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                if (it.length > 38) {
                    Either(false, R.string.signup_error_address)
                } else {
                    Either(true, 0)
                }
            }
        }
    }

    object BuildingField : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                if (it.length > 38) {
                    Either(false, R.string.signup_error_building)
                } else {
                    Either(true, 0)
                }
            }
        }
    }

    object SublocalityField : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                if (it.length > 38) {
                    Either(false, R.string.signup_error_sublocality)
                } else {
                    Either(true, 0)
                }
            }
        }
    }

    object CityField : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                if (it.length > 38) {
                    Either(false, R.string.signup_error_locality)
                } else {
                    Either(true, 0)
                }
            }
        }
    }

    object LoyaltyCardField : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                if (!Pattern.matches("\\d{19}", it)) {
                    Either(false, R.string.loyalty_form_error_card_format)
                } else {
                    Either(true, 0)
                }
            }
        }
    }

    class PostCodeField(private val country: Country) : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                if (country.code != "FRA") Either(true, 0)
                else if (!Pattern.matches("\\d{5}", it)) {
                    Either(false, R.string.signup_error_postcode)
                } else {
                    Either(true, 0)
                }
            }
        }
    }
}
