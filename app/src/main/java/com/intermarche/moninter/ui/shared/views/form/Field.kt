package com.intermarche.moninter.ui.shared.views.form

import androidx.annotation.StringRes
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.defaultCountry
import com.intermarche.moninter.domain.account.isMobilePhone
import com.intermarche.moninter.isPtFlavor
import com.intermarche.moninter.tools.AppVariantConfig
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.android.isEmailValid
import com.intermarche.moninter.utils.isOk
import java.util.regex.Pattern

sealed class Field<T> {

    companion object {
        private const val allowedChars = "[a-zA-Z0-9áàâãéèêôùûçìíÁÃÀÂÉÈÔÙÛÇ' \u00a0-]"
        private const val allowedCharsAddressFr = "[a-zA-Z0-9áàâãéèêôùûçìíÁÃÀÂÉÈÔÙÛÇ.' \u00a0]"
        private const val allowedCharsAddressPt = "[a-zA-Z0-9áàâãéèêôùûçìíÁÃÀÂÉÈÔÙÛÇ.' \u00a0-]"
        const val emailValidatorPattern =
            "(?:[a-z0-9!#\$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#\$%&'*+/=?^_`{|}~-]+)*|\"(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21\\x23-\\x5b\\x5d-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])*\")@(?:(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[a-z0-9](?:[a-z0-9-]*[a-z0-9])?|\\[(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?|[a-z0-9-]*[a-z0-9]:(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21-\\x5a\\x53-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])+)\\])"
    }

    abstract fun validate(value: T?, required: Boolean): Either<Boolean, Int>

    protected inline fun validateRequired(
        value: T?,
        required: Boolean,
        f: (T) -> Either<Boolean, Int>,
    ): Either<Boolean, Int> {
        return when (value) {
            is String? -> {
                val isEmpty = value?.isBlank() ?: true

                if (!required && isEmpty) Either.OK
                return if (isEmpty) {
                    if (required) Either(false, R.string.signup_error_field_required) else Either.OK
                } else {
                    f(value!!)
                }
            }

            else -> {
                value?.let { f(it) }
                    ?: if (required) {
                        Either(
                            false,
                            R.string.signup_error_field_required,
                        )
                    } else {
                        Either.OK
                    }
            }
        }
    }

    class CompositeField<T>(
        private val field: Field<T>,
        private val validate: (T?) -> Boolean,
        private val errorMessage: Int,
    ) : Field<T>() {
        override fun validate(value: T?, required: Boolean): Either<Boolean, Int> {
            field.validate(value, required).apply { if (!isOk) return this }
            return if (validate(value)) {
                Either.OK
            } else {
                Either(false, errorMessage)
            }
        }
    }

    object RequiredField : Field<Any>() {
        override fun validate(value: Any?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) { Either.OK }
        }
    }

    object EmailField : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                return it.isEmailValid()
            }
        }
    }

    object PasswordField : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                when {
                    it.length < 8 -> Either(false, R.string.signup_error_password_too_short)
                    it.length > 64 -> Either(false, R.string.signup_error_password_too_long)
                    !Pattern.matches("^[a-zA-Z0-9]*\$", it) -> Either(
                        false,
                        R.string.signup_error_invalid_password,
                    )

                    else -> Either.OK
                }
            }
        }
    }

    enum class StrongPasswordConditions(private val pattern: Pattern) {
        LENGTH(Pattern.compile(".{8,}$")),
        UPPERCASE(Pattern.compile(".*[A-Z].*")),
        LOWERCASE(Pattern.compile(".*[a-z].*")),
        NUMERIC(Pattern.compile(".*[0-9].*")),
        SPECIALCHAR(Pattern.compile(".*[\\W_]+.*")),
        ;

        fun isValid(password: String): Boolean = pattern.matcher(password).matches()
    }

    object StrongPasswordField : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                when {
                    !StrongPasswordConditions.LENGTH.isValid(it) -> Either(
                        false,
                        R.string.signup_error_password_too_short,
                    )

                    !StrongPasswordConditions.UPPERCASE.isValid(it) -> Either(
                        false,
                        R.string.signup_error_invalid_password,
                    )

                    !StrongPasswordConditions.LOWERCASE.isValid(it) -> Either(
                        false,
                        R.string.signup_error_invalid_password,
                    )

                    !StrongPasswordConditions.NUMERIC.isValid(it) -> Either(
                        false,
                        R.string.signup_error_invalid_password,
                    )

                    !StrongPasswordConditions.SPECIALCHAR.isValid(it) -> Either(
                        false,
                        R.string.signup_error_invalid_password,
                    )

                    else -> Either.OK
                }
            }
        }
    }

    enum class PhoneType(private val pattern: Pattern) {
        MOBILE(Pattern.compile("^0[67][0-9]{8}\$")),
        HOME(Pattern.compile("^0[123459][0-9]{8}\$")),
        ANY(Pattern.compile("^0[12345679][0-9]{8}\$")),
        ;

        fun isValid(phoneNumber: String): Boolean = pattern.matcher(phoneNumber).matches()
    }

    class PhoneField(private val phoneType: PhoneType, private val getCountry: (() -> Country?)) :
        Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                if (getCountry()?.code == Country.FRANCE_CODE) {
                    if (!phoneType.isValid(it)) {
                        return Either(false, R.string.signup_error_invalid_phone_france)
                    }
                } else if (!Pattern.matches(AppVariantConfig.foreignPhoneRex, it)) {
                    return Either(false, R.string.signup_error_invalid_phone_international)
                }
                return Either.OK
            }
        }
    }

    object FirstNameField : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                if (!Pattern.matches("^$allowedChars{1,16}\$", it)) {
                    Either(false, R.string.signup_error_firstname)
                } else {
                    Either.OK
                }
            }
        }
    }

    object LastNameField : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                if (!Pattern.matches("^$allowedChars{1,32}\$", it)) {
                    Either(false, R.string.signup_error_32_char)
                } else {
                    Either.OK
                }
            }
        }
    }

    object CompanyNameField : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                if (!Pattern.matches("^$allowedChars{1,32}\$", it)) {
                    Either(false, R.string.signup_error_32_char)
                } else {
                    Either.OK
                }
            }
        }
    }

    object NineNumbersField : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                if (Pattern.matches("\\d{9}", it)) {
                    Either.OK
                } else {
                    Either(false, R.string.signup_error_company_id)
                }
            }
        }
    }

    class Company

    @Suppress("MagicNumber")
    class NifField(private val isPro: (() -> Boolean)) : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                if (Pattern.matches("\\d{9}", it)) {
                    val startDigitPossible = if (isPro()) {
                        listOf("5", "6", "8", "9")
                    } else {
                        listOf("1", "2")
                    }
                    if (it[0].toString() in startDigitPossible) {
                        val sum = it.subSequence(0, 8).mapIndexed { index, c ->
                            c.toString().toInt() * (9 - index)
                        }.sum()
                        val module = sum % 11
                        val checkDigit = if (module < 2) 0 else 11 - module
                        if (checkDigit == it[8].toString().toInt()) {
                            Either.OK
                        } else {
                            Either(false, R.string.sigunp_error_nif_not_valide)
                        }
                    } else {
                        Either(false, R.string.sigunp_error_nif_not_valide)
                    }
                } else {
                    Either(false, R.string.signup_error_company_id)
                }
            }
        }
    }

    object AddressField : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                val pattern = if (isPtFlavor()) allowedCharsAddressPt else allowedCharsAddressFr
                if (!Pattern.matches("^$pattern{1,38}\$", it)) {
                    Either(false, R.string.signup_error_38_char)
                } else {
                    Either.OK
                }
            }
        }
    }

    object BuildingField : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                if (!Pattern.matches("^$allowedChars{1,38}\$", it)) {
                    Either(false, R.string.signup_error_38_char)
                } else {
                    Either.OK
                }
            }
        }
    }

    class ControlledLengthField(
        private val minLength: Int = 0,
        @StringRes private val minLengthMessage: Int = R.string.signup_error_field_required,
        private val maxLength: Int = Int.MAX_VALUE,
        @StringRes private val maxLengthMessage: Int = R.string.validation_error_too_long,
    ) : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> =
            validateRequired(value, required) {
                when {
                    it.length < minLength -> Either(false, minLengthMessage)
                    it.length > maxLength -> Either(false, maxLengthMessage)
                    else -> Either.OK
                }
            }
    }

    class CountryField(private val countries: List<Country>) : Field<Country>() {
        override fun validate(value: Country?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                if (countries.any { it == value }) {
                    Either.OK
                } else {
                    Either(false, R.string.validation_error_country)
                }
            }
        }
    }

    object SublocalityField : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                if (!Pattern.matches("^$allowedChars{1,38}\$", it)) {
                    Either(false, R.string.signup_error_38_char)
                } else {
                    Either.OK
                }
            }
        }
    }

    object CityField : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                if (!Pattern.matches("^$allowedChars{1,38}\$", it)) {
                    Either(false, R.string.signup_error_38_char)
                } else {
                    Either.OK
                }
            }
        }
    }

    object LoyaltyCardField : Field<String>() {
        const val MAX_CARD_NUMBER_LENGTH = 19
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                if (!Pattern.matches("\\d{19}", it)) {
                    Either(false, R.string.loyalty_form_error_card_format)
                } else if (!validateWithLhunAlgorithm(it)) {
                    Either(false, R.string.signup_loyalty_invalid_card_number_warning)
                } else {
                    Either.OK
                }
            }
        }
    }

    class PostCodeField(private val getCountry: () -> Country?) : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                when (getCountry()?.code) {
                    defaultCountry.code -> {
                        if (!Pattern.matches(
                                AppVariantConfig.defaultPostalCode,
                                it,
                            )
                        ) {
                            Either(false, R.string.signup_error_postcode_default_country)
                        } else {
                            Either.OK
                        }
                    }

                    null -> {
                        Either(false, R.string.signup_error_field_required)
                    }

                    else -> {
                        if (!Pattern.matches("\\p{Alnum}{1,10}", it)) {
                            Either(false, R.string.signup_error_postcode_international)
                        } else {
                            Either.OK
                        }
                    }
                }
            }
        }
    }

    class SmsOptinField(
        private val getCountry: () -> Country?,
        private val getPhone: () -> String?,
    ) : Field<Boolean?>() {
        override fun validate(value: Boolean?, required: Boolean): Either<Boolean, Int> {
            return when {
                value == null -> Either(false, R.string.signup_error_field_required)
                value != true || getPhone()?.isMobilePhone(getCountry()) == true -> Either.OK
                else -> Either(false, R.string.signup_error_optin_sms)
            }
        }
    }

    object MailOptinField : Field<Boolean?>() {
        override fun validate(value: Boolean?, required: Boolean): Either<Boolean, Int> {
            return if (value == null) {
                Either(
                    false,
                    R.string.signup_error_field_required,
                )
            } else {
                Either.OK
            }
        }
    }

    class DelegatedField<T>(private val delegate: (T?) -> Either<Boolean, Int>) : Field<T>() {
        override fun validate(value: T?, required: Boolean): Either<Boolean, Int> = delegate(value)
    }
}
