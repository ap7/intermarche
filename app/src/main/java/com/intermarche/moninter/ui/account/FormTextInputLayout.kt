package com.intermarche.moninter.ui.account

import android.content.Context
import android.support.design.widget.TextInputLayout
import android.util.AttributeSet
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.use
import com.intermarche.moninter.utils.validateField


class FormTextInputLayout(context: Context, attrs: AttributeSet? = null) : TextInputLayout(context, attrs) {

    var isRequired: Boolean = false
        private set

    init {
        context.obtainStyledAttributes(attrs, R.styleable.FormTextInputLayout, 0, 0).use {
            isRequired = getBoolean(R.styleable.FormTextInputLayout_isRequired, false)
        }
        isFocusableInTouchMode = true

    }

    override fun onFinishInflate() {
        super.onFinishInflate()
        if (hint != null && isRequired) {
            hint = "$hint*"
        }
        editText?.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus && error != null && validateField(isRequired)) error = null
        }
    }


}