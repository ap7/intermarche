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
import com.intermarche.moninter.utils.use
import com.intermarche.moninter.utils.wording

class FormTextInputLayout(context: Context, attrs: AttributeSet? = null) :
    TextInputLayout(context, attrs), FormInputValidator {

    private var isRequired: Boolean = false

    private var addStarSuffix: Boolean = false

    var validator: (String, Boolean) -> Either<Boolean, Int> = RequiredField::validate
    var textChangeListener: ((String) -> Unit)? = null

    override val view: View
        get() = this

    init {
        context.obtainStyledAttributes(attrs, R.styleable.TextInputLayout, 0, 0).use {
            val errorTextAppearance =
                getResourceId(R.styleable.TextInputLayout_errorTextAppearance, 0)
            if (errorTextAppearance == 0) {
                setErrorTextAppearance(R.style.AppTheme_TextAppearance_Warning)
            }
        }
        context.obtainStyledAttributes(attrs, R.styleable.FormTextInputLayout, 0, 0).use {
            isRequired = getBoolean(R.styleable.FormTextInputLayout_isRequired, false)
            addStarSuffix =
                isRequired && getBoolean(R.styleable.FormTextInputLayout_hasStarSuffix, isRequired)
        }
    }

    override fun validate(checkIfEmpty: Boolean): Boolean {
        return (!checkIfEmpty && isEmpty()) || validator.invoke(wording!!, isRequired)
            .let { result ->
                error = if (result.value == true) null else context.getString(result.message)
                result.value
            }
    }

    override fun onFinishInflate() {
        super.onFinishInflate()

        if (hint != null && addStarSuffix) {
            hint = "$hint*"
        }

        editText?.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable) {
                textChangeListener?.invoke(s.toString())
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }
        })
        // Workaround for hints that don't have correct font when edit text mode is newPassword
        editText?.let { setTypeface(it.typeface) }
    }

    override fun isEmpty(): Boolean {
        return wording!!.isBlank()
    }
}
