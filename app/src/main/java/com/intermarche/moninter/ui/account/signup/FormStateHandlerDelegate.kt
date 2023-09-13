package com.intermarche.moninter.ui.account.signup

import com.intermarche.moninter.ui.account.signup.credentials.ConditionState
import com.intermarche.moninter.ui.account.signup.credentials.ConditionType
import com.intermarche.moninter.ui.account.signup.credentials.FormItem
import com.intermarche.moninter.ui.account.signup.credentials.PasswordCheckCondition
import com.intermarche.moninter.ui.shared.views.form.Field
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import proguard.annotation.Keep

interface FormStateHandlerDelegate {
    fun initStateList(formList: List<FormItem>)
    fun observeState(): MutableStateFlow<FormUiState>
    fun validateForm(): Boolean
    fun checkAndUpdateField(formItem: FormItem)
    fun getFields(): List<FormItem>
    fun updateEmailFieldWithError(res: Int)
}

class FormStateHandlerDelegateImpl : FormStateHandlerDelegate {
    private val _formUiState = MutableStateFlow(FormUiState())

    override fun initStateList(formList: List<FormItem>) {
        _formUiState.update {
            it.copy(formList = formList)
        }
    }

    override fun observeState() = _formUiState

    override fun validateForm(): Boolean {
        if (isFormValid()) return true
        _formUiState.value.formList.filterNot { it.isValid == true }.map {
            checkAndUpdateField(it)
        }
        return false
    }

    private fun isFormValid(): Boolean {
        return _formUiState.value.formList.all { it.isValid == true }
    }

    override fun checkAndUpdateField(formItem: FormItem) {
        when (formItem) {
            is FormItem.EmailItem -> {
                validateEmailField(formItem)
            }

            is FormItem.PasswordItem -> {
                validatePasswordField(formItem)
            }
        }
    }

    override fun getFields(): List<FormItem> = _formUiState.value.formList

    override fun updateEmailFieldWithError(res: Int) {
        _formUiState.update {
            it.copy(
                formList = it.formList.map { item ->
                    if (item is FormItem.EmailItem) {
                        item.copy(
                            isValid = false,
                            errorRes = res,
                        )
                    } else {
                        item
                    }
                },
            )
        }
    }

    private fun validateEmailField(formItem: FormItem.EmailItem) {
        val email = formItem.value
        val result = Field.EmailField.validate(email, true)
        _formUiState.update { state ->
            state.copy(
                formList = state.formList.map { item ->
                    if (item is FormItem.EmailItem) {
                        formItem.copy(
                            isValid = result.value,
                            errorRes = if (result.value) null else result.message,
                        )
                    } else {
                        item
                    }
                },
            )
        }
    }

    private fun validatePasswordField(formItem: FormItem.PasswordItem) {
        val password = formItem.value
        val result = Field.StrongPasswordField.validate(password, true)
        _formUiState.update { state ->
            state.copy(
                formList = state.formList.map { item ->
                    if (item is FormItem.PasswordItem) {
                        formItem.copy(
                            isValid = result.value,
                            errorRes = if (result.value) null else result.message,
                            conditions = checkConditionsForPassword(formItem),
                        )
                    } else {
                        item
                    }
                },
            )
        }
    }

    private fun checkConditionsForPassword(
        item: FormItem.PasswordItem,
    ): List<PasswordCheckCondition> {
        return if (item.value.isBlank()) {
            item.conditions.map { condition ->
                condition.copy(
                    conditionState = ConditionState.None,
                )
            }
        } else {
            val password = item.value
            item.conditions.map { condition ->
                when (condition.conditionType) {
                    ConditionType.Length -> {
                        checkCondition(
                            password,
                            Field.StrongPasswordConditions.LENGTH,
                            condition,
                        )
                    }

                    ConditionType.Lowercase -> {
                        checkCondition(
                            password,
                            Field.StrongPasswordConditions.LOWERCASE,
                            condition,
                        )
                    }

                    ConditionType.Uppercase -> {
                        checkCondition(
                            password,
                            Field.StrongPasswordConditions.UPPERCASE,
                            condition,
                        )
                    }

                    ConditionType.Number -> {
                        checkCondition(
                            password,
                            Field.StrongPasswordConditions.NUMERIC,
                            condition,
                        )
                    }

                    ConditionType.SpecialCharacter -> {
                        checkCondition(
                            password,
                            Field.StrongPasswordConditions.SPECIALCHAR,
                            condition,
                        )
                    }
                }
            }
        }
    }

    private fun checkCondition(
        password: String,
        type: Field.StrongPasswordConditions,
        condition: PasswordCheckCondition,
    ): PasswordCheckCondition {
        return condition.copy(
            conditionState =
            if (type.isValid(password)) {
                ConditionState.Valid
            } else {
                ConditionState.Invalid
            },
        )
    }
}

@Keep
data class FormUiState(
    val formList: List<FormItem> = emptyList(),
)
