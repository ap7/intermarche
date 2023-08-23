package com.intermarche.moninter.ui.shared.views.form

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.View
import com.google.android.material.textfield.TextInputLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.views.form.Field.RequiredField
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.setMaxLength
import com.intermarche.moninter.utils.use
import com.intermarche.moninter.utils.wording

class FormTextCounterLayout(context: Context, attrs: AttributeSet? = null) :
    TextInputLayout(context, attrs), FormInputValidator {

    private var isRequired: Boolean = false

    private var addStarSuffix: Boolean = false

    var validator: (String, Boolean) -> Either<Boolean, Int> = RequiredField::validate

    var maxLength = 10
        set(value) {
            field = value
            editText?.setMaxLength(value)
        }

    override val view: View
        get() = this

    init {
        context.obtainStyledAttributes(attrs, R.styleable.FormTextCounterLayout, 0, 0).use {
            val errorTextAppearance =
                getResourceId(R.styleable.TextInputLayout_errorTextAppearance, 0)
            if (errorTextAppearance == 0) {
                setErrorTextAppearance(R.style.AppTheme_WarningTextAppearance)
            }
            isRequired = getBoolean(R.styleable.FormTextInputLayout_isRequired, false)
            addStarSuffix =
                isRequired && getBoolean(R.styleable.FormTextInputLayout_hasStarSuffix, isRequired)
        }
    }

    override fun validate(checkIfEmpty: Boolean, hideErrorIfEmpty: Boolean): Boolean {
        val isEmpty = isEmpty()
        return wording?.let { text ->
            (!checkIfEmpty && isEmpty) || validate(text, hideErrorIfEmpty && isEmpty)
        } ?: !checkIfEmpty
    }

    private fun validate(text: String, hideError: Boolean): Boolean {
        return validator.invoke(text, isRequired).let { result ->
            error = if (result.value || hideError) null else context.getString(result.message)
            result.value
        }
    }

    override fun onFinishInflate() {
        super.onFinishInflate()

        setupField()
    }

    private fun setupField() {
        editText?.apply {
            setMaxLength(maxLength)

            if (hint != null && addStarSuffix) {
                hint = "$hint*"
            }

            addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable) {
                }

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int,
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    helperText = "${s?.length ?: ""}/$maxLength"
                }
            })
        }
    }

    override fun isEmpty(): Boolean {
        return wording?.isNotEmpty() == false
    }
}
