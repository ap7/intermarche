package com.intermarche.moninter.ui.account

import android.content.Context
import android.support.design.widget.TextInputLayout
import android.util.AttributeSet
import com.intermarche.moninter.R
import com.intermarche.moninter.network.account.Field.RequiredField
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.text
import com.intermarche.moninter.utils.use


class FormTextInputLayout(context: Context, attrs: AttributeSet? = null) : TextInputLayout(context, attrs) {

    var isRequired: Boolean = false
        private set

    private var addStarSuffix: Boolean = false

    var validator: (String, Boolean) -> Either<Boolean, Int> = RequiredField::validate

    init {
        context.obtainStyledAttributes(attrs, R.styleable.FormTextInputLayout, 0, 0).use {
            isRequired = getBoolean(R.styleable.FormTextInputLayout_isRequired, false)
            addStarSuffix = isRequired && getBoolean(R.styleable.FormTextInputLayout_star_suffix, isRequired)
        }
    }

    override fun onFinishInflate() {
        super.onFinishInflate()
        if (hint != null && addStarSuffix) {
            hint = "$hint*"
        }
    }

    fun isEmpty(): Boolean {
        return text!!.isBlank()
    }

}