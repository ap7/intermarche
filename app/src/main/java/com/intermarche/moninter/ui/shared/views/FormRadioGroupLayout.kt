package com.intermarche.moninter.ui.shared.views

import android.content.Context
import android.support.v4.widget.TextViewCompat
import android.support.v7.widget.AppCompatTextView
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.Field
import com.intermarche.moninter.ui.FormInputValidator
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.children
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.use

open class FormRadioGroupLayout(context: Context,
                                attrs: AttributeSet? = null) : LinearLayout(context, attrs), FormInputValidator {


    private var errorView: TextView? = null

    var errorTextAppearance: Int = R.style.AppTheme_TextAppearance_Error
        set(value) {
            field = value
            errorView?.let { TextViewCompat.setTextAppearance(it, field) }
        }
    var error: CharSequence?
        get() = errorView?.text
        set(value) {
            if (value.isNullOrEmpty())
                errorView?.apply {
                    hide()
                    text = value
                }
            else {
                (errorView ?: initErrorView()).apply {
                    text = value
                    show()
                }
            }
        }

    lateinit var radioGroup: RadioGroupLayout

    override val view: View
        get() = this

    private var isRequired: Boolean = false

    var validator: (String?, Boolean) -> Either<Boolean, Int> = Field.RequiredField::validate

    init {
        orientation = VERTICAL
        context.obtainStyledAttributes(attrs, R.styleable.FormRadioGroupLayout, 0, 0).use {
            errorTextAppearance = getResourceId(R.styleable.FormRadioGroupLayout_errorTextAppearance, errorTextAppearance)
            isRequired = getBoolean(R.styleable.FormRadioGroupLayout_isRequired, false)
        }
    }

    private fun initErrorView(): TextView = AppCompatTextView(context).apply {
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                                                 ViewGroup.LayoutParams.WRAP_CONTENT)
        TextViewCompat.setTextAppearance(this, errorTextAppearance)
        hide()
        errorView = this
        addView(this)
    }

    override fun addView(child: View, index: Int, params: ViewGroup.LayoutParams?) {
        lookupRadioGroup(child)
        super.addView(child, index, params)
    }

    private fun lookupRadioGroup(view: View) {
        if (view is RadioGroupLayout) {
            radioGroup = view
        } else if (view is ViewGroup) {
            view.children.forEach { lookupRadioGroup(it) }
        }
    }

    override fun validate(checkIfEmpty: Boolean): Boolean {
        return (!checkIfEmpty && isEmpty()) || validator.invoke(radioGroup.selectedOption?.toString(), isRequired).let { result ->
            error = if (result.value == true) null else context.getString(result.message)
            result.value
        }
    }

    override fun isEmpty(): Boolean = radioGroup.selectedOption == null
}


class OptinFormRadioGroupLayout(context: Context,
                                attrs: AttributeSet? = null) : FormRadioGroupLayout(context, attrs) {
    private var label: String? = null

    init {
        context.obtainStyledAttributes(attrs, R.styleable.OptinFormRadioGroupLayout, 0, 0).use {
            label = getString(R.styleable.OptinFormRadioGroupLayout_label)
        }
    }

    override fun onFinishInflate() {
        super.onFinishInflate()
        findViewById<TextView>(R.id.optin_label).text = label
    }
}


