package com.intermarche.moninter.ui.widget

import android.content.Context
import android.support.design.widget.TextInputLayout
import android.support.v7.widget.AppCompatAutoCompleteTextView
import android.text.InputType
import android.util.AttributeSet
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.widget.AutoCompleteTextView
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.convertDpToPixel
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.tint


class AutoCompleteSpinner(context: Context, attrs: AttributeSet? = null) : AppCompatAutoCompleteTextView(context, attrs) {

    private var clickListener: OnClickListener? = null
    private var focusChangeListener: OnFocusChangeListener? = null

    init {
        inputType = InputType.TYPE_NULL
        validator = object : AutoCompleteTextView.Validator {
            override fun fixText(invalidText: CharSequence?): CharSequence = ""

            override fun isValid(text: CharSequence?): Boolean {
                return (0 until adapter.count).find { adapter.getItem(it).toString() == text?.toString() } != null
            }
        }
        showCompoundArrow()
    }

    override fun onFinishInflate() {
        super.onFinishInflate()
        threshold = 0
        super.setOnClickListener { view ->
            if (text.isNotEmpty()) filter.filter(null)
            if (isAttachedToWindow) showDropDown()
            clickListener?.onClick(view)
        }

        super.setOnFocusChangeListener { view, hasFocus ->
            if (hasFocus) {
                if (text.isNotEmpty()) filter.filter(null)
                hideKeyboard()
                if (isAttachedToWindow) showDropDown()
            } else {
                dismissDropDown()
            }
            focusChangeListener?.onFocusChange(view, hasFocus)
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        dismissDropDown()
    }

    override fun enoughToFilter() = true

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

    override fun setOnClickListener(listener: OnClickListener?) {
        clickListener = listener
    }

    private fun showCompoundArrow() {
        val arrowDrawable = resources.getDrawable(R.drawable.ic_keyboard_arrow_down, null)
        val arrowSize = context.convertDpToPixel(resources.getDimension(R.dimen.spinner_arrow_size)).toInt()
        arrowDrawable.setBounds(0, 0, arrowSize, arrowSize)
        arrowDrawable.tint(context.getColorCompat(R.color.text_light))
        setCompoundDrawables(null, null, arrowDrawable, null)
    }
}
