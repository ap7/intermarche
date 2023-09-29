package com.intermarche.moninter.ui.account.signup.credentials

import androidx.annotation.DrawableRes
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.address.AddressAutoComplete
import com.intermarche.moninter.ui.designsystem.utils.DialogUIState
import com.intermarche.moninter.ui.splash.view.LoginProvider
import org.threeten.bp.LocalDate
import proguard.annotation.Keep

@Keep
sealed class SignUpCredentialsInteraction {
    @Keep
    data class LoginWithProvider(val provider: LoginProvider) : SignUpCredentialsInteraction()

    @Keep
    object OnBackPressed : SignUpCredentialsInteraction()

    @Keep
    data class OnFieldModification(val item: FormItem) : SignUpCredentialsInteraction()

    @Keep
    object ValidateForm : SignUpCredentialsInteraction()
}

@Keep
data class UiState(
    val isLoading: Boolean = false,
    val isSocialLoginEnabled: Boolean = false,
    val dialogUIState: DialogUIState? = null,
)

@Keep
sealed class FormItem(
    open val value: String,
    open val isValid: Boolean?,
    open val errorRes: Int?,
) {
    @Keep
    data class EmailItem(
        override val value: String = "",
        override val isValid: Boolean? = null,
        override val errorRes: Int? = null,
    ) : FormItem(value, isValid, errorRes)

    @Keep
    data class PasswordItem(
        override val value: String = "",
        override val isValid: Boolean? = null,
        override val errorRes: Int? = null,
        val conditions: List<PasswordCheckCondition> = listOf(
            PasswordCheckCondition(conditionType = ConditionType.Length),
            PasswordCheckCondition(conditionType = ConditionType.Lowercase),
            PasswordCheckCondition(conditionType = ConditionType.Uppercase),
            PasswordCheckCondition(conditionType = ConditionType.Number),
            PasswordCheckCondition(conditionType = ConditionType.SpecialCharacter),
        ),
    ) : FormItem(value, isValid, errorRes)

    @Keep
    data class GenderItem(
        override val value: String = "",
        override val isValid: Boolean? = null,
        override val errorRes: Int? = null,
    ) : FormItem(value, isValid, errorRes) {
        @Keep
        enum class Gender(val serverValue: String) {
            MALE("1"), FEMALE("2")
        }
    }

    @Keep
    data class FirstNameItem(
        override val value: String = "",
        override val isValid: Boolean? = null,
        override val errorRes: Int? = null,
    ) : FormItem(value, isValid, errorRes)

    @Keep
    data class LastNameItem(
        override val value: String = "",
        override val isValid: Boolean? = null,
        override val errorRes: Int? = null,
    ) : FormItem(value, isValid, errorRes)

    @Keep
    data class BirthDateItem(
        override val value: String = "",
        override val isValid: Boolean? = null,
        override val errorRes: Int? = null,
        val selectedDate: LocalDate? = null,
    ) : FormItem(value, isValid, errorRes)

    @Keep
    data class PhoneItem(
        override val value: String = "",
        override val isValid: Boolean? = null,
        override val errorRes: Int? = null,
    ) : FormItem(value, isValid, errorRes)

    @Keep
    data class AddressItem(
        override val value: String = "",
        override val isValid: Boolean? = null,
        override val errorRes: Int? = null,
        val address: AddressAutoComplete? = null,
    ) : FormItem(value, isValid, errorRes)
}

@Keep
data class PasswordCheckCondition(
    val conditionState: ConditionState = ConditionState.None,
    val conditionType: ConditionType,
)

@Keep
enum class ConditionState(@DrawableRes val iconRes: Int) {
    None(R.drawable.ic_check_disabled),
    Valid(R.drawable.ic_check_true),
    Invalid(R.drawable.ic_check_false),
}

@Keep
enum class ConditionType(val text: Int) {
    Length(R.string.signup_credentials_password_condition_length_title),
    Lowercase(R.string.signup_credentials_password_condition_lowercase_title),
    Uppercase(R.string.signup_credentials_password_condition_uppercase_title),
    Number(R.string.signup_credentials_password_condition_number_title),
    SpecialCharacter(R.string.signup_credentials_password_condition_special_character_title),
}
