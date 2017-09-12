package com.intermarche.moninter.ui.account

import android.content.Context
import android.support.design.widget.TextInputLayout
import android.support.v7.widget.AppCompatAutoCompleteTextView
import android.text.InputType
import android.util.AttributeSet
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.widget.AdapterView
import android.widget.AdapterView.OnItemSelectedListener


class AutoCompleteSpinner(context: Context, attrs: AttributeSet? = null) : AppCompatAutoCompleteTextView(context, attrs) {

    private var clickListener: OnClickListener? = null
    private var focusChangeListener: OnFocusChangeListener? = null

    var selectedItem: Any? = null
        private set

    init {
        inputType = InputType.TYPE_NULL
    }

    override fun onFinishInflate() {
        super.onFinishInflate()
        threshold = 0
        super.setOnClickListener { view ->
            post {
                if (text.isNotEmpty()) filter.filter(null)
                showDropDown()
                clickListener?.onClick(view)
            }
        }

        super.setOnFocusChangeListener { view, hasFocus ->
            post { if (hasFocus) showDropDown() else dismissDropDown() }
            focusChangeListener?.onFocusChange(view, hasFocus)
        }
    }

    override fun onCreateInputConnection(outAttrs: EditorInfo): InputConnection? {
        val ic = super.onCreateInputConnection(outAttrs)
        if (ic != null && outAttrs.hintText == null) {
            // If we don't have a hint and our parent is a TextInputLayout, use it's hint for the
            // EditorInfo. This allows us to display a hint in 'extract mode'.
            val parent = parent
            if (parent is TextInputLayout) {
                outAttrs.hintText = parent.hint
            }
        }
        return ic
    }

    override fun setOnFocusChangeListener(l: OnFocusChangeListener?) {
        focusChangeListener = l
    }
}