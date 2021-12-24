package com.intermarche.moninter.ui.shared.views.form

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import com.google.android.material.textfield.TextInputLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.use
import com.intermarche.moninter.utils.wording
import kotlin.properties.Delegates

class FormPasswordLayout(context: Context, attrs: AttributeSet? = null) :
    LinearLayout(context, attrs), FormInputValidator {

    private var isRequired: Boolean = false

    private var addStarSuffix: Boolean = false

    var validator: (String, Boolean) -> Either<Boolean, Int> = Field.RequiredField::validate
    var textChangeListener: ((String) -> Unit)? = null

    var validationListener: ((Boolean) -> Unit)? = null
    var isValid by Delegates.observable(false) { _, _, newValue ->
        validationListener?.invoke(newValue)
    }

    override val view: View
        get() = this

    internal val textInputLayout by bindView<TextInputLayout>(R.id.password_input_layout)
    private val strongPasswordConditionLength by bindView<TextView>(R.id.password_condition_length)
    private val strongPasswordConditionUpperCase by bindView<TextView>(R.id.password_condition_uppercase)
    private val strongPasswordConditionLowerCase by bindView<TextView>(R.id.password_condition_lowercase)
    private val strongPasswordConditionNumber by bindView<TextView>(R.id.password_condition_number)
    private val strongPasswordConditionSpecialChar by bindView<TextView>(R.id.password_condition_special_char)

    init {
        context.obtainStyledAttributes(attrs, R.styleable.FormPasswordLayout, 0, 0).use {
            isRequired = getBoolean(R.styleable.FormPasswordLayout_isRequiredPwd, false)
            addStarSuffix = isRequired && getBoolean(
                R.styleable.FormPasswordLayout_hasStarSuffixPwd,
                isRequired
            )
        }
    }

    override fun validate(checkIfEmpty: Boolean): Boolean {
        updateViews(textInputLayout.editText?.wording)
        return (!checkIfEmpty && isEmpty()) || validator.invoke(
            textInputLayout.wording!!,
            isRequired
        ).let { result ->
            textInputLayout.error = if (result.value) null else " "
            if (textInputLayout.getChildCount() == 2) {
                textInputLayout.getChildAt(1).visibility = View.GONE
            }
            result.value
        }
    }

    override fun onFinishInflate() {
        super.onFinishInflate()

        if (textInputLayout.hint != null && addStarSuffix) {
            textInputLayout.hint = "${textInputLayout.hint}*"
        }

        textInputLayout.editText?.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable) {}

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s != null) {
                    for (c in s) {
                        // manage emoji
                        val type = Character.getType(c)
                        if (type == Character.SURROGATE.toInt() || type == Character.OTHER_SYMBOL.toInt()) {
                            textInputLayout.editText?.setText("")
                        }
                    }
                }
                textChangeListener?.invoke(s.toString())
                validate()
                updateViews(s)
            }
        })

        // Workaround for hints that don't have correct font when edit text mode is newPassword
        textInputLayout.editText?.let { textInputLayout.setTypeface(it.typeface) }
    }

    override fun isEmpty(): Boolean {
        return textInputLayout.wording!!.isBlank()
    }

    fun updateViews(s: CharSequence?) {
        val isEmpty = s.isNullOrEmpty()
        updatePasswordCondition(strongPasswordConditionLength, isEmpty)
        updatePasswordCondition(strongPasswordConditionUpperCase, isEmpty)
        updatePasswordCondition(strongPasswordConditionLowerCase, isEmpty)
        updatePasswordCondition(strongPasswordConditionNumber, isEmpty)
        updatePasswordCondition(strongPasswordConditionSpecialChar, isEmpty)
        textInputLayout.boxStrokeColor =
            ContextCompat.getColor(context, R.color.text_input_layout_border_default)
        textInputLayout.hintTextColor =
            ContextCompat.getColorStateList(context, R.color.gray_default)
        textInputLayout.endIconDrawable =
            ContextCompat.getDrawable(context, R.drawable.password_toggle)

        var shouldBeFive = 0

        if (s != null) {
            if (Field.StrongPasswordConditions.LENGTH.isValid(s.toString())) shouldBeFive =
                setPasswordConditionValid(strongPasswordConditionLength, shouldBeFive)
            if (Field.StrongPasswordConditions.UPPERCASE.isValid(s.toString())) shouldBeFive =
                setPasswordConditionValid(strongPasswordConditionUpperCase, shouldBeFive)
            if (Field.StrongPasswordConditions.LOWERCASE.isValid(s.toString())) shouldBeFive =
                setPasswordConditionValid(strongPasswordConditionLowerCase, shouldBeFive)
            if (Field.StrongPasswordConditions.NUMERIC.isValid(s.toString())) shouldBeFive =
                setPasswordConditionValid(strongPasswordConditionNumber, shouldBeFive)
            if (Field.StrongPasswordConditions.SPECIALCHAR.isValid(s.toString())) shouldBeFive =
                setPasswordConditionValid(strongPasswordConditionSpecialChar, shouldBeFive)
        }
        isValid = (shouldBeFive == 5)
        if (shouldBeFive == 5) {
            textInputLayout.boxStrokeColor =
                ContextCompat.getColor(context, R.color.text_input_layout_border_valid)
            textInputLayout.hintTextColor =
                ContextCompat.getColorStateList(context, R.color.text_input_layout_border_valid)
            textInputLayout.endIconDrawable =
                ContextCompat.getDrawable(context, R.drawable.ic_check_pwd)
        }
    }

    private fun updatePasswordCondition(strongPasswordTextView: TextView, isEmpty: Boolean) {
        if (isEmpty) {
            strongPasswordTextView.setTextColor(ContextCompat.getColor(context, R.color.black))
            strongPasswordTextView.setCompoundDrawablesRelativeWithIntrinsicBounds(
                R.drawable.ic_check_mdp_default,
                0,
                0,
                0
            )
        } else {
            strongPasswordTextView.setTextColor(ContextCompat.getColor(context, R.color.red_error))
            strongPasswordTextView.setCompoundDrawablesRelativeWithIntrinsicBounds(
                R.drawable.ic_check_mdp_error,
                0,
                0,
                0
            )
        }
    }

    private fun setPasswordConditionValid(
        strongPasswordTextView: TextView,
        shouldBeFive: Int
    ): Int {
        val shouldBeFiveReturn = shouldBeFive + 1
        strongPasswordTextView.setTextColor(ContextCompat.getColor(context, R.color.green_valid))
        strongPasswordTextView.setCompoundDrawablesRelativeWithIntrinsicBounds(
            R.drawable.ic_check_mdp_good,
            0,
            0,
            0
        )
        return shouldBeFiveReturn
    }
}

@BindingAdapter("validationListener")
fun setValidationListener(
    fromPasswordLayout: FormPasswordLayout,
    validationListener: (Boolean) -> Unit
) {
    fromPasswordLayout.validationListener = validationListener
}
