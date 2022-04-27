package com.intermarche.moninter.ui.shared.views.form

import android.content.Context
import android.util.AttributeSet
import android.view.View
import androidx.core.content.withStyledAttributes
import androidx.core.widget.doOnTextChanged
import com.google.android.material.textfield.TextInputLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.views.form.Field.RequiredField
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.wording

class FormTextInputLayout : TextInputLayout, FormInputValidator {

    constructor(context: Context) : super(context)
    constructor(
        context: Context,
        attrs: AttributeSet?,
        defStyleAttr: Int
    ) : super(context, attrs, defStyleAttr)

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        context.withStyledAttributes(attrs, R.styleable.TextInputLayout) {
            val errorTextAppearance =
                getResourceId(R.styleable.TextInputLayout_errorTextAppearance, 0)
            if (errorTextAppearance == 0) {
                setErrorTextAppearance(R.style.AppTheme_TextAppearance_Warning)
            }
        }
        context.withStyledAttributes(attrs, R.styleable.TextInputLayout) {
            isRequired = getBoolean(R.styleable.FormTextInputLayout_isRequired, false)
            addStarSuffix =
                isRequired && getBoolean(
                R.styleable.FormTextInputLayout_hasStarSuffix,
                isRequired
            )
        }
    }

    private var isRequired: Boolean = false

    private var addStarSuffix: Boolean = false

    var validator: (String, Boolean) -> Either<Boolean, Int> = RequiredField::validate
    var textChangeListener: ((String) -> Unit)? = null

    override val view: View
        get() = this

    override fun validate(checkIfEmpty: Boolean, hideErrorIfEmpty: Boolean): Boolean {
        val isEmpty = isEmpty()
        return (!checkIfEmpty && isEmpty) || validator.invoke(wording!!, isRequired)
            .let { result ->
                error =
                    if (result.value || (hideErrorIfEmpty && isEmpty)) {
                        null
                    } else {
                        context.getString(result.message)
                    }
                result.value
            }
    }

    override fun onFinishInflate() {
        super.onFinishInflate()

        if (hint != null && addStarSuffix) {
            hint = "$hint*"
        }

        editText?.doOnTextChanged { text, _, _, _ ->
            textChangeListener?.invoke(text.toString())
        }
        // Workaround for hints that don't have correct font when edit text mode is newPassword
        editText?.let { setTypeface(it.typeface) }
    }

    override fun isEmpty(): Boolean {
        return wording!!.isBlank()
    }
}
