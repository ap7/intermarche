package com.intermarche.moninter.ui

import android.text.Editable
import android.text.TextWatcher
import androidx.core.content.ContextCompat
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.setMaxLength
import com.intermarche.moninter.utils.show
import kotlinx.android.synthetic.main.layout_editext_field.*

abstract class BaseEditTextActivity(layoutId: Int) : BaseActivity(layoutId), TextWatcher {
    abstract fun actionValidate()
    abstract val maxLength: Int
    abstract val hint: Int
    var initialComment = ""
    private var isErrorShowing = false
    var isModificationMode = false
    private var isCommentChanged = false

    override fun afterTextChanged(s: Editable?) {
    }


    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
    }

    override fun onTextChanged(comment: CharSequence?, start: Int, before: Int, count: Int) {
        comment?.let {
            setLengthCommentIndicator(it.length)
            length_message.text = getString(R.string.length_comment, it.length.toString(), maxLength.toString())
            if (initialComment == it.toString()) {
                isCommentChanged = false
                enableValidateButton(false)
            } else {
                isCommentChanged = true
                enableValidateButton(true)
                when (it.length) {
                    in 1 until maxLength -> {
                        enableValidateButton(true)
                        if (isErrorShowing)
                            dismissError()
                    }
                    maxLength -> showError()
                }
            }
        }

    }

    private fun enableValidateButton(enable: Boolean) {
        validate.isEnabled = enable
        validate.alpha = if (enable) 1f else 0.5f
    }

    private fun setLengthCommentIndicator(length: Int) {
        length_message.text = getString(R.string.length_comment, length.toString(), maxLength.toString())
    }


    open fun init() {
        commentField.setMaxLength(maxLength)
        commentField.setHint(hint)
        commentField.addTextChangedListener(this)
        setLengthCommentIndicator(0)

        validate.setOnClickListener {
            actionValidate()
        }
    }

    private fun dismissError() {
        error_length.hide(true)
        length_message.setTextColor(ContextCompat.getColor(this, R.color.black))
        isErrorShowing = false
    }

    private fun showError() {
        error_length.show(true)
        length_message.setTextColor(ContextCompat.getColor(this, R.color.text_warning))
        isErrorShowing = true
    }

    override fun onBackPressed() {
        if (isCommentChanged) {
            showAlertDialog {
                setTitle(getString(R.string.dialog_modification_title))
                setMessage(getString(R.string.dialog_modification_message))
                setCancelable(true)
                setNegativeButton(getString(R.string.no)) { dialog, _ ->
                    dialog.dismiss()
                    finish()
                }
                setPositiveButton(getString(R.string.yes)) { dialogInterface, _ ->
                    dialogInterface.dismiss()
                    actionValidate()
                }
            }
        } else {
            super.onBackPressed()
        }
    }
}


