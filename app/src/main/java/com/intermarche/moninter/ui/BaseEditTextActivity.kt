package com.intermarche.moninter.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.core.content.ContextCompat
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.LayoutEditextFieldBinding
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.setMaxLength
import com.intermarche.moninter.utils.show

abstract class BaseEditTextActivity(layoutId: Int) : BaseActivity(layoutId), TextWatcher {
    abstract fun actionValidate()
    abstract val maxLength: Int
    abstract val hint: Int
    var initialComment = ""
    private var isErrorShowing = false
    var isModificationMode = false
    private var isCommentChanged = false

    lateinit var binding: LayoutEditextFieldBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LayoutEditextFieldBinding.inflate(layoutInflater)
    }

    override fun afterTextChanged(s: Editable?) {
    }

    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
    }

    override fun onTextChanged(comment: CharSequence?, start: Int, before: Int, count: Int) {
        comment?.let {
            setLengthCommentIndicator(it.length)
            binding.lengthMessage.wording =
                getString(R.string.length_comment, it.length.toString(), maxLength.toString())
            if (initialComment == it.toString()) {
                isCommentChanged = false
                enableValidateButton(false)
            } else {
                isCommentChanged = true
                enableValidateButton(true)
                when (it.length) {
                    in 1 until maxLength -> {
                        enableValidateButton(true)
                        if (isErrorShowing) {
                            dismissError()
                        }
                    }
                    maxLength -> showError()
                }
            }
        }
    }

    private fun enableValidateButton(enable: Boolean) {
        binding.validate.isEnabled = enable
        binding.validate.alpha = if (enable) 1f else 0.5f
    }

    private fun setLengthCommentIndicator(length: Int) {
        binding.lengthMessage.wording =
            getString(R.string.length_comment, length.toString(), maxLength.toString())
    }

    open fun init() {
        binding.commentField.setMaxLength(maxLength)
        binding.commentField.setHint(hint)
        binding.commentField.addTextChangedListener(this)
        setLengthCommentIndicator(0)

        binding.validate.setOnClickListener {
            actionValidate()
        }
    }

    private fun dismissError() {
        binding.errorLength.hide(true)
        binding.lengthMessage.setTextColor(ContextCompat.getColor(this, R.color.default_text_color))
        isErrorShowing = false
    }

    private fun showError() {
        binding.errorLength.show(true)
        binding.lengthMessage.setTextColor(ContextCompat.getColor(this, R.color.warning_color))
        isErrorShowing = true
    }

    abstract fun actionBack()
    override fun onBackPressed() {
        if (isCommentChanged) {
            actionBack()
        } else {
            super.onBackPressed()
        }
    }
}
