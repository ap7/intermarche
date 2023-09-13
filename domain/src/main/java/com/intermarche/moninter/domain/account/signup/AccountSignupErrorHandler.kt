package com.intermarche.moninter.domain.account.signup

import androidx.annotation.Keep
import com.intermarche.moninter.domain.CaptchaErrorException
import com.intermarche.moninter.domain.account.EmailAlreadyUsedWithSocialAccountException
import com.intermarche.moninter.domain.account.EmailDomainNotAcceptedException
import com.intermarche.moninter.domain.account.InvalidEmailException
import com.intermarche.moninter.domain.loyalty.LoyaltyException

object AccountSignupErrorHandler {

    private const val USER_NOT_ACTIVATED_ERROR_CODE = "USER_NOT_ACTIVATED"
    private const val EMAIL_ALREADY_USED_ERROR_CODE = "EMAIL_ALREADY_USED"
    private const val NOT_ACTIVE_ACCOUNT_ERROR_CODE = "erreur.compte.inactif"

    fun handleSignupError(throwable: Throwable): Throwable {
        return when (throwable) {
            is FieldValidationException -> {
                when (throwable.code) {
                    EMAIL_ALREADY_USED_ERROR_CODE -> {
                        EmailAlreadyExistException()
                    }

                    InvalidEmailException.ERROR_CODE -> {
                        InvalidEmailException()
                    }

                    EmailAlreadyUsedWithSocialAccountException.ERROR_CODE -> {
                        EmailAlreadyUsedWithSocialAccountException()
                    }

                    NOT_ACTIVE_ACCOUNT_ERROR_CODE, USER_NOT_ACTIVATED_ERROR_CODE -> {
                        InactiveAccountException()
                    }

                    EmailDomainNotAcceptedException.ERROR_CODE -> {
                        EmailDomainNotAcceptedException()
                    }

                    else -> {
                        UnexpectedAccountException()
                    }
                }
            }

            is LoyaltyException, is CaptchaErrorException -> {
                throwable
            }

            else -> {
                UnexpectedAccountException()
            }
        }
    }
}

class EmailAlreadyExistException : Exception()
class InactiveAccountException : Exception()
class UnexpectedAccountException(message: String? = null) : Exception(message)

@Keep
data class FieldValidationException(val code: String) : Exception()
