package com.intermarche.moninter.network.account

import android.util.Patterns
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.R
import com.intermarche.moninter.network.BadRequestException
import com.intermarche.moninter.network.UnexpectedException
import com.intermarche.moninter.network.account.Account.Corporation
import com.intermarche.moninter.network.account.AccountBuilder.Country
import com.intermarche.moninter.utils.Either
import io.reactivex.Completable
import java.util.regex.Pattern

interface AccountService {
    fun validateFields(account: Account): Completable
}

class NetworkAccountService(private val accountApi: AccountApi,
                            private val gson: Gson) : AccountService {

    override fun validateFields(account: Account): Completable {
        return accountApi.validateFields(account)
                .onErrorResumeNext { t ->
                    when (t) {
                        is BadRequestException -> {
                            try {
                                Completable.error(gson.fromJson(t.body.charStream(), FieldValidationException::class.java))
                            } catch (e: Exception) {
                                Completable.error(UnexpectedException(e))
                            }
                        }
                        else -> Completable.error(t)
                    }
                }
    }

    data class FieldValidationException(@SerializedName("err") val errors: List<FieldError>) : Exception()
    data class FieldError(val code: String,
                          val message: String)
}


fun toto() {
    AccountBuilder.createAccount {
        isPart(true)
        email("mounir.boudraa@gmail.com")
        optins {
            email(true)
        }
    }
}

class Account(val email: String? = null,
              val password: String? = null,
              val optins: Array<Optin>? = null,
              val corporation: Corporation? = null) {


    class Optin(val name: String,
                val value: Boolean)


    class Corporation(val companyName: String,
                      val siren: String)
}

class AccountBuilder private constructor() {

    inner class OptinBuilder {
        fun email(value: Boolean) {
            email = value
        }

        var email: Boolean = false
        var mail: Boolean = false
        var sms: Boolean = false
    }

    class CorporationBuilder {
        lateinit var companyName: String
        lateinit var siren: String
    }

    companion object {
        fun createAccount(f: AccountBuilder.() -> Unit): Account {
            val accountBuilder = AccountBuilder()
            accountBuilder.f()
            return Account(email = accountBuilder.email,
                           password = accountBuilder.password)
        }
    }

    infix fun isPart(value: Boolean) {
        isPro = value
    }

    var isPro: Boolean = false

    var firstName: String? = null

    var lastName: String? = null

    fun email(value: String) {
        email = value
    }

    var email: String? = null

    fun password(value: String) {
        password = value
    }

    var password: String? = null

    var phone: String? = null

    var gender: Gender? = null

    private var optins: Array<Account.Optin>? = null
    private var corporation: Corporation? = null

    fun optins(f: OptinBuilder.() -> Unit) {
        val optinsBuilder = OptinBuilder()
        optinsBuilder.f()
        optins = arrayOf(Account.Optin(name = "email", value = optinsBuilder.email),
                         Account.Optin(name = "sms", value = optinsBuilder.sms),
                         Account.Optin(name = "courier", value = optinsBuilder.mail))
    }

    fun corporation(f: CorporationBuilder.() -> Unit) {
        val corporationBuilder = CorporationBuilder()
        corporationBuilder.f()
        corporation = Corporation(companyName = corporationBuilder.companyName, siren = corporationBuilder.siren)
    }

    enum class Gender(val value: Int) {
        MALE(1), FEMALE(2)
    }

    enum class Optin(val value: Boolean) {
        YES(true), NO(false)
    }

    data class Country(val code: String, val label: String) {
        override fun toString() = label
    }
}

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
                    !Pattern.matches("^[a-zA-Z0-9]*\$", it) -> Either(false, R.string.signup_error_invalid_password)
                    else -> Either(true, 0)
                }
            }
        }
    }

    class PhoneField(private val country: Country) : Field<String>() {

        private fun validatePhone(phone: String): Boolean {
            if (country.code != "FRA") return true
            val formattedPhone = phone.replace(" ", "")
            return Patterns.PHONE.matcher(formattedPhone).matches()
                    && formattedPhone.length == 10
                    && formattedPhone[0] == '0'
                    && formattedPhone[1] !in arrayOf('0', '8')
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
                if (it.length > 16 || !Pattern.matches("^[a-zA-Z0-9]*\$", it)) {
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
                if (it.length > 32 || !Pattern.matches("^[a-zA-Z0-9]*\$", it)) {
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

    object LocalityField : Field<String>() {
        override fun validate(value: String?, required: Boolean): Either<Boolean, Int> {
            return validateRequired(value, required) {
                if (it.length > 38 || !Pattern.matches("^\\p{Lu}\\p{L}*(?:[\\s-]\\p{Lu}\\p{L}*)*\$", it)) {
                    Either(false, R.string.signup_error_locality)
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